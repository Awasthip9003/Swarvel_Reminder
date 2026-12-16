package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import java.util.Calendar
import kotlinx.coroutines.launch

private val AvatarRingBrush = Brush.linearGradient(listOf(CoralAccentStart, GoldGlow))
private val CoralPillBrush = Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd))

private enum class DashboardTab {
  TODAY,
  NEWS,
  TIMELINE,
  CALENDAR,
  HISTORY,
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
  onAddNewsReminder: (String) -> Unit,
  onShiftOnThisDayDate: (Int) -> Unit,
  onRefreshOnThisDay: () -> Unit,
  onAddFestivalReminder: (String, Long) -> Unit,
  onToggleMorningPanchang: (Boolean) -> Unit,
  onPickMorningPanchangTime: () -> Unit,
  onOpenSheetSettings: () -> Unit,
  onOpenVoiceSettings: () -> Unit,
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
) {
  val snackbarHostState = remember { SnackbarHostState() }
  val strings = AppStrings.forLanguage(uiState.syncSettings.language)
  var activeTab by rememberSaveable { mutableStateOf(DashboardTab.TODAY) }
  var showMoneyLedger by rememberSaveable { mutableStateOf(false) }
  var newsSection by rememberSaveable { mutableStateOf(NewsSection.DAILY_NEWS) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf<TaskCategory?>(null) }
  var taskPendingDeletion by remember { mutableStateOf<TaskEntity?>(null) }
  var extendingLoanFromToday by remember { mutableStateOf<MoneyLoanEntity?>(null) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var logoColorStyle by rememberSaveable { mutableStateOf(SwarVelColorStyle.SPECTRUM) }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val drawerScope = rememberCoroutineScope()

  BackHandler {
    when {
      drawerState.isOpen -> drawerScope.launch { drawerState.close() }
      showMoneyLedger -> showMoneyLedger = false
      activeTab != DashboardTab.TODAY -> activeTab = DashboardTab.TODAY
      else -> onRequestExitApp()
    }
  }

  LaunchedEffect(uiState.statusBannerMessage) {
    uiState.statusBannerMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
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
            onOpenMoneyLedger = {
              drawerScope.launch { drawerState.close() }
              showMoneyLedger = true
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
    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
      Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
          if (showMoneyLedger || activeTab != DashboardTab.TIMELINE) {
            TopAppBar(
              colors =
                TopAppBarDefaults.topAppBarColors(
                  containerColor = Color.Transparent,
                  titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
              navigationIcon = {
                if (showMoneyLedger) {
                  IconButton(
                    onClick = { showMoneyLedger = false },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("money_ledger_back_btn"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                      contentDescription = strings.closeBtn,
                      tint = MaterialTheme.colorScheme.onBackground,
                    )
                  }
                } else {
                  IconButton(
                    onClick = { drawerScope.launch { drawerState.open() } },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("drawer_menu_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Menu,
                      contentDescription = strings.navMore,
                      tint = MaterialTheme.colorScheme.onBackground,
                    )
                  }
                }
              },
              title = {
                if (showMoneyLedger) {
                  Text(
                    text = strings.moneySectionTitle,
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
                      fontSize = 15.sp,
                      emblemSize = 18.dp,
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
                        DashboardTab.NEWS -> strings.newsScreenTitle
                        DashboardTab.CALENDAR -> strings.navCalendar
                        DashboardTab.HISTORY -> strings.historyScreenTitle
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
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(999.dp))
                      .clickable { showLanguageDialog = true }
                      .testTag("language_toggle_button"),
                  contentAlignment = Alignment.Center,
                ) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = strings.chooseLanguageTitle,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp),
                      )
                      Text(
                        text = uiState.syncSettings.language.shortBadgeLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                      )
                    }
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
                    tint = MaterialTheme.colorScheme.primary,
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
                    )
                  }
                }
              },
            )
          }
        },
      floatingActionButton = {
        if (
          !showMoneyLedger &&
            (activeTab == DashboardTab.TODAY ||
              activeTab == DashboardTab.CALENDAR ||
              activeTab == DashboardTab.TIMELINE)
        ) {
          Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // Secondary quick Voice Mic FAB
            Surface(
              shape = CircleShape,
              color = Color.Transparent,
              shadowElevation = 6.dp,
              modifier =
                Modifier.size(46.dp)
                  .clip(CircleShape)
                  .background(CoralPillBrush)
                  .clickable(onClick = onVoiceCreateClick)
                  .minimumInteractiveComponentSize()
                  .testTag("voice_add_fab"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Mic,
                  contentDescription = strings.speakFabLabel,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
                )
              }
            }

            // Primary Extended "+ Create Reminder" FAB matching screenshot
            val fabBrush =
              remember(isDarkScreen) {
                Brush.linearGradient(
                  if (isDarkScreen) listOf(HeroMidDark, HeroEndDark)
                  else listOf(HeroStartLight, HeroMidLight)
                )
              }
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color.Transparent,
              shadowElevation = 8.dp,
              modifier =
                Modifier.height(52.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .background(fabBrush)
                  .clickable(onClick = onAddClick)
                  .minimumInteractiveComponentSize()
                  .testTag("add_task_fab"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(22.dp),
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
          SmaranFourTabBottomBar(
            activeTab = activeTab,
            strings = strings,
            onSelectTab = { tab ->
              showMoneyLedger = false
              activeTab = tab
            },
          )
        }
      },
    ) { innerPadding ->
      Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .then(
                if (!showMoneyLedger && activeTab == DashboardTab.TIMELINE) {
                  Modifier.statusBarsPadding()
                } else {
                  Modifier
                }
              )
              .padding(horizontal = 16.dp, vertical = 4.dp),
          contentAlignment = Alignment.Center,
        ) {
          CurrentDateAndTimeStrip(
            currentTimeMillis = uiState.currentTimeMillis,
            language = uiState.syncSettings.language,
            modifier = Modifier.widthIn(max = 680.dp),
          )
        }

        if (showMoneyLedger) {
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            MoneyLedgerContent(
              loans = uiState.moneyLoans,
              transactions = uiState.moneyTransactions,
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
            )
          }
        } else {
          AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
              (fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                  scaleIn(initialScale = 0.96f, animationSpec = tween(220, easing = LinearOutSlowInEasing)))
                .togetherWith(fadeOut(animationSpec = tween(160, easing = FastOutLinearInEasing)))
            },
            label = "FiveTabTransition",
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) { tab ->
            when (tab) {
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
                  onOpenMoneyLedger = { showMoneyLedger = true },
                  onAddMoneyLoan = onAddMoneyLoan,
                  onSendMoneySms = onSendMoneySms,
                  onToggleMoneyReturned = onToggleMoneyReturned,
                  onExtendMoneyLoan = { extendingLoanFromToday = it },
                  onOpenHomePreferences = onOpenHomePreferences,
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
                onAddNewsReminder = onAddNewsReminder,
                onShiftOnThisDayDate = onShiftOnThisDayDate,
                onRefreshOnThisDay = onRefreshOnThisDay,
                isSpeaking = isSpeaking,
                onStopSpeaking = onStopSpeaking,
                isOnline = uiState.isOnline,
                currentTimeMillis = uiState.currentTimeMillis,
              )
            }

            DashboardTab.TIMELINE -> {
              ProgressDashboardTab(
                uiState = uiState,
                strings = strings,
                onSelectFilterAndShowHome = { filter ->
                  onSelectFilter(filter)
                  activeTab =
                    if (filter == TaskFilter.COMPLETED) DashboardTab.HISTORY else DashboardTab.TODAY
                },
                onVoiceCreateClick = onVoiceCreateClick,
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
              )
            }

            DashboardTab.HISTORY -> {
              HistoryTabContent(
                uiState = uiState,
                strings = strings,
                onRestoreTask = onRestoreTask,
                onDeleteTask = { taskPendingDeletion = it },
                onMarkDone = onToggleComplete,
                onEditTask = onEditTask,
              )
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
  Surface(
    color = MaterialTheme.colorScheme.primaryContainer,
    tonalElevation = 4.dp,
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
    modifier = Modifier.fillMaxWidth().testTag("voice_playback_control_bar"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(CircleShape)
            .background(CoralPillBrush),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = strings.voicePlayingLabel,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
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
      Button(
        onClick = onStop,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("stop_voice_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.StopCircle,
          contentDescription = strings.stopVoiceBtn,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = strings.stopVoiceBtn,
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}

@Composable
private fun SmaranFourTabBottomBar(
  activeTab: DashboardTab,
  strings: UiStrings,
  onSelectTab: (DashboardTab) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    shadowElevation = 6.dp,
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 4.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      FiveTabItem(
        label = strings.navToday,
        icon = Icons.Rounded.Today,
        selected = activeTab == DashboardTab.TODAY,
        modifier = Modifier.weight(1f).testTag("nav_today_tab"),
        onClick = { onSelectTab(DashboardTab.TODAY) },
      )
      FiveTabItem(
        label = strings.navTimeline,
        icon = Icons.AutoMirrored.Rounded.ShowChart,
        selected = activeTab == DashboardTab.TIMELINE,
        modifier = Modifier.weight(1f).testTag("nav_timeline_tab"),
        onClick = { onSelectTab(DashboardTab.TIMELINE) },
      )
      FiveTabItem(
        label = strings.navCalendar,
        icon = Icons.Rounded.CalendarMonth,
        selected = activeTab == DashboardTab.CALENDAR,
        modifier = Modifier.weight(1f).testTag("nav_calendar_tab"),
        onClick = { onSelectTab(DashboardTab.CALENDAR) },
      )
      FiveTabItem(
        label = strings.navHistory,
        icon = Icons.Rounded.History,
        selected = activeTab == DashboardTab.HISTORY,
        modifier = Modifier.weight(1f).testTag("nav_history_tab"),
        onClick = { onSelectTab(DashboardTab.HISTORY) },
      )
      FiveTabItem(
        label = strings.navNews,
        icon = Icons.Rounded.Newspaper,
        selected = activeTab == DashboardTab.NEWS,
        modifier = Modifier.weight(1f).testTag("nav_news_tab"),
        onClick = { onSelectTab(DashboardTab.NEWS) },
      )
    }
  }
}

@Composable
private fun FiveTabItem(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val animatedScale by
    animateFloatAsState(
      targetValue = if (selected) 1.15f else 1.0f,
      animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
      label = "tab_icon_scale",
    )
  val animatedPillColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
      animationSpec = tween(durationMillis = 200),
      label = "tab_pill_color",
    )
  val animatedContentColor by
    animateColorAsState(
      targetValue =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
      animationSpec = tween(durationMillis = 200),
      label = "tab_content_color",
    )
  val animatedPillHorizontalPadding by
    animateDpAsState(
      targetValue = if (selected) 16.dp else 10.dp,
      animationSpec = spring(dampingRatio = 0.7f),
      label = "tab_pill_padding",
    )

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .padding(vertical = 3.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(999.dp))
          .background(animatedPillColor)
          .padding(horizontal = animatedPillHorizontalPadding, vertical = 4.dp),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = animatedContentColor,
        modifier =
          Modifier.size(21.dp).graphicsLayer(scaleX = animatedScale, scaleY = animatedScale),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
      color = animatedContentColor,
      maxLines = 1,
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
