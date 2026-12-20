package com.example.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage

/**
 * Full-screen Dialog wrapper delegating to [VoiceRecordingScreen] so existing callers like
 * [AddTaskSheet] get the dedicated waveform voice studio and safe in-window help sheet.
 */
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
  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
      ),
  ) {
    VoiceRecordingScreen(
      title = title,
      subtitle = subtitle,
      initialLanguage = initialLanguage,
      strings = strings,
      parseSchedulePreview = parseSchedulePreview,
      onClose = onDismiss,
      onConfirmText = onConfirmText,
    )
  }
}
