package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneyTransactionEntity
import com.example.data.MoneyTransactionType
import com.example.ui.theme.Azure3DDeep
import com.example.ui.theme.Azure3DMid
import com.example.ui.theme.Azure3DTop
import com.example.ui.theme.BrandGradientHighlightCard
import com.example.ui.theme.CoralAccentEnd
import com.example.ui.theme.CoralAccentStart
import com.example.ui.theme.CoralLedgeDeep
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.DarkAlertBadge
import com.example.ui.theme.Emerald3DDeep
import com.example.ui.theme.Emerald3DMid
import com.example.ui.theme.Emerald3DTop
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.HeroEndLight
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import com.example.ui.theme.LightCtaDeep
import com.example.ui.theme.LightCtaLedge
import com.example.ui.theme.LightCtaMid
import com.example.ui.theme.LightCtaTop
import com.example.ui.theme.SilkOnBackground
import com.example.ui.theme.SwarVelSpacing
import com.example.ui.theme.ThreeDCardSurface
import com.example.ui.theme.ThreeDIconOrb
import com.example.ui.theme.ThreeDPrimaryCta
import com.example.ui.theme.ThreeDPushSurface
import com.example.ui.theme.ThreeDSoftPill
import com.example.ui.theme.WarmCreamCard
import com.example.ui.theme.rememberThreeDHeroBrush
import com.example.ui.theme.swarVelColors
import com.example.ui.theme.threeDBevelBorder
import com.example.ui.theme.threeDTopGloss
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MoneyGivenTodaySummaryCard(
  loans: List<MoneyLoanEntity>,
  transactions: List<MoneyTransactionEntity> = emptyList(),
  nowMillis: Long,
  language: AppLanguage,
  strings: UiStrings,
  onAddMoneyClick: () -> Unit,
  onOpenLedger: () -> Unit,
  onSendSms: (MoneyLoanEntity) -> Unit,
  onToggleReturned: (MoneyLoanEntity) -> Unit,
  onExtendTime: (MoneyLoanEntity) -> Unit = {},
) {
  val semantic = MaterialTheme.swarVelColors
  val txByLoan = remember(transactions) { transactions.groupBy { it.loanId } }
  val pendingLoans = remember(loans) { loans.filter { !it.isReturned && it.reminderEnabled } }
  val pendingBalances =
    remember(pendingLoans, txByLoan) {
      pendingLoans.associate { loan ->
        loan.id to MoneyLoanSmsHelper.computeAccountTotals(loan, txByLoan[loan.id].orEmpty()).pendingBalance
      }
    }
  val totalPending = remember(pendingBalances) { pendingBalances.values.sum() }
  val dateFmt = remember(language) { SimpleDateFormat("dd MMM", language.toLocale()) }

  // Signature Gradient-Bordered Card with Top Coral-to-Magenta Highlight Ribbon ("More popular" style)
  BrandGradientHighlightCard(
    shape = RoundedCornerShape(22.dp),
    modifier = Modifier.fillMaxWidth().testTag("today_money_summary_card"),
    topRibbon =
      if (pendingLoans.isNotEmpty()) {
        {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = strings.moneySummaryTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
            Text(
              text = MoneyLoanSmsHelper.formatRupees(totalPending),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
          }
        }
      } else null,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ThreeDIconOrb(
          orbSize = 42.dp,
          cornerRadius = 13.dp,
          topColor = HeroStartLight,
          bottomColor = HeroEndLight,
        ) {
          Icon(
            imageVector = Icons.Rounded.CurrencyRupee,
            contentDescription = strings.moneySummaryTitle,
            tint = Color.White,
            modifier = Modifier.size(21.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.moneySummaryTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              if (pendingLoans.isNotEmpty()) {
                strings.moneyPendingTotalLabel(
                  MoneyLoanSmsHelper.formatRupees(totalPending),
                  pendingLoans.size,
                )
              } else {
                strings.moneyEmptyTitle
              },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
        ThreeDSoftPill(
          onClick = onOpenLedger,
          selected = false,
          modifier = Modifier.testTag("open_money_ledger_button"),
        ) {
          Text(
            text = strings.moneyViewAllBtn,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          )
        }
      }

      if (pendingLoans.isNotEmpty()) {
        pendingLoans.take(2).forEach { loan ->
          val isOverdue = !loan.isReturned && loan.dueAtMillis <= nowMillis
          WarmCreamCard(
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenLedger),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  val rowPending = pendingBalances[loan.id] ?: loan.amountRupees
                  Text(
                    text = "${loan.personName} • ${MoneyLoanSmsHelper.formatRupees(rowPending)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (isOverdue) {
                    val isDarkSummary = MaterialTheme.colorScheme.background.luminance() < 0.5f
                    Surface(
                      shape = RoundedCornerShape(999.dp),
                      color = if (isDarkSummary) CoralAccentEnd else DarkAlertBadge,
                    ) {
                      Text(
                        text = strings.moneyOverdueBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
                Text(
                  text = "${strings.moneyDueDateLabel}: ${dateFmt.format(Date(loan.dueAtMillis))}",
                  style = MaterialTheme.typography.labelSmall,
                  color =
                    if (isOverdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(
                onClick = { onExtendTime(loan) },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("today_money_extend_${loan.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Update,
                  contentDescription = strings.khataExtendTimeBtn,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              IconButton(
                onClick = { onSendSms(loan) },
                modifier =
                  Modifier.minimumInteractiveComponentSize().testTag("today_money_sms_${loan.id}"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = strings.moneySendSmsBtn,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              IconButton(
                onClick = { onToggleReturned(loan) },
                modifier =
                  Modifier.minimumInteractiveComponentSize()
                    .testTag("today_money_returned_${loan.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircleOutline,
                  contentDescription = strings.moneyMarkReturnedBtn,
                  tint = semantic.success,
                )
              }
            }
          }
        }
      }

      ThreeDPrimaryCta(
        onClick = onAddMoneyClick,
        topColor = HeroStartLight,
        midColor = HeroMidLight,
        deepColor = HeroEndLight,
        cornerRadius = 999.dp,
        modifier = Modifier.testTag("today_add_money_btn"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = strings.moneyAddBtn,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
        }
      }
    }
  }
}

private enum class MoneyLedgerFilter {
  ALL,
  PENDING,
  OVERDUE,
  RETURNED,
}

@Composable
fun MoneyLedgerContent(
  loans: List<MoneyLoanEntity>,
  transactions: List<MoneyTransactionEntity>,
  nowMillis: Long,
  language: AppLanguage,
  strings: UiStrings,
  onAddMoney: () -> Unit,
  onEditMoney: (MoneyLoanEntity) -> Unit,
  onCallPerson: (String) -> Unit,
  onSendSms: (MoneyLoanEntity) -> Unit,
  onToggleReturned: (MoneyLoanEntity) -> Unit,
  onDeleteMoney: (MoneyLoanEntity) -> Unit,
  onListenMoney: (MoneyLoanEntity) -> Unit,
  onRecordTransaction: (
    loan: MoneyLoanEntity,
    type: MoneyTransactionType,
    amountRupees: Double,
    note: String,
    timestampMillis: Long,
    sendSms: Boolean,
  ) -> Unit,
  onExtendDueDate: (
    loan: MoneyLoanEntity,
    newDueAtMillis: Long,
    note: String,
    sendSms: Boolean,
  ) -> Unit,
  onSaveAllPdf: (List<MoneyLoanEntity>, Map<String, List<MoneyTransactionEntity>>) -> Unit,
  onSendAllPdf: (List<MoneyLoanEntity>, Map<String, List<MoneyTransactionEntity>>) -> Unit,
  onSavePersonPdf: (MoneyLoanEntity, List<MoneyTransactionEntity>) -> Unit,
  onSendPersonPdf: (MoneyLoanEntity, List<MoneyTransactionEntity>) -> Unit,
  isLoading: Boolean = false,
  selectedLoanId: String? = null,
  onSelectLoanId: ((String?) -> Unit)? = null,
) {
  var filter by rememberSaveable { mutableStateOf(MoneyLedgerFilter.ALL) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var internalSelectedLoanId by rememberSaveable { mutableStateOf<String?>(null) }
  val activeLoanId = if (onSelectLoanId != null) selectedLoanId else internalSelectedLoanId
  val setSelectedLoanId: (String?) -> Unit = { nextId ->
    if (onSelectLoanId != null) {
      onSelectLoanId(nextId)
    } else {
      internalSelectedLoanId = nextId
    }
  }
  var pendingDelete by remember { mutableStateOf<MoneyLoanEntity?>(null) }
  var extendingLoan by remember { mutableStateOf<MoneyLoanEntity?>(null) }
  var txDialogTarget by remember { mutableStateOf<Pair<MoneyLoanEntity, MoneyTransactionType>?>(null) }

  val transactionsByLoan =
    remember(transactions) { transactions.groupBy { it.loanId } }

  val selectedLoan = remember(loans, activeLoanId) { loans.firstOrNull { it.id == activeLoanId } }

  if (selectedLoan != null) {
    MoneyKhataPersonDetailView(
      loan = selectedLoan,
      transactions = transactionsByLoan[selectedLoan.id].orEmpty(),
      nowMillis = nowMillis,
      language = language,
      strings = strings,
      onBack = { setSelectedLoanId(null) },
      onEditLoan = onEditMoney,
      onCallPerson = onCallPerson,
      onSendSms = onSendSms,
      onRequestExtendTime = { extendingLoan = it },
      onRequestAddTransaction = { target, type -> txDialogTarget = target to type },
      onSavePersonPdf = onSavePersonPdf,
      onSendPersonPdf = onSendPersonPdf,
    )
  } else {
    val accountTotals =
      remember(loans, transactionsByLoan) {
        loans.associate { loan ->
          loan.id to MoneyLoanSmsHelper.computeAccountTotals(loan, transactionsByLoan[loan.id].orEmpty())
        }
      }

    val grandGiven = remember(accountTotals) { accountTotals.values.sumOf { it.totalGiven } }
    val grandGot = remember(accountTotals) { accountTotals.values.sumOf { it.totalReceived } }
    val grandPending = remember(accountTotals) { accountTotals.values.sumOf { it.pendingBalance } }

    val pendingLoans = remember(loans) { loans.filter { !it.isReturned } }
    val overdueLoans = remember(loans, nowMillis) { loans.filter { !it.isReturned && it.dueAtMillis <= nowMillis } }
    val returnedLoans = remember(loans) { loans.filter { it.isReturned } }

    val displayed =
      remember(loans, filter, searchQuery, nowMillis) {
        val q = searchQuery.trim().lowercase()
        loans.filter { loan ->
          val matchesFilter =
            when (filter) {
              MoneyLedgerFilter.ALL -> true
              MoneyLedgerFilter.PENDING -> !loan.isReturned
              MoneyLedgerFilter.OVERDUE -> !loan.isReturned && loan.dueAtMillis <= nowMillis
              MoneyLedgerFilter.RETURNED -> loan.isReturned
            }
          val matchesQuery =
            q.isEmpty() ||
              loan.personName.lowercase().contains(q) ||
              loan.phoneNumber.lowercase().contains(q) ||
              loan.notes.lowercase().contains(q)
          matchesFilter && matchesQuery
        }
      }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item(key = "money_header_card") {
          val heroBrush = rememberThreeDHeroBrush()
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
                .background(heroBrush)
                .threeDTopGloss(cornerRadius = 24.dp, topAlpha = 0.18f)
                .testTag("money_ledger_summary_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = strings.moneySummaryTitle,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.90f),
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = MoneyLoanSmsHelper.formatRupees(grandPending),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color.White.copy(alpha = 0.18f),
                  border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.35f)),
                  modifier = Modifier.weight(1f),
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                      text = strings.khataTotalGivenStat,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White.copy(alpha = 0.88f),
                    )
                    Text(
                      text = MoneyLoanSmsHelper.formatRupees(grandGiven),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color.White,
                    )
                  }
                }
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color.White.copy(alpha = 0.18f),
                  border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.35f)),
                  modifier = Modifier.weight(1f),
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                      text = strings.khataTotalGotStat,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White.copy(alpha = 0.88f),
                    )
                    Text(
                      text = MoneyLoanSmsHelper.formatRupees(grandGot),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color.White,
                    )
                  }
                }
              }

              ThreeDPrimaryCta(
                onClick = onAddMoney,
                topColor = LightCtaTop,
                midColor = LightCtaMid,
                deepColor = LightCtaDeep,
                ledgeColor = LightCtaLedge,
                cornerRadius = 14.dp,
                modifier = Modifier.testTag("ledger_add_money_btn"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = SilkOnBackground,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(Modifier.width(5.dp))
                  Text(
                    strings.moneyAddBtn,
                    fontWeight = FontWeight.ExtraBold,
                    color = SilkOnBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        // Export & Send All Transactions PDF Card
        if (loans.isNotEmpty()) {
          item(key = "money_all_pdf_card") {
            ThreeDCardSurface(
              shape = RoundedCornerShape(18.dp),
              accentColor = CoralAccentStart,
              highlighted = false,
              elevation = 5.dp,
              modifier = Modifier.fillMaxWidth().testTag("all_transactions_pdf_card"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                ThreeDIconOrb(
                  orbSize = 36.dp,
                  cornerRadius = 11.dp,
                  topColor = CoralAccentStart,
                  bottomColor = CoralAccentEnd,
                  ledgeColor = CoralLedgeDeep,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Text(
                  text = strings.khataAllPdfLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                ThreeDSoftPill(
                  onClick = { onSaveAllPdf(loans, transactionsByLoan) },
                  selected = false,
                  shape = RoundedCornerShape(12.dp),
                  cornerRadius = 12.dp,
                  modifier = Modifier.testTag("save_all_money_pdf_btn"),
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
                  onClick = { onSendAllPdf(loans, transactionsByLoan) },
                  shape = RoundedCornerShape(12.dp),
                  cornerRadius = 12.dp,
                  topColor = Azure3DTop,
                  midColor = Azure3DMid,
                  deepColor = Azure3DDeep,
                  ledgeColor = HeroStartLight,
                  elevation = 5.dp,
                  ledgeHeight = 2.5.dp,
                  modifier = Modifier.testTag("send_all_money_pdf_btn"),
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

          item(key = "money_search_bar") {
            ThreeDCardSurface(
              shape = RoundedCornerShape(999.dp),
              accentColor = MaterialTheme.colorScheme.primary,
              highlighted = searchQuery.isNotEmpty(),
              elevation = 4.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.khataSearchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                  if (searchQuery.isNotEmpty()) {
                    IconButton(
                      onClick = { searchQuery = "" },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(Icons.Rounded.Close, contentDescription = strings.clearSearchDesc)
                    }
                  }
                },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth().testTag("money_search_input"),
              )
            }
          }

          item(key = "money_filter_chips") {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                  Triple(MoneyLedgerFilter.ALL, strings.moneyFilterAll(loans.size), "money_filter_all"),
                  Triple(
                    MoneyLedgerFilter.PENDING,
                    strings.moneyFilterPending(pendingLoans.size),
                    "money_filter_pending",
                  ),
                  Triple(
                    MoneyLedgerFilter.OVERDUE,
                    strings.khataFilterOverdue(overdueLoans.size),
                    "money_filter_overdue",
                  ),
                  Triple(
                    MoneyLedgerFilter.RETURNED,
                    strings.moneyFilterReturned(returnedLoans.size),
                    "money_filter_returned",
                  ),
                )
                .forEach { (option, label, tag) ->
                  val selected = filter == option
                  ThreeDSoftPill(
                    onClick = { filter = option },
                    selected = selected,
                    modifier = Modifier.testTag(tag),
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                      color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                  }
                }
            }
          }
        }

        if (isLoading && loans.isEmpty()) {
          item(key = "money_loading") {
            ThreeDCardSurface(
              shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
              accentColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier.fillMaxWidth().testTag("money_loading"),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                CircularProgressIndicator(modifier = Modifier.size(30.dp))
                Text(
                  text = strings.loadingDataLabel,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else if (displayed.isEmpty()) {
          item(key = "money_empty") {
            Surface(
              shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalanceWallet,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(36.dp),
                )
                Text(
                  text = strings.moneyEmptyTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = strings.moneyEmptyDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                if (loans.isEmpty()) {
                  ThreeDPushSurface(
                    onClick = onAddMoney,
                    topColor = HeroStartLight,
                    midColor = HeroMidLight,
                    deepColor = HeroEndLight,
                    ledgeColor = CoralLedgeDeep,
                    modifier = Modifier.testTag("money_empty_add_btn"),
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                      )
                      Text(
                        text = strings.moneyAddBtn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                      )
                    }
                  }
                } else {
                  ThreeDSoftPill(
                    onClick = {
                      searchQuery = ""
                      filter = MoneyLedgerFilter.ALL
                    },
                    selected = false,
                    modifier = Modifier.testTag("money_empty_clear_filter_btn"),
                  ) {
                    Text(
                      text = strings.clearFilterBtn,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                  }
                }
              }
            }
          }
        } else {
          items(displayed, key = { "loan_${it.id}" }) { loan ->
            val txns = transactionsByLoan[loan.id].orEmpty()
            val totals =
              accountTotals[loan.id] ?: MoneyLoanSmsHelper.computeAccountTotals(loan, txns)
            MoneyLoanCard(
              loan = loan,
              totalGiven = totals.totalGiven,
              totalGot = totals.totalReceived,
              pendingBalance = totals.pendingBalance,
              txCount = txns.size,
              nowMillis = nowMillis,
              language = language,
              strings = strings,
              onOpenPassbook = { setSelectedLoanId(loan.id) },
              onYouGave = { txDialogTarget = loan to MoneyTransactionType.GIVEN },
              onYouGot = { txDialogTarget = loan to MoneyTransactionType.RECEIVED },
              onExtendTime = { extendingLoan = loan },
              onSendSms = { onSendSms(loan) },
              onToggleReturned = { onToggleReturned(loan) },
              onListen = { onListenMoney(loan) },
              onRequestDelete = { pendingDelete = loan },
            )
          }
        }
      }
    }
  }

  extendingLoan?.let { loan ->
    ExtendDueDateDialog(
      loan = loan,
      language = language,
      strings = strings,
      onDismiss = { extendingLoan = null },
      onConfirmExtend = { newDue, note, sendSms ->
        onExtendDueDate(loan, newDue, note, sendSms)
        extendingLoan = null
      },
    )
  }

  txDialogTarget?.let { (loan, type) ->
    val txns = transactionsByLoan[loan.id].orEmpty()
    val totals = MoneyLoanSmsHelper.computeAccountTotals(loan, txns)
    KhataTransactionDialog(
      loan = loan,
      remainingBalance = totals.pendingBalance,
      type = type,
      language = language,
      strings = strings,
      onDismiss = { txDialogTarget = null },
      onConfirm = { amount, note, ts, sendSms ->
        onRecordTransaction(loan, type, amount, note, ts, sendSms)
        txDialogTarget = null
      },
    )
  }

  pendingDelete?.let { loan ->
    AlertDialog(
      onDismissRequest = { pendingDelete = null },
      icon = {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text(text = strings.deleteConfirmTitle, fontWeight = FontWeight.Bold) },
      text = {
        Text(
          text =
            strings.moneyDeleteConfirmMsg(
              loan.personName,
              MoneyLoanSmsHelper.formatRupees(loan.amountRupees),
            )
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteMoney(loan)
            pendingDelete = null
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) {
          Text(strings.deleteBtn)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDelete = null }) { Text(strings.cancel) }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MoneyLoanCard(
  loan: MoneyLoanEntity,
  totalGiven: Double,
  totalGot: Double,
  pendingBalance: Double,
  txCount: Int,
  nowMillis: Long,
  language: AppLanguage,
  strings: UiStrings,
  onOpenPassbook: () -> Unit,
  onYouGave: () -> Unit,
  onYouGot: () -> Unit,
  onExtendTime: () -> Unit,
  onSendSms: () -> Unit,
  onToggleReturned: () -> Unit,
  onListen: () -> Unit,
  onRequestDelete: () -> Unit,
) {
  val semantic = MaterialTheme.swarVelColors
  val isDark = semantic.isDark
  val isOverdue = !loan.isReturned && loan.dueAtMillis <= nowMillis
  val dateFmt = remember(language) { SimpleDateFormat("dd MMM yyyy", language.toLocale()) }
  val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

  val statusLabel =
    when {
      loan.isReturned -> strings.moneyReturnedBadge
      isOverdue -> strings.moneyOverdueBadge
      else -> strings.moneyPendingBadge
    }
  val statusColor =
    when {
      loan.isReturned -> semantic.success
      isOverdue -> MaterialTheme.colorScheme.error
      else -> MaterialTheme.colorScheme.tertiary
    }

  val cardAccentColor =
    when {
      loan.isReturned -> semantic.slateDone
      isOverdue -> CoralAccentEnd
      else -> semantic.goldAccent
    }

  val cardContent: @Composable () -> Unit = {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .then(
            if (loan.isReturned) {
              Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            } else {
              Modifier
            }
          )
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ThreeDIconOrb(
          orbSize = 44.dp,
          cornerRadius = 999.dp,
          topColor = if (loan.isReturned) Emerald3DTop else HeroStartLight,
          bottomColor = if (loan.isReturned) Emerald3DDeep else HeroEndLight,
        ) {
          if (loan.isReturned) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = strings.moneyReturnedBadge,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          } else {
            Text(
              text = loan.personName.trim().firstOrNull()?.uppercase() ?: "₹",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
          }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = loan.personName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color =
              if (loan.isReturned) semantic.slateDone
              else MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          if (loan.phoneNumber.isNotBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = loan.phoneNumber,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          if (loan.isReturned && loan.returnedAtMillis > 0L) {
            Text(
              text = strings.moneyReturnedOnLabel(dateFmt.format(Date(loan.returnedAtMillis))),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = semantic.success,
              maxLines = 2,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            when {
              loan.isReturned -> semantic.successContainer
              isOverdue -> if (isDark) CoralAccentEnd else DarkAlertBadge
              else -> statusColor.copy(alpha = if (isDark) 0.28f else 0.14f)
            },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (loan.isReturned) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = semantic.onSuccessContainer,
                modifier = Modifier.size(13.dp),
              )
            }
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color =
                when {
                  loan.isReturned -> semantic.onSuccessContainer
                  isOverdue -> Color.White
                  else -> statusColor
                },
              maxLines = 1,
            )
          }
        }
      }

      // Section D: Clear Principal vs Remaining breakdown
      val displayedRemaining = if (loan.isReturned) 0.0 else pendingBalance
      WarmCreamCard(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("money_principal_remaining_${loan.id}"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.moneyPrincipalLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
              )
              Text(
                text = MoneyLoanSmsHelper.formatRupees(totalGiven),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color =
                  if (loan.isReturned) semantic.slateMuted
                  else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
              Text(
                text = strings.khataRemainingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
              )
              Text(
                text = MoneyLoanSmsHelper.formatRupees(displayedRemaining),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color =
                  when {
                    loan.isReturned -> semantic.success
                    isOverdue -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.secondary
                  },
                maxLines = 1,
              )
            }
          }
          if (totalGot > 0.005 || txCount > 1) {
            Text(
              text = "${strings.khataTotalGotStat}: ${MoneyLoanSmsHelper.formatRupees(totalGot)}",
              style = MaterialTheme.typography.labelSmall,
              color = semantic.khataGot,
              fontWeight = FontWeight.SemiBold,
              maxLines = 2,
            )
          }
        }
      }

      // Given Date + Due Date + Voice Reminder Status
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "${strings.moneyGivenDateLabel}: ${dateFmt.format(Date(loan.givenAtMillis))}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val reminderActive = loan.reminderEnabled && !loan.isReturned
        val dueFormatted = "${dateFmt.format(Date(loan.dueAtMillis))} • ${timeFmt.format(Date(loan.dueAtMillis))}"
        Surface(
          shape = RoundedCornerShape(999.dp),
          color =
            if (reminderActive) {
              MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            } else {
              MaterialTheme.colorScheme.surfaceVariant
            },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector =
                if (reminderActive) Icons.Rounded.NotificationsActive
                else Icons.Rounded.NotificationsOff,
              contentDescription = null,
              tint =
                when {
                  reminderActive && isOverdue -> MaterialTheme.colorScheme.error
                  reminderActive -> MaterialTheme.colorScheme.primary
                  else -> semantic.slateMuted
                },
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                if (reminderActive) strings.moneyReminderOnLabel(dueFormatted)
                else "${strings.moneyReminderOffLabel} • ${dateFmt.format(Date(loan.dueAtMillis))}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color =
                when {
                  reminderActive && isOverdue -> MaterialTheme.colorScheme.error
                  reminderActive -> MaterialTheme.colorScheme.onPrimaryContainer
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
              maxLines = 2,
            )
          }
        }
      }

      if (loan.notes.isNotBlank()) {
        Text(
          text = loan.notes,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      // 3D Khatabook quick entry & time extend row (FlowRow wraps cleanly at 200% font scale)
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ThreeDPushSurface(
          onClick = onYouGave,
          topColor = CoralAccentStart,
          midColor = CoralAccentEnd,
          deepColor = CoralAccentEnd,
          ledgeColor = CoralLedgeDeep,
          elevation = 5.dp,
          ledgeHeight = 2.5.dp,
          modifier = Modifier.testTag("money_gave_btn_${loan.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              Icons.Rounded.Add,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              strings.khataYouGaveBtn,
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
            )
          }
        }

        if (!loan.isReturned) {
          ThreeDPushSurface(
            onClick = onYouGot,
            topColor = Emerald3DTop,
            midColor = Emerald3DMid,
            deepColor = Emerald3DDeep,
            ledgeColor = Emerald3DDeep,
            elevation = 5.dp,
            ledgeHeight = 2.5.dp,
            modifier = Modifier.testTag("money_got_btn_${loan.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Rounded.Remove,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                strings.khataYouGotBtn,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
              )
            }
          }

          ThreeDPushSurface(
            onClick = onExtendTime,
            topColor = GoldTertiary,
            midColor = Azure3DMid,
            deepColor = Azure3DDeep,
            ledgeColor = CoralLedgeDeep,
            elevation = 5.dp,
            ledgeHeight = 2.5.dp,
            modifier = Modifier.testTag("money_extend_btn_${loan.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Rounded.Update,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                strings.khataExtendTimeBtn,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
              )
            }
          }
        }

        ThreeDSoftPill(
          onClick = onOpenPassbook,
          selected = false,
          modifier = Modifier.testTag("money_passbook_btn_${loan.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              strings.khataPassbookBtn,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
            )
          }
        }
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ThreeDPushSurface(
          onClick = onSendSms,
          topColor = Azure3DTop,
          midColor = Azure3DMid,
          deepColor = Azure3DDeep,
          ledgeColor = HeroStartLight,
          elevation = 4.dp,
          ledgeHeight = 2.dp,
          modifier = Modifier.testTag("money_sms_btn_${loan.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
              strings.moneySendSmsBtn,
              style = MaterialTheme.typography.labelMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
            )
          }
        }

        val returnedFg = semantic.success
        ThreeDSoftPill(
          onClick = onToggleReturned,
          selected = false,
          accentColor = returnedFg,
          modifier = Modifier.testTag("money_toggle_returned_${loan.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (loan.isReturned) Icons.Rounded.Restore else Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = returnedFg,
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
              text = if (loan.isReturned) strings.moneyReopenBtn else strings.moneyMarkReturnedBtn,
              style = MaterialTheme.typography.labelMedium,
              color = returnedFg,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onListen,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("money_listen_${loan.id}"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = strings.announceNow,
              tint = MaterialTheme.colorScheme.primary,
            )
          }
          IconButton(
            onClick = onRequestDelete,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("money_delete_${loan.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = strings.deleteBtn,
              tint = MaterialTheme.colorScheme.error,
            )
          }
        }
      }
    }
  }

  if (isOverdue) {
    BrandGradientHighlightCard(
      shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
      topRibbon = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.moneyOverdueBadge,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = MoneyLoanSmsHelper.formatRupees(pendingBalance),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
        }
      },
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(SwarVelSpacing.cardRadius))
          .clickable(onClick = onOpenPassbook)
          .testTag("money_loan_card_${loan.id}"),
    ) {
      cardContent()
    }
  } else {
    ThreeDCardSurface(
      shape = RoundedCornerShape(SwarVelSpacing.cardRadius),
      accentColor = cardAccentColor,
      highlighted = false,
      elevation = if (loan.isReturned) 2.dp else 5.dp,
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(SwarVelSpacing.cardRadius))
          .clickable(onClick = onOpenPassbook)
          .testTag("money_loan_card_${loan.id}"),
      content = cardContent,
    )
  }
}
