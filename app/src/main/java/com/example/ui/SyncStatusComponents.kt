package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BackgroundSyncState
import com.example.data.BackgroundSyncStatus
import com.example.data.SyncSettings
import com.example.ui.theme.SwarVelSpacing
import com.example.ui.theme.swarVelColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SheetSyncVisualState {
  NOT_LINKED,
  SYNCED,
  PENDING,
  FAILED,
  UNAUTHORIZED,
}

fun resolveSheetSyncVisualState(
  settings: SyncSettings,
  pendingSyncCount: Int,
  backgroundSyncState: BackgroundSyncState,
): SheetSyncVisualState {
  if (settings.sheetWebAppUrl.isBlank()) return SheetSyncVisualState.NOT_LINKED
  val statusLower = settings.lastSyncStatus.lowercase(Locale.ROOT)
  val isUnauthorized =
    statusLower.contains("unauthorized") ||
      statusLower.contains("401") ||
      statusLower.contains("403") ||
      (statusLower.contains("token") &&
        (statusLower.contains("invalid") ||
          statusLower.contains("check") ||
          statusLower.contains("fail") ||
          statusLower.contains("error")))
  if (isUnauthorized) return SheetSyncVisualState.UNAUTHORIZED

  val isFailed =
    backgroundSyncState.status == BackgroundSyncStatus.FAILED ||
      (statusLower.isNotBlank() &&
        !statusLower.startsWith("synced") &&
        !statusLower.startsWith("local mode"))
  if (isFailed) return SheetSyncVisualState.FAILED

  if (
    pendingSyncCount > 0 ||
      backgroundSyncState.status == BackgroundSyncStatus.QUEUED ||
      backgroundSyncState.status == BackgroundSyncStatus.RUNNING
  ) {
    return SheetSyncVisualState.PENDING
  }
  return SheetSyncVisualState.SYNCED
}

private data class SyncStateStyle(
  val state: SheetSyncVisualState,
  val icon: ImageVector,
  val title: String,
  val containerColor: Color,
  val contentColor: Color,
  val borderColor: Color,
)

@Composable
private fun rememberSyncStateStyle(
  state: SheetSyncVisualState,
  strings: UiStrings,
): SyncStateStyle {
  val semantic = MaterialTheme.swarVelColors
  val scheme = MaterialTheme.colorScheme
  return when (state) {
    SheetSyncVisualState.NOT_LINKED ->
      SyncStateStyle(
        state = state,
        icon = Icons.Rounded.LinkOff,
        title = strings.syncStateNotLinked,
        containerColor = scheme.surfaceVariant,
        contentColor = scheme.onSurfaceVariant,
        borderColor = scheme.outline,
      )
    SheetSyncVisualState.SYNCED ->
      SyncStateStyle(
        state = state,
        icon = Icons.Rounded.CloudDone,
        title = strings.syncStateSynced,
        containerColor = semantic.successContainer,
        contentColor = semantic.onSuccessContainer,
        borderColor = semantic.success.copy(alpha = 0.55f),
      )
    SheetSyncVisualState.PENDING ->
      SyncStateStyle(
        state = state,
        icon = Icons.Rounded.CloudUpload,
        title = strings.syncStatePending,
        containerColor = semantic.warningContainer,
        contentColor = semantic.onWarningContainer,
        borderColor = semantic.warning.copy(alpha = 0.55f),
      )
    SheetSyncVisualState.FAILED ->
      SyncStateStyle(
        state = state,
        icon = Icons.Rounded.CloudOff,
        title = strings.syncStateFailed,
        containerColor = scheme.errorContainer,
        contentColor = scheme.onErrorContainer,
        borderColor = scheme.error.copy(alpha = 0.65f),
      )
    SheetSyncVisualState.UNAUTHORIZED ->
      SyncStateStyle(
        state = state,
        icon = Icons.Rounded.Lock,
        title = strings.syncStateUnauthorized,
        containerColor = scheme.errorContainer,
        contentColor = scheme.onErrorContainer,
        borderColor = scheme.error.copy(alpha = 0.75f),
      )
  }
}

fun formatSyncTimeLabel(timestampMillis: Long, language: AppLanguage): String? {
  if (timestampMillis <= 0L) return null
  val formatter = SimpleDateFormat("dd MMM, hh:mm a", language.toLocale())
  return formatter.format(Date(timestampMillis))
}

@Composable
fun SyncStatusBadgeChip(
  settings: SyncSettings,
  pendingSyncCount: Int,
  backgroundSyncState: BackgroundSyncState,
  isSyncing: Boolean,
  strings: UiStrings,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state =
    remember(settings.sheetWebAppUrl, settings.lastSyncStatus, pendingSyncCount, backgroundSyncState) {
      resolveSheetSyncVisualState(settings, pendingSyncCount, backgroundSyncState)
    }
  val style = rememberSyncStateStyle(state, strings)
  val formattedTime =
    remember(settings.lastSyncMillis, settings.language) {
      formatSyncTimeLabel(settings.lastSyncMillis, settings.language)
    }

  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
    color = style.containerColor,
    contentColor = style.contentColor,
    border = BorderStroke(1.dp, style.borderColor),
    modifier = modifier.minimumInteractiveComponentSize().testTag("dashboard_sync_status_chip"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (isSyncing) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          strokeWidth = 2.dp,
          color = style.contentColor,
        )
      } else {
        Icon(
          imageVector = style.icon,
          contentDescription = null,
          tint = style.contentColor,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(modifier = Modifier.weight(1f, fill = false)) {
        val headline =
          when {
            state == SheetSyncVisualState.NOT_LINKED ->
              "${style.title} • ${strings.syncDashboardChipNotLinked}"
            state == SheetSyncVisualState.PENDING && pendingSyncCount > 0 ->
              "${style.title} ($pendingSyncCount)"
            else -> style.title
          }
        Text(
          text = headline,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = style.contentColor,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        val subLine =
          when {
            (state == SheetSyncVisualState.FAILED || state == SheetSyncVisualState.UNAUTHORIZED) &&
              settings.lastSyncStatus.isNotBlank() -> settings.lastSyncStatus
            state != SheetSyncVisualState.NOT_LINKED && formattedTime != null ->
              strings.syncLastSyncedAt(formattedTime)
            state != SheetSyncVisualState.NOT_LINKED -> strings.syncNeverSyncedLabel
            else -> null
          }
        if (!subLine.isNullOrBlank()) {
          Text(
            text = subLine,
            style = MaterialTheme.typography.labelSmall,
            color = style.contentColor.copy(alpha = 0.88f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyncStatusDetailCard(
  settings: SyncSettings,
  pendingSyncCount: Int,
  backgroundSyncState: BackgroundSyncState,
  isSyncing: Boolean,
  strings: UiStrings,
  onRetrySync: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val state =
    remember(settings.sheetWebAppUrl, settings.lastSyncStatus, pendingSyncCount, backgroundSyncState) {
      resolveSheetSyncVisualState(settings, pendingSyncCount, backgroundSyncState)
    }
  val style = rememberSyncStateStyle(state, strings)
  val formattedTime =
    remember(settings.lastSyncMillis, settings.language) {
      formatSyncTimeLabel(settings.lastSyncMillis, settings.language)
    }

  val workerLine =
    when {
      backgroundSyncState.status == BackgroundSyncStatus.RUNNING -> strings.backupInProgressLabel
      backgroundSyncState.status == BackgroundSyncStatus.QUEUED -> strings.backupQueuedLabel
      backgroundSyncState.status == BackgroundSyncStatus.FAILED -> strings.backupRetryQueuedLabel
      settings.sheetWebAppUrl.isNotBlank() && settings.autoSyncEnabled -> strings.backupWorkerActiveLabel
      else -> strings.backupWorkerPausedLabel
    }
  val queueLine =
    if (pendingSyncCount > 0) strings.pendingBackupLabel(pendingSyncCount)
    else strings.allBackedUpLabel

  Surface(
    shape = RoundedCornerShape(SwarVelSpacing.warmCardRadius),
    color = style.containerColor,
    contentColor = style.contentColor,
    border = BorderStroke(1.dp, style.borderColor),
    modifier = modifier.fillMaxWidth().testTag("workmanager_status_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(SwarVelSpacing.cardPadding),
      verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.sm),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (isSyncing) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.2.dp,
            color = style.contentColor,
          )
        } else {
          Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.contentColor,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = style.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = style.contentColor,
          )
          Text(
            text = workerLine,
            style = MaterialTheme.typography.bodySmall,
            color = style.contentColor.copy(alpha = 0.88f),
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SwarVelSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.xs),
      ) {
        Surface(
          shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
          color = style.contentColor.copy(alpha = 0.12f),
        ) {
          Text(
            text = queueLine,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = style.contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        if (state != SheetSyncVisualState.NOT_LINKED) {
          Surface(
            shape = RoundedCornerShape(SwarVelSpacing.pillRadius),
            color = style.contentColor.copy(alpha = 0.12f),
          ) {
            Text(
              text =
                formattedTime?.let { strings.syncLastSyncedAt(it) } ?: strings.syncNeverSyncedLabel,
              style = MaterialTheme.typography.labelMedium,
              color = style.contentColor,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      if (settings.lastSyncStatus.isNotBlank()) {
        Text(
          text = settings.lastSyncStatus,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          color = style.contentColor,
        )
      }

      val showRetry =
        onRetrySync != null &&
          settings.sheetWebAppUrl.isNotBlank() &&
          !isSyncing &&
          (state == SheetSyncVisualState.FAILED ||
            state == SheetSyncVisualState.UNAUTHORIZED ||
            pendingSyncCount > 0)
      if (showRetry) {
        FilledTonalButton(
          onClick = onRetrySync!!,
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = MaterialTheme.colorScheme.surface,
              contentColor = MaterialTheme.colorScheme.onSurface,
            ),
          modifier = Modifier.heightIn(min = SwarVelSpacing.minTouchTarget).testTag("sync_retry_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = strings.syncRetryBtn,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}
