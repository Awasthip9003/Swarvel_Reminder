package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.network.SheetTaskDto

enum class TaskCategory {
  MEDICATION,
  STUDY,
  MEETING,
  BIRTHDAY,
  YOGA,
  MONEY,
  GENERAL;

  companion object {
    fun fromStorage(raw: String?, titleFallback: String = ""): TaskCategory {
      return entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
        ?: inferFromText(titleFallback)
    }

    fun inferFromText(text: String): TaskCategory {
      val lower = text.lowercase()
      return when {
        listOf(
            "yoga",
            "meditation",
            "pranayama",
            "dhyan",
            "surya namaskar",
            "योगा",
            "योग",
            "मेडिटेशन",
            "ध्यान",
            "प्राणायाम",
          )
          .any { lower.contains(it) } -> YOGA
        listOf(
            "birthday",
            "bday",
            "b'day",
            "birth day",
            "वाढदिवस",
            "जन्मदिन",
            "जन्मदिवस",
            "शुभेच्छा",
          )
          .any { lower.contains(it) } -> BIRTHDAY
        listOf(
            "money",
            "rupee",
            "loan",
            "lend",
            "udhar",
            "udhari",
            "paise",
            "₹",
            "पैसे",
            "रक्कम",
            "उधार",
            "उधारी",
            "रुपये",
            "परत घेणे",
            "वापस लेना",
            "रकम",
          )
          .any { lower.contains(it) } -> MONEY
        listOf(
            "med",
            "pill",
            "tablet",
            "dolo",
            "capsule",
            "syrup",
            "doctor",
            "औषध",
            "गोळी",
            "दवा",
            "दवाई",
            "गोली",
            "डॉक्टर",
          )
          .any { lower.contains(it) } -> MEDICATION
        listOf(
            "study",
            "math",
            "exam",
            "read",
            "book",
            "homework",
            "class",
            "अभ्यास",
            "वाचन",
            "पुस्तक",
            "पढ़ाई",
            "किताब",
          )
          .any { lower.contains(it) } -> STUDY
        listOf(
            "meet",
            "call",
            "standup",
            "tax",
            "office",
            "client",
            "बैठक",
            "मीटिंग",
            "कॉल",
            "ऑफिस",
          )
          .any { lower.contains(it) } -> MEETING
        else -> GENERAL
      }
    }
  }
}

@Entity(tableName = "tasks")
data class TaskEntity(
  @PrimaryKey val id: String,
  val title: String,
  val notes: String = "",
  val triggerAtMillis: Long,
  val isCompleted: Boolean = false,
  val isSynced: Boolean = false,
  val pendingDelete: Boolean = false,
  val updatedAtMillis: Long = System.currentTimeMillis(),
  val alarmRequestCode: Int = id.hashCode(),
  val category: String = TaskCategory.GENERAL.name,
  val isSkipped: Boolean = false,
  val isDailyRepeat: Boolean = false,
) {
  val taskCategory: TaskCategory
    get() = TaskCategory.fromStorage(category, "$title $notes")

  fun toSheetDto(): SheetTaskDto =
    SheetTaskDto(
      id = id,
      title = title,
      notes = notes,
      triggerAtMillis = triggerAtMillis,
      isCompleted = isCompleted,
      updatedAtMillis = updatedAtMillis,
      category = category,
      isSkipped = isSkipped,
      isDailyRepeat = isDailyRepeat,
    )

  companion object {
    fun nextDailyTriggerMillis(
      currentTriggerMillis: Long,
      nowMillis: Long = System.currentTimeMillis(),
    ): Long {
      val baseCal =
        java.util.Calendar.getInstance().apply {
          timeInMillis = currentTriggerMillis
        }
      val nextCal =
        java.util.Calendar.getInstance().apply {
          timeInMillis = nowMillis
          set(java.util.Calendar.HOUR_OF_DAY, baseCal.get(java.util.Calendar.HOUR_OF_DAY))
          set(java.util.Calendar.MINUTE, baseCal.get(java.util.Calendar.MINUTE))
          set(java.util.Calendar.SECOND, 0)
          set(java.util.Calendar.MILLISECOND, 0)
          if (timeInMillis <= nowMillis + 60_000L) {
            add(java.util.Calendar.DAY_OF_MONTH, 1)
          }
        }
      return nextCal.timeInMillis
    }

    fun fromSheetDto(dto: SheetTaskDto): TaskEntity =
      TaskEntity(
        id = dto.id,
        title = dto.title,
        notes = dto.notes,
        triggerAtMillis = dto.triggerAtMillis,
        isCompleted = dto.isCompleted,
        isSynced = true,
        pendingDelete = false,
        updatedAtMillis = dto.updatedAtMillis,
        alarmRequestCode = dto.id.hashCode(),
        category = TaskCategory.fromStorage(dto.category, "${dto.title} ${dto.notes}").name,
        isSkipped = dto.isSkipped,
        isDailyRepeat = dto.isDailyRepeat,
      )
  }
}
