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
import androidx.compose.material.icons.rounded.NotificationsActive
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
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndDark
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.RubyPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PanchangListFilter {
  ALL,
  AMAVASYA_AND_TITHI,
  FESTIVALS,
}

@Composable
fun HinduPanchangTodayCard(
  info: HinduPanchangInfo,
  morningEnabled: Boolean,
  morningHour: Int,
  morningMinute: Int,
  strings: UiStrings,
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onClickMorningTime: () -> Unit,
  onAddReminderForSpecialDay: ((String, Long) -> Unit)? = null,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val formattedAlertTime =
    remember(morningHour, morningMinute) {
      val cal =
        Calendar.getInstance().apply {
          set(Calendar.HOUR_OF_DAY, morningHour)
          set(Calendar.MINUTE, morningMinute)
        }
      SimpleDateFormat("h:mm a", Locale.getDefault()).format(cal.time)
    }

  val cardBorderColor =
    when {
      info.isAmavasya -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
      info.festivals.isNotEmpty() || info.isPurnima -> AmberAccent.copy(alpha = 0.6f)
      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    }

  val headerBrush =
    Brush.horizontalGradient(
      colors =
        if (isDark) {
          listOf(
            HeroStartDark.copy(alpha = 0.75f),
            HeroMidDark.copy(alpha = 0.55f),
            AmberAccent.copy(alpha = 0.14f),
          )
        } else {
          listOf(
            Color(0xFFFFF4EA),
            Color(0xFFFFEAE2),
            Color(0xFFFEF3C7).copy(alpha = 0.72f),
          )
        }
    )

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.2.dp, cardBorderColor),
    shadowElevation = 3.dp,
    modifier = Modifier.fillMaxWidth().testTag("hindu_panchang_today_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().background(headerBrush).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Brush.linearGradient(listOf(CoralAccentStart, AmberAccent))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector =
                if (info.isAmavasya) Icons.Rounded.DarkMode else Icons.Rounded.WbTwilight,
              contentDescription = strings.panchangTodayTitle,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
          Column {
            val panchangDateLabel =
              remember(info.dateMillis, strings) {
                val locale =
                  when (strings.navToday) {
                    MarathiUiStrings.navToday -> Locale("mr", "IN")
                    HindiUiStrings.navToday -> Locale("hi", "IN")
                    else -> Locale.ENGLISH
                  }
                SimpleDateFormat("d MMMM yyyy", locale).format(Date(info.dateMillis))
              }
            Text(
              text = "${strings.panchangTodayTitle} • $panchangDateLabel",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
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

        IconButton(
          onClick = { onListenPanchang(info) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("listen_panchang_today"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = strings.panchangListenBtn,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Special Day Badges (Amavasya / Purnima / Ekadashi / Sankashti / Festivals) + Morning Alert Chip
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
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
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

        // Morning Alert Time Chip
        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            if (morningEnabled) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          border =
            BorderStroke(
              1.dp,
              if (morningEnabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
              else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            ),
          modifier =
            Modifier.clip(RoundedCornerShape(999.dp))
              .clickable(onClick = onClickMorningTime)
              .testTag("panchang_morning_chip"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = strings.panchangMorningAlertTitle,
              tint =
                if (morningEnabled) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = if (morningEnabled) formattedAlertTime else strings.panchangChangeTimeBtn,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color =
                if (morningEnabled) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        val actionBadge = info.primaryBadge
        if (onAddReminderForSpecialDay != null && actionBadge != null) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp))
                .clickable {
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
                }
                .testTag("add_today_panchang_reminder"),
          ) {
            Text(
              text = strings.panchangAddReminderBtn,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        // Auspicious & Inauspicious Timings Card (Abhijit Muhurat & Rahu Kalam)
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          border = BorderStroke(1.dp, AmberAccent.copy(alpha = 0.35f)),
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
                  tint = AmberAccent,
                  modifier = Modifier.size(15.dp),
                )
              }
              Text(
                text = strings.auspiciousTimingsTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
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
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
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
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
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
}

@Composable
fun UpcomingFestivalsSection(
  language: AppLanguage,
  strings: UiStrings,
  morningHour: Int,
  morningMinute: Int,
  nowMillis: Long = System.currentTimeMillis(),
  onListenPanchang: (HinduPanchangInfo) -> Unit,
  onAddReminderForFestival: (String, Long) -> Unit,
) {
  var selectedFilter by rememberSaveable { mutableStateOf(PanchangListFilter.ALL) }
  val dayAnchor = remember(nowMillis) { startOfDayMillis(nowMillis) }
  val allUpcoming =
    remember(language, dayAnchor) {
      HinduPanchangEngine.upcomingSpecialDays(
        startMillis = nowMillis,
        horizonDays = 120,
        language = language,
      )
    }

  val filteredItems =
    remember(allUpcoming, selectedFilter) {
      when (selectedFilter) {
        PanchangListFilter.ALL -> allUpcoming
        PanchangListFilter.AMAVASYA_AND_TITHI ->
          allUpcoming.filter { it.info.specialType != SpecialTithiType.NONE }
        PanchangListFilter.FESTIVALS -> allUpcoming.filter { it.info.festivals.isNotEmpty() }
      }
    }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = strings.panchangUpcomingTitle,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      PanchangFilterPill(
        label = strings.panchangFilterAll,
        selected = selectedFilter == PanchangListFilter.ALL,
        testTag = "panchang_filter_all",
        onClick = { selectedFilter = PanchangListFilter.ALL },
      )
      PanchangFilterPill(
        label = strings.panchangFilterAmavasyaTithi,
        selected = selectedFilter == PanchangListFilter.AMAVASYA_AND_TITHI,
        testTag = "panchang_filter_amavasya",
        onClick = { selectedFilter = PanchangListFilter.AMAVASYA_AND_TITHI },
      )
      PanchangFilterPill(
        label = strings.panchangFilterFestivals,
        selected = selectedFilter == PanchangListFilter.FESTIVALS,
        testTag = "panchang_filter_festivals",
        onClick = { selectedFilter = PanchangListFilter.FESTIVALS },
      )
    }

    filteredItems.take(12).forEachIndexed { idx, item ->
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

@Composable
private fun PanchangFilterPill(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(999.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer
      else MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (selected) 1.3.dp else 1.dp,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
      ),
    modifier =
      Modifier.clip(RoundedCornerShape(999.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .testTag(testTag),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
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
  val locale =
    when (language) {
      AppLanguage.MARATHI -> Locale("mr", "IN")
      AppLanguage.HINDI -> Locale("hi", "IN")
      AppLanguage.ENGLISH -> Locale.ENGLISH
    }
  val dayNum = remember(item.dateMillis) { SimpleDateFormat("d", Locale.getDefault()).format(Date(item.dateMillis)) }
  val monthShort = remember(item.dateMillis, locale) { SimpleDateFormat("MMM", locale).format(Date(item.dateMillis)) }

  val title =
    if (item.info.festivals.isNotEmpty()) item.info.festivals.joinToString(" • ")
    else item.info.primaryBadge ?: item.info.tithiName

  val daysAwayText =
    when (item.daysAway) {
      0 -> strings.panchangTodayBadge
      1 -> strings.panchangTomorrowBadge
      else -> strings.panchangDaysAwayBadge(item.daysAway)
    }

  val badgeBrush =
    when {
      item.info.isAmavasya -> Brush.linearGradient(listOf(HeroStartLight, RubyPrimary))
      item.info.isPurnima -> Brush.linearGradient(listOf(AmberAccent, CoralAccentStart))
      else -> Brush.linearGradient(listOf(CoralAccentStart, CoralAccentEnd))
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (item.daysAway <= 1) 1.4.dp else 1.dp,
        color =
          if (item.info.isAmavasya) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
      ),
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("upcoming_festival_card_$index"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp)).background(badgeBrush),
        contentAlignment = Alignment.Center,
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
            color = Color.White.copy(alpha = 0.9f),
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
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp))
                .clickable {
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
                }
                .testTag("add_festival_reminder_$index"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddAlarm,
                contentDescription = strings.panchangAddReminderBtn,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = strings.panchangAddReminderBtn,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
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

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brush.linearGradient(listOf(AmberAccent, CoralAccentStart))),
          contentAlignment = Alignment.Center,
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
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onPickTime)
              .minimumInteractiveComponentSize()
              .testTag("panchang_time_picker_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier =
            Modifier.clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onPreviewMorningVoice)
              .minimumInteractiveComponentSize()
              .testTag("panchang_test_voice_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.panchangListenBtn,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = strings.panchangListenBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }
    }
  }
}
