package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.alarm.VoiceTaskParser
import com.example.data.AppLanguage
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.threeDAuraBackdrop
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sin

/**
 * Dedicated full-screen voice recording studio with an animated waveform visualizer for
 * Marathi and English speech input. Lives directly in the Activity window (no nested Dialog
 * or ModalBottomSheet windows) so speech recognition, permissions, and help sheets never
 * crash or exit the app.
 */
@Composable
fun VoiceRecordingScreen(
  title: String,
  subtitle: String,
  initialLanguage: AppLanguage,
  strings: UiStrings,
  parseSchedulePreview: Boolean = true,
  onClose: () -> Unit,
  onConfirmText: (String) -> Unit,
) {
  val context = LocalContext.current
  val appContext = remember(context) { context.applicationContext ?: context }
  val lifecycleOwner = LocalLifecycleOwner.current
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val mainHandler = remember { Handler(Looper.getMainLooper()) }
  val isDisposedRef = remember { mutableStateOf(false) }
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

  var recognitionLang by remember(initialLanguage) {
    mutableStateOf(
      if (initialLanguage == AppLanguage.ENGLISH) AppLanguage.ENGLISH else AppLanguage.MARATHI
    )
  }
  var spokenText by remember { mutableStateOf("") }
  var isListening by remember { mutableStateOf(false) }
  var rmsLevel by remember { mutableFloatStateOf(0f) }
  var errorHint by remember { mutableStateOf<String?>(null) }
  var showHelpSheet by remember { mutableStateOf(false) }

  var hasMicPermission by remember {
    mutableStateOf(
      runCatching {
          ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        }
        .getOrDefault(false)
    )
  }

  val inAppSupported = remember {
    runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }.getOrDefault(false)
  }

  val recognizerHolder = remember { mutableStateOf<SpeechRecognizer?>(null) }

  fun postIfActive(block: () -> Unit) {
    if (isDisposedRef.value) return
    if (Looper.myLooper() == Looper.getMainLooper()) {
      runCatching { if (!isDisposedRef.value) block() }
    } else {
      mainHandler.post { runCatching { if (!isDisposedRef.value) block() } }
    }
  }

  fun stopListeningInternal() {
    runCatching { recognizerHolder.value?.stopListening() }
    if (!isDisposedRef.value) {
      isListening = false
      rmsLevel = 0f
    }
  }

  fun destroyRecognizer(updateUiState: Boolean = true) {
    val current = recognizerHolder.value
    recognizerHolder.value = null
    if (current != null) {
      val release = {
        runCatching { current.cancel() }
        runCatching { current.destroy() }
      }
      if (Looper.myLooper() == Looper.getMainLooper()) {
        release()
      } else {
        mainHandler.post { release() }
      }
    }
    if (updateUiState && !isDisposedRef.value) {
      isListening = false
      rmsLevel = 0f
    }
  }

  fun startInAppListening(lang: AppLanguage) {
    if (isDisposedRef.value) return
    if (!hasMicPermission) {
      errorHint = strings.voiceDialogMicPermNeeded
      return
    }
    if (!inAppSupported) {
      errorHint = strings.voiceScreenServiceUnavailable
      return
    }

    errorHint = null
    destroyRecognizer()

    val recognizer =
      try {
        SpeechRecognizer.createSpeechRecognizer(appContext)
      } catch (_: Throwable) {
        null
      }
    if (recognizer == null) {
      errorHint = strings.voiceScreenServiceUnavailable
      return
    }

    val attached =
      try {
        recognizer.setRecognitionListener(
          object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
              postIfActive {
                isListening = true
                errorHint = null
              }
            }

            override fun onBeginningOfSpeech() {
              postIfActive { isListening = true }
            }

            override fun onRmsChanged(rmsdB: Float) {
              postIfActive {
                rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
              }
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
              postIfActive {
                isListening = false
                rmsLevel = 0f
              }
            }

            override fun onError(error: Int) {
              postIfActive {
                isListening = false
                rmsLevel = 0f
                if (error != SpeechRecognizer.ERROR_CLIENT) {
                  errorHint =
                    when (error) {
                      SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        strings.voiceDialogMicPermNeeded
                      SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> strings.voiceDialogRetryMicBtn
                      else -> strings.voiceDialogErrorHint
                    }
                }
              }
            }

            override fun onResults(results: Bundle?) {
              postIfActive {
                isListening = false
                rmsLevel = 0f
                val best =
                  results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (best.isNotEmpty()) {
                  spokenText = best
                  errorHint = null
                } else {
                  errorHint = strings.voiceDialogErrorHint
                }
              }
            }

            override fun onPartialResults(partialResults: Bundle?) {
              postIfActive {
                val partial =
                  partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotEmpty()) {
                  spokenText = partial
                }
              }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
          }
        )
        true
      } catch (_: Throwable) {
        false
      }

    if (!attached) {
      runCatching { recognizer.destroy() }
      errorHint = strings.voiceScreenServiceUnavailable
      return
    }

    recognizerHolder.value = recognizer
    val intent =
      VoiceTaskParser.createSpeechIntent(lang, title).apply {
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
      }
    try {
      isListening = true
      recognizer.startListening(intent)
    } catch (_: Throwable) {
      destroyRecognizer()
      errorHint = strings.voiceScreenServiceUnavailable
    }
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
      if (isDisposedRef.value) return@rememberLauncherForActivityResult
      hasMicPermission = granted
      if (granted && inAppSupported) {
        startInAppListening(recognitionLang)
      } else if (!granted) {
        errorHint = strings.voiceDialogMicPermNeeded
      } else {
        errorHint = strings.voiceScreenServiceUnavailable
      }
    }

  fun requestMicPermissionSafely() {
    runCatching { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
      .onFailure { errorHint = strings.voiceDialogMicPermNeeded }
  }

  val systemSpeechLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
      if (isDisposedRef.value) return@rememberLauncherForActivityResult
      if (result.resultCode == Activity.RESULT_OK) {
        val spoken =
          result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
        if (spoken.isNotEmpty()) {
          spokenText = spoken
          errorHint = null
        }
      }
    }

  fun launchSystemSpeechSafely() {
    destroyRecognizer()
    val intent = VoiceTaskParser.createSpeechIntent(recognitionLang, title)
    val canHandle =
      runCatching { intent.resolveActivity(appContext.packageManager) != null }.getOrDefault(false)
    if (!canHandle) {
      errorHint = strings.voiceScreenServiceUnavailable
      return
    }
    try {
      systemSpeechLauncher.launch(intent)
    } catch (_: ActivityNotFoundException) {
      errorHint = strings.voiceScreenServiceUnavailable
    } catch (_: SecurityException) {
      errorHint = strings.voiceDialogMicPermNeeded
    } catch (_: Throwable) {
      errorHint = strings.voiceScreenServiceUnavailable
    }
  }

  fun handleClose() {
    destroyRecognizer()
    onClose()
  }

  BackHandler(enabled = !showHelpSheet) { handleClose() }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
        destroyRecognizer()
      } else if (event == Lifecycle.Event.ON_RESUME) {
        hasMicPermission =
          runCatching {
              ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            }
            .getOrDefault(false)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      isDisposedRef.value = true
      lifecycleOwner.lifecycle.removeObserver(observer)
      mainHandler.removeCallbacksAndMessages(null)
      destroyRecognizer(updateUiState = false)
    }
  }

  val parsedPreview =
    remember(spokenText, parseSchedulePreview) {
      if (parseSchedulePreview && spokenText.isNotBlank()) {
        runCatching { VoiceTaskParser.parseSpokenTask(spokenText) }.getOrNull()
      } else {
        null
      }
    }
  val scheduleFmt =
    remember(recognitionLang) {
      runCatching { SimpleDateFormat("dd MMM • h:mm a", recognitionLang.toLocale()) }
        .getOrElse { SimpleDateFormat("dd MMM • h:mm a", Locale.ENGLISH) }
    }

  val smoothRms by
    animateFloatAsState(
      targetValue = if (isListening) rmsLevel else 0f,
      animationSpec = tween(durationMillis = 120),
      label = "voice_rms_smooth",
    )
  val pulseTransition = rememberInfiniteTransition(label = "voice_screen_pulse")
  val micPulse by
    pulseTransition.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.15f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 840, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "voice_mic_pulse",
    )

  Surface(
    color = MaterialTheme.colorScheme.background,
    modifier =
      Modifier.fillMaxSize()
        .testTag("voice_recording_screen"),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .threeDAuraBackdrop(isDark = isDark)
    ) {
    Column(
      modifier = Modifier.fillMaxSize().systemBarsPadding(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Navigation Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = ::handleClose,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_screen_back_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.closeBtn,
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }

        Column(
          modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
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

        IconButton(
          onClick = {
            stopListeningInternal()
            showHelpSheet = true
          },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_screen_help_btn"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
            contentDescription = strings.voiceHelpIconDesc,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Main scrollable body
      Column(
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Language Selector Pills (Marathi / English, plus Hindi if active)
        val langOptions = remember(initialLanguage) {
          if (initialLanguage == AppLanguage.HINDI) {
            listOf(AppLanguage.MARATHI, AppLanguage.ENGLISH, AppLanguage.HINDI)
          } else {
            listOf(AppLanguage.MARATHI, AppLanguage.ENGLISH)
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        ) {
          langOptions.forEach { langOption ->
            val selected = recognitionLang == langOption
            ThreeDSoftPill(
              onClick = {
                recognitionLang = langOption
                if (isListening) {
                  startInAppListening(langOption)
                }
              },
              selected = selected,
              modifier = Modifier.weight(1f).testTag("voice_lang_${langOption.code}"),
            ) {
              Text(
                text = langOption.nativeDisplayName(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              )
            }
          }
        }

        // Animated Waveform Visualizer Card
        ThreeDCardSurface(
          shape = RoundedCornerShape(28.dp),
          accentColor = if (isListening) CoralAccentEnd else MaterialTheme.colorScheme.primary,
          highlighted = isListening,
          elevation = if (isListening) 8.dp else 3.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            AnimatedVisibility(visible = isListening, enter = fadeIn(), exit = fadeOut()) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = CoralAccentEnd.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, CoralAccentEnd.copy(alpha = 0.4f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(8.dp)
                        .clip(CircleShape)
                        .background(CoralAccentEnd)
                  )
                  Text(
                    text = strings.voiceScreenRecordingBadge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CoralAccentEnd,
                  )
                }
              }
            }

            VoiceWaveformVisualizer(
              isListening = isListening,
              rmsLevel = smoothRms,
              modifier =
                Modifier.fillMaxWidth()
                  .height(104.dp)
                  .testTag("voice_waveform_visualizer"),
            )

            Text(
              text =
                when {
                  !hasMicPermission -> strings.voiceDialogMicPermNeeded
                  isListening -> strings.voiceDialogListening
                  errorHint != null -> errorHint.orEmpty()
                  else -> strings.voiceScreenReadyHint
                },
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color =
                when {
                  !hasMicPermission || errorHint != null -> MaterialTheme.colorScheme.error
                  isListening -> MaterialTheme.colorScheme.secondary
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
              textAlign = TextAlign.Center,
            )
          }
        }

        // Large Central 3D Mic Record / Stop Orb
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.size(124.dp),
        ) {
          if (isListening) {
            Box(
              modifier =
                Modifier.size(116.dp)
                  .scale(micPulse + smoothRms * 0.14f)
                  .clip(CircleShape)
                  .background(CoralAccentStart.copy(alpha = 0.20f))
            )
            Box(
              modifier =
                Modifier.size(96.dp)
                  .scale(1f + smoothRms * 0.18f)
                  .clip(CircleShape)
                  .background(CoralAccentEnd.copy(alpha = 0.26f))
            )
          }

          ThreeDPushSurface(
            onClick = {
              keyboardController?.hide()
              focusManager.clearFocus()
              when {
                !hasMicPermission -> requestMicPermissionSafely()
                isListening -> stopListeningInternal()
                inAppSupported -> startInAppListening(recognitionLang)
                else -> launchSystemSpeechSafely()
              }
            },
            shape = CircleShape,
            cornerRadius = 999.dp,
            topColor = if (isListening) CoralAccentStart else HeroStartLight,
            midColor = if (isListening) CoralAccentEnd else HeroMidLight,
            deepColor = if (isListening) CoralAccentEnd else HeroEndLight,
            ledgeColor = CoralLedgeDeep,
            elevation = if (isListening) 12.dp else 8.dp,
            modifier = Modifier.size(84.dp).testTag("voice_screen_mic_orb"),
          ) {
            Box(modifier = Modifier.size(80.dp), contentAlignment = Alignment.Center) {
              Icon(
                imageVector =
                  when {
                    isListening -> Icons.Rounded.Stop
                    hasMicPermission -> Icons.Rounded.Mic
                    else -> Icons.Rounded.MicNone
                  },
                contentDescription = strings.speakFabLabel,
                tint = Color.White,
                modifier = Modifier.size(36.dp),
              )
            }
          }
        }

        // Secondary Mic Actions Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        ) {
          if (!hasMicPermission) {
            Button(
              onClick = { requestMicPermissionSafely() },
              shape = RoundedCornerShape(999.dp),
              contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_grant_mic_btn"),
            ) {
              Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.voiceDialogGrantMicBtn, maxLines = 1)
            }
          } else if (inAppSupported) {
            OutlinedButton(
              onClick = { startInAppListening(recognitionLang) },
              shape = RoundedCornerShape(999.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_retry_mic_btn"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.voiceDialogRetryMicBtn, maxLines = 1)
            }
          }

          OutlinedButton(
            onClick = { launchSystemSpeechSafely() },
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_system_mic_btn"),
          ) {
            Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(strings.voiceDialogSystemMicBtn, maxLines = 1)
          }
        }

        // Editable Transcript Box
        OutlinedTextField(
          value = spokenText,
          onValueChange = {
            spokenText = it
            errorHint = null
          },
          placeholder = {
            Text(
              text = strings.voiceDialogInputHint,
              style = MaterialTheme.typography.bodySmall,
            )
          },
          minLines = 2,
          maxLines = 4,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
          keyboardActions =
            KeyboardActions(
              onDone = {
                keyboardController?.hide()
                focusManager.clearFocus()
              }
            ),
          trailingIcon = {
            if (spokenText.isNotEmpty()) {
              IconButton(
                onClick = { spokenText = "" },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
              }
            }
          },
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth().testTag("voice_transcript_input"),
        )

        // Real-time Parsed Task & Exact Time Preview Card
        if (parseSchedulePreview && spokenText.isNotBlank() && parsedPreview != null) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color =
              if (parsedPreview.triggerAtMillis != null) {
                MaterialTheme.colorScheme.primaryContainer
              } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
              },
            border =
              BorderStroke(
                width = 1.dp,
                color =
                  if (parsedPreview.triggerAtMillis != null) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                  } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                  },
              ),
            modifier = Modifier.fillMaxWidth().testTag("voice_parsed_preview_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint =
                  if (parsedPreview.triggerAtMillis != null) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = "${strings.voiceScreenParsedTitleLabel}: ${parsedPreview.title}",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (parsedPreview.triggerAtMillis != null) {
                      MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    if (parsedPreview.triggerAtMillis != null) {
                      "${strings.voiceScreenParsedTimeLabel}: ${
                        runCatching { scheduleFmt.format(Date(parsedPreview.triggerAtMillis)) }
                          .getOrDefault("")
                      }"
                    } else {
                      strings.voiceScreenNoTimeHint
                    },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color =
                    if (parsedPreview.triggerAtMillis != null) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Quick Tap-to-Try Examples
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = strings.voiceScreenQuickExamplesLabel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = strings.voiceHelpTitle,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(8.dp))
                  .clickable {
                    stopListeningInternal()
                    showHelpSheet = true
                  }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("voice_screen_view_all_help"),
            )
          }

          val quickPhrases =
            remember(recognitionLang) {
              if (recognitionLang == AppLanguage.ENGLISH) {
                listOf("Medicine at 7:30 am", "Call client in 15 minutes")
              } else {
                listOf("सकाळी ७ वाजता औषध घ्या", "१० मिनिटांनी पाणी प्या")
              }
            }
          quickPhrases.forEachIndexed { idx, phrase ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
              modifier =
                Modifier.fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable {
                    stopListeningInternal()
                    spokenText = phrase
                    errorHint = null
                  }
                  .testTag("voice_quick_example_$idx"),
            ) {
              Text(
                text = "\"$phrase\"",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
      }

      // Anchored Bottom Action Bar
      val canConfirm = spokenText.trim().isNotEmpty()
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ThreeDSoftPill(
          onClick = ::handleClose,
          selected = false,
          shape = RoundedCornerShape(16.dp),
          cornerRadius = 16.dp,
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = strings.cancel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = 13.dp),
          )
        }

        ThreeDPushSurface(
          onClick = {
            destroyRecognizer()
            onConfirmText(spokenText.trim())
          },
          enabled = canConfirm,
          fillWidth = true,
          shape = RoundedCornerShape(16.dp),
          cornerRadius = 16.dp,
          topColor = Azure3DTop,
          midColor = Azure3DMid,
          deepColor = Azure3DDeep,
          ledgeColor = HeroStartLight,
          elevation = 8.dp,
          modifier = Modifier.weight(1.8f).testTag("voice_confirm_text_btn"),
        ) {
          Row(
            modifier = Modifier.padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = if (canConfirm) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
              text = strings.voiceDialogUseTextBtn,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = if (canConfirm) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }

    // In-window Voice Command Help Sheet overlay (no nested ModalBottomSheet/Dialog window)
    if (showHelpSheet) {
      VoiceCommandHelpSheet(
        language = recognitionLang,
        strings = strings,
        onDismiss = { showHelpSheet = false },
        onSelectPhrase = { phrase ->
          stopListeningInternal()
          spokenText = phrase
          errorHint = null
          showHelpSheet = false
        },
      )
    }
  }
  }
}

/**
 * Smooth 28-bar symmetrical animated waveform visualizer reacting live to speech RMS levels
 * while recording and breathing gently while idle.
 */
@Composable
private fun VoiceWaveformVisualizer(
  isListening: Boolean,
  rmsLevel: Float,
  modifier: Modifier = Modifier,
) {
  val waveTransition = rememberInfiniteTransition(label = "voice_waveform_phase")
  val phase by
    waveTransition.animateFloat(
      initialValue = 0f,
      targetValue = (2f * Math.PI).toFloat(),
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = if (isListening) 950 else 2800, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "voice_wave_radians",
    )

  val activeBrush = remember {
    Brush.horizontalGradient(
      colors = listOf(HeroStartLight, CoralAccentStart, GoldGlow, HeroMidLight, HeroEndLight)
    )
  }
  val idleBrush = remember {
    Brush.horizontalGradient(
      colors =
        listOf(
          HeroStartLight.copy(alpha = 0.42f),
          HeroMidLight.copy(alpha = 0.56f),
          HeroEndLight.copy(alpha = 0.42f),
        )
    )
  }

  Canvas(modifier = modifier) {
    val barCount = 28
    val gapPx = size.width / (barCount * 2.15f)
    val barWidth = (size.width - gapPx * (barCount - 1)) / barCount
    val centerY = size.height / 2f
    val maxBarHeight = size.height * 0.90f
    val minBarHeight = size.height * 0.14f

    for (i in 0 until barCount) {
      val normIndex = i.toFloat() / (barCount - 1)
      val distFromCenter = abs(normIndex - 0.5f) * 2f // 0 at center, 1 at edges
      val envelope = (1f - distFromCenter * 0.68f).coerceIn(0.28f, 1f)

      val harmonic =
        (sin(phase + i * 0.58f).toFloat() * 0.5f + 0.5f) * 0.65f +
          (sin(phase * 1.7f - i * 0.35f).toFloat() * 0.5f + 0.5f) * 0.35f

      val amplitude =
        if (isListening) {
          val liveBoost = 0.28f + rmsLevel.coerceIn(0f, 1f) * 0.72f
          (harmonic * liveBoost * envelope).coerceIn(0.16f, 1f)
        } else {
          (0.16f + harmonic * 0.20f * envelope).coerceIn(0.12f, 0.38f)
        }

      val barHeight = minBarHeight + (maxBarHeight - minBarHeight) * amplitude
      val x = i * (barWidth + gapPx)
      val topY = centerY - barHeight / 2f

      drawRoundRect(
        brush = if (isListening) activeBrush else idleBrush,
        topLeft = Offset(x, topY),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
      )
    }
  }
}
