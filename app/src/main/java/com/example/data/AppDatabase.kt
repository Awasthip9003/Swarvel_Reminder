package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [TaskEntity::class, MoneyLoanEntity::class, MoneyTransactionEntity::class],
  version = 5,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun taskDao(): TaskDao

  abstract fun moneyLoanDao(): MoneyLoanDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    val MIGRATION_1_2: Migration =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE tasks ADD COLUMN category TEXT NOT NULL DEFAULT 'GENERAL'"
          )
          db.execSQL(
            "ALTER TABLE tasks ADD COLUMN isSkipped INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    val MIGRATION_2_3: Migration =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            "ALTER TABLE tasks ADD COLUMN isDailyRepeat INTEGER NOT NULL DEFAULT 0"
          )
        }
      }

    val MIGRATION_3_4: Migration =
      object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `money_loans` (
              `id` TEXT NOT NULL,
              `personName` TEXT NOT NULL,
              `phoneNumber` TEXT NOT NULL DEFAULT '',
              `amountRupees` REAL NOT NULL,
              `notes` TEXT NOT NULL DEFAULT '',
              `givenAtMillis` INTEGER NOT NULL,
              `dueAtMillis` INTEGER NOT NULL,
              `reminderEnabled` INTEGER NOT NULL DEFAULT 1,
              `linkedTaskId` TEXT NOT NULL DEFAULT '',
              `isReturned` INTEGER NOT NULL DEFAULT 0,
              `returnedAtMillis` INTEGER NOT NULL DEFAULT 0,
              `updatedAtMillis` INTEGER NOT NULL DEFAULT 0,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
        }
      }

    val MIGRATION_4_5: Migration =
      object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `money_transactions` (
              `id` TEXT NOT NULL,
              `loanId` TEXT NOT NULL,
              `type` TEXT NOT NULL DEFAULT 'GIVEN',
              `amountRupees` REAL NOT NULL DEFAULT 0.0,
              `note` TEXT NOT NULL DEFAULT '',
              `timestampMillis` INTEGER NOT NULL,
              `previousDueAtMillis` INTEGER NOT NULL DEFAULT 0,
              `newDueAtMillis` INTEGER NOT NULL DEFAULT 0,
              PRIMARY KEY(`id`)
            )
            """.trimIndent()
          )
          db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_money_transactions_loanId` ON `money_transactions` (`loanId`)"
          )
          // Backfill initial GIVEN entry for existing money_loans rows
          db.execSQL(
            """
            INSERT OR IGNORE INTO `money_transactions` (
              `id`, `loanId`, `type`, `amountRupees`, `note`, `timestampMillis`, `previousDueAtMillis`, `newDueAtMillis`
            )
            SELECT 'init_' || `id`, `id`, 'GIVEN', `amountRupees`, `notes`, `givenAtMillis`, 0, 0
            FROM `money_loans`
            """.trimIndent()
          )
          // Backfill settlement RECEIVED entry for already returned loans
          db.execSQL(
            """
            INSERT OR IGNORE INTO `money_transactions` (
              `id`, `loanId`, `type`, `amountRupees`, `note`, `timestampMillis`, `previousDueAtMillis`, `newDueAtMillis`
            )
            SELECT
              'settle_' || `id`,
              `id`,
              'RECEIVED',
              `amountRupees`,
              '',
              CASE WHEN `returnedAtMillis` > 0 THEN `returnedAtMillis` ELSE `updatedAtMillis` END,
              0,
              0
            FROM `money_loans`
            WHERE `isReturned` = 1
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "smaran_tasks.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
