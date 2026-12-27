package com.example.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BackgroundSyncState
import com.example.data.BackgroundSyncStatus
import com.example.data.MoneyLoanEntity
import com.example.ui.theme.SmaranTheme
import com.example.ui.theme.SwarVelSpacing

private const val SAMPLE_NOW_MILLIS = 1_760_000_000_000L

@Composable
private fun SyncStatusPreviewContent(language: AppLanguage, darkTheme: Boolean) {
  val strings = AppStrings.forLanguage(language)
  SmaranTheme(darkTheme = darkTheme) {
    Surface(color = MaterialTheme.colorScheme.background) {
      Column(
        modifier = Modifier.padding(SwarVelSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.md),
      ) {
        SwarVelBrandBadge(
          colorStyle = SwarVelColorStyle.SPECTRUM,
          onDarkOrHeroBackground = darkTheme,
          showPillBackdrop = true,
          contentDescription = strings.brandLogoSwitchDesc,
        )
        SwarVelColorPaletteSelector(
          selectedStyle = SwarVelColorStyle.SPECTRUM,
          onDarkOrHeroBackground = darkTheme,
          onSelectStyle = {},
          paletteLabel = strings.paletteStyleLabel,
        )
        SyncStatusBadgeChip(
          settings =
            com.example.data.SyncSettings(
              sheetWebAppUrl = "https://script.google.com/macros/s/demo/exec",
              lastSyncMillis = SAMPLE_NOW_MILLIS - 180_000L,
              language = language,
            ),
          pendingSyncCount = 2,
          backgroundSyncState = BackgroundSyncState(status = BackgroundSyncStatus.QUEUED),
          isSyncing = false,
          strings = strings,
          onClick = {},
        )
        SyncStatusDetailCard(
          settings =
            com.example.data.SyncSettings(
              sheetWebAppUrl = "https://script.google.com/macros/s/demo/exec",
              lastSyncMillis = SAMPLE_NOW_MILLIS - 3_600_000L,
              lastSyncStatus = "Unauthorized (401): check Apps Script sync token",
              language = language,
            ),
          pendingSyncCount = 1,
          backgroundSyncState = BackgroundSyncState(status = BackgroundSyncStatus.FAILED),
          isSyncing = false,
          strings = strings,
          onRetrySync = {},
        )
      }
    }
  }
}

@Preview(name = "Sync Status - Light EN", showBackground = true, locale = "en")
@Composable
private fun PreviewSyncStatusLightEn() {
  SyncStatusPreviewContent(language = AppLanguage.ENGLISH, darkTheme = false)
}

@Preview(
  name = "Sync Status - Dark MR",
  showBackground = true,
  locale = "mr",
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PreviewSyncStatusDarkMr() {
  SyncStatusPreviewContent(language = AppLanguage.MARATHI, darkTheme = true)
}

@Preview(name = "Sync Status - Light HI", showBackground = true, locale = "hi")
@Composable
private fun PreviewSyncStatusLightHi() {
  SyncStatusPreviewContent(language = AppLanguage.HINDI, darkTheme = false)
}

@Preview(name = "Sheet Sync Dialog - Warning Light EN", showBackground = true, locale = "en")
@Composable
private fun PreviewSheetSyncDialogLightEn() {
  SmaranTheme(darkTheme = false) {
    SheetSyncDialog(
      settings =
        com.example.data.SyncSettings(
          sheetWebAppUrl = "https://script.google.com/macros/s/demo/exec",
          sheetSyncToken = "",
          lastSyncMillis = SAMPLE_NOW_MILLIS - 900_000L,
          lastSyncStatus = "Network timeout — retry when online",
          language = AppLanguage.ENGLISH,
        ),
      pendingSyncCount = 3,
      backgroundSyncState = BackgroundSyncState(status = BackgroundSyncStatus.FAILED),
      isSyncing = false,
      onDismiss = {},
      onSaveAndSync = { _, _, _ -> },
      onRetrySync = {},
      onCopiedMessage = {},
    )
  }
}

@Preview(
  name = "Sheet Sync Dialog - Token Dark MR",
  showBackground = true,
  locale = "mr",
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PreviewSheetSyncDialogDarkMr() {
  SmaranTheme(darkTheme = true) {
    SheetSyncDialog(
      settings =
        com.example.data.SyncSettings(
          sheetWebAppUrl = "https://script.google.com/macros/s/demo/exec",
          sheetSyncToken = "swarvel-demo-token",
          lastSyncMillis = SAMPLE_NOW_MILLIS,
          language = AppLanguage.MARATHI,
        ),
      pendingSyncCount = 0,
      backgroundSyncState = BackgroundSyncState(status = BackgroundSyncStatus.IDLE),
      isSyncing = false,
      onDismiss = {},
      onSaveAndSync = { _, _, _ -> },
      onRetrySync = {},
      onCopiedMessage = {},
    )
  }
}

@Composable
private fun MoneyCardsPreviewContent(language: AppLanguage, darkTheme: Boolean) {
  val strings = AppStrings.forLanguage(language)
  val activeLoan =
    MoneyLoanEntity(
      id = "loan_active",
      personName = "Ramesh Patil",
      phoneNumber = "+91 98200 12345",
      amountRupees = 15000.0,
      notes = "Shop stock advance",
      givenAtMillis = SAMPLE_NOW_MILLIS - 7 * 86_400_000L,
      dueAtMillis = SAMPLE_NOW_MILLIS + 3 * 86_400_000L,
      reminderEnabled = true,
    )
  val settledLoan =
    MoneyLoanEntity(
      id = "loan_settled",
      personName = "Sunita Kulkarni",
      phoneNumber = "",
      amountRupees = 5000.0,
      givenAtMillis = SAMPLE_NOW_MILLIS - 14 * 86_400_000L,
      dueAtMillis = SAMPLE_NOW_MILLIS - 2 * 86_400_000L,
      reminderEnabled = false,
      isReturned = true,
      returnedAtMillis = SAMPLE_NOW_MILLIS - 86_400_000L,
    )

  SmaranTheme(darkTheme = darkTheme) {
    Surface(color = MaterialTheme.colorScheme.background) {
      Column(
        modifier = Modifier.padding(SwarVelSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.md),
      ) {
        MoneyLoanCard(
          loan = activeLoan,
          totalGiven = 15000.0,
          totalGot = 5000.0,
          pendingBalance = 10000.0,
          txCount = 2,
          nowMillis = SAMPLE_NOW_MILLIS,
          language = language,
          strings = strings,
          onOpenPassbook = {},
          onYouGave = {},
          onYouGot = {},
          onExtendTime = {},
          onSendSms = {},
          onToggleReturned = {},
          onListen = {},
          onRequestDelete = {},
        )
        MoneyLoanCard(
          loan = settledLoan,
          totalGiven = 5000.0,
          totalGot = 5000.0,
          pendingBalance = 0.0,
          txCount = 2,
          nowMillis = SAMPLE_NOW_MILLIS,
          language = language,
          strings = strings,
          onOpenPassbook = {},
          onYouGave = {},
          onYouGot = {},
          onExtendTime = {},
          onSendSms = {},
          onToggleReturned = {},
          onListen = {},
          onRequestDelete = {},
        )
      }
    }
  }
}

@Preview(name = "Money Cards - Light EN", showBackground = true, locale = "en")
@Composable
private fun PreviewMoneyCardsLightEn() {
  MoneyCardsPreviewContent(language = AppLanguage.ENGLISH, darkTheme = false)
}

@Preview(
  name = "Money Cards - Dark MR",
  showBackground = true,
  locale = "mr",
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PreviewMoneyCardsDarkMr() {
  MoneyCardsPreviewContent(language = AppLanguage.MARATHI, darkTheme = true)
}

@Preview(name = "Money Cards - Light HI", showBackground = true, locale = "hi")
@Composable
private fun PreviewMoneyCardsLightHi() {
  MoneyCardsPreviewContent(language = AppLanguage.HINDI, darkTheme = false)
}

@Composable
private fun EmptyAndErrorStatesPreviewContent(language: AppLanguage, darkTheme: Boolean) {
  val strings = AppStrings.forLanguage(language)
  SmaranTheme(darkTheme = darkTheme) {
    Surface(color = MaterialTheme.colorScheme.background) {
      Column(
        modifier = Modifier.padding(SwarVelSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(SwarVelSpacing.md),
      ) {
        InlineFeedErrorBanner(
          message = strings.newsErrorMsg,
          retryLabel = strings.retryBtn,
          onRetry = {},
          testTag = "preview_inline_error",
        )
        EmptyFeedCard(
          title = strings.newsEmptyTitle,
          description = strings.newsEmptyDesc,
          actionLabel = strings.retryBtn,
          onAction = {},
        )
        ErrorRetryCard(
          message = strings.onThisDayErrorMsg,
          retryLabel = strings.retryBtn,
          onRetry = {},
        )
        TodayEmptyStateCard(
          hasAnyTasks = false,
          hasActiveFilter = false,
          strings = strings,
          onClearFilter = {},
          onCreateReminder = {},
        )
      }
    }
  }
}

@Preview(name = "Empty & Error - Light MR", showBackground = true, locale = "mr")
@Composable
private fun PreviewEmptyStatesLightMr() {
  EmptyAndErrorStatesPreviewContent(language = AppLanguage.MARATHI, darkTheme = false)
}

@Preview(
  name = "Empty & Error - Dark HI",
  showBackground = true,
  locale = "hi",
  uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PreviewEmptyStatesDarkHi() {
  EmptyAndErrorStatesPreviewContent(language = AppLanguage.HINDI, darkTheme = true)
}

@Preview(name = "Empty & Error - Light EN", showBackground = true, locale = "en")
@Composable
private fun PreviewEmptyStatesLightEn() {
  EmptyAndErrorStatesPreviewContent(language = AppLanguage.ENGLISH, darkTheme = false)
}
