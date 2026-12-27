package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.TaskEntity
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.HinduPanchangInfo
import com.example.panchang.SpecialTithiType
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.Emerald3DTop
import com.example.ui.theme.EmeraldDarkText
import com.example.ui.theme.GoldDarkTertiary
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.threeDTopGloss
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class MonthGridCell(
  val dayNumber: Int,
  val dayKey: Long,
  val isToday: Boolean,
  val isSunday: Boolean,
  val hasTasks: Boolean,
  val panchang: HinduPanchangInfo,
)

@Composable
fun FullMonthCalendarCard(
  displayedYear: Int,
  displayedMonthZeroBased: Int,
  tasks: List<TaskEntity>,
  selectedDayKey: Long?,
  language: AppLanguage,
  strings: UiStrings,
  nowMillis: Long,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToToday: () -> Unit,
  onSelectDay: (Long?) -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val todayStart = remember(nowMillis) { startOfDayMillis(nowMillis) }
  val (todayYear, todayMonth) =
    remember(todayStart) {
      Calendar.getInstance().run {
        timeInMillis = todayStart
        get(Calendar.YEAR) to get(Calendar.MONTH)
      }
    }
  val isCurrentMonth = displayedYear == todayYear && displayedMonthZeroBased == todayMonth

  val taskDayKeys =
    remember(tasks) {
      val cal = Calendar.getInstance()
      HashSet<Long>(tasks.size).apply {
        for (task in tasks) {
          cal.timeInMillis = task.triggerAtMillis
          cal.set(Calendar.HOUR_OF_DAY, 0)
          cal.set(Calendar.MINUTE, 0)
          cal.set(Calendar.SECOND, 0)
          cal.set(Calendar.MILLISECOND, 0)
          add(cal.timeInMillis)
        }
      }
    }

  val monthDaysPanchang =
    remember(displayedYear, displayedMonthZeroBased, language) {
      HinduPanchangEngine.monthDaysInfo(displayedYear, displayedMonthZeroBased, language)
    }

  val firstWeekdayOffset =
    remember(displayedYear, displayedMonthZeroBased) {
      Calendar.getInstance()
        .apply {
          set(Calendar.YEAR, displayedYear)
          set(Calendar.MONTH, displayedMonthZeroBased)
          set(Calendar.DAY_OF_MONTH, 1)
        }
        .get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
    }

  val cells =
    remember(monthDaysPanchang, taskDayKeys, todayStart) {
      monthDaysPanchang.mapIndexed { idx, info ->
        val dayKey = startOfDayMillis(info.dateMillis)
        MonthGridCell(
          dayNumber = idx + 1,
          dayKey = dayKey,
          isToday = dayKey == todayStart,
          isSunday = info.dayOfWeekIndex == Calendar.SUNDAY,
          hasTasks = taskDayKeys.contains(dayKey),
          panchang = info,
        )
      }
    }

  val monthTitle =
    remember(displayedYear, displayedMonthZeroBased, language) {
      val cal =
        Calendar.getInstance().apply {
          set(Calendar.YEAR, displayedYear)
          set(Calendar.MONTH, displayedMonthZeroBased)
          set(Calendar.DAY_OF_MONTH, 1)
        }
      SimpleDateFormat("MMMM yyyy", language.toLocale()).format(cal.time)
    }

  val masaSubtitle =
    remember(monthDaysPanchang) {
      monthDaysPanchang.map { it.masaName }.distinct().joinToString(" • ")
    }

  val weekdayLabels =
    remember(language) {
      val locale = language.toLocale()
      val fmt = SimpleDateFormat("EEE", locale)
      val cal = Calendar.getInstance()
      (Calendar.SUNDAY..Calendar.SATURDAY).map { dow ->
        cal.set(Calendar.DAY_OF_WEEK, dow)
        fmt.format(cal.time).replace(".", "").take(3)
      }
    }

  val selectedBrush =
    remember { Brush.verticalGradient(listOf(HeroStartLight, HeroMidLight, HeroEndLight)) }

  ThreeDCardSurface(
    shape = RoundedCornerShape(22.dp),
    accentColor = MaterialTheme.colorScheme.primary,
    highlighted = true,
    elevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("full_month_calendar_card"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .threeDTopGloss(cornerRadius = 22.dp, topAlpha = 0.18f)
          .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Month Header & Navigation
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = onPrevMonth,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("prev_month_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = strings.calendarPrevMonthDesc,
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = monthTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (masaSubtitle.isNotBlank()) {
            Text(
              text = masaSubtitle,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.tertiary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (!isCurrentMonth || selectedDayKey != null) {
            ThreeDSoftPill(
              onClick = onJumpToToday,
              selected = false,
              modifier = Modifier.testTag("calendar_today_btn"),
            ) {
              Text(
                text = strings.calendarTodayBtn,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
          IconButton(
            onClick = onNextMonth,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("next_month_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = strings.calendarNextMonthDesc,
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // 7-Column Weekday Headers
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        weekdayLabels.forEachIndexed { idx, label ->
          Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color =
              if (idx == 0) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Full Month Grid (Week rows of 7 columns)
      val totalSlots = firstWeekdayOffset + cells.size
      val weekCount = (totalSlots + 6) / 7
      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        for (week in 0 until weekCount) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            for (dow in 0 until 7) {
              val slotIndex = week * 7 + dow
              val cellIndex = slotIndex - firstWeekdayOffset
              if (cellIndex !in cells.indices) {
                Spacer(modifier = Modifier.weight(1f))
              } else {
                val cell = cells[cellIndex]
                val isSelected = selectedDayKey == cell.dayKey
                val hasFestival = cell.panchang.festivals.isNotEmpty()
                val hasSpecialTithi = cell.panchang.specialType != SpecialTithiType.NONE
                val cellShape = RoundedCornerShape(12.dp)

                val containerModifier =
                  when {
                    isSelected ->
                      Modifier.shadow(
                        elevation = 4.dp,
                        shape = cellShape,
                        ambientColor = HeroEndLight.copy(alpha = 0.28f),
                        spotColor = HeroStartLight.copy(alpha = 0.34f),
                      )
                        .clip(cellShape)
                        .background(selectedBrush)
                    hasFestival ->
                      Modifier.clip(cellShape)
                        .background(
                          MaterialTheme.colorScheme.tertiaryContainer.copy(
                            alpha = if (isDark) 0.72f else 0.72f
                          )
                        )
                        .border(
                          BorderStroke(
                            if (cell.isToday) 1.6.dp else 1.dp,
                            if (cell.isToday) MaterialTheme.colorScheme.primary
                            else (if (isDark) GoldDarkTertiary else AmberAccent).copy(alpha = 0.65f),
                          ),
                          cellShape,
                        )
                    cell.isToday ->
                      Modifier.clip(cellShape)
                        .background(
                          MaterialTheme.colorScheme.primaryContainer.copy(
                            alpha = if (isDark) 0.72f else 0.85f
                          )
                        )
                        .border(BorderStroke(1.6.dp, MaterialTheme.colorScheme.primary), cellShape)
                    hasSpecialTithi ->
                      Modifier.clip(cellShape)
                        .background(
                          MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = if (isDark) 0.88f else 0.78f
                          )
                        )
                        .border(
                          BorderStroke(
                            0.9.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.85f else 0.55f),
                          ),
                          cellShape,
                        )
                    else ->
                      Modifier.clip(cellShape)
                        .background(
                          MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = if (isDark) 0.62f else 0.42f
                          )
                        )
                        .then(
                          if (isDark) {
                            Modifier.border(
                              BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                              cellShape,
                            )
                          } else {
                            Modifier
                          }
                        )
                  }

                val dayTextColor =
                  when {
                    isSelected -> Color.White
                    cell.isToday -> MaterialTheme.colorScheme.primary
                    hasFestival -> MaterialTheme.colorScheme.onTertiaryContainer
                    cell.isSunday -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.onSurface
                  }

                Box(
                  modifier =
                    Modifier.weight(1f)
                      .minimumInteractiveComponentSize()
                      .heightIn(min = 52.dp)
                      .then(containerModifier)
                      .clickable {
                        onSelectDay(if (selectedDayKey == cell.dayKey) null else cell.dayKey)
                      }
                      .padding(horizontal = 2.dp, vertical = 4.dp)
                      .testTag("month_day_${cell.dayNumber}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Text(
                      text = cell.dayNumber.toString(),
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight =
                        if (isSelected || cell.isToday || hasFestival) FontWeight.ExtraBold
                        else FontWeight.SemiBold,
                      color = dayTextColor,
                      maxLines = 1,
                    )

                    val microBadge = cell.panchang.primaryBadge
                    if (microBadge != null) {
                      Text(
                        text = microBadge,
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color =
                          when {
                            isSelected -> Color.White.copy(alpha = 0.95f)
                            hasFestival -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                          },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                      )
                    } else {
                      Spacer(modifier = Modifier.size(9.dp))
                    }

                    Row(
                      horizontalArrangement = Arrangement.spacedBy(2.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      if (hasFestival) {
                        Box(
                          modifier =
                            Modifier.size(4.5.dp)
                              .clip(CircleShape)
                              .background(
                                when {
                                  isSelected -> Color.White
                                  isDark -> GoldDarkTertiary
                                  else -> AmberAccent
                                }
                              )
                        )
                      }
                      if (hasSpecialTithi) {
                        Box(
                          modifier =
                            Modifier.size(4.5.dp)
                              .clip(CircleShape)
                              .background(
                                if (isSelected) Color.White.copy(alpha = 0.9f)
                                else MaterialTheme.colorScheme.primary
                              )
                        )
                      }
                      if (cell.hasTasks) {
                        Box(
                          modifier =
                            Modifier.size(4.5.dp)
                              .clip(CircleShape)
                              .background(
                                when {
                                  isSelected -> Color.White
                                  isDark -> EmeraldDarkText
                                  else -> Emerald3DTop
                                }
                              )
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

      // Compact Dot Legend
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CalendarLegendDot(
          color = if (isDark) GoldDarkTertiary else AmberAccent,
          label = strings.panchangFilterFestivals,
        )
        CalendarLegendDot(
          color = MaterialTheme.colorScheme.primary,
          label = strings.panchangFilterAmavasyaTithi,
        )
        CalendarLegendDot(
          color = if (isDark) EmeraldDarkText else Emerald3DTop,
          label = strings.reminderFocusPill,
        )
      }
    }
  }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun SelectedDayPanchangCard(
  dayMillis: Long,
  language: AppLanguage,
  morningHour: Int,
  morningMinute: Int,
  strings: UiStrings,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onAddReminderForSpecialDay: (String, Long) -> Unit,
) {
  val info = remember(dayMillis, language) { HinduPanchangEngine.forMillis(dayMillis, language) }
  val dateLabel =
    remember(dayMillis, language) {
      SimpleDateFormat("d MMMM yyyy", language.toLocale()).format(Date(dayMillis))
    }
  val accentColor =
    if (info.isAmavasya) MaterialTheme.colorScheme.primary
    else if (info.festivals.isNotEmpty()) GoldTertiary
    else CoralAccentStart

  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = accentColor,
    highlighted = info.isSpecialDay,
    elevation = 5.dp,
    modifier = Modifier.fillMaxWidth().testTag("selected_day_panchang_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ThreeDIconOrb(
            orbSize = 38.dp,
            cornerRadius = 12.dp,
            topColor = if (info.isAmavasya) Azure3DTop else GoldTertiary,
            bottomColor = if (info.isAmavasya) Azure3DDeep else CoralAccentEnd,
            ledgeColor = if (info.isAmavasya) HeroStartLight else CoralLedgeDeep,
          ) {
            Icon(
              imageVector =
                if (info.isAmavasya) Icons.Rounded.DarkMode else Icons.Rounded.WbTwilight,
              contentDescription = dateLabel,
              tint = Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
          Column {
            Text(
              text = dateLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.tertiary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${info.vaarName} • ${info.masaName} ${info.pakshaName} ${info.tithiName}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            if (info.nakshatraName.isNotBlank() && info.chandraRashiName.isNotBlank()) {
              Text(
                text =
                  "${strings.rashiNakshatraPrefix}: ${info.nakshatraName} • ${strings.rashiChandraPrefix}: ${info.chandraRashiName}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable { onListenPanchang(info) }
              .testTag("listen_selected_day_panchang"),
        ) {
          ThreeDIconOrb(
            orbSize = 36.dp,
            cornerRadius = 999.dp,
            topColor = Azure3DTop,
            bottomColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.panchangListenBtn,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      val badges =
        remember(info) {
          buildList {
            addAll(info.festivals)
            val special = info.primaryBadge
            if (special != null && special !in this) add(special)
          }
        }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (badges.isNotEmpty()) {
          badges.forEach { badge ->
            Surface(
              shape = RoundedCornerShape(999.dp),
              color =
                if (info.isAmavasya) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.tertiaryContainer,
              border =
                BorderStroke(
                  1.dp,
                  if (info.isAmavasya) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                  else AmberAccent.copy(alpha = 0.55f),
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector =
                    if (info.isAmavasya) Icons.Rounded.DarkMode else Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint =
                    if (info.isAmavasya) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onTertiaryContainer,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = badge,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color =
                    if (info.isAmavasya) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }
            }
          }
        } else {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.BrightnessHigh,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = strings.panchangNoSpecialToday,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        val reminderTitle = info.primaryBadge ?: "${info.masaName} ${info.tithiName}"
        ThreeDPushSurface(
          onClick = {
            val targetCal =
              Calendar.getInstance().apply {
                timeInMillis = dayMillis
                set(Calendar.HOUR_OF_DAY, morningHour)
                set(Calendar.MINUTE, morningMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                  timeInMillis = System.currentTimeMillis() + 30 * 60_000L
                }
              }
            onAddReminderForSpecialDay(reminderTitle, targetCal.timeInMillis)
          },
          topColor = Azure3DTop,
          midColor = Azure3DMid,
          deepColor = Azure3DDeep,
          ledgeColor = HeroStartLight,
          elevation = 4.dp,
          ledgeHeight = 2.dp,
          modifier = Modifier.testTag("add_selected_day_reminder"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddAlarm,
              contentDescription = strings.panchangAddReminderBtn,
              tint = Color.White,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = strings.panchangAddReminderBtn,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}
