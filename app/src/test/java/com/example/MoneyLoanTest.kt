package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AlarmScheduler
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.MoneyLoanSmsHelper
import com.example.data.MoneySmsType
import com.example.data.SettingsPreferences
import com.example.data.TaskCategory
import com.example.data.TaskRepository
import com.example.network.GoogleSheetApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MoneyLoanTest {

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
  fun `currency formatting and phone sanitization work correctly`() {
    assertEquals("₹5,000", MoneyLoanSmsHelper.formatRupees(5000.0))
    assertEquals("₹1,25,000.50", MoneyLoanSmsHelper.formatRupees(125000.5))
    assertEquals("+919876543210", MoneyLoanSmsHelper.sanitizePhone("+91 98765-43210"))
    assertEquals("9876543210", MoneyLoanSmsHelper.sanitizePhone("(987) 654 3210"))
  }

  @Test
  fun `sms templates localize properly for Marathi Hindi and English`() {
    val now = 1_750_000_000_000L
    val due = now + 7 * 24 * 60 * 60_000L

    val mrMsg =
      MoneyLoanSmsHelper.buildMessage(
        personName = "राहुल",
        amountRupees = 2500.0,
        givenAtMillis = now,
        dueAtMillis = due,
        notes = "दवाखाना",
        language = AppLanguage.MARATHI,
        smsType = MoneySmsType.INITIAL_GIVEN,
        senderName = "प्रदिप",
      )
    assertTrue(mrMsg.contains("राहुल"))
    assertTrue(mrMsg.contains("₹2,500"))
    assertTrue(mrMsg.contains("दवाखाना"))
    assertTrue(mrMsg.endsWith("— प्रदिप"))

    val hiMsg =
      MoneyLoanSmsHelper.buildMessage(
        personName = "अमित",
        amountRupees = 1000.0,
        givenAtMillis = now,
        dueAtMillis = due,
        notes = "",
        language = AppLanguage.HINDI,
        smsType = MoneySmsType.DUE_REMINDER,
      )
    assertTrue(hiMsg.contains("अमित"))
    assertTrue(hiMsg.contains("₹1,000"))
    assertTrue(hiMsg.contains("वापसी"))

    val enMsg =
      MoneyLoanSmsHelper.buildMessage(
        personName = "Suresh",
        amountRupees = 750.0,
        givenAtMillis = now,
        dueAtMillis = due,
        notes = "",
        language = AppLanguage.ENGLISH,
        smsType = MoneySmsType.SETTLED_THANK_YOU,
      )
    assertTrue(enMsg.contains("Suresh"))
    assertTrue(enMsg.contains("₹750"))
    assertTrue(enMsg.contains("Thank you"))
  }

  @Test
  fun `task category infers MONEY from Marathi Hindi and English terms`() {
    assertEquals(TaskCategory.MONEY, TaskCategory.inferFromText("राहुलला ५००० रुपये उधार दिले"))
    assertEquals(TaskCategory.MONEY, TaskCategory.inferFromText("उधारी रकम वापस लेना"))
    assertEquals(TaskCategory.MONEY, TaskCategory.inferFromText("Collect money loan from Amit"))
  }

  @Test
  fun `saving toggling and deleting money loan syncs linked reminder task`() = runTest {
    val now = System.currentTimeMillis()
    val due = now + 3 * 24 * 60 * 60_000L

    val outcome =
      repository.saveMoneyLoan(
        personName = "राहुल पाटील",
        phoneNumber = "+91 98220 11223",
        amountRupees = 3000.0,
        notes = "अडचणीसाठी",
        givenAtMillis = now,
        dueAtMillis = due,
        reminderEnabled = true,
      )

    assertEquals("राहुल पाटील", outcome.loan.personName)
    assertEquals("+919822011223", outcome.loan.phoneNumber)
    assertTrue(outcome.loan.linkedTaskId.isNotBlank())

    val linkedTask = db.taskDao().getTaskById(outcome.loan.linkedTaskId)
    assertNotNull(linkedTask)
    assertEquals(TaskCategory.MONEY, linkedTask!!.taskCategory)
    assertFalse(linkedTask.isCompleted)

    // Marking returned marks linked task completed
    val returnedLoan = repository.toggleMoneyLoanReturned(outcome.loan)
    assertTrue(returnedLoan.isReturned)
    val completedTask = db.taskDao().getTaskById(outcome.loan.linkedTaskId)
    assertNotNull(completedTask)
    assertTrue(completedTask!!.isCompleted)

    // Reopening restores linked task
    val reopenedLoan = repository.toggleMoneyLoanReturned(returnedLoan)
    assertFalse(reopenedLoan.isReturned)
    val reopenedTask = db.taskDao().getTaskById(outcome.loan.linkedTaskId)
    assertNotNull(reopenedTask)
    assertFalse(reopenedTask!!.isCompleted)

    // Deleting loan removes both loan and linked task
    repository.deleteMoneyLoan(reopenedLoan)
    assertTrue(db.moneyLoanDao().observeAllLoans().first().isEmpty())
    assertNull(db.taskDao().getTaskById(outcome.loan.linkedTaskId))
  }
}
