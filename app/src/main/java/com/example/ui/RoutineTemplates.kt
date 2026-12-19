package com.example.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.AppLanguage
import com.example.data.TaskCategory
import java.util.Calendar

data class RoutineTemplate(
  val id: String,
  val title: String,
  val icon: ImageVector,
  val category: TaskCategory,
  val targetHour: Int? = null,
  val targetMinute: Int = 0,
  val offsetMinutesFromNow: Int? = null,
) {
  /** Computes a future trigger timestamp (today if still ahead, otherwise tomorrow). */
  fun computeNextTriggerMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val offset = offsetMinutesFromNow
    if (offset != null) {
      return Calendar.getInstance()
        .apply {
          timeInMillis = nowMillis + offset * 60_000L
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }
        .timeInMillis
    }
    return Calendar.getInstance()
      .apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, (targetHour ?: 9).coerceIn(0, 23))
        set(Calendar.MINUTE, targetMinute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= nowMillis + 60_000L) {
          add(Calendar.DAY_OF_MONTH, 1)
        }
      }
      .timeInMillis
  }
}

object RoutineTemplateCatalog {
  fun forLanguage(language: AppLanguage): List<RoutineTemplate> =
    when (language) {
      AppLanguage.MARATHI ->
        listOf(
          RoutineTemplate("medicine", "औषध घेणे", Icons.Rounded.Medication, TaskCategory.MEDICATION, 8, 30),
          RoutineTemplate("water", "पाणी पिणे", Icons.Rounded.WaterDrop, TaskCategory.GENERAL, offsetMinutesFromNow = 60),
          RoutineTemplate("walk", "सकाळचे चालणे", Icons.Rounded.DirectionsWalk, TaskCategory.YOGA, 6, 30),
          RoutineTemplate("prayer", "देवाची पूजा", Icons.Rounded.SelfImprovement, TaskCategory.GENERAL, 7, 0),
          RoutineTemplate("grocery", "दूध व किराणा", Icons.Rounded.ShoppingCart, TaskCategory.GENERAL, 18, 0),
          RoutineTemplate("bill", "वीज / फोन बिल", Icons.Rounded.ReceiptLong, TaskCategory.MONEY, 10, 0),
        )
      AppLanguage.HINDI ->
        listOf(
          RoutineTemplate("medicine", "दवाई लेना", Icons.Rounded.Medication, TaskCategory.MEDICATION, 8, 30),
          RoutineTemplate("water", "पानी पीना", Icons.Rounded.WaterDrop, TaskCategory.GENERAL, offsetMinutesFromNow = 60),
          RoutineTemplate("walk", "सुबह की सैर", Icons.Rounded.DirectionsWalk, TaskCategory.YOGA, 6, 30),
          RoutineTemplate("prayer", "सुबह की पूजा", Icons.Rounded.SelfImprovement, TaskCategory.GENERAL, 7, 0),
          RoutineTemplate("grocery", "दूध व किराना", Icons.Rounded.ShoppingCart, TaskCategory.GENERAL, 18, 0),
          RoutineTemplate("bill", "बिजली / फोन बिल", Icons.Rounded.ReceiptLong, TaskCategory.MONEY, 10, 0),
        )
      AppLanguage.ENGLISH ->
        listOf(
          RoutineTemplate("medicine", "Take Medicine", Icons.Rounded.Medication, TaskCategory.MEDICATION, 8, 30),
          RoutineTemplate("water", "Drink Water", Icons.Rounded.WaterDrop, TaskCategory.GENERAL, offsetMinutesFromNow = 60),
          RoutineTemplate("walk", "Morning Walk", Icons.Rounded.DirectionsWalk, TaskCategory.YOGA, 6, 30),
          RoutineTemplate("prayer", "Daily Prayer", Icons.Rounded.SelfImprovement, TaskCategory.GENERAL, 7, 0),
          RoutineTemplate("grocery", "Milk & Groceries", Icons.Rounded.ShoppingCart, TaskCategory.GENERAL, 18, 0),
          RoutineTemplate("bill", "Utility Bill", Icons.Rounded.ReceiptLong, TaskCategory.MONEY, 10, 0),
        )
    }
}
