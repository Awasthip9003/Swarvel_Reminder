package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MoneyLoanDao {
  @Query("SELECT * FROM money_loans ORDER BY isReturned ASC, dueAtMillis ASC, updatedAtMillis DESC")
  fun observeAllLoans(): Flow<List<MoneyLoanEntity>>

  @Query("SELECT * FROM money_loans WHERE id = :id LIMIT 1")
  suspend fun getLoanById(id: String): MoneyLoanEntity?

  @Query("SELECT * FROM money_loans WHERE linkedTaskId = :taskId LIMIT 1")
  suspend fun getLoanByLinkedTaskId(taskId: String): MoneyLoanEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(loan: MoneyLoanEntity)

  @Query("DELETE FROM money_loans WHERE id = :id")
  suspend fun deleteById(id: String)

  @Query("SELECT * FROM money_transactions ORDER BY timestampMillis ASC")
  fun observeAllTransactions(): Flow<List<MoneyTransactionEntity>>

  @Query("SELECT * FROM money_transactions WHERE loanId = :loanId ORDER BY timestampMillis ASC")
  suspend fun getTransactionsForLoan(loanId: String): List<MoneyTransactionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTransaction(transaction: MoneyTransactionEntity)

  @Query("DELETE FROM money_transactions WHERE id = :id")
  suspend fun deleteTransactionById(id: String)

  @Query("DELETE FROM money_transactions WHERE loanId = :loanId")
  suspend fun deleteTransactionsForLoan(loanId: String)

  @Query("SELECT * FROM money_loans ORDER BY dueAtMillis ASC")
  suspend fun getAllLoansSnapshot(): List<MoneyLoanEntity>

  @Query("SELECT * FROM money_transactions ORDER BY timestampMillis ASC")
  suspend fun getAllTransactionsSnapshot(): List<MoneyTransactionEntity>

  @Query("DELETE FROM money_loans")
  suspend fun deleteAllLoans()

  @Query("DELETE FROM money_transactions")
  suspend fun deleteAllTransactions()
}
