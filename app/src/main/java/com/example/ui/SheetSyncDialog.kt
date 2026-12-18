package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BackgroundSyncState
import com.example.data.BackgroundSyncStatus
import com.example.data.SyncSettings
import com.example.network.GoogleSheetApi
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight

private val SheetSyncIconBrush = Brush.linearGradient(listOf(HeroStartLight, HeroMidLight))

@Composable
fun SheetSyncDialog(
  settings: SyncSettings,
  pendingSyncCount: Int = 0,
  backgroundSyncState: BackgroundSyncState = BackgroundSyncState(),
  onDismiss: () -> Unit,
  onSaveAndSync: (webAppUrl: String, autoSyncEnabled: Boolean) -> Unit,
  onCopiedMessage: (String) -> Unit,
) {
  val strings = AppStrings.forLanguage(settings.language)
  var url by remember(settings.sheetWebAppUrl) { mutableStateOf(settings.sheetWebAppUrl) }
  var autoSync by remember(settings.autoSyncEnabled) { mutableStateOf(settings.autoSyncEnabled) }
  var showScript by remember { mutableStateOf(false) }
  val clipboardManager = LocalClipboardManager.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).widthIn(max = 420.dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.size(44.dp)
                .clip(CircleShape)
                .background(SheetSyncIconBrush),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Sync,
              contentDescription = null,
              tint = GoldGlow,
              modifier = Modifier.size(22.dp),
            )
          }
          Text(
            text = strings.sheetDialogTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Text(
          text = strings.sheetDialogDesc,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // WorkManager Background Backup Status Summary
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
          modifier = Modifier.fillMaxWidth().testTag("workmanager_status_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val workerTitle =
              when {
                backgroundSyncState.status == BackgroundSyncStatus.RUNNING ->
                  strings.backupInProgressLabel
                backgroundSyncState.status == BackgroundSyncStatus.QUEUED ->
                  strings.backupQueuedLabel
                backgroundSyncState.status == BackgroundSyncStatus.FAILED ->
                  strings.backupRetryQueuedLabel
                settings.sheetWebAppUrl.isNotBlank() && settings.autoSyncEnabled ->
                  strings.backupWorkerActiveLabel
                else -> strings.backupWorkerPausedLabel
              }
            val queueLine =
              if (pendingSyncCount > 0) strings.pendingBackupLabel(pendingSyncCount)
              else strings.allBackedUpLabel

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector =
                  if (settings.sheetWebAppUrl.isNotBlank() && pendingSyncCount == 0)
                    Icons.Rounded.CloudDone
                  else Icons.Rounded.CloudQueue,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = workerTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
            Text(
              text = queueLine,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (settings.lastSyncStatus.isNotBlank()) {
              Text(
                text = settings.lastSyncStatus,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        OutlinedTextField(
          value = url,
          onValueChange = { url = it },
          label = { Text(strings.sheetUrlLabel) },
          placeholder = {
            Text(
              text = "https://script.google.com/.../exec",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("sheet_url_input"),
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.80f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = strings.autoSyncTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = strings.autoSyncDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = autoSync,
              onCheckedChange = { autoSync = it },
              modifier = Modifier.testTag("auto_sync_switch"),
            )
          }
        }

        OutlinedButton(
          onClick = { showScript = !showScript },
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Code,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (showScript) strings.hideCodeTemplate else strings.showCodeTemplate,
            maxLines = 1,
          )
        }

        if (showScript) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Code.gs (doGet + doPost)",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(GoogleSheetApi.APPS_SCRIPT_TEMPLATE))
                    onCopiedMessage(strings.msgCopiedScript)
                  }
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = strings.copyBtn,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(strings.copyBtn)
                }
              }
              Text(
                text = GoogleSheetApi.APPS_SCRIPT_TEMPLATE,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) { Text(strings.cancel) }
          Spacer(Modifier.width(8.dp))
          Button(
            onClick = { onSaveAndSync(url, autoSync) },
            modifier = Modifier.testTag("save_sheet_sync_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Sync,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(strings.saveAndSync)
          }
        }
      }
    }
  }
}
