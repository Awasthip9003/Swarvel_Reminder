package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AlarmScheduler
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneyPdfExporter
import com.example.data.MoneySmsType
import com.example.data.MoneyTransactionType
import com.example.data.SettingsPreferences
import com.example.data.TaskRepository
import com.example.network.GoogleSheetApi
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MoneyKhatabookTest {

  private lateinit var context: Context
  private lateinit var db: AppDatabase
  private lateinit var repository: TaskRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    repository =
      TaskRepository(
        context = context,
        taskDao = db.taskDao(),
        moneyLoanDao = db.moneyLoanDao(),
        settingsPreferences = SettingsPreferences(context),
        googleSheetApi = GoogleSheetApi(),
        alarmScheduler = AlarmScheduler(context),
        workManagerProvider = { null },
      )
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `khatabook partial payments, additional loan, and settlement update balance and linked task`() =
    runTest {
      val now = 1_750_000_000_000L
      val due = now + 7 * 24 * 60 * 60_000L

      val created =
        repository.saveMoneyLoan(
          personName = "सुरेश कदम",
          phoneNumber = "9876543210",
          amountRupees = 5000.0,
          notes = "दुकानासाठी",
          givenAtMillis = now,
          dueAtMillis = due,
          reminderEnabled = true,
        )

      val txnsAfterCreate = db.moneyLoanDao().getTransactionsForLoan(created.loan.id)
      assertEquals(1, txnsAfterCreate.size)
      assertEquals(MoneyTransactionType.GIVEN, txnsAfterCreate.first().transactionType)
      assertEquals(5000.0, txnsAfterCreate.first().amountRupees, 0.01)

      // Partial payment received: ₹2,000 -> remaining ₹3,000
      val afterPartial =
        repository.recordMoneyTransaction(
          loanId = created.loan.id,
          type = MoneyTransactionType.RECEIVED,
          amountRupees = 2000.0,
          note = "रोख मिळाले",
          timestampMillis = now + 60_000L,
        )
      assertNotNull(afterPartial)
      assertFalse(afterPartial!!.loan.isReturned)
      assertEquals(3000.0, afterPartial.loan.amountRupees, 0.01)

      val linkedAfterPartial = db.taskDao().getTaskById(afterPartial.loan.linkedTaskId)
      assertNotNull(linkedAfterPartial)
      assertTrue(linkedAfterPartial!!.title.contains("₹3,000"))
      assertFalse(linkedAfterPartial.isCompleted)

      // Full remaining received: ₹3,000 -> settled
      val afterFull =
        repository.recordMoneyTransaction(
          loanId = created.loan.id,
          type = MoneyTransactionType.RECEIVED,
          amountRupees = 3000.0,
          note = "उर्वरित जमा",
          timestampMillis = now + 120_000L,
        )
      assertNotNull(afterFull)
      assertTrue(afterFull!!.loan.isReturned)
      val linkedSettled = db.taskDao().getTaskById(afterFull.loan.linkedTaskId)
      assertTrue(linkedSettled!!.isCompleted)

      // Lending more money later reopens the account automatically
      val afterMoreGiven =
        repository.recordMoneyTransaction(
          loanId = created.loan.id,
          type = MoneyTransactionType.GIVEN,
          amountRupees = 1500.0,
          note = "नवीन रक्कम",
          timestampMillis = now + 180_000L,
        )
      assertNotNull(afterMoreGiven)
      assertFalse(afterMoreGiven!!.loan.isReturned)
      assertEquals(1500.0, afterMoreGiven.loan.amountRupees, 0.01)

      val allTxns = db.moneyLoanDao().getTransactionsForLoan(created.loan.id)
      val totals = MoneyLoanSmsHelper.computeAccountTotals(afterMoreGiven.loan, allTxns)
      assertEquals(6500.0, totals.totalGiven, 0.01)
      assertEquals(5000.0, totals.totalReceived, 0.01)
      assertEquals(1500.0, totals.pendingBalance, 0.01)
    }

  @Test
  fun `extending due date records history entry and reschedules linked reminder`() = runTest {
    val now = 1_750_000_000_000L
    val initialDue = now + 3 * 24 * 60 * 60_000L
    val extendedDue = initialDue + 10 * 24 * 60 * 60_000L

    val created =
      repository.saveMoneyLoan(
        personName = "प्रवीण मोरे",
        phoneNumber = "9811122233",
        amountRupees = 4000.0,
        notes = "अडचण",
        givenAtMillis = now,
        dueAtMillis = initialDue,
        reminderEnabled = true,
      )

    val extended =
      repository.extendMoneyLoanDueDate(
        loanId = created.loan.id,
        newDueAtMillis = extendedDue,
        note = "१० दिवसांची मुदत वाढवली",
      )
    assertNotNull(extended)
    assertEquals(extendedDue, extended!!.loan.dueAtMillis)
    assertFalse(extended.loan.isReturned)

    val linkedTask = db.taskDao().getTaskById(extended.loan.linkedTaskId)
    assertNotNull(linkedTask)
    assertEquals(extendedDue, linkedTask!!.triggerAtMillis)

    val txns = db.moneyLoanDao().getTransactionsForLoan(created.loan.id)
    val extendEntry = txns.firstOrNull { it.transactionType == MoneyTransactionType.DUE_EXTENDED }
    assertNotNull(extendEntry)
    assertEquals(initialDue, extendEntry!!.previousDueAtMillis)
    assertEquals(extendedDue, extendEntry.newDueAtMillis)
    assertEquals("१० दिवसांची मुदत वाढवली", extendEntry.note)
  }

  private class TestCanvasPdfBackend : MoneyPdfExporter.PdfCanvasBackend {
    var pagesStarted = 0
    var pagesEnded = 0
    var closed = false
    private var currentBitmap: Bitmap? = null

    override fun beginPage(width: Int, height: Int, pageNumber: Int): Canvas {
      pagesStarted++
      val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      currentBitmap = bmp
      return Canvas(bmp)
    }

    override fun endPage() {
      pagesEnded++
      currentBitmap?.recycle()
      currentBitmap = null
    }

    override fun writeAndClose(outputStream: OutputStream) {
      outputStream.write("%PDF-1.4\n".toByteArray())
      closed = true
    }
  }

  @Test
  fun `pdf exporter renders single person, all transactions, and paginates multi-page statements`() =
    runTest {
      val now = 1_750_000_000_000L
      val due = now + 7 * 24 * 60 * 60_000L

      val created =
        repository.saveMoneyLoan(
          personName = "अमोल देशमुख",
          phoneNumber = "9900112233",
          amountRupees = 10000.0,
          notes = "व्यवसाय",
          givenAtMillis = now,
          dueAtMillis = due,
          reminderEnabled = true,
        )
      repeat(35) { i ->
        repository.recordMoneyTransaction(
          loanId = created.loan.id,
          type = MoneyTransactionType.RECEIVED,
          amountRupees = 100.0,
          note = "हप्ता #$i",
          timestampMillis = now + (i + 1) * 3_600_000L,
        )
      }

      val loans = db.moneyLoanDao().observeAllLoans().first()
      val txns = db.moneyLoanDao().observeAllTransactions().first()
      val txByLoan = txns.groupBy { it.loanId }

      val personPdfName = MoneyPdfExporter.suggestedPersonFileName(loans.first())
      assertTrue(personPdfName.startsWith("अमोल_देशमुख_"))
      assertTrue(personPdfName.endsWith("_SwarVel.pdf"))
      val allPdfName = MoneyPdfExporter.suggestedAllLedgerFileName()
      assertTrue(allPdfName.startsWith("All_Money_Transactions_"))
      assertTrue(allPdfName.endsWith("_SwarVel.pdf"))

      val singleBackend = TestCanvasPdfBackend()
      val singleOut = ByteArrayOutputStream()
      MoneyPdfExporter.writePersonStatementPdfWithBackend(
        outputStream = singleOut,
        loan = loans.first(),
        transactions = txByLoan[loans.first().id].orEmpty(),
        ownerName = "प्रदिप",
        language = AppLanguage.MARATHI,
        backend = singleBackend,
      )
      assertTrue(singleBackend.closed)
      assertTrue(singleBackend.pagesStarted >= 2)
      assertEquals(singleBackend.pagesStarted, singleBackend.pagesEnded)

      val allBackend = TestCanvasPdfBackend()
      val allOut = ByteArrayOutputStream()
      MoneyPdfExporter.writeAllTransactionsPdfWithBackend(
        outputStream = allOut,
        loans = loans,
        transactionsByLoan = txByLoan,
        ownerName = "प्रदिप",
        language = AppLanguage.MARATHI,
        backend = allBackend,
      )
      assertTrue(allBackend.closed)
      assertTrue(allBackend.pagesStarted >= 2)
      assertEquals(allBackend.pagesStarted, allBackend.pagesEnded)
    }

  @Test
  fun `sms messages format cleanly for partial payment and due extension`() {
    val now = 1_750_000_000_000L
    val due = now + 5 * 24 * 60 * 60_000L

    val partialSms =
      MoneyLoanSmsHelper.buildMessage(
        personName = "राहुल",
        amountRupees = 2000.0,
        givenAtMillis = now,
        dueAtMillis = due,
        notes = "",
        language = AppLanguage.MARATHI,
        smsType = MoneySmsType.PARTIAL_RECEIVED,
        remainingRupees = 3000.0,
      )
    assertTrue(partialSms.contains("₹2,000"))
    assertTrue(partialSms.contains("₹3,000"))

    val extendSms =
      MoneyLoanSmsHelper.buildMessage(
        personName = "राहुल",
        amountRupees = 3000.0,
        givenAtMillis = now,
        dueAtMillis = due,
        notes = "१ आठवडा वाढ",
        language = AppLanguage.MARATHI,
        smsType = MoneySmsType.DUE_EXTENDED,
      )
    assertTrue(extendSms.contains("₹3,000"))
    assertTrue(extendSms.contains("वाढवून"))
  }
}
