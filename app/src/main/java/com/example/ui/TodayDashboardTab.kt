package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.alarm.AnnouncementFormatter
import com.example.data.AppLanguage
import com.example.data.MoneyLoanEntity
import com.example.data.TaskCategory
import com.example.data.TaskEntity
import com.example.data.VoiceGender
import com.example.panchang.DailyRashiBhavishya
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.HinduPanchangInfo
import androidx.compose.ui.draw.shadow
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.BirthdayCtaDeep
import com.example.ui.theme.BirthdayCtaMid
import com.example.ui.theme.BirthdayCtaTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.DarkAlertBadge
import com.example.ui.theme.DarkHighlightCard
import com.example.ui.theme.Emerald3DDeep
import com.example.ui.theme.Emerald3DMid
import com.example.ui.theme.Emerald3DTop
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.SwarVelSpacing
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.rememberBrandGradientBrush
import com.example.ui.theme.swarVelColors
import com.example.ui.theme.threeDBevelBorder
import com.example.ui.theme.threeDTopGloss
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val TakenCrimson = Emerald3DMid
private val BirthdayBannerBrush =
  Brush.horizontalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight))

@Composable
fun TodayDashboardTab(
  uiState: TaskUiState,
  strings: UiStrings,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  selectedCategory: TaskCategory?,
  onSelectCategory: (TaskCategory?) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onRequestExactAlarmPermission: () -> Unit,
  onMarkDone: (TaskEntity) -> Unit,
  onSnooze: (TaskEntity) -> Unit,
  onSkip: (TaskEntity) -> Unit,
  onEditTask: (TaskEntity) -> Unit,
  onSpeakPreview: (String) -> Unit,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onAddFestivalReminder: (String, Long) -> Unit,
  onSelectRashi: (Int) -> Unit,
  onListenRashi: (DailyRashiBhavishya) -> Unit,
  onListenBirthdayWish: () -> Unit,
  onRestoreTask: (TaskEntity) -> Unit = {},
  onDeleteTask: (TaskEntity) -> Unit = {},
  onOpenMoneyLedger: () -> Unit = {},
  onAddMoneyLoan: () -> Unit = {},
  onSendMoneySms: (MoneyLoanEntity) -> Unit = {},
  onToggleMoneyReturned: (MoneyLoanEntity) -> Unit = {},
  onExtendMoneyLoan: (MoneyLoanEntity) -> Unit = {},
  onOpenHomePreferences: () -> Unit = {},
  onOpenSheetSettings: () -> Unit = {},
  onAddClick: () -> Unit = {},
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val now = uiState.currentTimeMillis
  val todayStart = startOfDayMillis(now)
  val tomorrowStart = todayStart + 24 * 60 * 60_000L

  val allTasks = uiState.tasks
  val (completedCount, totalTrackable, overdueCount) =
    remember(allTasks, now) {
      var completed = 0
      var trackable = 0
      var overdue = 0
      for (task in allTasks) {
        if (task.isCompleted) completed++
        if (!task.isSkipped) trackable++
        if (!task.isCompleted && !task.isSkipped && task.triggerAtMillis <= now) overdue++
      }
      Triple(completed, trackable, overdue)
    }
  val adherencePct =
    if (totalTrackable == 0) 0
    else ((completedCount.toFloat() / totalTrackable.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

  val preferredCategories = uiState.syncSettings.preferredCategories
  val filteredActive =
    remember(allTasks, searchQuery, selectedCategory, preferredCategories) {
      val q = searchQuery.trim().lowercase()
      allTasks.filter { task ->
        val notDoneOrSkipped = !task.isCompleted && !task.isSkipped
        val matchesCategory =
          if (selectedCategory != null) task.taskCategory == selectedCategory
          else task.taskCategory in preferredCategories
        val matchesQuery =
          q.isEmpty() ||
            task.title.lowercase().contains(q) ||
            task.notes.lowercase().contains(q)
        notDoneOrSkipped && matchesCategory && matchesQuery
      }
    }

  val (dueNowTasks, upcomingTodayTasks, upcomingLaterTasks) =
    remember(filteredActive, now, tomorrowStart) {
      val dueNow = ArrayList<TaskEntity>()
      val upcomingToday = ArrayList<TaskEntity>()
      val upcomingLater = ArrayList<TaskEntity>()
      for (task in filteredActive) {
        val t = task.triggerAtMillis
        when {
          t <= now -> dueNow.add(task)
          t < tomorrowStart -> upcomingToday.add(task)
          else -> upcomingLater.add(task)
        }
      }
      Triple(dueNow, upcomingToday, upcomingLater)
    }
  val filteredHistoryMatches =
    remember(allTasks, searchQuery, selectedCategory) {
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) {
        emptyList()
      } else {
        allTasks
          .filter { task ->
            (task.isCompleted || task.isSkipped) &&
              (selectedCategory == null || task.taskCategory == selectedCategory) &&
              (task.title.lowercase().contains(q) || task.notes.lowercase().contains(q))
          }
          .sortedByDescending { it.updatedAtMillis }
      }
    }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 140.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 0. Birthday Wish Celebration Card when today matches user's saved birth date
      if (uiState.syncSettings.isBirthdayToday(now)) {
        item(key = "birthday_wish_banner") {
          BirthdayWishBannerCard(
            userName = uiState.syncSettings.userName,
            ageTurning = uiState.syncSettings.ageTurningToday(now),
            strings = strings,
            onListenWish = onListenBirthdayWish,
          )
        }
      }

      // 1. Active Pill Search Bar + At-a-Glance Sync Status Chip
      item(key = "search_bar") {
        ReminderSearchBar(
          query = searchQuery,
          placeholder = strings.searchHint,
          clearSearchDesc = strings.clearSearchDesc,
          onQueryChange = onSearchQueryChange,
        )
      }

      item(key = "dashboard_sync_status") {
        SyncStatusBadgeChip(
          settings = uiState.syncSettings,
          pendingSyncCount = uiState.pendingSyncCount,
          backgroundSyncState = uiState.backgroundSyncState,
          isSyncing = uiState.isSyncing,
          strings = strings,
          onClick = onOpenSheetSettings,
          modifier = Modifier.fillMaxWidth(),
        )
      }

      // 2. Category Filter Chips Row + Customize Preferences Pill
      item(key = "category_chips") {
        CategoryFilterRow(
          selectedCategory = selectedCategory,
          preferredCategories = preferredCategories,
          strings = strings,
          onSelectCategory = onSelectCategory,
          onOpenHomePreferences = onOpenHomePreferences,
        )
      }

      // 2b. Compact One-Tap Daily Routine Templates
      item(key = "quick_routine_templates") {
        val templates =
          remember(uiState.syncSettings.language) {
            RoutineTemplateCatalog.forLanguage(uiState.syncSettings.language)
          }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.quickRoutinesTitle,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
          )
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("quick_routine_templates_row"),
          ) {
            items(templates, key = { it.id }) { template ->
              ThreeDSoftPill(
                onClick = {
                  onAddFestivalReminder(template.title, template.computeNextTriggerMillis())
                },
                selected = false,
                modifier = Modifier.testTag("routine_template_${template.id}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = template.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = template.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      // 3. Three Metric Summary Cards (Adherence / Completed / Overdue)
      if (uiState.syncSettings.showSummaryMetrics) {
        item(key = "summary_metrics") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricSummaryCard(
              icon = Icons.Rounded.Speed,
              iconTint = MaterialTheme.colorScheme.tertiary,
              value = "$adherencePct%",
              label = strings.metricAdherence,
              valueColor = MaterialTheme.colorScheme.tertiary,
              modifier = Modifier.weight(1f).testTag("metric_adherence_card"),
            )
            val completedAccent = MaterialTheme.swarVelColors.success
            MetricSummaryCard(
              icon = Icons.Rounded.CheckCircleOutline,
              iconTint = completedAccent,
              value = "$completedCount/$totalTrackable",
              label = strings.metricCompleted,
              valueColor = completedAccent,
              modifier = Modifier.weight(1f).testTag("metric_completed_card"),
            )
            MetricSummaryCard(
              icon = Icons.Rounded.WarningAmber,
              iconTint =
                if (overdueCount > 0) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
              value = overdueCount.toString(),
              label = strings.metricOverdue,
              valueColor =
                if (overdueCount > 0) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f).testTag("metric_overdue_card"),
            )
          }
        }
      }

      // Standalone Dedicated Daily Suvichar Card (Shown only in the morning up to 11:50 AM)
      if (uiState.syncSettings.isSuvicharVisibleAt(now)) {
        item(key = "today_daily_suvichar_standalone") {
          DailySuvicharCard(
            dateMillis = now,
            language = uiState.syncSettings.language,
            strings = strings,
            onListenSuvichar = onSpeakPreview,
          )
        }
      }

      if (!uiState.permissions.hasNotificationPermission) {
        item(key = "notif_perm_banner") {
          PermissionBannerCardCompact(
            icon = Icons.Rounded.NotificationsActive,
            title = strings.notifPermTitle,
            description = strings.notifPermDesc,
            actionLabel = strings.grantLabel,
            testTag = "grant_notifications_button",
            onAction = onRequestNotificationPermission,
          )
        }
      }

      if (!uiState.permissions.canScheduleExactAlarms) {
        item(key = "exact_alarm_banner") {
          PermissionBannerCardCompact(
            icon = Icons.Rounded.Alarm,
            title = strings.exactAlarmPermTitle,
            description = strings.exactAlarmPermDesc,
            actionLabel = strings.openSettingsLabel,
            testTag = "grant_exact_alarm_button",
            onAction = onRequestExactAlarmPermission,
          )
        }
      }

      // 4. Primary Focus: Loading or Active & Upcoming Reminders right below search/category filters
      if (!uiState.isSettingsLoaded && allTasks.isEmpty()) {
        item(key = "today_loading") {
          ThreeDCardSurface(
            shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth().testTag("today_loading_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(SwarVelSpacing.cardPadding),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(SwarVelSpacing.md),
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.4.dp,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = strings.loadingDataLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else if (
        filteredActive.isEmpty() &&
          filteredHistoryMatches.isEmpty() &&
          selectedCategory != TaskCategory.MONEY
      ) {
        item(key = "today_empty") {
          TodayEmptyStateCard(
            hasAnyTasks = allTasks.isNotEmpty(),
            hasActiveFilter = searchQuery.isNotBlank() || selectedCategory != null,
            strings = strings,
            onClearFilter = {
              onSearchQueryChange("")
              onSelectCategory(null)
            },
            onCreateReminder = onAddClick,
          )
        }
      } else {
        if (dueNowTasks.isNotEmpty()) {
          item(key = "header_due_now") {
            SectionHeaderRow(
              dotColor = CoralSecondary,
              title = strings.sectionDueNow,
              count = dueNowTasks.size,
              titleColor = MaterialTheme.colorScheme.onBackground,
            )
          }
          items(dueNowTasks, key = { "due_${it.id}" }) { task ->
            Box(modifier = Modifier.animateItem()) {
              ScreenshotReminderCard(
                task = task,
                isDueNow = true,
                isLaterDay = false,
                userName = uiState.syncSettings.userName,
                language = uiState.syncSettings.language,
                voiceGender = uiState.syncSettings.voiceGender,
                strings = strings,
                nowMillis = now,
                onMarkDone = { onMarkDone(task) },
                onSnooze = { onSnooze(task) },
                onSkip = { onSkip(task) },
                onEdit = { onEditTask(task) },
                onSpeakPreview = { onSpeakPreview(task.title) },
                onDelete = { onDeleteTask(task) },
              )
            }
          }
        }

        if (upcomingTodayTasks.isNotEmpty()) {
          item(key = "header_upcoming_today") {
            SectionHeaderRow(
              dotColor = MaterialTheme.colorScheme.secondary,
              title = strings.sectionUpcomingToday,
              count = upcomingTodayTasks.size,
              titleColor = MaterialTheme.colorScheme.onBackground,
            )
          }
          items(upcomingTodayTasks, key = { "today_${it.id}" }) { task ->
            Box(modifier = Modifier.animateItem()) {
              ScreenshotReminderCard(
                task = task,
                isDueNow = false,
                isLaterDay = false,
                userName = uiState.syncSettings.userName,
                language = uiState.syncSettings.language,
                voiceGender = uiState.syncSettings.voiceGender,
                strings = strings,
                onMarkDone = { onMarkDone(task) },
                onSnooze = { onSnooze(task) },
                onSkip = { onSkip(task) },
                onEdit = { onEditTask(task) },
                onSpeakPreview = { onSpeakPreview(task.title) },
                onDelete = { onDeleteTask(task) },
              )
            }
          }
        }

        if (upcomingLaterTasks.isNotEmpty()) {
          item(key = "header_upcoming_later") {
            SectionHeaderRow(
              dotColor = AmberAccent,
              title = strings.sectionUpcomingLater,
              count = upcomingLaterTasks.size,
              titleColor = MaterialTheme.colorScheme.onBackground,
            )
          }
          items(upcomingLaterTasks, key = { "later_${it.id}" }) { task ->
            Box(modifier = Modifier.animateItem()) {
              ScreenshotReminderCard(
                task = task,
                isDueNow = false,
                isLaterDay = true,
                userName = uiState.syncSettings.userName,
                language = uiState.syncSettings.language,
                voiceGender = uiState.syncSettings.voiceGender,
                strings = strings,
                onMarkDone = { onMarkDone(task) },
                onSnooze = { onSnooze(task) },
                onSkip = { onSkip(task) },
                onEdit = { onEditTask(task) },
                onSpeakPreview = { onSpeakPreview(task.title) },
                onDelete = { onDeleteTask(task) },
              )
            }
          }
        }
        if (filteredHistoryMatches.isNotEmpty()) {
          item(key = "header_search_history") {
            SectionHeaderRow(
              dotColor = MaterialTheme.colorScheme.tertiary,
              title = strings.searchHistoryMatches,
              count = filteredHistoryMatches.size,
              titleColor = MaterialTheme.colorScheme.onBackground,
            )
          }
          items(filteredHistoryMatches, key = { "search_hist_${it.id}" }) { task ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color =
                MaterialTheme.colorScheme.surfaceVariant.copy(
                  alpha = if (isDark) 0.78f else 0.55f
                ),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onEditTask(task) }
                  .testTag("search_history_card_${task.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (task.isSkipped) strings.skippedBadge else strings.statCompleted,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                      if (task.isCompleted) {
                        MaterialTheme.swarVelColors.success
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                    fontWeight = FontWeight.SemiBold,
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  TextButton(
                    onClick = { onRestoreTask(task) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Text(strings.btnRestore, fontWeight = FontWeight.Bold)
                  }
                  IconButton(
                    onClick = { onDeleteTask(task) },
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .testTag("delete_search_task_${task.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = strings.deleteBtn,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }
            }
          }
        }
      }

      val activeMoneyReminders =
        uiState.moneyLoans.filter { !it.isReturned && it.reminderEnabled }
      if (
        selectedCategory == TaskCategory.MONEY ||
          (activeMoneyReminders.isNotEmpty() &&
            TaskCategory.MONEY in preferredCategories &&
            selectedCategory == null)
      ) {
        item(key = "today_money_given_summary") {
          MoneyGivenTodaySummaryCard(
            loans = activeMoneyReminders,
            transactions = uiState.moneyTransactions,
            nowMillis = now,
            language = uiState.syncSettings.language,
            strings = strings,
            onAddMoneyClick = onAddMoneyLoan,
            onOpenLedger = onOpenMoneyLedger,
            onSendSms = onSendMoneySms,
            onToggleReturned = onToggleMoneyReturned,
            onExtendTime = onExtendMoneyLoan,
          )
        }
      }

      // 5. Daily Companions: Hindu Panchang & Rashifal (controlled by user preferences)
      if (uiState.syncSettings.showPanchangCard) {
        item(key = "header_panchang") {
          SectionHeaderRow(
            dotColor = MaterialTheme.colorScheme.tertiary,
            title = strings.panchangTodayTitle,
            count = 1,
            titleColor = MaterialTheme.colorScheme.onBackground,
          )
        }

        item(key = "today_hindu_panchang") {
          val todayPanchang =
            remember(todayStart, uiState.syncSettings.language) {
              HinduPanchangEngine.forMillis(now, uiState.syncSettings.language)
            }
          HinduPanchangTodayCard(
            info = todayPanchang,
            language = uiState.syncSettings.language,
            morningHour = uiState.syncSettings.morningPanchangHour,
            morningMinute = uiState.syncSettings.morningPanchangMinute,
            strings = strings,
            onListenPanchang = onListenPanchang,
            onAddReminderForSpecialDay = onAddFestivalReminder,
          )
        }
      }

      if (uiState.syncSettings.showRashifalCard) {
        item(key = "header_rashi") {
          SectionHeaderRow(
            dotColor = AmberAccent,
            title = strings.rashiSectionTitle,
            count = 1,
            titleColor = MaterialTheme.colorScheme.onBackground,
          )
        }

        item(key = "today_daily_rashi") {
          DailyRashiBhavishyaCard(
            dateMillis = now,
            selectedRashiIndex = uiState.syncSettings.selectedRashiIndex,
            language = uiState.syncSettings.language,
            strings = strings,
            onSelectRashi = onSelectRashi,
            onListenRashi = onListenRashi,
          )
        }
      }
    }
  }
}

@Composable
internal fun CurrentDateAndTimeStrip(
  currentTimeMillis: Long,
  language: AppLanguage,
  modifier: Modifier = Modifier,
) {
  val minuteBucket = currentTimeMillis / 60_000L
  val (fullDateText, timeText) =
    remember(minuteBucket, language) {
      val nowDate = Date(currentTimeMillis)
      val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", language.toLocale())
      val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())
      dateFmt.format(nowDate) to timeFmt.format(nowDate)
    }
  val brandBrush = rememberBrandGradientBrush()

  Row(
    modifier = modifier.fillMaxWidth().testTag("today_current_date_banner"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Warm cream centered/clean date pill matching "March 4, 2026"
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.surfaceVariant,
      border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      modifier = Modifier.weight(1f, fill = false),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarToday,
          contentDescription = fullDateText,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = fullDateText,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(Modifier.width(8.dp))

    Box(
      modifier =
        Modifier.clip(RoundedCornerShape(999.dp))
          .background(brandBrush)
          .padding(horizontal = 12.dp, vertical = 6.dp),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Schedule,
          contentDescription = timeText,
          tint = Color.White,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = timeText,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
      }
    }
  }
}

@Composable
private fun ReminderSearchBar(
  query: String,
  placeholder: String,
  clearSearchDesc: String,
  onQueryChange: (String) -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  var isFocused by remember { mutableStateOf(false) }
  val interactionSource = remember { MutableInteractionSource() }
  val brandBrush = rememberBrandGradientBrush()

  // Warm cream rounded pill matching "Write your message" bar in the chat screen
  Surface(
    shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
    color =
      if (isFocused) MaterialTheme.colorScheme.surface
      else MaterialTheme.colorScheme.surfaceVariant,
    border =
      if (isFocused || query.isNotEmpty()) {
        BorderStroke(1.6.dp, brandBrush)
      } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f))
      },
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(SwarVelSpacing.pillRadius))
        .clickable(interactionSource = interactionSource, indication = null) {
          focusRequester.requestFocus()
          keyboardController?.show()
        }
        .testTag("reminder_search_input"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 36.dp,
        cornerRadius = SwarVelSpacing.pillRadius,
        topColor = HeroStartLight,
        bottomColor = HeroEndLight,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = placeholder,
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
      }

      BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions =
          KeyboardActions(
            onSearch = {
              keyboardController?.hide()
              focusManager.clearFocus()
            }
          ),
        textStyle =
          MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
          ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier =
          Modifier.weight(1f)
            .heightIn(min = 44.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
              isFocused = focusState.isFocused
              if (focusState.isFocused) {
                keyboardController?.show()
              }
            },
        decorationBox = { innerTextField ->
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (query.isEmpty()) {
              Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            innerTextField()
          }
        },
      )

      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_search_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = clearSearchDesc,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun CategoryFilterRow(
  selectedCategory: TaskCategory?,
  preferredCategories: Set<TaskCategory>,
  strings: UiStrings,
  onSelectCategory: (TaskCategory?) -> Unit,
  onOpenHomePreferences: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CategoryChipPill(
      label = strings.prefCustomizeBtn,
      icon = Icons.Rounded.Tune,
      selected = false,
      testTag = "customize_preferences_chip",
      onClick = onOpenHomePreferences,
    )
    CategoryChipPill(
      label = strings.catAll,
      icon = Icons.Rounded.GridView,
      selected = selectedCategory == null,
      testTag = "category_chip_all",
      onClick = { onSelectCategory(null) },
    )
    if (TaskCategory.MEDICATION in preferredCategories) {
      CategoryChipPill(
        label = strings.catMedication,
        icon = Icons.Rounded.Medication,
        selected = selectedCategory == TaskCategory.MEDICATION,
        testTag = "category_chip_medication",
        onClick = {
          onSelectCategory(
            if (selectedCategory == TaskCategory.MEDICATION) null else TaskCategory.MEDICATION
          )
        },
      )
    }
    if (TaskCategory.YOGA in preferredCategories) {
      CategoryChipPill(
        label = strings.catYoga,
        icon = Icons.Rounded.SelfImprovement,
        selected = selectedCategory == TaskCategory.YOGA,
        testTag = "category_chip_yoga",
        onClick = {
          onSelectCategory(
            if (selectedCategory == TaskCategory.YOGA) null else TaskCategory.YOGA
          )
        },
      )
    }
    if (TaskCategory.STUDY in preferredCategories) {
      CategoryChipPill(
        label = strings.catStudy,
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        selected = selectedCategory == TaskCategory.STUDY,
        testTag = "category_chip_study",
        onClick = {
          onSelectCategory(if (selectedCategory == TaskCategory.STUDY) null else TaskCategory.STUDY)
        },
      )
    }
    if (TaskCategory.MEETING in preferredCategories) {
      CategoryChipPill(
        label = strings.catMeeting,
        icon = Icons.Rounded.Groups,
        selected = selectedCategory == TaskCategory.MEETING,
        testTag = "category_chip_meeting",
        onClick = {
          onSelectCategory(
            if (selectedCategory == TaskCategory.MEETING) null else TaskCategory.MEETING
          )
        },
      )
    }
    if (TaskCategory.BIRTHDAY in preferredCategories) {
      CategoryChipPill(
        label = strings.catBirthday,
        icon = Icons.Rounded.Cake,
        selected = selectedCategory == TaskCategory.BIRTHDAY,
        testTag = "category_chip_birthday",
        onClick = {
          onSelectCategory(
            if (selectedCategory == TaskCategory.BIRTHDAY) null else TaskCategory.BIRTHDAY
          )
        },
      )
    }
    if (TaskCategory.MONEY in preferredCategories) {
      CategoryChipPill(
        label = strings.catMoney,
        icon = Icons.Rounded.CurrencyRupee,
        selected = selectedCategory == TaskCategory.MONEY,
        testTag = "category_chip_money",
        onClick = {
          onSelectCategory(
            if (selectedCategory == TaskCategory.MONEY) null else TaskCategory.MONEY
          )
        },
      )
    }
    if (TaskCategory.GENERAL in preferredCategories) {
      CategoryChipPill(
        label = strings.catGeneral,
        icon = Icons.Rounded.NotificationsActive,
        selected = selectedCategory == TaskCategory.GENERAL,
        testTag = "category_chip_general",
        onClick = {
          onSelectCategory(
            if (selectedCategory == TaskCategory.GENERAL) null else TaskCategory.GENERAL
          )
        },
      )
    }
  }
}

@Composable
private fun CategoryChipPill(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  ThreeDSoftPill(
    onClick = onClick,
    selected = selected,
    accentColor = MaterialTheme.colorScheme.primary,
    modifier = Modifier.testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          if (selected) Color.White
          else MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
        color =
          if (selected) Color.White
          else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun MetricSummaryCard(
  icon: ImageVector,
  iconTint: Color,
  value: String,
  label: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val semanticSuccess = MaterialTheme.swarVelColors.success
  val topOrb =
    when (iconTint) {
      TakenCrimson, Emerald3DTop, semanticSuccess -> Emerald3DTop
      MaterialTheme.colorScheme.tertiary -> AmberAccent
      MaterialTheme.colorScheme.secondary -> HeroStartLight
      else -> HeroMidLight
    }
  val bottomOrb =
    when (iconTint) {
      TakenCrimson, Emerald3DTop, semanticSuccess -> Emerald3DDeep
      MaterialTheme.colorScheme.tertiary -> HeroEndLight
      MaterialTheme.colorScheme.secondary -> HeroEndLight
      else -> HeroEndLight
    }

  WarmCreamCard(
    shape = RoundedCornerShape(SwarVelSpacing.warmCardRadius),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 32.dp,
        cornerRadius = 10.dp,
        topColor = topOrb,
        bottomColor = bottomOrb,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
          modifier = Modifier.size(17.dp),
        )
      }
      Column {
        AnimatedContent(
          targetState = value,
          transitionSpec = {
            (slideInVertically(animationSpec = tween(220)) { it / 2 } + fadeIn(tween(180))) togetherWith
              (slideOutVertically(animationSpec = tween(180)) { -it / 2 } + fadeOut(tween(140)))
          },
          label = "metric_value_roll",
        ) { animatedValue ->
          Text(
            text = animatedValue,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun SectionHeaderRow(
  dotColor: Color,
  title: String,
  count: Int,
  titleColor: Color,
) {
  val isUrgent = dotColor == CoralSecondary
  val pulseScale =
    if (isUrgent) {
      val transition = rememberInfiniteTransition(label = "due_now_dot_pulse")
      transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.85f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "due_now_ring_scale",
      ).value
    } else {
      1.0f
    }

  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) {
      if (isUrgent) {
        val alpha = (1.85f - pulseScale).coerceIn(0f, 0.55f)
        Box(
          modifier =
            Modifier.size((8f * pulseScale).dp)
              .clip(CircleShape)
              .background(dotColor.copy(alpha = alpha))
        )
      }
      Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
    }
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.ExtraBold,
      color = titleColor,
    )
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
      AnimatedContent(
        targetState = count,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
        label = "section_count_anim",
      ) { animatedCount ->
        Text(
          text = animatedCount.toString(),
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = titleColor,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
        )
      }
    }
  }
}

private data class CategoryVisual(
  val icon: ImageVector,
  val topColor: Color,
  val bottomColor: Color,
  val categoryLabel: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScreenshotReminderCard(
  task: TaskEntity,
  isDueNow: Boolean,
  isLaterDay: Boolean,
  userName: String,
  language: AppLanguage,
  voiceGender: VoiceGender,
  strings: UiStrings,
  onMarkDone: () -> Unit,
  onSnooze: () -> Unit,
  onSkip: () -> Unit,
  onEdit: () -> Unit,
  onSpeakPreview: () -> Unit,
  onDelete: (() -> Unit)? = null,
  nowMillis: Long = System.currentTimeMillis(),
) {
  val context = LocalContext.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
  val dateTimeFmt = remember { SimpleDateFormat("dd MMM • h:mm a", Locale.getDefault()) }

  val category = task.taskCategory
  val visual =
    when (category) {
      TaskCategory.MEDICATION ->
        CategoryVisual(Icons.Rounded.Medication, HeroStartLight, HeroMidLight, strings.catMedication)
      TaskCategory.STUDY ->
        CategoryVisual(
          Icons.AutoMirrored.Rounded.MenuBook,
          CoralSecondary,
          HeroEndLight,
          strings.catStudy,
        )
      TaskCategory.MEETING ->
        CategoryVisual(Icons.Rounded.Groups, HeroEndLight, CoralSecondary, strings.catMeeting)
      TaskCategory.BIRTHDAY ->
        CategoryVisual(Icons.Rounded.Cake, AmberAccent, HeroStartLight, strings.catBirthday)
      TaskCategory.YOGA ->
        CategoryVisual(
          Icons.Rounded.SelfImprovement,
          GoldTertiary,
          HeroEndLight,
          strings.catYoga,
        )
      TaskCategory.MONEY ->
        CategoryVisual(Icons.Rounded.CurrencyRupee, Emerald3DTop, Emerald3DDeep, strings.catMoney)
      TaskCategory.GENERAL ->
        CategoryVisual(Icons.Rounded.NotificationsActive, HeroStartLight, HeroEndLight, strings.catGeneral)
    }

  val subtitleText =
    if (task.notes.isNotBlank()) task.notes
    else
      AnnouncementFormatter.formatForLanguage(
        context = context,
        language = language,
        userName = userName,
        taskName = task.title,
        voiceGender = voiceGender,
      )

  val doneBtnLabel =
    if (category == TaskCategory.MEDICATION) strings.btnTaken else strings.btnDone

  val timeLabel =
    if (isLaterDay) dateTimeFmt.format(Date(task.triggerAtMillis))
    else timeFmt.format(Date(task.triggerAtMillis))

  if (isDueNow) {
    // High-Contrast Charcoal Alert Card (#141113) with crisp white inner box matching "Match ended / Reason"
    DarkHighlightCard(
      shape = RoundedCornerShape(22.dp),
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .clickable(onClick = onEdit)
          .testTag("task_card_${task.id}"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ThreeDIconOrb(
          orbSize = 44.dp,
          cornerRadius = 14.dp,
          topColor = visual.topColor,
          bottomColor = visual.bottomColor,
        ) {
          Icon(
            imageVector = visual.icon,
            contentDescription = task.title,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = task.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          val overdueBadgeText =
            remember(isDueNow, nowMillis, task.triggerAtMillis, language) {
              if (!isDueNow) {
                null
              } else {
                val diffMillis = nowMillis - task.triggerAtMillis
                when {
                  diffMillis >= 24 * 60 * 60_000L ->
                    strings.overdueDaysAgo((diffMillis / (24 * 60 * 60_000L)).toInt().coerceAtLeast(1))
                  diffMillis >= 60 * 60_000L ->
                    strings.overdueHoursAgo((diffMillis / (60 * 60_000L)).toInt().coerceAtLeast(1))
                  diffMillis >= 60_000L ->
                    strings.overdueMinutesAgo((diffMillis / 60_000L).toInt().coerceAtLeast(1))
                  else -> null
                }
              }
            }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = timeLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFFB07A),
            )
            if (overdueBadgeText != null) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFF991B1B),
              ) {
                Text(
                  text = overdueBadgeText,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFEE2E2),
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp),
                )
              }
            }
            if (task.isDailyRepeat) {
              Text(
                text = "• ${strings.dailyRepeatBadge}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE7DCD8),
                modifier = Modifier.testTag("daily_repeat_badge_${task.id}"),
              )
            }
          }
        }

        IconButton(
          onClick = onSpeakPreview,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("speak_preview_${task.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = strings.announceNow,
            tint = Color(0xFFFDE047),
            modifier = Modifier.size(20.dp),
          )
        }
        if (onDelete != null) {
          IconButton(
            onClick = onDelete,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_task_${task.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = strings.deleteBtn,
              tint = Color(0xFFFCA5A5),
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      // Inner Detail Surface (crisp White in Light Mode; elevated DarkContainerHighest card in Dark Mode)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else Color.White,
        border = if (isDark) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (isDark) CoralSecondary else DarkAlertBadge,
          ) {
            Text(
              text = visual.categoryLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            )
          }
          Text(
            text = subtitleText,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF171416),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Action Row inside Dark Card (wraps cleanly at 200% font scale)
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ThreeDPushSurface(
          onClick = onMarkDone,
          topColor = Emerald3DTop,
          midColor = Emerald3DMid,
          deepColor = Emerald3DDeep,
          elevation = 4.dp,
          modifier = Modifier.testTag("toggle_task_${task.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = doneBtnLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.White.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(999.dp))
              .clickable(onClick = onSnooze)
              .testTag("snooze_task_${task.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Snooze,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = strings.btnSnooze,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = Color.White,
              maxLines = 1,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.Transparent,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(999.dp))
              .clickable(onClick = onSkip)
              .testTag("skip_task_${task.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = null,
              tint = Color(0xFFC9C2C6),
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = strings.btnSkip,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Medium,
              color = Color(0xFFC9C2C6),
              maxLines = 1,
            )
          }
        }
      }
    }
  } else {
    // Clean White / Warm Cream Upcoming Card matching reference screen cards
    ThreeDCardSurface(
      shape = RoundedCornerShape(20.dp),
      accentColor = MaterialTheme.colorScheme.primary,
      highlighted = false,
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .clickable(onClick = onEdit)
          .testTag("task_card_${task.id}"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ThreeDIconOrb(
          orbSize = 46.dp,
          cornerRadius = 14.dp,
          topColor = visual.topColor,
          bottomColor = visual.bottomColor,
        ) {
          Icon(
            imageVector = visual.icon,
            contentDescription = task.title,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = task.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Text(
              text = timeLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
            )
          }

          if (task.isDailyRepeat) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer,
              modifier = Modifier.testTag("daily_repeat_badge_${task.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Repeat,
                  contentDescription = strings.dailyRepeatBadge,
                  tint = MaterialTheme.colorScheme.onTertiaryContainer,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = strings.dailyRepeatBadge,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = subtitleText,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onSpeakPreview,
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("speak_preview_${task.id}"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = strings.announceNow,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
            }
            if (onDelete != null) {
              IconButton(
                onClick = onDelete,
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("delete_task_${task.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = strings.deleteBtn,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }

          FlowRow(
            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ThreeDPushSurface(
              onClick = onMarkDone,
              topColor = Emerald3DTop,
              midColor = Emerald3DMid,
              deepColor = Emerald3DDeep,
              elevation = 3.dp,
              modifier = Modifier.testTag("toggle_task_${task.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = doneBtnLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  maxLines = 1,
                )
              }
            }

            ThreeDSoftPill(
              onClick = onSnooze,
              selected = false,
              modifier = Modifier.testTag("snooze_task_${task.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Snooze,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = strings.btnSnooze,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                )
              }
            }

            ThreeDSoftPill(
              onClick = onSkip,
              selected = false,
              modifier = Modifier.testTag("skip_task_${task.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SkipNext,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = strings.btnSkip,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PermissionBannerCardCompact(
  icon: ImageVector,
  title: String,
  description: String,
  actionLabel: String,
  testTag: String,
  onAction: () -> Unit,
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(18.dp),
    accentColor = MaterialTheme.colorScheme.primary,
    highlighted = true,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 38.dp,
        cornerRadius = 11.dp,
        topColor = HeroStartLight,
        bottomColor = HeroEndLight,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      ThreeDPushSurface(
        onClick = onAction,
        shape = RoundedCornerShape(999.dp),
        cornerRadius = 999.dp,
        topColor = HeroStartLight,
        midColor = HeroMidLight,
        deepColor = HeroEndLight,
        modifier = Modifier.testTag(testTag),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
      }
    }
  }
}

@Composable
internal fun TodayEmptyStateCard(
  hasAnyTasks: Boolean,
  hasActiveFilter: Boolean,
  strings: UiStrings,
  onClearFilter: () -> Unit,
  onCreateReminder: () -> Unit = {},
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(SwarVelSpacing.alertRadius),
    accentColor = MaterialTheme.colorScheme.primary,
    elevation = 7.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_voice_reminder_art_1796925823725),
        contentDescription = strings.emptyNoTasksTitle,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(16.dp)),
      )
      Text(
        text = if (hasAnyTasks) strings.emptyFilterTitle else strings.emptyNoTasksTitle,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = if (hasAnyTasks) strings.emptyFilterDesc else strings.emptyNoTasksDesc,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (hasActiveFilter) {
        ThreeDSoftPill(
          onClick = onClearFilter,
          selected = true,
          accentColor = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("today_clear_filter_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.clearFilterBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      } else {
        ThreeDPushSurface(
          onClick = onCreateReminder,
          shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
          modifier = Modifier.testTag("today_empty_create_btn"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.createReminderFab,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BirthdayWishBannerCard(
  userName: String,
  ageTurning: Int?,
  strings: UiStrings,
  onListenWish: () -> Unit,
) {
  val displayName = userName.ifBlank { strings.appTitle }
  Surface(
    shape = RoundedCornerShape(24.dp),
    color = Color.Transparent,
    border = threeDBevelBorder(isDark = false, accentColor = VioletAccent, width = 1.4.dp),
    modifier =
      Modifier.fillMaxWidth()
        .shadow(
          elevation = 10.dp,
          shape = RoundedCornerShape(24.dp),
          ambientColor = VioletAccent.copy(alpha = 0.45f),
          spotColor = CoralAccentEnd.copy(alpha = 0.55f),
        )
        .clip(RoundedCornerShape(24.dp))
        .background(BirthdayBannerBrush)
        .threeDTopGloss(cornerRadius = 24.dp, topAlpha = 0.22f)
        .testTag("birthday_wish_banner_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ThreeDIconOrb(
          orbSize = 48.dp,
          cornerRadius = 999.dp,
          topColor = Color(0xFFFFA94D),
          bottomColor = CoralAccentEnd,
          ledgeColor = CoralLedgeDeep,
        ) {
          Icon(
            imageVector = Icons.Rounded.Cake,
            contentDescription = strings.birthdayTodayBadge,
            tint = Color.White,
            modifier = Modifier.size(25.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = strings.birthdayWishBannerTitle(displayName),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
          Text(
            text = strings.birthdayWishBannerSubtitle(ageTurning),
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.94f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        ThreeDPushSurface(
          onClick = onListenWish,
          topColor = BirthdayCtaTop,
          midColor = BirthdayCtaMid,
          deepColor = BirthdayCtaDeep,
          ledgeColor = CoralLedgeDeep,
          modifier = Modifier.testTag("listen_birthday_wish_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.birthdayWishListenBtn,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}
