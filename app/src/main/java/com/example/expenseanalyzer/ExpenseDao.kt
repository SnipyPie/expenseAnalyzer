package com.example.expenseanalyzer

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insertExpense(expense: Expense)

    @Query("SELECT * FROM expenses WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getAllExpensesByUser(userId: String): List<Expense>

    @Query("SELECT * FROM expenses WHERE userId = :userId AND userType = :userType ORDER BY timestamp DESC")
    suspend fun getExpensesByUserAndType(userId: String, userType: String): List<Expense>

    @Query("DELETE FROM expenses WHERE userId = :userId")
    suspend fun deleteAllExpensesByUser(userId: String)

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    suspend fun getAllExpenses(): List<Expense>
}