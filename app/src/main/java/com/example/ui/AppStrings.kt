package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.data.AppLanguage

@Immutable
interface UiStrings {
  val appTitle: String
  val appSubtitle: String
  val syncNowDesc: String
  val settingsDesc: String
  val newReminder: String
  val exactAlarmsActive: String
  val alarmPermissionNeeded: String
  val sheetLinked: String
  val linkSheet: String
  val allClearTitle: String
  val activeRemindersTitle: (Int) -> String
  val nextReminderPrefix: String
  val heroEmptySubtitle: String
  val localModeStatus: String
  val testVoice: String
  val statUpcoming: String
  val statCompleted: String
  val statSynced: String
  val notifPermTitle: String
  val notifPermDesc: String
  val grantLabel: String
  val exactAlarmPermTitle: String
  val exactAlarmPermDesc: String
  val openSettingsLabel: String
  val filterAll: (Int) -> String
  val filterUpcoming: (Int) -> String
  val filterDone: (Int) -> String
  val announceNow: String
  val syncedLabel: String
  val localLabel: String
  val emptyFilterTitle: String
  val emptyFilterDesc: String
  val emptyNoTasksTitle: String
  val emptyNoTasksDesc: String
  val addVoiceReminderBtn: String
  val sheetTitleNew: String
  val sheetTitleEdit: String
  val taskNameLabel: String
  val taskNamePlaceholder: String
  val notesLabel: String
  val notesPlaceholder: String
  val quickSchedule: String
  val quick1Min: String
  val quick5Min: String
  val quick15Min: String
  val quick1Hr: String
  val dateLabel: String
  val timeLabel: String
  val voicePreviewTitle: String
  val cancel: String
  val scheduleAlarm: String
  val updateAlarm: String
  val setDate: String
  val selectExactTime: String
  val setTime: String
  val sheetDialogTitle: String
  val sheetDialogDesc: String
  val sheetUrlLabel: String
  val autoSyncTitle: String
  val autoSyncDesc: String
  val showCodeTemplate: String
  val hideCodeTemplate: String
  val copyBtn: String
  val saveAndSync: String
  val deleteConfirmTitle: String
  val deleteConfirmMessage: (String) -> String
  val deleteBtn: String
  val onboardingNameTitle: String
  val onboardingNameSubtitle: String
  val userNameFieldLabel: String
  val userNameFieldPlaceholder: String
  val continueBtn: String
  val editNameTitle: String
  val saveBtn: String
  val greetingPrefix: String
  val voiceSettingsTitle: String
  val voiceSettingsDesc: String
  val femaleVoiceTitle: String
  val femaleVoiceSubtitle: String
  val maleVoiceTitle: String
  val maleVoiceSubtitle: String
  val autoVoiceLabel: String
  val installedVoicesHeader: String
  val previewVoiceBtn: String
  val voiceGoogleTip: String
  val voicePillFemale: String
  val voicePillMale: String
  val chooseLanguageTitle: String
  val speakTaskTitle: String
  val speakTaskSubtitle: String
  val speakTitlePrompt: String
  val speakNotesPrompt: String
  val speakTimeDetectedBanner: String
  val voiceNotSupportedMsg: String
  val speakFabLabel: String
  val contactPageTitle: String
  val developerRoleLabel: String
  val developerName: String
  val contactSectionTitle: String
  val emailLabel: String
  val githubLabel: String
  val instagramLabel: String
  val contactFooterDesc: String
  val copiedLabel: (String) -> String
  val contactCardHint: String
  val preferencesTitle: String
  val themeSectionTitle: String
  val themeSystem: String
  val themeLight: String
  val themeDark: String
  val themeToggleDesc: String
  val navHome: String
  val navProgress: String
  val navContact: String
  val navPreferences: String
  val currentProgressTitle: String
  val completeLabel: String
  val reminderFocusPill: String
  val weeklyActivityTitle: String
  val allDaysLabel: String
  val todaySpotlightLabel: String
  val enterAppBtn: String
  val closeBtn: String
  val greetingMorning: String
  val greetingAfternoon: String
  val greetingEvening: String
  val searchHint: String
  val catAll: String
  val catMedication: String
  val catStudy: String
  val catMeeting: String
  val catBirthday: String
  val catYoga: String
  val catGeneral: String
  val categoryFieldLabel: String
  val dailyRepeatLabel: String
  val dailyRepeatDesc: String
  val dailyRepeatBadge: String
  val yogaPresetLabel: String
  val yogaPresetTitle: String
  val dailyRolledOverMsg: (String) -> String
  val profileTitle: String
  val profileSubtitle: String
  val birthDateLabel: String
  val birthDatePlaceholder: String
  val yourRashiLabel: String
  val clearDateBtn: String
  val birthdayCountdownMsg: (Int) -> String
  val birthdayTodayBadge: String
  val birthdayWishBannerTitle: (String) -> String
  val birthdayWishBannerSubtitle: (Int?) -> String
  val birthdayWishListenBtn: String
  val metricAdherence: String
  val metricCompleted: String
  val metricOverdue: String
  val sectionDueNow: String
  val sectionUpcomingToday: String
  val sectionUpcomingLater: String
  val btnTaken: String
  val btnDone: String
  val btnSnooze: String
  val btnSkip: String
  val btnRestore: String
  val skippedBadge: String
  val createReminderFab: String
  val navToday: String
  val navNews: String
  val navTimeline: String
  val navCalendar: String
  val navHistory: String
  val navMore: String
  val newsTabDaily: String
  val newsTabBirthDeath: String
  val newsScreenTitle: String
  val newsTopicTop: String
  val newsTopicIndia: String
  val newsTopicMaharashtra: String
  val newsTopicSports: String
  val newsTopicTech: String
  val newsImportantBadge: String
  val newsListenHeadlinesBtn: String
  val newsReadFullBtn: String
  val newsRemindBtn: String
  val newsRefreshDesc: String
  val newsLoadingMsg: String
  val newsErrorMsg: String
  val retryBtn: String
  val onThisDayTitle: String
  val onThisDayFilterAll: String
  val onThisDayBirths: String
  val onThisDayDeaths: String
  val onThisDayEvents: String
  val onThisDayBirthBadge: String
  val onThisDayDeathBadge: String
  val onThisDayEventBadge: String
  val onThisDayIndiaBadge: String
  val onThisDayReadWikiBtn: String
  val onThisDayEmptyMsg: String
  val onThisDayErrorMsg: String
  val todayNewsCardTitle: String
  val todayNewsCardCta: String
  val todayNewsBirthsDeathsSummary: (Int, Int) -> String
  val snoozedBanner: (String, Int) -> String
  val skippedBanner: (String) -> String
  val historyEmptyTitle: String
  val historyEmptyDesc: String
  val timelineTitle: String
  val moreTitle: String
  val testVoiceBtn: String
  val backupWorkerActiveLabel: String
  val backupWorkerPausedLabel: String
  val pendingBackupLabel: (Int) -> String
  val allBackedUpLabel: String
  val backupInProgressLabel: String
  val backupQueuedLabel: String
  val backupRetryQueuedLabel: String
  val discardPromptTitle: String
  val discardPromptMessage: String
  val keepEditingBtn: String
  val discardBtn: String
  val exitConfirmTitle: String
  val exitConfirmMessage: String
  val exitConfirmAction: String
  val exitStayAction: String
  val panchangTodayTitle: String
  val panchangUpcomingTitle: String
  val panchangMorningAlertTitle: String
  val panchangMorningAlertDesc: (String) -> String
  val panchangMorningDisabledMsg: String
  val panchangListenBtn: String
  val panchangAddReminderBtn: String
  val panchangChangeTimeBtn: String
  val panchangTodayBadge: String
  val panchangTomorrowBadge: String
  val panchangDaysAwayBadge: (Int) -> String
  val panchangNoSpecialToday: String
  val panchangFilterAll: String
  val panchangFilterAmavasyaTithi: String
  val panchangFilterFestivals: String
  val rashiSectionTitle: String
  val rashiDailyUpdatedLabel: (String) -> String
  val dailySuvicharTitle: String
  val dailyShubhMuhuratLabel: String
  val dailyRahuKalamLabel: String
  val suvicharListenBtn: String
  val suvicharCopiedMsg: String
  val suvicharNextBtn: String
  val auspiciousTimingsTitle: String
  val rashiChandraPrefix: String
  val rashiNakshatraPrefix: String
  val rashiListenDesc: String
  val rashiViewAllBtn: String
  val rashiAllSheetTitle: String
  val rashiLuckyNumberLabel: String
  val rashiLuckyColorLabel: String
  val rashiRemedyLabel: String
  val rashiCareerLabel: String
  val rashiHealthLabel: String
  val hintsTitle: String
  val hintsSubtitle: String
  val hintsButtonDesc: String
  val hintVoiceTitle: String
  val hintVoiceDesc: String
  val hintPanchangTitle: String
  val hintPanchangDesc: String
  val hintActionsTitle: String
  val hintActionsDesc: String
  val hintThemeTitle: String
  val hintThemeDesc: String
  val hintBackupTitle: String
  val hintBackupDesc: String
  val msgEnterTaskName: String
  val msgAlarmScheduled: (String) -> String
  val msgExactAlarmPermNeeded: String
  val msgPastTimeSaved: String
  val msgAlarmScheduleIssue: String
  val msgTaskRemoved: (String) -> String
  val msgSheetCleared: String
  val msgSyncedTasks: (Int, Int) -> String
  val msgAddSheetUrl: String
  val msgQueuedWorkManager: (String) -> String
  val msgInvalidSheetUrl: (String) -> String
  val msgNotifGranted: String
  val msgNotifDenied: String
  val msgCopiedScript: String
  val stopVoiceBtn: String
  val voicePlayingLabel: String
  val internetSyncTitle: String
  val internetSyncDesc: String
  val internetAllowBtn: String
  val internetDenyBtn: String
  val internetAutoSyncToggle: String
  val internetAutoSyncToggleDesc: String
  val statusOnlineSynced: (String) -> String
  val statusOffline: String
  val lastUpdatedLabel: (String) -> String
  val msgAllDataSynced: String
  val completedHistoryBanner: (String) -> String
  val historySummaryStats: (Int, Int) -> String
  val historyAllSummaryStats: (Int, Int, Int) -> String
  val historyScreenTitle: String
  val pendingBadge: String
  val historyFilterAll: (Int) -> String
  val historyFilterPending: (Int) -> String
  val historyFilterCompleted: (Int) -> String
  val searchHistoryMatches: String
  val historyTabDesc: String
  val timelineTabDesc: String
}

object AppStrings {
  fun forLanguage(language: AppLanguage): UiStrings =
    when (language) {
      AppLanguage.MARATHI -> MarathiUiStrings
      AppLanguage.HINDI -> HindiUiStrings
      AppLanguage.ENGLISH -> EnglishUiStrings
    }
}
