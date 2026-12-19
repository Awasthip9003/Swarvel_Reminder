package com.example

import android.app.Application
import androidx.work.Configuration
import com.example.alarm.AlarmScheduler
import com.example.alarm.PanchangReminderReceiver
import com.example.alarm.ReminderReceiver
import com.example.data.AppDatabase
import com.example.data.SettingsPreferences
import com.example.data.TaskRepository
import com.example.network.GoogleSheetApi
import com.example.news.NewsAndHistoryRepository
import com.example.worker.SmaranWorkerFactory
import com.example.worker.SyncWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Application) {
  private val database = AppDatabase.getInstance(context)
  val settingsPreferences = SettingsPreferences(context)
  val googleSheetApi = GoogleSheetApi()
  val newsRepository = NewsAndHistoryRepository(cacheDir = context.filesDir)
  val alarmScheduler = AlarmScheduler(context)
  val taskRepository =
    TaskRepository(
      context = context,
      taskDao = database.taskDao(),
      moneyLoanDao = database.moneyLoanDao(),
      settingsPreferences = settingsPreferences,
      googleSheetApi = googleSheetApi,
      alarmScheduler = alarmScheduler,
    )
}

class SmaranApp : Application(), Configuration.Provider {
  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  lateinit var container: AppContainer
    private set

  override val workManagerConfiguration: Configuration
    get() =
      Configuration.Builder()
        .setWorkerFactory(
          SmaranWorkerFactory(
            repository = container.taskRepository,
            newsRepository = container.newsRepository,
            settingsPreferences = container.settingsPreferences,
          )
        )
        .build()

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    ReminderReceiver.ensureNotificationChannel(this)
    PanchangReminderReceiver.ensureChannel(this)
    SyncWorker.ensureSyncChannel(this)
    applicationScope.launch {
      container.taskRepository.initializeBackgroundSync()
      container.taskRepository.ensureMorningPanchangScheduled()
      container.taskRepository.ensureAllLoanAlarmsScheduled()
    }
  }
}
