package com.example.ui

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.TaskEntity
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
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
  val pillBrush =
    remember(isDark) {
      Brush.verticalGradient(
        if (isDark) listOf(HeroMidDark, HeroEndDark)
        else listOf(HeroStartLight, HeroMidLight)
      )
    }

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
