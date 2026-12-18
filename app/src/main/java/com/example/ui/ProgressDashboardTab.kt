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
import androidx.compose.material.icons.rounded.AutoAwesome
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
import com.example.ui.theme.BrandGradientHighlightCard
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.DarkAlertBadge
import com.example.ui.theme.Emerald3DMid
import com.example.ui.theme.EmeraldDarkText
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDPrimaryCta
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.rememberBrandGradientBrush
import java.text.SimpleDateFormat
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt

private val RingGradientBrush =
  Brush.sweepGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight, HeroStartLight))
private val TodayBarBrush =
  Brush.verticalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight))
private val ActiveBarBrush =
  Brush.verticalGradient(listOf(HeroStartLight.copy(alpha = 0.72f), HeroMidLight.copy(alpha = 0.72f)))

@Composable
fun ProgressDashboardTab(
  uiState: TaskUiState,
  strings: UiStrings,
  onSelectFilterAndShowHome: (TaskFilter) -> Unit,
  onVoiceCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    TimelineProgressSection(
      uiState = uiState,
      strings = strings,
      onUpcomingClick = { onSelectFilterAndShowHome(TaskFilter.UPCOMING) },
      onCompletedClick = { onSelectFilterAndShowHome(TaskFilter.COMPLETED) },
      onVoiceCreateClick = onVoiceCreateClick,
      modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 140.dp),
    )
  }
}

@Composable
fun TimelineProgressSection(
  uiState: TaskUiState,
  strings: UiStrings,
  onUpcomingClick: () -> Unit,
  onCompletedClick: () -> Unit,
  onVoiceCreateClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  var weekOffset by remember { mutableIntStateOf(0) }

  val tasks = uiState.tasks
  val (completedCount, upcomingCount) =
    remember(tasks) {
      var done = 0
      for (t in tasks) {
        if (t.isCompleted) done++
      }
      done to (tasks.size - done)
    }
  val completionRatio =
    if (tasks.isEmpty()) 0f else (completedCount.toFloat() / tasks.size.toFloat()).coerceIn(0f, 1f)
  val animatedRatio by
    animateFloatAsState(
      targetValue = completionRatio,
      animationSpec = tween(durationMillis = 700),
      label = "ProgressRingAnimation",
    )
  val percentText = "${(completionRatio * 100f).roundToInt()}%"

  val weeklySummary =
    remember(tasks, weekOffset, uiState.syncSettings.language) {
      computeWeeklySummary(
        tasks = tasks,
        weekOffset = weekOffset,
        language = uiState.syncSettings.language,
      )
    }
  val weeklyBars = weeklySummary.bars

  Column(
    modifier =
      modifier
        .widthIn(max = 580.dp)
        .fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
      // Centered Circular Progress Ring with overlapping bottom-center % badge pill
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        ProfileProgressAvatarRing(
          progress = animatedRatio,
          percentText = percentText,
          completeLabel = strings.completeLabel,
        )
      }

      // Centered Name / Title & White Outlined Focus Pill ("Profile Preview" style)
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = strings.currentProgressTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
          )
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = strings.timelineTabDesc,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Text(
            text = strings.reminderFocusPill,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp),
          )
        }
      }

      // 2-Column Side-by-Side Warm Cream Feature Tiles (matching "Love Letter" & "Sneak Peek")
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        CreamMetricTile(
          title = strings.statUpcoming,
          countValue = upcomingCount,
          icon = Icons.Rounded.Schedule,
          accentColor = MaterialTheme.colorScheme.secondary,
          actionLabel = strings.navMore,
          modifier = Modifier.weight(1f).testTag("progress_upcoming_tile"),
          onClick = onUpcomingClick,
        )
        CreamMetricTile(
          title = strings.statCompleted,
          countValue = completedCount,
          icon = Icons.Rounded.TaskAlt,
          accentColor = if (isDark) EmeraldDarkText else Emerald3DMid,
          actionLabel = strings.navMore,
          modifier = Modifier.weight(1f).testTag("progress_completed_tile"),
          onClick = onCompletedClick,
        )
      }

      // Full-Width Capsule Sunset Coral Speak & Add CTA contrasting with Indigo-Teal ring
      ThreeDPrimaryCta(
        onClick = onVoiceCreateClick,
        topColor = CoralAccentStart,
        midColor = CoralSecondary,
        deepColor = CoralAccentEnd,
        cornerRadius = 999.dp,
        modifier = Modifier.testTag("progress_speak_tile"),
      ) {
        Row(
          modifier = Modifier.padding(vertical = 14.dp, horizontal = 20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = strings.speakFabLabel,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = strings.speakFabLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }

      // Signature Gradient-Bordered Weekly Activity Card with Solid Bottom Gradient Footer
      // (matching "Lovinn Plus Active" card in the reference image)
      BrandGradientHighlightCard(
        modifier = Modifier.fillMaxWidth().testTag("weekly_activity_card"),
        bottomFooter = {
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
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = Color.White.copy(alpha = 0.94f),
            )
          }
        },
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
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(19.dp),
                )
                Text(
                  text = strings.weeklyActivityTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = weeklySummary.rangeLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (weekOffset != 0) {
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { weekOffset = 0 }
                        .testTag("progress_reset_week"),
                  ) {
                    Text(
                      text = strings.currentWeekLabel,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                }
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              IconButton(
                onClick = { weekOffset -= 1 },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("progress_prev_week"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                  contentDescription = "Previous week",
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(20.dp),
                )
              }
              Surface(
                shape = CircleShape,
                color = if (isDark) HeroMidLight else DarkAlertBadge,
              ) {
                Text(
                  text = "${weeklySummary.weekTotalTasks}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
              }
              IconButton(
                onClick = { weekOffset += 1 },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("progress_next_week"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = "Next week",
                  tint = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }

          val maxCount = max(1, weeklyBars.maxOfOrNull { it.count } ?: 1)
          Row(
            modifier = Modifier.fillMaxWidth().height(114.dp),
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
                if (bar.count > 0) {
                  Text(
                    text = bar.count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (bar.isToday) MaterialTheme.colorScheme.secondary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
                Box(
                  modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 2.dp, bottom = 6.dp),
                  contentAlignment = Alignment.BottomCenter,
                ) {
                  val barShape =
                    RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                  Box(
                    modifier =
                      Modifier.width(18.dp)
                        .fillMaxHeight(ratio)
                        .clip(barShape)
                        .background(
                          brush =
                            when {
                              bar.isToday -> TodayBarBrush
                              bar.count > 0 -> ActiveBarBrush
                              else ->
                                Brush.verticalGradient(
                                  listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.surfaceVariant,
                                  )
                                )
                            }
                        )
                  )
                }
                Text(
                  text = bar.dayLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = if (bar.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                  color =
                    if (bar.isToday) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }
}

@Composable
private fun ProfileProgressAvatarRing(
  progress: Float,
  percentText: String,
  completeLabel: String,
) {
  val brandBrush = rememberBrandGradientBrush()
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  Box(
    modifier = Modifier.size(134.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier.size(120.dp),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 5.5.dp.toPx()
        val arcDiameter = size.minDimension - strokeWidth
        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
        val arcSize = Size(arcDiameter, arcDiameter)

        drawArc(
          color = trackColor,
          startAngle = -90f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
        drawArc(
          brush = RingGradientBrush,
          startAngle = -90f,
          sweepAngle = (360f * progress).coerceAtLeast(if (progress > 0f) 14f else 0f),
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
      }

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier.size(100.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = percentText,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = completeLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
          )
        }
      }
    }

    // Bottom overlapping Coral-to-Magenta capsule badge (matches "100%" on Leo's ring)
    Box(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .clip(RoundedCornerShape(999.dp))
          .background(brandBrush)
          .padding(horizontal = 14.dp, vertical = 3.dp),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = percentText,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
      )
    }
  }
}

@Composable
private fun CreamMetricTile(
  title: String,
  countValue: Int,
  icon: ImageVector,
  accentColor: Color,
  actionLabel: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  WarmCreamCard(
    shape = RoundedCornerShape(18.dp),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(22.dp),
      )
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "$countValue",
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
          color = accentColor,
        )
      }
      // Crisp white inner pill button matching "More" inside Love Letter / Sneak Peek tiles
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.padding(vertical = 8.dp),
        )
      }
    }
  }
}

private data class WeeklyBarItem(
  val dayLabel: String,
  val count: Int,
  val isToday: Boolean,
)

private data class WeeklyActivitySummary(
  val bars: List<WeeklyBarItem>,
  val rangeLabel: String,
  val weekTotalTasks: Int,
)

private fun computeWeeklySummary(
  tasks: List<TaskEntity>,
  weekOffset: Int,
  language: AppLanguage,
): WeeklyActivitySummary {
  val locale = language.toLocale()
  val dayFormatter = SimpleDateFormat("EEE", locale)
  val rangeFormatter = SimpleDateFormat("dd MMM", locale)

  val cal =
    Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
  val todayStartMillis = cal.timeInMillis

  cal.add(Calendar.WEEK_OF_YEAR, weekOffset)
  val daysFromMonday = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
  cal.add(Calendar.DAY_OF_MONTH, -daysFromMonday)

  val dayStarts = LongArray(8)
  val dayLabels = Array(7) { "" }
  val isTodayFlags = BooleanArray(7)
  for (i in 0 until 7) {
    val startMs = cal.timeInMillis
    dayStarts[i] = startMs
    dayLabels[i] = dayFormatter.format(cal.time).take(3)
    isTodayFlags[i] = startMs == todayStartMillis
    cal.add(Calendar.DAY_OF_MONTH, 1)
  }
  dayStarts[7] = cal.timeInMillis

  val counts = IntArray(7)
  val weekEndMillis = dayStarts[7]
  val weekStartMillis = dayStarts[0]
  for (task in tasks) {
    val trigger = task.triggerAtMillis
    if (trigger < weekStartMillis || trigger >= weekEndMillis) continue
    for (i in 0 until 7) {
      if (trigger >= dayStarts[i] && trigger < dayStarts[i + 1]) {
        counts[i]++
        break
      }
    }
  }

  val rangeText =
    "${rangeFormatter.format(dayStarts[0])} – ${rangeFormatter.format(dayStarts[6])}"

  return WeeklyActivitySummary(
    bars =
      List(7) { i ->
        WeeklyBarItem(
          dayLabel = dayLabels[i],
          count = counts[i],
          isToday = isTodayFlags[i],
        )
      },
    rangeLabel = rangeText,
    weekTotalTasks = counts.sum(),
  )
}
