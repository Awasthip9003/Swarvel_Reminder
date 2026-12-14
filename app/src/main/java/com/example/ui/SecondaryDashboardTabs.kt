package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CheckCircle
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
          )
        }
      }

      item(key = "calendar_selected_day_suvichar") {
        val targetMillis = selectedDayKey ?: now
        DailySuvicharCard(
          dateMillis = targetMillis,
          language = uiState.syncSettings.language,
          strings = strings,
          onListenSuvichar = onSpeakPreview,
        )
      }

      item(key = "calendar_selected_day_panchang") {
        val targetMillis = selectedDayKey ?: now
        val dayPanchang =
          remember(targetMillis, uiState.syncSettings.language) {
            HinduPanchangEngine.forMillis(targetMillis, uiState.syncSettings.language)
          }
        HinduPanchangTodayCard(
          info = dayPanchang,
          morningEnabled = uiState.syncSettings.morningPanchangEnabled,
          morningHour = uiState.syncSettings.morningPanchangHour,
          morningMinute = uiState.syncSettings.morningPanchangMinute,
          strings = strings,
          onListenPanchang = onListenPanchang,
          onClickMorningTime = onClickMorningPanchangTime,
          onAddReminderForSpecialDay = onAddFestivalReminder,
        )
      }

      item(key = "calendar_selected_day_rashi") {
        val targetMillis = selectedDayKey ?: now
        DailyRashiBhavishyaCard(
          dateMillis = targetMillis,
          selectedRashiIndex = uiState.syncSettings.selectedRashiIndex,
          language = uiState.syncSettings.language,
          strings = strings,
          onSelectRashi = onSelectRashi,
          onListenRashi = onListenRashi,
        )
      }

      item(key = "calendar_spotlight") {
        CurvedWaveStatsCard(
          uiState = uiState,
          strings = strings,
          onOpenSheetSettings = onOpenSheetSettings,
        )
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

@Composable
fun HistoryTabContent(
  uiState: TaskUiState,
  strings: UiStrings,
  onRestoreTask: (TaskEntity) -> Unit,
  onDeleteTask: (TaskEntity) -> Unit,
) {
  val historyTasks =
    remember(uiState.tasks) {
      uiState.tasks
        .filter { it.isCompleted || it.isSkipped }
        .sortedByDescending { it.updatedAtMillis }
    }
  val completedHistoryCount = remember(historyTasks) { historyTasks.count { it.isCompleted } }
  val skippedHistoryCount = remember(historyTasks) { historyTasks.count { it.isSkipped } }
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

      if (historyTasks.isNotEmpty()) {
        item(key = "history_summary") {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier.fillMaxWidth().testTag("history_summary_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = strings.navHistory,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = strings.navHistory,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
              Text(
                text = strings.historySummaryStats(completedHistoryCount, skippedHistoryCount),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }

      if (historyTasks.isEmpty()) {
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
                text = strings.historyEmptyTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              )
              Text(
                text = strings.historyEmptyDesc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(historyTasks, key = { "hist_${it.id}" }) { task ->
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth().testTag("history_card_${task.id}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector =
                  if (task.isSkipped) Icons.Rounded.SkipNext else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint =
                  if (task.isSkipped) MaterialTheme.colorScheme.onSurfaceVariant
                  else MaterialTheme.colorScheme.tertiary,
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
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color =
                      if (task.isSkipped) MaterialTheme.colorScheme.surfaceVariant
                      else MaterialTheme.colorScheme.tertiaryContainer,
                  ) {
                    Text(
                      text = if (task.isSkipped) strings.skippedBadge else strings.statCompleted,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color =
                        if (task.isSkipped) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                  Text(
                    text = dateFmt.format(Date(task.updatedAtMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              IconButton(
                onClick = { onRestoreTask(task) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("restore_task_${task.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Restore,
                  contentDescription = strings.btnRestore,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              IconButton(
                onClick = { onDeleteTask(task) },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_hist_${task.id}"),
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

      // Developer Showcase Card with Photo
      item(key = "more_developer_card") {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
          shadowElevation = 4.dp,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .clickable(onClick = onOpenContact)
              .minimumInteractiveComponentSize()
              .testTag("open_contact_card"),
        ) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .background(
                  Brush.horizontalGradient(
                    colors =
                      listOf(
                        (if (isDarkScreen) HeroEndDark else HeroStartLight).copy(
                          alpha = if (isDarkScreen) 0.22f else 0.08f
                        ),
                        AmberAccent.copy(alpha = if (isDarkScreen) 0.14f else 0.05f),
                        CoralAccentStart.copy(alpha = if (isDarkScreen) 0.12f else 0.05f),
                      )
                  )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Box(
              modifier =
                Modifier.size(56.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(CoralAccentStart, GoldGlow, PeachSpark, RubyPrimary)
                    )
                  )
                  .padding(2.5.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surface)
                  .padding(2.dp),
              contentAlignment = Alignment.Center,
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_developer_pradip),
                contentDescription = strings.developerName,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier =
                  Modifier.fillMaxSize().clip(CircleShape).testTag("home_developer_avatar"),
              )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = strings.developerRoleLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = strings.developerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.contactCardHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      if (isDarkScreen) listOf(HeroMidDark, HeroEndDark)
                      else listOf(HeroStartLight, HeroMidLight)
                    )
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = strings.contactPageTitle,
                tint = GoldGlow,
              )
            }
          }
        }
      }

      // Theme Mode Inline Toggle Cards
      item(key = "more_theme_section") {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.themeSectionTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                  Triple(AppThemeMode.SYSTEM, strings.themeSystem, Icons.Rounded.Schedule),
                  Triple(AppThemeMode.LIGHT, strings.themeLight, Icons.Rounded.LightMode),
                  Triple(AppThemeMode.DARK, strings.themeDark, Icons.Rounded.DarkMode),
                )
                .forEach { (mode, label, icon) ->
                  val selected = uiState.syncSettings.themeMode == mode
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color =
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceVariant,
                    border =
                      BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                      ),
                    modifier =
                      Modifier.weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectThemeMode(mode) }
                        .minimumInteractiveComponentSize(),
                  ) {
                    Column(
                      modifier = Modifier.padding(vertical = 10.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                      Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color =
                          if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                          else MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
            }
          }
        }
      }

      // Language Switcher Card
      item(key = "more_language_section") {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.chooseLanguageTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              AppLanguage.entries.forEach { lang ->
                val selected = lang == uiState.syncSettings.language
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                  border =
                    BorderStroke(
                      width = if (selected) 1.5.dp else 1.dp,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    ),
                  modifier =
                    Modifier.weight(1f)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { onSelectLanguage(lang) }
                      .minimumInteractiveComponentSize(),
                ) {
                  Box(
                    modifier = Modifier.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = lang.nativeDisplayName(),
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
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

      // Action List Items: Voice Settings, Test Voice, Name, Google Sheets Sync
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
            title = strings.testVoiceBtn,
            subtitle = strings.voicePreviewTitle,
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            badgeColors = listOf(AmberAccent, CoralAccentStart),
            onClick = onTestVoice,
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
