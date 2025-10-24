package com.example.expenseanalyzer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class Activity_Dashboard : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        val userType = intent.getStringExtra("userType")
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvSummary = findViewById<TextView>(R.id.tvSummary)
        val btnMaintainJournal = findViewById<Button>(R.id.btnMaintainJournal)

        // Show dynamic welcome message
        tvWelcome.text = "Welcome, ${userType?.capitalize()} User!"

        btnMaintainJournal.setOnClickListener {
            val intent = Intent(this, ActivityJournal::class.java)
            intent.putExtra("userType", userType)
            startActivity(intent)
        }
    }
}