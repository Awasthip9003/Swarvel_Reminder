package com.example.data

import org.json.JSONArray
import org.json.JSONObject

data class LocalBackupProfile(
  val userName: String,
  val language: AppLanguage,
  val themeMode: AppThemeMode,
  val birthDay: Int,
  val birthMonth: Int,
  val birthYear: Int,
  val selectedRashiIndex: Int,
)

data class LocalBackupPayload(
  val tasks: List<TaskEntity>,
  val loans: List<MoneyLoanEntity>,
  val transactions: List<MoneyTransactionEntity>,
  val settings: LocalBackupProfile?,
)

/**
 * Pure local JSON serializer/deserializer using Android's built-in org.json APIs.
 * Stores tasks, Money Given loans, transactions, and basic profile settings without any cloud service.
 */
object LocalBackupManager {
  private const val FORMAT_VERSION = 1

  fun serialize(
    tasks: List<TaskEntity>,
    loans: List<MoneyLoanEntity>,
    transactions: List<MoneyTransactionEntity>,
    settings: SyncSettings,
    exportedAtMillis: Long = System.currentTimeMillis(),
  ): String {
    val root = JSONObject()
    root.put("version", FORMAT_VERSION)
    root.put("exportedAtMillis", exportedAtMillis)

    val settingsObj =
      JSONObject().apply {
        put("userName", settings.userName)
        put("language", settings.language.code)
        put("themeMode", settings.themeMode.name)
        put("birthDay", settings.birthDay)
        put("birthMonth", settings.birthMonth)
        put("birthYear", settings.birthYear)
        put("selectedRashiIndex", settings.selectedRashiIndex)
      }
    root.put("settings", settingsObj)

    val tasksArr = JSONArray()
    for (t in tasks) {
      tasksArr.put(
        JSONObject().apply {
          put("id", t.id)
          put("title", t.title)
          put("notes", t.notes)
          put("triggerAtMillis", t.triggerAtMillis)
          put("isCompleted", t.isCompleted)
          put("isSkipped", t.isSkipped)
          put("category", t.category)
          put("isDailyRepeat", t.isDailyRepeat)
          put("updatedAtMillis", t.updatedAtMillis)
        }
      )
    }
    root.put("tasks", tasksArr)

    val loansArr = JSONArray()
    for (l in loans) {
      loansArr.put(
        JSONObject().apply {
          put("id", l.id)
          put("personName", l.personName)
          put("phoneNumber", l.phoneNumber)
          put("amountRupees", l.amountRupees)
          put("notes", l.notes)
          put("givenAtMillis", l.givenAtMillis)
          put("dueAtMillis", l.dueAtMillis)
          put("reminderEnabled", l.reminderEnabled)
          put("linkedTaskId", l.linkedTaskId)
          put("isReturned", l.isReturned)
          put("returnedAtMillis", l.returnedAtMillis)
          put("updatedAtMillis", l.updatedAtMillis)
        }
      )
    }
    root.put("loans", loansArr)

    val txnsArr = JSONArray()
    for (tx in transactions) {
      txnsArr.put(
        JSONObject().apply {
          put("id", tx.id)
          put("loanId", tx.loanId)
          put("type", tx.type)
          put("amountRupees", tx.amountRupees)
          put("note", tx.note)
          put("timestampMillis", tx.timestampMillis)
          put("previousDueAtMillis", tx.previousDueAtMillis)
          put("newDueAtMillis", tx.newDueAtMillis)
        }
      )
    }
    root.put("transactions", txnsArr)

    return root.toString(2)
  }

  fun deserialize(rawJson: String): LocalBackupPayload {
    val root = JSONObject(rawJson)
    val settings =
      root.optJSONObject("settings")?.let { s ->
        LocalBackupProfile(
          userName = s.optString("userName", "").trim(),
          language = AppLanguage.fromCode(s.optString("language", AppLanguage.MARATHI.code)),
          themeMode =
            runCatching { AppThemeMode.valueOf(s.optString("themeMode", AppThemeMode.SYSTEM.name)) }
              .getOrDefault(AppThemeMode.SYSTEM),
          birthDay = s.optInt("birthDay", 0).coerceIn(0, 31),
          birthMonth = s.optInt("birthMonth", 0).coerceIn(0, 12),
          birthYear = s.optInt("birthYear", 0).coerceAtLeast(0),
          selectedRashiIndex = s.optInt("selectedRashiIndex", 0).coerceIn(0, 11),
        )
      }

    val tasks = mutableListOf<TaskEntity>()
    val tasksArr = root.optJSONArray("tasks")
    if (tasksArr != null) {
      for (i in 0 until tasksArr.length()) {
        val o = tasksArr.optJSONObject(i) ?: continue
        val id = o.optString("id").trim()
        val title = o.optString("title").trim()
        if (id.isEmpty() || title.isEmpty()) continue
        tasks.add(
          TaskEntity(
            id = id,
            title = title,
            notes = o.optString("notes", ""),
            triggerAtMillis = o.optLong("triggerAtMillis", System.currentTimeMillis()),
            isCompleted = o.optBoolean("isCompleted", false),
            isSkipped = o.optBoolean("isSkipped", false),
            category = o.optString("category", TaskCategory.GENERAL.name),
            isDailyRepeat = o.optBoolean("isDailyRepeat", false),
            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis()),
            isSynced = false,
            pendingDelete = false,
          )
        )
      }
    }

    val loans = mutableListOf<MoneyLoanEntity>()
    val loansArr = root.optJSONArray("loans")
    if (loansArr != null) {
      for (i in 0 until loansArr.length()) {
        val o = loansArr.optJSONObject(i) ?: continue
        val id = o.optString("id").trim()
        val person = o.optString("personName").trim()
        if (id.isEmpty() || person.isEmpty()) continue
        loans.add(
          MoneyLoanEntity(
            id = id,
            personName = person,
            phoneNumber = o.optString("phoneNumber", ""),
            amountRupees = o.optDouble("amountRupees", 0.0).coerceAtLeast(0.0),
            notes = o.optString("notes", ""),
            givenAtMillis = o.optLong("givenAtMillis", System.currentTimeMillis()),
            dueAtMillis = o.optLong("dueAtMillis", System.currentTimeMillis()),
            reminderEnabled = o.optBoolean("reminderEnabled", true),
            linkedTaskId = o.optString("linkedTaskId", ""),
            isReturned = o.optBoolean("isReturned", false),
            returnedAtMillis = o.optLong("returnedAtMillis", 0L),
            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis()),
          )
        )
      }
    }

    val txns = mutableListOf<MoneyTransactionEntity>()
    val txnsArr = root.optJSONArray("transactions")
    if (txnsArr != null) {
      for (i in 0 until txnsArr.length()) {
        val o = txnsArr.optJSONObject(i) ?: continue
        val id = o.optString("id").trim()
        val loanId = o.optString("loanId").trim()
        if (id.isEmpty() || loanId.isEmpty()) continue
        txns.add(
          MoneyTransactionEntity(
            id = id,
            loanId = loanId,
            type = o.optString("type", MoneyTransactionType.GIVEN.name),
            amountRupees = o.optDouble("amountRupees", 0.0).coerceAtLeast(0.0),
            note = o.optString("note", ""),
            timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis()),
            previousDueAtMillis = o.optLong("previousDueAtMillis", 0L),
            newDueAtMillis = o.optLong("newDueAtMillis", 0L),
          )
        )
      }
    }

    return LocalBackupPayload(
      tasks = tasks,
      loans = loans,
      transactions = txns,
      settings = settings,
    )
  }
}
