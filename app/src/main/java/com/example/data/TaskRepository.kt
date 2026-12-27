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
import com.example.worker.DailyMorningSyncWorker
import com.example.worker.SyncWorker
import java.io.IOException
import java.util.Calendar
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

data class MoneyLoanSaveOutcome(
  val loan: MoneyLoanEntity,
  val scheduleResult: ScheduleResult?,
)

class TaskRepository(
  private val context: Context,
  private val taskDao: TaskDao,
  private val moneyLoanDao: MoneyLoanDao,
  private val settingsPreferences: SettingsPreferences,
  private val googleSheetApi: GoogleSheetApi,
  private val alarmScheduler: AlarmScheduler,
  private val workManagerProvider: () -> WorkManager? = {
    runCatching { WorkManager.getInstance(context) }.getOrNull()
  },
) {
  private val syncMutex = Mutex()

  val tasksFlow: Flow<List<TaskEntity>> = taskDao.observeActiveTasks()
  val moneyLoansFlow: Flow<List<MoneyLoanEntity>> = moneyLoanDao.observeAllLoans()
  val moneyTransactionsFlow: Flow<List<MoneyTransactionEntity>> = moneyLoanDao.observeAllTransactions()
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
    val now = System.currentTimeMillis()
    if (task.isDailyRepeat && !task.isCompleted) {
      val logId = "${task.id}_log_${UUID.randomUUID()}"
      val historySnapshot =
        task.copy(
          id = logId,
          isCompleted = true,
          isSkipped = false,
          isDailyRepeat = false,
          isSynced = false,
          updatedAtMillis = now,
          alarmRequestCode = logId.hashCode(),
        )
      taskDao.upsert(historySnapshot)

      val nextMillis = TaskEntity.nextDailyTriggerMillis(task.triggerAtMillis)
      val updated =
        task.copy(
          triggerAtMillis = nextMillis,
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

    val markDone = !task.isCompleted
    val updated =
      task.copy(
        isCompleted = markDone,
        isSkipped = false,
        isSynced = false,
        updatedAtMillis = now,
      )
    taskDao.upsert(updated)
    val scheduleResult =
      if (updated.isCompleted) {
        alarmScheduler.cancel(updated.id, updated.alarmRequestCode)
        ScheduleResult.SkippedPastOrCompleted
      } else {
        alarmScheduler.schedule(updated)
      }
    syncLinkedMoneyLoanForTask(updated, isReturned = updated.isCompleted, now = now)
    enqueueImmediateSyncIfConfigured()
    return scheduleResult
  }

  private suspend fun syncLinkedMoneyLoanForTask(
    task: TaskEntity,
    isReturned: Boolean,
    now: Long,
  ) {
    val linkedLoan = moneyLoanDao.getLoanByLinkedTaskId(task.id) ?: return
    if (linkedLoan.isReturned != isReturned) {
      moneyLoanDao.upsert(
        linkedLoan.copy(
          isReturned = isReturned,
          returnedAtMillis = if (isReturned) now else 0L,
          updatedAtMillis = now,
        )
      )
    }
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
    val now = System.currentTimeMillis()
    if (task.isDailyRepeat) {
      val skipId = "${task.id}_skip_${UUID.randomUUID()}"
      val historySnapshot =
        task.copy(
          id = skipId,
          isSkipped = true,
          isCompleted = false,
          isDailyRepeat = false,
          isSynced = false,
          updatedAtMillis = now,
          alarmRequestCode = skipId.hashCode(),
        )
      taskDao.upsert(historySnapshot)

      val nextMillis = TaskEntity.nextDailyTriggerMillis(task.triggerAtMillis)
      val updated =
        task.copy(
          triggerAtMillis = nextMillis,
          isSkipped = false,
          isCompleted = false,
          isSynced = false,
          updatedAtMillis = now,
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
        updatedAtMillis = now,
      )
    taskDao.upsert(updated)
    alarmScheduler.cancel(updated.id, updated.alarmRequestCode)
    enqueueImmediateSyncIfConfigured()
  }

  suspend fun restoreTask(task: TaskEntity): ScheduleResult {
    val now = System.currentTimeMillis()
    val updated =
      task.copy(
        isCompleted = false,
        isSkipped = false,
        isSynced = false,
        updatedAtMillis = now,
      )
    taskDao.upsert(updated)
    val result = alarmScheduler.schedule(updated)
    syncLinkedMoneyLoanForTask(updated, isReturned = false, now = now)
    enqueueImmediateSyncIfConfigured()
    return result
  }

  suspend fun restoreTaskSnapshot(snapshot: TaskEntity): ScheduleResult {
    val now = System.currentTimeMillis()
    val restored =
      snapshot.copy(
        isSynced = false,
        pendingDelete = false,
        updatedAtMillis = now,
      )
    taskDao.upsert(restored)
    val result =
      if (!restored.isCompleted && !restored.isSkipped) {
        alarmScheduler.schedule(restored)
      } else {
        ScheduleResult.SkippedPastOrCompleted
      }
    syncLinkedMoneyLoanForTask(restored, isReturned = restored.isCompleted, now = now)
    enqueueImmediateSyncIfConfigured()
    return result
  }

  suspend fun deleteTask(task: TaskEntity) {
    alarmScheduler.cancel(task.id, task.alarmRequestCode)
    val linkedLoan = moneyLoanDao.getLoanByLinkedTaskId(task.id)
    if (linkedLoan != null) {
      moneyLoanDao.upsert(
        linkedLoan.copy(
          reminderEnabled = false,
          linkedTaskId = "",
          updatedAtMillis = System.currentTimeMillis(),
        )
      )
    }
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

  suspend fun saveMoneyLoan(
    existingId: String? = null,
    personName: String,
    phoneNumber: String,
    amountRupees: Double,
    notes: String,
    givenAtMillis: Long,
    dueAtMillis: Long,
    reminderEnabled: Boolean,
  ): MoneyLoanSaveOutcome {
    val cleanName = personName.trim()
    val cleanPhone = MoneyLoanSmsHelper.sanitizePhone(phoneNumber)
    val cleanNotes = notes.trim()
    val now = System.currentTimeMillis()
    val id = existingId ?: UUID.randomUUID().toString()
    val existing = existingId?.let { moneyLoanDao.getLoanById(it) }
    val isReturned = existing?.isReturned ?: false
    val settings = settingsPreferences.getCurrentSettings()

    var linkedTaskId = existing?.linkedTaskId.orEmpty()
    var scheduleResult: ScheduleResult? = null

    if (reminderEnabled && !isReturned) {
      if (linkedTaskId.isBlank()) {
        linkedTaskId = "money_task_$id"
      }
      val taskTitle =
        MoneyLoanSmsHelper.buildReminderTaskTitle(
          personName = cleanName,
          amountRupees = amountRupees,
          language = settings.language,
        )
      val taskNotes =
        buildString {
          if (cleanPhone.isNotBlank()) append(cleanPhone)
          if (cleanPhone.isNotBlank() && cleanNotes.isNotBlank()) append(" • ")
          if (cleanNotes.isNotBlank()) append(cleanNotes)
        }
      scheduleResult =
        saveTask(
          existingId = linkedTaskId,
          title = taskTitle,
          notes = taskNotes,
          triggerAtMillis = dueAtMillis,
          category = TaskCategory.MONEY,
          isDailyRepeat = false,
        )
      alarmScheduler.scheduleLoanHeadsUp(
        loanId = id,
        title = "${loanHeadsUpPrefix(settings.language)} $taskTitle",
        notes = taskNotes,
        dueAtMillis = dueAtMillis,
      )
    } else if (linkedTaskId.isNotBlank()) {
      val prevTask = taskDao.getTaskById(linkedTaskId)
      if (prevTask != null) {
        alarmScheduler.cancel(prevTask.id, prevTask.alarmRequestCode)
        if (settings.sheetWebAppUrl.isNotBlank() && prevTask.isSynced) {
          taskDao.upsert(prevTask.copy(pendingDelete = true, isSynced = false, updatedAtMillis = now))
          enqueueImmediateSyncIfConfigured()
        } else {
          taskDao.hardDeleteById(prevTask.id)
        }
      }
      linkedTaskId = ""
      alarmScheduler.cancelLoanHeadsUp(id)
    } else {
      alarmScheduler.cancelLoanHeadsUp(id)
    }

    val entity =
      MoneyLoanEntity(
        id = id,
        personName = cleanName,
        phoneNumber = cleanPhone,
        amountRupees = amountRupees,
        notes = cleanNotes,
        givenAtMillis = givenAtMillis,
        dueAtMillis = dueAtMillis,
        reminderEnabled = reminderEnabled,
        linkedTaskId = linkedTaskId,
        isReturned = isReturned,
        returnedAtMillis = existing?.returnedAtMillis ?: 0L,
        updatedAtMillis = now,
      )
    moneyLoanDao.upsert(entity)

    if (existing == null) {
      moneyLoanDao.upsertTransaction(
        MoneyTransactionEntity(
          id = "init_$id",
          loanId = id,
          type = MoneyTransactionType.GIVEN.name,
          amountRupees = amountRupees,
          note = cleanNotes,
          timestampMillis = givenAtMillis,
        )
      )
    } else {
      val existingTxns = moneyLoanDao.getTransactionsForLoan(id)
      if (existingTxns.isEmpty()) {
        moneyLoanDao.upsertTransaction(
          MoneyTransactionEntity(
            id = "init_$id",
            loanId = id,
            type = MoneyTransactionType.GIVEN.name,
            amountRupees = amountRupees,
            note = cleanNotes,
            timestampMillis = givenAtMillis,
          )
        )
      } else {
        val initId = "init_$id"
        val initTxn = existingTxns.firstOrNull { it.id == initId }
        val totalReceived =
          existingTxns.filter { it.transactionType == MoneyTransactionType.RECEIVED }.sumOf { it.amountRupees }
        val nonInitGiven =
          existingTxns
            .filter { it.transactionType == MoneyTransactionType.GIVEN && it.id != initId }
            .sumOf { it.amountRupees }
        if (initTxn != null) {
          val updatedInitAmount =
            when {
              totalReceived <= 0.005 && nonInitGiven <= 0.005 -> amountRupees
              !isReturned -> (amountRupees + totalReceived - nonInitGiven).coerceAtLeast(0.0)
              kotlin.math.abs(amountRupees - existing.amountRupees) < 0.005 -> initTxn.amountRupees
              else -> (amountRupees - nonInitGiven).coerceAtLeast(0.0)
            }
          moneyLoanDao.upsertTransaction(
            initTxn.copy(
              amountRupees = updatedInitAmount,
              note = cleanNotes,
              timestampMillis = givenAtMillis,
            )
          )
        }
        if (existing.dueAtMillis != dueAtMillis && dueAtMillis > existing.dueAtMillis) {
          moneyLoanDao.upsertTransaction(
            MoneyTransactionEntity(
              id = UUID.randomUUID().toString(),
              loanId = id,
              type = MoneyTransactionType.DUE_EXTENDED.name,
              amountRupees = 0.0,
              note = cleanNotes,
              timestampMillis = now,
              previousDueAtMillis = existing.dueAtMillis,
              newDueAtMillis = dueAtMillis,
            )
          )
        }
      }
    }
    return MoneyLoanSaveOutcome(loan = entity, scheduleResult = scheduleResult)
  }

  suspend fun recordMoneyTransaction(
    loanId: String,
    type: MoneyTransactionType,
    amountRupees: Double,
    note: String,
    timestampMillis: Long = System.currentTimeMillis(),
  ): MoneyLoanSaveOutcome? {
    val existing = moneyLoanDao.getLoanById(loanId) ?: return null
    if (type == MoneyTransactionType.DUE_EXTENDED || amountRupees <= 0.0) return null

    val cleanNote = note.trim()
    val now = System.currentTimeMillis()
    val existingTxns = moneyLoanDao.getTransactionsForLoan(loanId)
    if (existingTxns.isEmpty()) {
      moneyLoanDao.upsertTransaction(
        MoneyTransactionEntity(
          id = "init_${existing.id}",
          loanId = existing.id,
          type = MoneyTransactionType.GIVEN.name,
          amountRupees = existing.amountRupees,
          note = existing.notes,
          timestampMillis = existing.givenAtMillis,
        )
      )
    }

    moneyLoanDao.upsertTransaction(
      MoneyTransactionEntity(
        id = UUID.randomUUID().toString(),
        loanId = existing.id,
        type = type.name,
        amountRupees = amountRupees,
        note = cleanNote,
        timestampMillis = timestampMillis,
      )
    )

    val allTxns = moneyLoanDao.getTransactionsForLoan(loanId)
    val totalGiven =
      allTxns.filter { it.transactionType == MoneyTransactionType.GIVEN }.sumOf { it.amountRupees }
    val totalReceived =
      allTxns.filter { it.transactionType == MoneyTransactionType.RECEIVED }.sumOf { it.amountRupees }
    val remaining = (totalGiven - totalReceived).coerceAtLeast(0.0)
    val nowSettled = remaining <= 0.005
    val settings = settingsPreferences.getCurrentSettings()

    var linkedTaskId = existing.linkedTaskId
    var scheduleResult: ScheduleResult? = null

    if (nowSettled) {
      if (linkedTaskId.isNotBlank()) {
        val linkedTask = taskDao.getTaskById(linkedTaskId)
        if (linkedTask != null) {
          val taskUpdated =
            linkedTask.copy(
              isCompleted = true,
              isSkipped = false,
              isSynced = false,
              updatedAtMillis = now,
            )
          taskDao.upsert(taskUpdated)
          alarmScheduler.cancel(taskUpdated.id, taskUpdated.alarmRequestCode)
          enqueueImmediateSyncIfConfigured()
        }
      }
    } else if (existing.reminderEnabled) {
      if (linkedTaskId.isBlank()) {
        linkedTaskId = "money_task_${existing.id}"
      }
      val taskTitle =
        MoneyLoanSmsHelper.buildReminderTaskTitle(
          personName = existing.personName,
          amountRupees = remaining,
          language = settings.language,
        )
      val taskNotes =
        buildString {
          if (existing.phoneNumber.isNotBlank()) append(existing.phoneNumber)
          if (existing.phoneNumber.isNotBlank() && existing.notes.isNotBlank()) append(" • ")
          if (existing.notes.isNotBlank()) append(existing.notes)
        }
      scheduleResult =
        saveTask(
          existingId = linkedTaskId,
          title = taskTitle,
          notes = taskNotes,
          triggerAtMillis = existing.dueAtMillis,
          category = TaskCategory.MONEY,
          isDailyRepeat = false,
        )
    }

    val updatedLoan =
      existing.copy(
        amountRupees = if (nowSettled) totalGiven.coerceAtLeast(existing.amountRupees) else remaining,
        isReturned = nowSettled,
        returnedAtMillis = if (nowSettled) timestampMillis else 0L,
        linkedTaskId = linkedTaskId,
        updatedAtMillis = now,
      )
    moneyLoanDao.upsert(updatedLoan)
    return MoneyLoanSaveOutcome(loan = updatedLoan, scheduleResult = scheduleResult)
  }

  suspend fun extendMoneyLoanDueDate(
    loanId: String,
    newDueAtMillis: Long,
    note: String = "",
    enableReminder: Boolean = true,
  ): MoneyLoanSaveOutcome? {
    val existing = moneyLoanDao.getLoanById(loanId) ?: return null
    val now = System.currentTimeMillis()
    val cleanNote = note.trim()

    if (moneyLoanDao.getTransactionsForLoan(loanId).isEmpty()) {
      moneyLoanDao.upsertTransaction(
        MoneyTransactionEntity(
          id = "init_${existing.id}",
          loanId = existing.id,
          type = MoneyTransactionType.GIVEN.name,
          amountRupees = existing.amountRupees,
          note = existing.notes,
          timestampMillis = existing.givenAtMillis,
        )
      )
    }

    moneyLoanDao.upsertTransaction(
      MoneyTransactionEntity(
        id = UUID.randomUUID().toString(),
        loanId = existing.id,
        type = MoneyTransactionType.DUE_EXTENDED.name,
        amountRupees = 0.0,
        note = cleanNote,
        timestampMillis = now,
        previousDueAtMillis = existing.dueAtMillis,
        newDueAtMillis = newDueAtMillis,
      )
    )

    val allTxns = moneyLoanDao.getTransactionsForLoan(loanId)
    val totals = MoneyLoanSmsHelper.computeAccountTotals(existing.copy(isReturned = false), allTxns)
    val activeAmount =
      if (totals.pendingBalance > 0.005) totals.pendingBalance else existing.amountRupees

    val shouldRemind = existing.reminderEnabled || enableReminder
    val settings = settingsPreferences.getCurrentSettings()
    var linkedTaskId = existing.linkedTaskId
    var scheduleResult: ScheduleResult? = null

    if (shouldRemind) {
      if (linkedTaskId.isBlank()) {
        linkedTaskId = "money_task_${existing.id}"
      }
      val taskTitle =
        MoneyLoanSmsHelper.buildReminderTaskTitle(
          personName = existing.personName,
          amountRupees = activeAmount,
          language = settings.language,
        )
      val taskNotes =
        buildString {
          if (existing.phoneNumber.isNotBlank()) append(existing.phoneNumber)
          if (existing.phoneNumber.isNotBlank() && existing.notes.isNotBlank()) append(" • ")
          if (existing.notes.isNotBlank()) append(existing.notes)
        }
      scheduleResult =
        saveTask(
          existingId = linkedTaskId,
          title = taskTitle,
          notes = taskNotes,
          triggerAtMillis = newDueAtMillis,
          category = TaskCategory.MONEY,
          isDailyRepeat = false,
        )
      alarmScheduler.scheduleLoanHeadsUp(
        loanId = existing.id,
        title = "${loanHeadsUpPrefix(settings.language)} $taskTitle",
        notes = taskNotes,
        dueAtMillis = newDueAtMillis,
      )
    }

    val updatedLoan =
      existing.copy(
        amountRupees = activeAmount,
        dueAtMillis = newDueAtMillis,
        reminderEnabled = shouldRemind,
        linkedTaskId = linkedTaskId,
        isReturned = false,
        returnedAtMillis = 0L,
        updatedAtMillis = now,
      )
    moneyLoanDao.upsert(updatedLoan)
    return MoneyLoanSaveOutcome(loan = updatedLoan, scheduleResult = scheduleResult)
  }

  suspend fun toggleMoneyLoanReturned(loan: MoneyLoanEntity): MoneyLoanEntity {
    val now = System.currentTimeMillis()
    val markReturned = !loan.isReturned
    val existingTxns = moneyLoanDao.getTransactionsForLoan(loan.id)
    if (existingTxns.isEmpty()) {
      moneyLoanDao.upsertTransaction(
        MoneyTransactionEntity(
          id = "init_${loan.id}",
          loanId = loan.id,
          type = MoneyTransactionType.GIVEN.name,
          amountRupees = loan.amountRupees,
          note = loan.notes,
          timestampMillis = loan.givenAtMillis,
        )
      )
    }

    val refreshedTxns = moneyLoanDao.getTransactionsForLoan(loan.id)
    val totalGiven =
      refreshedTxns.filter { it.transactionType == MoneyTransactionType.GIVEN }.sumOf { it.amountRupees }
    val totalReceived =
      refreshedTxns.filter { it.transactionType == MoneyTransactionType.RECEIVED }.sumOf { it.amountRupees }
    val currentRemaining = (totalGiven - totalReceived).coerceAtLeast(0.0)

    var newAmountForLoan = loan.amountRupees
    if (markReturned) {
      if (currentRemaining > 0.005) {
        moneyLoanDao.upsertTransaction(
          MoneyTransactionEntity(
            id = "settle_${loan.id}_$now",
            loanId = loan.id,
            type = MoneyTransactionType.RECEIVED.name,
            amountRupees = currentRemaining,
            note = "",
            timestampMillis = now,
          )
        )
      }
      newAmountForLoan = totalGiven.coerceAtLeast(loan.amountRupees)
    } else {
      val settlementTxn =
        refreshedTxns.lastOrNull {
          it.transactionType == MoneyTransactionType.RECEIVED && it.id.startsWith("settle_")
        }
      if (settlementTxn != null) {
        moneyLoanDao.deleteTransactionById(settlementTxn.id)
        val afterDeleteReceived = (totalReceived - settlementTxn.amountRupees).coerceAtLeast(0.0)
        newAmountForLoan = (totalGiven - afterDeleteReceived).coerceAtLeast(0.0)
      } else {
        newAmountForLoan = (totalGiven - totalReceived).coerceAtLeast(0.0)
      }
    }

    val updated =
      loan.copy(
        amountRupees = newAmountForLoan,
        isReturned = markReturned,
        returnedAtMillis = if (markReturned) now else 0L,
        updatedAtMillis = now,
      )
    moneyLoanDao.upsert(updated)
    if (updated.linkedTaskId.isNotBlank()) {
      val linkedTask = taskDao.getTaskById(updated.linkedTaskId)
      if (linkedTask != null) {
        val taskUpdated =
          linkedTask.copy(
            title =
              MoneyLoanSmsHelper.buildReminderTaskTitle(
                personName = updated.personName,
                amountRupees = updated.amountRupees,
                language = settingsPreferences.getCurrentSettings().language,
              ),
            isCompleted = markReturned,
            isSkipped = false,
            isSynced = false,
            updatedAtMillis = now,
          )
        taskDao.upsert(taskUpdated)
        if (markReturned) {
          alarmScheduler.cancel(taskUpdated.id, taskUpdated.alarmRequestCode)
          alarmScheduler.cancelLoanHeadsUp(updated.id)
        } else if (updated.reminderEnabled) {
          alarmScheduler.schedule(taskUpdated)
          val lang = settingsPreferences.getCurrentSettings().language
          alarmScheduler.scheduleLoanHeadsUp(
            loanId = updated.id,
            title = "${loanHeadsUpPrefix(lang)} ${taskUpdated.title}",
            notes = taskUpdated.notes,
            dueAtMillis = updated.dueAtMillis,
          )
        }
        enqueueImmediateSyncIfConfigured()
      }
    } else if (markReturned) {
      alarmScheduler.cancelLoanHeadsUp(updated.id)
    }
    return updated
  }

  suspend fun deleteMoneyLoan(loan: MoneyLoanEntity) {
    alarmScheduler.cancelLoanHeadsUp(loan.id)
    if (loan.linkedTaskId.isNotBlank()) {
      val linkedTask = taskDao.getTaskById(loan.linkedTaskId)
      if (linkedTask != null) {
        alarmScheduler.cancel(linkedTask.id, linkedTask.alarmRequestCode)
        val settings = settingsPreferences.getCurrentSettings()
        if (settings.sheetWebAppUrl.isNotBlank() && linkedTask.isSynced) {
          taskDao.upsert(
            linkedTask.copy(
              pendingDelete = true,
              isSynced = false,
              updatedAtMillis = System.currentTimeMillis(),
            )
          )
          enqueueImmediateSyncIfConfigured()
        } else {
          taskDao.hardDeleteById(linkedTask.id)
        }
      }
    }
    moneyLoanDao.deleteTransactionsForLoan(loan.id)
    moneyLoanDao.deleteById(loan.id)
  }

  suspend fun rescheduleAllUpcoming(): Int {
    val now = System.currentTimeMillis()
    val upcoming = taskDao.getUpcomingAlarms(now)
    var count = alarmScheduler.rescheduleAll(upcoming)
    count += ensureAllLoanAlarmsScheduled(now)
    return count
  }

  suspend fun ensureAllLoanAlarmsScheduled(nowMillis: Long = System.currentTimeMillis()): Int {
    val lang = settingsPreferences.getCurrentSettings().language
    val loans = moneyLoanDao.getAllLoansSnapshot()
    var count = 0
    for (loan in loans) {
      if (loan.isReturned || !loan.reminderEnabled) {
        alarmScheduler.cancelLoanHeadsUp(loan.id)
        continue
      }
      val title =
        MoneyLoanSmsHelper.buildReminderTaskTitle(
          personName = loan.personName,
          amountRupees = loan.amountRupees,
          language = lang,
        )
      val notes =
        buildString {
          if (loan.phoneNumber.isNotBlank()) append(loan.phoneNumber)
          if (loan.phoneNumber.isNotBlank() && loan.notes.isNotBlank()) append(" • ")
          if (loan.notes.isNotBlank()) append(loan.notes)
        }
      if (
        alarmScheduler.scheduleLoanHeadsUp(
          loanId = loan.id,
          title = "${loanHeadsUpPrefix(lang)} $title",
          notes = notes,
          dueAtMillis = loan.dueAtMillis,
          nowMillis = nowMillis,
        ) is ScheduleResult.Scheduled
      ) {
        count++
      }
    }
    return count
  }

  private fun loanHeadsUpPrefix(language: AppLanguage): String =
    when (language) {
      AppLanguage.MARATHI -> "उद्या परतफेड:"
      AppLanguage.HINDI -> "कल वापसी:"
      AppLanguage.ENGLISH -> "Due tomorrow:"
    }

  suspend fun exportLocalBackupJson(): Pair<String, Pair<Int, Int>> {
    val tasks = taskDao.getAllActiveTasksSnapshot()
    val loans = moneyLoanDao.getAllLoansSnapshot()
    val txns = moneyLoanDao.getAllTransactionsSnapshot()
    val settings = settingsPreferences.getCurrentSettings()
    val json = LocalBackupManager.serialize(tasks, loans, txns, settings)
    return json to (tasks.size to loans.size)
  }

  suspend fun importLocalBackupJson(rawJson: String): Result<Pair<Int, Int>> =
    runCatching {
      val parsed = LocalBackupManager.deserialize(rawJson)
      if (parsed.tasks.isNotEmpty()) {
        taskDao.upsertAll(parsed.tasks)
      }
      for (loan in parsed.loans) {
        moneyLoanDao.upsert(loan)
      }
      for (txn in parsed.transactions) {
        moneyLoanDao.upsertTransaction(txn)
      }
      parsed.settings?.let { s ->
        settingsPreferences.saveUserProfile(
          name = s.userName,
          birthDay = s.birthDay,
          birthMonth = s.birthMonth,
          birthYear = s.birthYear,
          selectedRashiIndex = s.selectedRashiIndex,
        )
        settingsPreferences.setLanguage(s.language)
        settingsPreferences.setThemeMode(s.themeMode)
      }
      rescheduleAllUpcoming()
      parsed.tasks.size to parsed.loans.size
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

  suspend fun saveSheetSyncToken(token: String) {
    settingsPreferences.saveSheetSyncToken(token)
  }

  suspend fun setLanguage(language: AppLanguage) {
    settingsPreferences.setLanguage(language)
    com.example.widget.SmaranHomeWidgetProvider.requestRefresh(context)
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

  suspend fun setInternetAutoSync(allowed: Boolean, asked: Boolean = true) {
    settingsPreferences.setInternetAutoSync(allowed, asked)
    if (allowed) {
      scheduleDailyMorningSync()
      if (settingsPreferences.getCurrentSettings().isMorningSyncNeededForToday()) {
        enqueueMorningCatchUpSync()
      }
    } else {
      cancelDailyMorningSync()
    }
  }

  suspend fun markMorningSyncCompleted(timestampMillis: Long = System.currentTimeMillis()) {
    settingsPreferences.saveMorningSyncMillis(timestampMillis)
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

  suspend fun saveHomePreferences(
    preferredCategories: Set<TaskCategory>,
    showSuvicharCard: Boolean,
    showSummaryMetrics: Boolean,
    showPanchangCard: Boolean,
    showRashifalCard: Boolean,
  ) {
    settingsPreferences.saveHomePreferences(
      preferredCategories = preferredCategories,
      showSuvicharCard = showSuvicharCard,
      showSummaryMetrics = showSummaryMetrics,
      showPanchangCard = showPanchangCard,
      showRashifalCard = showRashifalCard,
    )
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
    scheduleDailyMorningSyncIfAllowed()
  }

  suspend fun scheduleDailyMorningSyncIfAllowed() {
    val settings = settingsPreferences.getCurrentSettings()
    if (settings.internetAutoSyncAllowed) {
      scheduleDailyMorningSync()
      if (settings.isMorningSyncNeededForToday()) {
        enqueueMorningCatchUpSync()
      }
    } else {
      cancelDailyMorningSync()
    }
  }

  fun scheduleDailyMorningSync() {
    val wm = workManagerProvider() ?: return
    scheduleDailyMorningWork(wm)
    wm.cancelUniqueWork(PERIODIC_BACKGROUND_INTERNET_WORK_NAME)
  }

  fun enqueueMorningCatchUpSync() {
    val wm = workManagerProvider() ?: return
    val constraints =
      Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
    val request =
      OneTimeWorkRequestBuilder<DailyMorningSyncWorker>()
        .addTag(TAG_MORNING_INTERNET_SYNC)
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
        .build()
    wm.enqueueUniqueWork(MORNING_CATCHUP_WORK_NAME, ExistingWorkPolicy.KEEP, request)
  }

  fun cancelDailyMorningSync() {
    val wm = workManagerProvider() ?: return
    wm.cancelUniqueWork(PERIODIC_MORNING_SYNC_WORK_NAME)
    wm.cancelUniqueWork(PERIODIC_BACKGROUND_INTERNET_WORK_NAME)
    wm.cancelUniqueWork(MORNING_CATCHUP_WORK_NAME)
  }

  fun schedulePeriodicSync() {
    val wm = workManagerProvider() ?: return
    schedulePeriodicSheetWork(wm)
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
      val syncToken = settings.sheetSyncToken.trim()
       if (url.isBlank()) {
        settingsPreferences.saveSyncError("Local mode — link a Google Sheet URL to sync")
        return@withLock SyncOutcome.NotConfigured
      }

      var uploadedCount = 0
      try {
        val pending = taskDao.getPendingSyncTasks()
        for (task in pending) {
          if (task.pendingDelete) {
            val deleteResult = googleSheetApi.deleteTask(url, task.toSheetDto(), syncToken)
            if (deleteResult.isSuccess) {
              taskDao.hardDeleteById(task.id)
              uploadedCount++
            } else {
              throw deleteResult.exceptionOrNull() ?: IOException("Failed to delete remote row")
            }
          } else {
            val uploadResult = googleSheetApi.uploadTask(url, task.toSheetDto(), syncToken)
            if (uploadResult.isSuccess) {
              taskDao.upsert(task.copy(isSynced = true))
              uploadedCount++
            } else {
              throw uploadResult.exceptionOrNull() ?: IOException("Failed to upload task")
            }
          }
        }

        val fetchResult = googleSheetApi.fetchTasks(url, syncToken)
        val remoteTasks = fetchResult.getOrElse { throw it }
        val validRemoteTasks = remoteTasks.filter { it.id.isNotBlank() && it.title.isNotBlank() }

        val mergedEntities =
          validRemoteTasks.mapNotNull { dto ->
            val local = taskDao.getTaskById(dto.id)
            val normalizedDto =
              if (dto.triggerAtMillis > 0L) dto
              else dto.copy(triggerAtMillis = local?.triggerAtMillis ?: System.currentTimeMillis())
            when {
              local == null -> TaskEntity.fromSheetDto(normalizedDto)
              local.pendingDelete -> null
              !local.isSynced && local.updatedAtMillis > normalizedDto.updatedAtMillis -> local
              else ->
                TaskEntity.fromSheetDto(normalizedDto)
                  .copy(
                    alarmRequestCode = local.alarmRequestCode,
                    isDailyRepeat = normalizedDto.isDailyRepeat || local.isDailyRepeat,
                    category =
                      if (normalizedDto.category.isNotBlank()) {
                        TaskCategory.fromStorage(
                          normalizedDto.category,
                          "${normalizedDto.title} ${normalizedDto.notes}",
                        ).name
                      } else {
                        local.category
                      },
                  )
            }
          }

        if (mergedEntities.isNotEmpty()) {
          taskDao.upsertAll(mergedEntities)
          for (ent in mergedEntities) {
            if (ent.isCompleted || ent.isSkipped || ent.pendingDelete) {
              alarmScheduler.cancel(ent.id, ent.alarmRequestCode)
            }
          }
        }

        rescheduleAllUpcoming()
        com.example.widget.SmaranHomeWidgetProvider.requestRefresh(context)

        val now = System.currentTimeMillis()
        val message =
          "Synced ${validRemoteTasks.size} sheet tasks" +
            if (uploadedCount > 0) " ($uploadedCount uploaded)" else ""
        settingsPreferences.saveSyncResult(now, message)
        return@withLock SyncOutcome.Success(
          uploadedCount = uploadedCount,
          fetchedCount = validRemoteTasks.size,
        )
      } catch (io: IOException) {
        Log.w(TAG, "Network error during Google Sheet sync", io)
        val msg = "Network unavailable — WorkManager will retry"
        settingsPreferences.saveSyncError(msg)
        return@withLock SyncOutcome.RetryableError(io.message ?: msg)
      } catch (iae: IllegalArgumentException) {
        Log.e(TAG, "Invalid Google Sheet Web App URL", iae)
        val msg = iae.message ?: "Invalid Web App URL"
        settingsPreferences.saveSyncError(msg)
        return@withLock SyncOutcome.PermanentError(msg)
      } catch (t: Throwable) {
        Log.e(TAG, "Unexpected error during Google Sheet sync", t)
        val raw = t.message.orEmpty()
        val isAuthFailure =
          raw.contains("401") ||
            raw.contains("403") ||
            raw.contains("unauthorized", ignoreCase = true) ||
            raw.contains("token", ignoreCase = true)
        val msg =
          if (isAuthFailure) {
            "Unauthorized — check your sync token"
          } else {
            raw.ifBlank { "Sync failed" }
          }
        settingsPreferences.saveSyncError(msg)
        return@withLock if (isAuthFailure) {
          SyncOutcome.PermanentError(msg)
        } else {
          SyncOutcome.RetryableError(msg)
        }
      }
    }

  companion object {
    private const val TAG = "TaskRepository"
    const val TAG_GOOGLE_SHEET_SYNC = "smaran_google_sheet_backup"
    const val PERIODIC_SYNC_WORK_NAME = "smaran_periodic_sheet_sync"
    const val IMMEDIATE_SYNC_WORK_NAME = "smaran_immediate_sheet_sync"
    const val TAG_MORNING_INTERNET_SYNC = "smaran_daily_morning_internet_sync"
    const val PERIODIC_MORNING_SYNC_WORK_NAME = "smaran_periodic_morning_internet_sync"
    const val MORNING_CATCHUP_WORK_NAME = "smaran_morning_catchup_internet_sync"
    const val MORNING_SYNC_HOUR = 5
    const val MORNING_SYNC_MINUTE = 30

    fun computeInitialDelayToMorningMillis(
      nowMillis: Long = System.currentTimeMillis(),
      targetHour: Int = MORNING_SYNC_HOUR,
      targetMinute: Int = MORNING_SYNC_MINUTE,
    ): Long {
      val target =
        Calendar.getInstance().apply {
          timeInMillis = nowMillis
          set(Calendar.HOUR_OF_DAY, targetHour.coerceIn(0, 23))
          set(Calendar.MINUTE, targetMinute.coerceIn(0, 59))
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
          if (timeInMillis <= nowMillis) {
            add(Calendar.DAY_OF_MONTH, 1)
          }
        }
      return (target.timeInMillis - nowMillis).coerceAtLeast(1_000L)
    }

    const val PERIODIC_BACKGROUND_INTERNET_WORK_NAME = "smaran_periodic_24h_internet_sync"

    fun scheduleDailyMorningWork(workManager: WorkManager) {
      val initialDelay = computeInitialDelayToMorningMillis()
      val constraints =
        Constraints.Builder()
          .setRequiredNetworkType(NetworkType.CONNECTED)
          .build()
      val request =
        PeriodicWorkRequestBuilder<DailyMorningSyncWorker>(24, TimeUnit.HOURS)
          .addTag(TAG_MORNING_INTERNET_SYNC)
          .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
          .setConstraints(constraints)
          .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
          .build()
      workManager.enqueueUniquePeriodicWork(
        PERIODIC_MORNING_SYNC_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    }

    /** Schedules a lightweight 6-hour background internet refresh so data stays fresh 24/7. */
    fun schedulePeriodicBackgroundInternetWork(workManager: WorkManager) {
      val constraints =
        Constraints.Builder()
          .setRequiredNetworkType(NetworkType.CONNECTED)
          .build()
      val request =
        PeriodicWorkRequestBuilder<DailyMorningSyncWorker>(6, TimeUnit.HOURS)
          .addTag(TAG_MORNING_INTERNET_SYNC)
          .setConstraints(constraints)
          .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
          .build()
      workManager.enqueueUniquePeriodicWork(
        PERIODIC_BACKGROUND_INTERNET_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    }

    /** Schedules 15-minute Google Sheets sync without pausing on low battery. */
    fun schedulePeriodicSheetWork(workManager: WorkManager) {
      val constraints =
        Constraints.Builder()
          .setRequiredNetworkType(NetworkType.CONNECTED)
          .build()
      val request =
        PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
          .addTag(TAG_GOOGLE_SHEET_SYNC)
          .setConstraints(constraints)
          .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
          .build()
      workManager.enqueueUniquePeriodicWork(
        PERIODIC_SYNC_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    }
  }
}
