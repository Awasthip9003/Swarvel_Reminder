package com.example.ui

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
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneyTransactionEntity
import com.example.data.MoneyTransactionType
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.HeroMidLight
import com.example.ui.theme.HeroStartLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val MoneyCardBrush = Brush.linearGradient(listOf(HeroStartLight, HeroMidLight))

@Composable
fun MoneyGivenTodaySummaryCard(
  loans: List<MoneyLoanEntity>,
  nowMillis: Long,
  language: AppLanguage,
  strings: UiStrings,
  onAddMoneyClick: () -> Unit,
  onOpenLedger: () -> Unit,
  onSendSms: (MoneyLoanEntity) -> Unit,
  onToggleReturned: (MoneyLoanEntity) -> Unit,
  onExtendTime: (MoneyLoanEntity) -> Unit = {},
) {
  val pendingLoans = remember(loans) { loans.filter { !it.isReturned && it.reminderEnabled } }
  val totalPending = remember(pendingLoans) { pendingLoans.sumOf { it.amountRupees } }
  val dateFmt = remember(language) { SimpleDateFormat("dd MMM", language.toLocale()) }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
    shadowElevation = 3.dp,
    modifier = Modifier.fillMaxWidth().testTag("today_money_summary_card"),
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
        Box(
          modifier =
            Modifier.size(42.dp)
              .clip(RoundedCornerShape(13.dp))
              .background(MoneyCardBrush),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.CurrencyRupee,
            contentDescription = strings.moneySummaryTitle,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = strings.moneySummaryTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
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
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        TextButton(
          onClick = onOpenLedger,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("open_money_ledger_button"),
        ) {
          Text(strings.moneyViewAllBtn, fontWeight = FontWeight.Bold)
        }
      }

      if (pendingLoans.isNotEmpty()) {
        pendingLoans.take(2).forEach { loan ->
          val isOverdue = !loan.isReturned && loan.dueAtMillis <= nowMillis
          Surface(
            shape = RoundedCornerShape(14.dp),
            color =
              if (isOverdue) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border =
              BorderStroke(
                1.dp,
                if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
              ),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onOpenLedger),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${loan.personName} • ${MoneyLoanSmsHelper.formatRupees(loan.amountRupees)}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    "${strings.moneyDueDateLabel}: ${dateFmt.format(Date(loan.dueAtMillis))}" +
                      if (isOverdue) " • ${strings.moneyOverdueBadge}" else "",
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
                  tint = AmberAccent,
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
                  tint = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onAddMoneyClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("today_add_money_btn"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(strings.moneyAddBtn, fontWeight = FontWeight.Bold)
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
) {
  var filter by rememberSaveable { mutableStateOf(MoneyLedgerFilter.ALL) }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedLoanId by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingDelete by remember { mutableStateOf<MoneyLoanEntity?>(null) }
  var extendingLoan by remember { mutableStateOf<MoneyLoanEntity?>(null) }
  var txDialogTarget by remember { mutableStateOf<Pair<MoneyLoanEntity, MoneyTransactionType>?>(null) }

  val transactionsByLoan =
    remember(transactions) { transactions.groupBy { it.loanId } }

  val selectedLoan = remember(loans, selectedLoanId) { loans.firstOrNull { it.id == selectedLoanId } }

  if (selectedLoan != null) {
    MoneyKhataPersonDetailView(
      loan = selectedLoan,
      transactions = transactionsByLoan[selectedLoan.id].orEmpty(),
      nowMillis = nowMillis,
      language = language,
      strings = strings,
      onBack = { selectedLoanId = null },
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item(key = "money_header_card") {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            shadowElevation = 5.dp,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MoneyCardBrush)
                .testTag("money_ledger_summary_card"),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = strings.moneySummaryTitle,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f),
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
                      text = MoneyLoanSmsHelper.formatRupees(grandGiven),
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
                      text = MoneyLoanSmsHelper.formatRupees(grandGot),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                    )
                  }
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = onAddMoney,
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = Color.White,
                      contentColor = HeroStartLight,
                    ),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("ledger_add_money_btn"),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(strings.moneyAddBtn, fontWeight = FontWeight.Bold, maxLines = 1)
                }
              }
            }
          }
        }

        // Export & Send All Transactions PDF Card
        if (loans.isNotEmpty()) {
          item(key = "money_all_pdf_card") {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth().testTag("all_transactions_pdf_card"),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PictureAsPdf,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                  modifier = Modifier.size(20.dp),
                )
                Text(
                  text = strings.khataAllPdfLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                OutlinedButton(
                  onClick = { onSaveAllPdf(loans, transactionsByLoan) },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("save_all_money_pdf_btn"),
                ) {
                  Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(strings.khataSavePdfBtn, maxLines = 1)
                }
                Button(
                  onClick = { onSendAllPdf(loans, transactionsByLoan) },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("send_all_money_pdf_btn"),
                ) {
                  Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(Modifier.width(4.dp))
                  Text(strings.khataSendPdfBtn, maxLines = 1)
                }
              }
            }
          }

          item(key = "money_search_bar") {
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
                    Icon(Icons.Rounded.Close, contentDescription = strings.closeBtn)
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(999.dp),
              modifier = Modifier.fillMaxWidth().testTag("money_search_input"),
            )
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
                  Surface(
                    shape = RoundedCornerShape(999.dp),
                    color =
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surface,
                    border =
                      BorderStroke(
                        width = if (selected) 1.4.dp else 1.dp,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                      ),
                    modifier =
                      Modifier.clip(RoundedCornerShape(999.dp))
                        .clickable { filter = option }
                        .minimumInteractiveComponentSize()
                        .testTag(tag),
                  ) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                  }
                }
            }
          }
        }

        if (displayed.isEmpty()) {
          item(key = "money_empty") {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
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
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = strings.moneyEmptyDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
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
              onOpenPassbook = { selectedLoanId = loan.id },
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

@Composable
private fun MoneyLoanCard(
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
  val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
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
      loan.isReturned -> MaterialTheme.colorScheme.tertiary
      isOverdue -> MaterialTheme.colorScheme.error
      else -> AmberAccent
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border =
      BorderStroke(
        width = if (isOverdue) 1.5.dp else 1.dp,
        color =
          if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
      ),
    shadowElevation = 2.dp,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onOpenPassbook)
        .testTag("money_loan_card_${loan.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier =
            Modifier.size(42.dp)
              .clip(CircleShape)
              .background(
                if (loan.isReturned) MaterialTheme.colorScheme.tertiaryContainer
                else MaterialTheme.colorScheme.primaryContainer
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = loan.personName.trim().firstOrNull()?.uppercase() ?: "₹",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color =
              if (loan.isReturned) MaterialTheme.colorScheme.onTertiaryContainer
              else MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = loan.personName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textDecoration = if (loan.isReturned) TextDecoration.LineThrough else null,
            maxLines = 1,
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
          if (totalGot > 0.005 || txCount > 1) {
            Text(
              text =
                "${strings.khataTotalGivenStat}: ${MoneyLoanSmsHelper.formatRupees(totalGiven)} • ${strings.khataTotalGotStat}: ${MoneyLoanSmsHelper.formatRupees(totalGot)}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text =
              if (loan.isReturned) MoneyLoanSmsHelper.formatRupees(totalGiven)
              else MoneyLoanSmsHelper.formatRupees(pendingBalance),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color =
              if (loan.isReturned) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.primary,
          )
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = statusColor.copy(alpha = if (isDark) 0.25f else 0.14f),
          ) {
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = statusColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${strings.moneyGivenDateLabel}: ${dateFmt.format(Date(loan.givenAtMillis))}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (loan.reminderEnabled && !loan.isReturned) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = strings.moneyVoiceReminderToggle,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
          }
          Text(
            text =
              "${strings.moneyDueDateLabel}: ${dateFmt.format(Date(loan.dueAtMillis))} • ${timeFmt.format(Date(loan.dueAtMillis))}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
          )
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

      // Khatabook quick entry & time extend row
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onYouGave,
          shape = RoundedCornerShape(999.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("money_gave_btn_${loan.id}"),
        ) {
          Icon(
            Icons.Rounded.Add,
            contentDescription = null,
            tint = Color(0xFFC62828),
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(strings.khataYouGaveBtn, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
        }

        if (!loan.isReturned) {
          OutlinedButton(
            onClick = onYouGot,
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("money_got_btn_${loan.id}"),
          ) {
            Icon(
              Icons.Rounded.Remove,
              contentDescription = null,
              tint = Color(0xFF1B7A43),
              modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(strings.khataYouGotBtn, color = Color(0xFF1B7A43), fontWeight = FontWeight.Bold)
          }

          FilledTonalButton(
            onClick = onExtendTime,
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("money_extend_btn_${loan.id}"),
          ) {
            Icon(Icons.Rounded.Update, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(strings.khataExtendTimeBtn, fontWeight = FontWeight.Bold)
          }
        }

        TextButton(
          onClick = onOpenPassbook,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("money_passbook_btn_${loan.id}"),
        ) {
          Text(strings.khataPassbookBtn, fontWeight = FontWeight.Bold)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilledTonalButton(
          onClick = onSendSms,
          shape = RoundedCornerShape(999.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("money_sms_btn_${loan.id}"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(strings.moneySendSmsBtn, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
          onClick = onToggleReturned,
          shape = RoundedCornerShape(999.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("money_toggle_returned_${loan.id}"),
        ) {
          Icon(
            imageVector = if (loan.isReturned) Icons.Rounded.Restore else Icons.Rounded.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(15.dp),
          )
          Spacer(Modifier.width(5.dp))
          Text(
            text = if (loan.isReturned) strings.moneyReopenBtn else strings.moneyMarkReturnedBtn,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Spacer(Modifier.weight(1f))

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
