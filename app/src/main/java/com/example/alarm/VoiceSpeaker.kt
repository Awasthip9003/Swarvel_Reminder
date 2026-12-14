package com.example.alarm

import android.content.Context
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

data class TtsVoiceOption(
  val name: String,
  val localeTag: String,
  val isNetworkRequired: Boolean,
  val displayLabel: String,
)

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

  private val FEMALE_HINTS =
    listOf(
      "female",
      "woman",
      "-f-",
      "mre",
      "hia",
      "hic",
      "hie",
      "hif",
      "ena",
      "ene",
      "sfb",
      "iob",
      "tpf",
      "gba",
    )

  private val MALE_HINTS =
    listOf(
      "male",
      "man",
      "-m-",
      "mrd",
      "mrm",
      "mrf",
      "hid",
      "him",
      "enc",
      "end",
      "sfg",
      "iod",
      "tpd",
      "gbd",
    )

  fun targetLocaleForLanguage(language: AppLanguage): Locale =
    when (language) {
      AppLanguage.MARATHI -> Locale("mr", "IN")
      AppLanguage.HINDI -> Locale("hi", "IN")
      AppLanguage.ENGLISH -> Locale("en", "IN")
    }

  fun isFemaleVoiceHint(voiceName: String, features: Set<String> = emptySet()): Boolean {
    val combined = buildCombinedText(voiceName, features)
    return FEMALE_HINTS.any { combined.contains(it) }
  }

  fun isMaleVoiceHint(voiceName: String, features: Set<String> = emptySet()): Boolean {
    val combined = buildCombinedText(voiceName, features)
    return !combined.contains("female") && MALE_HINTS.any { combined.contains(it) }
  }

  private fun buildCombinedText(voiceName: String, features: Set<String>): String =
    buildString {
      append(voiceName.lowercase(Locale.ROOT))
      append(' ')
      features.forEach { append(it.lowercase(Locale.ROOT)).append(' ') }
    }

  fun applyVoicePreference(
    engine: TextToSpeech,
    targetLanguageCode: String,
    gender: VoiceGender,
    preferredVoiceName: String,
  ) {
    val allVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())

    // Rank offline-ready + highest quality voices first, preferring Indian locale for English.
    val matchingVoices =
      allVoices
        .filter { it.locale?.language.equals(targetLanguageCode, ignoreCase = true) }
        .sortedWith(
          compareBy<Voice> { it.isNetworkConnectionRequired }
            .thenByDescending { it.quality }
            .thenByDescending { it.locale?.country.equals("IN", ignoreCase = true) }
            .thenBy { it.name }
        )

    // 1. Honor explicit saved voice if still matching active language.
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
      applyResonanceTuning(engine, gender, matchedDedicatedGenderVoice = true)
      return
    }

    // 2. Pick the highest-quality offline voice matching the chosen Female or Male gender.
    val genderMatched = findVoiceByGender(matchingVoices, gender)
    if (genderMatched != null) {
      runCatching { engine.voice = genderMatched }
      Log.d(TAG, "Selected best $gender voice=${genderMatched.name} lang=$targetLanguageCode")
      applyResonanceTuning(engine, gender, matchedDedicatedGenderVoice = true)
      return
    }

    // 3. Fallback when engine exposes voices without gender hints or a single voice pack.
    if (matchingVoices.size >= 2) {
      val picked =
        if (gender == VoiceGender.FEMALE) matchingVoices.first() else matchingVoices[1]
      runCatching { engine.voice = picked }
      applyResonanceTuning(engine, gender, matchedDedicatedGenderVoice = false)
    } else {
      matchingVoices.firstOrNull()?.let { runCatching { engine.voice = it } }
      applyResonanceTuning(engine, gender, matchedDedicatedGenderVoice = false, singlePack = true)
    }
  }

  private fun applyResonanceTuning(
    engine: TextToSpeech,
    gender: VoiceGender,
    matchedDedicatedGenderVoice: Boolean,
    singlePack: Boolean = false,
  ) {
    when (gender) {
      VoiceGender.FEMALE -> {
        engine.setPitch(if (matchedDedicatedGenderVoice) 1.02f else 1.05f)
        engine.setSpeechRate(0.97f)
      }
      VoiceGender.MALE -> {
        val pitch =
          when {
            matchedDedicatedGenderVoice -> 0.92f
            singlePack -> 0.78f
            else -> 0.85f
          }
        engine.setPitch(pitch)
        engine.setSpeechRate(0.94f)
      }
    }
  }

  fun listAvailableVoices(engine: TextToSpeech): List<TtsVoiceOption> = emptyList()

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

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _speakingLabel = MutableStateFlow<String?>(null)
  val speakingLabel: StateFlow<String?> = _speakingLabel.asStateFlow()

  private data class PendingSpeech(
    val title: String,
    val userName: String,
    val language: AppLanguage,
    val gender: VoiceGender,
    val preferredVoiceName: String,
    val onStatus: ((String) -> Unit)?,
    val rawText: String? = null,
    val label: String = "",
  )

  private var pendingSpeech: PendingSpeech? = null

  init {
    tts =
      TextToSpeech(appContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts ?: return@TextToSpeech
          engine.setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
              .build()
          )
          isReady = true
          pendingSpeech?.let { req ->
            pendingSpeech = null
            if (req.rawText != null) {
              speakRawText(
                rawText = req.rawText,
                language = req.language,
                voiceGender = req.gender,
                preferredVoiceName = req.preferredVoiceName,
                label = req.label,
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
                onStatus = req.onStatus,
              )
            }
          }
        }
      }
  }

  fun fetchInstalledVoices(onResult: (List<TtsVoiceOption>) -> Unit) {
    onResult(emptyList())
  }

  fun speakTask(
    taskTitle: String,
    userName: String = "",
    language: AppLanguage = AppLanguage.MARATHI,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
    preferredVoiceName: String = "",
    label: String = taskTitle,
    onStatus: ((String) -> Unit)? = null,
  ) {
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
      onStatus = onStatus,
    )
  }

  fun speakRawText(
    rawText: String,
    language: AppLanguage = AppLanguage.MARATHI,
    voiceGender: VoiceGender = VoiceGender.FEMALE,
    preferredVoiceName: String = "",
    label: String = "",
    onStatus: ((String) -> Unit)? = null,
  ) {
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
      AppLanguage.MARATHI -> "आवाज सुरू होत आहे…"
      AppLanguage.HINDI -> "आवाज़ शुरू हो रही है…"
      AppLanguage.ENGLISH -> "Initializing voice engine…"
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
    onStatus: ((String) -> Unit)?,
  ) {
    VoiceSelector.applyVoicePreference(
      engine = engine,
      targetLanguageCode = effectiveLanguage.code,
      gender = voiceGender,
      preferredVoiceName = preferredVoiceName,
    )

    _speakingLabel.value = label
    _isSpeaking.value = true

    engine.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
          _speakingLabel.value = label
          _isSpeaking.value = true
          val statusMsg =
            when (effectiveLanguage) {
              AppLanguage.MARATHI -> {
                val g = if (voiceGender == VoiceGender.MALE) "पुरुष आवाज" else "महिला आवाज"
                "मराठीत बोलत आहे ($g)"
              }
              AppLanguage.HINDI -> {
                val g = if (voiceGender == VoiceGender.MALE) "पुरुष आवाज़" else "महिला आवाज़"
                "हिंदी में बोल रहे हैं ($g)"
              }
              AppLanguage.ENGLISH -> {
                val g = if (voiceGender == VoiceGender.MALE) "Male" else "Female"
                "Speaking English ($g)"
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

    val params =
      Bundle().apply {
        putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
      }
    val result =
      engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "preview_${System.currentTimeMillis()}")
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
