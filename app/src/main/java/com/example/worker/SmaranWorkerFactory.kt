package com.example.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.data.SettingsPreferences
import com.example.data.TaskRepository
import com.example.news.NewsAndHistoryRepository

class SmaranWorkerFactory(
  private val repository: TaskRepository,
  private val newsRepository: NewsAndHistoryRepository,
  private val settingsPreferences: SettingsPreferences,
) : WorkerFactory() {

  override fun createWorker(
    appContext: Context,
    workerClassName: String,
    workerParameters: WorkerParameters,
  ): ListenableWorker? {
    return when (workerClassName) {
      SyncWorker::class.java.name ->
        SyncWorker(
          appContext = appContext,
          workerParams = workerParameters,
          repository = repository,
        )
      DailyMorningSyncWorker::class.java.name ->
        DailyMorningSyncWorker(
          appContext = appContext,
          workerParams = workerParameters,
          repository = repository,
          newsRepository = newsRepository,
          settingsPreferences = settingsPreferences,
        )
      else -> null
    }
  }
}
