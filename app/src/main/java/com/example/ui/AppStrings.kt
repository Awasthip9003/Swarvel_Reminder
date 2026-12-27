package com.example.ui

import androidx.compose.runtime.Immutable
import com.example.data.AppLanguage

@Immutable
interface UiStrings {
  val appTitle: String
  val appSubtitle: String
  val syncNowDesc: String
  val sheetLinked: String
  val linkSheet: String
  val statUpcoming: String
  val statCompleted: String
  val notifPermTitle: String
  val notifPermDesc: String
  val grantLabel: String
  val exactAlarmPermTitle: String
  val exactAlarmPermDesc: String
  val openSettingsLabel: String
  val announceNow: String
  val emptyFilterTitle: String
  val emptyFilterDesc: String
  val emptyNoTasksTitle: String
  val emptyNoTasksDesc: String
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
  val saveBtn: String
  val voiceSettingsTitle: String
  val voiceSettingsDesc: String
  val femaleVoiceTitle: String
  val femaleVoiceSubtitle: String
  val maleVoiceTitle: String
  val maleVoiceSubtitle: String
  val previewVoiceBtn: String
  val voicePillFemale: String
  val voicePillMale: String
  val voiceNaturalListTitle: String
  val voiceAutoBestLabel: String
  val voiceNaturalBadge: String
  val voiceOnlineBadge: String
  val voiceOfflineBadge: String
  val voiceStandardBadge: String
  val voiceDownloadHdBtn: String
  val voiceLocalNote: String
  val voiceOptionLabel: (genderLabel: String, index: Int) -> String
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
  val privacyPolicyLabel: String
  val copiedLabel: (String) -> String
  val themeToggleDesc: String
  val currentProgressTitle: String
  val completeLabel: String
  val reminderFocusPill: String
  val weeklyActivityTitle: String
  val allDaysLabel: String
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
  val catMoney: String
  val catGeneral: String
  val categoryFieldLabel: String
  val dailyRepeatLabel: String
  val dailyRepeatDesc: String
  val dailyRepeatBadge: String
  val yogaPresetLabel: String
  val yogaPresetTitle: String
  val dailyRolledOverMsg: (String) -> String
  val profileTitle: String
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
  val snoozedBanner: (String, Int) -> String
  val skippedBanner: (String) -> String
  val historyEmptyTitle: String
  val historyEmptyDesc: String
  val moreTitle: String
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
  val calendarPrevMonthDesc: String
  val calendarNextMonthDesc: String
  val calendarTodayBtn: String
  val calendarMonthFestivalsTitle: (String) -> String
  val calendarFilterMonthAll: String
  val calendarFilterFullYear: String
  val calendarNoFestivalsInMonth: String
  val calendarSelectedDayTasksLabel: String
  val calendarShowAllTasksChip: String
  val calendarPastDayBadge: (Int) -> String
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
  val msgEnterTaskName: String
  val msgAlarmScheduled: (String) -> String
  val msgExactAlarmPermNeeded: String
  val msgPastTimeSaved: String
  val msgAlarmScheduleIssue: String
  val msgTaskRemoved: (String) -> String
  val msgSheetCleared: String
  val msgSyncedTasks: (Int, Int) -> String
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
  val alwaysOnBadge: String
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
  val timelineHistoryScreenTitle: String
  val timelineCombinedLabel: String
  val moneySectionTitle: String
  val moneySummaryTitle: String
  val moneyPendingTotalLabel: (String, Int) -> String
  val moneyAddBtn: String
  val moneyViewAllBtn: String
  val moneySheetTitleNew: String
  val moneySheetTitleEdit: String
  val moneyPersonNameLabel: String
  val moneyPersonNamePlaceholder: String
  val moneyPhoneLabel: String
  val moneyPhonePlaceholder: String
  val moneyPickContactDesc: String
  val moneyAmountLabel: String
  val moneyAmountPlaceholder: String
  val moneyGivenDateLabel: String
  val moneyDueDateLabel: String
  val moneyDueTimeLabel: String
  val moneyQuick1Day: String
  val moneyQuick3Days: String
  val moneyQuick7Days: String
  val moneyQuick1Month: String
  val moneyNotesLabel: String
  val moneyNotesPlaceholder: String
  val moneyVoiceReminderToggle: String
  val moneyVoiceReminderDesc: String
  val moneySendSmsOnSaveToggle: String
  val moneySendSmsOnSaveDesc: String
  val moneySmsPreviewLabel: String
  val moneySendSmsBtn: String
  val moneyMarkReturnedBtn: String
  val moneyReopenBtn: String
  val moneyPendingBadge: String
  val moneyReturnedBadge: String
  val moneyOverdueBadge: String
  val moneyFilterAll: (Int) -> String
  val moneyFilterPending: (Int) -> String
  val moneyFilterReturned: (Int) -> String
  val moneyEmptyTitle: String
  val moneyEmptyDesc: String
  val moneySavedMsg: (String, String) -> String
  val moneyReturnedMsg: (String) -> String
  val moneyReopenedMsg: (String) -> String
  val moneyDeletedMsg: (String) -> String
  val moneySmsCopiedFallback: String
  val moneyValidationMsg: String
  val moneyDeleteConfirmMsg: (String, String) -> String
  val moneyDrawerSubtitle: (String, Int) -> String
  val prefCustomizeBtn: String
  val prefDialogTitle: String
  val prefTaskCategoriesTitle: String
  val prefTaskCategoriesDesc: String
  val prefSelectAllBtn: String
  val prefDailyCardsTitle: String
  val prefSuvicharUntil1150: String
  val prefSuvicharUntil1150Desc: String
  val prefSummaryMetrics: String
  val prefPanchangCard: String
  val prefRashifalCard: String
  val prefSavedMsg: String
  val prefDrawerSubtitle: (Int) -> String
  val khataSearchHint: String
  val khataFilterOverdue: (Int) -> String
  val khataTotalGivenStat: String
  val khataTotalGotStat: String
  val khataYouGaveBtn: String
  val khataYouGotBtn: String
  val khataPassbookBtn: String
  val khataExtendTimeBtn: String
  val khataExtendTitle: String
  val khataCurrentDueLabel: String
  val khataNewDueLabel: String
  val khataQuick15Days: String
  val khataQuick3Months: String
  val khataExtendNoteHint: String
  val khataExtendSmsToggle: String
  val khataSavePdfBtn: String
  val khataSendPdfBtn: String
  val khataAllPdfLabel: String
  val khataPersonPdfLabel: String
  val khataPdfSavedMsg: String
  val khataPdfErrorMsg: String
  val khataGaveDialogTitle: String
  val khataGotDialogTitle: String
  val khataFullRemainingChip: (String) -> String
  val khataTxDateLabel: String
  val khataSendTxSmsToggle: String
  val khataPassbookEmpty: String
  val khataGaveAddedMsg: (String, String) -> String
  val khataGotRecordedMsg: (String, String) -> String
  val khataExtendedMsg: (String) -> String
  val khataExtendedEntryTitle: String
  val khataCallBtn: String
  val khataRemainingLabel: String
  val voiceDialogListening: String
  val voiceDialogTapToSpeak: String
  val voiceDialogMicPermNeeded: String
  val voiceDialogGrantMicBtn: String
  val voiceDialogSystemMicBtn: String
  val voiceDialogInputHint: String
  val voiceDialogUseTextBtn: String
  val voiceDialogRetryMicBtn: String
  val voiceDialogErrorHint: String
  val voiceDialogDetectedSchedule: (String) -> String
  val newsReaderBackDesc: String
  val newsReaderLoadingLabel: String
  val newsReaderOpenExternalDesc: String
  val newsReaderOfflineFallbackMsg: String
  val undoActionBtn: String
  val clearFilterBtn: String
  val calendarAddForDayBtn: String
  val currentWeekLabel: String
  val overdueMinutesAgo: (Int) -> String
  val overdueHoursAgo: (Int) -> String
  val overdueDaysAgo: (Int) -> String
  val moneyDueBeforeGivenWarning: String
  val quickRoutinesTitle: String
  val readerSpeedLabel: String
  val readerListenFullBtn: String
  val localBackupSectionTitle: String
  val localBackupSectionDesc: String
  val exportBackupBtn: String
  val importBackupBtn: String
  val backupExportSuccessMsg: (Int, Int) -> String
  val backupImportSuccessMsg: (Int, Int) -> String
  val backupErrorMsg: String
  val loanHeadsUpPrefix: String
  val voiceHelpTitle: String
  val voiceHelpSubtitle: String
  val voiceHelpDrawerSubtitle: String
  val voiceHelpIconDesc: String
  val voiceHelpFilterBoth: String
  val voiceHelpFilterMarathi: String
  val voiceHelpFilterEnglish: String
  val voiceHelpCatClock: String
  val voiceHelpCatTomorrow: String
  val voiceHelpCatMinutes: String
  val voiceHelpCatHours: String
  val voiceHelpTipsTitle: String
  val voiceHelpTapToTryHint: String
  val voiceHelpTip1: String
  val voiceHelpTip2: String
  val voiceHelpTip3: String
  val voiceHelpTip4: String
  val voiceScreenReadyHint: String
  val voiceScreenRecordingBadge: String
  val voiceScreenParsedTitleLabel: String
  val voiceScreenParsedTimeLabel: String
  val voiceScreenNoTimeHint: String
  val voiceScreenQuickExamplesLabel: String
  val voiceScreenServiceUnavailable: String
  val voiceTestTitle: String
  val voiceTestSubtitle: String
  val voiceTestDrawerSubtitle: String
  val voiceTestOpenBtn: String
  val voiceTestLanguageLabel: String
  val voiceTestVolumeLabel: String
  val voiceTestAlarmMutedWarning: String
  val voiceTestDeviceAlarmLevel: (Int) -> String
  val voiceTestCustomPhraseLabel: String
  val voiceTestCustomPhraseHint: String
  val voiceTestSampleLabel: String
  val voiceTestPlayBtn: String
  val voiceTestStopBtn: String
  val voiceTestSpeakingBadge: String
  val voiceTestReadyBadge: String
  val syncStateNotLinked: String
  val syncStateSynced: String
  val syncStatePending: String
  val syncStateFailed: String
  val syncStateUnauthorized: String
  val syncLastSyncedAt: (String) -> String
  val syncNeverSyncedLabel: String
  val syncDashboardChipNotLinked: String
  val syncRetryBtn: String
  val syncStatusHeading: String
  val sheetTokenLabel: String
  val sheetTokenPlaceholder: String
  val sheetTokenHelper: String
  val sheetTokenShowDesc: String
  val sheetTokenHideDesc: String
  val sheetTokenMissingWarning: String
  val moneyPrincipalLabel: String
  val moneyReturnedOnLabel: (String) -> String
  val moneyReminderOnLabel: (String) -> String
  val moneyReminderOffLabel: String
  val moneyReminderDueTimeLabel: (String) -> String
  val clearSearchDesc: String
  val prevDayDesc: String
  val nextDayDesc: String
  val newsEmptyTitle: String
  val newsEmptyDesc: String
  val panchangShowFullYearBtn: String
  val loadingDataLabel: String
  val brandLogoSwitchDesc: String
  val paletteStyleLabel: (Int) -> String
}

object AppStrings {
  fun forLanguage(language: AppLanguage): UiStrings =
    when (language) {
      AppLanguage.MARATHI -> MarathiUiStrings
      AppLanguage.HINDI -> HindiUiStrings
      AppLanguage.ENGLISH -> EnglishUiStrings
    }
}
