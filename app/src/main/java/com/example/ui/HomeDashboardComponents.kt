package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.TaskEntity
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDSoftPill
import java.text.SimpleDateFormat
import java.util.Calendar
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
      val locale = language.toLocale()
      val dayFmt = SimpleDateFormat("EEE", locale)
      val numFmt = SimpleDateFormat("d", Locale.getDefault())
      val reusableCal = Calendar.getInstance()
      val taskDayKeys = HashSet<Long>(tasks.size)
      for (task in tasks) {
        reusableCal.timeInMillis = task.triggerAtMillis
        reusableCal.set(Calendar.HOUR_OF_DAY, 0)
        reusableCal.set(Calendar.MINUTE, 0)
        reusableCal.set(Calendar.SECOND, 0)
        reusableCal.set(Calendar.MILLISECOND, 0)
        taskDayKeys.add(reusableCal.timeInMillis)
      }

      reusableCal.timeInMillis = todayStart
      reusableCal.add(Calendar.DAY_OF_MONTH, -3)
      List(7) { idx ->
        val offset = idx - 3
        val key = reusableCal.timeInMillis
        val date = reusableCal.time
        val item =
          DayChipItem(
            dayKey = key,
            dayShort = dayFmt.format(date).take(3),
            dateNumber = numFmt.format(date),
            isToday = offset == 0,
            hasTasks = taskDayKeys.contains(key),
          )
        reusableCal.add(Calendar.DAY_OF_MONTH, 1)
        item
      }
    }

  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val selectedBrush =
    remember {
      Brush.verticalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight))
    }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      dayItems.forEachIndexed { idx, item ->
        val isHighlighted =
          if (selectedDayKey != null) selectedDayKey == item.dayKey else item.isToday
        val cellShape = RoundedCornerShape(16.dp)

        Surface(
          shape = cellShape,
          color = Color.Transparent,
          border =
            if (isHighlighted) null
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
          modifier =
            Modifier.weight(1f)
              .minimumInteractiveComponentSize()
              .padding(horizontal = 2.5.dp)
              .then(
                if (isHighlighted) {
                  Modifier.shadow(
                    elevation = 4.dp,
                    shape = cellShape,
                    ambientColor = HeroEndLight.copy(alpha = 0.30f),
                    spotColor = HeroStartLight.copy(alpha = 0.35f),
                  )
                    .clip(cellShape)
                    .background(selectedBrush)
                } else {
                  Modifier.clip(cellShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                }
              )
              .clickable {
                onSelectDay(if (selectedDayKey == item.dayKey) null else item.dayKey)
              }
              .padding(vertical = 10.dp)
              .testTag("week_day_$idx"),
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = item.dayShort,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
              color =
                if (isHighlighted) Color.White.copy(alpha = 0.90f)
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = item.dateNumber,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = if (isHighlighted) Color.White else MaterialTheme.colorScheme.onSurface,
            )
            Box(
              modifier =
                Modifier.size(5.dp)
                  .clip(CircleShape)
                  .background(
                    when {
                      item.hasTasks && isHighlighted -> Color.White
                      item.hasTasks -> if (isDark) MaterialTheme.colorScheme.primary else HeroMidLight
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
        ThreeDSoftPill(
          onClick = { onSelectDay(null) },
          selected = false,
          modifier = Modifier.testTag("week_day_all"),
        ) {
          Text(
            text = "${strings.allDaysLabel} (${tasks.size})",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }
    }
  }
}
