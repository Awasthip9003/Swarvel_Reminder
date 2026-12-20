package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.BuildConfig
import com.example.data.VoiceGender
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class ElevenLabsVoiceOption(
  val voiceId: String,
  val name: String,
  val gender: VoiceGender?,
  val category: String = "premade",
  val accent: String = "",
)

sealed class ElevenLabsResult {
  data class Success(val audioFile: File) : ElevenLabsResult()
  data class Failure(val reason: String) : ElevenLabsResult()
}

class ElevenLabsTtsClient(private val context: Context) {

  private val client: OkHttpClient =
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .writeTimeout(15, TimeUnit.SECONDS)
      .build()

  private val cacheDir: File by lazy {
    File(context.cacheDir, CACHE_FOLDER_NAME).apply { mkdirs() }
  }

  @Volatile private var activeCall: Call? = null
  @Volatile private var mediaPlayer: MediaPlayer? = null

  fun isConfigured(): Boolean = currentApiKey().isNotEmpty()

  private fun currentApiKey(): String = normalizeApiKey(BuildConfig.ELEVENLABS_API_KEY)

  fun normalizeApiKey(rawValue: String?): String {
    val cleaned = rawValue.orEmpty().trim().trim('"', '\'').trim()
    return if (
      cleaned.isEmpty() ||
        cleaned == DEFAULT_KEY_PLACEHOLDER ||
        cleaned.equals("null", ignoreCase = true)
    ) {
      ""
    } else {
      cleaned
    }
  }

  fun resolveVoiceId(voiceId: String, gender: VoiceGender): String {
    val sanitized = voiceId.trim()
    if (sanitized.isNotEmpty() && SAFE_VOICE_ID_REGEX.matches(sanitized)) {
      return sanitized
    }
    return if (gender == VoiceGender.MALE) DEFAULT_MALE_VOICE_ID else DEFAULT_FEMALE_VOICE_ID
  }

  suspend fun fetchAvailableVoices(): List<ElevenLabsVoiceOption> =
    withContext(Dispatchers.IO) {
      val apiKey = currentApiKey()
      if (apiKey.isEmpty()) {
        return@withContext CURATED_VOICES
      }
      val request =
        Request.Builder()
          .url(VOICES_ENDPOINT)
          .addHeader("xi-api-key", apiKey)
          .addHeader("Accept", "application/json")
          .get()
          .build()
      runCatching {
          client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
              Log.w(TAG, "ElevenLabs voices fetch failed: HTTP ${response.code}")
              return@withContext CURATED_VOICES
            }
            val body = response.body?.string().orEmpty()
            val parsed = parseVoicesResponse(body)
            if (parsed.isNotEmpty()) parsed else CURATED_VOICES
          }
        }
        .getOrElse { error ->
          Log.w(TAG, "ElevenLabs voices fetch error: ${error.message}")
          CURATED_VOICES
        }
    }

  suspend fun synthesize(
    text: String,
    voiceId: String,
    gender: VoiceGender,
    speechRate: Float? = null,
  ): ElevenLabsResult =
    withContext(Dispatchers.IO) {
      val apiKey = currentApiKey()
      if (apiKey.isEmpty()) {
        return@withContext ElevenLabsResult.Failure("API_KEY_MISSING")
      }
      val trimmedText = text.trim().take(MAX_TEXT_CHARS)
      if (trimmedText.isEmpty()) {
        return@withContext ElevenLabsResult.Failure("EMPTY_TEXT")
      }

      val resolvedId = resolveVoiceId(voiceId, gender)
      val effectiveSpeed = (speechRate ?: 1.0f).coerceIn(0.7f, 1.2f)
      val cacheKey = sha256("$MODEL_ID|$resolvedId|$effectiveSpeed|$trimmedText")
      val cachedFile = File(cacheDir, "$cacheKey.mp3")
      if (cachedFile.exists() && cachedFile.length() > 128L) {
        cachedFile.setLastModified(System.currentTimeMillis())
        return@withContext ElevenLabsResult.Success(cachedFile)
      }

      val payload =
        JSONObject()
          .put("text", trimmedText)
          .put("model_id", MODEL_ID)
          .put(
            "voice_settings",
            JSONObject()
              .put("stability", 0.45)
              .put("similarity_boost", 0.78)
              .put("style", 0.15)
              .put("use_speaker_boost", true)
              .put("speed", effectiveSpeed.toDouble()),
          )
          .toString()

      val request =
        Request.Builder()
          .url("$TTS_BASE_ENDPOINT$resolvedId")
          .addHeader("xi-api-key", apiKey)
          .addHeader("Accept", "audio/mpeg")
          .addHeader("Content-Type", "application/json")
          .post(payload.toRequestBody(JSON_MEDIA_TYPE))
          .build()

      val call = client.newCall(request)
      activeCall = call
      try {
        call.execute().use { response ->
          if (!response.isSuccessful) {
            Log.w(TAG, "ElevenLabs TTS failed: HTTP ${response.code}")
            return@withContext ElevenLabsResult.Failure("HTTP_${response.code}")
          }
          val bytes =
            response.body?.bytes()
              ?: return@withContext ElevenLabsResult.Failure("EMPTY_AUDIO")
          if (bytes.size < 128) {
            return@withContext ElevenLabsResult.Failure("EMPTY_AUDIO")
          }
          trimCacheIfNeeded()
          cachedFile.writeBytes(bytes)
          ElevenLabsResult.Success(cachedFile)
        }
      } catch (e: IOException) {
        if (call.isCanceled()) {
          ElevenLabsResult.Failure("CANCELLED")
        } else {
          Log.w(TAG, "ElevenLabs TTS IO error: ${e.message}")
          ElevenLabsResult.Failure("NETWORK_ERROR")
        }
      } finally {
        if (activeCall === call) {
          activeCall = null
        }
      }
    }

  fun playAudioFile(
    file: File,
    onStarted: () -> Unit,
    onCompleted: () -> Unit,
    onError: (String) -> Unit,
  ) {
    stopPlaybackOnly()
    val player = MediaPlayer()
    mediaPlayer = player
    runCatching {
        player.setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        )
        player.setDataSource(file.absolutePath)
        player.setOnPreparedListener { mp ->
          if (mediaPlayer === mp) {
            onStarted()
            mp.start()
          } else {
            runCatching { mp.release() }
          }
        }
        player.setOnCompletionListener { mp ->
          if (mediaPlayer === mp) {
            mediaPlayer = null
          }
          runCatching { mp.release() }
          onCompleted()
        }
        player.setOnErrorListener { mp, what, extra ->
          Log.w(TAG, "MediaPlayer error what=$what extra=$extra")
          if (mediaPlayer === mp) {
            mediaPlayer = null
          }
          runCatching { mp.release() }
          onError("PLAYBACK_ERROR")
          true
        }
        player.prepareAsync()
      }
      .onFailure { error ->
        Log.w(TAG, "Failed to start ElevenLabs MediaPlayer: ${error.message}")
        if (mediaPlayer === player) {
          mediaPlayer = null
        }
        runCatching { player.release() }
        onError("PLAYBACK_ERROR")
      }
  }

  fun stop() {
    runCatching { activeCall?.cancel() }
    activeCall = null
    stopPlaybackOnly()
  }

  private fun stopPlaybackOnly() {
    val existing = mediaPlayer
    mediaPlayer = null
    if (existing != null) {
      runCatching {
        if (existing.isPlaying) existing.stop()
      }
      runCatching { existing.release() }
    }
  }

  private fun trimCacheIfNeeded() {
    runCatching {
      val files = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".mp3") } ?: return
      if (files.size <= MAX_CACHED_FILES) return
      files
        .sortedBy { it.lastModified() }
        .take(files.size - MAX_CACHED_FILES)
        .forEach { it.delete() }
    }
  }

  private fun parseVoicesResponse(jsonText: String): List<ElevenLabsVoiceOption> {
    if (jsonText.isBlank()) return emptyList()
    val root = JSONObject(jsonText)
    val voicesArray = root.optJSONArray("voices") ?: return emptyList()
    val results = mutableListOf<ElevenLabsVoiceOption>()
    for (i in 0 until voicesArray.length()) {
      val obj = voicesArray.optJSONObject(i) ?: continue
      val id = obj.optString("voice_id").trim()
      val name = obj.optString("name").trim()
      if (id.isEmpty() || name.isEmpty() || !SAFE_VOICE_ID_REGEX.matches(id)) continue
      val labels = obj.optJSONObject("labels")
      val genderRaw = labels?.optString("gender").orEmpty().lowercase(Locale.US)
      val gender =
        when {
          genderRaw.contains("female") || genderRaw.contains("woman") -> VoiceGender.FEMALE
          genderRaw.contains("male") || genderRaw.contains("man") -> VoiceGender.MALE
          else -> null
        }
      val category = obj.optString("category").trim().ifEmpty { "premade" }
      val accent = labels?.optString("accent").orEmpty().trim()
      results.add(
        ElevenLabsVoiceOption(
          voiceId = id,
          name = name,
          gender = gender,
          category = category,
          accent = accent,
        )
      )
    }
    return results.sortedWith(
      compareBy<ElevenLabsVoiceOption>(
        { !it.accent.contains("indian", ignoreCase = true) },
        { it.category != "cloned" && it.category != "generated" },
        { it.name.lowercase(Locale.US) },
      )
    )
  }

  private fun sha256(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  companion object {
    private const val TAG = "ElevenLabsTtsClient"
    private const val DEFAULT_KEY_PLACEHOLDER = "ELEVENLABS_API_KEY_DEFAULT_VALUE"
    private const val CACHE_FOLDER_NAME = "elevenlabs_tts"
    private const val MODEL_ID = "eleven_multilingual_v2"
    private const val TTS_BASE_ENDPOINT = "https://api.elevenlabs.io/v1/text-to-speech/"
    private const val VOICES_ENDPOINT = "https://api.elevenlabs.io/v1/voices"
    private const val MAX_TEXT_CHARS = 2500
    private const val MAX_CACHED_FILES = 24
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val SAFE_VOICE_ID_REGEX = Regex("^[A-Za-z0-9_-]{8,64}$")

    const val DEFAULT_FEMALE_VOICE_ID = "21m00Tcm4TlvDq8ikWAM" // Rachel
    const val DEFAULT_MALE_VOICE_ID = "pNInz6obpgDQGcFmaJgB" // Adam

    val CURATED_VOICES: List<ElevenLabsVoiceOption> =
      listOf(
        ElevenLabsVoiceOption(
          voiceId = "21m00Tcm4TlvDq8ikWAM",
          name = "Rachel",
          gender = VoiceGender.FEMALE,
          category = "premade",
          accent = "Warm",
        ),
        ElevenLabsVoiceOption(
          voiceId = "EXAVITQu4vr4xnSDxMaL",
          name = "Sarah",
          gender = VoiceGender.FEMALE,
          category = "premade",
          accent = "Soft",
        ),
        ElevenLabsVoiceOption(
          voiceId = "9BWtsMINqrJLrRacOk9x",
          name = "Aria",
          gender = VoiceGender.FEMALE,
          category = "premade",
          accent = "Expressive",
        ),
        ElevenLabsVoiceOption(
          voiceId = "pNInz6obpgDQGcFmaJgB",
          name = "Adam",
          gender = VoiceGender.MALE,
          category = "premade",
          accent = "Deep",
        ),
        ElevenLabsVoiceOption(
          voiceId = "ErXwobaYiN019PkySvjV",
          name = "Antoni",
          gender = VoiceGender.MALE,
          category = "premade",
          accent = "Clear",
        ),
        ElevenLabsVoiceOption(
          voiceId = "nPczCjzI2devNBz1zQrb",
          name = "Brian",
          gender = VoiceGender.MALE,
          category = "premade",
          accent = "Calm",
        ),
      )
  }
}
