package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar

class PanchangAlarmScheduler(private val context: Context) {

  private val alarmManager: AlarmManager =
    context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

  fun computeNextTriggerMillis(
    hour: Int,
    minute: Int,
    nowMillis: Long = System.currentTimeMillis(),
  ): Long {
    val target =
      Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= nowMillis + 15_000L) {
          add(Calendar.DAY_OF_MONTH, 1)
        }
      }
    return target.timeInMillis
  }

  fun scheduleDaily(hour: Int, minute: Int, forceNextDay: Boolean = false) {
    val baseNow =
      if (forceNextDay) {
        Calendar.getInstance().apply {
          set(Calendar.HOUR_OF_DAY, hour)
          set(Calendar.MINUTE, minute)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
          add(Calendar.MINUTE, 1)
        }.timeInMillis
      } else {
        System.currentTimeMillis()
      }

    val triggerMillis = computeNextTriggerMillis(hour, minute, baseNow)
    val pendingIntent = buildPendingIntent()

    try {
      val canExact =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          alarmManager.canScheduleExactAlarms()
        } else {
          true
        }
      if (canExact) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
      } else {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
      }
      Log.d(TAG, "Scheduled daily morning Panchang alarm at $hour:$minute ($triggerMillis)")
    } catch (se: SecurityException) {
      Log.w(TAG, "Exact alarm fallback to inexact morning Panchang alarm", se)
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
    } catch (t: Throwable) {
      Log.e(TAG, "Failed to schedule morning Panchang alarm", t)
    }
  }

  fun cancelDaily() {
    val intent =
      Intent(context, PanchangReminderReceiver::class.java).apply {
        action = PanchangReminderReceiver.ACTION_MORNING_PANCHANG
      }
    val existing =
      PendingIntent.getBroadcast(
        context,
        REQUEST_CODE_MORNING_PANCHANG,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (existing != null) {
      alarmManager.cancel(existing)
      existing.cancel()
    }
  }

  private fun buildPendingIntent(): PendingIntent {
    val intent =
      Intent(context, PanchangReminderReceiver::class.java).apply {
        action = PanchangReminderReceiver.ACTION_MORNING_PANCHANG
      }
    return PendingIntent.getBroadcast(
      context,
      REQUEST_CODE_MORNING_PANCHANG,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  companion object {
    private const val TAG = "PanchangAlarmScheduler"
    private const val REQUEST_CODE_MORNING_PANCHANG = 91_007
  }
}
