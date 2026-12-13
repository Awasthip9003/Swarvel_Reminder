package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.TaskEntity
import com.example.data.VoiceGender
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.PeachSpark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DayChipItem(
  val dayKey: Long,
  val dayShort: String,
  val dateNumber: String,
  val isToday: Boolean,
  val hasTasks: Boolean,
)

fun startOfDayMillis(millis: Long): Long =
  Calendar.getInstance().apply {
    timeInMillis = millis
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }.timeInMillis

@Composable
fun WeekCalendarStrip(
  tasks: List<TaskEntity>,
  selectedDayKey: Long?,
  language: AppLanguage,
  strings: UiStrings,
  nowMillis: Long = System.currentTimeMillis(),
  onSelectDay: (Long?) -> Unit,
) {
  val todayStart = startOfDayMillis(nowMillis)
  val dayItems =
    remember(tasks, language, todayStart) {
      val locale =
        when (language) {
          AppLanguage.MARATHI -> Locale("mr", "IN")
          AppLanguage.HINDI -> Locale("hi", "IN")
          AppLanguage.ENGLISH -> Locale.ENGLISH
        }
      val dayFmt = SimpleDateFormat("EEE", locale)
      val numFmt = SimpleDateFormat("d", Locale.getDefault())
      val taskDayKeys = tasks.map { startOfDayMillis(it.triggerAtMillis) }.toSet()

      (-3..3).map { offset ->
        val cal =
          Calendar.getInstance().apply {
            timeInMillis = todayStart
            add(Calendar.DAY_OF_MONTH, offset)
          }
        val key = cal.timeInMillis
        DayChipItem(
          dayKey = key,
          dayShort = dayFmt.format(cal.time).take(3),
          dateNumber = numFmt.format(cal.time),
          isToday = offset == 0,
          hasTasks = taskDayKeys.contains(key),
        )
      }
    }

  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val pillBrush =
    Brush.verticalGradient(
      if (isDark) listOf(HeroMidDark, HeroEndDark)
      else listOf(HeroStartLight, HeroMidLight)
    )

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    // 7 equal-width borderless columns matching Screen 2 exactly
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      dayItems.forEachIndexed { idx, item ->
        val isHighlighted =
          if (selectedDayKey != null) selectedDayKey == item.dayKey else item.isToday

        Box(
          modifier =
            Modifier.weight(1f)
              .padding(horizontal = 2.dp)
              .clip(RoundedCornerShape(12.dp))
              .then(
                if (isHighlighted) {
                  Modifier.background(pillBrush)
                } else {
                  Modifier
                }
              )
              .clickable {
                onSelectDay(if (selectedDayKey == item.dayKey) null else item.dayKey)
              }
              .padding(vertical = 8.dp)
              .testTag("week_day_$idx"),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = item.dayShort,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
              color =
                if (isHighlighted) Color.White.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
            Text(
              text = item.dateNumber,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = if (isHighlighted) Color.White else MaterialTheme.colorScheme.onBackground,
            )
            Box(
              modifier =
                Modifier.size(4.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      item.hasTasks && isHighlighted -> GoldGlow
                      item.hasTasks -> CoralAccentStart
                      else -> Color.Transparent
                    }
                  )
            )
          }
        }
      }
    }

    if (selectedDayKey != null) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .clickable { onSelectDay(null) }
              .testTag("week_day_all"),
        ) {
          Text(
            text = "${strings.allDaysLabel} (${tasks.size})",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

@Composable
fun SpotlightReminderCard(
  uiState: TaskUiState,
  strings: UiStrings,
  onTestVoice: () -> Unit,
  onVoiceCreateClick: () -> Unit,
  onOpenVoiceSettings: () -> Unit,
) {
  val nextTask = uiState.nextUpcomingTask
  val upcomingCount = uiState.tasks.count { !it.isCompleted }
  val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

  // Borderless, unboxed clean canvas layout matching Screen 2's spotlight row
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    // Soft Pastel Circle Illustration directly on canvas
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(
      modifier =
        Modifier.size(116.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors =
                if (isDark) listOf(HeroEndDark.copy(alpha = 0.55f), HeroStartDark.copy(alpha = 0.35f))
                else listOf(PeachSpark.copy(alpha = 0.45f), MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f))
            )
          )
          .padding(8.dp),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_voice_reminder_art_1796925823725),
        contentDescription = strings.appTitle,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(CircleShape),
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text =
          if (nextTask != null) "${strings.nextReminderPrefix}: ${nextTask.title}"
          else strings.todaySpotlightLabel,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      Text(
        text =
          if (nextTask != null) timeFormatter.format(Date(nextTask.triggerAtMillis))
          else "$upcomingCount ${strings.statUpcoming}",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      // Primary Coral Pill CTA matching Screen 2 "Details" button
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.Transparent,
          shadowElevation = 5.dp,
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .background(Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd)))
              .clickable(onClick = onTestVoice)
              .minimumInteractiveComponentSize()
              .testTag("test_voice_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.testVoice,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.testVoice,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }

      // Clean borderless inline voice controls
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onOpenVoiceSettings)
              .padding(vertical = 2.dp)
              .testTag("voice_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.RecordVoiceOver,
            contentDescription = strings.voiceSettingsTitle,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text =
              if (uiState.syncSettings.voiceGender == VoiceGender.MALE) strings.voicePillMale
              else strings.voicePillFemale,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
          modifier =
            Modifier.clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onVoiceCreateClick)
              .padding(vertical = 2.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = strings.speakFabLabel,
            tint = CoralAccentStart,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = strings.speakFabLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = CoralAccentStart,
          )
        }
      }
    }
  }
}

@Composable
fun CurvedWaveStatsCard(
  uiState: TaskUiState,
  strings: UiStrings,
  onOpenSheetSettings: () -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val upcomingCount = uiState.tasks.count { !it.isCompleted }
  val completedCount = uiState.tasks.count { it.isCompleted }
  val syncedCount = uiState.tasks.count { it.isSynced }

  val cardBrush =
    Brush.linearGradient(
      colors =
        if (isDark) listOf(HeroStartDark, HeroMidDark, HeroEndDark)
        else listOf(HeroStartLight, HeroMidLight, HeroEndLight)
    )

  Surface(
    shape = RoundedCornerShape(26.dp),
    shadowElevation = 6.dp,
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .background(cardBrush)
          .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Subtle status header inside card matching Screen 2 "Live tracking" pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AlarmOn,
              contentDescription = null,
              tint = GoldGlow,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                if (uiState.permissions.canScheduleExactAlarms) strings.exactAlarmsActive
                else strings.alarmPermissionNeeded,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.88f),
              maxLines = 1,
            )
          }

          Surface(
            color = Color.White.copy(alpha = 0.18f),
            shape = RoundedCornerShape(999.dp),
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onOpenSheetSettings),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector =
                  if (uiState.syncSettings.sheetWebAppUrl.isNotBlank()) Icons.Rounded.CloudDone
                  else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint =
                  if (uiState.syncSettings.sheetWebAppUrl.isNotBlank()) GoldGlow
                  else Color(0xFFE7E5E4),
                modifier = Modifier.size(13.dp),
              )
              Text(
                text =
                  if (uiState.syncSettings.sheetWebAppUrl.isNotBlank()) strings.sheetLinked
                  else strings.linkSheet,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
              )
            }
          }
        }

        // Left Metric Rows + Right Flowing Bezier Wave Curve (Screen 2 Card Archetype)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HeroMetricRow(
              icon = Icons.Rounded.Schedule,
              value = upcomingCount.toString(),
              label = strings.statUpcoming,
            )
            HeroMetricRow(
              icon = Icons.Rounded.TaskAlt,
              value = completedCount.toString(),
              label = strings.statCompleted,
            )
            HeroMetricRow(
              icon = Icons.Rounded.CloudDone,
              value = syncedCount.toString(),
              label = strings.statSynced,
            )
          }

          // Flowing Cubic Bezier Wave Line with Coral Target Dot
          Canvas(modifier = Modifier.weight(1.1f).height(106.dp)) {
            val w = size.width
            val h = size.height
            val start = Offset(w * 0.04f, h * 0.94f)
            val mid = Offset(w * 0.58f, h * 0.44f)
            val end = Offset(w * 0.96f, h * 0.12f)

            val path =
              Path().apply {
                moveTo(start.x, start.y)
                cubicTo(w * 0.12f, h * 0.42f, w * 0.34f, h * 0.62f, mid.x, mid.y)
                cubicTo(w * 0.72f, h * 0.32f, w * 0.80f, h * 0.14f, end.x, end.y)
              }

            drawPath(
              path = path,
              color = Color.White.copy(alpha = 0.22f),
              style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
              path = path,
              color = Color.White,
              style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )

            // Coral Milestone Dot on Wave
            drawCircle(
              color = CoralAccentStart.copy(alpha = 0.35f),
              radius = 12.dp.toPx(),
              center = mid,
            )
            drawCircle(
              color = Color.White,
              radius = 7.5.dp.toPx(),
              center = mid,
            )
            drawCircle(
              color = CoralAccentStart,
              radius = 4.8.dp.toPx(),
              center = mid,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroMetricRow(
  icon: ImageVector,
  value: String,
  label: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = GoldGlow.copy(alpha = 0.9f),
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = Color.White,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White.copy(alpha = 0.80f),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
