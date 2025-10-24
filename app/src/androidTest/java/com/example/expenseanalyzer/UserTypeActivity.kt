package com.example.expenseanalyzer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class UserTypeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_usertype)
        val btnSalaried = findViewById<Button>(R.id.btnSalaried)
        val btnStudent = findViewById<Button>(R.id.btnStudent)

        btnSalaried.setOnClickListener {
            val intent = Intent(this, Activity_Dashboard::class.java)
            intent.putExtra("userType", "salaried")
            startActivity(intent)
        }

        btnStudent.setOnClickListener {
            val intent = Intent(this, Activity_Dashboard::class.java)
            intent.putExtra("userType", "student")
            startActivity(intent)
        }
    }
}