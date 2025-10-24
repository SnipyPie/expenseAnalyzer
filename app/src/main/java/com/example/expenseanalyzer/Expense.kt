package com.example.expenseanalyzer

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rent: Double,
    val shopping: Double,
    val food: Double,
    val misc: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val userId: String = "", // Add user ID for local storage
    val userType: String = "" // Add user type
)

// Firebase Firestore model (without Room annotations)
data class FirestoreExpense(
    val rent: Double = 0.0,
    val shopping: Double = 0.0,
    val food: Double = 0.0,
    val misc: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val userType: String = ""
)