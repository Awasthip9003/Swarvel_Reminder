package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneyTransactionEntity
import com.example.data.MoneyTransactionType
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.Emerald3DDeep
import com.example.ui.theme.Emerald3DMid
import com.example.ui.theme.Emerald3DTop
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.rememberThreeDHeroBrush
import com.example.ui.theme.threeDBevelBorder
import com.example.ui.theme.threeDTopGloss
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val KhataGaveColor = Color(0xFFC84309)
private val KhataGotColor = Color(0xFF047857)
private val KhataGaveDarkColor = Color(0xFFFFA15C)
private val KhataGotDarkColor = Color(0xFF34D399)

private data class PassbookRow(
  val transaction: MoneyTransactionEntity,
  val runningBalanceAfter: Double,
)

@Composable
fun MoneyKhataPersonDetailView(
  loan: MoneyLoanEntity,
  transactions: List<MoneyTransactionEntity>,
  nowMillis: Long,
  language: AppLanguage,
  strings: UiStrings,
  onBack: () -> Unit,
  onEditLoan: (MoneyLoanEntity) -> Unit,
  onCallPerson: (String) -> Unit,
  onSendSms: (MoneyLoanEntity) -> Unit,
  onRequestExtendTime: (MoneyLoanEntity) -> Unit,
  onRequestAddTransaction: (MoneyLoanEntity, MoneyTransactionType) -> Unit,
  onSavePersonPdf: (MoneyLoanEntity, List<MoneyTransactionEntity>) -> Unit,
  onSendPersonPdf: (MoneyLoanEntity, List<MoneyTransactionEntity>) -> Unit,
) {
  BackHandler(onBack = onBack)

  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val dateFmt = remember(language) { SimpleDateFormat("dd MMM yyyy", language.toLocale()) }
  val dateTimeFmt = remember(language) { SimpleDateFormat("dd MMM, h:mm a", language.toLocale()) }
  val isOverdue = !loan.isReturned && loan.dueAtMillis <= nowMillis

  val sortedAsc = remember(transactions) { transactions.sortedBy { it.timestampMillis } }
  val totals = remember(loan, sortedAsc) { MoneyLoanSmsHelper.computeAccountTotals(loan, sortedAsc) }

  val passbookRowsDesc =
    remember(sortedAsc) {
      var bal = 0.0
      sortedAsc
        .map { tx ->
          when (tx.transactionType) {
            MoneyTransactionType.GIVEN -> bal += tx.amountRupees
            MoneyTransactionType.RECEIVED -> bal = (bal - tx.amountRupees).coerceAtLeast(0.0)
            MoneyTransactionType.DUE_EXTENDED -> Unit
          }
          PassbookRow(transaction = tx, runningBalanceAfter = bal)
        }
        .reversed()
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item(key = "khata_person_header") {
          val passbookBrush = rememberThreeDHeroBrush()
          val headerShape = RoundedCornerShape(24.dp)
          Surface(
            shape = headerShape,
            color = Color.Transparent,
            border = threeDBevelBorder(isDark = true, accentColor = CoralSecondary, width = 1.4.dp),
            modifier =
              Modifier.fillMaxWidth()
                .shadow(
                  elevation = 12.dp,
                  shape = headerShape,
                  ambientColor = HeroStartLight.copy(alpha = 0.50f),
                  spotColor = HeroStartLight.copy(alpha = 0.65f),
                )
                .clip(headerShape)
                .background(passbookBrush)
                .threeDTopGloss(cornerRadius = 24.dp, topAlpha = 0.18f)
                .testTag("khata_person_header_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                IconButton(
                  onClick = onBack,
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("khata_passbook_back_btn"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.closeBtn,
                    tint = Color.White,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = loan.personName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (loan.phoneNumber.isNotBlank()) {
                    Text(
                      text = loan.phoneNumber,
                      style = MaterialTheme.typography.labelMedium,
                      color = Color.White.copy(alpha = 0.85f),
                    )
                  }
                }
                IconButton(
                  onClick = { onEditLoan(loan) },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("khata_passbook_edit_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = strings.moneySheetTitleEdit,
                    tint = Color.White,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
              ) {
                Column {
                  Text(
                    text = strings.khataRemainingLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                  )
                  Text(
                    text = MoneyLoanSmsHelper.formatRupees(totals.pendingBalance),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                  )
                }
                Surface(
                  shape = RoundedCornerShape(999.dp),
                  color = Color.White.copy(alpha = 0.2f),
                ) {
                  Text(
                    text =
                      when {
                        loan.isReturned -> strings.moneyReturnedBadge
                        isOverdue -> strings.moneyOverdueBadge
                        else -> strings.moneyPendingBadge
                      },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White.copy(alpha = 0.16f),
                  modifier = Modifier.weight(1f),
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                      text = strings.khataTotalGivenStat,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White.copy(alpha = 0.85f),
                    )
                    Text(
                      text = MoneyLoanSmsHelper.formatRupees(totals.totalGiven),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                  }
                }
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color.White.copy(alpha = 0.16f),
                  modifier = Modifier.weight(1f),
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                      text = strings.khataTotalGotStat,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White.copy(alpha = 0.85f),
                    )
                    Text(
                      text = MoneyLoanSmsHelper.formatRupees(totals.totalReceived),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "${strings.moneyDueDateLabel}: ${dateTimeFmt.format(Date(loan.dueAtMillis))}",
                  style = MaterialTheme.typography.labelMedium,
                  color = Color.White,
                  fontWeight = FontWeight.SemiBold,
                )
                FilledTonalButton(
                  onClick = { onRequestExtendTime(loan) },
                  colors =
                    ButtonDefaults.filledTonalButtonColors(
                      containerColor = Color.White,
                      contentColor = Color(0xFF141110),
                    ),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("khata_detail_extend_btn"),
                ) {
                  Icon(Icons.Rounded.Update, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(5.dp))
                  Text(strings.khataExtendTimeBtn, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        // 3D Quick communication & PDF statement action card
        item(key = "khata_person_actions") {
          ThreeDCardSurface(
            shape = RoundedCornerShape(18.dp),
            accentColor = MaterialTheme.colorScheme.primary,
            highlighted = false,
            elevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (loan.phoneNumber.isNotBlank()) {
                  ThreeDSoftPill(
                    onClick = { onCallPerson(loan.phoneNumber) },
                    selected = false,
                    shape = RoundedCornerShape(12.dp),
                    cornerRadius = 12.dp,
                    modifier = Modifier.weight(1f).testTag("khata_call_btn"),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.Center,
                    ) {
                      Icon(
                        Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(Modifier.width(5.dp))
                      Text(
                        strings.khataCallBtn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                      )
                    }
                  }
                }
                ThreeDPushSurface(
                  onClick = { onSendSms(loan) },
                  fillWidth = true,
                  shape = RoundedCornerShape(999.dp),
                  cornerRadius = 999.dp,
                  topColor = Azure3DTop,
                  midColor = Azure3DMid,
                  deepColor = Azure3DDeep,
                  ledgeColor = CoralLedgeDeep,
                  elevation = 4.dp,
                  ledgeHeight = 2.dp,
                  modifier = Modifier.weight(1f).testTag("khata_sms_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                  ) {
                    Icon(
                      Icons.AutoMirrored.Rounded.Send,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                      strings.moneySendSmsBtn,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      maxLines = 1,
                    )
                  }
                }
              }

              HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ThreeDIconOrb(
                  orbSize = 34.dp,
                  cornerRadius = 10.dp,
                  topColor = CoralAccentStart,
                  bottomColor = CoralAccentEnd,
                  ledgeColor = CoralLedgeDeep,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                  )
                }
                Text(
                  text = strings.khataPersonPdfLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                )
                ThreeDSoftPill(
                  onClick = { onSavePersonPdf(loan, sortedAsc) },
                  selected = false,
                  shape = RoundedCornerShape(999.dp),
                  cornerRadius = 999.dp,
                  modifier = Modifier.testTag("khata_save_person_pdf_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      Icons.Rounded.Download,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      strings.khataSavePdfBtn,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                    )
                  }
                }
                ThreeDPushSurface(
                  onClick = { onSendPersonPdf(loan, sortedAsc) },
                  shape = RoundedCornerShape(999.dp),
                  cornerRadius = 999.dp,
                  topColor = Azure3DTop,
                  midColor = Azure3DMid,
                  deepColor = Azure3DDeep,
                  ledgeColor = CoralLedgeDeep,
                  elevation = 4.dp,
                  ledgeHeight = 2.dp,
                  modifier = Modifier.testTag("khata_send_person_pdf_btn"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      Icons.Rounded.Share,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                      strings.khataSendPdfBtn,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }

        if (passbookRowsDesc.isEmpty()) {
          item(key = "khata_passbook_empty") {
            ThreeDCardSurface(
              shape = RoundedCornerShape(16.dp),
              accentColor = MaterialTheme.colorScheme.primary,
              highlighted = false,
              elevation = 4.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = strings.khataPassbookEmpty,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        } else {
          items(passbookRowsDesc, key = { "tx_${it.transaction.id}" }) { row ->
            val tx = row.transaction
            val accentColor =
              when (tx.transactionType) {
                MoneyTransactionType.GIVEN ->
                  if (isDark) KhataGaveDarkColor else KhataGaveColor
                MoneyTransactionType.RECEIVED ->
                  if (isDark) KhataGotDarkColor else KhataGotColor
                MoneyTransactionType.DUE_EXTENDED ->
                  if (isDark) MaterialTheme.colorScheme.tertiary else GoldTertiary
              }
            val badgeIcon =
              when (tx.transactionType) {
                MoneyTransactionType.GIVEN -> Icons.Rounded.ArrowUpward
                MoneyTransactionType.RECEIVED -> Icons.Rounded.ArrowDownward
                MoneyTransactionType.DUE_EXTENDED -> Icons.Rounded.Update
              }
            val titleText =
              when (tx.transactionType) {
                MoneyTransactionType.GIVEN ->
                  "${strings.khataYouGaveBtn.replace("+", "").trim()} ${MoneyLoanSmsHelper.formatRupees(tx.amountRupees)}"
                MoneyTransactionType.RECEIVED ->
                  "${strings.khataYouGotBtn.replace("-", "").trim()} ${MoneyLoanSmsHelper.formatRupees(tx.amountRupees)}"
                MoneyTransactionType.DUE_EXTENDED ->
                  "${strings.khataExtendedEntryTitle}: ${dateFmt.format(Date(tx.previousDueAtMillis))} → ${dateFmt.format(Date(tx.newDueAtMillis))}"
              }

            ThreeDCardSurface(
              shape = RoundedCornerShape(16.dp),
              accentColor = accentColor,
              highlighted = false,
              elevation = 4.dp,
              modifier = Modifier.fillMaxWidth().testTag("khata_tx_row_${tx.id}"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                ThreeDIconOrb(
                  orbSize = 36.dp,
                  cornerRadius = 999.dp,
                  topColor =
                    when (tx.transactionType) {
                      MoneyTransactionType.GIVEN -> CoralAccentStart
                      MoneyTransactionType.RECEIVED -> Emerald3DTop
                      MoneyTransactionType.DUE_EXTENDED -> AmberAccent
                    },
                  bottomColor =
                    when (tx.transactionType) {
                      MoneyTransactionType.GIVEN -> CoralAccentEnd
                      MoneyTransactionType.RECEIVED -> Emerald3DDeep
                      MoneyTransactionType.DUE_EXTENDED -> GoldTertiary
                    },
                  ledgeColor =
                    when (tx.transactionType) {
                      MoneyTransactionType.GIVEN -> CoralLedgeDeep
                      MoneyTransactionType.RECEIVED -> Emerald3DDeep
                      MoneyTransactionType.DUE_EXTENDED -> CoralLedgeDeep
                    },
                ) {
                  Icon(
                    imageVector = badgeIcon,
                    contentDescription = titleText,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                  )
                  Text(
                    text = dateTimeFmt.format(Date(tx.timestampMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (tx.note.isNotBlank()) {
                    Text(
                      text = tx.note,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = MoneyLoanSmsHelper.formatRupees(row.runningBalanceAfter),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = strings.khataRemainingLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Sticky 3D Khatabook dual CTA bar: YOU GAVE (+) / YOU GOT (-)
      Surface(
        color = MaterialTheme.colorScheme.surface,
        border = threeDBevelBorder(isDark = isDark, accentColor = MaterialTheme.colorScheme.primary, width = 1.dp),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp)
              .navigationBarsPadding(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ThreeDPushSurface(
            onClick = { onRequestAddTransaction(loan, MoneyTransactionType.GIVEN) },
            fillWidth = true,
            shape = RoundedCornerShape(999.dp),
            cornerRadius = 999.dp,
            topColor = CoralAccentStart,
            midColor = CoralAccentEnd,
            deepColor = CoralAccentEnd,
            ledgeColor = CoralLedgeDeep,
            elevation = 6.dp,
            ledgeHeight = 2.5.dp,
            modifier = Modifier.weight(1f).testTag("khata_passbook_you_gave_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.khataYouGaveBtn, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
          }

          ThreeDPushSurface(
            onClick = { onRequestAddTransaction(loan, MoneyTransactionType.RECEIVED) },
            fillWidth = true,
            shape = RoundedCornerShape(999.dp),
            cornerRadius = 999.dp,
            topColor = Emerald3DTop,
            midColor = Emerald3DMid,
            deepColor = Emerald3DDeep,
            ledgeColor = Emerald3DDeep,
            elevation = 6.dp,
            ledgeHeight = 2.5.dp,
            modifier = Modifier.weight(1f).testTag("khata_passbook_you_got_btn"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Icon(Icons.Rounded.Remove, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text(strings.khataYouGotBtn, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtendDueDateDialog(
  loan: MoneyLoanEntity,
  language: AppLanguage,
  strings: UiStrings,
  onDismiss: () -> Unit,
  onConfirmExtend: (newDueAtMillis: Long, note: String, sendSms: Boolean) -> Unit,
) {
  val baseDue = remember(loan.id) { maxOf(loan.dueAtMillis, System.currentTimeMillis()) }
  var extendedMillis by
    remember(loan.id) {
      mutableLongStateOf(
        Calendar.getInstance().apply {
          timeInMillis = baseDue
          add(Calendar.DAY_OF_MONTH, 7)
        }.timeInMillis
      )
    }
  var note by remember(loan.id) { mutableStateOf("") }
  var sendSms by remember(loan.id) { mutableStateOf(true) }
  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  val dateFmt = remember(language) { SimpleDateFormat("dd MMM yyyy", language.toLocale()) }
  val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(dismissOnBackPress = false),
    title = { Text(text = strings.khataExtendTitle, fontWeight = FontWeight.Bold) },
    text = {
      val density = LocalDensity.current
      val keyboardController = LocalSoftwareKeyboardController.current
      val focusManager = LocalFocusManager.current
      val isImeVisible = WindowInsets.ime.getBottom(density) > 0
      var isInputFocused by remember { mutableStateOf(false) }

      BackHandler {
        if (isImeVisible || isInputFocused) {
          keyboardController?.hide()
          focusManager.clearFocus(force = true)
        } else {
          onDismiss()
        }
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .onFocusChanged { isInputFocused = it.hasFocus }
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text =
            "${loan.personName} • ${MoneyLoanSmsHelper.formatRupees(loan.amountRupees)}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text =
            "${strings.khataCurrentDueLabel}: ${dateFmt.format(Date(loan.dueAtMillis))} • ${timeFmt.format(Date(loan.dueAtMillis))}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
              strings.moneyQuick3Days to 3,
              strings.moneyQuick7Days to 7,
              strings.khataQuick15Days to 15,
              strings.moneyQuick1Month to 30,
              strings.khataQuick3Months to 90,
            )
            .forEach { (label, days) ->
              AssistChip(
                onClick = {
                  extendedMillis =
                    Calendar.getInstance().apply {
                      timeInMillis = baseDue
                      add(Calendar.DAY_OF_MONTH, days)
                    }.timeInMillis
                },
                label = { Text(label, maxLines = 1) },
                leadingIcon = {
                  Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                },
              )
            }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = strings.khataNewDueLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.Bold,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("extend_pick_date_btn"),
              ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(dateFmt.format(Date(extendedMillis)), maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              OutlinedButton(
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(0.85f).minimumInteractiveComponentSize().testTag("extend_pick_time_btn"),
              ) {
                Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(timeFmt.format(Date(extendedMillis)), maxLines = 1)
              }
            }
          }
        }

        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(strings.moneyNotesLabel) },
          placeholder = { Text(strings.khataExtendNoteHint) },
          maxLines = 2,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("extend_note_input"),
        )

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { sendSms = !sendSms }
              .minimumInteractiveComponentSize()
              .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.khataExtendSmsToggle,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
          )
          Switch(checked = sendSms, onCheckedChange = { sendSms = it })
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirmExtend(extendedMillis, note, sendSms) },
        modifier = Modifier.testTag("confirm_extend_due_btn"),
      ) {
        Text(strings.saveBtn)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )

  if (showDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = extendedMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { selectedUtc ->
              val current = Calendar.getInstance().apply { timeInMillis = extendedMillis }
              val utc =
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                  timeInMillis = selectedUtc
                }
              current.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
              extendedMillis = current.timeInMillis
            }
            showDatePicker = false
          }
        ) {
          Text(strings.setDate)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
      },
    ) {
      DatePicker(state = state)
    }
  }

  if (showTimePicker) {
    val cal = Calendar.getInstance().apply { timeInMillis = extendedMillis }
    val timeState =
      rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = false,
      )
    Dialog(
      onDismissRequest = { showTimePicker = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).widthIn(max = 360.dp),
      ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = strings.selectExactTime,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(16.dp))
          TimePicker(state = timeState)
          Spacer(Modifier.height(16.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { showTimePicker = false }) { Text(strings.cancel) }
            Spacer(Modifier.width(8.dp))
            Button(
              onClick = {
                extendedMillis =
                  Calendar.getInstance()
                    .apply {
                      timeInMillis = extendedMillis
                      set(Calendar.HOUR_OF_DAY, timeState.hour)
                      set(Calendar.MINUTE, timeState.minute)
                      set(Calendar.SECOND, 0)
                      set(Calendar.MILLISECOND, 0)
                    }
                    .timeInMillis
                showTimePicker = false
              }
            ) {
              Text(strings.setTime)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhataTransactionDialog(
  loan: MoneyLoanEntity,
  remainingBalance: Double,
  type: MoneyTransactionType,
  language: AppLanguage,
  strings: UiStrings,
  onDismiss: () -> Unit,
  onConfirm: (amountRupees: Double, note: String, timestampMillis: Long, sendSms: Boolean) -> Unit,
) {
  var amountText by remember(loan.id, type) { mutableStateOf("") }
  var note by remember(loan.id, type) { mutableStateOf("") }
  var txMillis by remember(loan.id, type) { mutableLongStateOf(System.currentTimeMillis()) }
  var sendSms by remember(loan.id, type) { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
  val dateFmt = remember(language) { SimpleDateFormat("dd MMM yyyy", language.toLocale()) }
  val parsedAmount = amountText.trim().replace(",", "").toDoubleOrNull() ?: 0.0
  val isGave = type == MoneyTransactionType.GIVEN
  val accentTextColor =
    when {
      isGave && isDark -> KhataGaveDarkColor
      isGave -> KhataGaveColor
      isDark -> KhataGotDarkColor
      else -> KhataGotColor
    }

  AlertDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(dismissOnBackPress = false),
    title = {
      Text(
        text = if (isGave) strings.khataGaveDialogTitle else strings.khataGotDialogTitle,
        fontWeight = FontWeight.Bold,
        color = accentTextColor,
      )
    },
    text = {
      val density = LocalDensity.current
      val keyboardController = LocalSoftwareKeyboardController.current
      val focusManager = LocalFocusManager.current
      val isImeVisible = WindowInsets.ime.getBottom(density) > 0
      var isInputFocused by remember { mutableStateOf(false) }

      BackHandler {
        if (isImeVisible || isInputFocused) {
          keyboardController?.hide()
          focusManager.clearFocus(force = true)
        } else {
          onDismiss()
        }
      }

      Column(
        modifier =
          Modifier.fillMaxWidth()
            .onFocusChanged { isInputFocused = it.hasFocus }
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text =
            "${loan.personName} • ${strings.khataRemainingLabel}: ${MoneyLoanSmsHelper.formatRupees(remainingBalance)}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
          value = amountText,
          onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            if (filtered.count { it == '.' } <= 1) amountText = filtered
          },
          label = { Text(strings.moneyAmountLabel) },
          placeholder = { Text(strings.moneyAmountPlaceholder) },
          leadingIcon = {
            Icon(
              Icons.Rounded.CurrencyRupee,
              contentDescription = null,
              tint = accentTextColor,
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("khata_tx_amount_input"),
        )

        if (!isGave && remainingBalance > 0.005) {
          AssistChip(
            onClick = {
              amountText =
                if (kotlin.math.abs(remainingBalance - remainingBalance.toLong().toDouble()) < 0.005) {
                  remainingBalance.toLong().toString()
                } else {
                  String.format(Locale.US, "%.2f", remainingBalance)
                }
            },
            label = {
              Text(strings.khataFullRemainingChip(MoneyLoanSmsHelper.formatRupees(remainingBalance)))
            },
            modifier = Modifier.testTag("khata_fill_remaining_chip"),
          )
        }

        OutlinedButton(
          onClick = { showDatePicker = true },
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("${strings.khataTxDateLabel}: ${dateFmt.format(Date(txMillis))}")
        }

        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(strings.moneyNotesLabel) },
          placeholder = { Text(strings.moneyNotesPlaceholder) },
          maxLines = 2,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("khata_tx_note_input"),
        )

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { sendSms = !sendSms }
              .minimumInteractiveComponentSize()
              .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.khataSendTxSmsToggle,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
          )
          Switch(checked = sendSms, onCheckedChange = { sendSms = it })
        }
      }
    },
    confirmButton = {
      Button(
        enabled = parsedAmount > 0.0,
        onClick = { onConfirm(parsedAmount, note, txMillis, sendSms) },
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (isGave) KhataGaveColor else KhataGotColor,
            contentColor = Color.White,
          ),
        modifier = Modifier.testTag("khata_tx_confirm_btn"),
      ) {
        Text(strings.saveBtn)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancel) }
    },
  )

  if (showDatePicker) {
    val state = rememberDatePickerState(initialSelectedDateMillis = txMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            state.selectedDateMillis?.let { selectedUtc ->
              val current = Calendar.getInstance().apply { timeInMillis = txMillis }
              val utc =
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                  timeInMillis = selectedUtc
                }
              current.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
              txMillis = current.timeInMillis
            }
            showDatePicker = false
          }
        ) {
          Text(strings.setDate)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
      },
    ) {
      DatePicker(state = state)
    }
  }
}
