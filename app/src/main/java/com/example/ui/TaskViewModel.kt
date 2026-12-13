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
  private val currentTimeMillisFlow = MutableStateFlow(System.currentTimeMillis())
  private val isOnlineFlow = MutableStateFlow(checkIsOnline())
  private val lastFullSyncMillisFlow = MutableStateFlow(0L)
  private val _newsUiState = MutableStateFlow(NewsUiState())
  val newsUiState: StateFlow<NewsUiState> = _newsUiState.asStateFlow()

  private var lastKnownDayKey: Int = dayKeyFor(System.currentTimeMillis())
  private var isNetworkCallbackRegistered = false

  private val networkCallback =
    object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        val wasOffline = !isOnlineFlow.value
        isOnlineFlow.value = true
        if (wasOffline) {
          viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            if (settings.internetAutoSyncAllowed) {
              val needMorning = settings.isMorningSyncNeededForToday()
              synchronizeAllData(forceRefresh = needMorning, showCompletionBanner = false)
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
              val needMorning = settings.isMorningSyncNeededForToday()
              synchronizeAllData(forceRefresh = needMorning, showCompletionBanner = false)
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

    // React to language changes by reloading both Daily News and On This Day (Dinvishesh) in the chosen language.
    viewModelScope.launch {
      repository.settingsFlow
        .map { it.language }
        .distinctUntilChanged()
        .collect { lang ->
          val settings = repository.settingsFlow.first()
          if (settings.internetAutoSyncAllowed) {
            val needMorning = settings.isMorningSyncNeededForToday()
            loadDailyNews(
              language = lang,
              topic = _newsUiState.value.selectedTopic,
              forceRefresh = needMorning,
            )
            loadOnThisDay(
              month = _newsUiState.value.onThisDayMonth,
              day = _newsUiState.value.onThisDayDay,
              language = lang,
              forceRefresh = needMorning,
            )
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
      ) { values ->
        @Suppress("UNCHECKED_CAST")
        val manualSyncing = values[4] as Boolean
        val bgState = values[6] as BackgroundSyncState
        TaskUiState(
          tasks = values[0] as List<TaskEntity>,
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
          val needMorning = settings.isMorningSyncNeededForToday()
          synchronizeAllData(forceRefresh = needMorning, showCompletionBanner = false)
        }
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
  }

  fun showMessage(message: String) {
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
        bannerMessageFlow.value = strings.dailyRolledOverMsg(task.title)
      } else if (!task.isCompleted) {
        bannerMessageFlow.value = strings.completedHistoryBanner(task.title)
      }
    }
  }

  fun snoozeTask(task: TaskEntity, minutes: Int = 10) {
    viewModelScope.launch {
      repository.snoozeTask(task, minutes)
      val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
      bannerMessageFlow.value = strings.snoozedBanner(task.title, minutes)
    }
  }

  fun skipTask(task: TaskEntity) {
    viewModelScope.launch {
      repository.skipTask(task)
      val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
      bannerMessageFlow.value =
        if (task.isDailyRepeat) strings.dailyRolledOverMsg(task.title)
        else strings.skippedBanner(task.title)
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

  fun saveUserName(name: String) {
    val clean = name.trim()
    if (clean.isBlank()) return
    viewModelScope.launch { repository.saveUserName(clean) }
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

  fun saveSheetSettingsAndSync(webAppUrl: String, autoSyncEnabled: Boolean) {
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      repository.saveSheetWebAppUrl(webAppUrl)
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

  fun toggleLanguage() {
    val next =
      when (uiState.value.syncSettings.language) {
        AppLanguage.MARATHI -> AppLanguage.HINDI
        AppLanguage.HINDI -> AppLanguage.ENGLISH
        AppLanguage.ENGLISH -> AppLanguage.MARATHI
      }
    viewModelScope.launch { repository.setLanguage(next) }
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

  fun toggleThemeMode(isCurrentlyDark: Boolean) {
    val nextMode =
      if (isCurrentlyDark) com.example.data.AppThemeMode.LIGHT
      else com.example.data.AppThemeMode.DARK
    viewModelScope.launch { repository.setThemeMode(nextMode) }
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
    if (isSyncingFlow.value) return
    viewModelScope.launch {
      synchronizeAllData(forceRefresh = true, showCompletionBanner = true)
    }
  }

  fun synchronizeAllData(forceRefresh: Boolean = false, showCompletionBanner: Boolean = false) {
    viewModelScope.launch {
      val settings = repository.settingsFlow.first()
      val strings = AppStrings.forLanguage(settings.language)
      val online = checkIsOnline()
      isOnlineFlow.value = online
      if (!online) {
        if (showCompletionBanner) {
          bannerMessageFlow.value = strings.statusOffline
        }
        return@launch
      }

      val now = System.currentTimeMillis()
      val shouldForce = forceRefresh || settings.isMorningSyncNeededForToday(now)
      if (isSyncingFlow.value && !forceRefresh) return@launch
      isSyncingFlow.value = true
      try {
        currentTimeMillisFlow.value = now
        val newsOk =
          fetchDailyNewsInternal(
            language = settings.language,
            topic = _newsUiState.value.selectedTopic,
            forceRefresh = shouldForce,
          )
        val otdOk =
          fetchOnThisDayInternal(
            month = _newsUiState.value.onThisDayMonth,
            day = _newsUiState.value.onThisDayDay,
            language = settings.language,
            forceRefresh = shouldForce,
          )

        val sheetOutcome =
          if (settings.sheetWebAppUrl.isNotBlank() && (shouldForce || settings.autoSyncEnabled)) {
            repository.syncWithGoogleSheet()
          } else {
            SyncOutcome.NotConfigured
          }

        if (newsOk || otdOk || sheetOutcome is SyncOutcome.Success) {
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
              bannerMessageFlow.value = strings.msgAllDataSynced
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

  fun selectNewsTopic(topic: NewsTopic) {
    _newsUiState.update { it.copy(selectedTopic = topic) }
    loadDailyNews(
      language = uiState.value.syncSettings.language,
      topic = topic,
      forceRefresh = false,
    )
  }

  fun refreshDailyNews(forceRefresh: Boolean = true) {
    loadDailyNews(
      language = uiState.value.syncSettings.language,
      topic = _newsUiState.value.selectedTopic,
      forceRefresh = forceRefresh,
    )
  }

  fun selectOnThisDayDate(month: Int, day: Int, forceRefresh: Boolean = false) {
    loadOnThisDay(
      month = month,
      day = day,
      language = uiState.value.syncSettings.language,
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
    loadOnThisDay(
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
      language = uiState.value.syncSettings.language,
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
    _newsUiState.update { it.copy(isLoadingNews = true, newsError = null) }
    val result = newsRepository.fetchDailyNews(language, topic, forceRefresh = forceRefresh)
    var succeeded = false
    result.fold(
      onSuccess = { items ->
        succeeded = true
        val now = System.currentTimeMillis()
        currentTimeMillisFlow.value = now
        _newsUiState.update {
          it.copy(
            articles = items,
            isLoadingNews = false,
            newsError = null,
            lastNewsUpdatedMillis = now,
          )
        }
      },
      onFailure = { err ->
        val cached = newsRepository.loadCachedNews(language, topic)
        _newsUiState.update {
          it.copy(
            articles = if (it.articles.isEmpty() && cached != null) cached.first else it.articles,
            isLoadingNews = false,
            newsError = err.message ?: "Unable to fetch news",
          )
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
    _newsUiState.update {
      it.copy(
        onThisDayMonth = month,
        onThisDayDay = day,
        isLoadingOnThisDay = true,
        onThisDayError = null,
      )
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
        _newsUiState.update {
          it.copy(
            onThisDayFeed = feed,
            isLoadingOnThisDay = false,
            onThisDayError = null,
            lastOnThisDayUpdatedMillis = now,
          )
        }
      },
      onFailure = { err ->
        val cached = newsRepository.loadCachedOnThisDay(month, day, language)
        _newsUiState.update {
          it.copy(
            onThisDayFeed = it.onThisDayFeed ?: cached?.first,
            isLoadingOnThisDay = false,
            onThisDayError = err.message ?: "Unable to fetch history updates",
          )
        }
      },
    )
    return succeeded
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
