package com.example.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.R
import com.example.data.SyncOutcome
import com.example.data.TaskRepository

class SyncWorker(
  appContext: Context,
  workerParams: WorkerParameters,
  private val repository: TaskRepository,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun getForegroundInfo(): ForegroundInfo {
    ensureSyncChannel(applicationContext)
    val notification =
      NotificationCompat.Builder(applicationContext, SYNC_CHANNEL_ID)
        .setSmallIcon(android.R.drawable.stat_notify_sync)
        .setContentTitle(applicationContext.getString(R.string.sync_notification_title))
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()
    return ForegroundInfo(SYNC_NOTIFICATION_ID, notification)
  }

  override suspend fun doWork(): Result {
    return when (val outcome = repository.syncWithGoogleSheet()) {
      is SyncOutcome.Success -> {
        Log.d(
          TAG,
          "SyncWorker succeeded: uploaded=${outcome.uploadedCount}, fetched=${outcome.fetchedCount}",
        )
        Result.success(
          workDataOf(
            KEY_UPLOADED_COUNT to outcome.uploadedCount,
            KEY_FETCHED_COUNT to outcome.fetchedCount,
            KEY_STATUS_MESSAGE to
              "Synced ${outcome.fetchedCount} tasks (${outcome.uploadedCount} uploaded)",
          )
        )
      }
      SyncOutcome.NotConfigured -> {
        Log.d(TAG, "SyncWorker skipped: Google Sheet URL not configured")
        Result.success(
          workDataOf(
            KEY_UPLOADED_COUNT to 0,
            KEY_FETCHED_COUNT to 0,
            KEY_STATUS_MESSAGE to "Google Sheet URL not configured",
          )
        )
      }
      is SyncOutcome.RetryableError -> {
        Log.w(TAG, "SyncWorker retrying (attempt=$runAttemptCount): ${outcome.message}")
        if (runAttemptCount < MAX_RETRIES) {
          Result.retry()
        } else {
          Result.failure(workDataOf(KEY_STATUS_MESSAGE to outcome.message))
        }
      }
      is SyncOutcome.PermanentError -> {
        Log.e(TAG, "SyncWorker permanent error: ${outcome.message}")
        Result.failure(workDataOf(KEY_STATUS_MESSAGE to outcome.message))
      }
    }
  }

  companion object {
    private const val TAG = "SyncWorker"
    private const val MAX_RETRIES = 3
    private const val SYNC_CHANNEL_ID = "smaran_sheet_sync"
    private const val SYNC_NOTIFICATION_ID = 4201

    const val KEY_UPLOADED_COUNT = "uploaded_count"
    const val KEY_FETCHED_COUNT = "fetched_count"
    const val KEY_STATUS_MESSAGE = "status_message"

    fun ensureSyncChannel(context: Context) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager =
          context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(SYNC_CHANNEL_ID) == null) {
          val channel =
            NotificationChannel(
                SYNC_CHANNEL_ID,
                context.getString(R.string.sync_channel_name),
                NotificationManager.IMPORTANCE_LOW,
              )
              .apply {
                description = context.getString(R.string.sync_channel_description)
                setShowBadge(false)
              }
          manager.createNotificationChannel(channel)
        }
      }
    }
  }
}
