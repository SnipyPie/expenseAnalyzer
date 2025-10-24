package com.example.expenseanalyzer

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class ActivityJournal : AppCompatActivity() {
    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var auth: FirebaseAuth
    private lateinit var etRent: EditText
    private lateinit var etShopping: EditText
    private lateinit var etFood: EditText
    private lateinit var etMisc: EditText
    private lateinit var btnSaveExpenses: Button
    private lateinit var btnViewAnalysis: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_journal)

        firestoreRepository = FirestoreRepository()
        auth = FirebaseAuth.getInstance()
        val userType = intent.getStringExtra("userType")

        initializeViews()
        setupClickListeners(userType)
    }

    private fun initializeViews() {
        etRent = findViewById(R.id.etRent)
        etShopping = findViewById(R.id.etShopping)
        etFood = findViewById(R.id.etFood)
        etMisc = findViewById(R.id.etMisc)
        btnSaveExpenses = findViewById(R.id.btnSaveExpenses)
        btnViewAnalysis = findViewById(R.id.btnViewAnalysis)
    }

    private fun setupClickListeners(userType: String?) {
        btnSaveExpenses.setOnClickListener {
            saveExpenses(userType)
        }

        btnViewAnalysis.setOnClickListener {
            val intent = Intent(this, ActivityAnalysis::class.java)
            intent.putExtra("userType", userType)
            startActivity(intent)
        }
    }

    private fun saveExpenses(userType: String?) {
        // Check if user is authenticated
        if (auth.currentUser == null) {
            Toast.makeText(this, "Please log in to save expenses", Toast.LENGTH_SHORT).show()
            return
        }

        // Get input values
        val rentText = etRent.text.toString().trim()
        val shoppingText = etShopping.text.toString().trim()
        val foodText = etFood.text.toString().trim()
        val miscText = etMisc.text.toString().trim()

        // Validate inputs
        if (rentText.isEmpty() && shoppingText.isEmpty() && foodText.isEmpty() && miscText.isEmpty()) {
            Toast.makeText(this, "Please enter at least one expense amount", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Convert to double, default to 0.0 if empty
            val rent = if (rentText.isEmpty()) 0.0 else rentText.toDouble()
            val shopping = if (shoppingText.isEmpty()) 0.0 else shoppingText.toDouble()
            val food = if (foodText.isEmpty()) 0.0 else foodText.toDouble()
            val misc = if (miscText.isEmpty()) 0.0 else miscText.toDouble()

            // Validate amounts are not negative
            if (rent < 0 || shopping < 0 || food < 0 || misc < 0) {
                Toast.makeText(this, "Expense amounts cannot be negative", Toast.LENGTH_SHORT).show()
                return
            }

            // Create expense object
            val expense = FirestoreExpense(
                rent = rent,
                shopping = shopping,
                food = food,
                misc = misc,
                timestamp = System.currentTimeMillis(),
                userType = userType ?: "unknown"
            )

            // Save to Firestore
            lifecycleScope.launch {
                val success = firestoreRepository.saveExpense(expense)
                runOnUiThread {
                    if (success) {
                        Toast.makeText(this@ActivityJournal, "Expenses saved successfully!", Toast.LENGTH_SHORT).show()
                        clearInputFields()
                    } else {
                        Toast.makeText(this@ActivityJournal, "Failed to save expenses. Please try again.", Toast.LENGTH_LONG).show()
                    }
                }
            }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Please enter valid numbers for expense amounts", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearInputFields() {
        etRent.text.clear()
        etShopping.text.clear()
        etFood.text.clear()
        etMisc.text.clear()
    }
}