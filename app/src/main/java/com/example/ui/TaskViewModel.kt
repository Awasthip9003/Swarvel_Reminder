package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmScheduler
import com.example.alarm.ScheduleResult
import com.example.data.AppLanguage
import com.example.data.BackgroundSyncState
import com.example.data.BackgroundSyncStatus
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneyTransactionEntity
import com.example.data.MoneyTransactionType
import com.example.data.SyncOutcome
import com.example.data.SyncSettings
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.TaskRepository
import com.example.news.NewsAndHistoryRepository
import com.example.news.NewsArticle
import com.example.news.NewsTopic
import com.example.news.OnThisDayFeed
import java.util.Calendar
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class TaskFilter {
  ALL,
  UPCOMING,
  COMPLETED,
}

data class PermissionState(
  val hasNotificationPermission: Boolean = true,
  val canScheduleExactAlarms: Boolean = true,
)

data class TaskUiState(
  val tasks: List<TaskEntity> = emptyList(),
  val moneyLoans: List<MoneyLoanEntity> = emptyList(),
  val moneyTransactions: List<MoneyTransactionEntity> = emptyList(),
  val syncSettings: SyncSettings = SyncSettings(),
  val isSettingsLoaded: Boolean = false,
  val permissions: PermissionState = PermissionState(),
  val selectedFilter: TaskFilter = TaskFilter.ALL,
  val isSyncing: Boolean = false,
  val statusBannerMessage: String? = null,
  val backgroundSyncState: BackgroundSyncState = BackgroundSyncState(),
  val pendingSyncCount: Int = 0,
  val currentTimeMillis: Long = System.currentTimeMillis(),
  val isOnline: Boolean = true,
  val lastFullSyncMillis: Long = 0L,
  val undoableTaskSnapshot: TaskEntity? = null,
) {
  val filteredTasks: List<TaskEntity>
    get() =
      when (selectedFilter) {
        TaskFilter.ALL -> tasks
        TaskFilter.UPCOMING -> tasks.filter { !it.isCompleted && !it.isSkipped }
        TaskFilter.COMPLETED -> tasks.filter { it.isCompleted || it.isSkipped }
      }

  val nextUpcomingTask: TaskEntity?
    get() = tasks.firstOrNull { !it.isCompleted && !it.isSkipped && it.triggerAtMillis > currentTimeMillis }

  val pendingMoneyLoans: List<MoneyLoanEntity>
    get() = moneyLoans.filter { !it.isReturned }

  val totalMoneyGivenPending: Double
    get() = moneyLoans.filter { !it.isReturned }.sumOf { it.amountRupees }
}

data class NewsUiState(
  val selectedTopic: NewsTopic = NewsTopic.TOP_HEADLINES,
  val articles: List<NewsArticle> = emptyList(),
  val isLoadingNews: Boolean = false,
  val newsError: String? = null,
  val lastNewsUpdatedMillis: Long = 0L,
  val onThisDayMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
  val onThisDayDay: Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH),
  val onThisDayFeed: OnThisDayFeed? = null,
  val isLoadingOnThisDay: Boolean = false,
  val onThisDayError: String? = null,
  val lastOnThisDayUpdatedMillis: Long = 0L,
)

class TaskViewModel(
  private val appContext: Context,
  private val repository: TaskRepository,
  private val alarmScheduler: AlarmScheduler,
  private val newsRepository: NewsAndHistoryRepository = NewsAndHistoryRepository(),
) : ViewModel() {

  private val connectivityManager: ConnectivityManager? =
    appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
  private val permissionFlow = MutableStateFlow(readPermissionState())
  private val filterFlow = MutableStateFlow(TaskFilter.ALL)
  private val isSyncingFlow = MutableStateFlow(false)
  private val bannerMessageFlow = MutableStateFlow<String?>(null)
  private val undoableTaskSnapshotFlow = MutableStateFlow<TaskEntity?>(null)
  private val currentTimeMillisFlow = MutableStateFlow(System.currentTimeMillis())
  private val isOnlineFlow = MutableStateFlow(checkIsOnline())
  private val lastFullSyncMillisFlow = MutableStateFlow(0L)
  private val _newsUiState = MutableStateFlow(NewsUiState())
  val newsUiState: StateFlow<NewsUiState> = _newsUiState.asStateFlow()

  private val currentLanguageFlow = MutableStateFlow(AppLanguage.MARATHI)
  private var lastKnownDayKey: Int = dayKeyFor(System.currentTimeMillis())
  private var lastAppOpenSyncMillis: Long = 0L
  private var isNetworkCallbackRegistered = false
  private val fullSyncMutex = Mutex()

  private val networkCallback =
    object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        val wasOffline = !isOnlineFlow.value
        val onlineNow = checkIsOnline()
        isOnlineFlow.value = onlineNow
        if (wasOffline && onlineNow) {
          viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            if (settings.internetAutoSyncAllowed) {
              lastAppOpenSyncMillis = System.currentTimeMillis()
              synchronizeAllData(forceRefresh = true, showCompletionBanner = false)
            }
          }
        }
      }

      override fun onLost(network: Network) {
        isOnlineFlow.value = checkIsOnline()
      }

      override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
        val hasInternet =
          networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val wasOffline = !isOnlineFlow.value
        isOnlineFlow.value = hasInternet
        if (wasOffline && hasInternet) {
          viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            if (settings.internetAutoSyncAllowed) {
              lastAppOpenSyncMillis = System.currentTimeMillis()
              synchronizeAllData(forceRefresh = true, showCompletionBanner = false)
            }
          }
        }
      }
    }

  init {
    runCatching {
      connectivityManager?.registerDefaultNetworkCallback(networkCallback)
      isNetworkCallbackRegistered = true
    }

    // Keep lastFullSyncMillis synchronized with background morning WorkManager & Sheet syncs.
    viewModelScope.launch {
      repository.settingsFlow.collect { settings ->
        val latest = maxOf(settings.lastSyncMillis, settings.lastMorningSyncMillis)
        if (latest > lastFullSyncMillisFlow.value) {
          lastFullSyncMillisFlow.value = latest
        }
      }
    }

    // Keep any placed Home screen widget updated whenever reminders change.
    viewModelScope.launch {
      repository.tasksFlow.collect {
        com.example.widget.SmaranHomeWidgetProvider.requestRefresh(appContext)
      }
    }

    // Preload any disk-cached morning News & Dinvishesh immediately so background updates appear instantly.
    viewModelScope.launch {
      val settings = repository.settingsFlow.first()
      val state = _newsUiState.value
      val cachedNews = newsRepository.loadCachedNews(settings.language, state.selectedTopic)
      val cachedOtd =
        newsRepository.loadCachedOnThisDay(state.onThisDayMonth, state.onThisDayDay, settings.language)
      if (cachedNews != null || cachedOtd != null) {
        _newsUiState.update { current ->
          current.copy(
            articles = if (current.articles.isEmpty() && cachedNews != null) cachedNews.first else current.articles,
            lastNewsUpdatedMillis =
              maxOf(current.lastNewsUpdatedMillis, cachedNews?.second ?: 0L),
            onThisDayFeed = if (current.onThisDayFeed == null && cachedOtd != null) cachedOtd.first else current.onThisDayFeed,
            lastOnThisDayUpdatedMillis =
              maxOf(current.lastOnThisDayUpdatedMillis, cachedOtd?.second ?: 0L),
          )
        }
      }
    }

    // Live clock ticker: updates UI clock every 15 seconds and detects midnight / morning rollover.
    viewModelScope.launch {
      while (true) {
        delay(15_000L)
        tickTimeAndCheckRollover()
      }
    }

    // Periodic foreground auto-synchronization every 10 minutes when internet auto-sync is allowed.
    viewModelScope.launch {
      while (true) {
        delay(10 * 60_000L)
        val settings = repository.settingsFlow.first()
        if (settings.internetAutoSyncAllowed && isOnlineFlow.value) {
          val needMorning = settings.isMorningSyncNeededForToday()
          synchronizeAllData(forceRefresh = needMorning, showCompletionBanner = false)
        }
      }
    }

    // React to language changes by swapping cached items and synchronizing all internet data in the chosen language.
    viewModelScope.launch {
      repository.settingsFlow
        .map { it.language }
        .distinctUntilChanged()
        .collect { lang ->
          currentLanguageFlow.value = lang
          val current = _newsUiState.value
          val cachedNews = newsRepository.loadCachedNews(lang, current.selectedTopic)
          val cachedOtd =
            newsRepository.loadCachedOnThisDay(current.onThisDayMonth, current.onThisDayDay, lang)
          _newsUiState.update { state ->
            state.copy(
              articles = cachedNews?.first.orEmpty(),
              isLoadingNews = false,
              lastNewsUpdatedMillis = cachedNews?.second ?: 0L,
              newsError = null,
              onThisDayFeed = cachedOtd?.first,
              isLoadingOnThisDay = false,
              lastOnThisDayUpdatedMillis = cachedOtd?.second ?: 0L,
              onThisDayError = null,
            )
          }
          val settings = repository.settingsFlow.first()
          if (settings.internetAutoSyncAllowed) {
            val needRefresh =
              settings.isMorningSyncNeededForToday() || cachedNews == null || cachedOtd == null
            synchronizeAllData(forceRefresh = needRefresh, showCompletionBanner = false)
          }
        }
    }
  }

  override fun onCleared() {
    if (isNetworkCallbackRegistered) {
      runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
      isNetworkCallbackRegistered = false
    }
    super.onCleared()
  }

  val uiState: StateFlow<TaskUiState> =
    combine(
        repository.tasksFlow,
        repository.settingsFlow,
        permissionFlow,
        filterFlow,
        isSyncingFlow,
        bannerMessageFlow,
        repository.backgroundSyncStateFlow,
        repository.pendingSyncCountFlow,
        currentTimeMillisFlow,
        isOnlineFlow,
        lastFullSyncMillisFlow,
        repository.moneyLoansFlow,
        repository.moneyTransactionsFlow,
        undoableTaskSnapshotFlow,
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val manualSyncing = values[4] as Boolean
        val bgState = values[6] as BackgroundSyncState
        TaskUiState(
          tasks = values[0] as List<TaskEntity>,
          moneyLoans = values[11] as List<MoneyLoanEntity>,
          moneyTransactions = values[12] as List<MoneyTransactionEntity>,
          syncSettings = values[1] as SyncSettings,
          isSettingsLoaded = true,
          permissions = values[2] as PermissionState,
          selectedFilter = values[3] as TaskFilter,
          isSyncing = manualSyncing || bgState.status == BackgroundSyncStatus.RUNNING,
          statusBannerMessage = values[5] as String?,
          backgroundSyncState = bgState,
          pendingSyncCount = values[7] as Int,
          currentTimeMillis = values[8] as Long,
          isOnline = values[9] as Boolean,
          lastFullSyncMillis = values[10] as Long,
          undoableTaskSnapshot = values[13] as TaskEntity?,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue =
          TaskUiState(
            permissions = readPermissionState(),
            currentTimeMillis = currentTimeMillisFlow.value,
            isOnline = isOnlineFlow.value,
          ),
      )

  fun onAppResumed() {
    refreshPermissions()
    tickTimeAndCheckRollover()
    val online = checkIsOnline()
    isOnlineFlow.value = online
    if (online) {
      viewModelScope.launch {
        val settings = repository.settingsFlow.first()
        if (settings.internetAutoSyncAllowed) {
          val now = System.currentTimeMillis()
          val shouldForceSync =
            lastAppOpenSyncMillis == 0L ||
              (now - lastAppOpenSyncMillis) >= APP_OPEN_SYNC_COOLDOWN_MS ||
              settings.isMorningSyncNeededForToday(now) ||
              _newsUiState.value.articles.isEmpty() ||
              _newsUiState.value.onThisDayFeed == null
          if (shouldForceSync) {
            lastAppOpenSyncMillis = now
            synchronizeAllData(forceRefresh = true, showCompletionBanner = false)
          }
        }
      }
    }
  }

  fun ensureOnlineContentLoaded() {
    val online = checkIsOnline()
    isOnlineFlow.value = online
    if (!online) return
    viewModelScope.launch {
      val settings = repository.settingsFlow.first()
      if (!settings.internetAutoSyncAllowed) return@launch
      val newsState = _newsUiState.value
      val needNews = newsState.articles.isEmpty() && !newsState.isLoadingNews
      val needOtd = newsState.onThisDayFeed == null && !newsState.isLoadingOnThisDay
      if (needNews || needOtd) {
        synchronizeAllData(forceRefresh = false, showCompletionBanner = false)
      }
    }
  }

  private fun tickTimeAndCheckRollover() {
    val now = System.currentTimeMillis()
    currentTimeMillisFlow.value = now
    val newDayKey = dayKeyFor(now)
    if (newDayKey != lastKnownDayKey) {
      lastKnownDayKey = newDayKey
      val cal = Calendar.getInstance().apply { timeInMillis = now }
      val newMonth = cal.get(Calendar.MONTH) + 1
      val newDay = cal.get(Calendar.DAY_OF_MONTH)
      _newsUiState.update { it.copy(onThisDayMonth = newMonth, onThisDayDay = newDay) }
      viewModelScope.launch {
        val settings = repository.settingsFlow.first()
        if (settings.internetAutoSyncAllowed && isOnlineFlow.value) {
          synchronizeAllData(forceRefresh = true, showCompletionBanner = false)
        }
      }
    } else {
      viewModelScope.launch {
        val settings = repository.settingsFlow.first()
        if (settings.internetAutoSyncAllowed && isOnlineFlow.value && settings.isMorningSyncNeededForToday(now)) {
          synchronizeAllData(forceRefresh = true, showCompletionBanner = false)
        }
      }
    }
  }

  fun refreshPermissions() {
    val updated = readPermissionState()
    permissionFlow.value = updated
    if (updated.canScheduleExactAlarms) {
      viewModelScope.launch { repository.rescheduleAllUpcoming() }
    }
  }

  fun setFilter(filter: TaskFilter) {
    filterFlow.value = filter
  }

  fun clearBannerMessage() {
    bannerMessageFlow.value = null
    undoableTaskSnapshotFlow.value = null
  }

  fun showMessage(message: String) {
    undoableTaskSnapshotFlow.value = null
    bannerMessageFlow.value = message
  }

  fun saveTask(
    existingId: String?,
    title: String,
    notes: String,
    triggerAtMillis: Long,
    category: TaskCategory = TaskCategory.inferFromText("$title $notes"),
    isDailyRepeat: Boolean = false,
  ) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    if (title.isBlank()) {
      bannerMessageFlow.value = strings.msgEnterTaskName
      return
    }
    viewModelScope.launch {
      when (
        repository.saveTask(
          existingId = existingId,
          title = title,
          notes = notes,
          triggerAtMillis = triggerAtMillis,
          category = category,
          isDailyRepeat = isDailyRepeat,
        )
      ) {
        ScheduleResult.Scheduled ->
          bannerMessageFlow.value = strings.msgAlarmScheduled(title)
        ScheduleResult.ExactAlarmPermissionRequired ->
          bannerMessageFlow.value = strings.msgExactAlarmPermNeeded
        ScheduleResult.SkippedPastOrCompleted ->
          bannerMessageFlow.value = strings.msgPastTimeSaved
        is ScheduleResult.Failed ->
          bannerMessageFlow.value = strings.msgAlarmScheduleIssue
      }
    }
  }

  fun toggleTaskCompletion(task: TaskEntity) {
    viewModelScope.launch {
      repository.toggleTaskCompletion(task)
      val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
      if (task.isDailyRepeat && !task.isCompleted) {
        undoableTaskSnapshotFlow.value = null
        bannerMessageFlow.value = strings.dailyRolledOverMsg(task.title)
      } else if (!task.isCompleted) {
        undoableTaskSnapshotFlow.value = task
        bannerMessageFlow.value = strings.completedHistoryBanner(task.title)
      } else {
        undoableTaskSnapshotFlow.value = null
      }
    }
  }

  fun snoozeTask(task: TaskEntity, minutes: Int = 10) {
    viewModelScope.launch {
      repository.snoozeTask(task, minutes)
      val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
      undoableTaskSnapshotFlow.value = task
      bannerMessageFlow.value = strings.snoozedBanner(task.title, minutes)
    }
  }

  fun skipTask(task: TaskEntity) {
    viewModelScope.launch {
      repository.skipTask(task)
      val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
      if (task.isDailyRepeat) {
        undoableTaskSnapshotFlow.value = null
        bannerMessageFlow.value = strings.dailyRolledOverMsg(task.title)
      } else {
        undoableTaskSnapshotFlow.value = task
        bannerMessageFlow.value = strings.skippedBanner(task.title)
      }
    }
  }

  fun undoLastTaskAction() {
    val snapshot = undoableTaskSnapshotFlow.value ?: return
    undoableTaskSnapshotFlow.value = null
    bannerMessageFlow.value = null
    viewModelScope.launch {
      repository.restoreTaskSnapshot(snapshot)
    }
  }

  fun restoreTask(task: TaskEntity) {
    viewModelScope.launch { repository.restoreTask(task) }
  }

  fun deleteTask(task: TaskEntity) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      repository.deleteTask(task)
      bannerMessageFlow.value = strings.msgTaskRemoved(task.title)
    }
  }

  fun saveMoneyLoan(
    existingId: String?,
    personName: String,
    phoneNumber: String,
    amountRupees: Double,
    notes: String,
    givenAtMillis: Long,
    dueAtMillis: Long,
    reminderEnabled: Boolean,
    onSaved: (MoneyLoanEntity) -> Unit = {},
  ) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    if (personName.isBlank() || amountRupees <= 0.0) {
      bannerMessageFlow.value = strings.moneyValidationMsg
      return
    }
    viewModelScope.launch {
      val outcome =
        repository.saveMoneyLoan(
          existingId = existingId,
          personName = personName,
          phoneNumber = phoneNumber,
          amountRupees = amountRupees,
          notes = notes,
          givenAtMillis = givenAtMillis,
          dueAtMillis = dueAtMillis,
          reminderEnabled = reminderEnabled,
        )
      val formattedAmt = MoneyLoanSmsHelper.formatRupees(outcome.loan.amountRupees)
      bannerMessageFlow.value =
        if (outcome.scheduleResult == ScheduleResult.ExactAlarmPermissionRequired) {
          strings.msgExactAlarmPermNeeded
        } else {
          strings.moneySavedMsg(formattedAmt, outcome.loan.personName)
        }
      onSaved(outcome.loan)
    }
  }

  fun toggleMoneyLoanReturned(loan: MoneyLoanEntity) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      val updated = repository.toggleMoneyLoanReturned(loan)
      bannerMessageFlow.value =
        if (updated.isReturned) strings.moneyReturnedMsg(updated.personName)
        else strings.moneyReopenedMsg(updated.personName)
    }
  }

  fun deleteMoneyLoan(loan: MoneyLoanEntity) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      repository.deleteMoneyLoan(loan)
      bannerMessageFlow.value = strings.moneyDeletedMsg(loan.personName)
    }
  }

  fun recordMoneyTransaction(
    loan: MoneyLoanEntity,
    type: MoneyTransactionType,
    amountRupees: Double,
    note: String,
    timestampMillis: Long = System.currentTimeMillis(),
    onCompleted: (MoneyLoanEntity) -> Unit = {},
  ) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    if (amountRupees <= 0.0) {
      bannerMessageFlow.value = strings.moneyValidationMsg
      return
    }
    viewModelScope.launch {
      val outcome =
        repository.recordMoneyTransaction(
          loanId = loan.id,
          type = type,
          amountRupees = amountRupees,
          note = note,
          timestampMillis = timestampMillis,
        ) ?: return@launch
      val fmtAmt = MoneyLoanSmsHelper.formatRupees(amountRupees)
      bannerMessageFlow.value =
        if (type == MoneyTransactionType.GIVEN) {
          strings.khataGaveAddedMsg(fmtAmt, outcome.loan.personName)
        } else {
          if (outcome.loan.isReturned) strings.moneyReturnedMsg(outcome.loan.personName)
          else strings.khataGotRecordedMsg(fmtAmt, outcome.loan.personName)
        }
      onCompleted(outcome.loan)
    }
  }

  fun extendMoneyLoanDueDate(
    loan: MoneyLoanEntity,
    newDueAtMillis: Long,
    note: String,
    enableReminder: Boolean = true,
    onCompleted: (MoneyLoanEntity) -> Unit = {},
  ) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      val outcome =
        repository.extendMoneyLoanDueDate(
          loanId = loan.id,
          newDueAtMillis = newDueAtMillis,
          note = note,
          enableReminder = enableReminder,
        ) ?: return@launch
      bannerMessageFlow.value = strings.khataExtendedMsg(outcome.loan.personName)
      onCompleted(outcome.loan)
    }
  }

  fun saveUserProfile(
    name: String,
    birthDay: Int,
    birthMonth: Int,
    birthYear: Int,
    selectedRashiIndex: Int,
  ) {
    val clean = name.trim()
    if (clean.isBlank()) return
    viewModelScope.launch {
      repository.saveUserProfile(
        name = clean,
        birthDay = birthDay,
        birthMonth = birthMonth,
        birthYear = birthYear,
        selectedRashiIndex = selectedRashiIndex,
      )
    }
  }

  fun saveSheetSettingsAndSync(
    webAppUrl: String,
    autoSyncEnabled: Boolean,
    syncToken: String = uiState.value.syncSettings.sheetSyncToken,
  ) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      repository.saveSheetWebAppUrl(webAppUrl)
      repository.saveSheetSyncToken(syncToken)
      repository.setAutoSyncEnabled(autoSyncEnabled)
      if (webAppUrl.isNotBlank()) {
        triggerManualSync()
      } else {
        bannerMessageFlow.value = strings.msgSheetCleared
      }
    }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun setVoicePreference(
    gender: com.example.data.VoiceGender,
    preferredVoiceName: String = "",
  ) {
    viewModelScope.launch { repository.setVoicePreference(gender, preferredVoiceName) }
  }

  fun setThemeMode(themeMode: com.example.data.AppThemeMode) {
    viewModelScope.launch { repository.setThemeMode(themeMode) }
  }

  fun setMorningPanchangPreference(enabled: Boolean, hour: Int, minute: Int) {
    viewModelScope.launch {
      repository.setMorningPanchangPreference(enabled, hour, minute)
      val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
      bannerMessageFlow.value =
        if (enabled) {
          val formatted = String.format(java.util.Locale.getDefault(), "%02d:%02d", hour, minute)
          "${strings.panchangMorningAlertTitle}: $formatted"
        } else {
          strings.panchangMorningDisabledMsg
        }
    }
  }

  fun setSelectedRashiIndex(index: Int) {
    viewModelScope.launch { repository.setSelectedRashiIndex(index) }
  }

  fun saveHomePreferences(
    preferredCategories: Set<TaskCategory>,
    showSuvicharCard: Boolean,
    showSummaryMetrics: Boolean,
    showPanchangCard: Boolean,
    showRashifalCard: Boolean,
  ) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      repository.saveHomePreferences(
        preferredCategories = preferredCategories,
        showSuvicharCard = showSuvicharCard,
        showSummaryMetrics = showSummaryMetrics,
        showPanchangCard = showPanchangCard,
        showRashifalCard = showRashifalCard,
      )
      bannerMessageFlow.value = strings.prefSavedMsg
    }
  }

  fun setInternetAutoSync(allowed: Boolean, asked: Boolean = true) {
    viewModelScope.launch {
      repository.setInternetAutoSync(allowed = allowed, asked = asked)
      if (allowed) {
        repository.initializeBackgroundSync()
        synchronizeAllData(forceRefresh = true, showCompletionBanner = true)
      }
    }
  }

  fun triggerManualSync() {
    synchronizeAllData(forceRefresh = true, showCompletionBanner = true)
  }

  fun synchronizeAllData(forceRefresh: Boolean = false, showCompletionBanner: Boolean = false) {
    viewModelScope.launch {
      if (!forceRefresh && fullSyncMutex.isLocked) return@launch
      fullSyncMutex.withLock {
        val settings = repository.settingsFlow.first()
        val strings = AppStrings.forLanguage(settings.language)
        val online = checkIsOnline()
        isOnlineFlow.value = online
        if (!online) {
          if (showCompletionBanner) {
            bannerMessageFlow.value = strings.statusOffline
          }
          return@withLock
        }

        val now = System.currentTimeMillis()
        val shouldForce = forceRefresh || settings.isMorningSyncNeededForToday(now)
        isSyncingFlow.value = true
        try {
          currentTimeMillisFlow.value = now
          val selectedTopic = _newsUiState.value.selectedTopic
          val otdMonth = _newsUiState.value.onThisDayMonth
          val otdDay = _newsUiState.value.onThisDayDay

          val (newsOk, prefetchOk, otdOk, sheetOutcome) =
            coroutineScope {
              val selectedNewsDeferred = async {
                fetchDailyNewsInternal(
                  language = settings.language,
                  topic = selectedTopic,
                  forceRefresh = shouldForce,
                )
              }
              val prefetchOtherTopicsDeferred = async {
                prefetchOtherNewsTopics(
                  language = settings.language,
                  excludeTopic = selectedTopic,
                  forceRefresh = shouldForce,
                )
              }
              val otdDeferred = async {
                fetchOnThisDayInternal(
                  month = otdMonth,
                  day = otdDay,
                  language = settings.language,
                  forceRefresh = shouldForce,
                )
              }
              val sheetDeferred = async {
                if (settings.sheetWebAppUrl.isNotBlank() && (shouldForce || settings.autoSyncEnabled)) {
                  repository.syncWithGoogleSheet()
                } else {
                  SyncOutcome.NotConfigured
                }
              }
              QuadSyncResult(
                newsOk = selectedNewsDeferred.await(),
                prefetchOk = prefetchOtherTopicsDeferred.await(),
                otdOk = otdDeferred.await(),
                sheetOutcome = sheetDeferred.await(),
              )
            }

          if (newsOk || prefetchOk || otdOk || sheetOutcome is SyncOutcome.Success) {
            val finishedAt = System.currentTimeMillis()
            lastFullSyncMillisFlow.value = finishedAt
            if (shouldForce) {
              repository.markMorningSyncCompleted(finishedAt)
            }
          }
          if (showCompletionBanner) {
            when (sheetOutcome) {
              is SyncOutcome.Success ->
                bannerMessageFlow.value =
                  strings.msgSyncedTasks(sheetOutcome.fetchedCount, sheetOutcome.uploadedCount)
              SyncOutcome.NotConfigured ->
                if (newsOk || prefetchOk || otdOk) {
                  bannerMessageFlow.value = strings.msgAllDataSynced
                } else {
                  bannerMessageFlow.value = strings.newsErrorMsg
                }
              is SyncOutcome.RetryableError -> {
                repository.enqueueImmediateSync(expedited = false)
                bannerMessageFlow.value = strings.msgQueuedWorkManager(sheetOutcome.message)
              }
              is SyncOutcome.PermanentError ->
                bannerMessageFlow.value = strings.msgInvalidSheetUrl(sheetOutcome.message)
            }
          }
        } finally {
          isSyncingFlow.value = false
        }
      }
    }
  }

  private suspend fun prefetchOtherNewsTopics(
    language: AppLanguage,
    excludeTopic: NewsTopic,
    forceRefresh: Boolean,
  ): Boolean = coroutineScope {
    NewsTopic.entries
      .filter { it != excludeTopic }
      .map { topic ->
        async {
          newsRepository.fetchDailyNews(language, topic, forceRefresh = forceRefresh).isSuccess
        }
      }
      .awaitAll()
      .any { it }
  }

  private data class QuadSyncResult(
    val newsOk: Boolean,
    val prefetchOk: Boolean,
    val otdOk: Boolean,
    val sheetOutcome: SyncOutcome,
  )

  fun selectNewsTopic(topic: NewsTopic) {
    val language = uiState.value.syncSettings.language
    val cached = newsRepository.loadCachedNews(language, topic)
    _newsUiState.update {
      it.copy(
        selectedTopic = topic,
        articles = cached?.first.orEmpty(),
        lastNewsUpdatedMillis = cached?.second ?: 0L,
        newsError = null,
      )
    }
    loadDailyNews(
      language = language,
      topic = topic,
      forceRefresh = false,
    )
  }

  fun refreshDailyNews(forceRefresh: Boolean = true) {
    isOnlineFlow.value = checkIsOnline()
    loadDailyNews(
      language = uiState.value.syncSettings.language,
      topic = _newsUiState.value.selectedTopic,
      forceRefresh = forceRefresh,
    )
  }

  fun selectOnThisDayDate(month: Int, day: Int, forceRefresh: Boolean = false) {
    isOnlineFlow.value = checkIsOnline()
    val language = uiState.value.syncSettings.language
    val cached = newsRepository.loadCachedOnThisDay(month, day, language)
    _newsUiState.update { current ->
      current.copy(
        onThisDayMonth = month,
        onThisDayDay = day,
        onThisDayFeed =
          if (current.onThisDayMonth == month && current.onThisDayDay == day) {
            current.onThisDayFeed ?: cached?.first
          } else {
            cached?.first
          },
        lastOnThisDayUpdatedMillis = cached?.second ?: 0L,
        onThisDayError = null,
      )
    }
    loadOnThisDay(
      month = month,
      day = day,
      language = language,
      forceRefresh = forceRefresh,
    )
  }

  fun shiftOnThisDayDate(deltaDays: Int) {
    val cal =
      Calendar.getInstance().apply {
        set(Calendar.YEAR, 2024) // leap-safe year so Feb 29 also works cleanly
        set(Calendar.MONTH, (_newsUiState.value.onThisDayMonth - 1).coerceIn(0, 11))
        set(
          Calendar.DAY_OF_MONTH,
          _newsUiState.value.onThisDayDay.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)),
        )
        add(Calendar.DAY_OF_MONTH, deltaDays)
      }
    selectOnThisDayDate(
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
      forceRefresh = false,
    )
  }

  private fun loadDailyNews(
    language: AppLanguage,
    topic: NewsTopic,
    forceRefresh: Boolean,
  ) {
    viewModelScope.launch {
      fetchDailyNewsInternal(language = language, topic = topic, forceRefresh = forceRefresh)
    }
  }

  private suspend fun fetchDailyNewsInternal(
    language: AppLanguage,
    topic: NewsTopic,
    forceRefresh: Boolean,
  ): Boolean {
    _newsUiState.update { current ->
      if (current.selectedTopic == topic && currentLanguageFlow.value == language) {
        current.copy(isLoadingNews = true, newsError = null)
      } else {
        current
      }
    }
    val result = newsRepository.fetchDailyNews(language, topic, forceRefresh = forceRefresh)
    var succeeded = false
    result.fold(
      onSuccess = { items ->
        succeeded = true
        val now = System.currentTimeMillis()
        currentTimeMillisFlow.value = now
        _newsUiState.update { current ->
          if (current.selectedTopic == topic && currentLanguageFlow.value == language) {
            current.copy(
              articles = items,
              isLoadingNews = false,
              newsError = null,
              lastNewsUpdatedMillis = now,
            )
          } else {
            current
          }
        }
      },
      onFailure = { err ->
        val cached = newsRepository.loadCachedNews(language, topic)
        _newsUiState.update { current ->
          if (current.selectedTopic == topic && currentLanguageFlow.value == language) {
            current.copy(
              articles = if (current.articles.isEmpty() && cached != null) cached.first else current.articles,
              isLoadingNews = false,
              newsError = err.message ?: "Unable to fetch news",
            )
          } else {
            current
          }
        }
      },
    )
    return succeeded
  }

  private fun loadOnThisDay(
    month: Int,
    day: Int,
    language: AppLanguage,
    forceRefresh: Boolean,
  ) {
    viewModelScope.launch {
      fetchOnThisDayInternal(
        month = month,
        day = day,
        language = language,
        forceRefresh = forceRefresh,
      )
    }
  }

  private suspend fun fetchOnThisDayInternal(
    month: Int,
    day: Int,
    language: AppLanguage,
    forceRefresh: Boolean,
  ): Boolean {
    _newsUiState.update { current ->
      if (
        current.onThisDayMonth == month &&
          current.onThisDayDay == day &&
          currentLanguageFlow.value == language
      ) {
        current.copy(isLoadingOnThisDay = true, onThisDayError = null)
      } else {
        current
      }
    }
    val result =
      newsRepository.fetchOnThisDay(
        month = month,
        day = day,
        language = language,
        forceRefresh = forceRefresh,
      )
    var succeeded = false
    result.fold(
      onSuccess = { feed ->
        succeeded = true
        val now = System.currentTimeMillis()
        currentTimeMillisFlow.value = now
        _newsUiState.update { current ->
          if (
            current.onThisDayMonth == month &&
              current.onThisDayDay == day &&
              currentLanguageFlow.value == language
          ) {
            current.copy(
              onThisDayFeed = feed,
              isLoadingOnThisDay = false,
              onThisDayError = null,
              lastOnThisDayUpdatedMillis = now,
            )
          } else {
            current
          }
        }
      },
      onFailure = { err ->
        val cached = newsRepository.loadCachedOnThisDay(month, day, language)
        _newsUiState.update { current ->
          if (
            current.onThisDayMonth == month &&
              current.onThisDayDay == day &&
              currentLanguageFlow.value == language
          ) {
            current.copy(
              onThisDayFeed = current.onThisDayFeed ?: cached?.first,
              isLoadingOnThisDay = false,
              onThisDayError = err.message ?: "Unable to fetch history updates",
            )
          } else {
            current
          }
        }
      },
    )
    return succeeded
  }

  fun exportLocalBackup(onReady: (String, Int, Int) -> Unit, onError: () -> Unit) {
    viewModelScope.launch {
      runCatching { repository.exportLocalBackupJson() }
        .onSuccess { (json, counts) -> onReady(json, counts.first, counts.second) }
        .onFailure { onError() }
    }
  }

  fun importLocalBackup(rawJson: String) {
    viewModelScope.launch {
      val strings = AppStrings.forLanguage(repository.settingsFlow.first().language)
      val result = repository.importLocalBackupJson(rawJson)
      result
        .onSuccess { (tasks, loans) ->
          bannerMessageFlow.value = strings.backupImportSuccessMsg(tasks, loans)
        }
        .onFailure {
          bannerMessageFlow.value = strings.backupErrorMsg
        }
    }
  }

  private fun checkIsOnline(): Boolean {
    val cm = connectivityManager ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  private fun dayKeyFor(millis: Long): Int {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
  }

  private fun readPermissionState(): PermissionState {
    val hasNotifications =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
          appContext,
          Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    return PermissionState(
      hasNotificationPermission = hasNotifications,
      canScheduleExactAlarms = alarmScheduler.canScheduleExactAlarms(),
    )
  }

  private companion object {
    const val APP_OPEN_SYNC_COOLDOWN_MS = 30_000L
  }

  class Factory(
    private val appContext: Context,
    private val repository: TaskRepository,
    private val alarmScheduler: AlarmScheduler,
    private val newsRepository: NewsAndHistoryRepository = NewsAndHistoryRepository(),
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return TaskViewModel(appContext, repository, alarmScheduler, newsRepository) as T
    }
  }
}
