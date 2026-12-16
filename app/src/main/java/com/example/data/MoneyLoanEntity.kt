package com.example.data

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Entity(tableName = "money_loans")
data class MoneyLoanEntity(
  @PrimaryKey val id: String,
  val personName: String,
  val phoneNumber: String = "",
  val amountRupees: Double,
  val notes: String = "",
  val givenAtMillis: Long,
  val dueAtMillis: Long,
  val reminderEnabled: Boolean = true,
  val linkedTaskId: String = "",
  val isReturned: Boolean = false,
  val returnedAtMillis: Long = 0L,
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

enum class MoneyTransactionType {
  GIVEN,
  RECEIVED,
  DUE_EXTENDED;

  companion object {
    fun fromName(raw: String?): MoneyTransactionType =
      entries.firstOrNull { it.name == raw } ?: GIVEN
  }
}

@Entity(
  tableName = "money_transactions",
  indices = [Index(value = ["loanId"])],
)
data class MoneyTransactionEntity(
  @PrimaryKey val id: String,
  val loanId: String,
  val type: String = MoneyTransactionType.GIVEN.name,
  val amountRupees: Double = 0.0,
  val note: String = "",
  val timestampMillis: Long,
  val previousDueAtMillis: Long = 0L,
  val newDueAtMillis: Long = 0L,
) {
  val transactionType: MoneyTransactionType
    get() = MoneyTransactionType.fromName(type)
}

data class MoneyAccountTotals(
  val totalGiven: Double,
  val totalReceived: Double,
  val pendingBalance: Double,
)

enum class MoneySmsType {
  INITIAL_GIVEN,
  DUE_REMINDER,
  SETTLED_THANK_YOU,
  PARTIAL_RECEIVED,
  DUE_EXTENDED,
}

enum class SmsLaunchOutcome {
  OPENED_SMS,
  OPENED_SHARE_FALLBACK,
  COPIED_FALLBACK,
}

object MoneyLoanSmsHelper {
  fun formatRupees(amount: Double): String {
    val safe = abs(amount)
    val isWhole = abs(safe - safe.toLong().toDouble()) < 0.005
    val plain =
      if (isWhole) {
        safe.toLong().toString()
      } else {
        String.format(Locale.US, "%.2f", safe)
      }
    val dotIdx = plain.indexOf('.')
    val intPart = if (dotIdx >= 0) plain.substring(0, dotIdx) else plain
    val decPart = if (dotIdx >= 0) plain.substring(dotIdx) else ""
    val formattedInt =
      if (intPart.length <= 3) {
        intPart
      } else {
        val lastThree = intPart.takeLast(3)
        val prefix = intPart.dropLast(3)
        val groupedPrefix =
          prefix.reversed().chunked(2).joinToString(",").reversed()
        "$groupedPrefix,$lastThree"
      }
    return "₹$formattedInt$decPart"
  }

  fun computeAccountTotals(
    loan: MoneyLoanEntity,
    transactions: List<MoneyTransactionEntity>,
  ): MoneyAccountTotals {
    if (transactions.isEmpty()) {
      val given = loan.amountRupees.coerceAtLeast(0.0)
      val received = if (loan.isReturned) given else 0.0
      val pending = if (loan.isReturned) 0.0 else given
      return MoneyAccountTotals(totalGiven = given, totalReceived = received, pendingBalance = pending)
    }
    var given = 0.0
    var received = 0.0
    for (tx in transactions) {
      when (tx.transactionType) {
        MoneyTransactionType.GIVEN -> given += tx.amountRupees.coerceAtLeast(0.0)
        MoneyTransactionType.RECEIVED -> received += tx.amountRupees.coerceAtLeast(0.0)
        MoneyTransactionType.DUE_EXTENDED -> Unit
      }
    }
    val pending = if (loan.isReturned) 0.0 else (given - received).coerceAtLeast(0.0)
    return MoneyAccountTotals(
      totalGiven = given,
      totalReceived = received,
      pendingBalance = pending,
    )
  }

  fun sanitizePhone(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    val sb = StringBuilder()
    trimmed.forEachIndexed { index, ch ->
      when {
        ch == '+' && index == 0 -> sb.append(ch)
        ch.isDigit() -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun buildReminderTaskTitle(
    personName: String,
    amountRupees: Double,
    language: AppLanguage,
  ): String {
    val amt = formatRupees(amountRupees)
    val name = personName.trim()
    return when (language) {
      AppLanguage.MARATHI -> "$amt परत घेणे — $name"
      AppLanguage.HINDI -> "$amt वापस लेना — $name"
      AppLanguage.ENGLISH -> "Collect $amt — $name"
    }
  }

  fun buildMessage(
    personName: String,
    amountRupees: Double,
    givenAtMillis: Long,
    dueAtMillis: Long,
    notes: String,
    language: AppLanguage,
    smsType: MoneySmsType,
    senderName: String = "",
    remainingRupees: Double = amountRupees,
  ): String {
    val cleanName = personName.trim().ifBlank { "मित्र" }
    val amountText = formatRupees(amountRupees)
    val remainingText = formatRupees(remainingRupees)
    val dateFmt = SimpleDateFormat("dd MMM yyyy", language.toLocale())
    val givenDateStr = dateFmt.format(Date(givenAtMillis))
    val dueDateStr = dateFmt.format(Date(dueAtMillis))
    val cleanNotes = notes.trim()
    val signOff = senderName.trim()

    val core =
      when (smsType) {
        MoneySmsType.INITIAL_GIVEN ->
          when (language) {
            AppLanguage.MARATHI ->
              buildString {
                append("नमस्कार $cleanName, आज दि. $givenDateStr रोजी तुम्हाला $amountText दिले आहेत. ")
                append("परतफेडीची नियोजित तारीख: $dueDateStr.")
                if (cleanNotes.isNotBlank()) append(" तपशील: $cleanNotes.")
              }
            AppLanguage.HINDI ->
              buildString {
                append("नमस्ते $cleanName, आज दिनांक $givenDateStr को आपको $amountText दिए हैं। ")
                append("वापसी की तय तारीख: $dueDateStr।")
                if (cleanNotes.isNotBlank()) append(" विवरण: $cleanNotes।")
              }
            AppLanguage.ENGLISH ->
              buildString {
                append("Hi $cleanName, I have given you $amountText on $givenDateStr. ")
                append("Planned return date: $dueDateStr.")
                if (cleanNotes.isNotBlank()) append(" Note: $cleanNotes.")
              }
          }

        MoneySmsType.DUE_REMINDER ->
          when (language) {
            AppLanguage.MARATHI ->
              buildString {
                append("नमस्कार $cleanName, दि. $givenDateStr रोजी दिलेल्या $amountText ची ")
                append("परतफेड करण्याची आठवण ($dueDateStr). कृपया सोयीप्रमाणे परत करावे ही विनंती.")
                if (cleanNotes.isNotBlank()) append(" तपशील: $cleanNotes.")
              }
            AppLanguage.HINDI ->
              buildString {
                append("नमस्ते $cleanName, दिनांक $givenDateStr को दिए गए $amountText की ")
                append("वापसी का रिमाइंडर ($dueDateStr)। कृपया सुविधा अनुसार वापस करें।")
                if (cleanNotes.isNotBlank()) append(" विवरण: $cleanNotes।")
              }
            AppLanguage.ENGLISH ->
              buildString {
                append("Hi $cleanName, friendly reminder regarding $amountText given on $givenDateStr ")
                append("(due $dueDateStr). Please return at your convenience.")
                if (cleanNotes.isNotBlank()) append(" Note: $cleanNotes.")
              }
          }

        MoneySmsType.SETTLED_THANK_YOU ->
          when (language) {
            AppLanguage.MARATHI ->
              "नमस्कार $cleanName, $amountText परत मिळाले आहेत. धन्यवाद!"
            AppLanguage.HINDI ->
              "नमस्ते $cleanName, $amountText वापस मिल गए हैं। धन्यवाद!"
            AppLanguage.ENGLISH ->
              "Hi $cleanName, received $amountText back. Thank you!"
          }

        MoneySmsType.PARTIAL_RECEIVED ->
          when (language) {
            AppLanguage.MARATHI ->
              "नमस्कार $cleanName, आज $amountText जमा मिळाले आहेत. उर्वरित येणे बाकी: $remainingText (तारीख: $dueDateStr)."
            AppLanguage.HINDI ->
              "नमस्ते $cleanName, आज $amountText प्राप्त हुए हैं। शेष बकाया राशि: $remainingText (तारीख: $dueDateStr)।"
            AppLanguage.ENGLISH ->
              "Hi $cleanName, received $amountText today. Remaining balance: $remainingText (due $dueDateStr)."
          }

        MoneySmsType.DUE_EXTENDED ->
          when (language) {
            AppLanguage.MARATHI ->
              buildString {
                append("नमस्कार $cleanName, तुमची विनंतीनुसार $amountText ची परतफेड तारीख वाढवून $dueDateStr केली आहे.")
                if (cleanNotes.isNotBlank()) append(" नोंद: $cleanNotes.")
              }
            AppLanguage.HINDI ->
              buildString {
                append("नमस्ते $cleanName, आपके अनुरोध पर $amountText की वापसी तारीख बढ़ाकर $dueDateStr कर दी गई है।")
                if (cleanNotes.isNotBlank()) append(" नोट: $cleanNotes।")
              }
            AppLanguage.ENGLISH ->
              buildString {
                append("Hi $cleanName, as requested, the return date for $amountText has been extended to $dueDateStr.")
                if (cleanNotes.isNotBlank()) append(" Note: $cleanNotes.")
              }
          }
      }

    return if (signOff.isNotBlank()) "$core — $signOff" else core
  }

  fun launchSmsOrShare(
    context: Context,
    phoneNumber: String,
    message: String,
    chooserTitle: String,
  ): SmsLaunchOutcome {
    val cleanPhone = sanitizePhone(phoneNumber)
    val smsUri =
      if (cleanPhone.isNotEmpty()) Uri.parse("smsto:${Uri.encode(cleanPhone)}")
      else Uri.parse("smsto:")
    val smsIntent =
      Intent(Intent.ACTION_SENDTO, smsUri).apply {
        putExtra("sms_body", message)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    try {
      context.startActivity(smsIntent)
      return SmsLaunchOutcome.OPENED_SMS
    } catch (_: ActivityNotFoundException) {
      val shareIntent =
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_TEXT, message)
            },
            chooserTitle,
          )
          .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
      try {
        context.startActivity(shareIntent)
        return SmsLaunchOutcome.OPENED_SHARE_FALLBACK
      } catch (_: Throwable) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Money SMS", message))
        return SmsLaunchOutcome.COPIED_FALLBACK
      }
    }
  }

  fun launchDialer(context: Context, phoneNumber: String): Boolean {
    val cleanPhone = sanitizePhone(phoneNumber)
    if (cleanPhone.isEmpty()) return false
    val intent =
      Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(cleanPhone)}")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  fun readPickedContact(context: Context, contactUri: Uri): Pair<String?, String?> {
    return runCatching {
        val projection =
          arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
          )
        context.contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
          if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val phoneIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
            val name = if (nameIdx >= 0) cursor.getString(nameIdx)?.trim() else null
            val phone = if (phoneIdx >= 0) sanitizePhone(cursor.getString(phoneIdx).orEmpty()) else null
            name to phone
          } else {
            null to null
          }
        } ?: (null to null)
      }
      .getOrDefault(null to null)
  }
}
