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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicNone
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.alarm.VoiceTaskParser
import com.example.data.AppLanguage
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.threeDTopGloss
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun VoiceTaskCaptureDialog(
  title: String,
  subtitle: String,
  initialLanguage: AppLanguage,
  strings: UiStrings,
  parseSchedulePreview: Boolean = true,
  onDismiss: () -> Unit,
  onConfirmText: (String) -> Unit,
) {
  val context = LocalContext.current
  val appContext = remember(context) { context.applicationContext ?: context }
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val mainHandler = remember { Handler(Looper.getMainLooper()) }
  val isDisposedRef = remember { mutableStateOf(false) }

  var recognitionLang by remember(initialLanguage) { mutableStateOf(initialLanguage) }
  var spokenText by remember { mutableStateOf("") }
  var isListening by remember { mutableStateOf(false) }
  var rmsLevel by remember { mutableFloatStateOf(0f) }
  var errorHint by remember { mutableStateOf<String?>(null) }

  var hasMicPermission by remember {
    mutableStateOf(
      runCatching {
          ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        }
        .getOrDefault(false)
    )
  }

  val inAppSupported = remember {
    runCatching { SpeechRecognizer.isRecognitionAvailable(appContext) }
      .recoverCatching { SpeechRecognizer.isRecognitionAvailable(context) }
      .getOrDefault(false)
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
      errorHint = strings.voiceNotSupportedMsg
      return
    }

    errorHint = null
    destroyRecognizer()

    val recognizer =
      runCatching { SpeechRecognizer.createSpeechRecognizer(appContext) }
        .recoverCatching { SpeechRecognizer.createSpeechRecognizer(context) }
        .getOrNull()
    if (recognizer == null) {
      errorHint = strings.voiceNotSupportedMsg
      return
    }

    val listenerAttached =
      runCatching {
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
                postIfActive { rmsLevel = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f) }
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
                      if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        strings.voiceDialogMicPermNeeded
                      } else {
                        strings.voiceDialogErrorHint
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
        }
        .isSuccess

    if (!listenerAttached) {
      runCatching { recognizer.destroy() }
      errorHint = strings.voiceNotSupportedMsg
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
      errorHint = strings.voiceDialogErrorHint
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
      }
    }

  fun requestMicPermissionSafely() {
    runCatching { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
      .onFailure {
        errorHint = strings.voiceDialogMicPermNeeded
      }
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

  fun launchSystemSpeechDialog() {
    stopListeningInternal()
    val intent = VoiceTaskParser.createSpeechIntent(recognitionLang, title)
    val canHandle =
      runCatching { intent.resolveActivity(context.packageManager) != null }
        .getOrDefault(true)
    if (!canHandle) {
      errorHint = strings.voiceNotSupportedMsg
      return
    }
    try {
      systemSpeechLauncher.launch(intent)
    } catch (_: ActivityNotFoundException) {
      errorHint = strings.voiceNotSupportedMsg
    } catch (_: SecurityException) {
      errorHint = strings.voiceDialogMicPermNeeded
    } catch (_: Throwable) {
      errorHint = strings.voiceNotSupportedMsg
    }
  }

  LaunchedEffect(Unit) {
    // Allow the Dialog window to attach cleanly before starting SpeechRecognizer.
    delay(220L)
    if (!isDisposedRef.value && hasMicPermission && inAppSupported) {
      startInAppListening(recognitionLang)
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      isDisposedRef.value = true
      mainHandler.removeCallbacksAndMessages(null)
      destroyRecognizer(updateUiState = false)
    }
  }

  val parsedPreview =
    remember(spokenText, parseSchedulePreview) {
      if (parseSchedulePreview && spokenText.isNotBlank()) {
        VoiceTaskParser.parseSpokenTask(spokenText)
      } else {
        null
      }
    }
  val scheduleFmt = remember(recognitionLang) {
    SimpleDateFormat("dd MMM • h:mm a", recognitionLang.toLocale())
  }

  val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
  val idlePulse by
    pulseTransition.animateFloat(
      initialValue = 1.0f,
      targetValue = 1.18f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 760, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "voice_pulse_scale",
    )
  val animatedRmsScale by
    animateFloatAsState(
      targetValue = if (isListening) (1.0f + rmsLevel * 0.24f) else 1.0f,
      animationSpec = tween(durationMillis = 120),
      label = "voice_rms_scale",
    )

  Dialog(
    onDismissRequest = {
      destroyRecognizer()
      onDismiss()
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ThreeDCardSurface(
      shape = RoundedCornerShape(28.dp),
      accentColor = if (isListening) CoralAccentEnd else MaterialTheme.colorScheme.primary,
      highlighted = true,
      elevation = 14.dp,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 20.dp)
          .widthIn(max = 460.dp)
          .testTag("voice_capture_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .threeDTopGloss(cornerRadius = 28.dp, topAlpha = 0.22f)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header row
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
              cornerRadius = 13.dp,
              topColor = CoralAccentStart,
              bottomColor = CoralAccentEnd,
              ledgeColor = CoralLedgeDeep,
            ) {
              Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Column {
              Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          IconButton(
            onClick = {
              destroyRecognizer()
              onDismiss()
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_dialog_close_btn"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.closeBtn,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // 3D Language pills for speech recognition
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
          AppLanguage.entries.forEach { langOption ->
            val selected = recognitionLang == langOption
            ThreeDSoftPill(
              onClick = {
                recognitionLang = langOption
                if (hasMicPermission && inAppSupported) {
                  startInAppListening(langOption)
                }
              },
              selected = selected,
              modifier = Modifier.testTag("voice_lang_${langOption.code}"),
            ) {
              Text(
                text = langOption.nativeDisplayName(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
              )
            }
          }
        }

        // Central 3D Glowing Mic Orb
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(vertical = 6.dp).size(116.dp),
        ) {
          if (isListening) {
            Box(
              modifier =
                Modifier.size(108.dp)
                  .scale(idlePulse * animatedRmsScale)
                  .clip(CircleShape)
                  .background(CoralAccentStart.copy(alpha = 0.22f))
            )
            Box(
              modifier =
                Modifier.size(90.dp)
                  .scale(animatedRmsScale)
                  .clip(CircleShape)
                  .background(CoralAccentEnd.copy(alpha = 0.28f))
            )
          }

          ThreeDPushSurface(
            onClick = {
              keyboardController?.hide()
              focusManager.clearFocus()
              if (!hasMicPermission) {
                requestMicPermissionSafely()
              } else if (isListening) {
                stopListeningInternal()
              } else if (inAppSupported) {
                startInAppListening(recognitionLang)
              } else {
                launchSystemSpeechDialog()
              }
            },
            shape = CircleShape,
            cornerRadius = 999.dp,
            topColor = if (isListening) CoralAccentStart else Azure3DTop,
            midColor = if (isListening) CoralAccentEnd else Azure3DMid,
            deepColor = if (isListening) CoralAccentEnd else CoralSecondary,
            ledgeColor = if (isListening) CoralLedgeDeep else HeroStartLight,
            elevation = if (isListening) 14.dp else 9.dp,
            ledgeHeight = 4.dp,
            modifier = Modifier.size(78.dp).testTag("voice_dialog_mic_orb"),
          ) {
            Box(
              modifier = Modifier.size(74.dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector =
                  when {
                    isListening -> Icons.Rounded.GraphicEq
                    hasMicPermission -> Icons.Rounded.Mic
                    else -> Icons.Rounded.MicNone
                  },
                contentDescription = strings.speakFabLabel,
                tint = Color.White,
                modifier = Modifier.size(34.dp),
              )
            }
          }
        }

        // Live listening / instruction pill
        Text(
          text =
            when {
              !hasMicPermission -> strings.voiceDialogMicPermNeeded
              isListening -> strings.voiceDialogListening
              errorHint != null -> errorHint.orEmpty()
              else -> strings.voiceDialogTapToSpeak
            },
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color =
            when {
              !hasMicPermission || errorHint != null -> MaterialTheme.colorScheme.error
              isListening -> MaterialTheme.colorScheme.secondary
              else -> MaterialTheme.colorScheme.onSurface
            },
          textAlign = TextAlign.Center,
        )

        // Grant permission or Retry / System mic action buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
          if (!hasMicPermission) {
            Button(
              onClick = { requestMicPermissionSafely() },
              shape = RoundedCornerShape(999.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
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
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_retry_mic_btn"),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(5.dp))
              Text(strings.voiceDialogRetryMicBtn, maxLines = 1)
            }
          }

          OutlinedButton(
            onClick = { launchSystemSpeechDialog() },
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("voice_system_mic_btn"),
          ) {
            Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(strings.voiceDialogSystemMicBtn, maxLines = 1)
          }
        }

        // Editable transcript box (works seamlessly with voice OR Gboard mic OR typing)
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
          singleLine = false,
          minLines = 2,
          maxLines = 3,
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
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().testTag("voice_transcript_input"),
        )

        // Detected schedule pill preview
        if (parsedPreview != null && parsedPreview.triggerAtMillis != null) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text =
                  strings.voiceDialogDetectedSchedule(
                    scheduleFmt.format(Date(parsedPreview.triggerAtMillis))
                  ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }
        }

        // Bottom Cancel + 3D Extruded Use Spoken Text row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ThreeDSoftPill(
            onClick = {
              destroyRecognizer()
              onDismiss()
            },
            selected = false,
            shape = RoundedCornerShape(14.dp),
            cornerRadius = 14.dp,
            modifier = Modifier.weight(1f),
          ) {
            Text(
              text = strings.cancel,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(vertical = 12.dp),
            )
          }

          val canConfirm = spokenText.trim().isNotEmpty()
          ThreeDPushSurface(
            onClick = {
              destroyRecognizer()
              onConfirmText(spokenText.trim())
            },
            enabled = canConfirm,
            fillWidth = true,
            shape = RoundedCornerShape(14.dp),
            cornerRadius = 14.dp,
            topColor = Azure3DTop,
            midColor = Azure3DMid,
            deepColor = Azure3DDeep,
            ledgeColor = HeroStartLight,
            elevation = 8.dp,
            ledgeHeight = 3.5.dp,
            modifier = Modifier.weight(1.7f).testTag("voice_confirm_text_btn"),
          ) {
            Row(
              modifier = Modifier.padding(vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (canConfirm) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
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
    }
  }
}
