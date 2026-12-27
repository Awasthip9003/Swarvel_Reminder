package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BackgroundSyncState
import com.example.data.SyncSettings
import com.example.network.GoogleSheetApi
import com.example.ui.theme.GoldGlow
import com.example.ui.theme.SwarVelSpacing
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.swarVelColors

@Composable
fun SheetSyncDialog(
  settings: SyncSettings,
  pendingSyncCount: Int = 0,
  backgroundSyncState: BackgroundSyncState = BackgroundSyncState(),
  isSyncing: Boolean = false,
  onDismiss: () -> Unit,
  onSaveAndSync: (webAppUrl: String, autoSyncEnabled: Boolean, syncToken: String) -> Unit,
  onRetrySync: () -> Unit = {},
  onCopiedMessage: (String) -> Unit,
) {
  val strings = AppStrings.forLanguage(settings.language)
  val semantic = MaterialTheme.swarVelColors
  var url by remember(settings.sheetWebAppUrl) { mutableStateOf(settings.sheetWebAppUrl) }
  var syncToken by remember(settings.sheetSyncToken) { mutableStateOf(settings.sheetSyncToken) }
  var showToken by remember { mutableStateOf(false) }
  var autoSync by remember(settings.autoSyncEnabled) { mutableStateOf(settings.autoSyncEnabled) }
  var showScript by remember { mutableStateOf(false) }
  val clipboardManager = LocalClipboardManager.current

  val isUrlWithoutToken = url.trim().isNotBlank() && syncToken.trim().isBlank()

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    ThreeDCardSurface(
      shape = RoundedCornerShape(SwarVelSpacing.xl),
      highlighted = true,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).widthIn(max = 460.dp),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(SwarVelSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.md),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(SwarVelSpacing.md),
        ) {
          ThreeDIconOrb(orbSize = 46.dp, cornerRadius = SwarVelSpacing.orbRadius) {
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
            modifier = Modifier.weight(1f),
          )
        }

        Text(
          text = strings.sheetDialogDesc,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SyncStatusDetailCard(
          settings = settings,
          pendingSyncCount = pendingSyncCount,
          backgroundSyncState = backgroundSyncState,
          isSyncing = isSyncing,
          strings = strings,
          onRetrySync = onRetrySync,
        )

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
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("sheet_url_input"),
        )

        OutlinedTextField(
          value = syncToken,
          onValueChange = { syncToken = it },
          label = { Text(strings.sheetTokenLabel) },
          placeholder = {
            Text(
              text = strings.sheetTokenPlaceholder,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Key,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          trailingIcon = {
            IconButton(
              onClick = { showToken = !showToken },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_sheet_token_visibility"),
            ) {
              Icon(
                imageVector = if (showToken) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = if (showToken) strings.sheetTokenHideDesc else strings.sheetTokenShowDesc,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
          supportingText = {
            Text(
              text = strings.sheetTokenHelper,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
          singleLine = true,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().testTag("sheet_token_input"),
        )

        if (isUrlWithoutToken) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = semantic.warningContainer,
            contentColor = semantic.onWarningContainer,
            border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth().testTag("sheet_token_missing_warning"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(SwarVelSpacing.md),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = semantic.onWarningContainer,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = strings.sheetTokenMissingWarning,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = semantic.onWarningContainer,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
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
          modifier = Modifier.fillMaxWidth().heightIn(min = SwarVelSpacing.minTouchTarget),
          shape = MaterialTheme.shapes.small,
        ) {
          Icon(
            imageVector = Icons.Rounded.Code,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (showScript) strings.hideCodeTemplate else strings.showCodeTemplate,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (showScript) {
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Column(modifier = Modifier.padding(SwarVelSpacing.md)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Code.gs (doGet + doPost)",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                TextButton(
                  onClick = {
                    clipboardManager.setText(AnnotatedString(GoogleSheetApi.APPS_SCRIPT_TEMPLATE))
                    onCopiedMessage(strings.msgCopiedScript)
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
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
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.heightIn(min = SwarVelSpacing.minTouchTarget),
          ) {
            Text(strings.cancel)
          }
          Spacer(Modifier.width(8.dp))
          ThreeDPushSurface(
            onClick = { onSaveAndSync(url, autoSync, syncToken) },
            shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
            modifier = Modifier.testTag("save_sheet_sync_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Sync,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = strings.saveAndSync,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }
  }
}
