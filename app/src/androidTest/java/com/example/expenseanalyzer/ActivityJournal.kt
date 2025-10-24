package com.example.expenseanalyzer

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ActivityJournal : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_journal)

        db = AppDatabase.getDatabase(this)

        val etRent = findViewById<EditText>(R.id.etRent)
        val etShopping = findViewById<EditText>(R.id.etShopping)
        val etFood = findViewById<EditText>(R.id.etFood)
        val etMisc = findViewById<EditText>(R.id.etMisc)
        val btnSave = findViewById<Button>(R.id.btnSaveExpenses)

        btnSave.setOnClickListener {
            val rentText = etRent.text.toString()
            val shoppingText = etShopping.text.toString()
            val foodText = etFood.text.toString()
            val miscText = etMisc.text.toString()

            if (rentText.isEmpty() || shoppingText.isEmpty() || foodText.isEmpty() || miscText.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            } else {
                val rent = rentText.toDouble()
                val shopping = shoppingText.toDouble()
                val food = foodText.toDouble()
                val misc = miscText.toDouble()

                val expense = Expense(rent = rent, shopping = shopping, food = food, misc = misc)

                lifecycleScope.launch {
                    db.expenseDao().insertExpense(expense)
                    runOnUiThread {
                        Toast.makeText(this@ActivityJournal, "Expenses saved!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            }
        }
    }
}