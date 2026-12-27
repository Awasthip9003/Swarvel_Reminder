package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MoneyLoanSmsHelper
import com.example.data.TaskEntity
import com.example.data.VoiceGender
import com.example.panchang.HinduPanchangInfo
import com.example.panchang.RashiBhavishyaEngine
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.Emerald3DDeep
import com.example.ui.theme.Emerald3DMid
import com.example.ui.theme.Emerald3DTop
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.SlateDoneLight
import com.example.ui.theme.SlateMutedDark
import com.example.ui.theme.SlateMutedLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.swarVelColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarTabContent(
  uiState: TaskUiState,
  strings: UiStrings,
  onMarkDone: (TaskEntity) -> Unit,
  onSnooze: (TaskEntity) -> Unit,
  onSkip: (TaskEntity) -> Unit,
  onEditTask: (TaskEntity) -> Unit,
  onSpeakPreview: (String) -> Unit,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onAddFestivalReminder: (String, Long) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit = {},
  selectedDayKey: Long? = null,
  onSelectDayKey: ((Long?) -> Unit)? = null,
  onAddReminderForSelectedDay: (Long) -> Unit = {},
) {
  val now = uiState.currentTimeMillis
  val todayStart = remember(now) { startOfDayMillis(now) }
  val (todayYear, todayMonth) =
    remember(todayStart) {
      Calendar.getInstance().run {
        timeInMillis = todayStart
        get(Calendar.YEAR) to get(Calendar.MONTH)
      }
    }

  var displayedYear by rememberSaveable { mutableIntStateOf(todayYear) }
  var displayedMonth by rememberSaveable { mutableIntStateOf(todayMonth) }
  var internalSelectedDayKey by rememberSaveable { mutableStateOf<Long?>(null) }
  val activeSelectedDayKey = if (onSelectDayKey != null) selectedDayKey else internalSelectedDayKey
  val setSelectedDayKey: (Long?) -> Unit = { dayKey ->
    if (onSelectDayKey != null) {
      onSelectDayKey(dayKey)
    } else {
      internalSelectedDayKey = dayKey
    }
  }

  val activeAllTasks =
    remember(uiState.tasks) { uiState.tasks.filter { !it.isCompleted && !it.isSkipped } }
  val activeTasks =
    remember(activeAllTasks, activeSelectedDayKey) {
      if (activeSelectedDayKey == null) activeAllTasks
      else activeAllTasks.filter { startOfDayMillis(it.triggerAtMillis) == activeSelectedDayKey }
    }
  val tomorrowStart = todayStart + 24 * 60 * 60_000L

  val focusedDayMillis =
    remember(activeSelectedDayKey, displayedYear, displayedMonth, todayYear, todayMonth, todayStart) {
      activeSelectedDayKey
        ?: if (displayedYear == todayYear && displayedMonth == todayMonth) {
          todayStart
        } else {
          Calendar.getInstance()
            .apply {
              set(Calendar.YEAR, displayedYear)
              set(Calendar.MONTH, displayedMonth)
              set(Calendar.DAY_OF_MONTH, 1)
              set(Calendar.HOUR_OF_DAY, 12)
              set(Calendar.MINUTE, 0)
              set(Calendar.SECOND, 0)
              set(Calendar.MILLISECOND, 0)
            }
            .timeInMillis
        }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "calendar_full_month") {
        FullMonthCalendarCard(
          displayedYear = displayedYear,
          displayedMonthZeroBased = displayedMonth,
          tasks = activeAllTasks,
          selectedDayKey = activeSelectedDayKey,
          language = uiState.syncSettings.language,
          strings = strings,
          nowMillis = now,
          onPrevMonth = {
            if (displayedMonth == 0) {
              displayedYear -= 1
              displayedMonth = 11
            } else {
              displayedMonth -= 1
            }
            setSelectedDayKey(null)
          },
          onNextMonth = {
            if (displayedMonth == 11) {
              displayedYear += 1
              displayedMonth = 0
            } else {
              displayedMonth += 1
            }
            setSelectedDayKey(null)
          },
          onJumpToToday = {
            displayedYear = todayYear
            displayedMonth = todayMonth
            setSelectedDayKey(todayStart)
          },
          onSelectDay = { setSelectedDayKey(it) },
        )
      }

      item(key = "calendar_selected_day_panchang") {
        SelectedDayPanchangCard(
          dayMillis = focusedDayMillis,
          language = uiState.syncSettings.language,
          morningHour = uiState.syncSettings.morningPanchangHour,
          morningMinute = uiState.syncSettings.morningPanchangMinute,
          strings = strings,
          onListenPanchang = onListenPanchang,
          onAddReminderForSpecialDay = onAddFestivalReminder,
        )
      }

      val selectedDay = activeSelectedDayKey
      if (selectedDay != null) {
        item(key = "calendar_selected_day_tasks_header") {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = strings.calendarSelectedDayTasksLabel,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onBackground,
            )
            ThreeDSoftPill(
              onClick = { setSelectedDayKey(null) },
              selected = false,
              modifier = Modifier.testTag("calendar_show_all_tasks_btn"),
            ) {
              Text(
                text = strings.calendarShowAllTasksChip,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      if (activeTasks.isEmpty() && selectedDay != null) {
        item(key = "calendar_empty") {
          ThreeDCardSurface(
            shape = RoundedCornerShape(18.dp),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                ThreeDIconOrb(
                  orbSize = 38.dp,
                  cornerRadius = 12.dp,
                  topColor = Azure3DTop,
                  bottomColor = Azure3DDeep,
                  ledgeColor = HeroStartLight,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = strings.emptyFilterTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = strings.emptyFilterDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
              ) {
                ThreeDSoftPill(
                  onClick = { onAddReminderForSelectedDay(selectedDay) },
                  selected = true,
                  accentColor = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.testTag("calendar_empty_add_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Add,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = strings.calendarAddForDayBtn,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                  }
                }
              }
            }
          }
        }
      } else if (activeTasks.isNotEmpty()) {
        items(activeTasks, key = { "cal_${it.id}" }) { task ->
          ScreenshotReminderCard(
            task = task,
            isDueNow = task.triggerAtMillis <= now,
            isLaterDay = task.triggerAtMillis >= tomorrowStart,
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

      item(key = "calendar_upcoming_festivals") {
        UpcomingFestivalsSection(
          language = uiState.syncSettings.language,
          strings = strings,
          morningHour = uiState.syncSettings.morningPanchangHour,
          morningMinute = uiState.syncSettings.morningPanchangMinute,
          nowMillis = now,
          displayedYear = displayedYear,
          displayedMonthZeroBased = displayedMonth,
          onListenPanchang = onListenPanchang,
          onAddReminderForFestival = onAddFestivalReminder,
        )
      }
    }
  }
}

enum class StoredTaskFilter {
  ALL,
  PENDING,
  COMPLETED,
}

@Composable
fun HistoryTabContent(
  uiState: TaskUiState,
  strings: UiStrings,
  onRestoreTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  onMarkDone: (TaskEntity) -> Unit = {},
  onEditTask: (TaskEntity) -> Unit = {},
) {
  var selectedFilter by rememberSaveable { mutableStateOf(StoredTaskFilter.ALL) }
  val allStoredTasks =
    remember(uiState.tasks) {
      uiState.tasks.sortedByDescending { it.updatedAtMillis }
    }
  val (pendingCount, completedHistoryCount, skippedHistoryCount) =
    remember(allStoredTasks) {
      var pending = 0
      var completed = 0
      var skipped = 0
      for (task in allStoredTasks) {
        when {
          task.isCompleted -> completed++
          task.isSkipped -> skipped++
          else -> pending++
        }
      }
      Triple(pending, completed, skipped)
    }
  val displayedTasks =
    remember(allStoredTasks, selectedFilter) {
      when (selectedFilter) {
        StoredTaskFilter.ALL -> allStoredTasks
        StoredTaskFilter.PENDING -> allStoredTasks.filter { !it.isCompleted && !it.isSkipped }
        StoredTaskFilter.COMPLETED -> allStoredTasks.filter { it.isCompleted || it.isSkipped }
      }
    }
  val dateFmt = remember { SimpleDateFormat("dd MMM, yyyy • h:mm a", Locale.getDefault()) }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 140.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      historySectionItems(
        allStoredTasks = allStoredTasks,
        displayedTasks = displayedTasks,
        pendingCount = pendingCount,
        completedHistoryCount = completedHistoryCount,
        skippedHistoryCount = skippedHistoryCount,
        selectedFilter = selectedFilter,
        onSelectFilter = { selectedFilter = it },
        strings = strings,
        dateFmt = dateFmt,
        onRestoreTask = onRestoreTask,
        onDeleteTask = onDeleteTask,
        onMarkDone = onMarkDone,
        onEditTask = onEditTask,
      )
    }
  }
}

fun LazyListScope.historySectionItems(
  allStoredTasks: List<TaskEntity>,
  displayedTasks: List<TaskEntity>,
  pendingCount: Int,
  completedHistoryCount: Int,
  skippedHistoryCount: Int,
  selectedFilter: StoredTaskFilter,
  onSelectFilter: (StoredTaskFilter) -> Unit,
  strings: UiStrings,
  dateFmt: SimpleDateFormat,
  onRestoreTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
  onMarkDone: (TaskEntity) -> Unit = {},
  onEditTask: (TaskEntity) -> Unit = {},
) {
  val completedOrSkippedCount = completedHistoryCount + skippedHistoryCount
      item(key = "history_desc_card") {
        ThreeDCardSurface(
          shape = RoundedCornerShape(18.dp),
          accentColor = MaterialTheme.colorScheme.primary,
          elevation = 4.dp,
          modifier = Modifier.fillMaxWidth().testTag("history_desc_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ThreeDIconOrb(
              orbSize = 36.dp,
              cornerRadius = 11.dp,
              topColor = Azure3DTop,
              bottomColor = Azure3DDeep,
              ledgeColor = HeroStartLight,
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(19.dp),
              )
            }
            Text(
              text = strings.historyTabDesc,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      if (allStoredTasks.isNotEmpty()) {
        item(key = "history_summary") {
          ThreeDCardSurface(
            shape = RoundedCornerShape(18.dp),
            accentColor = MaterialTheme.colorScheme.primary,
            highlighted = true,
            elevation = 7.dp,
            modifier = Modifier.fillMaxWidth().testTag("history_summary_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = strings.historyScreenTitle,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = strings.historyScreenTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Text(
                text =
                  strings.historyAllSummaryStats(
                    pendingCount,
                    completedHistoryCount,
                    skippedHistoryCount,
                  ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        item(key = "history_filter_row") {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(
                Triple(
                  StoredTaskFilter.ALL,
                  strings.historyFilterAll(allStoredTasks.size),
                  "history_filter_all",
                ),
                Triple(
                  StoredTaskFilter.PENDING,
                  strings.historyFilterPending(pendingCount),
                  "history_filter_pending",
                ),
                Triple(
                  StoredTaskFilter.COMPLETED,
                  strings.historyFilterCompleted(completedOrSkippedCount),
                  "history_filter_completed",
                ),
              )
              .forEach { (filter, label, tag) ->
                val selected = selectedFilter == filter
                ThreeDSoftPill(
                  onClick = { onSelectFilter(filter) },
                  selected = selected,
                  accentColor = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.testTag(tag),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  )
                }
              }
          }
        }
      }

      if (displayedTasks.isEmpty()) {
        item(key = "history_empty") {
          ThreeDCardSurface(
            shape = RoundedCornerShape(22.dp),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ThreeDIconOrb(
                orbSize = 52.dp,
                cornerRadius = 16.dp,
                topColor = Azure3DTop,
                bottomColor = Azure3DDeep,
                ledgeColor = HeroStartLight,
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(28.dp),
                )
              }
              Text(
                text =
                  if (allStoredTasks.isEmpty()) strings.historyEmptyTitle
                  else strings.emptyFilterTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Text(
                text =
                  if (allStoredTasks.isEmpty()) strings.historyEmptyDesc
                  else strings.emptyFilterDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              if (allStoredTasks.isNotEmpty() && selectedFilter != StoredTaskFilter.ALL) {
                ThreeDSoftPill(
                  onClick = { onSelectFilter(StoredTaskFilter.ALL) },
                  selected = true,
                  modifier = Modifier.padding(top = 6.dp).testTag("history_clear_filter_btn"),
                ) {
                  Text(
                    text = strings.clearFilterBtn,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                  )
                }
              }
            }
          }
        }
      } else {
        items(displayedTasks, key = { "hist_${it.id}" }) { task ->
          val isPending = !task.isCompleted && !task.isSkipped
          val cardAccent =
            when {
              isPending -> MaterialTheme.colorScheme.primary
              task.isSkipped -> MaterialTheme.colorScheme.outline
              else -> Emerald3DTop
            }
          ThreeDCardSurface(
            shape = RoundedCornerShape(20.dp),
            accentColor = cardAccent,
            highlighted = isPending,
            elevation = if (isPending) 7.dp else 4.dp,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable { onEditTask(task) }
                .testTag("history_card_${task.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              ThreeDIconOrb(
                orbSize = 38.dp,
                cornerRadius = 12.dp,
                topColor =
                  when {
                    isPending -> Azure3DTop
                    task.isSkipped -> SlateMutedDark
                    else -> Emerald3DTop
                  },
                bottomColor =
                  when {
                    isPending -> Azure3DDeep
                    task.isSkipped -> SlateMutedLight
                    else -> Emerald3DDeep
                  },
                ledgeColor =
                  when {
                    isPending -> HeroStartLight
                    task.isSkipped -> SlateDoneLight
                    else -> Emerald3DMid
                  },
              ) {
                Icon(
                  imageVector =
                    when {
                      isPending -> Icons.Rounded.Schedule
                      task.isSkipped -> Icons.Rounded.SkipNext
                      else -> Icons.Rounded.CheckCircle
                    },
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(20.dp),
                )
              }

              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = task.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (task.notes.isNotBlank()) {
                  Text(
                    text = task.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color =
                      when {
                        isPending -> MaterialTheme.colorScheme.primaryContainer
                        task.isSkipped -> MaterialTheme.colorScheme.surfaceVariant
                        else -> MaterialTheme.colorScheme.tertiaryContainer
                      },
                  ) {
                    Text(
                      text =
                        when {
                          isPending -> strings.pendingBadge
                          task.isSkipped -> strings.skippedBadge
                          else -> strings.statCompleted
                        },
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color =
                        when {
                          isPending -> MaterialTheme.colorScheme.onPrimaryContainer
                          task.isSkipped -> MaterialTheme.colorScheme.onSurfaceVariant
                          else -> MaterialTheme.colorScheme.onTertiaryContainer
                        },
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                  Text(
                    text =
                      dateFmt.format(
                        Date(if (isPending) task.triggerAtMillis else task.updatedAtMillis)
                      ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }

              if (isPending) {
                IconButton(
                  onClick = { onMarkDone(task) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("history_done_task_${task.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircleOutline,
                    contentDescription = strings.btnDone,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              } else {
                IconButton(
                  onClick = { onRestoreTask(task) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("restore_task_${task.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = strings.btnRestore,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
              IconButton(
                onClick = { onDeleteTask(task) },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("delete_hist_${task.id}"),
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

@Composable
fun MoreTabContent(
  uiState: TaskUiState,
  strings: UiStrings,
  onOpenVoiceSettings: () -> Unit,
  onOpenVoiceTest: () -> Unit = {},
  onOpenVoiceHelp: () -> Unit = {},
  onEditUserName: () -> Unit,
  onOpenSheetSettings: () -> Unit,
  onToggleMorningPanchang: (Boolean) -> Unit,
  onPickMorningPanchangTime: () -> Unit,
  onPreviewMorningPanchang: () -> Unit,
  onToggleInternetAutoSync: (Boolean) -> Unit = {},
  onExportLocalBackup: () -> Unit = {},
  onImportLocalBackup: () -> Unit = {},
  onOpenMoneyLedger: () -> Unit = {},
  onOpenTimelineHistory: () -> Unit = {},
  onOpenHomePreferences: () -> Unit = {},
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // User Profile Card (Name, Birth Date, Birthday Countdown & Rashi)
      item(key = "more_user_profile_card") {
        val settings = uiState.syncSettings
        val rashiMeta =
          remember(settings.selectedRashiIndex, settings.language) {
            RashiBhavishyaEngine.getRashiMeta(settings.selectedRashiIndex, settings.language)
          }
        val birthDateText =
          remember(settings.birthDay, settings.birthMonth, settings.birthYear, settings.language) {
            if (settings.hasBirthDate) {
              val cal =
                Calendar.getInstance().apply {
                  set(Calendar.YEAR, if (settings.birthYear >= 1900) settings.birthYear else 2000)
                  set(Calendar.MONTH, settings.birthMonth - 1)
                  set(
                    Calendar.DAY_OF_MONTH,
                    settings.birthDay.coerceAtMost(getActualMaximum(Calendar.DAY_OF_MONTH)),
                  )
                }
              val pattern = if (settings.birthYear >= 1900) "dd MMM yyyy" else "dd MMM"
              SimpleDateFormat(pattern, settings.language.toLocale()).format(Date(cal.timeInMillis))
            } else {
              null
            }
          }
        val daysUntilBday =
          remember(settings, uiState.currentTimeMillis) {
            settings.daysUntilBirthday(uiState.currentTimeMillis)
          }

        ThreeDCardSurface(
          shape = RoundedCornerShape(22.dp),
          accentColor = MaterialTheme.colorScheme.primary,
          highlighted = true,
          elevation = 8.dp,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .clickable(onClick = onEditUserName)
              .minimumInteractiveComponentSize()
              .testTag("drawer_user_profile_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ThreeDIconOrb(
              orbSize = 50.dp,
              cornerRadius = 25.dp,
              topColor = HeroStartLight,
              bottomColor = CoralAccentStart,
              ledgeColor = CoralLedgeDeep,
            ) {
              Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = strings.profileTitle,
                tint = Color.White,
                modifier = Modifier.size(25.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = settings.userName.ifBlank { strings.profileTitle },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Cake,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text =
                    when {
                      settings.isBirthdayToday(uiState.currentTimeMillis) -> strings.birthdayTodayBadge
                      birthDateText != null -> "$birthDateText • ${rashiMeta.symbol} ${rashiMeta.shortName}"
                      else -> "${strings.birthDatePlaceholder} • ${rashiMeta.symbol} ${rashiMeta.shortName}"
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color =
                    if (settings.isBirthdayToday(uiState.currentTimeMillis)) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight =
                    if (settings.isBirthdayToday(uiState.currentTimeMillis)) FontWeight.Bold else FontWeight.Normal,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (!settings.isBirthdayToday(uiState.currentTimeMillis) && daysUntilBday != null) {
                Text(
                  text = strings.birthdayCountdownMsg(daysUntilBday),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = strings.profileTitle,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      // Daily Morning Hindu Panchang Voice & Notification Settings
      item(key = "more_morning_panchang") {
        MorningPanchangSettingsCard(
          enabled = uiState.syncSettings.morningPanchangEnabled,
          hour = uiState.syncSettings.morningPanchangHour,
          minute = uiState.syncSettings.morningPanchangMinute,
          strings = strings,
          onToggleEnabled = onToggleMorningPanchang,
          onPickTime = onPickMorningPanchangTime,
          onPreviewMorningVoice = onPreviewMorningPanchang,
        )
      }

      // Internet Auto-Sync Permission & Live Status Card
      item(key = "more_internet_auto_sync") {
        val syncTimeStr =
          remember(uiState.lastFullSyncMillis, uiState.syncSettings.language) {
            if (uiState.lastFullSyncMillis > 0L) {
              SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(uiState.lastFullSyncMillis))
            } else {
              "--"
            }
          }
        val statusOkColor = MaterialTheme.swarVelColors.success
        ThreeDCardSurface(
          shape = RoundedCornerShape(22.dp),
          accentColor = if (uiState.isOnline) CoralAccentStart else MaterialTheme.colorScheme.primary,
          highlighted = uiState.isOnline,
          elevation = 6.dp,
          modifier = Modifier.fillMaxWidth().testTag("internet_auto_sync_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ThreeDIconOrb(
              orbSize = 44.dp,
              cornerRadius = 14.dp,
              topColor = if (uiState.isOnline) AmberAccent else Azure3DTop,
              bottomColor = if (uiState.isOnline) CoralAccentStart else Azure3DDeep,
              ledgeColor = if (uiState.isOnline) CoralLedgeDeep else HeroStartLight,
            ) {
              Icon(
                imageVector = if (uiState.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = strings.internetAutoSyncToggle,
                tint = Color.White,
                modifier = Modifier.size(21.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = strings.internetAutoSyncToggle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text =
                  if (uiState.isOnline) strings.statusOnlineSynced(syncTimeStr)
                  else strings.statusOffline,
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (uiState.isOnline) statusOkColor
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = strings.internetAutoSyncToggleDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = statusOkColor.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, statusOkColor.copy(alpha = 0.45f)),
              modifier = Modifier.testTag("internet_auto_sync_always_on_badge"),
            ) {
              Text(
                text = strings.alwaysOnBadge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = statusOkColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      // Local JSON Backup & Restore Card (100% offline, zero cloud/Firebase)
      item(key = "more_local_backup_card") {
        ThreeDCardSurface(
          shape = RoundedCornerShape(22.dp),
          accentColor = MaterialTheme.colorScheme.primary,
          highlighted = false,
          elevation = 4.dp,
          modifier = Modifier.fillMaxWidth().testTag("local_backup_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.SaveAlt,
                contentDescription = strings.localBackupSectionTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.localBackupSectionTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = strings.localBackupSectionDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ThreeDSoftPill(
                onClick = onExportLocalBackup,
                selected = true,
                modifier = Modifier.weight(1f).testTag("export_local_backup_btn"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SaveAlt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = strings.exportBackupBtn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              ThreeDSoftPill(
                onClick = onImportLocalBackup,
                selected = false,
                modifier = Modifier.weight(1f).testTag("import_local_backup_btn"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = strings.importBackupBtn,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Clean Settings-Style List Section matching Reference Settings Screen
      item(key = "more_action_rows") {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.moreTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
          )
          MoreActionTile(
            title = strings.prefDialogTitle,
            subtitle = strings.prefDrawerSubtitle(uiState.syncSettings.preferredCategories.size),
            icon = Icons.Rounded.Tune,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenHomePreferences,
          )
          val pendingLoans = uiState.pendingMoneyLoans
          MoreActionTile(
            title = strings.moneySectionTitle,
            subtitle =
              strings.moneyDrawerSubtitle(
                MoneyLoanSmsHelper.formatRupees(uiState.totalMoneyGivenPending),
                pendingLoans.size,
              ),
            icon = Icons.Rounded.CurrencyRupee,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenMoneyLedger,
            modifier = Modifier.testTag("drawer_money_ledger_tile"),
          )
          val completedTasksCount = remember(uiState.tasks) { uiState.tasks.count { it.isCompleted } }
          MoreActionTile(
            title = strings.timelineHistoryScreenTitle,
            subtitle = "${strings.statCompleted}: $completedTasksCount",
            icon = Icons.AutoMirrored.Rounded.ShowChart,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenTimelineHistory,
            modifier = Modifier.testTag("drawer_timeline_history_tile"),
          )
          MoreActionTile(
            title = strings.voiceSettingsTitle,
            subtitle =
              if (uiState.syncSettings.voiceGender == VoiceGender.MALE) strings.voicePillMale
              else strings.voicePillFemale,
            icon = Icons.Rounded.RecordVoiceOver,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenVoiceSettings,
          )
          MoreActionTile(
            title = strings.voiceTestTitle,
            subtitle = strings.voiceTestDrawerSubtitle,
            icon = Icons.Rounded.GraphicEq,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenVoiceTest,
            modifier = Modifier.testTag("drawer_voice_test_tile"),
          )
          MoreActionTile(
            title = strings.voiceHelpTitle,
            subtitle = strings.voiceHelpDrawerSubtitle,
            icon = Icons.AutoMirrored.Rounded.HelpOutline,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenVoiceHelp,
            modifier = Modifier.testTag("drawer_voice_help_tile"),
          )
          val context = LocalContext.current
          MoreActionTile(
            title = strings.privacyPolicyLabel,
            subtitle = "https://sites.google.com/view/swarvel-privacy-policy/home",
            icon = Icons.Rounded.Lock,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = {
              val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse("https://sites.google.com/view/swarvel-privacy-policy/home"))
              try {
                context.startActivity(intent)
              } catch (_: ActivityNotFoundException) {}
            },
            modifier = Modifier.testTag("drawer_privacy_policy_tile"),
          )
          val sheetVisualState =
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
          val lastSyncFormatted =
            remember(uiState.syncSettings.lastSyncMillis, uiState.syncSettings.language) {
              formatSyncTimeLabel(uiState.syncSettings.lastSyncMillis, uiState.syncSettings.language)
            }
          MoreActionTile(
            title = strings.sheetDialogTitle,
            subtitle =
              when {
                uiState.isSyncing -> strings.backupInProgressLabel
                sheetVisualState == SheetSyncVisualState.NOT_LINKED ->
                  "${strings.syncStateNotLinked} • ${strings.linkSheet}"
                sheetVisualState == SheetSyncVisualState.UNAUTHORIZED ->
                  "${strings.syncStateUnauthorized} • ${uiState.syncSettings.lastSyncStatus}"
                sheetVisualState == SheetSyncVisualState.FAILED ->
                  "${strings.syncStateFailed} • ${uiState.syncSettings.lastSyncStatus.ifBlank { strings.backupRetryQueuedLabel }}"
                sheetVisualState == SheetSyncVisualState.PENDING ->
                  strings.pendingBackupLabel(uiState.pendingSyncCount.coerceAtLeast(1))
                lastSyncFormatted != null ->
                  "${strings.syncStateSynced} • ${strings.syncLastSyncedAt(lastSyncFormatted)}"
                else -> strings.syncStateSynced
              },
            icon =
              when (sheetVisualState) {
                SheetSyncVisualState.NOT_LINKED -> Icons.Rounded.LinkOff
                SheetSyncVisualState.SYNCED -> Icons.Rounded.CloudDone
                SheetSyncVisualState.PENDING -> Icons.Rounded.CloudUpload
                SheetSyncVisualState.FAILED -> Icons.Rounded.CloudOff
                SheetSyncVisualState.UNAUTHORIZED -> Icons.Rounded.Lock
              },
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenSheetSettings,
            modifier = Modifier.testTag("drawer_sheet_sync_tile"),
          )
        }
      }
    }
  }
}

@Composable
private fun MoreActionTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  badgeColors: List<Color>,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color.Transparent,
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(22.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
