package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.TaskEntity
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.RubyPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ProgressDashboardTab(
  uiState: TaskUiState,
  strings: UiStrings,
  onSelectFilterAndShowHome: (TaskFilter) -> Unit,
  onVoiceCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  var weekOffset by remember { mutableIntStateOf(0) }

  val tasks = uiState.tasks
  val completedCount = tasks.count { it.isCompleted }
  val upcomingCount = tasks.count { !it.isCompleted }
  val completionRatio =
    if (tasks.isEmpty()) 0f else (completedCount.toFloat() / tasks.size.toFloat()).coerceIn(0f, 1f)
  val animatedRatio by
    animateFloatAsState(
      targetValue = completionRatio,
      animationSpec = tween(durationMillis = 700),
      label = "ProgressRingAnimation",
    )
  val percentText = "${(completionRatio * 100f).roundToInt()}%"

  val heroBrush =
    Brush.verticalGradient(
      colors =
        if (isDark) listOf(HeroStartDark, HeroMidDark, HeroEndDark)
        else listOf(HeroStartLight, HeroMidLight, HeroEndLight)
    )

  val weeklyBars =
    remember(tasks, weekOffset, uiState.syncSettings.language) {
      computeWeeklyBarData(
        tasks = tasks,
        weekOffset = weekOffset,
        language = uiState.syncSettings.language,
      )
    }

  Column(
    modifier =
      modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(
        rememberScrollState()
      ),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Clean Full-Width Emerald Header with Concentric Halo & White Ring (Screen 3)
    Box(
      modifier = Modifier.fillMaxWidth().background(heroBrush).padding(top = 18.dp, bottom = 54.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Text(
          text = strings.currentProgressTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          textAlign = TextAlign.Center,
        )
        Text(
          text = strings.timelineTabDesc,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = Color.White.copy(alpha = 0.9f),
          textAlign = TextAlign.Center,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          IconButton(
            onClick = { weekOffset -= 1 },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("progress_prev_week"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = "Previous week",
              tint = Color.White.copy(alpha = 0.85f),
              modifier = Modifier.size(28.dp),
            )
          }

          ConcentricProgressRing(
            progress = animatedRatio,
            percentText = percentText,
            completeLabel = strings.completeLabel,
          )

          IconButton(
            onClick = { weekOffset += 1 },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("progress_next_week"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = "Next week",
              tint = Color.White.copy(alpha = 0.85f),
              modifier = Modifier.size(28.dp),
            )
          }
        }
      }
    }

    // Rounded Overlapping Lower Sheet arching up over the header (Screen 3)
    Surface(
      shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
      color = MaterialTheme.colorScheme.background,
      modifier = Modifier.fillMaxWidth().offset(y = (-28).dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 580.dp)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 92.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        // Coral Pill Header Badge matching Screen 3 "Workout Type"
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = Color.Transparent,
          shadowElevation = 6.dp,
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .background(Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd))),
        ) {
          Text(
            text = strings.reminderFocusPill,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 26.dp, vertical = 9.dp),
          )
        }

        // 3 Square Focus Mode Tiles with Labels BELOW (matching Screen 3 Cardio/Power/Endurance)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          FocusModeTile(
            title = strings.statUpcoming,
            countText = upcomingCount.toString(),
            icon = Icons.Rounded.Schedule,
            highlighted = false,
            modifier = Modifier.weight(1f).testTag("progress_upcoming_tile"),
            onClick = { onSelectFilterAndShowHome(TaskFilter.UPCOMING) },
          )
          FocusModeTile(
            title = strings.speakFabLabel,
            countText = "",
            icon = Icons.Rounded.Mic,
            highlighted = true,
            modifier = Modifier.weight(1f).testTag("progress_speak_tile"),
            onClick = onVoiceCreateClick,
          )
          FocusModeTile(
            title = strings.statCompleted,
            countText = completedCount.toString(),
            icon = Icons.Rounded.TaskAlt,
            highlighted = false,
            modifier = Modifier.weight(1f).testTag("progress_completed_tile"),
            onClick = { onSelectFilterAndShowHome(TaskFilter.COMPLETED) },
          )
        }

        // 7-Day Weekly Activity Bar Chart Card matching Screen 3
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = Color.Transparent,
          shadowElevation = 6.dp,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(22.dp))
              .background(heroBrush)
              .testTag("weekly_activity_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.weeklyActivityTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Text(
                text = "${tasks.size} • ${strings.statCompleted}: $completedCount",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = GoldGlow,
              )
            }

            val maxCount = max(1, weeklyBars.maxOfOrNull { it.count } ?: 1)
            Row(
              modifier = Modifier.fillMaxWidth().height(98.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.Bottom,
            ) {
              weeklyBars.forEach { bar ->
                val ratio =
                  if (bar.count == 0) 0.14f
                  else (0.28f + 0.72f * (bar.count.toFloat() / maxCount.toFloat())).coerceAtMost(1f)
                Column(
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Bottom,
                ) {
                  Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = 8.dp),
                    contentAlignment = Alignment.BottomCenter,
                  ) {
                    Box(
                      modifier =
                        Modifier.width(16.dp)
                          .fillMaxHeight(ratio)
                          .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                          .background(
                            brush =
                              when {
                                bar.isToday ->
                                  Brush.verticalGradient(listOf(CoralAccentStart, CoralAccentEnd))
                                bar.count > 0 ->
                                  Brush.verticalGradient(
                                    listOf(Color.White, Color.White.copy(alpha = 0.92f))
                                  )
                                else ->
                                  Brush.verticalGradient(
                                    listOf(
                                      Color.White.copy(alpha = 0.24f),
                                      Color.White.copy(alpha = 0.18f),
                                    )
                                  )
                              }
                          )
                    )
                  }
                  Text(
                    text = bar.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (bar.isToday) FontWeight.Bold else FontWeight.Medium,
                    color = if (bar.isToday) GoldGlow else Color.White.copy(alpha = 0.85f),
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
}

@Composable
private fun ConcentricProgressRing(
  progress: Float,
  percentText: String,
  completeLabel: String,
) {
  Box(
    modifier = Modifier.size(168.dp),
    contentAlignment = Alignment.Center,
  ) {
    // Outer translucent halo ring
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        color = Color.White.copy(alpha = 0.22f),
        radius = size.minDimension / 2f,
        center = Offset(size.width / 2f, size.height / 2f),
      )
    }

    // Crisp White Inner Circle with Coral progress arc right inside its rim (Screen 3)
    Surface(
      shape = CircleShape,
      color = Color.White,
      shadowElevation = 8.dp,
      modifier = Modifier.size(122.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(9.dp)) {
          val strokeWidth = 6.5.dp.toPx()
          val arcDiameter = size.minDimension - strokeWidth
          val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
          val arcSize = Size(arcDiameter, arcDiameter)

          drawArc(
            color = Color(0xFFF5E9E5),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )

          drawArc(
            brush =
              Brush.sweepGradient(
                listOf(CoralAccentStart, CoralAccentEnd, CoralAccentStart)
              ),
            startAngle = -90f,
            sweepAngle = (360f * progress).coerceAtLeast(if (progress > 0f) 10f else 0f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = percentText,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = CoralAccentStart,
          )
          Text(
            text = completeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = RubyPrimary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun FocusModeTile(
  title: String,
  countText: String,
  icon: ImageVector,
  highlighted: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color =
        if (highlighted) Color.Transparent
        else MaterialTheme.colorScheme.surfaceVariant,
      border =
        if (highlighted) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
      shadowElevation = if (highlighted) 10.dp else 2.dp,
      modifier =
        Modifier.fillMaxWidth()
          .height(78.dp)
          .clip(RoundedCornerShape(18.dp))
          .then(
            if (highlighted) {
              Modifier.background(Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd)))
            } else {
              Modifier
            }
          ),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (highlighted) Color.White else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(28.dp),
        )
      }
    }

    Text(
      text = if (countText.isNotEmpty()) "$title ($countText)" else title,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
      color =
        if (highlighted) MaterialTheme.colorScheme.onBackground
        else MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

private data class WeeklyBarItem(
  val dayLabel: String,
  val count: Int,
  val isToday: Boolean,
)

private fun computeWeeklyBarData(
  tasks: List<TaskEntity>,
  weekOffset: Int,
  language: AppLanguage,
): List<WeeklyBarItem> {
  val locale =
    when (language) {
      AppLanguage.MARATHI -> Locale("mr", "IN")
      AppLanguage.HINDI -> Locale("hi", "IN")
      AppLanguage.ENGLISH -> Locale.ENGLISH
    }
  val dayFormatter = SimpleDateFormat("EEE", locale)

  val todayCal =
    Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
  val todayYear = todayCal.get(Calendar.YEAR)
  val todayDayOfYear = todayCal.get(Calendar.DAY_OF_YEAR)

  val weekStart =
    (todayCal.clone() as Calendar).apply {
      add(Calendar.WEEK_OF_YEAR, weekOffset)
      val dow = get(Calendar.DAY_OF_WEEK)
      val daysFromMonday = (dow - Calendar.MONDAY + 7) % 7
      add(Calendar.DAY_OF_MONTH, -daysFromMonday)
    }

  return (0 until 7).map { offset ->
    val dayCal = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
    val year = dayCal.get(Calendar.YEAR)
    val dayOfYear = dayCal.get(Calendar.DAY_OF_YEAR)
    val count =
      tasks.count { task ->
        val tCal = Calendar.getInstance().apply { timeInMillis = task.triggerAtMillis }
        tCal.get(Calendar.YEAR) == year && tCal.get(Calendar.DAY_OF_YEAR) == dayOfYear
      }
    val isToday = year == todayYear && dayOfYear == todayDayOfYear
    WeeklyBarItem(
      dayLabel = dayFormatter.format(dayCal.time).take(3),
      count = count,
      isToday = isToday,
    )
  }
}
