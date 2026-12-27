package com.example.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppLanguage
import com.example.data.SettingsPreferences
import com.example.data.VoiceGender
import com.example.panchang.HinduPanchangEngine
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PanchangReminderReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent?) {
    val appContext = context.applicationContext
    val pendingResult = goAsync()

    val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as PowerManager
    val wakeLock =
      powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKELOCK_TAG).apply {
        setReferenceCounted(false)
        acquire(WAKELOCK_TIMEOUT_MS)
      }

    val mainHandler = Handler(Looper.getMainLooper())
    val finished = AtomicBoolean(false)
    val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    var focusRequest: AudioFocusRequest? = null
    var ttsInstance: TextToSpeech? = null

    fun cleanup() {
      if (!finished.compareAndSet(false, true)) return
      mainHandler.removeCallbacksAndMessages(null)
      try {
        ttsInstance?.stop()
        ttsInstance?.shutdown()
      } catch (_: Throwable) {}
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
          @Suppress("DEPRECATION") audioManager.abandonAudioFocus(null)
        }
      } catch (_: Throwable) {}
      try {
        if (wakeLock.isHeld) wakeLock.release()
      } catch (_: Throwable) {}
      pendingResult.finish()
    }

    mainHandler.postDelayed({ cleanup() }, WAKELOCK_TIMEOUT_MS - 2_000L)

    CoroutineScope(Dispatchers.IO).launch {
      val settings =
        runCatching { SettingsPreferences(appContext).getCurrentSettings() }.getOrNull()
      val enabled = settings?.morningPanchangEnabled ?: true
      val hour = settings?.morningPanchangHour ?: 7
      val minute = settings?.morningPanchangMinute ?: 0

      if (!enabled) {
        cleanup()
        return@launch
      }

      // Immediately schedule tomorrow's morning Panchang reminder.
      PanchangAlarmScheduler(appContext).scheduleDaily(hour, minute, forceNextDay = true)

      val language = settings?.language ?: AppLanguage.MARATHI
      val userName = settings?.userName.orEmpty()
      val voiceGender = settings?.voiceGender ?: VoiceGender.FEMALE
      val preferredVoiceName = settings?.preferredVoiceName.orEmpty()

      val info = HinduPanchangEngine.forMillis(System.currentTimeMillis(), language)
      val isBirthdayToday = settings?.isBirthdayToday() == true
      val ageTurning = settings?.ageTurningToday()
      val birthdayLine =
        if (isBirthdayToday) {
          HinduPanchangEngine.formatBirthdayWishVoice(userName, ageTurning, language)
        } else {
          ""
        }
      val baseVoiceText =
        HinduPanchangEngine.formatMorningVoiceAnnouncement(
          info = info,
          userName = userName,
          language = language,
        )
      val voiceText =
        if (birthdayLine.isNotEmpty()) "$birthdayLine $baseVoiceText" else baseVoiceText

      showMorningPanchangNotification(
        context = appContext,
        language = language,
        title =
          buildString {
            if (isBirthdayToday) {
              append(
                when (language) {
                  AppLanguage.MARATHI -> "🎂 वाढदिवसाच्या शुभेच्छा • "
                  AppLanguage.HINDI -> "🎂 जन्मदिन मुबारक • "
                  AppLanguage.ENGLISH -> "🎂 Happy Birthday • "
                }
              )
            }
            append(info.vaarName)
            info.primaryBadge?.let { append(" • ").append(it) }
          },
        body = "${info.masaName} ${info.pakshaName} ${info.tithiName}\n$voiceText",
      )

      mainHandler.post {
        if (finished.get()) return@post
        val preferredEngine = VoiceSelector.preferredTtsEnginePackage(appContext)
        val initListener =
          TextToSpeech.OnInitListener { status ->
            if (status != TextToSpeech.SUCCESS) {
              cleanup()
              return@OnInitListener
            }
            val engine = ttsInstance ?: run { cleanup(); return@OnInitListener }
            val desiredLocale = VoiceSelector.targetLocaleForLanguage(language)
            var langRes = engine.setLanguage(desiredLocale)
            if (
              language == AppLanguage.ENGLISH &&
                (langRes == TextToSpeech.LANG_MISSING_DATA ||
                  langRes == TextToSpeech.LANG_NOT_SUPPORTED)
            ) {
              langRes = engine.setLanguage(Locale.ENGLISH)
            }
            val effectiveLanguage =
              if (
                language != AppLanguage.ENGLISH &&
                  (langRes == TextToSpeech.LANG_MISSING_DATA ||
                    langRes == TextToSpeech.LANG_NOT_SUPPORTED)
              ) {
                engine.setLanguage(Locale.ENGLISH)
                AppLanguage.ENGLISH
              } else {
                language
              }

            val effectiveBase =
              HinduPanchangEngine.formatMorningVoiceAnnouncement(
                info = HinduPanchangEngine.forMillis(System.currentTimeMillis(), effectiveLanguage),
                userName = userName,
                language = effectiveLanguage,
              )
            val effectiveBirthday =
              if (isBirthdayToday) {
                HinduPanchangEngine.formatBirthdayWishVoice(userName, ageTurning, effectiveLanguage)
              } else {
                ""
              }
            val finalAnnouncement =
              NaturalSpeechFormatter.smoothForSpeech(
                if (effectiveBirthday.isNotEmpty()) "$effectiveBirthday $effectiveBase"
                else effectiveBase
              )

            val alarmAttributes =
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            engine.setAudioAttributes(alarmAttributes)

            VoiceSelector.applyVoicePreference(
              engine = engine,
              targetLanguageCode = effectiveLanguage.code,
              gender = voiceGender,
              preferredVoiceName = preferredVoiceName,
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
              focusRequest =
                AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                  .setAudioAttributes(alarmAttributes)
                  .build()
                  .also { audioManager.requestAudioFocus(it) }
            } else {
              @Suppress("DEPRECATION")
              audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_ALARM,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
              )
            }

            engine.setOnUtteranceProgressListener(
              object : UtteranceProgressListener() {
                override fun onStart(id: String?) = Unit
                override fun onDone(id: String?) {
                  cleanup()
                }
                @Deprecated("Deprecated in Java")
                override fun onError(id: String?) {
                  cleanup()
                }
                override fun onError(id: String?, errorCode: Int) {
                  cleanup()
                }
              }
            )

            val params =
              Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
              }
            val res =
              engine.speak(
                finalAnnouncement,
                TextToSpeech.QUEUE_FLUSH,
                params,
                "panchang_${System.currentTimeMillis()}",
              )
            if (res == TextToSpeech.ERROR) {
              cleanup()
            }
          }
        ttsInstance =
          if (preferredEngine != null) {
            runCatching { TextToSpeech(appContext, initListener, preferredEngine) }
              .getOrElse { TextToSpeech(appContext, initListener) }
          } else {
            TextToSpeech(appContext, initListener)
          }
      }
    }
  }

  private fun showMorningPanchangNotification(
    context: Context,
    language: AppLanguage,
    title: String,
    body: String,
  ) {
    ensureChannel(context)
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      return
    }

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentIntent =
      PendingIntent.getActivity(
        context,
        NOTIFICATION_ID,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val headerPrefix =
      when (language) {
        AppLanguage.MARATHI -> "आजचे पंचांग • "
        AppLanguage.HINDI -> "आज का पंचांग • "
        AppLanguage.ENGLISH -> "Hindu Panchang • "
      }

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_today)
        .setContentTitle("$headerPrefix$title")
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setContentIntent(contentIntent)
        .build()

    NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
  }

  companion object {
    private const val TAG = "PanchangReminderRx"
    private const val WAKELOCK_TAG = "SwarVel:MorningPanchangWakeLock"
    private const val WAKELOCK_TIMEOUT_MS = 30_000L
    private const val NOTIFICATION_ID = 91_008
    const val CHANNEL_ID = "swarvel_morning_panchang"
    const val ACTION_MORNING_PANCHANG = "com.example.action.MORNING_PANCHANG_REMINDER"

    fun ensureChannel(context: Context) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager =
          context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
          val channel =
            NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.panchang_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
              )
              .apply {
                description = context.getString(R.string.panchang_channel_description)
                enableVibration(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
              }
          manager.createNotificationChannel(channel)
        }
      }
    }
  }
}
