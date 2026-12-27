package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddAlarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.panchang.HinduPanchangEngine
import com.example.panchang.HinduPanchangInfo
import com.example.panchang.SpecialTithiType
import com.example.panchang.UpcomingFestivalItem
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.threeDBevelBorder
import com.example.ui.theme.threeDTopGloss
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PanchangListFilter {
  ALL,
  AMAVASYA_AND_TITHI,
  FESTIVALS,
  FULL_YEAR_FESTIVALS,
}

@Composable
fun HinduPanchangTodayCard(
  info: HinduPanchangInfo,
  language: AppLanguage,
  morningHour: Int,
  morningMinute: Int,
  strings: UiStrings,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onAddReminderForSpecialDay: ((String, Long) -> Unit)? = null,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val accentColor =
    if (info.isAmavasya) MaterialTheme.colorScheme.primary else GoldTertiary

  ThreeDCardSurface(
    shape = RoundedCornerShape(22.dp),
    accentColor = accentColor,
    highlighted = info.festivals.isNotEmpty() || info.isAmavasya || info.isPurnima,
    elevation = 8.dp,
    modifier = Modifier.fillMaxWidth().testTag("hindu_panchang_today_card"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .threeDTopGloss(cornerRadius = 22.dp, topAlpha = 0.22f)
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          ThreeDIconOrb(
            orbSize = 40.dp,
            cornerRadius = 12.dp,
            topColor = if (info.isAmavasya) Azure3DTop else GoldTertiary,
            bottomColor = if (info.isAmavasya) Azure3DDeep else CoralAccentEnd,
            ledgeColor = if (info.isAmavasya) HeroStartLight else CoralLedgeDeep,
          ) {
            Icon(
              imageVector =
                if (info.isAmavasya) Icons.Rounded.DarkMode else Icons.Rounded.WbTwilight,
              contentDescription = strings.panchangTodayTitle,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
          Column {
            val panchangDateLabel =
              remember(info.dateMillis, language) {
                SimpleDateFormat("d MMMM yyyy", language.toLocale()).format(Date(info.dateMillis))
              }
            Text(
              text = "${strings.panchangTodayTitle} • $panchangDateLabel",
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
              .testTag("listen_panchang_today"),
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

      // Special Day Badges (Amavasya / Purnima / Ekadashi / Sankashti / Festivals)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val badges =
          if (info.festivals.isNotEmpty()) info.festivals
          else listOfNotNull(info.primaryBadge)

        if (badges.isNotEmpty()) {
          badges.forEach { badge ->
            val badgeContainer =
              if (info.isAmavasya) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.tertiaryContainer
            val badgeContent =
              if (info.isAmavasya) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onTertiaryContainer

            Surface(
              shape = RoundedCornerShape(999.dp),
              color = badgeContainer,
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
                  tint = badgeContent,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = badge,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = badgeContent,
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

        val actionBadge = info.primaryBadge
        if (onAddReminderForSpecialDay != null && actionBadge != null) {
          ThreeDPushSurface(
            onClick = {
              val targetCal =
                Calendar.getInstance().apply {
                  timeInMillis = info.dateMillis
                  set(Calendar.HOUR_OF_DAY, morningHour)
                  set(Calendar.MINUTE, morningMinute)
                  set(Calendar.SECOND, 0)
                  set(Calendar.MILLISECOND, 0)
                  if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                    timeInMillis = System.currentTimeMillis() + 30 * 60_000L
                  }
                }
              onAddReminderForSpecialDay(actionBadge, targetCal.timeInMillis)
            },
            topColor = Azure3DTop,
            midColor = Azure3DMid,
            deepColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
            elevation = 5.dp,
            ledgeHeight = 2.5.dp,
            modifier = Modifier.testTag("add_today_panchang_reminder"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddAlarm,
                contentDescription = null,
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

      // Auspicious & Inauspicious Timings Card (Abhijit Muhurat & Rahu Kalam)
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.85f else 0.65f),
        border = threeDBevelBorder(isDark = isDark, accentColor = AmberAccent, width = 1.dp),
        modifier = Modifier.fillMaxWidth().testTag("panchang_auspicious_timings_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier =
                Modifier.size(26.dp)
                  .clip(CircleShape)
                  .background(AmberAccent.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(15.dp),
              )
            }
            Text(
              text = strings.auspiciousTimingsTitle,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.tertiary,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Abhijit Muhurat Badge
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f),
              border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.BrightnessHigh,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onTertiaryContainer,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = strings.dailyShubhMuhuratLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            // Rahu Kalam Badge
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.9f),
              border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = strings.dailyRahuKalamLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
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
fun UpcomingFestivalsSection(
  language: AppLanguage,
  strings: UiStrings,
  morningHour: Int,
  morningMinute: Int,
  nowMillis: Long = System.currentTimeMillis(),
  displayedYear: Int? = null,
  displayedMonthZeroBased: Int? = null,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onAddReminderForFestival: (String, Long) -> Unit,
) {
  var selectedFilter by rememberSaveable { mutableStateOf(PanchangListFilter.ALL) }
  val dayAnchor = remember(nowMillis) { startOfDayMillis(nowMillis) }
  val isMonthMode = displayedYear != null && displayedMonthZeroBased != null

  val monthLabel =
    remember(displayedYear, displayedMonthZeroBased, language) {
      if (displayedYear != null && displayedMonthZeroBased != null) {
        val cal =
          Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
          }
        SimpleDateFormat("MMMM yyyy", language.toLocale()).format(cal.time)
      } else {
        ""
      }
    }

  val baseItems =
    remember(language, dayAnchor, displayedYear, displayedMonthZeroBased, selectedFilter) {
      when {
        selectedFilter == PanchangListFilter.FULL_YEAR_FESTIVALS ->
          HinduPanchangEngine.upcomingSpecialDays(
            startMillis = nowMillis,
            horizonDays = 365,
            language = language,
          ).filter { it.info.festivals.isNotEmpty() || it.info.specialType == SpecialTithiType.SHIVRATRI }
        displayedYear != null && displayedMonthZeroBased != null ->
          HinduPanchangEngine.specialDaysForMonth(
            year = displayedYear,
            monthZeroBased = displayedMonthZeroBased,
            todayMillis = nowMillis,
            language = language,
          )
        else ->
          HinduPanchangEngine.upcomingSpecialDays(
            startMillis = nowMillis,
            horizonDays = 120,
            language = language,
          )
      }
    }

  val filteredItems =
    remember(baseItems, selectedFilter) {
      when (selectedFilter) {
        PanchangListFilter.ALL -> baseItems
        PanchangListFilter.AMAVASYA_AND_TITHI ->
          baseItems.filter { it.info.specialType != SpecialTithiType.NONE }
        PanchangListFilter.FESTIVALS -> baseItems.filter { it.info.festivals.isNotEmpty() }
        PanchangListFilter.FULL_YEAR_FESTIVALS -> baseItems
      }
    }

  val sectionHeading =
    if (isMonthMode && selectedFilter != PanchangListFilter.FULL_YEAR_FESTIVALS) {
      strings.calendarMonthFestivalsTitle(monthLabel)
    } else {
      strings.panchangUpcomingTitle
    }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = sectionHeading,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.weight(1f),
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PanchangFilterPill(
        label = if (isMonthMode) strings.calendarFilterMonthAll else strings.panchangFilterAll,
        selected = selectedFilter == PanchangListFilter.ALL,
        testTag = "panchang_filter_all",
        onClick = { selectedFilter = PanchangListFilter.ALL },
      )
      PanchangFilterPill(
        label = strings.panchangFilterFestivals,
        selected = selectedFilter == PanchangListFilter.FESTIVALS,
        testTag = "panchang_filter_festivals",
        onClick = { selectedFilter = PanchangListFilter.FESTIVALS },
      )
      PanchangFilterPill(
        label = strings.panchangFilterAmavasyaTithi,
        selected = selectedFilter == PanchangListFilter.AMAVASYA_AND_TITHI,
        testTag = "panchang_filter_amavasya",
        onClick = { selectedFilter = PanchangListFilter.AMAVASYA_AND_TITHI },
      )
      PanchangFilterPill(
        label = strings.calendarFilterFullYear,
        selected = selectedFilter == PanchangListFilter.FULL_YEAR_FESTIVALS,
        testTag = "panchang_filter_full_year",
        onClick = { selectedFilter = PanchangListFilter.FULL_YEAR_FESTIVALS },
      )
    }

    if (filteredItems.isEmpty()) {
      ThreeDCardSurface(
        shape = RoundedCornerShape(18.dp),
        accentColor = MaterialTheme.colorScheme.primary,
        elevation = 3.dp,
        modifier = Modifier.fillMaxWidth().testTag("calendar_no_festivals_card"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.calendarNoFestivalsInMonth,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          ThreeDSoftPill(
            onClick = { selectedFilter = PanchangListFilter.FULL_YEAR_FESTIVALS },
            selected = false,
            modifier = Modifier.testTag("panchang_empty_full_year_btn"),
          ) {
            Text(
              text = strings.panchangShowFullYearBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            )
          }
        }
      }
    } else {
      filteredItems.forEachIndexed { idx, item ->
        UpcomingFestivalCard(
          item = item,
          language = language,
          strings = strings,
          morningHour = morningHour,
          morningMinute = morningMinute,
          index = idx,
          onListen = { onListenPanchang(item.info) },
          onAddReminder = onAddReminderForFestival,
        )
      }
    }
  }
}

@Composable
private fun PanchangFilterPill(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  ThreeDSoftPill(
    onClick = onClick,
    selected = selected,
    modifier = Modifier.testTag(testTag),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
      color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
    )
  }
}

@Composable
private fun UpcomingFestivalCard(
  item: UpcomingFestivalItem,
  language: AppLanguage,
  strings: UiStrings,
  morningHour: Int,
  morningMinute: Int,
  index: Int,
  onListen: () -> Unit,
  onAddReminder: (String, Long) -> Unit,
) {
  val dayNum = remember(item.dateMillis) { SimpleDateFormat("d", Locale.getDefault()).format(Date(item.dateMillis)) }
  val monthShort =
    remember(item.dateMillis, language) {
      SimpleDateFormat("MMM", language.toLocale()).format(Date(item.dateMillis))
    }

  val title =
    if (item.info.festivals.isNotEmpty()) item.info.festivals.joinToString(" • ")
    else item.info.primaryBadge ?: item.info.tithiName

  val daysAwayText =
    when {
      item.daysAway < 0 -> strings.calendarPastDayBadge(-item.daysAway)
      item.daysAway == 0 -> strings.panchangTodayBadge
      item.daysAway == 1 -> strings.panchangTomorrowBadge
      else -> strings.panchangDaysAwayBadge(item.daysAway)
    }

  val accentColor =
    when {
      item.info.isAmavasya -> MaterialTheme.colorScheme.primary
      item.info.isPurnima -> GoldTertiary
      else -> CoralAccentStart
    }

  ThreeDCardSurface(
    shape = RoundedCornerShape(18.dp),
    accentColor = accentColor,
    highlighted = item.daysAway in 0..1,
    elevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("upcoming_festival_card_$index"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 52.dp,
        cornerRadius = 15.dp,
        topColor =
          when {
            item.info.isAmavasya -> Azure3DTop
            item.info.isPurnima -> GoldTertiary
            else -> CoralAccentStart
          },
        bottomColor =
          when {
            item.info.isAmavasya -> Azure3DDeep
            item.info.isPurnima -> CoralAccentStart
            else -> CoralAccentEnd
          },
        ledgeColor =
          when {
            item.info.isAmavasya -> HeroStartLight
            else -> CoralLedgeDeep
          },
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = dayNum,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
          Text(
            text = monthShort,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 1,
          )
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${item.info.vaarName} • ${item.info.masaName} ${item.info.pakshaName} ${item.info.tithiName}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(top = 2.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer,
          ) {
            Text(
              text = daysAwayText,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }

          ThreeDPushSurface(
            onClick = {
              val targetCal =
                Calendar.getInstance().apply {
                  timeInMillis = item.dateMillis
                  set(Calendar.HOUR_OF_DAY, morningHour)
                  set(Calendar.MINUTE, morningMinute)
                  set(Calendar.SECOND, 0)
                  set(Calendar.MILLISECOND, 0)
                  if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                    timeInMillis = System.currentTimeMillis() + 30 * 60_000L
                  }
                }
              onAddReminder(title, targetCal.timeInMillis)
            },
            topColor = Azure3DTop,
            midColor = Azure3DMid,
            deepColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
            elevation = 4.dp,
            ledgeHeight = 2.dp,
            modifier = Modifier.testTag("add_festival_reminder_$index"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddAlarm,
                contentDescription = strings.panchangAddReminderBtn,
                tint = Color.White,
                modifier = Modifier.size(13.dp),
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

      IconButton(
        onClick = onListen,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("listen_festival_$index"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = strings.panchangListenBtn,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun MorningPanchangSettingsCard(
  enabled: Boolean,
  hour: Int,
  minute: Int,
  strings: UiStrings,
  onToggleEnabled: (Boolean) -> Unit,
  onPickTime: () -> Unit,
  onPreviewMorningVoice: () -> Unit,
) {
  val formattedTime =
    remember(hour, minute) {
      val cal =
        Calendar.getInstance().apply {
          set(Calendar.HOUR_OF_DAY, hour)
          set(Calendar.MINUTE, minute)
        }
      SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    }

  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = GoldTertiary,
    highlighted = enabled,
    elevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("morning_panchang_settings_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ThreeDIconOrb(
          orbSize = 42.dp,
          cornerRadius = 13.dp,
          topColor = GoldTertiary,
          bottomColor = CoralAccentStart,
          ledgeColor = CoralLedgeDeep,
        ) {
          Icon(
            imageVector = Icons.Rounded.WbTwilight,
            contentDescription = strings.panchangMorningAlertTitle,
            tint = Color.White,
            modifier = Modifier.size(21.dp),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.panchangMorningAlertTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = strings.panchangMorningAlertDesc(formattedTime),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Switch(
          checked = enabled,
          onCheckedChange = onToggleEnabled,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = MaterialTheme.colorScheme.primary,
            ),
          modifier = Modifier.testTag("morning_panchang_switch"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ThreeDSoftPill(
          onClick = onPickTime,
          selected = false,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          modifier = Modifier.weight(1f).testTag("panchang_time_picker_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
              text = "${strings.panchangChangeTimeBtn}: $formattedTime",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        ThreeDPushSurface(
          onClick = onPreviewMorningVoice,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          topColor = Azure3DTop,
          midColor = Azure3DMid,
          deepColor = Azure3DDeep,
          ledgeColor = HeroStartLight,
          elevation = 5.dp,
          ledgeHeight = 2.5.dp,
          modifier = Modifier.testTag("panchang_test_voice_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.panchangListenBtn,
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.panchangListenBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}
