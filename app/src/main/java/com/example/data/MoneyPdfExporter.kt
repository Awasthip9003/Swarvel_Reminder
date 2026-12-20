package com.example.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MoneyPdfExporter {
  private const val PAGE_WIDTH = 595 // A4 width in pt (72 dpi)
  private const val PAGE_HEIGHT = 842 // A4 height in pt
  private const val MARGIN = 32f
  private const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN

  private const val COLOR_BRAND = 0xFFC2410C.toInt()
  private const val COLOR_BRAND_GOLD = 0xFFF59E0B.toInt()
  private const val COLOR_BRAND_LIGHT = 0xFFFFF1E6.toInt()
  private const val COLOR_GAVE = 0xFFB91C1C.toInt()
  private const val COLOR_GOT = 0xFF15803D.toInt()
  private const val COLOR_EXTEND = 0xFFB45309.toInt()
  private const val COLOR_TEXT_DARK = 0xFF1F1916.toInt()
  private const val COLOR_TEXT_MUTED = 0xFF6B5D54.toInt()
  private const val COLOR_BORDER = 0xFFE6D9CE.toInt()
  private const val COLOR_ROW_ALT = 0xFFFAF6F2.toInt()

  private const val DEV_EMAIL = "awasthip9003@gmail.com"
  private const val DEV_GITHUB = "github.com/Awasthip9003"
  private const val DEV_INSTAGRAM = "@Awasthip1567"

  private data class PdfLabels(
    val brandTitle: String,
    val personReportSubtitle: String,
    val allReportSubtitle: String,
    val generatedOn: String,
    val ownerLabel: String,
    val personLabel: String,
    val phoneLabel: String,
    val givenDateLabel: String,
    val dueDateLabel: String,
    val statusLabel: String,
    val statusPending: String,
    val statusSettled: String,
    val totalGivenLabel: String,
    val totalGotLabel: String,
    val netPendingLabel: String,
    val accountsSummaryTitle: String,
    val transactionsTitle: String,
    val colDate: String,
    val colPerson: String,
    val colType: String,
    val colNote: String,
    val colAmount: String,
    val colBalance: String,
    val typeGave: String,
    val typeGot: String,
    val typeExtended: String,
    val extendedDetail: (String, String) -> String,
    val pageLabel: (Int) -> String,
    val emptyTransactions: String,
    val devContactTitle: String,
    val devAppCredit: String,
  ) {
    companion object {
      fun forLanguage(lang: AppLanguage): PdfLabels =
        when (lang) {
          AppLanguage.MARATHI ->
            PdfLabels(
              brandTitle = "दिलेले पैसे व्यवहार पत्रक • SwarVel",
              personReportSubtitle = "वैयक्तिक उधारी व व्यवहार तपशील (PDF)",
              allReportSubtitle = "सर्व व्यक्तींचे व्यवहार व येणे बाकी अहवाल (PDF)",
              generatedOn = "तयार दिनांक",
              ownerLabel = "खाते मालक",
              personLabel = "व्यक्ती",
              phoneLabel = "मोबाईल",
              givenDateLabel = "प्रारंभ दिनांक",
              dueDateLabel = "परतफेड तारीख",
              statusLabel = "स्थिती",
              statusPending = "येणे बाकी",
              statusSettled = "पूर्ण मिळाले",
              totalGivenLabel = "एकूण दिलेली रक्कम",
              totalGotLabel = "एकूण मिळालेली रक्कम",
              netPendingLabel = "सध्या येणे बाकी",
              accountsSummaryTitle = "व्यक्तीनिहाय खाते सारांश",
              transactionsTitle = "सर्व व्यवहारांची यादी (Passbook)",
              colDate = "तारीख",
              colPerson = "व्यक्ती",
              colType = "प्रकार",
              colNote = "तपशील / नोंद",
              colAmount = "रक्कम",
              colBalance = "शिल्लक",
              typeGave = "दिले (+)",
              typeGot = "मिळाले (-)",
              typeExtended = "मुदत वाढ",
              extendedDetail = { prev, next -> "$prev → $next" },
              pageLabel = { p -> "पान $p" },
              emptyTransactions = "अद्याप कोणतेही व्यवहार नोंदवलेले नाहीत.",
              devContactTitle = "डेव्हलपर संपर्क • अवस्थी प्रदिप",
              devAppCredit = "दिलेले पैसे नोंद • SwarVel",
            )

          AppLanguage.HINDI ->
            PdfLabels(
              brandTitle = "दिए गए पैसे लेनदेन विवरण • SwarVel",
              personReportSubtitle = "व्यक्तिगत उधार व लेनदेन विवरण (PDF)",
              allReportSubtitle = "सभी व्यक्तियों का लेनदेन व बकाया रिपोर्ट (PDF)",
              generatedOn = "तैयार दिनांक",
              ownerLabel = "खाता धारक",
              personLabel = "व्यक्ति",
              phoneLabel = "मोबाइल",
              givenDateLabel = "शुरुआत दिनांक",
              dueDateLabel = "वापसी तारीख",
              statusLabel = "स्थिति",
              statusPending = "लेना बाकी",
              statusSettled = "पूर्ण प्राप्त",
              totalGivenLabel = "कुल दी गई राशि",
              totalGotLabel = "कुल प्राप्त राशि",
              netPendingLabel = "वर्तमान बकाया",
              accountsSummaryTitle = "व्यक्तिवार खाता सारांश",
              transactionsTitle = "सभी लेनदेन की सूची (Passbook)",
              colDate = "तारीख",
              colPerson = "व्यक्ति",
              colType = "प्रकार",
              colNote = "विवरण / नोट",
              colAmount = "राशि",
              colBalance = "शेष",
              typeGave = "दिए (+)",
              typeGot = "मिले (-)",
              typeExtended = "तारीख बढ़ी",
              extendedDetail = { prev, next -> "$prev → $next" },
              pageLabel = { p -> "पृष्ठ $p" },
              emptyTransactions = "अभी तक कोई लेनदेन दर्ज नहीं है।",
              devContactTitle = "डेवलपर संपर्क • अवस्थी प्रदीप",
              devAppCredit = "दिए गए पैसे • SwarVel",
            )

          AppLanguage.ENGLISH ->
            PdfLabels(
              brandTitle = "Money Given Statement • SwarVel",
              personReportSubtitle = "Personal Lending & Payment Passbook (PDF)",
              allReportSubtitle = "All Accounts & Transactions Statement (PDF)",
              generatedOn = "Generated on",
              ownerLabel = "Prepared by",
              personLabel = "Person",
              phoneLabel = "Mobile",
              givenDateLabel = "Start Date",
              dueDateLabel = "Due Date",
              statusLabel = "Status",
              statusPending = "Pending",
              statusSettled = "Settled",
              totalGivenLabel = "Total Given",
              totalGotLabel = "Total Received",
              netPendingLabel = "Net Balance Due",
              accountsSummaryTitle = "Account Summary by Person",
              transactionsTitle = "Transactions Ledger (Passbook)",
              colDate = "Date",
              colPerson = "Person",
              colType = "Type",
              colNote = "Note / Details",
              colAmount = "Amount",
              colBalance = "Balance",
              typeGave = "You Gave (+)",
              typeGot = "You Got (-)",
              typeExtended = "Time Extended",
              extendedDetail = { prev, next -> "$prev → $next" },
              pageLabel = { p -> "Page $p" },
              emptyTransactions = "No transactions recorded yet.",
              devContactTitle = "Developer Contact • Awasthi Pradip",
              devAppCredit = "Money Given • SwarVel",
            )
        }
    }
  }

  fun suggestedPersonFileName(loan: MoneyLoanEntity): String {
    val cleanName =
      loan.personName
        .trim()
        .replace(Regex("[^\\p{L}\\p{M}\\p{N}_-]+"), "_")
        .trim('_')
        .ifBlank { "Account" }
    val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    return "${cleanName}_${dateStamp}_SwarVel.pdf"
  }

  fun suggestedAllLedgerFileName(): String {
    val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    return "All_Money_Transactions_${dateStamp}_SwarVel.pdf"
  }

  internal interface PdfCanvasBackend {
    fun beginPage(width: Int, height: Int, pageNumber: Int): Canvas

    fun endPage()

    fun writeAndClose(outputStream: OutputStream)
  }

  internal class AndroidPdfDocumentBackend : PdfCanvasBackend {
    private val pdf = PdfDocument()
    private var activePage: PdfDocument.Page? = null

    override fun beginPage(width: Int, height: Int, pageNumber: Int): Canvas {
      val info = PdfDocument.PageInfo.Builder(width, height, pageNumber).create()
      val page = pdf.startPage(info)
      activePage = page
      return page.canvas
    }

    override fun endPage() {
      activePage?.let { pdf.finishPage(it) }
      activePage = null
    }

    override fun writeAndClose(outputStream: OutputStream) {
      pdf.writeTo(outputStream)
      pdf.close()
    }
  }

  fun writePersonStatementPdf(
    outputStream: OutputStream,
    loan: MoneyLoanEntity,
    transactions: List<MoneyTransactionEntity>,
    ownerName: String,
    language: AppLanguage,
  ) {
    writePersonStatementPdfWithBackend(
      outputStream = outputStream,
      loan = loan,
      transactions = transactions,
      ownerName = ownerName,
      language = language,
      backend = AndroidPdfDocumentBackend(),
    )
  }

  internal fun writePersonStatementPdfWithBackend(
    outputStream: OutputStream,
    loan: MoneyLoanEntity,
    transactions: List<MoneyTransactionEntity>,
    ownerName: String,
    language: AppLanguage,
    backend: PdfCanvasBackend,
  ) {
    val labels = PdfLabels.forLanguage(language)
    val locale = language.toLocale()
    val dateFmt = SimpleDateFormat("dd MMM yyyy", locale)
    val dateTimeFmt = SimpleDateFormat("dd MMM yy, hh:mm a", locale)
    val sortedTxns = transactions.sortedBy { it.timestampMillis }
    val totals = MoneyLoanSmsHelper.computeAccountTotals(loan, sortedTxns)

    val writer = PageWriter(backend, labels)
    writer.startNewPage()
    writer.drawHeader(
      title = labels.brandTitle,
      subtitle = labels.personReportSubtitle,
      ownerName = ownerName,
      generatedStr = dateTimeFmt.format(Date()),
    )

    // Person info card
    writer.ensureSpace(78f)
    writer.drawInfoCard(
      rows =
        listOf(
          "${labels.personLabel}: ${loan.personName}" to
            "${labels.phoneLabel}: ${loan.phoneNumber.ifBlank { "—" }}",
          "${labels.givenDateLabel}: ${dateFmt.format(Date(loan.givenAtMillis))}" to
            "${labels.dueDateLabel}: ${dateFmt.format(Date(loan.dueAtMillis))}",
          "${labels.statusLabel}: ${if (loan.isReturned) labels.statusSettled else labels.statusPending}" to
            if (loan.notes.isNotBlank()) loan.notes else "",
        )
    )

    // Summary KPI strip
    writer.drawThreeStatBoxes(
      left = labels.totalGivenLabel to MoneyLoanSmsHelper.formatRupees(totals.totalGiven),
      leftColor = COLOR_GAVE,
      center = labels.totalGotLabel to MoneyLoanSmsHelper.formatRupees(totals.totalReceived),
      centerColor = COLOR_GOT,
      right = labels.netPendingLabel to MoneyLoanSmsHelper.formatRupees(totals.pendingBalance),
      rightColor = if (totals.pendingBalance > 0.0) COLOR_BRAND else COLOR_GOT,
    )

    writer.drawSectionHeading(labels.transactionsTitle)

    val colWidths = floatArrayOf(82f, 76f, 203f, 85f, 85f) // sums to 531 = CONTENT_WIDTH
    val headers = arrayOf(labels.colDate, labels.colType, labels.colNote, labels.colAmount, labels.colBalance)
    writer.drawTableHeader(headers, colWidths)

    if (sortedTxns.isEmpty()) {
      writer.drawEmptyNotice(labels.emptyTransactions)
    } else {
      var runningBalance = 0.0
      sortedTxns.forEachIndexed { index, tx ->
        when (tx.transactionType) {
          MoneyTransactionType.GIVEN -> runningBalance += tx.amountRupees
          MoneyTransactionType.RECEIVED -> runningBalance = (runningBalance - tx.amountRupees).coerceAtLeast(0.0)
          MoneyTransactionType.DUE_EXTENDED -> Unit
        }

        val typeStr: String
        val typeColor: Int
        val amountStr: String
        val noteStr: String
        when (tx.transactionType) {
          MoneyTransactionType.GIVEN -> {
            typeStr = labels.typeGave
            typeColor = COLOR_GAVE
            amountStr = "+${MoneyLoanSmsHelper.formatRupees(tx.amountRupees)}"
            noteStr = tx.note.ifBlank { "—" }
          }
          MoneyTransactionType.RECEIVED -> {
            typeStr = labels.typeGot
            typeColor = COLOR_GOT
            amountStr = "-${MoneyLoanSmsHelper.formatRupees(tx.amountRupees)}"
            noteStr = tx.note.ifBlank { "—" }
          }
          MoneyTransactionType.DUE_EXTENDED -> {
            typeStr = labels.typeExtended
            typeColor = COLOR_EXTEND
            amountStr = "—"
            val extRange =
              labels.extendedDetail(
                dateFmt.format(Date(tx.previousDueAtMillis)),
                dateFmt.format(Date(tx.newDueAtMillis)),
              )
            noteStr = if (tx.note.isNotBlank()) "$extRange (${tx.note})" else extRange
          }
        }

        val cells =
          arrayOf(
            dateTimeFmt.format(Date(tx.timestampMillis)),
            typeStr,
            noteStr,
            amountStr,
            MoneyLoanSmsHelper.formatRupees(runningBalance),
          )
        val cellColors = intArrayOf(COLOR_TEXT_DARK, typeColor, COLOR_TEXT_MUTED, typeColor, COLOR_TEXT_DARK)
        writer.drawTableRow(
          cells = cells,
          colWidths = colWidths,
          cellColors = cellColors,
          shaded = index % 2 == 1,
          repeatHeader = headers,
        )
      }
    }

    writer.finishCurrentPage()
    backend.writeAndClose(outputStream)
  }

  fun writeAllTransactionsPdf(
    outputStream: OutputStream,
    loans: List<MoneyLoanEntity>,
    transactionsByLoan: Map<String, List<MoneyTransactionEntity>>,
    ownerName: String,
    language: AppLanguage,
  ) {
    writeAllTransactionsPdfWithBackend(
      outputStream = outputStream,
      loans = loans,
      transactionsByLoan = transactionsByLoan,
      ownerName = ownerName,
      language = language,
      backend = AndroidPdfDocumentBackend(),
    )
  }

  internal fun writeAllTransactionsPdfWithBackend(
    outputStream: OutputStream,
    loans: List<MoneyLoanEntity>,
    transactionsByLoan: Map<String, List<MoneyTransactionEntity>>,
    ownerName: String,
    language: AppLanguage,
    backend: PdfCanvasBackend,
  ) {
    val labels = PdfLabels.forLanguage(language)
    val locale = language.toLocale()
    val dateFmt = SimpleDateFormat("dd MMM yyyy", locale)
    val dateTimeFmt = SimpleDateFormat("dd MMM yy, hh:mm a", locale)

    var grandGiven = 0.0
    var grandReceived = 0.0
    var grandPending = 0.0
    val loanTotals =
      loans.associate { loan ->
        val txns = transactionsByLoan[loan.id].orEmpty()
        val totals = MoneyLoanSmsHelper.computeAccountTotals(loan, txns)
        grandGiven += totals.totalGiven
        grandReceived += totals.totalReceived
        grandPending += totals.pendingBalance
        loan.id to totals
      }

    val writer = PageWriter(backend, labels)
    writer.startNewPage()
    writer.drawHeader(
      title = labels.brandTitle,
      subtitle = labels.allReportSubtitle,
      ownerName = ownerName,
      generatedStr = dateTimeFmt.format(Date()),
    )

    writer.drawThreeStatBoxes(
      left = labels.totalGivenLabel to MoneyLoanSmsHelper.formatRupees(grandGiven),
      leftColor = COLOR_GAVE,
      center = labels.totalGotLabel to MoneyLoanSmsHelper.formatRupees(grandReceived),
      centerColor = COLOR_GOT,
      right = labels.netPendingLabel to MoneyLoanSmsHelper.formatRupees(grandPending),
      rightColor = if (grandPending > 0.0) COLOR_BRAND else COLOR_GOT,
    )

    // 1. Account Summary Table
    writer.drawSectionHeading(labels.accountsSummaryTitle)
    val summaryWidths = floatArrayOf(130f, 80f, 82f, 82f, 85f, 72f) // = 531
    val summaryHeaders =
      arrayOf(
        labels.colPerson,
        labels.dueDateLabel,
        labels.totalGivenLabel,
        labels.totalGotLabel,
        labels.netPendingLabel,
        labels.statusLabel,
      )
    writer.drawTableHeader(summaryHeaders, summaryWidths)

    if (loans.isEmpty()) {
      writer.drawEmptyNotice(labels.emptyTransactions)
    } else {
      loans.forEachIndexed { idx, loan ->
        val totals = loanTotals[loan.id] ?: MoneyAccountTotals(loan.amountRupees, 0.0, loan.amountRupees)
        val phonePart = if (loan.phoneNumber.isNotBlank()) "\n${loan.phoneNumber}" else ""
        val cells =
          arrayOf(
            "${loan.personName}$phonePart",
            dateFmt.format(Date(loan.dueAtMillis)),
            MoneyLoanSmsHelper.formatRupees(totals.totalGiven),
            MoneyLoanSmsHelper.formatRupees(totals.totalReceived),
            MoneyLoanSmsHelper.formatRupees(totals.pendingBalance),
            if (loan.isReturned) labels.statusSettled else labels.statusPending,
          )
        val colors =
          intArrayOf(
            COLOR_TEXT_DARK,
            COLOR_TEXT_MUTED,
            COLOR_GAVE,
            COLOR_GOT,
            if (totals.pendingBalance > 0) COLOR_BRAND else COLOR_GOT,
            if (loan.isReturned) COLOR_GOT else COLOR_EXTEND,
          )
        writer.drawTableRow(
          cells = cells,
          colWidths = summaryWidths,
          cellColors = colors,
          shaded = idx % 2 == 1,
          repeatHeader = summaryHeaders,
        )
      }
    }

    // 2. Full Chronological Ledger Table across all accounts
    writer.drawSectionHeading(labels.transactionsTitle)
    val loanById = loans.associateBy { it.id }
    val allTxns =
      loans.flatMap { loan -> transactionsByLoan[loan.id].orEmpty() }.sortedByDescending { it.timestampMillis }
    val txWidths = floatArrayOf(78f, 96f, 72f, 200f, 85f) // = 531
    val txHeaders = arrayOf(labels.colDate, labels.colPerson, labels.colType, labels.colNote, labels.colAmount)
    writer.drawTableHeader(txHeaders, txWidths)

    if (allTxns.isEmpty()) {
      writer.drawEmptyNotice(labels.emptyTransactions)
    } else {
      allTxns.forEachIndexed { idx, tx ->
        val person = loanById[tx.loanId]?.personName ?: "—"
        val typeStr: String
        val typeColor: Int
        val amountStr: String
        val noteStr: String
        when (tx.transactionType) {
          MoneyTransactionType.GIVEN -> {
            typeStr = labels.typeGave
            typeColor = COLOR_GAVE
            amountStr = "+${MoneyLoanSmsHelper.formatRupees(tx.amountRupees)}"
            noteStr = tx.note.ifBlank { "—" }
          }
          MoneyTransactionType.RECEIVED -> {
            typeStr = labels.typeGot
            typeColor = COLOR_GOT
            amountStr = "-${MoneyLoanSmsHelper.formatRupees(tx.amountRupees)}"
            noteStr = tx.note.ifBlank { "—" }
          }
          MoneyTransactionType.DUE_EXTENDED -> {
            typeStr = labels.typeExtended
            typeColor = COLOR_EXTEND
            amountStr = "—"
            val range =
              labels.extendedDetail(
                dateFmt.format(Date(tx.previousDueAtMillis)),
                dateFmt.format(Date(tx.newDueAtMillis)),
              )
            noteStr = if (tx.note.isNotBlank()) "$range (${tx.note})" else range
          }
        }
        val cells =
          arrayOf(
            dateTimeFmt.format(Date(tx.timestampMillis)),
            person,
            typeStr,
            noteStr,
            amountStr,
          )
        val colors = intArrayOf(COLOR_TEXT_MUTED, COLOR_TEXT_DARK, typeColor, COLOR_TEXT_MUTED, typeColor)
        writer.drawTableRow(
          cells = cells,
          colWidths = txWidths,
          cellColors = colors,
          shaded = idx % 2 == 1,
          repeatHeader = txHeaders,
        )
      }
    }

    writer.finishCurrentPage()
    backend.writeAndClose(outputStream)
  }

  fun sharePersonStatementPdf(
    context: Context,
    loan: MoneyLoanEntity,
    transactions: List<MoneyTransactionEntity>,
    ownerName: String,
    language: AppLanguage,
    chooserTitle: String,
  ): Boolean {
    return runCatching {
        val dir = File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
        val file = File(dir, suggestedPersonFileName(loan))
        FileOutputStream(file).use { out ->
          writePersonStatementPdf(out, loan, transactions, ownerName, language)
        }
        sharePdfFile(context, file, chooserTitle, loan.personName)
      }
      .getOrDefault(false)
  }

  fun shareAllTransactionsPdf(
    context: Context,
    loans: List<MoneyLoanEntity>,
    transactionsByLoan: Map<String, List<MoneyTransactionEntity>>,
    ownerName: String,
    language: AppLanguage,
    chooserTitle: String,
  ): Boolean {
    return runCatching {
        val dir = File(context.cacheDir, "shared_pdfs").apply { mkdirs() }
        val file = File(dir, suggestedAllLedgerFileName())
        FileOutputStream(file).use { out ->
          writeAllTransactionsPdf(out, loans, transactionsByLoan, ownerName, language)
        }
        sharePdfFile(context, file, chooserTitle, chooserTitle)
      }
      .getOrDefault(false)
  }

  private fun sharePdfFile(
    context: Context,
    file: File,
    chooserTitle: String,
    subject: String,
  ): Boolean {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        clipData = ClipData.newRawUri(file.name, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    val chooser =
      Intent.createChooser(sendIntent, chooserTitle).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(chooser)
    return true
  }

  private class PageWriter(
    private val backend: PdfCanvasBackend,
    private val labels: PdfLabels,
  ) {
    private var pageNumber = 0
    private var hasActivePage = false
    private lateinit var canvas: Canvas
    private var cursorY = MARGIN

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 0.8f
        color = COLOR_BORDER
      }
    private val titlePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 15f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    private val subtitlePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFEDD5.toInt()
        textSize = 9.5f
      }
    private val headingPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_BRAND
        textSize = 11.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    private val bodyPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_TEXT_DARK
        textSize = 8.8f
      }
    private val headerCellPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = COLOR_TEXT_DARK
        textSize = 8.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }

    fun startNewPage() {
      finishCurrentPage()
      pageNumber++
      canvas = backend.beginPage(PAGE_WIDTH, PAGE_HEIGHT, pageNumber)
      hasActivePage = true
      cursorY = MARGIN
    }

    fun finishCurrentPage() {
      if (!hasActivePage) return

      val footerTop = PAGE_HEIGHT - 56f
      canvas.drawLine(MARGIN, footerTop, MARGIN + CONTENT_WIDTH, footerTop, strokePaint)

      // Bottom-left: page number and statement credit
      val pagePaint =
        TextPaint(bodyPaint).apply {
          color = COLOR_TEXT_DARK
          textSize = 8.2f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val creditPaint =
        TextPaint(bodyPaint).apply {
          color = COLOR_TEXT_MUTED
          textSize = 7.4f
        }
      drawStaticText(labels.pageLabel(pageNumber), pagePaint, MARGIN, footerTop + 9f, 220f)
      drawStaticText(labels.devAppCredit, creditPaint, MARGIN, footerTop + 22f, 220f)

      // Bottom-right corner: Developer Contact card
      val cardW = 282f
      val cardH = 38f
      val cardRight = MARGIN + CONTENT_WIDTH
      val cardLeft = cardRight - cardW
      val cardTop = footerTop + 5f
      val cardRect = RectF(cardLeft, cardTop, cardRight, cardTop + cardH)
      fillPaint.color = COLOR_ROW_ALT
      canvas.drawRoundRect(cardRect, 6f, 6f, fillPaint)
      canvas.drawRoundRect(cardRect, 6f, 6f, strokePaint)

      // Brand accent bar along left edge of contact card
      fillPaint.color = COLOR_BRAND
      canvas.drawRoundRect(
        RectF(cardLeft, cardTop, cardLeft + 3.5f, cardTop + cardH),
        3f,
        3f,
        fillPaint,
      )

      val contactHeaderPaint =
        TextPaint(bodyPaint).apply {
          color = COLOR_BRAND
          textSize = 7.8f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
      val contactEmailPaint =
        TextPaint(bodyPaint).apply {
          color = COLOR_TEXT_DARK
          textSize = 7.1f
        }
      val contactSocialPaint =
        TextPaint(bodyPaint).apply {
          color = COLOR_TEXT_MUTED
          textSize = 6.8f
        }

      val textX = cardLeft + 9f
      val textW = cardW - 14f
      drawStaticText(labels.devContactTitle, contactHeaderPaint, textX, cardTop + 4f, textW)
      drawStaticText("Email: $DEV_EMAIL", contactEmailPaint, textX, cardTop + 14.5f, textW)
      drawStaticText(
        "GitHub: $DEV_GITHUB  •  IG: $DEV_INSTAGRAM",
        contactSocialPaint,
        textX,
        cardTop + 24.5f,
        textW,
      )

      backend.endPage()
      hasActivePage = false
    }

    fun ensureSpace(neededHeight: Float, repeatHeader: Array<String>? = null, colWidths: FloatArray? = null) {
      if (cursorY + neededHeight > PAGE_HEIGHT - 64f) {
        startNewPage()
        if (repeatHeader != null && colWidths != null) {
          drawTableHeader(repeatHeader, colWidths)
        }
      }
    }

    fun drawHeader(title: String, subtitle: String, ownerName: String, generatedStr: String) {
      val boxHeight = 66f
      fillPaint.color = COLOR_BRAND
      canvas.drawRoundRect(
        RectF(MARGIN, cursorY, MARGIN + CONTENT_WIDTH, cursorY + boxHeight),
        10f,
        10f,
        fillPaint,
      )
      // Warm golden accent stripe along the bottom edge of header banner
      fillPaint.color = COLOR_BRAND_GOLD
      canvas.drawRoundRect(
        RectF(MARGIN + 10f, cursorY + boxHeight - 4f, MARGIN + CONTENT_WIDTH - 10f, cursorY + boxHeight),
        2f,
        2f,
        fillPaint,
      )
      drawStaticText(title, titlePaint, MARGIN + 14f, cursorY + 11f, CONTENT_WIDTH - 28f)
      drawStaticText(subtitle, subtitlePaint, MARGIN + 14f, cursorY + 33f, CONTENT_WIDTH - 240f)
      val metaText =
        buildString {
          if (ownerName.isNotBlank()) append("${labels.ownerLabel}: $ownerName  •  ")
          append("${labels.generatedOn}: $generatedStr")
        }
      drawStaticText(metaText, subtitlePaint, MARGIN + 14f, cursorY + 46f, CONTENT_WIDTH - 28f)
      cursorY += boxHeight + 12f
    }

    fun drawInfoCard(rows: List<Pair<String, String>>) {
      fillPaint.color = COLOR_ROW_ALT
      val lineH = 17f
      val boxH = rows.size * lineH + 14f
      val rect = RectF(MARGIN, cursorY, MARGIN + CONTENT_WIDTH, cursorY + boxH)
      canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
      canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
      var rowY = cursorY + 8f
      rows.forEach { (left, right) ->
        drawStaticText(left, bodyPaint, MARGIN + 10f, rowY, CONTENT_WIDTH * 0.5f - 14f)
        if (right.isNotBlank()) {
          drawStaticText(right, bodyPaint, MARGIN + CONTENT_WIDTH * 0.5f + 4f, rowY, CONTENT_WIDTH * 0.5f - 14f)
        }
        rowY += lineH
      }
      cursorY += boxH + 10f
    }

    fun drawThreeStatBoxes(
      left: Pair<String, String>,
      leftColor: Int,
      center: Pair<String, String>,
      centerColor: Int,
      right: Pair<String, String>,
      rightColor: Int,
    ) {
      ensureSpace(56f)
      val gap = 8f
      val boxW = (CONTENT_WIDTH - 2 * gap) / 3f
      val boxH = 48f
      val items = listOf(Triple(left.first, left.second, leftColor), Triple(center.first, center.second, centerColor), Triple(right.first, right.second, rightColor))
      items.forEachIndexed { idx, (label, value, accentColor) ->
        val x = MARGIN + idx * (boxW + gap)
        val rect = RectF(x, cursorY, x + boxW, cursorY + boxH)
        fillPaint.color = COLOR_ROW_ALT
        canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
        canvas.drawRoundRect(rect, 8f, 8f, strokePaint)
        val labelP = TextPaint(bodyPaint).apply { color = COLOR_TEXT_MUTED; textSize = 8f }
        val valP = TextPaint(bodyPaint).apply {
          color = accentColor
          textSize = 12.5f
          typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawStaticText(label, labelP, x + 10f, cursorY + 8f, boxW - 20f)
        drawStaticText(value, valP, x + 10f, cursorY + 23f, boxW - 20f)
      }
      cursorY += boxH + 12f
    }

    fun drawSectionHeading(text: String) {
      ensureSpace(26f)
      drawStaticText(text, headingPaint, MARGIN, cursorY + 2f, CONTENT_WIDTH)
      cursorY += 20f
    }

    fun drawTableHeader(headers: Array<String>, colWidths: FloatArray) {
      ensureSpace(24f)
      val rowH = 22f
      fillPaint.color = COLOR_BRAND_LIGHT
      canvas.drawRect(MARGIN, cursorY, MARGIN + CONTENT_WIDTH, cursorY + rowH, fillPaint)
      canvas.drawLine(MARGIN, cursorY, MARGIN + CONTENT_WIDTH, cursorY, strokePaint)
      canvas.drawLine(MARGIN, cursorY + rowH, MARGIN + CONTENT_WIDTH, cursorY + rowH, strokePaint)
      var x = MARGIN
      headers.forEachIndexed { i, title ->
        drawStaticText(title, headerCellPaint, x + 4f, cursorY + 5f, colWidths[i] - 8f)
        x += colWidths[i]
      }
      cursorY += rowH
    }

    fun drawTableRow(
      cells: Array<String>,
      colWidths: FloatArray,
      cellColors: IntArray,
      shaded: Boolean,
      repeatHeader: Array<String>,
    ) {
      val layouts =
        cells.mapIndexed { i, text ->
          val paint = TextPaint(bodyPaint).apply { color = cellColors[i] }
          StaticLayout.Builder.obtain(text, 0, text.length, paint, (colWidths[i] - 8f).toInt().coerceAtLeast(24))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setIncludePad(false)
            .build()
        }
      val rowH = (layouts.maxOfOrNull { it.height }?.toFloat() ?: 12f) + 10f
      ensureSpace(rowH, repeatHeader, colWidths)

      if (shaded) {
        fillPaint.color = COLOR_ROW_ALT
        canvas.drawRect(MARGIN, cursorY, MARGIN + CONTENT_WIDTH, cursorY + rowH, fillPaint)
      }
      canvas.drawLine(MARGIN, cursorY + rowH, MARGIN + CONTENT_WIDTH, cursorY + rowH, strokePaint)
      var x = MARGIN
      layouts.forEachIndexed { i, layout ->
        canvas.save()
        canvas.translate(x + 4f, cursorY + 5f)
        layout.draw(canvas)
        canvas.restore()
        x += colWidths[i]
      }
      cursorY += rowH
    }

    fun drawEmptyNotice(message: String) {
      ensureSpace(28f)
      val p = TextPaint(bodyPaint).apply { color = COLOR_TEXT_MUTED }
      drawStaticText(message, p, MARGIN + 6f, cursorY + 8f, CONTENT_WIDTH - 12f)
      cursorY += 26f
    }

    private fun drawStaticText(text: String, paint: TextPaint, x: Float, y: Float, width: Float) {
      val layout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(20))
          .setAlignment(Layout.Alignment.ALIGN_NORMAL)
          .setIncludePad(false)
          .build()
      canvas.save()
      canvas.translate(x, y)
      layout.draw(canvas)
      canvas.restore()
    }
  }
}
