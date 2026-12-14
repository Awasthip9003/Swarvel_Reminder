package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import com.example.panchang.RashiBhavishyaEngine
import java.util.Calendar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.AppThemeMode
import com.example.data.TaskEntity
import com.example.data.VoiceGender
import com.example.panchang.DailyRashiBhavishya
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.HinduPanchangInfo
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.PeachSpark
import com.example.ui.theme.RubyPrimary
import java.text.SimpleDateFormat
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
  onClickMorningPanchangTime: () -> Unit,
  onAddFestivalReminder: (String, Long) -> Unit,
  onSelectRashi: (Int) -> Unit,
  onListenRashi: (DailyRashiBhavishya) -> Unit,
  onOpenSheetSettings: () -> Unit,
  onDeleteTask: (TaskEntity) -> Unit = {},
) {
  var selectedDayKey by rememberSaveable { mutableStateOf<Long?>(null) }
  val activeTasks =
    remember(uiState.tasks, selectedDayKey) {
      uiState.tasks.filter { task ->
        !task.isCompleted &&
          !task.isSkipped &&
          (selectedDayKey == null || startOfDayMillis(task.triggerAtMillis) == selectedDayKey)
      }
    }
  val now = uiState.currentTimeMillis
  val tomorrowStart = startOfDayMillis(now) + 24 * 60 * 60_000L

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "calendar_week_strip") {
        WeekCalendarStrip(
          tasks = uiState.tasks.filter { !it.isCompleted && !it.isSkipped },
          selectedDayKey = selectedDayKey,
          language = uiState.syncSettings.language,
          strings = strings,
          nowMillis = now,
          onSelectDay = { selectedDayKey = it },
        )
      }

      if (activeTasks.isEmpty()) {
        item(key = "calendar_empty") {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp),
              )
              Text(
                text = strings.emptyFilterTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
              Text(
                text = strings.emptyFilterDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(activeTasks, key = { "cal_${it.id}" }) { task ->
          ScreenshotReminderCard(
            task = task,
            isDueNow = task.triggerAtMillis <= now,
            isLaterDay = task.triggerAtMillis >= tomorrowStart,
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

      item(key = "calendar_upcoming_festivals") {
        UpcomingFestivalsSection(
          language = uiState.syncSettings.language,
          strings = strings,
          morningHour = uiState.syncSettings.morningPanchangHour,
          morningMinute = uiState.syncSettings.morningPanchangMinute,
          nowMillis = now,
          onListenPanchang = onListenPanchang,
          onAddReminderForFestival = onAddFestivalReminder,
        )
      }
    }
  }
}

private enum class StoredTaskFilter {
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
  val pendingCount =
    remember(allStoredTasks) { allStoredTasks.count { !it.isCompleted && !it.isSkipped } }
  val completedHistoryCount = remember(allStoredTasks) { allStoredTasks.count { it.isCompleted } }
  val skippedHistoryCount = remember(allStoredTasks) { allStoredTasks.count { it.isSkipped } }
  val completedOrSkippedCount = completedHistoryCount + skippedHistoryCount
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item(key = "history_desc_card") {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
          modifier = Modifier.fillMaxWidth().testTag("history_desc_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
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
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth().testTag("history_summary_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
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
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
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
                color = MaterialTheme.colorScheme.primary,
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
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                  border =
                    BorderStroke(
                      width = if (selected) 1.4.dp else 1.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                    ),
                  modifier =
                    Modifier.clip(RoundedCornerShape(999.dp))
                      .clickable { selectedFilter = filter }
                      .minimumInteractiveComponentSize()
                      .testTag(tag),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color =
                      if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                      else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  )
                }
              }
          }
        }
      }

      if (displayedTasks.isEmpty()) {
        item(key = "history_empty") {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
              )
              Text(
                text =
                  if (allStoredTasks.isEmpty()) strings.historyEmptyTitle
                  else strings.emptyFilterTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
            }
          }
        }
      } else {
        items(displayedTasks, key = { "hist_${it.id}" }) { task ->
          val isPending = !task.isCompleted && !task.isSkipped
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (isPending) 1.2.dp else 1.dp,
                color =
                  if (isPending) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
              ),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onEditTask(task) }
                .testTag("history_card_${task.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector =
                  when {
                    isPending -> Icons.Rounded.Schedule
                    task.isSkipped -> Icons.Rounded.SkipNext
                    else -> Icons.Rounded.CheckCircle
                  },
                contentDescription = null,
                tint =
                  when {
                    isPending -> MaterialTheme.colorScheme.primary
                    task.isSkipped -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.tertiary
                  },
                modifier = Modifier.size(26.dp),
              )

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
  }
}

@Composable
fun MoreTabContent(
  uiState: TaskUiState,
  strings: UiStrings,
  isDarkScreen: Boolean,
  onSelectThemeMode: (AppThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onOpenVoiceSettings: () -> Unit,
  onTestVoice: () -> Unit,
  onEditUserName: () -> Unit,
  onOpenSheetSettings: () -> Unit,
  onOpenContact: () -> Unit,
  onToggleMorningPanchang: (Boolean) -> Unit,
  onPickMorningPanchangTime: () -> Unit,
  onPreviewMorningPanchang: () -> Unit,
  onToggleInternetAutoSync: (Boolean) -> Unit = {},
  onListenSuvichar: (String) -> Unit = {},
) {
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
              val locale =
                when (settings.language) {
                  AppLanguage.MARATHI -> Locale("mr", "IN")
                  AppLanguage.HINDI -> Locale("hi", "IN")
                  AppLanguage.ENGLISH -> Locale.ENGLISH
                }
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
              SimpleDateFormat(pattern, locale).format(Date(cal.timeInMillis))
            } else {
              null
            }
          }
        val daysUntilBday =
          remember(settings, uiState.currentTimeMillis) {
            settings.daysUntilBirthday(uiState.currentTimeMillis)
          }

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          shadowElevation = 3.dp,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .clickable(onClick = onEditUserName)
              .minimumInteractiveComponentSize()
              .testTag("drawer_user_profile_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(48.dp)
                  .clip(CircleShape)
                  .background(Brush.linearGradient(listOf(HeroStartLight, CoralAccentStart))),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = strings.profileTitle,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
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
                    if (settings.isBirthdayToday(uiState.currentTimeMillis)) MaterialTheme.colorScheme.primary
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
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().testTag("internet_auto_sync_card"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(
                    Brush.linearGradient(
                      if (uiState.isOnline) listOf(AmberAccent, CoralAccentStart)
                      else listOf(HeroStartLight, HeroMidLight)
                    )
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (uiState.isOnline) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                contentDescription = strings.internetAutoSyncToggle,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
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
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = strings.internetAutoSyncToggleDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = uiState.syncSettings.internetAutoSyncAllowed,
              onCheckedChange = onToggleInternetAutoSync,
              modifier = Modifier.testTag("internet_auto_sync_switch"),
            )
          }
        }
      }

      // Action List Items: Voice Settings, Google Sheets Sync, Developer Contact
      item(key = "more_action_rows") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          MoreActionTile(
            title = strings.voiceSettingsTitle,
            subtitle =
              if (uiState.syncSettings.voiceGender == VoiceGender.MALE) strings.voicePillMale
              else strings.voicePillFemale,
            icon = Icons.Rounded.RecordVoiceOver,
            badgeColors = listOf(CoralAccentStart, CoralAccentEnd),
            onClick = onOpenVoiceSettings,
          )
          MoreActionTile(
            title = strings.sheetDialogTitle,
            subtitle =
              when {
                uiState.isSyncing -> strings.backupInProgressLabel
                uiState.syncSettings.sheetWebAppUrl.isNotBlank() && uiState.pendingSyncCount > 0 ->
                  strings.pendingBackupLabel(uiState.pendingSyncCount)
                uiState.syncSettings.sheetWebAppUrl.isNotBlank() &&
                  uiState.syncSettings.autoSyncEnabled ->
                  strings.backupWorkerActiveLabel
                uiState.syncSettings.sheetWebAppUrl.isNotBlank() -> strings.sheetLinked
                else -> strings.linkSheet
              },
            icon =
              if (uiState.syncSettings.sheetWebAppUrl.isNotBlank()) Icons.Rounded.CloudDone
              else Icons.Rounded.CloudQueue,
            badgeColors = listOf(HeroStartLight, HeroMidLight),
            onClick = onOpenSheetSettings,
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
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.linearGradient(badgeColors)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (subtitle.isNotBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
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
