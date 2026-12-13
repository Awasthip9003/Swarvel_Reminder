package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.TaskEntity

sealed interface ScheduleResult {
  data object Scheduled : ScheduleResult

  data object SkippedPastOrCompleted : ScheduleResult

  data object ExactAlarmPermissionRequired : ScheduleResult

  data class Failed(val error: Throwable) : ScheduleResult
}

class AlarmScheduler(private val context: Context) {

  private val alarmManager: AlarmManager =
    context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

  fun canScheduleExactAlarms(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun schedule(task: TaskEntity): ScheduleResult {
    if (task.isCompleted || task.pendingDelete || task.triggerAtMillis <= System.currentTimeMillis()) {
      cancel(task.id, task.alarmRequestCode)
      return ScheduleResult.SkippedPastOrCompleted
    }

    if (!canScheduleExactAlarms()) {
      Log.w(TAG, "Exact alarm permission not granted; cannot schedule task=${task.id}")
      return ScheduleResult.ExactAlarmPermissionRequired
    }

    val pendingIntent = buildPendingIntent(task.id, task.title, task.notes, task.alarmRequestCode)

    return try {
      alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        task.triggerAtMillis,
        pendingIntent,
      )
      Log.d(TAG, "Scheduled exact alarm for '${task.title}' at ${task.triggerAtMillis}")
      ScheduleResult.Scheduled
    } catch (se: SecurityException) {
      Log.e(TAG, "SecurityException scheduling exact alarm", se)
      ScheduleResult.ExactAlarmPermissionRequired
    } catch (t: Throwable) {
      Log.e(TAG, "Failed to schedule exact alarm", t)
      ScheduleResult.Failed(t)
    }
  }

  fun cancel(taskId: String, alarmRequestCode: Int = taskId.hashCode()) {
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ReminderReceiver.ACTION_TRIGGER_REMINDER
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        alarmRequestCode,
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  fun rescheduleAll(tasks: List<TaskEntity>): Int {
    var scheduledCount = 0
    tasks.forEach { task ->
      if (schedule(task) is ScheduleResult.Scheduled) {
        scheduledCount++
      }
    }
    return scheduledCount
  }

  private fun buildPendingIntent(
    taskId: String,
    taskTitle: String,
    taskNotes: String,
    requestCode: Int,
  ): PendingIntent {
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ReminderReceiver.ACTION_TRIGGER_REMINDER
        putExtra(ReminderReceiver.EXTRA_TASK_ID, taskId)
        putExtra(ReminderReceiver.EXTRA_TASK_TITLE, taskTitle)
        putExtra(ReminderReceiver.EXTRA_TASK_NOTES, taskNotes)
      }
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  companion object {
    private const val TAG = "AlarmScheduler"
  }
}
