package com.example.data

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.alarm.AlarmScheduler
import com.example.alarm.PanchangAlarmScheduler
import com.example.alarm.ScheduleResult
import com.example.network.GoogleSheetApi
import com.example.worker.SyncWorker
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SyncOutcome {
  data class Success(val uploadedCount: Int, val fetchedCount: Int) : SyncOutcome

  data object NotConfigured : SyncOutcome

  data class RetryableError(val message: String) : SyncOutcome

  data class PermanentError(val message: String) : SyncOutcome
}

enum class BackgroundSyncStatus {
  IDLE,
  QUEUED,
  RUNNING,
  SUCCEEDED,
  FAILED,
}

data class BackgroundSyncState(
  val status: BackgroundSyncStatus = BackgroundSyncStatus.IDLE,
  val isPeriodicScheduled: Boolean = false,
)

class TaskRepository(
  private val context: Context,
  private val taskDao: TaskDao,
  private val settingsPreferences: SettingsPreferences,
  private val googleSheetApi: GoogleSheetApi,
  private val alarmScheduler: AlarmScheduler,
  private val workManagerProvider: () -> WorkManager? = {
    runCatching { WorkManager.getInstance(context) }.getOrNull()
  },
) {
  private val syncMutex = Mutex()

  val tasksFlow: Flow<List<TaskEntity>> = taskDao.observeActiveTasks()
  val settingsFlow: Flow<SyncSettings> = settingsPreferences.settingsFlow
  val pendingSyncCountFlow: Flow<Int> = taskDao.observePendingSyncCount()

  val backgroundSyncStateFlow: Flow<BackgroundSyncState> =
    run {
      val wm = workManagerProvider()
      if (wm == null) {
        flowOf(BackgroundSyncState())
      } else {
        combine(
          wm.getWorkInfosForUniqueWorkFlow(IMMEDIATE_SYNC_WORK_NAME),
          wm.getWorkInfosForUniqueWorkFlow(PERIODIC_SYNC_WORK_NAME),
        ) { immediateInfos, periodicInfos ->
          val allInfos = immediateInfos + periodicInfos
          val status =
            when {
              allInfos.any { it.state == WorkInfo.State.RUNNING } -> BackgroundSyncStatus.RUNNING
              immediateInfos.any {
                it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED
              } -> BackgroundSyncStatus.QUEUED
              immediateInfos.any { it.state == WorkInfo.State.FAILED } -> BackgroundSyncStatus.FAILED
              immediateInfos.any { it.state == WorkInfo.State.SUCCEEDED } ||
                periodicInfos.any { it.state == WorkInfo.State.ENQUEUED } ->
                BackgroundSyncStatus.SUCCEEDED
              else -> BackgroundSyncStatus.IDLE
            }
          val periodicScheduled =
            periodicInfos.any {
              it.state == WorkInfo.State.ENQUEUED ||
                it.state == WorkInfo.State.RUNNING ||
                it.state == WorkInfo.State.BLOCKED
            }
          BackgroundSyncState(status = status, isPeriodicScheduled = periodicScheduled)
        }
      }
    }

  suspend fun saveTask(
    existingId: String? = null,
    title: String,
    notes: String,
    triggerAtMillis: Long,
    category: TaskCategory = TaskCategory.inferFromText("$title $notes"),
    isDailyRepeat: Boolean = false,
  ): ScheduleResult {
    val cleanTitle = title.trim()
    val cleanNotes = notes.trim()
    val now = System.currentTimeMillis()
    val id = existingId ?: UUID.randomUUID().toString()
    val existing = existingId?.let { taskDao.getTaskById(it) }

    val entity =
      TaskEntity(
        id = id,
        title = cleanTitle,
        notes = cleanNotes,
        triggerAtMillis = triggerAtMillis,
        isCompleted = false,
        isSynced = false,
        pendingDelete = false,
        updatedAtMillis = now,
        alarmRequestCode = existing?.alarmRequestCode ?: id.hashCode(),
        category = category.name,
        isSkipped = false,
        isDailyRepeat = isDailyRepeat,
      )

    taskDao.upsert(entity)
    val scheduleResult = alarmScheduler.schedule(entity)
    enqueueImmediateSyncIfConfigured()
    return scheduleResult
  }

  suspend fun toggleTaskCompletion(task: TaskEntity): ScheduleResult {
    if (task.isDailyRepeat && !task.isCompleted) {
      val nextMillis = TaskEntity.nextDailyTriggerMillis(task.triggerAtMillis)
      val updated =
        task.copy(
          triggerAtMillis = nextMillis,
          isCompleted = false,
          isSkipped = false,
          isSynced = false,
          updatedAtMillis = System.currentTimeMillis(),
        )
      taskDao.upsert(updated)
      val result = alarmScheduler.schedule(updated)
      enqueueImmediateSyncIfConfigured()
      return result
    }

    val markDone = !task.isCompleted
    val updated =
      task.copy(
        isCompleted = markDone,
        isSkipped = false,
        isSynced = false,
        updatedAtMillis = System.currentTimeMillis(),
      )
    taskDao.upsert(updated)
    val scheduleResult =
      if (updated.isCompleted) {
        alarmScheduler.cancel(updated.id, updated.alarmRequestCode)
        ScheduleResult.SkippedPastOrCompleted
      } else {
        alarmScheduler.schedule(updated)
      }
    enqueueImmediateSyncIfConfigured()
    return scheduleResult
  }

  suspend fun snoozeTask(task: TaskEntity, snoozeMinutes: Int = 10): ScheduleResult {
    val now = System.currentTimeMillis()
    val baseTime = maxOf(now, task.triggerAtMillis)
    val nextTrigger = baseTime + snoozeMinutes * 60_000L
    val updated =
      task.copy(
        triggerAtMillis = nextTrigger,
        isCompleted = false,
        isSkipped = false,
        isSynced = false,
        updatedAtMillis = now,
      )
    taskDao.upsert(updated)
    val result = alarmScheduler.schedule(updated)
    enqueueImmediateSyncIfConfigured()
    return result
  }

  suspend fun skipTask(task: TaskEntity) {
    if (task.isDailyRepeat) {
      val nextMillis = TaskEntity.nextDailyTriggerMillis(task.triggerAtMillis)
      val updated =
        task.copy(
          triggerAtMillis = nextMillis,
          isSkipped = false,
          isCompleted = false,
          isSynced = false,
          updatedAtMillis = System.currentTimeMillis(),
        )
      taskDao.upsert(updated)
      alarmScheduler.schedule(updated)
      enqueueImmediateSyncIfConfigured()
      return
    }
    val updated =
      task.copy(
        isSkipped = true,
        isCompleted = false,
        isSynced = false,
        updatedAtMillis = System.currentTimeMillis(),
      )
    taskDao.upsert(updated)
    alarmScheduler.cancel(updated.id, updated.alarmRequestCode)
    enqueueImmediateSyncIfConfigured()
  }

  suspend fun restoreTask(task: TaskEntity): ScheduleResult {
    val updated =
      task.copy(
        isCompleted = false,
        isSkipped = false,
        isSynced = false,
        updatedAtMillis = System.currentTimeMillis(),
      )
    taskDao.upsert(updated)
    val result = alarmScheduler.schedule(updated)
    enqueueImmediateSyncIfConfigured()
    return result
  }

  suspend fun deleteTask(task: TaskEntity) {
    alarmScheduler.cancel(task.id, task.alarmRequestCode)
    val settings = settingsPreferences.getCurrentSettings()
    if (settings.sheetWebAppUrl.isNotBlank() && task.isSynced) {
      taskDao.upsert(
        task.copy(
          pendingDelete = true,
          isSynced = false,
          updatedAtMillis = System.currentTimeMillis(),
        )
      )
      enqueueImmediateSyncIfConfigured()
    } else {
      taskDao.hardDeleteById(task.id)
    }
  }

  suspend fun rescheduleAllUpcoming(): Int {
    val upcoming = taskDao.getUpcomingAlarms(System.currentTimeMillis())
    return alarmScheduler.rescheduleAll(upcoming)
  }

  suspend fun saveUserName(name: String) {
    settingsPreferences.saveUserName(name)
  }

  suspend fun saveUserProfile(
    name: String,
    birthDay: Int,
    birthMonth: Int,
    birthYear: Int,
    selectedRashiIndex: Int,
  ) {
    settingsPreferences.saveUserProfile(
      name = name,
      birthDay = birthDay,
      birthMonth = birthMonth,
      birthYear = birthYear,
      selectedRashiIndex = selectedRashiIndex,
    )
  }

  suspend fun saveSheetWebAppUrl(url: String) {
    val previousUrl = settingsPreferences.getCurrentSettings().sheetWebAppUrl.trim()
    val nextUrl = url.trim()
    settingsPreferences.saveSheetWebAppUrl(nextUrl)
    if (nextUrl.isNotBlank() && nextUrl != previousUrl) {
      // Ensure existing reminders are queued for full backup to the newly linked Google Sheet.
      taskDao.markAllActiveUnsynced()
    }
  }

  suspend fun setLanguage(language: AppLanguage) {
    settingsPreferences.setLanguage(language)
  }

  suspend fun setVoicePreference(gender: VoiceGender, preferredVoiceName: String = "") {
    settingsPreferences.setVoicePreference(gender, preferredVoiceName)
  }

  suspend fun setThemeMode(themeMode: AppThemeMode) {
    settingsPreferences.setThemeMode(themeMode)
  }

  suspend fun setAutoSyncEnabled(enabled: Boolean) {
    settingsPreferences.setAutoSyncEnabled(enabled)
    val settings = settingsPreferences.getCurrentSettings()
    if (enabled && settings.sheetWebAppUrl.isNotBlank()) {
      schedulePeriodicSync()
    } else {
      cancelBackgroundSync()
    }
  }

  suspend fun setMorningPanchangPreference(enabled: Boolean, hour: Int, minute: Int) {
    settingsPreferences.setMorningPanchangPreference(enabled, hour, minute)
    val scheduler = PanchangAlarmScheduler(context)
    if (enabled) {
      scheduler.scheduleDaily(hour, minute)
    } else {
      scheduler.cancelDaily()
    }
  }

  suspend fun setSelectedRashiIndex(index: Int) {
    settingsPreferences.setSelectedRashiIndex(index)
  }

  suspend fun ensureMorningPanchangScheduled() {
    val settings = settingsPreferences.getCurrentSettings()
    val scheduler = PanchangAlarmScheduler(context)
    if (settings.morningPanchangEnabled) {
      scheduler.scheduleDaily(settings.morningPanchangHour, settings.morningPanchangMinute)
    } else {
      scheduler.cancelDaily()
    }
  }

  suspend fun initializeBackgroundSync() {
    val settings = settingsPreferences.getCurrentSettings()
    if (settings.sheetWebAppUrl.isNotBlank() && settings.autoSyncEnabled) {
      schedulePeriodicSync()
      if (taskDao.getPendingSyncTasks().isNotEmpty()) {
        enqueueImmediateSync(expedited = false)
      }
    } else {
      cancelBackgroundSync()
    }
  }

  fun schedulePeriodicSync() {
    val wm = workManagerProvider() ?: return
    val constraints =
      Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .setRequiresBatteryNotLow(true)
        .build()
    val request =
      PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
        .addTag(TAG_GOOGLE_SHEET_SYNC)
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        .build()
    wm.enqueueUniquePeriodicWork(
      PERIODIC_SYNC_WORK_NAME,
      ExistingPeriodicWorkPolicy.KEEP,
      request,
    )
  }

  fun enqueueImmediateSync(expedited: Boolean = false) {
    val wm = workManagerProvider() ?: return
    val constraints =
      Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    val builder =
      OneTimeWorkRequestBuilder<SyncWorker>()
        .addTag(TAG_GOOGLE_SHEET_SYNC)
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
    if (expedited) {
      builder.setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
    }
    wm.enqueueUniqueWork(IMMEDIATE_SYNC_WORK_NAME, ExistingWorkPolicy.REPLACE, builder.build())
  }

  fun cancelBackgroundSync() {
    val wm = workManagerProvider() ?: return
    wm.cancelUniqueWork(PERIODIC_SYNC_WORK_NAME)
    wm.cancelUniqueWork(IMMEDIATE_SYNC_WORK_NAME)
  }

  private suspend fun enqueueImmediateSyncIfConfigured() {
    val settings = settingsPreferences.getCurrentSettings()
    if (settings.sheetWebAppUrl.isNotBlank() && settings.autoSyncEnabled) {
      enqueueImmediateSync(expedited = false)
    }
  }

  suspend fun syncWithGoogleSheet(): SyncOutcome =
    syncMutex.withLock {
      val settings = settingsPreferences.getCurrentSettings()
      val url = settings.sheetWebAppUrl.trim()
      if (url.isBlank()) {
        settingsPreferences.saveSyncResult(
          System.currentTimeMillis(),
          "Local mode — link a Google Sheet URL to sync",
        )
        return@withLock SyncOutcome.NotConfigured
      }

      var uploadedCount = 0
      try {
        val pending = taskDao.getPendingSyncTasks()
        for (task in pending) {
          if (task.pendingDelete) {
            val deleteResult = googleSheetApi.deleteTask(url, task.toSheetDto())
            if (deleteResult.isSuccess) {
              taskDao.hardDeleteById(task.id)
              uploadedCount++
            } else {
              throw deleteResult.exceptionOrNull() ?: IOException("Failed to delete remote row")
            }
          } else {
            val uploadResult = googleSheetApi.uploadTask(url, task.toSheetDto())
            if (uploadResult.isSuccess) {
              taskDao.upsert(task.copy(isSynced = true))
              uploadedCount++
            } else {
              throw uploadResult.exceptionOrNull() ?: IOException("Failed to upload task")
            }
          }
        }

        val fetchResult = googleSheetApi.fetchTasks(url)
        val remoteTasks = fetchResult.getOrElse { throw it }

        val mergedEntities =
          remoteTasks.mapNotNull { dto ->
            val local = taskDao.getTaskById(dto.id)
            when {
              local == null -> TaskEntity.fromSheetDto(dto)
              local.pendingDelete -> null
              !local.isSynced && local.updatedAtMillis > dto.updatedAtMillis -> local
              else ->
                TaskEntity.fromSheetDto(dto)
                  .copy(
                    alarmRequestCode = local.alarmRequestCode,
                    isDailyRepeat = dto.isDailyRepeat || local.isDailyRepeat,
                    category =
                      if (dto.category.isNotBlank()) {
                        TaskCategory.fromStorage(dto.category, "${dto.title} ${dto.notes}").name
                      } else {
                        local.category
                      },
                  )
            }
          }

        if (mergedEntities.isNotEmpty()) {
          taskDao.upsertAll(mergedEntities)
        }

        rescheduleAllUpcoming()

        val now = System.currentTimeMillis()
        val message =
          "Synced ${remoteTasks.size} sheet tasks" +
            if (uploadedCount > 0) " ($uploadedCount uploaded)" else ""
        settingsPreferences.saveSyncResult(now, message)
        return@withLock SyncOutcome.Success(
          uploadedCount = uploadedCount,
          fetchedCount = remoteTasks.size,
        )
      } catch (io: IOException) {
        Log.w(TAG, "Network error during Google Sheet sync", io)
        val msg = "Network unavailable — WorkManager will retry"
        settingsPreferences.saveSyncResult(System.currentTimeMillis(), msg)
        return@withLock SyncOutcome.RetryableError(io.message ?: msg)
      } catch (iae: IllegalArgumentException) {
        Log.e(TAG, "Invalid Google Sheet Web App URL", iae)
        val msg = iae.message ?: "Invalid Web App URL"
        settingsPreferences.saveSyncResult(System.currentTimeMillis(), msg)
        return@withLock SyncOutcome.PermanentError(msg)
      } catch (t: Throwable) {
        Log.e(TAG, "Unexpected error during Google Sheet sync", t)
        val msg = t.message ?: "Sync failed"
        settingsPreferences.saveSyncResult(System.currentTimeMillis(), msg)
        return@withLock SyncOutcome.RetryableError(msg)
      }
    }

  companion object {
    private const val TAG = "TaskRepository"
    const val TAG_GOOGLE_SHEET_SYNC = "smaran_google_sheet_backup"
    const val PERIODIC_SYNC_WORK_NAME = "smaran_periodic_sheet_sync"
    const val IMMEDIATE_SYNC_WORK_NAME = "smaran_immediate_sheet_sync"
  }
}
