package com.example.expansetracker

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val rent: Double,
    val shopping: Double,
    val food: Double,
    val misc: Double,
    val timestamp: Long = System.currentTimeMillis()
)