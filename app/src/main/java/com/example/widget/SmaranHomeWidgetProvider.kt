package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.SettingsPreferences
import com.example.panchang.HinduPanchangEngine
import com.example.ui.AppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SmaranHomeWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    val appContext = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        refreshMutex.withLock {
          updateWidgetsInternal(appContext, appWidgetManager, appWidgetIds)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    const val EXTRA_WIDGET_ACTION = "extra_widget_action"
    const val ACTION_ADD_TASK = "widget_add_task"
    const val ACTION_VOICE_ADD = "widget_voice_add"
    private val refreshMutex = Mutex()

    fun requestRefresh(context: Context) {
      val appContext = context.applicationContext
      val manager = runCatching { AppWidgetManager.getInstance(appContext) }.getOrNull() ?: return
      val ids = manager.getAppWidgetIds(ComponentName(appContext, SmaranHomeWidgetProvider::class.java))
      if (ids.isEmpty()) return
      CoroutineScope(Dispatchers.IO).launch {
        refreshMutex.withLock {
          runCatching { updateWidgetsInternal(appContext, manager, ids) }
        }
      }
    }

    private suspend fun updateWidgetsInternal(
      context: Context,
      manager: AppWidgetManager,
      appWidgetIds: IntArray,
    ) {
      val now = System.currentTimeMillis()
      val settings = runCatching { SettingsPreferences(context).getCurrentSettings() }.getOrNull()
      val language = settings?.language ?: AppLanguage.MARATHI
      val panchang = runCatching { HinduPanchangEngine.forMillis(now, language) }.getOrNull()
      val upcoming =
        runCatching { AppDatabase.getInstance(context).taskDao().getUpcomingAlarms(now) }
          .getOrDefault(emptyList())

      val strings = AppStrings.forLanguage(language)
      val timeFmt = SimpleDateFormat("h:mm a", language.toLocale())
      val updatedLabel = strings.lastUpdatedLabel(timeFmt.format(Date(now)))
      val nextTaskText =
        if (upcoming.isNotEmpty()) {
          val first = upcoming.first()
          val countSuffix =
            if (upcoming.size > 1) " (+${upcoming.size - 1})" else ""
          "${timeFmt.format(Date(first.triggerAtMillis))} • ${first.title}$countSuffix"
        } else {
          when (language) {
            AppLanguage.MARATHI -> "सध्या कोणतेही आगामी काम नाही"
            AppLanguage.HINDI -> "अभी कोई आगामी कार्य नहीं है"
            AppLanguage.ENGLISH -> "No upcoming reminders right now"
          }
        }
      val addBtnLabel =
        when (language) {
          AppLanguage.MARATHI -> "+ काम जोडा"
          AppLanguage.HINDI -> "+ काम जोड़ें"
          AppLanguage.ENGLISH -> "+ Add Task"
        }
      val voiceBtnLabel =
        when (language) {
          AppLanguage.MARATHI -> "बोलून जोडा"
          AppLanguage.HINDI -> "बोलकर जोड़ें"
          AppLanguage.ENGLISH -> "Voice Add"
        }

      for (widgetId in appWidgetIds) {
        val views = RemoteViews(context.packageName, R.layout.widget_smaran_home)
        views.setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
        views.setTextViewText(R.id.widget_tithi, panchang?.tithiName.orEmpty())
        views.setTextViewText(R.id.widget_next_task, nextTaskText)
        views.setTextViewText(R.id.widget_updated_at, updatedLabel)
        views.setTextViewText(R.id.widget_btn_add, addBtnLabel)
        views.setTextViewText(R.id.widget_btn_voice, voiceBtnLabel)
        views.setContentDescription(R.id.widget_btn_add, addBtnLabel)
        views.setContentDescription(R.id.widget_btn_voice, voiceBtnLabel)

        val openAppIntent =
          PendingIntent.getActivity(
            context,
            widgetId * 10 + 1,
            Intent(context, MainActivity::class.java).apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
          )
        val addIntent =
          PendingIntent.getActivity(
            context,
            widgetId * 10 + 2,
            Intent(context, MainActivity::class.java).apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
              putExtra(EXTRA_WIDGET_ACTION, ACTION_ADD_TASK)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
          )
        val voiceIntent =
          PendingIntent.getActivity(
            context,
            widgetId * 10 + 3,
            Intent(context, MainActivity::class.java).apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
              putExtra(EXTRA_WIDGET_ACTION, ACTION_VOICE_ADD)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
          )

        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent)
        views.setOnClickPendingIntent(R.id.widget_btn_add, addIntent)
        views.setOnClickPendingIntent(R.id.widget_btn_voice, voiceIntent)

        manager.updateAppWidget(widgetId, views)
      }
    }
  }
}
