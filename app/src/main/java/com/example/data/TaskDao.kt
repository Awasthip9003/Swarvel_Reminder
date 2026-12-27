package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
  @Query(
    "SELECT * FROM tasks WHERE pendingDelete = 0 ORDER BY isCompleted ASC, triggerAtMillis ASC"
  )
  fun observeActiveTasks(): Flow<List<TaskEntity>>

  @Query("SELECT * FROM tasks WHERE isSynced = 0 OR pendingDelete = 1")
  suspend fun getPendingSyncTasks(): List<TaskEntity>

  @Query("SELECT COUNT(*) FROM tasks WHERE isSynced = 0 OR pendingDelete = 1")
  fun observePendingSyncCount(): Flow<Int>

  @Query("UPDATE tasks SET isSynced = 0 WHERE pendingDelete = 0")
  suspend fun markAllActiveUnsynced()

  @Query(
    "SELECT * FROM tasks WHERE pendingDelete = 0 AND isCompleted = 0 AND isSkipped = 0 AND triggerAtMillis > :nowMillis ORDER BY triggerAtMillis ASC"
  )
  suspend fun getUpcomingAlarms(nowMillis: Long): List<TaskEntity>

  @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
  suspend fun getTaskById(id: String): TaskEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(task: TaskEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(tasks: List<TaskEntity>)

  @Query("DELETE FROM tasks WHERE id = :id")
  suspend fun hardDeleteById(id: String)

  @Query("SELECT * FROM tasks WHERE pendingDelete = 0 ORDER BY isCompleted ASC, triggerAtMillis ASC")
  suspend fun getAllActiveTasksSnapshot(): List<TaskEntity>

  @Query("DELETE FROM tasks")
  suspend fun deleteAllTasks()
}
