package com.example.expenseanalyzer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ActivityDashboard : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()

        val userType = intent.getStringExtra("userType")
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvSummary = findViewById<TextView>(R.id.tvSummary)
        val btnMaintainJournal = findViewById<Button>(R.id.btnMaintainJournal)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Show dynamic welcome message with user email
        val currentUser = auth.currentUser
        tvWelcome.text = "Welcome, ${userType?.replaceFirstChar { it.uppercase() }} User!\n${currentUser?.email}"

        btnMaintainJournal.setOnClickListener {
            val intent = Intent(this, ActivityJournal::class.java)
            intent.putExtra("userType", userType)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}