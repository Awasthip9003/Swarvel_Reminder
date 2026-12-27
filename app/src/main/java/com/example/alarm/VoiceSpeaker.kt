package com.example.alarm

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.R
import com.example.data.AppLanguage
import com.example.data.VoiceGender
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AvailableVoiceOption(
  val name: String,
  val localeTag: String,
  val detectedGender: VoiceGender?,
  val quality: Int,
  val isNetworkRequired: Boolean,
  val isNaturalHd: Boolean,
  val isIndianLocale: Boolean,
)

object NaturalSpeechFormatter {
  private val BULLET_REGEX = Regex("[•|▪◆►]+")
  private val DASH_SEPARATOR_REGEX = Regex("\\s+[–—-]\\s+")
  private val NEWLINE_REGEX = Regex("[\\r\\n]+")
  private val MULTI_SPACE_REGEX = Regex("\\s{2,}")
  private val REPEATED_PUNCT_REGEX = Regex("([,.!।?]){2,}")
  private val SPACE_BEFORE_PUNCT_REGEX = Regex("\\s+([,.!।?])")

  /**
   * Normalizes bullets, separators, and newlines into gentle pauses so TTS voices
   * (especially neural/HD voices) read announcements with natural human cadence.
   */
  fun smoothForSpeech(rawText: String): String {
    if (rawText.isBlank()) return ""
    var cleaned = rawText.trim()
    cleaned = NEWLINE_REGEX.replace(cleaned, ". ")
    cleaned = BULLET_REGEX.replace(cleaned, ", ")
    cleaned = DASH_SEPARATOR_REGEX.replace(cleaned, ", ")
    cleaned = SPACE_BEFORE_PUNCT_REGEX.replace(cleaned, "$1")
    cleaned = REPEATED_PUNCT_REGEX.replace(cleaned, "$1")
    cleaned = MULTI_SPACE_REGEX.replace(cleaned, " ")
    return cleaned.trim()
  }
}

object AnnouncementFormatter {
  fun formatForLanguage(
    context: Context,
    language: AppLanguage,
    userName: String,
    taskName: String,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
  ): String =
    when (language) {
      AppLanguage.MARATHI -> formatMarathi(context, userName, taskName)
      AppLanguage.HINDI -> formatHindi(context, userName, taskName, voiceGender)
      AppLanguage.ENGLISH -> formatEnglish(context, userName, taskName)
    }

  fun formatMarathi(context: Context, userName: String, taskName: String): String {
    val cleanUser = userName.trim()
    val cleanTask = taskName.trim().ifBlank { "काम" }
    return if (cleanUser.isNotEmpty()) {
      context.getString(R.string.tts_marathi_named_template, cleanUser, cleanTask)
    } else {
      context.getString(R.string.tts_marathi_template, cleanTask)
    }
  }

  fun formatHindi(
    context: Context,
    userName: String,
    taskName: String,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
  ): String {
    val cleanUser = userName.trim()
    val cleanTask = taskName.trim().ifBlank { "काम" }
    return when {
      cleanUser.isNotEmpty() && voiceGender == VoiceGender.MALE ->
        context.getString(R.string.tts_hindi_named_template_male, cleanUser, cleanTask)
      cleanUser.isNotEmpty() ->
        context.getString(R.string.tts_hindi_named_template_female, cleanUser, cleanTask)
      voiceGender == VoiceGender.MALE ->
        context.getString(R.string.tts_hindi_template_male, cleanTask)
      else ->
        context.getString(R.string.tts_hindi_template_female, cleanTask)
    }
  }

  fun formatEnglish(context: Context, userName: String, taskName: String): String {
    val cleanUser = userName.trim()
    val cleanTask = taskName.trim().ifBlank { "Task" }
    return if (cleanUser.isNotEmpty()) {
      context.getString(R.string.tts_english_named_fallback, cleanUser, cleanTask)
    } else {
      context.getString(R.string.tts_english_fallback, cleanTask)
    }
  }
}

object VoiceSelector {
  private const val TAG = "VoiceSelector"
  const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"

  private val NATURAL_VOICE_HINTS =
    listOf(
      "neural",
      "wavenet",
      "natural",
      "network",
      "studio",
      "journey",
      "chirp",
      "hd",
      "enhanced",
      "premium",
      "x-mre",
      "x-mrf",
      "x-mrd",
      "x-hia",
      "x-hie",
      "x-hic",
      "x-hid",
      "x-ene",
      "x-ena",
      "x-end",
      "x-enc",
    )

  private val PREMIUM_NEURAL_HINTS =
    listOf(
      "neural",
      "wavenet",
      "studio",
      "journey",
      "chirp",
      "natural",
      "network",
      "hd",
    )

  private val FEMALE_HINTS =
    listOf(
      "female",
      "woman",
      "-f-",
      "mre",
      "mrf",
      "hia",
      "hic",
      "hie",
      "ena",
      "ene",
      "sfb",
      "iob",
      "tpf",
      "gba",
      "kore",
      "aoede",
      "leda",
    )

  private val MALE_HINTS =
    listOf(
      "male",
      "man",
      "-m-",
      "mrd",
      "mrm",
      "hid",
      "hif",
      "him",
      "enc",
      "end",
      "sfg",
      "iod",
      "tpd",
      "gbd",
      "puck",
      "fenrir",
      "orus",
    )

  private val LOCALE_EN_IN = Locale.forLanguageTag("en-IN")

  fun targetLocaleForLanguage(language: AppLanguage): Locale =
    if (language == AppLanguage.ENGLISH) LOCALE_EN_IN else language.toLocale()

  fun isGooglePremiumNeuralVoice(
    voiceName: String,
    features: Set<String> = emptySet(),
  ): Boolean {
    val combined = buildCombinedText(voiceName, features)
    return PREMIUM_NEURAL_HINTS.any { combined.contains(it) }
  }

  fun isNaturalQualityVoice(
    voiceName: String,
    quality: Int,
    features: Set<String> = emptySet(),
  ): Boolean {
    if (quality >= Voice.QUALITY_HIGH) return true
    val combined = buildCombinedText(voiceName, features)
    return NATURAL_VOICE_HINTS.any { combined.contains(it) } ||
      PREMIUM_NEURAL_HINTS.any { combined.contains(it) }
  }

  fun isFemaleVoiceHint(voiceName: String, features: Set<String> = emptySet()): Boolean {
    val combined = buildCombinedText(voiceName, features)
    return FEMALE_HINTS.any { combined.contains(it) }
  }

  fun isMaleVoiceHint(voiceName: String, features: Set<String> = emptySet()): Boolean {
    val combined = buildCombinedText(voiceName, features)
    return !combined.contains("female") && MALE_HINTS.any { combined.contains(it) }
  }

  fun detectGender(voiceName: String, features: Set<String> = emptySet()): VoiceGender? =
    when {
      isFemaleVoiceHint(voiceName, features) -> VoiceGender.FEMALE
      isMaleVoiceHint(voiceName, features) -> VoiceGender.MALE
      else -> null
    }

  private fun buildCombinedText(voiceName: String, features: Set<String>): String =
    buildString {
      append(voiceName.lowercase(Locale.ROOT))
      append(' ')
      features.forEach { append(it.lowercase(Locale.ROOT)).append(' ') }
    }

  fun preferredTtsEnginePackage(context: Context): String? {
    return runCatching {
      val pm = context.packageManager
      val ttsIntent = Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE)
      val services = pm.queryIntentServices(ttsIntent, 0)
      val hasGoogleTts = services.any { it.serviceInfo?.packageName == GOOGLE_TTS_PACKAGE }
      if (hasGoogleTts) GOOGLE_TTS_PACKAGE else null
    }.getOrNull()
  }

  fun openInstallVoiceDataOrSettings(context: Context): Boolean {
    val installIntent =
      Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    if (runCatching { context.startActivity(installIntent) }.isSuccess) {
      return true
    }
    val settingsIntent =
      Intent("com.android.settings.TTS_SETTINGS").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return runCatching { context.startActivity(settingsIntent) }.isSuccess
  }

  fun listRankedVoicesForLanguage(
    engine: TextToSpeech,
    language: AppLanguage,
  ): List<AvailableVoiceOption> {
    val allVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
    return rankVoices(allVoices, language.code)
      .distinctBy { it.name }
      .take(16)
      .map { voice ->
        val features = voice.features.orEmpty()
        AvailableVoiceOption(
          name = voice.name,
          localeTag = voice.locale?.toLanguageTag().orEmpty(),
          detectedGender = detectGender(voice.name, features),
          quality = voice.quality,
          isNetworkRequired = voice.isNetworkConnectionRequired,
          isNaturalHd = isNaturalQualityVoice(voice.name, voice.quality, features),
          isIndianLocale = voice.locale?.country.equals("IN", ignoreCase = true),
        )
      }
  }

  private fun rankVoices(allVoices: List<Voice>, targetLanguageCode: String): List<Voice> =
    allVoices
      .filter { it.locale?.language.equals(targetLanguageCode, ignoreCase = true) }
      .sortedWith(
        compareByDescending<Voice> {
          isGooglePremiumNeuralVoice(it.name, it.features.orEmpty())
        }
          .thenByDescending {
            isNaturalQualityVoice(it.name, it.quality, it.features.orEmpty())
          }
          .thenByDescending { it.quality }
          .thenByDescending { it.locale?.country.equals("IN", ignoreCase = true) }
          // Prefer offline voices only when neural/natural quality and locale tie
          .thenBy { it.isNetworkConnectionRequired }
          .thenBy { it.name }
      )

  fun applyVoicePreference(
    engine: TextToSpeech,
    targetLanguageCode: String,
    gender: VoiceGender,
    preferredVoiceName: String,
  ) {
    val allVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
    val matchingVoices = rankVoices(allVoices, targetLanguageCode)

    // 1. Honor explicit saved natural/HD voice if still matching active language.
    val explicitVoice =
      if (preferredVoiceName.isNotBlank()) {
        allVoices.firstOrNull {
          it.name == preferredVoiceName &&
            it.locale?.language.equals(targetLanguageCode, ignoreCase = true)
        }
      } else {
        null
      }

    if (explicitVoice != null) {
      runCatching { engine.voice = explicitVoice }
      val natural =
        isNaturalQualityVoice(
          explicitVoice.name,
          explicitVoice.quality,
          explicitVoice.features.orEmpty(),
        )
      applyResonanceTuning(
        engine = engine,
        gender = gender,
        matchedDedicatedGenderVoice = true,
        isNaturalVoice = natural,
      )
      return
    }

    // 2. Pick the highest-quality natural voice matching the chosen Female or Male gender.
    val genderMatched = findVoiceByGender(matchingVoices, gender)
    if (genderMatched != null) {
      runCatching { engine.voice = genderMatched }
      val natural =
        isNaturalQualityVoice(
          genderMatched.name,
          genderMatched.quality,
          genderMatched.features.orEmpty(),
        )
      Log.d(
        TAG,
        "Selected best $gender natural=$natural q=${genderMatched.quality} voice=${genderMatched.name} lang=$targetLanguageCode",
      )
      applyResonanceTuning(
        engine = engine,
        gender = gender,
        matchedDedicatedGenderVoice = true,
        isNaturalVoice = natural,
      )
      return
    }

    // 3. Fallback when engine exposes voices without gender hints or a single voice pack.
    if (matchingVoices.size >= 2) {
      val picked =
        if (gender == VoiceGender.FEMALE) matchingVoices.first() else matchingVoices[1]
      runCatching { engine.voice = picked }
      val natural = isNaturalQualityVoice(picked.name, picked.quality, picked.features.orEmpty())
      applyResonanceTuning(
        engine = engine,
        gender = gender,
        matchedDedicatedGenderVoice = false,
        isNaturalVoice = natural,
      )
    } else {
      val onlyVoice = matchingVoices.firstOrNull()
      onlyVoice?.let { runCatching { engine.voice = it } }
      val natural =
        onlyVoice?.let { isNaturalQualityVoice(it.name, it.quality, it.features.orEmpty()) } ?: false
      applyResonanceTuning(
        engine = engine,
        gender = gender,
        matchedDedicatedGenderVoice = false,
        singlePack = true,
        isNaturalVoice = natural,
      )
    }
  }

  private fun applyResonanceTuning(
    engine: TextToSpeech,
    gender: VoiceGender,
    matchedDedicatedGenderVoice: Boolean,
    singlePack: Boolean = false,
    isNaturalVoice: Boolean = false,
  ) {
    // Keep Google's natural/neural voices at pure pitch=1.0 so they sound fully human and warm.
    if (isNaturalVoice && matchedDedicatedGenderVoice) {
      engine.setPitch(1.0f)
      engine.setSpeechRate(0.97f)
      return
    }

    when (gender) {
      VoiceGender.FEMALE -> {
        engine.setPitch(if (matchedDedicatedGenderVoice) 1.01f else 1.04f)
        engine.setSpeechRate(0.96f)
      }
      VoiceGender.MALE -> {
        val pitch =
          when {
            matchedDedicatedGenderVoice -> 0.94f
            singlePack -> 0.82f
            else -> 0.88f
          }
        engine.setPitch(pitch)
        engine.setSpeechRate(0.94f)
      }
    }
  }

  private fun findVoiceByGender(voices: List<Voice>, gender: VoiceGender): Voice? =
    voices.firstOrNull { voice ->
      val features = voice.features.orEmpty()
      when (gender) {
        VoiceGender.FEMALE -> isFemaleVoiceHint(voice.name, features)
        VoiceGender.MALE -> isMaleVoiceHint(voice.name, features)
      }
    }
}

class VoiceSpeaker(context: Context) {
  private val appContext = context.applicationContext
  private var tts: TextToSpeech? = null
  private var isReady = false
  private var attemptedGoogleEngine = false
  private var lastRequestedLanguage: AppLanguage = AppLanguage.MARATHI

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _speakingLabel = MutableStateFlow<String?>(null)
  val speakingLabel: StateFlow<String?> = _speakingLabel.asStateFlow()

  private val _availableVoices = MutableStateFlow<List<AvailableVoiceOption>>(emptyList())
  val availableVoices: StateFlow<List<AvailableVoiceOption>> = _availableVoices.asStateFlow()

  private val _activeEngineName = MutableStateFlow<String?>(null)
  val activeEngineName: StateFlow<String?> = _activeEngineName.asStateFlow()

  private data class PendingSpeech(
    val title: String,
    val userName: String,
    val language: AppLanguage,
    val gender: VoiceGender,
    val preferredVoiceName: String,
    val onStatus: ((String) -> Unit)?,
    val rawText: String? = null,
    val label: String = "",
    val speechRateOverride: Float? = null,
    val volumeOverride: Float = 1.0f,
  )

  private var pendingSpeech: PendingSpeech? = null

  init {
    val preferredEngine = VoiceSelector.preferredTtsEnginePackage(appContext)
    initEngine(preferredEngine)
  }

  private fun initEngine(enginePackage: String?) {
    attemptedGoogleEngine = enginePackage == VoiceSelector.GOOGLE_TTS_PACKAGE
    val listener =
      TextToSpeech.OnInitListener { status ->
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts ?: return@OnInitListener
          engine.setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          _activeEngineName.value = runCatching { engine.defaultEngine }.getOrNull() ?: enginePackage
          isReady = true
          refreshAvailableVoices(lastRequestedLanguage)
          pendingSpeech?.let { req ->
            pendingSpeech = null
            if (req.rawText != null) {
              speakRawText(
                rawText = req.rawText,
                language = req.language,
                voiceGender = req.gender,
                preferredVoiceName = req.preferredVoiceName,
                label = req.label,
                speechRateOverride = req.speechRateOverride,
                volumeOverride = req.volumeOverride,
                onStatus = req.onStatus,
              )
            } else {
              speakTask(
                taskTitle = req.title,
                userName = req.userName,
                language = req.language,
                voiceGender = req.gender,
                preferredVoiceName = req.preferredVoiceName,
                label = req.label,
                volumeOverride = req.volumeOverride,
                onStatus = req.onStatus,
              )
            }
          }
        } else if (attemptedGoogleEngine && enginePackage != null) {
          // Graceful fallback to system default TTS engine if Google TTS fails init.
          attemptedGoogleEngine = false
          runCatching { tts?.shutdown() }
          initEngine(null)
        }
      }

    tts =
      if (enginePackage != null) {
        runCatching { TextToSpeech(appContext, listener, enginePackage) }
          .getOrElse { TextToSpeech(appContext, listener) }
      } else {
        TextToSpeech(appContext, listener)
      }
  }

  fun refreshAvailableVoices(language: AppLanguage) {
    lastRequestedLanguage = language
    val engine = tts ?: return
    if (!isReady) return
    _availableVoices.value = VoiceSelector.listRankedVoicesForLanguage(engine, language)
  }

  fun speakTask(
    taskTitle: String,
    userName: String = "",
    language: AppLanguage = AppLanguage.MARATHI,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
    preferredVoiceName: String = "",
    label: String = taskTitle,
    volumeOverride: Float = 1.0f,
    onStatus: ((String) -> Unit)? = null,
  ) {
    lastRequestedLanguage = language
    val clampedVolume = volumeOverride.coerceIn(0.0f, 1.0f)
    if (!isReady) {
      pendingSpeech =
        PendingSpeech(
          title = taskTitle,
          userName = userName,
          language = language,
          gender = voiceGender,
          preferredVoiceName = preferredVoiceName,
          onStatus = onStatus,
          label = label,
          volumeOverride = clampedVolume,
        )
      _speakingLabel.value = label.ifBlank { taskTitle }
      _isSpeaking.value = true
      onStatus?.invoke(initializingMessage(language))
      return
    }
    val engine = tts ?: return

    val effectiveLanguage = applyDesiredLanguage(engine, language)
    val text =
      AnnouncementFormatter.formatForLanguage(
        context = appContext,
        language = effectiveLanguage,
        userName = userName,
        taskName = taskTitle,
        voiceGender = voiceGender,
      )
    speakInternal(
      engine = engine,
      text = text,
      effectiveLanguage = effectiveLanguage,
      voiceGender = voiceGender,
      preferredVoiceName = preferredVoiceName,
      label = label.ifBlank { taskTitle },
      volumeOverride = clampedVolume,
      onStatus = onStatus,
    )
  }

  fun speakRawText(
    rawText: String,
    language: AppLanguage = AppLanguage.MARATHI,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
    preferredVoiceName: String = "",
    label: String = "",
    speechRateOverride: Float? = null,
    volumeOverride: Float = 1.0f,
    onStatus: ((String) -> Unit)? = null,
  ) {
    lastRequestedLanguage = language
    val clampedVolume = volumeOverride.coerceIn(0.0f, 1.0f)
    if (!isReady) {
      pendingSpeech =
        PendingSpeech(
          title = "",
          userName = "",
          language = language,
          gender = voiceGender,
          preferredVoiceName = preferredVoiceName,
          onStatus = onStatus,
          rawText = rawText,
          label = label,
          speechRateOverride = speechRateOverride,
          volumeOverride = clampedVolume,
        )
      _speakingLabel.value = label.ifBlank { rawText.take(40) }
      _isSpeaking.value = true
      onStatus?.invoke(initializingMessage(language))
      return
    }
    val engine = tts ?: return
    val effectiveLanguage = applyDesiredLanguage(engine, language)
    speakInternal(
      engine = engine,
      text = rawText,
      effectiveLanguage = effectiveLanguage,
      voiceGender = voiceGender,
      preferredVoiceName = preferredVoiceName,
      label = label.ifBlank { rawText.take(40) },
      speechRateOverride = speechRateOverride,
      volumeOverride = clampedVolume,
      onStatus = onStatus,
    )
  }

  fun stop() {
    pendingSpeech = null
    runCatching { tts?.stop() }
    _isSpeaking.value = false
    _speakingLabel.value = null
  }

  private fun initializingMessage(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> "नैसर्गिक आवाज सुरू होत आहे…"
      AppLanguage.HINDI -> "नेचुरल आवाज़ शुरू हो रही है…"
      AppLanguage.ENGLISH -> "Initializing natural voice engine…"
    }

  private fun applyDesiredLanguage(engine: TextToSpeech, language: AppLanguage): AppLanguage {
    val desiredLocale = VoiceSelector.targetLocaleForLanguage(language)
    var langResult = engine.setLanguage(desiredLocale)
    if (
      language == AppLanguage.ENGLISH &&
        (langResult == TextToSpeech.LANG_MISSING_DATA ||
          langResult == TextToSpeech.LANG_NOT_SUPPORTED)
    ) {
      langResult = engine.setLanguage(Locale.ENGLISH)
    }
    return if (
      language != AppLanguage.ENGLISH &&
        (langResult == TextToSpeech.LANG_MISSING_DATA ||
          langResult == TextToSpeech.LANG_NOT_SUPPORTED)
    ) {
      engine.setLanguage(Locale.ENGLISH)
      AppLanguage.ENGLISH
    } else {
      language
    }
  }

  private fun speakInternal(
    engine: TextToSpeech,
    text: String,
    effectiveLanguage: AppLanguage,
    voiceGender: VoiceGender,
    preferredVoiceName: String,
    label: String,
    speechRateOverride: Float? = null,
    volumeOverride: Float = 1.0f,
    onStatus: ((String) -> Unit)?,
  ) {
    val smoothedText = NaturalSpeechFormatter.smoothForSpeech(text)
    if (smoothedText.isBlank()) return

    VoiceSelector.applyVoicePreference(
      engine = engine,
      targetLanguageCode = effectiveLanguage.code,
      gender = voiceGender,
      preferredVoiceName = preferredVoiceName,
    )
    if (speechRateOverride != null) {
      runCatching { engine.setSpeechRate(speechRateOverride.coerceIn(0.5f, 2.0f)) }
    }

    _speakingLabel.value = label
    _isSpeaking.value = true

    val activeVoice = runCatching { engine.voice }.getOrNull()
    val isHd =
      activeVoice != null &&
        VoiceSelector.isNaturalQualityVoice(
          activeVoice.name,
          activeVoice.quality,
          activeVoice.features.orEmpty(),
        )

    engine.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          _speakingLabel.value = label
          _isSpeaking.value = true
          val statusMsg =
            when (effectiveLanguage) {
              AppLanguage.MARATHI -> {
                val g = if (voiceGender == VoiceGender.MALE) "पुरुष आवाज" else "महिला आवाज"
                val tag = if (isHd) " • HD नैसर्गिक" else ""
                "मराठीत बोलत आहे ($g$tag)"
              }
              AppLanguage.HINDI -> {
                val g = if (voiceGender == VoiceGender.MALE) "पुरुष आवाज़" else "महिला आवाज़"
                val tag = if (isHd) " • HD नेचुरल" else ""
                "हिंदी में बोल रहे हैं ($g$tag)"
              }
              AppLanguage.ENGLISH -> {
                val g = if (voiceGender == VoiceGender.MALE) "Male" else "Female"
                val tag = if (isHd) " • Natural HD" else ""
                "Speaking English ($g$tag)"
              }
            }
          onStatus?.invoke(statusMsg)
        }

        override fun onDone(utteranceId: String?) {
          _isSpeaking.value = false
          _speakingLabel.value = null
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          _isSpeaking.value = false
          _speakingLabel.value = null
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
          _isSpeaking.value = false
          _speakingLabel.value = null
        }

        override fun onStop(utteranceId: String?, interrupted: Boolean) {
          _isSpeaking.value = false
          _speakingLabel.value = null
        }
      }
    )

    val clampedVolume = volumeOverride.coerceIn(0.0f, 1.0f)
    val params =
      Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, clampedVolume)
        putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
      }
    val result =
      engine.speak(
        smoothedText,
        TextToSpeech.QUEUE_FLUSH,
        params,
        "preview_${System.currentTimeMillis()}",
      )
    if (result == TextToSpeech.ERROR) {
      _isSpeaking.value = false
      _speakingLabel.value = null
    }
  }

  fun shutdown() {
    pendingSpeech = null
    runCatching { tts?.stop() }
    _isSpeaking.value = false
    _speakingLabel.value = null
    tts?.shutdown()
    tts = null
    isReady = false
  }
}
