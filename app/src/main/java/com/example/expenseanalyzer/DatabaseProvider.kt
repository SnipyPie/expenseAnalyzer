package com.example.expenseanalyzer

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "expense_db"
            ).fallbackToDestructiveMigration() // Optional
                .build()
            INSTANCE = instance
            instance
        }
    }
}