package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alarm.AlarmScheduler
import com.example.alarm.ScheduleResult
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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
) {
  val filteredTasks: List<TaskEntity>
    get() =
      when (selectedFilter) {
        TaskFilter.ALL -> tasks
        TaskFilter.UPCOMING -> tasks.filter { !it.isCompleted && !it.isSkipped }
        TaskFilter.COMPLETED -> tasks.filter { it.isCompleted || it.isSkipped }
      }

  val nextUpcomingTask: TaskEntity?
    get() {
      val now = System.currentTimeMillis()
      return tasks.firstOrNull { !it.isCompleted && !it.isSkipped && it.triggerAtMillis > now }
    }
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
)

class TaskViewModel(
  private val appContext: Context,
  private val repository: TaskRepository,
  private val alarmScheduler: AlarmScheduler,
  private val newsRepository: NewsAndHistoryRepository = NewsAndHistoryRepository(),
) : ViewModel() {

  private val permissionFlow = MutableStateFlow(readPermissionState())
  private val filterFlow = MutableStateFlow(TaskFilter.ALL)
  private val isSyncingFlow = MutableStateFlow(false)
  private val bannerMessageFlow = MutableStateFlow<String?>(null)
  private val _newsUiState = MutableStateFlow(NewsUiState())
  val newsUiState: StateFlow<NewsUiState> = _newsUiState.asStateFlow()

  init {
    viewModelScope.launch {
      repository.settingsFlow
        .map { it.language }
        .distinctUntilChanged()
        .collect { lang ->
          loadDailyNews(
            language = lang,
            topic = _newsUiState.value.selectedTopic,
            forceRefresh = false,
          )
        }
    }
    loadOnThisDay(
      month = _newsUiState.value.onThisDayMonth,
      day = _newsUiState.value.onThisDayDay,
      forceRefresh = false,
    )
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
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TaskUiState(permissions = readPermissionState()),
      )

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
      if (task.isDailyRepeat && !task.isCompleted) {
        val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
        bannerMessageFlow.value = strings.dailyRolledOverMsg(task.title)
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

  fun setLanguage(language: com.example.data.AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun toggleLanguage() {
    val next =
      when (uiState.value.syncSettings.language) {
        com.example.data.AppLanguage.MARATHI -> com.example.data.AppLanguage.HINDI
        com.example.data.AppLanguage.HINDI -> com.example.data.AppLanguage.ENGLISH
        com.example.data.AppLanguage.ENGLISH -> com.example.data.AppLanguage.MARATHI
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

  fun triggerManualSync() {
    if (isSyncingFlow.value) return
    val strings = AppStrings.forLanguage(uiState.value.syncSettings.language)
    viewModelScope.launch {
      isSyncingFlow.value = true
      try {
        when (val outcome = repository.syncWithGoogleSheet()) {
          is SyncOutcome.Success ->
            bannerMessageFlow.value =
              strings.msgSyncedTasks(outcome.fetchedCount, outcome.uploadedCount)
          SyncOutcome.NotConfigured ->
            bannerMessageFlow.value = strings.msgAddSheetUrl
          is SyncOutcome.RetryableError -> {
            repository.enqueueImmediateSync(expedited = false)
            bannerMessageFlow.value = strings.msgQueuedWorkManager(outcome.message)
          }
          is SyncOutcome.PermanentError ->
            bannerMessageFlow.value = strings.msgInvalidSheetUrl(outcome.message)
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
    loadOnThisDay(month = month, day = day, forceRefresh = forceRefresh)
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
      forceRefresh = false,
    )
  }

  private fun loadDailyNews(
    language: com.example.data.AppLanguage,
    topic: NewsTopic,
    forceRefresh: Boolean,
  ) {
    viewModelScope.launch {
      _newsUiState.update { it.copy(isLoadingNews = true, newsError = null) }
      val result = newsRepository.fetchDailyNews(language, topic, forceRefresh = forceRefresh)
      result.fold(
        onSuccess = { items ->
          _newsUiState.update {
            it.copy(
              articles = items,
              isLoadingNews = false,
              newsError = null,
              lastNewsUpdatedMillis = System.currentTimeMillis(),
            )
          }
        },
        onFailure = { err ->
          _newsUiState.update {
            it.copy(
              isLoadingNews = false,
              newsError = err.message ?: "Unable to fetch news",
            )
          }
        },
      )
    }
  }

  private fun loadOnThisDay(month: Int, day: Int, forceRefresh: Boolean) {
    viewModelScope.launch {
      _newsUiState.update {
        it.copy(
          onThisDayMonth = month,
          onThisDayDay = day,
          isLoadingOnThisDay = true,
          onThisDayError = null,
        )
      }
      val result = newsRepository.fetchOnThisDay(month, day, forceRefresh = forceRefresh)
      result.fold(
        onSuccess = { feed ->
          _newsUiState.update {
            it.copy(
              onThisDayFeed = feed,
              isLoadingOnThisDay = false,
              onThisDayError = null,
            )
          }
        },
        onFailure = { err ->
          _newsUiState.update {
            it.copy(
              isLoadingOnThisDay = false,
              onThisDayError = err.message ?: "Unable to fetch history updates",
            )
          }
        },
      )
    }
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
