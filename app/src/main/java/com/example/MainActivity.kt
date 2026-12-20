package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alarm.VoiceSelector
import com.example.alarm.VoiceSpeaker
import com.example.alarm.VoiceTaskParser
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneyPdfExporter
import com.example.data.MoneySmsType
import com.example.data.MoneyTransactionType
import com.example.data.SmsLaunchOutcome
import com.example.data.TaskEntity
import java.io.OutputStream
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.RashiBhavishyaEngine
import com.example.ui.AddMoneyLoanSheet
import com.example.ui.AddTaskSheet
import com.example.ui.AppStrings
import com.example.ui.DeveloperContactScreen
import com.example.ui.HomePreferencesDialog
import com.example.ui.SheetSyncDialog
import com.example.ui.SmaranScreen
import com.example.ui.SplashIntroScreen
import com.example.ui.TaskViewModel
import com.example.ui.UserNameOnboardingScreen
import com.example.ui.UserProfileDialog
import com.example.ui.VoiceCommandHelpSheet
import com.example.ui.VoiceRecordingScreen
import com.example.ui.VoiceSettingsDialog
import com.example.ui.theme.SmaranTheme
import kotlinx.coroutines.flow.MutableStateFlow

private enum class EntryStage {
  SPLASH,
  ONBOARDING_NAME,
  HOME,
  CONTACT,
}

class MainActivity : ComponentActivity() {

  private val viewModel: TaskViewModel by viewModels {
    val container = (application as SmaranApp).container
    TaskViewModel.Factory(
      appContext = applicationContext,
      repository = container.taskRepository,
      alarmScheduler = container.alarmScheduler,
      newsRepository = container.newsRepository,
    )
  }

  private val widgetActionFlow = MutableStateFlow<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    widgetActionFlow.value =
      intent?.getStringExtra(com.example.widget.SmaranHomeWidgetProvider.EXTRA_WIDGET_ACTION)
    enableEdgeToEdge()

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val newsUiState by viewModel.newsUiState.collectAsStateWithLifecycle()
      val systemInDark = isSystemInDarkTheme()
      val useDarkTheme =
        when (uiState.syncSettings.themeMode) {
          AppThemeMode.SYSTEM -> systemInDark
          AppThemeMode.LIGHT -> false
          AppThemeMode.DARK -> true
        }
      val view = LocalView.current
      if (!view.isInEditMode) {
        SideEffect {
          val controller = WindowCompat.getInsetsController(window, view)
          controller.isAppearanceLightStatusBars = !useDarkTheme
          controller.isAppearanceLightNavigationBars = !useDarkTheme
        }
      }

      SmaranTheme(darkTheme = useDarkTheme) {
        val lifecycleOwner = LocalLifecycleOwner.current

        var showSplash by rememberSaveable { mutableStateOf(true) }
        var showContactPage by rememberSaveable { mutableStateOf(false) }
        var showAddSheet by remember { mutableStateOf(false) }
        var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
        var showAddMoneySheet by remember { mutableStateOf(false) }
        var editingMoneyLoan by remember { mutableStateOf<MoneyLoanEntity?>(null) }
        var prefilledTitle by remember { mutableStateOf("") }
        var prefilledTriggerAtMillis by remember { mutableStateOf<Long?>(null) }
        var showSheetDialog by remember { mutableStateOf(false) }
        var showEditNameDialog by remember { mutableStateOf(false) }
        var showVoiceDialog by remember { mutableStateOf(false) }
        var showVoiceHelpSheet by remember { mutableStateOf(false) }
        var showVoiceCaptureDialog by remember { mutableStateOf(false) }
        var showHomePreferencesDialog by remember { mutableStateOf(false) }
        var showMorningPanchangTimeDialog by remember { mutableStateOf(false) }
        var showExitConfirmDialog by remember { mutableStateOf(false) }
        var voiceDialogStatus by remember { mutableStateOf<String?>(null) }
        var pendingPdfWriter by remember { mutableStateOf<((OutputStream) -> Unit)?>(null) }
        var pendingBackupPayload by remember { mutableStateOf<Triple<String, Int, Int>?>(null) }
        val pendingWidgetAction by widgetActionFlow.collectAsStateWithLifecycle()

        val voiceSpeaker = remember { VoiceSpeaker(applicationContext) }
        val isSpeaking by voiceSpeaker.isSpeaking.collectAsStateWithLifecycle()
        val speakingLabel by voiceSpeaker.speakingLabel.collectAsStateWithLifecycle()
        val availableVoices by voiceSpeaker.availableVoices.collectAsStateWithLifecycle()
        val elevenLabsVoices by voiceSpeaker.elevenLabsVoices.collectAsStateWithLifecycle()
        DisposableEffect(Unit) { onDispose { voiceSpeaker.shutdown() } }

        LaunchedEffect(
          uiState.syncSettings.voiceProvider,
          uiState.syncSettings.elevenLabsVoiceId,
        ) {
          voiceSpeaker.updateExternalVoiceConfig(
            voiceProvider = uiState.syncSettings.voiceProvider,
            elevenLabsVoiceId = uiState.syncSettings.elevenLabsVoiceId,
          )
        }

        LaunchedEffect(showVoiceDialog, uiState.syncSettings.language) {
          if (showVoiceDialog) {
            voiceSpeaker.refreshAvailableVoices(uiState.syncSettings.language)
            voiceSpeaker.refreshElevenLabsVoices()
          } else {
            voiceDialogStatus = null
          }
        }

        // Refresh permissions, live clock, and internet sync whenever returning to foreground.
        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
              viewModel.onAppResumed()
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        // Runtime permission launcher for POST_NOTIFICATIONS (Android 13+).
        val notificationPermissionLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
          ) { granted ->
            viewModel.refreshPermissions()
            val strings = AppStrings.forLanguage(uiState.syncSettings.language)
            if (granted) {
              viewModel.showMessage(strings.msgNotifGranted)
            } else {
              viewModel.showMessage(strings.msgNotifDenied)
            }
          }

        // Settings launcher for SCHEDULE_EXACT_ALARM (Android 12+).
        val exactAlarmSettingsLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
          ) {
            viewModel.refreshPermissions()
          }

        // Zero-permission SAF PDF document saver.
        val savePdfDocumentLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/pdf")
          ) { uri ->
            val writer = pendingPdfWriter
            pendingPdfWriter = null
            if (uri != null && writer != null) {
              val strings = AppStrings.forLanguage(uiState.syncSettings.language)
              val saved =
                runCatching {
                    contentResolver.openOutputStream(uri)?.use { stream -> writer(stream) }
                      ?: error("Unable to open destination stream")
                    true
                  }
                  .getOrDefault(false)
              viewModel.showMessage(if (saved) strings.khataPdfSavedMsg else strings.khataPdfErrorMsg)
            }
          }

        // Zero-permission SAF Local JSON Backup exporter.
        val exportBackupLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json")
          ) { uri ->
            val payload = pendingBackupPayload
            pendingBackupPayload = null
            if (uri != null && payload != null) {
              val strings = AppStrings.forLanguage(uiState.syncSettings.language)
              val saved =
                runCatching {
                    contentResolver.openOutputStream(uri)?.use { stream ->
                      stream.write(payload.first.toByteArray(Charsets.UTF_8))
                      stream.flush()
                    } ?: error("Unable to open backup stream")
                    true
                  }
                  .getOrDefault(false)
              viewModel.showMessage(
                if (saved) strings.backupExportSuccessMsg(payload.second, payload.third)
                else strings.backupErrorMsg
              )
            }
          }

        // Zero-permission SAF Local JSON Backup importer.
        val importBackupLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
          ) { uri ->
            if (uri != null) {
              val strings = AppStrings.forLanguage(uiState.syncSettings.language)
              val rawJson =
                runCatching {
                    contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                      it.readText()
                    }
                  }
                  .getOrNull()
              if (!rawJson.isNullOrBlank()) {
                viewModel.importLocalBackup(rawJson)
              } else {
                viewModel.showMessage(strings.backupErrorMsg)
              }
            }
          }

        val entryStage =
          when {
            showSplash || !uiState.isSettingsLoaded -> EntryStage.SPLASH
            uiState.syncSettings.userName.isBlank() -> EntryStage.ONBOARDING_NAME
            showContactPage -> EntryStage.CONTACT
            else -> EntryStage.HOME
          }

        LaunchedEffect(entryStage, pendingWidgetAction) {
          if (entryStage == EntryStage.HOME && !pendingWidgetAction.isNullOrBlank()) {
            val action = pendingWidgetAction
            widgetActionFlow.value = null
            intent?.removeExtra(com.example.widget.SmaranHomeWidgetProvider.EXTRA_WIDGET_ACTION)
            when (action) {
              com.example.widget.SmaranHomeWidgetProvider.ACTION_ADD_TASK -> {
                editingTask = null
                prefilledTitle = ""
                prefilledTriggerAtMillis = null
                showAddSheet = true
              }
              com.example.widget.SmaranHomeWidgetProvider.ACTION_VOICE_ADD -> {
                showVoiceCaptureDialog = true
              }
            }
          }
        }

        BackHandler(
          enabled =
            !showExitConfirmDialog &&
              (entryStage == EntryStage.SPLASH || entryStage == EntryStage.ONBOARDING_NAME)
        ) {
          showExitConfirmDialog = true
        }

        AnimatedContent(
          targetState = entryStage,
          transitionSpec = {
            fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(320))
          },
          label = "AppEntryFlow",
        ) { stage ->
          when (stage) {
            EntryStage.SPLASH -> {
              SplashIntroScreen(
                language = uiState.syncSettings.language,
                onFinished = { showSplash = false },
              )
            }

            EntryStage.ONBOARDING_NAME -> {
              UserNameOnboardingScreen(
                language = uiState.syncSettings.language,
                onSelectLanguage = viewModel::setLanguage,
                onSaveProfile = { enteredName, bDay, bMonth, bYear ->
                  viewModel.saveUserProfile(
                    name = enteredName,
                    birthDay = bDay,
                    birthMonth = bMonth,
                    birthYear = bYear,
                    selectedRashiIndex = uiState.syncSettings.selectedRashiIndex,
                  )
                },
              )
            }

            EntryStage.HOME -> {
              SmaranScreen(
                uiState = uiState,
                newsUiState = newsUiState,
                onRequestNotificationPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                },
                onRequestExactAlarmPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val intent =
                      Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:$packageName"),
                      )
                    exactAlarmSettingsLauncher.launch(intent)
                  }
                },
                onSelectFilter = viewModel::setFilter,
                onAddClick = {
                  editingTask = null
                  prefilledTitle = ""
                  prefilledTriggerAtMillis = null
                  showAddSheet = true
                },
                onAddTaskForDate = { triggerMillis ->
                  editingTask = null
                  prefilledTitle = ""
                  prefilledTriggerAtMillis = triggerMillis
                  showAddSheet = true
                },
                onVoiceCreateClick = {
                  showVoiceCaptureDialog = true
                },
                onEditTask = { task ->
                  editingTask = task
                  prefilledTitle = ""
                  prefilledTriggerAtMillis = null
                  showAddSheet = true
                },
                onToggleComplete = viewModel::toggleTaskCompletion,
                onSnoozeTask = { task -> viewModel.snoozeTask(task, minutes = 10) },
                onSkipTask = viewModel::skipTask,
                onRestoreTask = viewModel::restoreTask,
                onDeleteTask = viewModel::deleteTask,
                onSpeakPreview = { taskTitle ->
                  voiceSpeaker.speakTask(
                    taskTitle = taskTitle,
                    userName = uiState.syncSettings.userName,
                    language = uiState.syncSettings.language,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = taskTitle,
                  ) { status -> viewModel.showMessage(status) }
                },
                onListenPanchang = { info ->
                  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
                  val spokenPanchang =
                    HinduPanchangEngine.formatMorningVoiceAnnouncement(
                      info = info,
                      userName = uiState.syncSettings.userName,
                      language = uiState.syncSettings.language,
                    )
                  voiceSpeaker.speakRawText(
                    rawText = spokenPanchang,
                    language = uiState.syncSettings.language,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = strings.panchangTodayTitle,
                  ) { status -> viewModel.showMessage(status) }
                },
                onSelectRashi = viewModel::setSelectedRashiIndex,
                onListenRashi = { forecast ->
                  val spokenRashi =
                    RashiBhavishyaEngine.formatVoiceSummary(
                      forecast = forecast,
                      userName = uiState.syncSettings.userName,
                      language = uiState.syncSettings.language,
                    )
                  voiceSpeaker.speakRawText(
                    rawText = spokenRashi,
                    language = uiState.syncSettings.language,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = forecast.rashi.name,
                  ) { status -> viewModel.showMessage(status) }
                },
                onListenBirthdayWish = {
                  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
                  val wishText =
                    HinduPanchangEngine.formatBirthdayWishVoice(
                      userName = uiState.syncSettings.userName,
                      ageTurning = uiState.syncSettings.ageTurningToday(uiState.currentTimeMillis),
                      language = uiState.syncSettings.language,
                    )
                  voiceSpeaker.speakRawText(
                    rawText = wishText,
                    language = uiState.syncSettings.language,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = strings.birthdayTodayBadge,
                  ) { status -> viewModel.showMessage(status) }
                },
                onSelectNewsTopic = viewModel::selectNewsTopic,
                onRefreshNews = { viewModel.refreshDailyNews(forceRefresh = true) },
                onListenTopHeadlines = { articles ->
                  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
                  val spokenSummary =
                    articles.take(5).mapIndexed { index, item -> "${index + 1}. ${item.title}." }
                      .joinToString(" ")
                  if (spokenSummary.isNotBlank()) {
                    voiceSpeaker.speakRawText(
                      rawText = spokenSummary,
                      language = uiState.syncSettings.language,
                      voiceGender = uiState.syncSettings.voiceGender,
                      preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                      label = strings.newsTabDaily,
                    ) { status -> viewModel.showMessage(status) }
                  }
                },
                onListenNewsText = { text ->
                  voiceSpeaker.speakRawText(
                    rawText = text,
                    language = uiState.syncSettings.language,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = text.take(45),
                  ) { status -> viewModel.showMessage(status) }
                },
                onListenNewsTextWithSpeed = { text, speed ->
                  voiceSpeaker.speakRawText(
                    rawText = text,
                    language = uiState.syncSettings.language,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = text.take(45),
                    speechRateOverride = speed,
                  ) { status -> viewModel.showMessage(status) }
                },
                onAddNewsReminder = { headline ->
                  editingTask = null
                  prefilledTitle = headline.take(90)
                  prefilledTriggerAtMillis = System.currentTimeMillis() + 60 * 60_000L
                  showAddSheet = true
                },
                onShiftOnThisDayDate = viewModel::shiftOnThisDayDate,
                onRefreshOnThisDay = {
                  viewModel.selectOnThisDayDate(
                    month = newsUiState.onThisDayMonth,
                    day = newsUiState.onThisDayDay,
                    forceRefresh = true,
                  )
                },
                onAddFestivalReminder = { festivalTitle, triggerMillis ->
                  editingTask = null
                  prefilledTitle = festivalTitle
                  prefilledTriggerAtMillis = triggerMillis
                  showAddSheet = true
                },
                onToggleMorningPanchang = { enabled ->
                  viewModel.setMorningPanchangPreference(
                    enabled = enabled,
                    hour = uiState.syncSettings.morningPanchangHour,
                    minute = uiState.syncSettings.morningPanchangMinute,
                  )
                },
                onPickMorningPanchangTime = { showMorningPanchangTimeDialog = true },
                onOpenSheetSettings = { showSheetDialog = true },
                onOpenVoiceSettings = { showVoiceDialog = true },
                onOpenVoiceHelp = { showVoiceHelpSheet = true },
                onSelectThemeMode = viewModel::setThemeMode,
                onEditUserName = { showEditNameDialog = true },
                onOpenContact = { showContactPage = true },
                onSyncNow = viewModel::triggerManualSync,
                onSelectLanguage = viewModel::setLanguage,
                onDismissBanner = viewModel::clearBannerMessage,
                onRequestExitApp = { showExitConfirmDialog = true },
                isSpeaking = isSpeaking,
                speakingLabel = speakingLabel,
                onStopSpeaking = voiceSpeaker::stop,
                onToggleInternetAutoSync = {
                  viewModel.setInternetAutoSync(allowed = true, asked = true)
                },
                onExportLocalBackup = {
                  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
                  viewModel.exportLocalBackup(
                    onReady = { json, tasksCount, loansCount ->
                      pendingBackupPayload = Triple(json, tasksCount, loansCount)
                      runCatching { exportBackupLauncher.launch("swarvel_backup.json") }
                        .onFailure {
                          pendingBackupPayload = null
                          viewModel.showMessage(strings.backupErrorMsg)
                        }
                    },
                    onError = { viewModel.showMessage(strings.backupErrorMsg) },
                  )
                },
                onImportLocalBackup = {
                  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
                  runCatching {
                      importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
                    }
                    .onFailure { viewModel.showMessage(strings.backupErrorMsg) }
                },
                onEnsureOnlineContentLoaded = viewModel::ensureOnlineContentLoaded,
                onAddMoneyLoan = {
                  editingMoneyLoan = null
                  showAddMoneySheet = true
                },
                onEditMoneyLoan = { loan ->
                  editingMoneyLoan = loan
                  showAddMoneySheet = true
                },
                onSendMoneySms = { loan ->
                  val lang = uiState.syncSettings.language
                  val strings = AppStrings.forLanguage(lang)
                  val smsType =
                    when {
                      loan.isReturned -> MoneySmsType.SETTLED_THANK_YOU
                      loan.dueAtMillis <= System.currentTimeMillis() -> MoneySmsType.DUE_REMINDER
                      else -> MoneySmsType.INITIAL_GIVEN
                    }
                  val body =
                    MoneyLoanSmsHelper.buildMessage(
                      personName = loan.personName,
                      amountRupees = loan.amountRupees,
                      givenAtMillis = loan.givenAtMillis,
                      dueAtMillis = loan.dueAtMillis,
                      notes = loan.notes,
                      language = lang,
                      smsType = smsType,
                      senderName = uiState.syncSettings.userName,
                    )
                  val outcome =
                    MoneyLoanSmsHelper.launchSmsOrShare(
                      context = this@MainActivity,
                      phoneNumber = loan.phoneNumber,
                      message = body,
                      chooserTitle = strings.moneySendSmsBtn,
                    )
                  if (outcome == SmsLaunchOutcome.COPIED_FALLBACK) {
                    viewModel.showMessage(strings.moneySmsCopiedFallback)
                  }
                },
                onToggleMoneyReturned = viewModel::toggleMoneyLoanReturned,
                onDeleteMoneyLoan = viewModel::deleteMoneyLoan,
                onListenMoneyLoan = { loan ->
                  val lang = uiState.syncSettings.language
                  val title =
                    MoneyLoanSmsHelper.buildReminderTaskTitle(
                      personName = loan.personName,
                      amountRupees = loan.amountRupees,
                      language = lang,
                    )
                  voiceSpeaker.speakTask(
                    taskTitle = title,
                    userName = uiState.syncSettings.userName,
                    language = lang,
                    voiceGender = uiState.syncSettings.voiceGender,
                    preferredVoiceName = uiState.syncSettings.preferredVoiceName,
                    label = loan.personName,
                  ) { status -> viewModel.showMessage(status) }
                },
                onCallMoneyPerson = { phone ->
                  MoneyLoanSmsHelper.launchDialer(this@MainActivity, phone)
                },
                onRecordMoneyTransaction = { loan, txType, amount, note, tsMillis, sendSms ->
                  val lang = uiState.syncSettings.language
                  val strings = AppStrings.forLanguage(lang)
                  viewModel.recordMoneyTransaction(
                    loan = loan,
                    type = txType,
                    amountRupees = amount,
                    note = note,
                    timestampMillis = tsMillis,
                  ) { updatedLoan ->
                    if (sendSms) {
                      val smsType =
                        when {
                          txType == MoneyTransactionType.GIVEN -> MoneySmsType.INITIAL_GIVEN
                          updatedLoan.isReturned -> MoneySmsType.SETTLED_THANK_YOU
                          else -> MoneySmsType.PARTIAL_RECEIVED
                        }
                      val body =
                        MoneyLoanSmsHelper.buildMessage(
                          personName = updatedLoan.personName,
                          amountRupees = amount,
                          givenAtMillis = tsMillis,
                          dueAtMillis = updatedLoan.dueAtMillis,
                          notes = note,
                          language = lang,
                          smsType = smsType,
                          senderName = uiState.syncSettings.userName,
                          remainingRupees = if (updatedLoan.isReturned) 0.0 else updatedLoan.amountRupees,
                        )
                      val outcome =
                        MoneyLoanSmsHelper.launchSmsOrShare(
                          context = this@MainActivity,
                          phoneNumber = updatedLoan.phoneNumber,
                          message = body,
                          chooserTitle = strings.moneySendSmsBtn,
                        )
                      if (outcome == SmsLaunchOutcome.COPIED_FALLBACK) {
                        viewModel.showMessage(strings.moneySmsCopiedFallback)
                      }
                    }
                  }
                },
                onExtendMoneyLoan = { loan, newDueAtMillis, note, sendSms ->
                  val lang = uiState.syncSettings.language
                  val strings = AppStrings.forLanguage(lang)
                  viewModel.extendMoneyLoanDueDate(
                    loan = loan,
                    newDueAtMillis = newDueAtMillis,
                    note = note,
                  ) { updatedLoan ->
                    if (sendSms) {
                      val body =
                        MoneyLoanSmsHelper.buildMessage(
                          personName = updatedLoan.personName,
                          amountRupees = updatedLoan.amountRupees,
                          givenAtMillis = updatedLoan.givenAtMillis,
                          dueAtMillis = updatedLoan.dueAtMillis,
                          notes = note,
                          language = lang,
                          smsType = MoneySmsType.DUE_EXTENDED,
                          senderName = uiState.syncSettings.userName,
                        )
                      val outcome =
                        MoneyLoanSmsHelper.launchSmsOrShare(
                          context = this@MainActivity,
                          phoneNumber = updatedLoan.phoneNumber,
                          message = body,
                          chooserTitle = strings.moneySendSmsBtn,
                        )
                      if (outcome == SmsLaunchOutcome.COPIED_FALLBACK) {
                        viewModel.showMessage(strings.moneySmsCopiedFallback)
                      }
                    }
                  }
                },
                onSaveAllMoneyPdf = { loans, txByLoan ->
                  val lang = uiState.syncSettings.language
                  val owner = uiState.syncSettings.userName
                  pendingPdfWriter = { out ->
                    MoneyPdfExporter.writeAllTransactionsPdf(
                      outputStream = out,
                      loans = loans,
                      transactionsByLoan = txByLoan,
                      ownerName = owner,
                      language = lang,
                    )
                  }
                  runCatching {
                    savePdfDocumentLauncher.launch(MoneyPdfExporter.suggestedAllLedgerFileName())
                  }.onFailure {
                    pendingPdfWriter = null
                    viewModel.showMessage(AppStrings.forLanguage(lang).khataPdfErrorMsg)
                  }
                },
                onSendAllMoneyPdf = { loans, txByLoan ->
                  val lang = uiState.syncSettings.language
                  val strings = AppStrings.forLanguage(lang)
                  val shared =
                    MoneyPdfExporter.shareAllTransactionsPdf(
                      context = this@MainActivity,
                      loans = loans,
                      transactionsByLoan = txByLoan,
                      ownerName = uiState.syncSettings.userName,
                      language = lang,
                      chooserTitle = strings.khataAllPdfLabel,
                    )
                  if (!shared) {
                    viewModel.showMessage(strings.khataPdfErrorMsg)
                  }
                },
                onSavePersonMoneyPdf = { loan, txns ->
                  val lang = uiState.syncSettings.language
                  val owner = uiState.syncSettings.userName
                  pendingPdfWriter = { out ->
                    MoneyPdfExporter.writePersonStatementPdf(
                      outputStream = out,
                      loan = loan,
                      transactions = txns,
                      ownerName = owner,
                      language = lang,
                    )
                  }
                  runCatching {
                    savePdfDocumentLauncher.launch(MoneyPdfExporter.suggestedPersonFileName(loan))
                  }.onFailure {
                    pendingPdfWriter = null
                    viewModel.showMessage(AppStrings.forLanguage(lang).khataPdfErrorMsg)
                  }
                },
                onSendPersonMoneyPdf = { loan, txns ->
                  val lang = uiState.syncSettings.language
                  val strings = AppStrings.forLanguage(lang)
                  val shared =
                    MoneyPdfExporter.sharePersonStatementPdf(
                      context = this@MainActivity,
                      loan = loan,
                      transactions = txns,
                      ownerName = uiState.syncSettings.userName,
                      language = lang,
                      chooserTitle = "${loan.personName} • ${strings.khataPersonPdfLabel}",
                    )
                  if (!shared) {
                    viewModel.showMessage(strings.khataPdfErrorMsg)
                  }
                },
                onOpenHomePreferences = { showHomePreferencesDialog = true },
                onUndoTaskAction = viewModel::undoLastTaskAction,
              )

              if (showAddSheet) {
                AddTaskSheet(
                  editingTask = editingTask,
                  userName = uiState.syncSettings.userName,
                  language = uiState.syncSettings.language,
                  voiceGender = uiState.syncSettings.voiceGender,
                  prefilledTitle = prefilledTitle,
                  prefilledTriggerAtMillis = prefilledTriggerAtMillis,
                  onVoiceMessage = viewModel::showMessage,
                  onDeleteTask = { toDelete ->
                    viewModel.deleteTask(toDelete)
                    showAddSheet = false
                    editingTask = null
                    prefilledTitle = ""
                    prefilledTriggerAtMillis = null
                  },
                  onDismiss = {
                    showAddSheet = false
                    editingTask = null
                    prefilledTitle = ""
                    prefilledTriggerAtMillis = null
                  },
                  onSave = { existingId, title, notes, triggerAtMillis, category, isDailyRepeat ->
                    viewModel.saveTask(
                      existingId = existingId,
                      title = title,
                      notes = notes,
                      triggerAtMillis = triggerAtMillis,
                      category = category,
                      isDailyRepeat = isDailyRepeat,
                    )
                    showAddSheet = false
                    editingTask = null
                    prefilledTitle = ""
                    prefilledTriggerAtMillis = null
                  },
                )
              }

              if (showAddMoneySheet) {
                AddMoneyLoanSheet(
                  editingLoan = editingMoneyLoan,
                  userName = uiState.syncSettings.userName,
                  language = uiState.syncSettings.language,
                  onDeleteLoan = { toDelete ->
                    viewModel.deleteMoneyLoan(toDelete)
                    showAddMoneySheet = false
                    editingMoneyLoan = null
                  },
                  onDismiss = {
                    showAddMoneySheet = false
                    editingMoneyLoan = null
                  },
                  onSave = {
                    existingId,
                    personName,
                    phoneNumber,
                    amountRupees,
                    notes,
                    givenAtMillis,
                    dueAtMillis,
                    reminderEnabled,
                    sendSmsAfterSave,
                    customSmsText,
                    ->
                    val strings = AppStrings.forLanguage(uiState.syncSettings.language)
                    viewModel.saveMoneyLoan(
                      existingId = existingId,
                      personName = personName,
                      phoneNumber = phoneNumber,
                      amountRupees = amountRupees,
                      notes = notes,
                      givenAtMillis = givenAtMillis,
                      dueAtMillis = dueAtMillis,
                      reminderEnabled = reminderEnabled,
                    ) { savedLoan ->
                      if (sendSmsAfterSave) {
                        val outcome =
                          MoneyLoanSmsHelper.launchSmsOrShare(
                            context = this@MainActivity,
                            phoneNumber = savedLoan.phoneNumber,
                            message = customSmsText,
                            chooserTitle = strings.moneySendSmsBtn,
                          )
                        if (outcome == SmsLaunchOutcome.COPIED_FALLBACK) {
                          viewModel.showMessage(strings.moneySmsCopiedFallback)
                        }
                      }
                    }
                    showAddMoneySheet = false
                    editingMoneyLoan = null
                  },
                )
              }

              if (showSheetDialog) {
                SheetSyncDialog(
                  settings = uiState.syncSettings,
                  pendingSyncCount = uiState.pendingSyncCount,
                  backgroundSyncState = uiState.backgroundSyncState,
                  onDismiss = { showSheetDialog = false },
                  onSaveAndSync = { url, autoSync ->
                    viewModel.saveSheetSettingsAndSync(url, autoSync)
                    showSheetDialog = false
                  },
                  onCopiedMessage = viewModel::showMessage,
                )
              }

              if (showHomePreferencesDialog) {
                HomePreferencesDialog(
                  settings = uiState.syncSettings,
                  onDismiss = { showHomePreferencesDialog = false },
                  onSave = { preferredCategories, showSuvichar, showMetrics, showPanchang, showRashifal ->
                    viewModel.saveHomePreferences(
                      preferredCategories = preferredCategories,
                      showSuvicharCard = showSuvichar,
                      showSummaryMetrics = showMetrics,
                      showPanchangCard = showPanchang,
                      showRashifalCard = showRashifal,
                    )
                    showHomePreferencesDialog = false
                  },
                )
              }

              if (showEditNameDialog) {
                UserProfileDialog(
                  settings = uiState.syncSettings,
                  onDismiss = { showEditNameDialog = false },
                  onSaveProfile = { updatedName, bDay, bMonth, bYear, rashiIndex ->
                    viewModel.saveUserProfile(
                      name = updatedName,
                      birthDay = bDay,
                      birthMonth = bMonth,
                      birthYear = bYear,
                      selectedRashiIndex = rashiIndex,
                    )
                    showEditNameDialog = false
                  },
                )
              }

              if (showVoiceDialog) {
                VoiceSettingsDialog(
                  settings = uiState.syncSettings,
                  availableVoices = availableVoices,
                  elevenLabsVoices = elevenLabsVoices,
                  isElevenLabsConfigured = voiceSpeaker.isElevenLabsConfigured,
                  isSpeaking = isSpeaking,
                  statusMessage = voiceDialogStatus,
                  onDownloadHdVoices = {
                    VoiceSelector.openInstallVoiceDataOrSettings(this@MainActivity)
                  },
                  onDismiss = { showVoiceDialog = false },
                  onPreview = { gender, preferredVoiceName, voiceProvider, elevenLabsVoiceId ->
                    val sampleTask =
                      uiState.nextUpcomingTask?.title
                        ?: when (uiState.syncSettings.language) {
                          AppLanguage.MARATHI -> "औषध घेणे"
                          AppLanguage.HINDI -> "दवा लेना"
                          AppLanguage.ENGLISH -> "Morning Walk"
                        }
                    voiceSpeaker.speakTask(
                      taskTitle = sampleTask,
                      userName = uiState.syncSettings.userName,
                      language = uiState.syncSettings.language,
                      voiceGender = gender,
                      preferredVoiceName = preferredVoiceName,
                      voiceProviderOverride = voiceProvider,
                      elevenLabsVoiceIdOverride = elevenLabsVoiceId,
                      onStatus = { status -> voiceDialogStatus = status },
                    )
                  },
                  onSave = { gender, preferredVoiceName, voiceProvider, elevenLabsVoiceId ->
                    viewModel.setVoicePreference(
                      gender = gender,
                      preferredVoiceName = preferredVoiceName,
                      voiceProvider = voiceProvider,
                      elevenLabsVoiceId = elevenLabsVoiceId,
                    )
                    showVoiceDialog = false
                  },
                )
              }
            }

            EntryStage.CONTACT -> {
              DeveloperContactScreen(
                language = uiState.syncSettings.language,
                onBack = { showContactPage = false },
              )
            }
          }
        }

        if (showVoiceCaptureDialog) {
          val strings = AppStrings.forLanguage(uiState.syncSettings.language)
          VoiceRecordingScreen(
            title = strings.speakTaskTitle,
            subtitle = strings.speakTaskSubtitle,
            initialLanguage = uiState.syncSettings.language,
            strings = strings,
            parseSchedulePreview = true,
            onClose = { showVoiceCaptureDialog = false },
            onConfirmText = { spoken ->
              showVoiceCaptureDialog = false
              val parsed = VoiceTaskParser.parseSpokenTask(spoken)
              editingTask = null
              prefilledTitle = parsed.title
              prefilledTriggerAtMillis = parsed.triggerAtMillis
              showAddSheet = true
              if (parsed.triggerAtMillis != null) {
                viewModel.showMessage(strings.speakTimeDetectedBanner)
              }
            },
          )
        }

        if (showVoiceHelpSheet) {
          val strings = AppStrings.forLanguage(uiState.syncSettings.language)
          VoiceCommandHelpSheet(
            language = uiState.syncSettings.language,
            strings = strings,
            onDismiss = { showVoiceHelpSheet = false },
            onSelectPhrase = { phrase ->
              showVoiceHelpSheet = false
              val parsed = VoiceTaskParser.parseSpokenTask(phrase)
              editingTask = null
              prefilledTitle = parsed.title
              prefilledTriggerAtMillis = parsed.triggerAtMillis
              showAddSheet = true
              if (parsed.triggerAtMillis != null) {
                viewModel.showMessage(strings.speakTimeDetectedBanner)
              }
            },
          )
        }

        if (showMorningPanchangTimeDialog) {
          val strings = AppStrings.forLanguage(uiState.syncSettings.language)
          @OptIn(ExperimentalMaterial3Api::class)
          val timePickerState =
            rememberTimePickerState(
              initialHour = uiState.syncSettings.morningPanchangHour,
              initialMinute = uiState.syncSettings.morningPanchangMinute,
              is24Hour = false,
            )
          @OptIn(ExperimentalMaterial3Api::class)
          AlertDialog(
            onDismissRequest = { showMorningPanchangTimeDialog = false },
            title = { Text(text = strings.panchangMorningAlertTitle, fontWeight = FontWeight.Bold) },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
              Button(
                onClick = {
                  viewModel.setMorningPanchangPreference(
                    enabled = true,
                    hour = timePickerState.hour,
                    minute = timePickerState.minute,
                  )
                  showMorningPanchangTimeDialog = false
                },
                modifier = Modifier.testTag("confirm_panchang_time_button"),
              ) {
                Text(strings.saveBtn)
              }
            },
            dismissButton = {
              TextButton(onClick = { showMorningPanchangTimeDialog = false }) {
                Text(strings.cancel)
              }
            },
          )
        }

        if (showExitConfirmDialog) {
          val strings = AppStrings.forLanguage(uiState.syncSettings.language)
          AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            icon = {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ExitToApp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            title = { Text(text = strings.exitConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(text = strings.exitConfirmMessage) },
            confirmButton = {
              Button(
                onClick = {
                  showExitConfirmDialog = false
                  finish()
                },
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.testTag("confirm_exit_app_button"),
              ) {
                Text(strings.exitConfirmAction)
              }
            },
            dismissButton = {
              TextButton(
                onClick = { showExitConfirmDialog = false },
                modifier = Modifier.testTag("cancel_exit_app_button"),
              ) {
                Text(strings.exitStayAction)
              }
            },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val action =
      intent.getStringExtra(com.example.widget.SmaranHomeWidgetProvider.EXTRA_WIDGET_ACTION)
    if (!action.isNullOrBlank()) {
      widgetActionFlow.value = action
    }
  }
}
