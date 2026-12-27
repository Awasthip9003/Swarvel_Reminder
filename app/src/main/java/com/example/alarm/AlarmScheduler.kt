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
    if (
      task.isCompleted ||
        task.isSkipped ||
        task.pendingDelete ||
        task.triggerAtMillis <= System.currentTimeMillis()
    ) {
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

  fun scheduleLoanHeadsUp(
    loanId: String,
    title: String,
    notes: String,
    dueAtMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
  ): ScheduleResult {
    val headsUpMillis = computeLoanHeadsUpTriggerMillis(dueAtMillis, nowMillis)
    if (headsUpMillis == null) {
      cancelLoanHeadsUp(loanId)
      return ScheduleResult.SkippedPastOrCompleted
    }
    if (!canScheduleExactAlarms()) {
      return ScheduleResult.ExactAlarmPermissionRequired
    }
    val requestCode = loanHeadsUpRequestCode(loanId)
    val pendingIntent =
      buildPendingIntent(
        taskId = "money_pre_$loanId",
        taskTitle = title,
        taskNotes = notes,
        requestCode = requestCode,
      )
    return try {
      alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        headsUpMillis,
        pendingIntent,
      )
      Log.d(TAG, "Scheduled loan heads-up alarm for '$title' at $headsUpMillis")
      ScheduleResult.Scheduled
    } catch (se: SecurityException) {
      ScheduleResult.ExactAlarmPermissionRequired
    } catch (t: Throwable) {
      ScheduleResult.Failed(t)
    }
  }

  fun cancelLoanHeadsUp(loanId: String) {
    cancel("money_pre_$loanId", loanHeadsUpRequestCode(loanId))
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

    fun loanHeadsUpRequestCode(loanId: String): Int = ("money_pre_$loanId").hashCode()

    /**
     * Computes a 9:00 AM reminder timestamp one calendar day before the loan due date.
     * Returns null when the due date is already within 24h (so only the main due-date alarm fires).
     */
    fun computeLoanHeadsUpTriggerMillis(
      dueAtMillis: Long,
      nowMillis: Long = System.currentTimeMillis(),
    ): Long? {
      val cal =
        java.util.Calendar.getInstance().apply {
          timeInMillis = dueAtMillis
          add(java.util.Calendar.DAY_OF_MONTH, -1)
          set(java.util.Calendar.HOUR_OF_DAY, 9)
          set(java.util.Calendar.MINUTE, 0)
          set(java.util.Calendar.SECOND, 0)
          set(java.util.Calendar.MILLISECOND, 0)
        }
      val candidate = cal.timeInMillis
      return if (candidate > nowMillis + 60_000L && candidate < dueAtMillis - 3_600_000L) {
        candidate
      } else {
        null
      }
    }
  }
}
