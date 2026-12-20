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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import com.example.alarm.ElevenLabsVoiceOption
import com.example.data.SyncSettings
import com.example.data.VoiceGender
import com.example.data.VoiceProvider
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
  elevenLabsVoices: List<ElevenLabsVoiceOption> = emptyList(),
  isElevenLabsConfigured: Boolean = false,
  isSpeaking: Boolean = false,
  statusMessage: String? = null,
  onDownloadHdVoices: () -> Unit = {},
  onDismiss: () -> Unit,
  onPreview: (
    gender: VoiceGender,
    preferredVoiceName: String,
    voiceProvider: VoiceProvider,
    elevenLabsVoiceId: String,
  ) -> Unit,
  onSave: (
    gender: VoiceGender,
    preferredVoiceName: String,
    voiceProvider: VoiceProvider,
    elevenLabsVoiceId: String,
  ) -> Unit,
) {
  val strings = AppStrings.forLanguage(settings.language)
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  var selectedProvider by remember(settings.voiceProvider) { mutableStateOf(settings.voiceProvider) }
  var selectedGender by remember(settings.voiceGender) { mutableStateOf(settings.voiceGender) }
  var selectedVoiceName by remember(settings.preferredVoiceName) {
    mutableStateOf(settings.preferredVoiceName)
  }
  var selectedElevenVoiceId by remember(settings.elevenLabsVoiceId) {
    mutableStateOf(settings.elevenLabsVoiceId)
  }

  val filteredVoices =
    remember(availableVoices, selectedGender) {
      val matching = availableVoices.filter { it.detectedGender == selectedGender }
      val pool = if (matching.isNotEmpty()) matching else availableVoices
      pool.take(6)
    }

  val filteredElevenVoices =
    remember(elevenLabsVoices, selectedGender) {
      val matching = elevenLabsVoices.filter { it.gender == selectedGender }
      val pool = if (matching.isNotEmpty()) matching else elevenLabsVoices
      pool.take(8)
    }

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

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.voiceProviderSectionTitle,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            ThreeDSoftPill(
              onClick = { selectedProvider = VoiceProvider.SYSTEM },
              selected = selectedProvider == VoiceProvider.SYSTEM,
              accentColor = MaterialTheme.colorScheme.primary,
              shape = RoundedCornerShape(14.dp),
              cornerRadius = 14.dp,
              modifier = Modifier.weight(1f).testTag("voice_provider_system_button"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.RecordVoiceOver,
                  contentDescription = null,
                  tint =
                    if (selectedProvider == VoiceProvider.SYSTEM) Color.White
                    else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = strings.voiceProviderSystemLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (selectedProvider == VoiceProvider.SYSTEM) Color.White
                    else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            ThreeDSoftPill(
              onClick = { selectedProvider = VoiceProvider.ELEVENLABS },
              selected = selectedProvider == VoiceProvider.ELEVENLABS,
              accentColor = CoralAccentStart,
              shape = RoundedCornerShape(14.dp),
              cornerRadius = 14.dp,
              modifier = Modifier.weight(1f).testTag("voice_provider_elevenlabs_button"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint =
                    if (selectedProvider == VoiceProvider.ELEVENLABS) Color.White
                    else CoralAccentStart,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = strings.voiceProviderElevenLabsLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (selectedProvider == VoiceProvider.ELEVENLABS) Color.White
                    else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }

        if (selectedProvider == VoiceProvider.ELEVENLABS) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color =
              if (isElevenLabsConfigured) {
                (if (isDark) Color(0xFF34D399) else Emerald3DTop).copy(alpha = 0.14f)
              } else {
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
              },
            border =
              BorderStroke(
                1.dp,
                if (isElevenLabsConfigured) {
                  (if (isDark) Color(0xFF34D399) else Emerald3DTop).copy(alpha = 0.35f)
                } else {
                  MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                },
              ),
            modifier = Modifier.fillMaxWidth().testTag("elevenlabs_status_banner"),
          ) {
            Text(
              text =
                if (isElevenLabsConfigured) {
                  "${strings.voiceProviderElevenLabsLabel} • ${strings.elevenLabsReadyBadge} (${elevenLabsVoices.size})"
                } else {
                  strings.elevenLabsKeyMissingMsg
                },
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color =
                if (isElevenLabsConfigured) {
                  if (isDark) Color(0xFF34D399) else Emerald3DTop
                } else {
                  MaterialTheme.colorScheme.onErrorContainer
                },
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VoiceGenderCard(
            title = strings.femaleVoiceTitle,
            subtitle = strings.femaleVoiceSubtitle,
            icon = Icons.Rounded.RecordVoiceOver,
            selected = selectedGender == VoiceGender.FEMALE,
            modifier = Modifier.weight(1f).testTag("voice_female_card"),
            onClick = {
              selectedGender = VoiceGender.FEMALE
              selectedVoiceName = ""
              selectedElevenVoiceId = ""
              onPreview(VoiceGender.FEMALE, "", selectedProvider, "")
            },
          )

          VoiceGenderCard(
            title = strings.maleVoiceTitle,
            subtitle = strings.maleVoiceSubtitle,
            icon = Icons.Rounded.Person,
            selected = selectedGender == VoiceGender.MALE,
            modifier = Modifier.weight(1f).testTag("voice_male_card"),
            onClick = {
              selectedGender = VoiceGender.MALE
              selectedVoiceName = ""
              selectedElevenVoiceId = ""
              onPreview(VoiceGender.MALE, "", selectedProvider, "")
            },
          )
        }

        if (selectedProvider == VoiceProvider.ELEVENLABS) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = CoralAccentStart,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = strings.elevenLabsVoicesTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            VoiceOptionRow(
              label = strings.voiceAutoBestLabel,
              badgeText = strings.elevenLabsAiBadge,
              badgeColor = CoralAccentStart,
              modeBadgeText = strings.voiceOnlineBadge,
              selected = selectedElevenVoiceId.isBlank(),
              testTag = "elevenlabs_voice_auto",
              onClick = {
                selectedElevenVoiceId = ""
                onPreview(selectedGender, selectedVoiceName, VoiceProvider.ELEVENLABS, "")
              },
            )

            filteredElevenVoices.forEachIndexed { idx, voice ->
              val subtitleBadge =
                if (voice.accent.isNotBlank()) voice.accent else strings.elevenLabsAiBadge
              VoiceOptionRow(
                label = voice.name,
                badgeText = strings.elevenLabsAiBadge,
                badgeColor = CoralAccentStart,
                modeBadgeText = subtitleBadge,
                selected = selectedElevenVoiceId == voice.voiceId,
                testTag = "elevenlabs_voice_$idx",
                onClick = {
                  selectedElevenVoiceId = voice.voiceId
                  onPreview(
                    selectedGender,
                    selectedVoiceName,
                    VoiceProvider.ELEVENLABS,
                    voice.voiceId,
                  )
                },
              )
            }
          }

          Text(
            text = strings.elevenLabsFallbackNote,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          if (filteredVoices.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = strings.voiceNaturalListTitle,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }

              VoiceOptionRow(
                label = strings.voiceAutoBestLabel,
                badgeText = strings.voiceNaturalBadge,
                badgeColor = if (isDark) Color(0xFF34D399) else Emerald3DTop,
                modeBadgeText = null,
                selected = selectedVoiceName.isBlank(),
                testTag = "voice_option_auto",
                onClick = {
                  selectedVoiceName = ""
                  onPreview(selectedGender, "", VoiceProvider.SYSTEM, selectedElevenVoiceId)
                },
              )

              filteredVoices.forEachIndexed { idx, option ->
                val genderLabel =
                  when (option.detectedGender ?: selectedGender) {
                    VoiceGender.FEMALE -> strings.voicePillFemale
                    VoiceGender.MALE -> strings.voicePillMale
                  }
                val qualityLabel =
                  if (option.isNaturalHd) strings.voiceNaturalBadge else strings.voiceStandardBadge
                val qualityColor =
                  if (option.isNaturalHd) {
                    if (isDark) Color(0xFF34D399) else Emerald3DTop
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                  }
                val modeLabel =
                  if (option.isNetworkRequired) strings.voiceOnlineBadge
                  else strings.voiceOfflineBadge
                VoiceOptionRow(
                  label = strings.voiceOptionLabel(genderLabel, idx + 1),
                  badgeText = qualityLabel,
                  badgeColor = qualityColor,
                  modeBadgeText = modeLabel,
                  selected = selectedVoiceName == option.name,
                  testTag = "voice_option_$idx",
                  onClick = {
                    selectedVoiceName = option.name
                    onPreview(selectedGender, option.name, VoiceProvider.SYSTEM, selectedElevenVoiceId)
                  },
                )
              }
            }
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
        }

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

        ThreeDSoftPill(
          onClick = {
            onPreview(selectedGender, selectedVoiceName, selectedProvider, selectedElevenVoiceId)
          },
          selected = false,
          accentColor = MaterialTheme.colorScheme.secondary,
          shape = RoundedCornerShape(14.dp),
          cornerRadius = 14.dp,
          modifier = Modifier.fillMaxWidth().testTag("preview_voice_dialog_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
            Spacer(Modifier.width(8.dp))
            Text(
              text = strings.previewVoiceBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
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
            onClick = {
              onSave(selectedGender, selectedVoiceName, selectedProvider, selectedElevenVoiceId)
            },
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
private fun VoiceOptionRow(
  label: String,
  badgeText: String,
  badgeColor: Color,
  modeBadgeText: String?,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
      ),
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector =
          if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
        contentDescription = label,
        tint =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color =
            if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = badgeColor.copy(alpha = 0.16f),
          ) {
            Text(
              text = badgeText,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = badgeColor,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
          }
          if (!modeBadgeText.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            ) {
              Text(
                text = modeBadgeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
        contentDescription = null,
        tint =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun VoiceGenderCard(
  title: String,
  subtitle: String,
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
    }
  }
}
