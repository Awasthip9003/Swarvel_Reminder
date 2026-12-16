package com.example.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val TakenCrimson = Color(0xFFD91B42)
private val DonePillBrush = Brush.horizontalGradient(listOf(TakenCrimson, Color(0xFFEB2850)))
private val BirthdayBannerBrush =
  Brush.linearGradient(listOf(TakenCrimson, CoralAccentStart, AmberAccent))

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
) {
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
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

      // 1. Active Pill Search Bar
      item(key = "search_bar") {
        ReminderSearchBar(
          query = searchQuery,
          placeholder = strings.searchHint,
          onQueryChange = onSearchQueryChange,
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

      // 3. Three Metric Summary Cards (Adherence / Completed / Overdue)
      if (uiState.syncSettings.showSummaryMetrics) {
        item(key = "summary_metrics") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MetricSummaryCard(
              icon = Icons.Rounded.Speed,
              iconTint = MaterialTheme.colorScheme.primary,
              value = "$adherencePct%",
              label = strings.metricAdherence,
              valueColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f).testTag("metric_adherence_card"),
            )
            MetricSummaryCard(
              icon = Icons.Rounded.CheckCircleOutline,
              iconTint = MaterialTheme.colorScheme.secondary,
              value = "$completedCount/$totalTrackable",
              label = strings.metricCompleted,
              valueColor = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f).testTag("metric_completed_card"),
            )
            MetricSummaryCard(
              icon = Icons.Rounded.WarningAmber,
              iconTint =
                if (overdueCount > 0) TakenCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
              value = overdueCount.toString(),
              label = strings.metricOverdue,
              valueColor =
                if (overdueCount > 0) TakenCrimson else MaterialTheme.colorScheme.onSurface,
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

      // 4. Primary Focus: Active & Upcoming Reminders right below search/category filters
      if (filteredActive.isEmpty() && filteredHistoryMatches.isEmpty()) {
        item(key = "today_empty") {
          TodayEmptyStateCard(
            hasAnyTasks = allTasks.isNotEmpty(),
            strings = strings,
          )
        }
      } else {
        if (dueNowTasks.isNotEmpty()) {
          item(key = "header_due_now") {
            SectionHeaderRow(
              dotColor = MaterialTheme.colorScheme.primary,
              title = strings.sectionDueNow,
              count = dueNowTasks.size,
              titleColor = MaterialTheme.colorScheme.primary,
            )
          }
          items(dueNowTasks, key = { "due_${it.id}" }) { task ->
            ScreenshotReminderCard(
              task = task,
              isDueNow = true,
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

        if (upcomingTodayTasks.isNotEmpty()) {
          item(key = "header_upcoming_today") {
            SectionHeaderRow(
              dotColor = MaterialTheme.colorScheme.secondary,
              title = strings.sectionUpcomingToday,
              count = upcomingTodayTasks.size,
              titleColor = MaterialTheme.colorScheme.secondary,
            )
          }
          items(upcomingTodayTasks, key = { "today_${it.id}" }) { task ->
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

        if (upcomingLaterTasks.isNotEmpty()) {
          item(key = "header_upcoming_later") {
            SectionHeaderRow(
              dotColor = AmberAccent,
              title = strings.sectionUpcomingLater,
              count = upcomingLaterTasks.size,
              titleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          items(upcomingLaterTasks, key = { "later_${it.id}" }) { task ->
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
        if (filteredHistoryMatches.isNotEmpty()) {
          item(key = "header_search_history") {
            SectionHeaderRow(
              dotColor = MaterialTheme.colorScheme.tertiary,
              title = strings.searchHistoryMatches,
              count = filteredHistoryMatches.size,
              titleColor = MaterialTheme.colorScheme.tertiary,
            )
          }
          items(filteredHistoryMatches, key = { "search_hist_${it.id}" }) { task ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = if (task.isSkipped) strings.skippedBadge else strings.statCompleted,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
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
      if (activeMoneyReminders.isNotEmpty() && TaskCategory.MONEY in preferredCategories) {
        item(key = "today_money_given_summary") {
          MoneyGivenTodaySummaryCard(
            loans = activeMoneyReminders,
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
            dotColor = AmberAccent,
            title = strings.panchangTodayTitle,
            count = 1,
            titleColor = AmberAccent,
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
            dotColor = MaterialTheme.colorScheme.primary,
            title = strings.rashiSectionTitle,
            count = 1,
            titleColor = MaterialTheme.colorScheme.primary,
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

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    modifier = modifier.fillMaxWidth().testTag("today_current_date_banner"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Rounded.CalendarToday,
          contentDescription = fullDateText,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = fullDateText,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primary,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = timeText,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = timeText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun ReminderSearchBar(
  query: String,
  placeholder: String,
  onQueryChange: (String) -> Unit,
) {
  val focusRequester = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  var isFocused by remember { mutableStateOf(false) }
  val interactionSource = remember { MutableInteractionSource() }

  Surface(
    shape = RoundedCornerShape(999.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = if (isFocused) 7.dp else 4.dp,
    border =
      BorderStroke(
        width = if (isFocused || query.isNotEmpty()) 2.dp else 1.5.dp,
        color =
          if (isFocused || query.isNotEmpty()) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
      ),
    modifier =
      Modifier.fillMaxWidth()
        .height(54.dp)
        .clip(RoundedCornerShape(999.dp))
        .clickable(interactionSource = interactionSource, indication = null) {
          focusRequester.requestFocus()
          keyboardController?.show()
        }
        .testTag("reminder_search_input"),
  ) {
    Row(
      modifier = Modifier.fillMaxSize().padding(start = 10.dp, end = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(CircleShape)
            .background(
              if (isFocused || query.isNotEmpty()) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.primaryContainer
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = placeholder,
          tint =
            if (isFocused || query.isNotEmpty()) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(19.dp),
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
            fontWeight = FontWeight.SemiBold,
          ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier =
          Modifier.weight(1f)
            .height(54.dp)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
              isFocused = focusState.isFocused
              if (focusState.isFocused) {
                keyboardController?.show()
              }
            },
        decorationBox = { innerTextField ->
          Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (query.isEmpty()) {
              Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                maxLines = 1,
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
          modifier = Modifier.size(38.dp).testTag("clear_search_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Clear",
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
  Surface(
    shape = RoundedCornerShape(999.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (selected) 1.3.dp else 1.dp,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
      ),
    modifier =
      Modifier.clip(RoundedCornerShape(999.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .testTag(testTag),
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
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimaryContainer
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
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    shadowElevation = 2.dp,
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = iconTint,
        modifier = Modifier.size(19.dp),
      )
      Column {
        Text(
          text = value,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.ExtraBold,
          color = valueColor,
          maxLines = 1,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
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
  Row(
    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dotColor))
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.ExtraBold,
      color = titleColor,
    )
    Surface(
      shape = CircleShape,
      color = dotColor.copy(alpha = 0.14f),
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = titleColor,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      )
    }
  }
}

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
) {
  val context = LocalContext.current
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
  val dateTimeFmt = remember { SimpleDateFormat("dd MMM • h:mm a", Locale.getDefault()) }

  val category = task.taskCategory
  val (catIcon, catTint, catBg) =
    when (category) {
      TaskCategory.MEDICATION ->
        Triple(
          Icons.Rounded.Medication,
          TakenCrimson,
          if (isDark) TakenCrimson.copy(alpha = 0.22f) else Color(0xFFFFE9EE),
        )
      TaskCategory.STUDY ->
        Triple(
          Icons.AutoMirrored.Rounded.MenuBook,
          MaterialTheme.colorScheme.secondary,
          if (isDark) MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)
          else Color(0xFFFFEFE6),
        )
      TaskCategory.MEETING ->
        Triple(
          Icons.Rounded.Groups,
          AmberAccent,
          if (isDark) AmberAccent.copy(alpha = 0.22f) else Color(0xFFFEF3C7),
        )
      TaskCategory.BIRTHDAY ->
        Triple(
          Icons.Rounded.Cake,
          CoralAccentStart,
          if (isDark) CoralAccentStart.copy(alpha = 0.22f) else Color(0xFFFFEDE6),
        )
      TaskCategory.YOGA ->
        Triple(
          Icons.Rounded.SelfImprovement,
          AmberAccent,
          if (isDark) AmberAccent.copy(alpha = 0.22f) else Color(0xFFFFF5DC),
        )
      TaskCategory.MONEY ->
        Triple(
          Icons.Rounded.CurrencyRupee,
          MaterialTheme.colorScheme.primary,
          if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else Color(0xFFE8F5E9),
        )
      TaskCategory.GENERAL ->
        Triple(
          Icons.Rounded.NotificationsActive,
          MaterialTheme.colorScheme.primary,
          if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
          else MaterialTheme.colorScheme.primaryContainer,
        )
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

  val cardElevation by animateDpAsState(if (isDueNow) 5.dp else 2.dp, label = "card_elevation")
  val cardBgColor =
    if (isDueNow) {
      if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
      else Color(0xFFFFF9F7)
    } else {
      MaterialTheme.colorScheme.surface
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = cardBgColor,
    border =
      BorderStroke(
        width = if (isDueNow) 1.6.dp else 1.dp,
        color =
          if (isDueNow) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
      ),
    shadowElevation = cardElevation,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onEdit)
        .testTag("task_card_${task.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Soft Tinted Squircle Category Icon with subtle border
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(catBg)
            .border(
              BorderStroke(1.dp, catTint.copy(alpha = if (isDark) 0.35f else 0.2f)),
              RoundedCornerShape(14.dp),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = catIcon,
          contentDescription = task.title,
          tint = catTint,
          modifier = Modifier.size(24.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        // Title & Right-aligned Time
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
            text =
              if (isLaterDay) dateTimeFmt.format(Date(task.triggerAtMillis))
              else timeFmt.format(Date(task.triggerAtMillis)),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color =
              if (isDueNow) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        if (task.isDailyRepeat) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.8f),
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

        // Notes / Voice preview + Speaker & Delete Icons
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

        // Action Row: TAKEN/DONE Pill with gradient + Snooze Outlined Pill + Skip Link
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = Color.Transparent,
            shadowElevation = 3.dp,
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp))
                .background(DonePillBrush)
                .clickable(onClick = onMarkDone)
                .minimumInteractiveComponentSize()
                .testTag("toggle_task_${task.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = doneBtnLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp))
                .clickable(onClick = onSnooze)
                .minimumInteractiveComponentSize()
                .testTag("snooze_task_${task.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = strings.btnSnooze,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          TextButton(
            onClick = onSkip,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("skip_task_${task.id}"),
          ) {
            Text(
              text = strings.btnSkip,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
        )
      }
      Button(
        onClick = onAction,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
          ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag(testTag),
      ) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
private fun TodayEmptyStateCard(
  hasAnyTasks: Boolean,
  strings: UiStrings,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    shadowElevation = 2.dp,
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
        textAlign = TextAlign.Center,
      )
      Text(
        text = if (hasAnyTasks) strings.emptyFilterDesc else strings.emptyNoTasksDesc,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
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
    shape = RoundedCornerShape(22.dp),
    color = Color.Transparent,
    shadowElevation = 6.dp,
    border = BorderStroke(1.2.dp, AmberAccent.copy(alpha = 0.55f)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(BirthdayBannerBrush)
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
        Box(
          modifier =
            Modifier.size(46.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.22f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Cake,
            contentDescription = strings.birthdayTodayBadge,
            tint = Color.White,
            modifier = Modifier.size(26.dp),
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
        FilledTonalButton(
          onClick = onListenWish,
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = Color.White,
              contentColor = TakenCrimson,
            ),
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("listen_birthday_wish_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = strings.birthdayWishListenBtn,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
