package com.example.alarm

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.WorkManager
import com.example.data.AppDatabase
import com.example.data.SettingsPreferences
import com.example.data.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    if (
      action != Intent.ACTION_BOOT_COMPLETED &&
        action != AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
    ) {
      return
    }

    val appContext = context.applicationContext
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val dao = AppDatabase.getInstance(appContext).taskDao()
        val upcoming = dao.getUpcomingAlarms(System.currentTimeMillis())
        val count = AlarmScheduler(appContext).rescheduleAll(upcoming)
        val settings = SettingsPreferences(appContext).getCurrentSettings()
        if (settings.morningPanchangEnabled) {
          PanchangAlarmScheduler(appContext)
            .scheduleDaily(settings.morningPanchangHour, settings.morningPanchangMinute)
        }
        if (settings.internetAutoSyncAllowed) {
          runCatching { WorkManager.getInstance(appContext) }.getOrNull()?.let { wm ->
            TaskRepository.scheduleDailyMorningWork(wm)
          }
        }
        Log.d(TAG, "Rescheduled $count upcoming exact alarms on $action")
      } catch (t: Throwable) {
        Log.e(TAG, "Failed to reschedule alarms on $action", t)
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    private const val TAG = "BootReceiver"
  }
}
