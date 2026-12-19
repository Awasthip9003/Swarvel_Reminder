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
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.SettingsPreferences
import com.example.data.TaskEntity
import com.example.data.VoiceGender
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent?) {
    val taskId = intent?.getStringExtra(EXTRA_TASK_ID).orEmpty()
    val taskName = intent?.getStringExtra(EXTRA_TASK_TITLE)?.ifBlank { "Task" } ?: "Task"
    val taskNotes = intent?.getStringExtra(EXTRA_TASK_NOTES).orEmpty()

    val appContext = context.applicationContext
    val pendingResult = goAsync()

    // Acquire a temporary WakeLock so CPU remains awake while TTS initializes and speaks.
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
      } catch (t: Throwable) {
        Log.w(TAG, "Error shutting down TTS", t)
      }
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
          @Suppress("DEPRECATION") audioManager.abandonAudioFocus(null)
        }
      } catch (t: Throwable) {
        Log.w(TAG, "Error abandoning audio focus", t)
      }
      try {
        if (wakeLock.isHeld) {
          wakeLock.release()
        }
      } catch (t: Throwable) {
        Log.w(TAG, "Error releasing WakeLock", t)
      }
      pendingResult.finish()
    }

    // Hard safety timeout so WakeLock and PendingResult always complete cleanly.
    mainHandler.postDelayed({ cleanup() }, WAKELOCK_TIMEOUT_MS - 2_000L)

    CoroutineScope(Dispatchers.IO).launch {
      val settings =
        runCatching { SettingsPreferences(appContext).getCurrentSettings() }
          .getOrNull()
      val selectedLanguage = settings?.language ?: AppLanguage.MARATHI
      val userName = settings?.userName.orEmpty()
      val voiceGender = settings?.voiceGender ?: VoiceGender.FEMALE
      val preferredVoiceName = settings?.preferredVoiceName.orEmpty()

      if (taskId.isNotBlank()) {
        runCatching {
          val dao = AppDatabase.getInstance(appContext).taskDao()
          val task = dao.getTaskById(taskId)
          if (task != null && task.isDailyRepeat && !task.pendingDelete) {
            val nextMillis = TaskEntity.nextDailyTriggerMillis(task.triggerAtMillis)
            val rolledTask =
              task.copy(
                triggerAtMillis = nextMillis,
                isCompleted = false,
                isSkipped = false,
                isSynced = false,
                updatedAtMillis = System.currentTimeMillis(),
              )
            dao.upsert(rolledTask)
            AlarmScheduler(appContext).schedule(rolledTask)
          }
        }
      }

      showReminderNotification(
        context = appContext,
        taskId = taskId,
        language = selectedLanguage,
        userName = userName,
        taskName = taskName,
        taskNotes = taskNotes,
        voiceGender = voiceGender,
      )

      mainHandler.post {
        if (finished.get()) return@post
        val preferredEngine = VoiceSelector.preferredTtsEnginePackage(appContext)
        val initListener =
          TextToSpeech.OnInitListener { status ->
            if (status != TextToSpeech.SUCCESS) {
              Log.e(TAG, "TextToSpeech initialization failed with status=$status")
              cleanup()
              return@OnInitListener
            }

            val engine =
              ttsInstance
                ?: run {
                  cleanup()
                  return@OnInitListener
                }

            val desiredLocale = VoiceSelector.targetLocaleForLanguage(selectedLanguage)

            var langResult = engine.setLanguage(desiredLocale)
            if (
              selectedLanguage == AppLanguage.ENGLISH &&
                (langResult == TextToSpeech.LANG_MISSING_DATA ||
                  langResult == TextToSpeech.LANG_NOT_SUPPORTED)
            ) {
              langResult = engine.setLanguage(Locale.ENGLISH)
            }
            val effectiveLanguage =
              if (
                selectedLanguage != AppLanguage.ENGLISH &&
                  (langResult == TextToSpeech.LANG_MISSING_DATA ||
                    langResult == TextToSpeech.LANG_NOT_SUPPORTED)
              ) {
                Log.w(
                  TAG,
                  "TTS unavailable for ${selectedLanguage.code} ($langResult); falling back to English",
                )
                engine.setLanguage(Locale.ENGLISH)
                AppLanguage.ENGLISH
              } else {
                selectedLanguage
              }

            val announcementText =
              NaturalSpeechFormatter.smoothForSpeech(
                AnnouncementFormatter.formatForLanguage(
                  context = appContext,
                  language = effectiveLanguage,
                  userName = userName,
                  taskName = taskName,
                  voiceGender = voiceGender,
                )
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

            val utteranceId =
              "smaran_${taskId.ifBlank { System.currentTimeMillis().toString() }}"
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
                  Log.e(TAG, "TTS utterance errorCode=$errorCode")
                  cleanup()
                }
              }
            )

            val params =
              Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_ALARM)
              }

            val speakResult =
              engine.speak(announcementText, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
            if (speakResult == TextToSpeech.ERROR) {
              Log.e(TAG, "TTS speak() returned ERROR")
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

  private fun showReminderNotification(
    context: Context,
    taskId: String,
    language: AppLanguage,
    userName: String,
    taskName: String,
    taskNotes: String,
    voiceGender: VoiceGender,
  ) {
    ensureNotificationChannel(context)

    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
    ) {
      return
    }

    val openAppIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_TASK_ID, taskId)
      }

    val contentIntent =
      PendingIntent.getActivity(
        context,
        taskId.hashCode(),
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val messageLine =
      AnnouncementFormatter.formatForLanguage(context, language, userName, taskName, voiceGender)
    val contentText =
      if (taskNotes.isNotBlank()) "$messageLine\n$taskNotes" else messageLine

    val notification =
      NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(taskName)
        .setContentText(messageLine)
        .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setContentIntent(contentIntent)
        .build()

    NotificationManagerCompat.from(context)
      .notify(taskId.ifBlank { taskName }.hashCode(), notification)
  }

  companion object {
    private const val TAG = "ReminderReceiver"
    private const val WAKELOCK_TAG = "SwarVel:VoiceReminderWakeLock"
    private const val WAKELOCK_TIMEOUT_MS = 30_000L

    const val NOTIFICATION_CHANNEL_ID = "smaran_voice_reminders"
    const val ACTION_TRIGGER_REMINDER = "com.example.action.TRIGGER_VOICE_REMINDER"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_TASK_NOTES = "extra_task_notes"

    fun ensureNotificationChannel(context: Context) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager =
          context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(NOTIFICATION_CHANNEL_ID) == null) {
          val channel =
            NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
              )
              .apply {
                description = context.getString(R.string.notification_channel_description)
                enableVibration(true)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
              }
          manager.createNotificationChannel(channel)
        }
      }
    }
  }
}
