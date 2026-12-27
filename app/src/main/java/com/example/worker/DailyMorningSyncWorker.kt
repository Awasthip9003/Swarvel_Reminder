package com.example.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.SettingsPreferences
import com.example.data.SyncOutcome
import com.example.data.TaskRepository
import com.example.news.NewsAndHistoryRepository
import com.example.news.NewsTopic
import java.util.Calendar
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class DailyMorningSyncWorker(
  appContext: Context,
  workerParams: WorkerParameters,
  private val repository: TaskRepository,
  private val newsRepository: NewsAndHistoryRepository,
  private val settingsPreferences: SettingsPreferences,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    val settings = settingsPreferences.getCurrentSettings()
    if (!settings.internetAutoSyncAllowed) {
      Log.d(TAG, "Skipped daily morning internet sync: disabled by user")
      return Result.success()
    }

    val cal = Calendar.getInstance()
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)

    val anySuccess = coroutineScope {
      val newsDeferred =
        NewsTopic.entries.map { topic ->
          async {
            val result =
              newsRepository.fetchDailyNews(
                language = settings.language,
                topic = topic,
                forceRefresh = true,
              )
            if (result.isFailure) {
              Log.w(TAG, "Morning news sync failed for $topic", result.exceptionOrNull())
            }
            result.isSuccess
          }
        }

      val otdDeferred = async {
        val otdResult =
          newsRepository.fetchOnThisDay(
            month = month,
            day = day,
            language = settings.language,
            forceRefresh = true,
          )
        if (otdResult.isFailure) {
          Log.w(TAG, "Morning Dinvishesh sync failed", otdResult.exceptionOrNull())
        }
        otdResult.isSuccess
      }

      val sheetDeferred = async {
        if (settings.sheetWebAppUrl.isNotBlank() && settings.autoSyncEnabled) {
          when (val outcome = repository.syncWithGoogleSheet()) {
            is SyncOutcome.Success -> true
            is SyncOutcome.RetryableError -> {
              Log.w(TAG, "Morning Google Sheet sync retryable error: ${outcome.message}")
              false
            }
            else -> false
          }
        } else {
          false
        }
      }

      val newsResults = newsDeferred.awaitAll()
      val otdOk = otdDeferred.await()
      val sheetOk = sheetDeferred.await()
      newsResults.any { it } || otdOk || sheetOk
    }

    return if (anySuccess) {
      settingsPreferences.saveMorningSyncMillis(System.currentTimeMillis())
      Log.d(TAG, "Daily morning internet sync completed successfully")
      Result.success()
    } else if (runAttemptCount < MAX_RETRIES) {
      Log.w(TAG, "Daily morning internet sync failed all feeds; retrying (attempt=$runAttemptCount)")
      Result.retry()
    } else {
      Log.e(TAG, "Daily morning internet sync exhausted retries")
      Result.failure()
    }
  }

  companion object {
    private const val TAG = "DailyMorningSyncWorker"
    private const val MAX_RETRIES = 3
  }
}
