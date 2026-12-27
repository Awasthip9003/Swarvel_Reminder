package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.alarm.AvailableVoiceOption
import com.example.data.SyncSettings
import com.example.data.VoiceGender
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.Emerald3DTop
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill

@Composable
fun VoiceSettingsDialog(
  settings: SyncSettings,
  availableVoices: List<AvailableVoiceOption> = emptyList(),
  isSpeaking: Boolean = false,
  statusMessage: String? = null,
  onDownloadHdVoices: () -> Unit = {},
  onOpenVoiceTest: () -> Unit = {},
  onDismiss: () -> Unit,
  onPreview: (gender: VoiceGender, preferredVoiceName: String) -> Unit,
  onSave: (gender: VoiceGender, preferredVoiceName: String) -> Unit,
) {
  val strings = AppStrings.forLanguage(settings.language)
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  var selectedGender by remember(settings.voiceGender) { mutableStateOf(settings.voiceGender) }

  val bestFemaleVoice =
    remember(availableVoices) {
      availableVoices.firstOrNull { it.detectedGender == VoiceGender.FEMALE }
        ?: availableVoices.firstOrNull()
    }
  val bestMaleVoice =
    remember(availableVoices) {
      availableVoices.firstOrNull { it.detectedGender == VoiceGender.MALE }
        ?: availableVoices.getOrNull(1)
        ?: availableVoices.firstOrNull()
    }

  val badgeGreen = if (isDark) Color(0xFF34D399) else Emerald3DTop

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ThreeDCardSurface(
      shape = RoundedCornerShape(26.dp),
      accentColor = CoralAccentStart,
      highlighted = true,
      elevation = 12.dp,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).widthIn(max = 440.dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ThreeDIconOrb(
            orbSize = 46.dp,
            cornerRadius = 23.dp,
            topColor = CoralAccentStart,
            bottomColor = CoralAccentEnd,
            ledgeColor = CoralLedgeDeep,
          ) {
            Icon(
              imageVector = Icons.Rounded.RecordVoiceOver,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
          Text(
            text = strings.voiceSettingsTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Text(
          text = strings.voiceSettingsDesc,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        ) {
          Text(
            text = "${strings.chooseLanguageTitle}: ${settings.language.nativeDisplayName()}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VoiceGenderCard(
            title = strings.femaleVoiceTitle,
            subtitle = strings.femaleVoiceSubtitle,
            qualityBadge =
              if (bestFemaleVoice?.isNaturalHd == true) strings.voiceNaturalBadge
              else strings.voiceAutoBestLabel,
            modeBadge =
              bestFemaleVoice?.let {
                if (it.isNetworkRequired) strings.voiceOnlineBadge else strings.voiceOfflineBadge
              },
            badgeColor =
              if (bestFemaleVoice?.isNaturalHd == true) badgeGreen
              else MaterialTheme.colorScheme.primary,
            icon = Icons.Rounded.RecordVoiceOver,
            selected = selectedGender == VoiceGender.FEMALE,
            modifier = Modifier.weight(1f).testTag("voice_female_card"),
            onClick = {
              selectedGender = VoiceGender.FEMALE
              onPreview(VoiceGender.FEMALE, "")
            },
          )

          VoiceGenderCard(
            title = strings.maleVoiceTitle,
            subtitle = strings.maleVoiceSubtitle,
            qualityBadge =
              if (bestMaleVoice?.isNaturalHd == true) strings.voiceNaturalBadge
              else strings.voiceAutoBestLabel,
            modeBadge =
              bestMaleVoice?.let {
                if (it.isNetworkRequired) strings.voiceOnlineBadge else strings.voiceOfflineBadge
              },
            badgeColor =
              if (bestMaleVoice?.isNaturalHd == true) badgeGreen
              else MaterialTheme.colorScheme.primary,
            icon = Icons.Rounded.Person,
            selected = selectedGender == VoiceGender.MALE,
            modifier = Modifier.weight(1f).testTag("voice_male_card"),
            onClick = {
              selectedGender = VoiceGender.MALE
              onPreview(VoiceGender.MALE, "")
            },
          )
        }

        ThreeDSoftPill(
          onClick = onDownloadHdVoices,
          selected = false,
          accentColor = MaterialTheme.colorScheme.primary,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          modifier = Modifier.fillMaxWidth().testTag("voice_download_hd_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Download,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = strings.voiceDownloadHdBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Text(
          text = strings.voiceLocalNote,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (!statusMessage.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = statusMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ThreeDSoftPill(
            onClick = { onPreview(selectedGender, "") },
            selected = false,
            accentColor = MaterialTheme.colorScheme.secondary,
            shape = RoundedCornerShape(14.dp),
            cornerRadius = 14.dp,
            modifier = Modifier.weight(1f).testTag("preview_voice_dialog_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (isSpeaking) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
              Spacer(Modifier.width(6.dp))
              Text(
                text = strings.previewVoiceBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          ThreeDSoftPill(
            onClick = onOpenVoiceTest,
            selected = false,
            accentColor = MaterialTheme.colorScheme.secondary,
            shape = RoundedCornerShape(14.dp),
            cornerRadius = 14.dp,
            modifier = Modifier.weight(1f).testTag("open_voice_tester_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = strings.voiceTestOpenBtn,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ThreeDSoftPill(onClick = onDismiss, selected = false) {
            Text(
              text = strings.cancel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
          Spacer(Modifier.width(10.dp))
          ThreeDPushSurface(
            onClick = { onSave(selectedGender, "") },
            shape = RoundedCornerShape(14.dp),
            cornerRadius = 14.dp,
            topColor = Azure3DTop,
            midColor = Azure3DMid,
            deepColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
            modifier = Modifier.testTag("save_voice_settings_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = strings.saveBtn,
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
}

@Composable
private fun VoiceGenderCard(
  title: String,
  subtitle: String,
  qualityBadge: String,
  modeBadge: String?,
  badgeColor: Color,
  icon: ImageVector,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(20.dp),
    accentColor = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
    highlighted = selected,
    elevation = if (selected) 8.dp else 4.dp,
    modifier =
      modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 46.dp,
        cornerRadius = 23.dp,
        topColor = if (selected) HeroStartLight else MaterialTheme.colorScheme.surfaceVariant,
        bottomColor = if (selected) HeroEndLight else MaterialTheme.colorScheme.surfaceVariant,
        ledgeColor = if (selected) HeroStartLight else MaterialTheme.colorScheme.outline,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = badgeColor.copy(alpha = 0.14f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = badgeColor,
            modifier = Modifier.size(12.dp),
          )
          Text(
            text = qualityBadge,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = badgeColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (!modeBadge.isNullOrBlank()) {
        Text(
          text = modeBadge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
