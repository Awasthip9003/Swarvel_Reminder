package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Translate
import com.example.R
import com.example.news.NewsArticle
import com.example.news.NewsTopic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyTransactionEntity
import com.example.data.MoneyTransactionType
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.panchang.DailyRashiBhavishya
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.HinduPanchangInfo
import androidx.compose.ui.draw.shadow
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.WarmFabTopDark
import com.example.ui.theme.threeDAuraBackdrop
import com.example.ui.theme.threeDBevelBorder
import com.example.ui.theme.threeDTopGloss
import java.util.Calendar
import kotlinx.coroutines.launch

private val AvatarRingBrush = Brush.linearGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight))
private val CoralPillBrush = Brush.horizontalGradient(listOf(CoralAccentStart, CoralAccentEnd))

private enum class DashboardTab {
  TODAY,
  CALENDAR,
  MONEY,
  NEWS,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmaranScreen(
  uiState: TaskUiState,
  newsUiState: NewsUiState,
  onRequestNotificationPermission: () -> Unit,
  onRequestExactAlarmPermission: () -> Unit,
  onSelectFilter: (TaskFilter) -> Unit,
  onAddClick: () -> Unit,
  onVoiceCreateClick: () -> Unit,
  onEditTask: (TaskEntity) -> Unit,
  onToggleComplete: (TaskEntity) -> Unit,
  onSnoozeTask: (TaskEntity) -> Unit,
  onSkipTask: (TaskEntity) -> Unit,
  onRestoreTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  onSpeakPreview: (String) -> Unit,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onSelectRashi: (Int) -> Unit,
  onListenRashi: (DailyRashiBhavishya) -> Unit,
  onListenBirthdayWish: () -> Unit,
  onSelectNewsTopic: (NewsTopic) -> Unit,
  onRefreshNews: () -> Unit,
  onListenTopHeadlines: (List<NewsArticle>) -> Unit,
  onListenNewsText: (String) -> Unit,
  onListenNewsTextWithSpeed: (String, Float) -> Unit = { text, _ -> onListenNewsText(text) },
  onAddNewsReminder: (String) -> Unit,
  onShiftOnThisDayDate: (Int) -> Unit,
  onRefreshOnThisDay: () -> Unit,
  onAddFestivalReminder: (String, Long) -> Unit,
  onToggleMorningPanchang: (Boolean) -> Unit,
  onPickMorningPanchangTime: () -> Unit,
  onOpenSheetSettings: () -> Unit,
  onOpenVoiceSettings: () -> Unit,
  onOpenVoiceTest: () -> Unit = {},
  onOpenVoiceHelp: () -> Unit = {},
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onEditUserName: () -> Unit,
  onOpenContact: () -> Unit,
  onSyncNow: () -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onDismissBanner: () -> Unit,
  onRequestExitApp: () -> Unit,
  isSpeaking: Boolean = false,
  speakingLabel: String? = null,
  onStopSpeaking: () -> Unit = {},
  onToggleInternetAutoSync: (Boolean) -> Unit = {},
  onExportLocalBackup: () -> Unit = {},
  onImportLocalBackup: () -> Unit = {},
  onEnsureOnlineContentLoaded: () -> Unit = {},
  onAddMoneyLoan: () -> Unit = {},
  onEditMoneyLoan: (MoneyLoanEntity) -> Unit = {},
  onSendMoneySms: (MoneyLoanEntity) -> Unit = {},
  onToggleMoneyReturned: (MoneyLoanEntity) -> Unit = {},
  onDeleteMoneyLoan: (MoneyLoanEntity) -> Unit = {},
  onListenMoneyLoan: (MoneyLoanEntity) -> Unit = {},
  onCallMoneyPerson: (String) -> Unit = {},
  onRecordMoneyTransaction: (
    MoneyLoanEntity,
    MoneyTransactionType,
    Double,
    String,
    Long,
    Boolean,
  ) -> Unit = { _, _, _, _, _, _ -> },
  onExtendMoneyLoan: (MoneyLoanEntity, Long, String, Boolean) -> Unit = { _, _, _, _ -> },
  onSaveAllMoneyPdf: (List<MoneyLoanEntity>, Map<String, List<MoneyTransactionEntity>>) -> Unit = { _, _ -> },
  onSendAllMoneyPdf: (List<MoneyLoanEntity>, Map<String, List<MoneyTransactionEntity>>) -> Unit = { _, _ -> },
  onSavePersonMoneyPdf: (MoneyLoanEntity, List<MoneyTransactionEntity>) -> Unit = { _, _ -> },
  onSendPersonMoneyPdf: (MoneyLoanEntity, List<MoneyTransactionEntity>) -> Unit = { _, _ -> },
  onOpenHomePreferences: () -> Unit = {},
  onUndoTaskAction: () -> Unit = {},
  onAddTaskForDate: (Long) -> Unit = { onAddClick() },
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
  val pagerState =
    rememberPagerState(
      initialPage = DashboardTab.TODAY.ordinal,
      pageCount = { DashboardTab.entries.size },
    )
  val activeTab = DashboardTab.entries[pagerState.currentPage]
  var showTimelineAndHistory by rememberSaveable { mutableStateOf(false) }
  var selectedMoneyLoanId by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedCalendarDayKey by rememberSaveable { mutableStateOf<Long?>(null) }
  var newsSection by rememberSaveable { mutableStateOf(NewsSection.DAILY_NEWS) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf<TaskCategory?>(null) }
  var taskPendingDeletion by remember { mutableStateOf<TaskEntity?>(null) }
  var extendingLoanFromToday by remember { mutableStateOf<MoneyLoanEntity?>(null) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var logoColorStyle by rememberSaveable { mutableStateOf(SwarVelColorStyle.SPECTRUM) }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val drawerScope = rememberCoroutineScope()
  val density = LocalDensity.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val focusManager = LocalFocusManager.current
  val isImeVisible = WindowInsets.ime.getBottom(density) > 0
  var isInputFocused by remember { mutableStateOf(false) }

  BackHandler {
    when {
      isImeVisible || isInputFocused -> {
        keyboardController?.hide()
        focusManager.clearFocus(force = true)
      }
      drawerState.isOpen -> drawerScope.launch { drawerState.close() }
      showTimelineAndHistory -> showTimelineAndHistory = false
      activeTab == DashboardTab.MONEY && selectedMoneyLoanId != null -> selectedMoneyLoanId = null
      activeTab != DashboardTab.TODAY -> {
        drawerScope.launch { pagerState.animateScrollToPage(DashboardTab.TODAY.ordinal) }
      }
      else -> onRequestExitApp()
    }
  }

  LaunchedEffect(activeTab) {
    if (activeTab != DashboardTab.MONEY) {
      selectedMoneyLoanId = null
    }
  }

  LaunchedEffect(uiState.statusBannerMessage) {
    uiState.statusBannerMessage?.let { msg ->
      val hasUndo = uiState.undoableTaskSnapshot != null
      val result =
        snackbarHostState.showSnackbar(
          message = msg,
          actionLabel = if (hasUndo) strings.undoActionBtn else null,
          duration = SnackbarDuration.Short,
        )
      if (result == SnackbarResult.ActionPerformed && hasUndo) {
        onUndoTaskAction()
      }
      onDismissBanner()
    }
  }

  LaunchedEffect(activeTab, newsSection) {
    if (activeTab == DashboardTab.NEWS) {
      onEnsureOnlineContentLoaded()
    }
  }

  LaunchedEffect(uiState.syncSettings.preferredCategories) {
    val current = selectedCategory
    if (current != null && current !in uiState.syncSettings.preferredCategories) {
      selectedCategory = null
    }
  }

  val isDarkScreen = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val bgColor = MaterialTheme.colorScheme.background

  val minuteBucket = uiState.currentTimeMillis / 60_000L

  val timeGreeting =
    remember(uiState.syncSettings.language, minuteBucket) {
      val hour =
        Calendar.getInstance().apply { timeInMillis = uiState.currentTimeMillis }.get(Calendar.HOUR_OF_DAY)
      when {
        hour < 12 -> strings.greetingMorning
        hour < 17 -> strings.greetingAfternoon
        else -> strings.greetingEvening
      }
    }

  ModalNavigationDrawer(
    drawerState = drawerState,
    gesturesEnabled = drawerState.isOpen,
    drawerContent = {
      ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.widthIn(max = 340.dp).testTag("left_more_drawer"),
      ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
          Row(
            modifier =
              Modifier.fillMaxWidth().padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              SwarVelBrandBadge(
                colorStyle = logoColorStyle,
                onDarkOrHeroBackground = isDarkScreen,
                fontSize = 18.sp,
                emblemSize = 24.dp,
                contentDescription = strings.brandLogoSwitchDesc,
                onClick = { logoColorStyle = logoColorStyle.next() },
                modifier = Modifier.testTag("drawer_swarvel_logo"),
              )
              Text(
                text = strings.moreTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = { drawerScope.launch { drawerState.close() } },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("close_drawer_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = strings.closeBtn,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          SwarVelColorPaletteSelector(
            selectedStyle = logoColorStyle,
            onDarkOrHeroBackground = isDarkScreen,
            onSelectStyle = { logoColorStyle = it },
            paletteLabel = strings.paletteStyleLabel,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

          MoreTabContent(
            uiState = uiState,
            strings = strings,
            onOpenVoiceSettings = {
              drawerScope.launch { drawerState.close() }
              onOpenVoiceSettings()
            },
            onOpenVoiceTest = {
              drawerScope.launch { drawerState.close() }
              onOpenVoiceTest()
            },
            onOpenVoiceHelp = {
              drawerScope.launch { drawerState.close() }
              onOpenVoiceHelp()
            },
            onEditUserName = {
              drawerScope.launch { drawerState.close() }
              onEditUserName()
            },
            onOpenSheetSettings = {
              drawerScope.launch { drawerState.close() }
              onOpenSheetSettings()
            },
            onToggleMorningPanchang = onToggleMorningPanchang,
            onPickMorningPanchangTime = {
              drawerScope.launch { drawerState.close() }
              onPickMorningPanchangTime()
            },
            onPreviewMorningPanchang = {
              val todayInfo =
                HinduPanchangEngine.forMillis(
                  uiState.currentTimeMillis,
                  uiState.syncSettings.language,
                )
              onListenPanchang(todayInfo)
            },
            onToggleInternetAutoSync = onToggleInternetAutoSync,
            onExportLocalBackup = {
              drawerScope.launch { drawerState.close() }
              onExportLocalBackup()
            },
            onImportLocalBackup = {
              drawerScope.launch { drawerState.close() }
              onImportLocalBackup()
            },
            onOpenMoneyLedger = {
              showTimelineAndHistory = false
              drawerScope.launch {
                drawerState.close()
                pagerState.animateScrollToPage(DashboardTab.MONEY.ordinal)
              }
            },
            onOpenTimelineHistory = {
              showTimelineAndHistory = true
              drawerScope.launch { drawerState.close() }
            },
            onOpenHomePreferences = {
              drawerScope.launch { drawerState.close() }
              onOpenHomePreferences()
            },
          )
        }
      }
    },
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(bgColor)
          .threeDAuraBackdrop(isDarkScreen)
          .onFocusChanged { isInputFocused = it.hasFocus }
    ) {
      Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          TopAppBar(
              colors =
                TopAppBarDefaults.topAppBarColors(
                  containerColor = Color.Transparent,
                  titleContentColor = MaterialTheme.colorScheme.onBackground,
                  navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                  actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                ),
              navigationIcon = {
                val navCircleBg = MaterialTheme.colorScheme.surfaceVariant
                if (showTimelineAndHistory) {
                  IconButton(
                    onClick = { showTimelineAndHistory = false },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("timeline_back_btn"),
                  ) {
                    Box(
                      modifier = Modifier.size(38.dp).clip(CircleShape).background(navCircleBg),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeBtn,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                } else if (activeTab == DashboardTab.MONEY && selectedMoneyLoanId != null) {
                  IconButton(
                    onClick = { selectedMoneyLoanId = null },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("money_ledger_back_btn"),
                  ) {
                    Box(
                      modifier = Modifier.size(38.dp).clip(CircleShape).background(navCircleBg),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.closeBtn,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                } else {
                  IconButton(
                    onClick = { drawerScope.launch { drawerState.open() } },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("drawer_menu_button"),
                  ) {
                    Box(
                      modifier = Modifier.size(38.dp).clip(CircleShape).background(navCircleBg),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = strings.navMore,
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              },
              title = {
                val activeLedgerLoan =
                  remember(activeTab, selectedMoneyLoanId, uiState.moneyLoans) {
                    if (activeTab == DashboardTab.MONEY && selectedMoneyLoanId != null) {
                      uiState.moneyLoans.firstOrNull { it.id == selectedMoneyLoanId }
                    } else {
                      null
                    }
                  }
                if (showTimelineAndHistory) {
                  Text(
                    text = strings.timelineHistoryScreenTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                } else if (activeTab == DashboardTab.TODAY) {
                  Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    val displayName = uiState.syncSettings.userName.ifBlank { strings.appTitle }
                    SwarVelBrandBadge(
                      colorStyle = logoColorStyle,
                      onDarkOrHeroBackground = isDarkScreen,
                      fontSize = 14.sp,
                      emblemSize = 17.dp,
                      contentDescription = strings.brandLogoSwitchDesc,
                      onClick = { logoColorStyle = logoColorStyle.next() },
                      modifier = Modifier.testTag("topbar_swarvel_logo"),
                    )
                    Text(
                      text = "$timeGreeting, $displayName!",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = MaterialTheme.colorScheme.onBackground,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                } else {
                  Text(
                    text =
                      when (activeTab) {
                        DashboardTab.MONEY -> activeLedgerLoan?.personName ?: strings.moneySectionTitle
                        DashboardTab.NEWS -> strings.newsScreenTitle
                        DashboardTab.CALENDAR -> strings.navCalendar
                        else -> strings.appTitle
                      },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              },
              actions = {
                ThreeDSoftPill(
                  onClick = { showLanguageDialog = true },
                  selected = false,
                  accentColor = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.testTag("language_toggle_button"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Translate,
                      contentDescription = strings.chooseLanguageTitle,
                      tint = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = uiState.syncSettings.language.shortBadgeLabel(),
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                IconButton(
                  onClick = {
                    onSelectThemeMode(
                      if (isDarkScreen) AppThemeMode.LIGHT else AppThemeMode.DARK
                    )
                  },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("theme_toggle_shortcut"),
                ) {
                  Icon(
                    imageVector =
                      if (isDarkScreen) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = strings.themeToggleDesc,
                    tint = MaterialTheme.colorScheme.onSurface,
                  )
                }

                IconButton(
                  onClick = onOpenContact,
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("developer_shortcut_button"),
                ) {
                  Box(
                    modifier =
                      Modifier.size(32.dp)
                        .clip(CircleShape)
                        .background(AvatarRingBrush)
                        .padding(1.8.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Image(
                      painter = painterResource(id = R.drawable.img_developer_pradip),
                      contentDescription = strings.contactPageTitle,
                      contentScale = ContentScale.Crop,
                      alignment = Alignment.TopCenter,
                      modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                  }
                }

                val syncVisualState =
                  remember(
                    uiState.syncSettings.sheetWebAppUrl,
                    uiState.syncSettings.lastSyncStatus,
                    uiState.pendingSyncCount,
                    uiState.backgroundSyncState,
                  ) {
                    resolveSheetSyncVisualState(
                      uiState.syncSettings,
                      uiState.pendingSyncCount,
                      uiState.backgroundSyncState,
                    )
                  }
                IconButton(
                  onClick = onSyncNow,
                  enabled = !uiState.isSyncing,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("sync_now_button"),
                ) {
                  if (uiState.isSyncing) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(18.dp),
                      strokeWidth = 2.dp,
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Rounded.Sync,
                      contentDescription = strings.syncNowDesc,
                      tint =
                        when (syncVisualState) {
                          SheetSyncVisualState.FAILED, SheetSyncVisualState.UNAUTHORIZED ->
                            MaterialTheme.colorScheme.error
                          SheetSyncVisualState.PENDING -> MaterialTheme.colorScheme.tertiary
                          else -> MaterialTheme.colorScheme.onBackground
                        },
                    )
                  }
                }
              },
            )
        },
      floatingActionButton = {
        if (
          showTimelineAndHistory ||
            activeTab == DashboardTab.TODAY ||
            activeTab == DashboardTab.CALENDAR
        ) {
          Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Complementary Warm Sunset Coral Voice Mic Capsule FAB with subtle breathing pulse
            val micFabTransition = rememberInfiniteTransition(label = "voice_fab_mic_pulse")
            val micFabScale by
              micFabTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.14f,
                animationSpec =
                  infiniteRepeatable(
                    animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                  ),
                label = "voice_fab_icon_scale",
              )
            ThreeDPushSurface(
              onClick = onVoiceCreateClick,
              shape = RoundedCornerShape(999.dp),
              cornerRadius = 999.dp,
              topColor = CoralAccentStart,
              midColor = CoralSecondary,
              deepColor = CoralAccentEnd,
              elevation = 6.dp,
              modifier = Modifier.testTag("voice_add_fab"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Mic,
                  contentDescription = strings.speakFabLabel,
                  tint = Color.White,
                  modifier =
                    Modifier.size(20.dp).graphicsLayer {
                      scaleX = micFabScale
                      scaleY = micFabScale
                    },
                )
                Text(
                  text = strings.speakFabLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
            }

            // Signature Indigo-to-Teal Capsule Primary "+ Create Reminder" FAB
            ThreeDPushSurface(
              onClick = {
                val calDay = selectedCalendarDayKey
                if (activeTab == DashboardTab.CALENDAR && calDay != null) {
                  onAddTaskForDate(
                    computeCalendarPrefillMillis(
                      dayStartMillis = calDay,
                      nowMillis = uiState.currentTimeMillis,
                      defaultHour = uiState.syncSettings.morningPanchangHour,
                      defaultMinute = uiState.syncSettings.morningPanchangMinute,
                    )
                  )
                } else {
                  onAddClick()
                }
              },
              shape = RoundedCornerShape(999.dp),
              cornerRadius = 999.dp,
              topColor = HeroStartLight,
              midColor = HeroMidLight,
              deepColor = HeroEndLight,
              elevation = 7.dp,
              modifier = Modifier.testTag("add_task_fab"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AddAlert,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = strings.createReminderFab,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
            }
          }
        }
      },
      bottomBar = {
        Column(modifier = Modifier.fillMaxWidth()) {
          AnimatedVisibility(
            visible = isSpeaking,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
          ) {
            VoicePlaybackControlBar(
              label = speakingLabel,
              strings = strings,
              onStop = onStopSpeaking,
            )
          }
          SmaranBottomBar(
            activeTab = activeTab,
            showTimelineOverlay = showTimelineAndHistory,
            strings = strings,
            onSelectTab = { tab ->
              val wasTimeline = showTimelineAndHistory
              showTimelineAndHistory = false
              drawerScope.launch {
                if (pagerState.currentPage != tab.ordinal) {
                  if (wasTimeline) {
                    pagerState.scrollToPage(tab.ordinal)
                  } else {
                    pagerState.animateScrollToPage(tab.ordinal)
                  }
                }
              }
            },
          )
        }
      },
    ) { innerPadding ->
      Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          CurrentDateAndTimeStrip(
            currentTimeMillis = uiState.currentTimeMillis,
            language = uiState.syncSettings.language,
            modifier = Modifier.widthIn(max = 680.dp),
          )
        }

        AnimatedContent(
          targetState = showTimelineAndHistory,
          transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 18 }) togetherWith
              fadeOut(tween(160))
          },
          modifier = Modifier.weight(1f).fillMaxWidth(),
          label = "main_content_or_timeline",
        ) { timelineOpen ->
          if (timelineOpen) {
            Box(modifier = Modifier.fillMaxSize()) {
              TimelineAndHistoryTab(
                uiState = uiState,
                strings = strings,
                onVoiceCreateClick = onVoiceCreateClick,
                onRestoreTask = onRestoreTask,
                onDeleteTask = { taskPendingDeletion = it },
                onMarkDone = onToggleComplete,
                onEditTask = onEditTask,
              )
            }
          } else {
            HorizontalPager(
              state = pagerState,
              beyondViewportPageCount = 1,
              key = { page -> DashboardTab.entries[page].name },
              modifier = Modifier.fillMaxSize(),
            ) { page ->
            when (DashboardTab.entries[page]) {
              DashboardTab.TODAY -> {
                TodayDashboardTab(
                  uiState = uiState,
                  strings = strings,
                  searchQuery = searchQuery,
                  onSearchQueryChange = { searchQuery = it },
                  selectedCategory = selectedCategory,
                  onSelectCategory = { selectedCategory = it },
                  onRequestNotificationPermission = onRequestNotificationPermission,
                  onRequestExactAlarmPermission = onRequestExactAlarmPermission,
                  onMarkDone = onToggleComplete,
                  onSnooze = onSnoozeTask,
                  onSkip = onSkipTask,
                  onEditTask = onEditTask,
                  onSpeakPreview = onSpeakPreview,
                  onListenPanchang = onListenPanchang,
                  onAddFestivalReminder = onAddFestivalReminder,
                  onSelectRashi = onSelectRashi,
                  onListenRashi = onListenRashi,
                  onListenBirthdayWish = onListenBirthdayWish,
                  onRestoreTask = onRestoreTask,
                  onDeleteTask = { taskPendingDeletion = it },
                  onOpenMoneyLedger = {
                    drawerScope.launch { pagerState.animateScrollToPage(DashboardTab.MONEY.ordinal) }
                  },
                  onAddMoneyLoan = onAddMoneyLoan,
                  onSendMoneySms = onSendMoneySms,
                  onToggleMoneyReturned = onToggleMoneyReturned,
                  onExtendMoneyLoan = { extendingLoanFromToday = it },
                  onOpenHomePreferences = onOpenHomePreferences,
                  onOpenSheetSettings = onOpenSheetSettings,
                  onAddClick = onAddClick,
                )
              }

              DashboardTab.CALENDAR -> {
                CalendarTabContent(
                  uiState = uiState,
                  strings = strings,
                  onMarkDone = onToggleComplete,
                  onSnooze = onSnoozeTask,
                  onSkip = onSkipTask,
                  onEditTask = onEditTask,
                  onSpeakPreview = onSpeakPreview,
                  onListenPanchang = onListenPanchang,
                  onAddFestivalReminder = onAddFestivalReminder,
                  onDeleteTask = { taskPendingDeletion = it },
                  selectedDayKey = selectedCalendarDayKey,
                  onSelectDayKey = { selectedCalendarDayKey = it },
                  onAddReminderForSelectedDay = { dayStart ->
                    onAddTaskForDate(
                      computeCalendarPrefillMillis(
                        dayStartMillis = dayStart,
                        nowMillis = uiState.currentTimeMillis,
                        defaultHour = uiState.syncSettings.morningPanchangHour,
                        defaultMinute = uiState.syncSettings.morningPanchangMinute,
                      )
                    )
                  },
                )
              }

              DashboardTab.MONEY -> {
                MoneyLedgerContent(
                  loans = uiState.moneyLoans,
                  transactions = uiState.moneyTransactions,
                  isLoading = !uiState.isSettingsLoaded,
                  nowMillis = uiState.currentTimeMillis,
                  language = uiState.syncSettings.language,
                  strings = strings,
                  onAddMoney = onAddMoneyLoan,
                  onEditMoney = onEditMoneyLoan,
                  onCallPerson = onCallMoneyPerson,
                  onSendSms = onSendMoneySms,
                  onToggleReturned = onToggleMoneyReturned,
                  onDeleteMoney = onDeleteMoneyLoan,
                  onListenMoney = onListenMoneyLoan,
                  onRecordTransaction = onRecordMoneyTransaction,
                  onExtendDueDate = onExtendMoneyLoan,
                  onSaveAllPdf = onSaveAllMoneyPdf,
                  onSendAllPdf = onSendAllMoneyPdf,
                  onSavePersonPdf = onSavePersonMoneyPdf,
                  onSendPersonPdf = onSendPersonMoneyPdf,
                  selectedLoanId = selectedMoneyLoanId,
                  onSelectLoanId = { selectedMoneyLoanId = it },
                )
              }

              DashboardTab.NEWS -> {
                NewsAndDinvisheshTab(
                  newsUiState = newsUiState,
                  language = uiState.syncSettings.language,
                  strings = strings,
                  selectedSection = newsSection,
                  onSelectSection = { newsSection = it },
                  onSelectTopic = onSelectNewsTopic,
                  onRefreshNews = onRefreshNews,
                  onListenTopHeadlines = onListenTopHeadlines,
                  onListenText = onListenNewsText,
                  onListenTextWithSpeed = onListenNewsTextWithSpeed,
                  onAddNewsReminder = onAddNewsReminder,
                  onShiftOnThisDayDate = onShiftOnThisDayDate,
                  onRefreshOnThisDay = onRefreshOnThisDay,
                  isSpeaking = isSpeaking,
                  onStopSpeaking = onStopSpeaking,
                  isOnline = uiState.isOnline,
                  currentTimeMillis = uiState.currentTimeMillis,
                )
              }
            }
          }
          }
        }
      }
    }
    }
  }

  taskPendingDeletion?.let { pendingTask ->
    AlertDialog(
      onDismissRequest = { taskPendingDeletion = null },
      icon = {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(text = strings.deleteConfirmTitle) },
      text = { Text(text = strings.deleteConfirmMessage(pendingTask.title)) },
      confirmButton = {
        Button(
          onClick = {
            onDeleteTask(pendingTask)
            taskPendingDeletion = null
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("confirm_delete_button"),
        ) {
          Text(strings.deleteBtn)
        }
      },
      dismissButton = {
        TextButton(
          onClick = { taskPendingDeletion = null },
          modifier = Modifier.testTag("cancel_delete_button"),
        ) {
          Text(strings.cancel)
        }
      },
    )
  }

  extendingLoanFromToday?.let { loan ->
    ExtendDueDateDialog(
      loan = loan,
      language = uiState.syncSettings.language,
      strings = strings,
      onDismiss = { extendingLoanFromToday = null },
      onConfirmExtend = { newDue, note, sendSms ->
        onExtendMoneyLoan(loan, newDue, note, sendSms)
        extendingLoanFromToday = null
      },
    )
  }

  if (showLanguageDialog) {
    LanguagePickerDialog(
      currentLanguage = uiState.syncSettings.language,
      strings = strings,
      onSelectLanguage = { chosen ->
        onSelectLanguage(chosen)
        showLanguageDialog = false
      },
      onDismiss = { showLanguageDialog = false },
    )
  }
}

@Composable
private fun VoicePlaybackControlBar(
  label: String?,
  strings: UiStrings,
  onStop: () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer,
    tonalElevation = 6.dp,
    shadowElevation = 10.dp,
    border = threeDBevelBorder(isDark = isDark, accentColor = MaterialTheme.colorScheme.primary),
    modifier = Modifier.fillMaxWidth().testTag("voice_playback_control_bar"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 40.dp,
        cornerRadius = 12.dp,
        topColor = WarmFabTopDark,
        bottomColor = CoralAccentEnd,
        ledgeColor = CoralLedgeDeep,
      ) {
        val eqTransition = rememberInfiniteTransition(label = "mini_tts_equalizer")
        val eqPhase by
          eqTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec =
              infiniteRepeatable(
                animation = tween(durationMillis = 820, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
              ),
            label = "mini_eq_phase",
          )
        Canvas(modifier = Modifier.size(20.dp)) {
          val bars = 4
          val gap = size.width * 0.12f
          val barW = (size.width - gap * (bars - 1)) / bars
          for (i in 0 until bars) {
            val wave = kotlin.math.sin(eqPhase + i * 1.1f).toFloat() * 0.5f + 0.5f
            val h = size.height * (0.28f + wave * 0.68f)
            drawRoundRect(
              color = Color.White,
              topLeft = Offset(i * (barW + gap), (size.height - h) / 2f),
              size = Size(barW, h),
              cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
          }
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = strings.voicePlayingLabel,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
        if (!label.isNullOrBlank()) {
          Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      ThreeDPushSurface(
        onClick = onStop,
        topColor = Azure3DTop,
        midColor = Azure3DMid,
        deepColor = Azure3DDeep,
        ledgeColor = HeroStartLight,
        modifier = Modifier.testTag("stop_voice_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.StopCircle,
            contentDescription = strings.stopVoiceBtn,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = strings.stopVoiceBtn,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }
    }
  }
}

@Composable
private fun SmaranBottomBar(
  activeTab: DashboardTab,
  showTimelineOverlay: Boolean,
  strings: UiStrings,
  onSelectTab: (DashboardTab) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 4.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.75f),
      )
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BottomNavTabItem(
          label = strings.navToday,
          icon = Icons.Rounded.Today,
          selected = !showTimelineOverlay && activeTab == DashboardTab.TODAY,
          modifier = Modifier.weight(1f).testTag("nav_today_tab"),
          onClick = { onSelectTab(DashboardTab.TODAY) },
        )
        BottomNavTabItem(
          label = strings.navCalendar,
          icon = Icons.Rounded.CalendarMonth,
          selected = !showTimelineOverlay && activeTab == DashboardTab.CALENDAR,
          modifier = Modifier.weight(1f).testTag("nav_calendar_tab"),
          onClick = { onSelectTab(DashboardTab.CALENDAR) },
        )
        BottomNavTabItem(
          label = strings.catMoney,
          icon = Icons.Rounded.CurrencyRupee,
          selected = !showTimelineOverlay && activeTab == DashboardTab.MONEY,
          modifier = Modifier.weight(1f).testTag("nav_money_tab"),
          onClick = { onSelectTab(DashboardTab.MONEY) },
        )
        BottomNavTabItem(
          label = strings.navNews,
          icon = Icons.Rounded.Newspaper,
          selected = !showTimelineOverlay && activeTab == DashboardTab.NEWS,
          modifier = Modifier.weight(1f).testTag("nav_news_tab"),
          onClick = { onSelectTab(DashboardTab.NEWS) },
        )
      }
    }
  }
}

@Composable
private fun BottomNavTabItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val animatedScale by
    animateFloatAsState(
      targetValue = if (selected) 1.1f else 1.0f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
      label = "tab_icon_scale",
    )
  val activeTint = MaterialTheme.colorScheme.primary
  val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant
  val animatedContentColor by
    animateColorAsState(
      targetValue = if (selected) activeTint else inactiveTint,
      animationSpec = tween(durationMillis = 180),
      label = "tab_content_color",
    )
  val animatedPillColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        else Color.Transparent,
      animationSpec = tween(durationMillis = 180),
      label = "tab_pill_color",
    )

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .padding(vertical = 3.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(999.dp))
          .background(animatedPillColor)
          .padding(horizontal = 10.dp, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = animatedContentColor,
        modifier =
          Modifier.size(20.dp).graphicsLayer(scaleX = animatedScale, scaleY = animatedScale),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = animatedContentColor,
      textAlign = androidx.compose.ui.text.style.TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun LanguagePickerDialog(
  currentLanguage: AppLanguage,
  strings: UiStrings,
  onSelectLanguage: (AppLanguage) -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    icon = {
      Icon(
        imageVector = Icons.Rounded.Translate,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = { Text(text = strings.chooseLanguageTitle) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { option ->
          val selected = option == currentLanguage
          Surface(
            shape = RoundedCornerShape(14.dp),
            color =
              if (selected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border =
              BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
              ),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelectLanguage(option) }
                .minimumInteractiveComponentSize()
                .testTag("lang_option_${option.code}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = option.nativeDisplayName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color =
                  if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurface,
              )
              Icon(
                imageVector =
                  if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )
}

private fun computeCalendarPrefillMillis(
  dayStartMillis: Long,
  nowMillis: Long,
  defaultHour: Int,
  defaultMinute: Int,
): Long {
  val targetCal =
    Calendar.getInstance().apply {
      timeInMillis = dayStartMillis
      set(Calendar.HOUR_OF_DAY, defaultHour.coerceIn(0, 23))
      set(Calendar.MINUTE, defaultMinute.coerceIn(0, 59))
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
  val todayStart = startOfDayMillis(nowMillis)
  if (dayStartMillis == todayStart && targetCal.timeInMillis <= nowMillis + 60_000L) {
    return nowMillis + 15 * 60_000L
  }
  return targetCal.timeInMillis
}
