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
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.RubyPrimary
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.threeDTopGloss

import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun DailyRashiBhavishyaCard(
  dateMillis: Long,
  selectedRashiIndex: Int,
  language: AppLanguage,
  strings: UiStrings,
  onSelectRashi: (Int) -> Unit,
  onListenRashi: (DailyRashiBhavishya) -> Unit,
) {
  var showAllRashisSheet by remember { mutableStateOf(false) }
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val dayAnchor = remember(dateMillis) { startOfDayMillis(dateMillis) }

  val allRashis = remember(language) { RashiBhavishyaEngine.getAllRashis(language) }
  val forecast =
    remember(dayAnchor, selectedRashiIndex, language) {
      RashiBhavishyaEngine.forecastFor(dayAnchor, selectedRashiIndex, language)
    }
  val dailyDateLabel =
    remember(forecast.panchangInfo.dateMillis, language) {
      SimpleDateFormat("d MMM", language.toLocale()).format(Date(forecast.panchangInfo.dateMillis))
    }

  val badgeColors =
    when (forecast.chandrabala) {
      ChandrabalaLevel.UTTAM ->
        Triple(
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
        )
      ChandrabalaLevel.MADHYAM ->
        Triple(
          MaterialTheme.colorScheme.secondaryContainer,
          MaterialTheme.colorScheme.onSecondaryContainer,
          MaterialTheme.colorScheme.onSecondaryContainer,
        )
      ChandrabalaLevel.SAVADHAN ->
        Triple(
          MaterialTheme.colorScheme.primaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
          MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

  ThreeDCardSurface(
    shape = RoundedCornerShape(22.dp),
    accentColor = VioletAccent,
    highlighted = true,
    elevation = 8.dp,
    modifier = Modifier.fillMaxWidth().testTag("daily_rashi_card"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .threeDTopGloss(cornerRadius = 22.dp, topAlpha = 0.22f)
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header row with 3D Rashi Symbol Orb, Panchang Chandra/Nakshatra subtitle & 3D Listen orb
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
            topColor = VioletAccent,
            bottomColor = CoralAccentEnd,
            ledgeColor = CoralLedgeDeep,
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
                color = MaterialTheme.colorScheme.tertiary,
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

        Box(
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable { onListenRashi(forecast) }
              .testTag("listen_rashi_today"),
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
              contentDescription = strings.rashiListenDesc,
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // 12 Rashi 3D Selector Strip
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
      ) {
        allRashis.forEach { rashi ->
          val selected = rashi.index == forecast.rashi.index
          ThreeDSoftPill(
            onClick = { onSelectRashi(rashi.index) },
            selected = selected,
            accentColor = GoldTertiary,
            modifier = Modifier.testTag("rashi_pill_${rashi.index}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = rashi.symbol,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.tertiary,
              )
              Text(
                text = rashi.shortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.85f else 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = if (isDark) 0.85f else 0.5f)),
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
              tint = MaterialTheme.colorScheme.secondary,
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
                tint = MaterialTheme.colorScheme.tertiary,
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
  val dayAnchor = remember(dateMillis) { startOfDayMillis(dateMillis) }
  val allForecasts =
    remember(dayAnchor, language) {
      RashiBhavishyaEngine.allForecastsForDate(dayAnchor, language)
    }
  val firstInfo = allForecasts.firstOrNull()?.panchangInfo
  val dailyDateLabel =
    remember(firstInfo?.dateMillis, language) {
      firstInfo?.let { SimpleDateFormat("d MMM yyyy", language.toLocale()).format(Date(it.dateMillis)) }.orEmpty()
    }

  val isDarkSheet = MaterialTheme.colorScheme.background.luminance() < 0.5f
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
              if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDarkSheet) 0.72f else 0.55f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDarkSheet) 0.82f else 0.5f),
            border =
              BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color =
                  if (isSelected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outline.copy(alpha = if (isDarkSheet) 0.8f else 0.5f),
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
                        if (isSelected) Color.White else MaterialTheme.colorScheme.tertiary,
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
                      color = MaterialTheme.colorScheme.tertiary,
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
