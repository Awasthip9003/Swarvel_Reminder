package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.panchang.ChandrabalaLevel
import com.example.panchang.DailyRashiBhavishya
import com.example.panchang.RashiBhavishyaEngine
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroMidDark
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartDark
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.RubyPrimary

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DailyRashiBhavishyaCard(
  dateMillis: Long,
  selectedRashiIndex: Int,
  language: AppLanguage,
  strings: UiStrings,
  onSelectRashi: (Int) -> Unit,
  onListenRashi: (DailyRashiBhavishya) -> Unit,
) {
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  var showAllRashisSheet by remember { mutableStateOf(false) }
  val locale =
    remember(language) {
      when (language) {
        AppLanguage.MARATHI -> Locale.forLanguageTag("mr-IN")
        AppLanguage.HINDI -> Locale.forLanguageTag("hi-IN")
        AppLanguage.ENGLISH -> Locale.ENGLISH
      }
    }
  val dayAnchor = remember(dateMillis) { startOfDayMillis(dateMillis) }

  val allRashis = remember(language) { RashiBhavishyaEngine.getAllRashis(language) }
  val forecast =
    remember(dayAnchor, selectedRashiIndex, language) {
      RashiBhavishyaEngine.forecastFor(dayAnchor, selectedRashiIndex, language)
    }
  val dailyDateLabel =
    remember(forecast.panchangInfo.dateMillis, locale) {
      SimpleDateFormat("d MMM", locale).format(Date(forecast.panchangInfo.dateMillis))
    }

  val cardBgBrush =
    Brush.verticalGradient(
      colors =
        if (isDark) {
          listOf(
            HeroStartDark.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.surface,
          )
        } else {
          listOf(
            Color(0xFFFFF6EE),
            Color(0xFFFFFFFF),
          )
        }
    )

  val badgeColors =
    when (forecast.chandrabala) {
      ChandrabalaLevel.UTTAM ->
        Triple(
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
          AmberAccent,
        )
      ChandrabalaLevel.MADHYAM ->
        Triple(
          MaterialTheme.colorScheme.secondaryContainer,
          MaterialTheme.colorScheme.onSecondaryContainer,
          CoralAccentStart,
        )
      ChandrabalaLevel.SAVADHAN ->
        Triple(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
          RubyPrimary,
        )
    }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.1.dp, AmberAccent.copy(alpha = 0.48f)),
    shadowElevation = 3.dp,
    modifier = Modifier.fillMaxWidth().testTag("daily_rashi_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().background(cardBgBrush).padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header row with title, Panchang Chandra/Nakshatra subtitle & Listen icon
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
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                  Brush.linearGradient(
                    if (isDark) listOf(HeroMidDark, CoralAccentStart)
                    else listOf(RubyPrimary, AmberAccent)
                  )
                ),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = forecast.rashi.symbol,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = strings.rashiSectionTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                border = BorderStroke(0.8.dp, AmberAccent.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("rashi_daily_updated_badge"),
              ) {
                Text(
                  text = strings.rashiDailyUpdatedLabel(dailyDateLabel),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onTertiaryContainer,
                  maxLines = 1,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text =
                "${forecast.panchangInfo.vaarName} • ${forecast.panchangInfo.tithiName} • " +
                  "${strings.rashiChandraPrefix}: ${forecast.panchangInfo.chandraRashiName} • " +
                  "${strings.rashiNakshatraPrefix}: ${forecast.panchangInfo.nakshatraName}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        IconButton(
          onClick = { onListenRashi(forecast) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("listen_rashi_today"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = strings.rashiListenDesc,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // 12 Rashi Selector Strip
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        allRashis.forEach { rashi ->
          val selected = rashi.index == forecast.rashi.index
          val pillBrush =
            Brush.linearGradient(
              if (isDark) listOf(HeroMidDark, CoralAccentEnd)
              else listOf(HeroStartLight, HeroMidLight)
            )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color =
              if (selected) Color.Transparent
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            border =
              if (selected) null
              else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp))
                .then(if (selected) Modifier.background(pillBrush) else Modifier)
                .clickable { onSelectRashi(rashi.index) }
                .minimumInteractiveComponentSize()
                .testTag("rashi_pill_${rashi.index}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = rashi.symbol,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) GoldGlow else MaterialTheme.colorScheme.primary,
              )
              Text(
                text = rashi.shortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Selected Rashi Forecast Details
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${forecast.rashi.symbol} ${forecast.rashi.name} (${forecast.rashi.lettersHint})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            Surface(
              shape = RoundedCornerShape(999.dp),
              color = badgeColors.first,
              border = BorderStroke(1.dp, badgeColors.third.copy(alpha = 0.45f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Star,
                  contentDescription = null,
                  tint = badgeColors.third,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "${forecast.chandrabalaLabel} (${forecast.ratingOutOf5}/5)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = badgeColors.second,
                )
              }
            }
          }

          Text(
            text = forecast.headline,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WorkOutline,
              contentDescription = strings.rashiCareerLabel,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp).padding(top = 2.dp),
            )
            Text(
              text = "${strings.rashiCareerLabel}: ${forecast.careerInsight}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.FavoriteBorder,
              contentDescription = strings.rashiHealthLabel,
              tint = CoralAccentStart,
              modifier = Modifier.size(15.dp).padding(top = 2.dp),
            )
            Text(
              text = "${strings.rashiHealthLabel}: ${forecast.healthInsight}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          // Lucky Number, Lucky Color & Remedy pills
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
              Text(
                text = "${strings.rashiLuckyNumberLabel}: ${forecast.luckyNumber}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
              )
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Palette,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(12.dp),
                )
                Text(
                  text = "${strings.rashiLuckyColorLabel}: ${forecast.luckyColor}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = strings.rashiRemedyLabel,
                tint = AmberAccent,
                modifier = Modifier.size(14.dp).padding(top = 2.dp),
              )
              Text(
                text = "${strings.rashiRemedyLabel}: ${forecast.remedy}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            TextButton(
              onClick = { showAllRashisSheet = true },
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
              modifier = Modifier.testTag("view_all_rashis_button"),
            ) {
              Text(
                text = strings.rashiViewAllBtn,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }

  if (showAllRashisSheet) {
    AllRashisBottomSheet(
      dateMillis = dateMillis,
      selectedRashiIndex = selectedRashiIndex,
      language = language,
      strings = strings,
      onSelectRashi = { chosen ->
        onSelectRashi(chosen)
        showAllRashisSheet = false
      },
      onListenRashi = onListenRashi,
      onDismiss = { showAllRashisSheet = false },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllRashisBottomSheet(
  dateMillis: Long,
  selectedRashiIndex: Int,
  language: AppLanguage,
  strings: UiStrings,
  onSelectRashi: (Int) -> Unit,
  onListenRashi: (DailyRashiBhavishya) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val locale =
    remember(language) {
      when (language) {
        AppLanguage.MARATHI -> Locale.forLanguageTag("mr-IN")
        AppLanguage.HINDI -> Locale.forLanguageTag("hi-IN")
        AppLanguage.ENGLISH -> Locale.ENGLISH
      }
    }
  val dayAnchor = remember(dateMillis) { startOfDayMillis(dateMillis) }
  val allForecasts =
    remember(dayAnchor, language) {
      RashiBhavishyaEngine.allForecastsForDate(dayAnchor, language)
    }
  val firstInfo = allForecasts.firstOrNull()?.panchangInfo
  val dailyDateLabel =
    remember(firstInfo?.dateMillis, locale) {
      firstInfo?.let { SimpleDateFormat("d MMM yyyy", locale).format(Date(it.dateMillis)) }.orEmpty()
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp)
          .testTag("all_rashis_sheet"),
    ) {
      Text(
        text = strings.rashiAllSheetTitle,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (firstInfo != null) {
        Spacer(Modifier.height(2.dp))
        Text(
          text =
            "${strings.rashiDailyUpdatedLabel(dailyDateLabel)} • ${firstInfo.vaarName} • " +
              "${firstInfo.masaName} ${firstInfo.pakshaName} ${firstInfo.tithiName} • " +
              "${strings.rashiChandraPrefix}: ${firstInfo.chandraRashiName}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(Modifier.height(10.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

      LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(allForecasts, key = { "all_rashi_${it.rashi.index}" }) { item ->
          val isSelected = item.rashi.index == selectedRashiIndex
          Surface(
            shape = RoundedCornerShape(16.dp),
            color =
              if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border =
              BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
              ),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSelectRashi(item.rashi.index) }
                .testTag("all_rashi_item_${item.rashi.index}"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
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
                      Modifier.size(32.dp)
                        .clip(CircleShape)
                        .background(
                          if (isSelected) MaterialTheme.colorScheme.primary
                          else CoralAccentStart.copy(alpha = 0.16f)
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = item.rashi.symbol,
                      style = MaterialTheme.typography.titleSmall,
                      color =
                        if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                    )
                  }
                  Column {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                      Text(
                        text = "${item.rashi.name} (${item.rashi.lettersHint})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                      if (isSelected) {
                        Icon(
                          imageVector = Icons.Rounded.CheckCircle,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(15.dp),
                        )
                      }
                    }
                    Text(
                      text = "${item.chandrabalaLabel} • ★ ${item.ratingOutOf5}/5 • ${strings.rashiLuckyNumberLabel}: ${item.luckyNumber}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }

                IconButton(
                  onClick = { onListenRashi(item) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .testTag("listen_all_rashi_${item.rashi.index}"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = strings.rashiListenDesc,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              Text(
                text = item.headline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${strings.rashiRemedyLabel}: ${item.remedy}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}
