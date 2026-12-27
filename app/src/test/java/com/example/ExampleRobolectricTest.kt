package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.alarm.AlarmScheduler
import com.example.alarm.ScheduleResult
import com.example.data.AppDatabase
import com.example.data.TaskEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("SwarVel", appName)
  }

  @Test
  fun `skipped future task is excluded from upcoming alarms and AlarmScheduler`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
    try {
      val now = System.currentTimeMillis()
      val activeFuture =
        TaskEntity(
          id = "active-1",
          title = "Active Reminder",
          triggerAtMillis = now + 600_000L,
          isCompleted = false,
          isSkipped = false,
        )
      val skippedFuture =
        TaskEntity(
          id = "skipped-1",
          title = "Skipped Reminder",
          triggerAtMillis = now + 300_000L,
          isCompleted = false,
          isSkipped = true,
        )
      db.taskDao().upsertAll(listOf(activeFuture, skippedFuture))

      val upcoming = db.taskDao().getUpcomingAlarms(now)
      assertEquals(listOf("active-1"), upcoming.map { it.id })

      val scheduler = AlarmScheduler(context)
      assertTrue(scheduler.schedule(skippedFuture) is ScheduleResult.SkippedPastOrCompleted)
    } finally {
      db.close()
    }
  }
}
