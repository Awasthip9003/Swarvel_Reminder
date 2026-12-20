package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.alarm.VoiceTaskParser
import com.example.data.AppLanguage
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDSoftPill
import java.text.SimpleDateFormat
import java.util.Date

private enum class VoiceHelpLangFilter {
  BOTH,
  MARATHI,
  ENGLISH,
}

private enum class VoiceHelpCategory {
  CLOCK,
  TOMORROW,
  MINUTES,
  HOURS,
}

private data class VoicePhraseExample(
  val category: VoiceHelpCategory,
  val isMarathi: Boolean,
  val phrase: String,
  val expectedHint: String,
)

private val voiceCommandExamples =
  listOf(
    // Exact Clock Time
    VoicePhraseExample(VoiceHelpCategory.CLOCK, true, "सकाळी ७ वाजता औषध घ्या", "7:00 AM"),
    VoicePhraseExample(VoiceHelpCategory.CLOCK, true, "दुपारी २:३० वाजता कॉल करा", "2:30 PM"),
    VoicePhraseExample(VoiceHelpCategory.CLOCK, true, "रात्री ९ वाजता डायरी लिहा", "9:00 PM"),
    VoicePhraseExample(VoiceHelpCategory.CLOCK, false, "Medicine at 7:30 am", "7:30 AM"),
    VoicePhraseExample(VoiceHelpCategory.CLOCK, false, "Call client at 4 pm", "4:00 PM"),
    VoicePhraseExample(VoiceHelpCategory.CLOCK, false, "Dinner reminder at 8:15 pm", "8:15 PM"),
    // Tomorrow Reminders
    VoicePhraseExample(VoiceHelpCategory.TOMORROW, true, "उद्या सकाळी ८ वाजता बिल भरा", "Tomorrow 8 AM"),
    VoicePhraseExample(VoiceHelpCategory.TOMORROW, true, "उद्या संध्याकाळी ६ वाजता भेट", "Tomorrow 6 PM"),
    VoicePhraseExample(VoiceHelpCategory.TOMORROW, false, "Pay bill tomorrow at 9 am", "Tomorrow 9 AM"),
    VoicePhraseExample(VoiceHelpCategory.TOMORROW, false, "Meeting tomorrow at 3:30 pm", "Tomorrow 3:30 PM"),
    // Relative Minutes
    VoicePhraseExample(VoiceHelpCategory.MINUTES, true, "१० मिनिटांनी पाणी प्या", "+10 min"),
    VoicePhraseExample(VoiceHelpCategory.MINUTES, true, "३० मिनिटात गॅस बंद करा", "+30 min"),
    VoicePhraseExample(VoiceHelpCategory.MINUTES, false, "Drink water in 15 minutes", "+15 min"),
    VoicePhraseExample(VoiceHelpCategory.MINUTES, false, "Turn off gas after 20 mins", "+20 min"),
    // Relative Hours
    VoicePhraseExample(VoiceHelpCategory.HOURS, true, "२ तासांनी रिपोर्ट पाठवा", "+2 hr"),
    VoicePhraseExample(VoiceHelpCategory.HOURS, true, "१ तासात फोन करा", "+1 hr"),
    VoicePhraseExample(VoiceHelpCategory.HOURS, false, "Send report in 2 hours", "+2 hr"),
    VoicePhraseExample(VoiceHelpCategory.HOURS, false, "Check oven after 1 hr", "+1 hr"),
  )

/**
 * In-window animated bottom sheet overlay explaining Marathi and English voice command phrases.
 * Renders directly in the host window (no nested ModalBottomSheet/Dialog window) to prevent
 * window-token crashes on Android when opened over drawers or voice recording screens.
 */
@Composable
fun VoiceCommandHelpSheet(
  language: AppLanguage,
  strings: UiStrings,
  onDismiss: () -> Unit,
  onSelectPhrase: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onDismiss)

  var selectedFilter by remember { mutableStateOf(VoiceHelpLangFilter.BOTH) }
  val scheduleFmt =
    remember(language) {
      runCatching { SimpleDateFormat("dd MMM • h:mm a", language.toLocale()) }
        .getOrElse { SimpleDateFormat("dd MMM • h:mm a", java.util.Locale.ENGLISH) }
    }

  val filteredExamples =
    remember(selectedFilter) {
      when (selectedFilter) {
        VoiceHelpLangFilter.BOTH -> voiceCommandExamples
        VoiceHelpLangFilter.MARATHI -> voiceCommandExamples.filter { it.isMarathi }
        VoiceHelpLangFilter.ENGLISH -> voiceCommandExamples.filter { !it.isMarathi }
      }
    }

  Box(
    modifier = modifier.fillMaxSize().testTag("voice_command_help_sheet"),
    contentAlignment = Alignment.BottomCenter,
  ) {
    // Scrim backdrop (tap to dismiss)
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.48f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
    )

    AnimatedVisibility(
      visible = true,
      enter =
        fadeIn() +
          slideInVertically(
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
            initialOffsetY = { it / 2 },
          ),
      exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 8.dp,
        shadowElevation = 18.dp,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 600.dp)
            .fillMaxHeight(0.86f)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        ) {
          // Handle bar
          Box(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.width(40.dp)
                  .height(4.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f))
            )
          }

          Column(
            modifier =
              Modifier.fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            // Header Row
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                ThreeDIconOrb(
                  orbSize = 42.dp,
                  cornerRadius = 14.dp,
                  topColor = CoralAccentStart,
                  bottomColor = CoralAccentEnd,
                  ledgeColor = CoralLedgeDeep,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp),
                  )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = strings.voiceHelpTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = strings.voiceHelpSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              IconButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_help_close_btn"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = strings.closeBtn,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            // Filter pills: Both / Marathi / English
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                Triple(VoiceHelpLangFilter.BOTH, strings.voiceHelpFilterBoth, "voice_help_filter_both"),
                Triple(VoiceHelpLangFilter.MARATHI, strings.voiceHelpFilterMarathi, "voice_help_filter_mr"),
                Triple(VoiceHelpLangFilter.ENGLISH, strings.voiceHelpFilterEnglish, "voice_help_filter_en"),
              ).forEach { (filter, label, tag) ->
                val selected = selectedFilter == filter
                ThreeDSoftPill(
                  onClick = { selectedFilter = filter },
                  selected = selected,
                  modifier = Modifier.weight(1f).testTag(tag),
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                  )
                }
              }
            }

            Text(
              text = strings.voiceHelpTapToTryHint,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )

            // Grouped phrase cards
            var runningIndex = 0
            VoiceHelpCategory.entries.forEach { category ->
              val items = filteredExamples.filter { it.category == category }
              if (items.isNotEmpty()) {
                val (catTitle, catIcon) =
                  when (category) {
                    VoiceHelpCategory.CLOCK -> strings.voiceHelpCatClock to Icons.Rounded.Alarm
                    VoiceHelpCategory.TOMORROW -> strings.voiceHelpCatTomorrow to Icons.Rounded.Today
                    VoiceHelpCategory.MINUTES -> strings.voiceHelpCatMinutes to Icons.Rounded.Timer
                    VoiceHelpCategory.HOURS -> strings.voiceHelpCatHours to Icons.Rounded.Schedule
                  }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = catIcon,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(18.dp),
                    )
                    Text(
                      text = catTitle,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }

                  items.forEach { example ->
                    val currentIndex = runningIndex++
                    val parsed =
                      remember(example.phrase) {
                        runCatching { VoiceTaskParser.parseSpokenTask(example.phrase) }.getOrNull()
                      }
                    val previewText =
                      parsed?.triggerAtMillis?.let {
                        runCatching { scheduleFmt.format(Date(it)) }.getOrNull()
                      } ?: example.expectedHint

                    VoiceHelpPhraseCard(
                      example = example,
                      previewSchedule = previewText,
                      testTag = "voice_help_phrase_$currentIndex",
                      onClick = { onSelectPhrase(example.phrase) },
                    )
                  }
                }
              }
            }

            // Helpful Pro Tips Card
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = strings.voiceHelpTipsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }

                listOf(
                  strings.voiceHelpTip1,
                  strings.voiceHelpTip2,
                  strings.voiceHelpTip3,
                  strings.voiceHelpTip4,
                ).forEach { tip ->
                  Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = "•",
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                      text = tip,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(6.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun VoiceHelpPhraseCard(
  example: VoicePhraseExample,
  previewSchedule: String,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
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
      Surface(
        shape = RoundedCornerShape(8.dp),
        color =
          if (example.isMarathi) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.tertiaryContainer,
      ) {
        Text(
          text = if (example.isMarathi) "मराठी" else "EN",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.ExtraBold,
          color =
            if (example.isMarathi) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onTertiaryContainer,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = "\"${example.phrase}\"",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = previewSchedule,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Medium,
        )
      }

      Spacer(Modifier.width(2.dp))
      Icon(
        imageVector = Icons.Rounded.PlayArrow,
        contentDescription = example.phrase,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
