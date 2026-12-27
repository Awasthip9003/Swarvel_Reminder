package com.example.ui

import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.alarm.AvailableVoiceOption
import com.example.data.AppLanguage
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private val MARATHI_SAMPLE_PHRASES =
  listOf(
    "औषध घेणे",
    "पाणी पिणे",
    "संध्याकाळी फिरायला जाणे",
    "आई-वडिलांना कॉल करणे",
  )

private val HINDI_SAMPLE_PHRASES =
  listOf(
    "दवा लेना",
    "पानी पीना",
    "शाम की सैर",
    "परिवार को कॉल करना",
  )

private val ENGLISH_SAMPLE_PHRASES =
  listOf(
    "Take medicine",
    "Drink water",
    "Evening walk",
    "Call family",
  )

private fun samplePhrasesFor(language: AppLanguage): List<String> =
  when (language) {
    AppLanguage.MARATHI -> MARATHI_SAMPLE_PHRASES
    AppLanguage.HINDI -> HINDI_SAMPLE_PHRASES
    AppLanguage.ENGLISH -> ENGLISH_SAMPLE_PHRASES
  }

private fun readDeviceAlarmVolumePercent(context: Context): Int {
  return runCatching {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        ?: return 100
      val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
      val current = audioManager.getStreamVolume(AudioManager.STREAM_ALARM).coerceIn(0, max)
      ((current.toFloat() / max.toFloat()) * 100f).roundToInt()
    }
    .getOrDefault(100)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceTestScreen(
  uiLanguage: AppLanguage,
  initialGender: VoiceGender,
  availableVoices: List<AvailableVoiceOption>,
  isSpeaking: Boolean,
  statusMessage: String?,
  onLanguageChanged: (AppLanguage) -> Unit,
  onDownloadHdVoices: () -> Unit,
  onPlayTest: (language: AppLanguage, gender: VoiceGender, text: String, volume: Float) -> Unit,
  onStopTest: () -> Unit,
  onClose: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val strings = AppStrings.forLanguage(uiLanguage)
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

  var testLanguage by remember { mutableStateOf(uiLanguage) }
  var testGender by remember(initialGender) { mutableStateOf(initialGender) }
  var testVolume by remember { mutableFloatStateOf(0.85f) }
  var phraseText by remember {
    mutableStateOf(samplePhrasesFor(testLanguage).first())
  }
  var deviceAlarmPercent by remember { mutableIntStateOf(readDeviceAlarmVolumePercent(context)) }

  LaunchedEffect(testLanguage) {
    onLanguageChanged(testLanguage)
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> {
          deviceAlarmPercent = readDeviceAlarmVolumePercent(context)
        }
        Lifecycle.Event.ON_PAUSE,
        Lifecycle.Event.ON_STOP -> {
          onStopTest()
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      onStopTest()
    }
  }

  BackHandler {
    onStopTest()
    onClose()
  }

  val samplePhrases = remember(testLanguage) { samplePhrasesFor(testLanguage) }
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
  val volumePercent = (testVolume * 100f).roundToInt().coerceIn(0, 100)
  val volumeIcon =
    when {
      volumePercent == 0 -> Icons.AutoMirrored.Rounded.VolumeOff
      volumePercent < 55 -> Icons.AutoMirrored.Rounded.VolumeDown
      else -> Icons.AutoMirrored.Rounded.VolumeUp
    }

  val infiniteTransition = rememberInfiniteTransition(label = "voiceTestWave")
  val wavePhase by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
      label = "wavePhase",
    )

  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier = Modifier.fillMaxSize().testTag("voice_test_screen"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top bar
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = {
            onStopTest()
            onClose()
          },
          modifier = Modifier.testTag("voice_test_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.cancel,
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
          Text(
            text = strings.voiceTestTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.voiceTestSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = onDownloadHdVoices,
          modifier = Modifier.testTag("voice_test_download_hd_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Download,
            contentDescription = strings.voiceDownloadHdBtn,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Scrollable body
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Live visualizer status card
        val activeBadgeBg by
          animateColorAsState(
            targetValue =
              if (isSpeaking) CoralAccentStart.copy(alpha = 0.16f)
              else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            label = "voiceTestBadgeBg",
          )
        ThreeDCardSurface(
          shape = RoundedCornerShape(24.dp),
          accentColor = if (isSpeaking) CoralAccentStart else MaterialTheme.colorScheme.primary,
          highlighted = isSpeaking,
          elevation = if (isSpeaking) 10.dp else 5.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            ThreeDIconOrb(
              orbSize = 52.dp,
              cornerRadius = 26.dp,
              topColor = if (isSpeaking) CoralAccentStart else HeroStartLight,
              bottomColor = if (isSpeaking) CoralAccentEnd else HeroEndLight,
              ledgeColor = CoralLedgeDeep,
            ) {
              Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(26.dp),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = activeBadgeBg,
              ) {
                Text(
                  text =
                    if (isSpeaking) strings.voiceTestSpeakingBadge else strings.voiceTestReadyBadge,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (isSpeaking) CoralAccentStart else MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text =
                  statusMessage?.takeIf { it.isNotBlank() }
                    ?: "${testLanguage.nativeDisplayName()} • ${
                      if (testGender == VoiceGender.MALE) strings.voicePillMale else strings.voicePillFemale
                    } • $volumePercent%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            // Animated equalizer bars
            val barColorPrimary = CoralAccentStart
            val barColorSecondary = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.width(46.dp).height(36.dp)) {
              val barCount = 7
              val gap = 3.dp.toPx()
              val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
              val maxBarHeight = size.height
              for (i in 0 until barCount) {
                val factor =
                  if (isSpeaking) {
                    val v = (sin(wavePhase + i * 0.9f) + 1f) / 2f
                    (0.24f + 0.76f * v) * (0.45f + 0.55f * testVolume)
                  } else {
                    0.18f + (i % 3) * 0.08f
                  }
                val h = (maxBarHeight * factor).coerceAtLeast(4.dp.toPx())
                val left = i * (barWidth + gap)
                val top = (size.height - h) / 2f
                drawRoundRect(
                  brush = Brush.verticalGradient(listOf(barColorPrimary, barColorSecondary)),
                  topLeft = Offset(left, top),
                  size = Size(barWidth, h),
                  cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
              }
            }
          }
        }

        // Language selector (Marathi / Hindi / English)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.voiceTestLanguageLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            listOf(
              AppLanguage.MARATHI,
              AppLanguage.HINDI,
              AppLanguage.ENGLISH,
            ).forEach { lang ->
              val label = lang.nativeDisplayName()
              val selected = testLanguage == lang
              ThreeDSoftPill(
                onClick = {
                  if (testLanguage != lang) {
                    val wasDefaultSample =
                      phraseText in MARATHI_SAMPLE_PHRASES ||
                        phraseText in HINDI_SAMPLE_PHRASES ||
                        phraseText in ENGLISH_SAMPLE_PHRASES
                    testLanguage = lang
                    if (wasDefaultSample) {
                      phraseText = samplePhrasesFor(lang).first()
                    }
                  }
                },
                selected = selected,
                accentColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(14.dp),
                cornerRadius = 14.dp,
                modifier =
                  Modifier.weight(1f).testTag("voice_test_lang_${lang.code}_button"),
              ) {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }

        // Voice gender cards (Google best natural Female / Male)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          VoiceTestGenderCard(
            title = strings.femaleVoiceTitle,
            badgeText =
              if (bestFemaleVoice?.isNaturalHd == true) strings.voiceNaturalBadge
              else strings.voiceAutoBestLabel,
            badgeColor =
              if (bestFemaleVoice?.isNaturalHd == true) badgeGreen
              else MaterialTheme.colorScheme.primary,
            icon = Icons.Rounded.RecordVoiceOver,
            selected = testGender == VoiceGender.FEMALE,
            modifier = Modifier.weight(1f).testTag("voice_test_female_card"),
            onClick = { testGender = VoiceGender.FEMALE },
          )
          VoiceTestGenderCard(
            title = strings.maleVoiceTitle,
            badgeText =
              if (bestMaleVoice?.isNaturalHd == true) strings.voiceNaturalBadge
              else strings.voiceAutoBestLabel,
            badgeColor =
              if (bestMaleVoice?.isNaturalHd == true) badgeGreen
              else MaterialTheme.colorScheme.primary,
            icon = Icons.Rounded.Person,
            selected = testGender == VoiceGender.MALE,
            modifier = Modifier.weight(1f).testTag("voice_test_male_card"),
            onClick = { testGender = VoiceGender.MALE },
          )
        }

        // Custom Audio Volume card
        ThreeDCardSurface(
          shape = RoundedCornerShape(20.dp),
          accentColor = MaterialTheme.colorScheme.secondary,
          highlighted = false,
          elevation = 4.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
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
              ) {
                Icon(
                  imageVector = volumeIcon,
                  contentDescription = null,
                  tint = CoralAccentStart,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = strings.voiceTestVolumeLabel,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = "$volumePercent%",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Slider(
              value = testVolume,
              onValueChange = { testVolume = it },
              valueRange = 0f..1f,
              colors =
                SliderDefaults.colors(
                  thumbColor = CoralAccentStart,
                  activeTrackColor = CoralAccentStart,
                  inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
              modifier = Modifier.fillMaxWidth().testTag("voice_test_volume_slider"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { preset ->
                val pct = (preset * 100f).roundToInt()
                val isSelected = kotlin.math.abs(testVolume - preset) < 0.04f
                ThreeDSoftPill(
                  onClick = { testVolume = preset },
                  selected = isSelected,
                  accentColor = CoralAccentStart,
                  shape = RoundedCornerShape(10.dp),
                  cornerRadius = 10.dp,
                  modifier = Modifier.weight(1f).testTag("voice_test_vol_$pct"),
                ) {
                  Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "$pct%",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color =
                        if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color =
                if (deviceAlarmPercent == 0) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text =
                  if (deviceAlarmPercent == 0) strings.voiceTestAlarmMutedWarning
                  else strings.voiceTestDeviceAlarmLevel(deviceAlarmPercent),
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (deviceAlarmPercent == 0) MaterialTheme.colorScheme.onErrorContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        // Custom message + quick sample chips
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.voiceTestCustomPhraseLabel,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          OutlinedTextField(
            value = phraseText,
            onValueChange = { phraseText = it },
            placeholder = { Text(strings.voiceTestCustomPhraseHint) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
              ),
            modifier = Modifier.fillMaxWidth().testTag("voice_test_message_input"),
          )

          Text(
            text = strings.voiceTestSampleLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            samplePhrases.forEachIndexed { idx, sample ->
              val selected = phraseText.trim() == sample
              ThreeDSoftPill(
                onClick = {
                  phraseText = sample
                  onPlayTest(testLanguage, testGender, sample, testVolume)
                },
                selected = selected,
                accentColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(999.dp),
                cornerRadius = 999.dp,
                modifier = Modifier.testTag("voice_test_sample_$idx"),
              ) {
                Text(
                  text = sample,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                )
              }
            }
          }
        }

        Spacer(Modifier.height(8.dp))
      }

      // Sticky primary Play / Stop button
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
      ) {
        ThreeDPushSurface(
          onClick = {
            if (isSpeaking) {
              onStopTest()
            } else {
              deviceAlarmPercent = readDeviceAlarmVolumePercent(context)
              val fallback = samplePhrasesFor(testLanguage).first()
              onPlayTest(
                testLanguage,
                testGender,
                phraseText.trim().ifBlank { fallback },
                testVolume,
              )
            }
          },
          shape = RoundedCornerShape(18.dp),
          cornerRadius = 18.dp,
          topColor = if (isSpeaking) CoralAccentStart else Azure3DTop,
          midColor = if (isSpeaking) CoralAccentEnd else Azure3DMid,
          deepColor = if (isSpeaking) CoralLedgeDeep else Azure3DDeep,
          ledgeColor = if (isSpeaking) CoralLedgeDeep else HeroStartLight,
          modifier = Modifier.fillMaxWidth().testTag("voice_test_play_stop_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text =
                if (isSpeaking) strings.voiceTestStopBtn
                else "${strings.voiceTestPlayBtn} ($volumePercent%)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun VoiceTestGenderCard(
  title: String,
  badgeText: String,
  badgeColor: Color,
  icon: ImageVector,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  ThreeDCardSurface(
    shape = RoundedCornerShape(18.dp),
    accentColor =
      if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
    highlighted = selected,
    elevation = if (selected) 8.dp else 4.dp,
    modifier =
      modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      ThreeDIconOrb(
        orbSize = 40.dp,
        cornerRadius = 20.dp,
        topColor = if (selected) HeroStartLight else MaterialTheme.colorScheme.surfaceVariant,
        bottomColor = if (selected) HeroEndLight else MaterialTheme.colorScheme.surfaceVariant,
        ledgeColor = if (selected) HeroStartLight else MaterialTheme.colorScheme.outline,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = badgeColor.copy(alpha = 0.14f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = badgeColor,
            modifier = Modifier.size(11.dp),
          )
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = badgeColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}
