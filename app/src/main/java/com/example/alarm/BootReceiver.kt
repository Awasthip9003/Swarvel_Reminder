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
        action != Intent.ACTION_MY_PACKAGE_REPLACED &&
        action != AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
    ) {
      return
    }

    val appContext = context.applicationContext
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val db = AppDatabase.getInstance(appContext)
        val dao = db.taskDao()
        val now = System.currentTimeMillis()
        val upcoming = dao.getUpcomingAlarms(now)
        val scheduler = AlarmScheduler(appContext)
        val count = scheduler.rescheduleAll(upcoming)
        val settings = SettingsPreferences(appContext).getCurrentSettings()
        val headsUpPrefix =
          when (settings.language) {
            com.example.data.AppLanguage.MARATHI -> "उद्या परतफेड:"
            com.example.data.AppLanguage.HINDI -> "कल वापसी:"
            com.example.data.AppLanguage.ENGLISH -> "Due tomorrow:"
          }
        db.moneyLoanDao().getAllLoansSnapshot().forEach { loan ->
          if (!loan.isReturned && loan.reminderEnabled) {
            val title =
              com.example.data.MoneyLoanSmsHelper.buildReminderTaskTitle(
                personName = loan.personName,
                amountRupees = loan.amountRupees,
                language = settings.language,
              )
            val loanNotes =
              buildString {
                if (loan.phoneNumber.isNotBlank()) append(loan.phoneNumber)
                if (loan.phoneNumber.isNotBlank() && loan.notes.isNotBlank()) append(" • ")
                if (loan.notes.isNotBlank()) append(loan.notes)
              }
            scheduler.scheduleLoanHeadsUp(
              loanId = loan.id,
              title = "$headsUpPrefix $title",
              notes = loanNotes,
              dueAtMillis = loan.dueAtMillis,
              nowMillis = now,
            )
          }
        }
        if (settings.morningPanchangEnabled) {
          PanchangAlarmScheduler(appContext)
            .scheduleDaily(settings.morningPanchangHour, settings.morningPanchangMinute)
        }
        runCatching { WorkManager.getInstance(appContext) }.getOrNull()?.let { wm ->
          if (settings.internetAutoSyncAllowed) {
            TaskRepository.scheduleDailyMorningWork(wm)
            wm.cancelUniqueWork(TaskRepository.PERIODIC_BACKGROUND_INTERNET_WORK_NAME)
          }
          if (settings.sheetWebAppUrl.isNotBlank() && settings.autoSyncEnabled) {
            TaskRepository.schedulePeriodicSheetWork(wm)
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
