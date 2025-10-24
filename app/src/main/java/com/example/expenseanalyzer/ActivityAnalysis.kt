package com.example.expenseanalyzer

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ActivityAnalysis : AppCompatActivity() {
    private lateinit var firestoreRepository: FirestoreRepository
    private lateinit var aiRecommendationService: AIRecommendationService
    private lateinit var auth: FirebaseAuth
    private lateinit var tvTotalExpenses: TextView
    private lateinit var tvAverageDaily: TextView
    private lateinit var tvHighestCategory: TextView
    private lateinit var tvCategoryBreakdown: TextView
    private lateinit var tvRecommendations: TextView
    private lateinit var tvSpendingTrend: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_analysis)

        firestoreRepository = FirestoreRepository()
        aiRecommendationService = AIRecommendationService()
        auth = FirebaseAuth.getInstance()
        val userType = intent.getStringExtra("userType")

        Log.d("ActivityAnalysis", "Started with userType: $userType")
        Log.d("ActivityAnalysis", "Current user: ${auth.currentUser?.email}")

        initializeViews()
        loadExpenseData(userType)
    }

    private fun initializeViews() {
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses)
        tvAverageDaily = findViewById(R.id.tvAverageDaily)
        tvHighestCategory = findViewById(R.id.tvHighestCategory)
        tvCategoryBreakdown = findViewById(R.id.tvCategoryBreakdown)
        tvRecommendations = findViewById(R.id.tvRecommendations)
        tvSpendingTrend = findViewById(R.id.tvSpendingTrend)

        // Show loading state
        showLoadingState()
    }

    private fun showLoadingState() {
        tvTotalExpenses.text = "Loading..."
        tvAverageDaily.text = "Loading..."
        tvHighestCategory.text = "Loading..."
        tvCategoryBreakdown.text = "Loading expense data..."
        tvSpendingTrend.text = "Loading trend data..."
        tvRecommendations.text = "Generating recommendations..."
    }

    private fun loadExpenseData(userType: String?) {
        // Check if user is authenticated
        if (auth.currentUser == null) {
            Log.e("ActivityAnalysis", "User not authenticated")
            Toast.makeText(this, "Please log in to view analysis", Toast.LENGTH_SHORT).show()
            showEmptyState()
            return
        }

        Log.d("ActivityAnalysis", "Loading expense data for userType: $userType")

        lifecycleScope.launch {
            try {
                // Always get all expenses first to debug
                val allExpenses = firestoreRepository.getAllUserExpenses()
                Log.d("ActivityAnalysis", "Retrieved ${allExpenses.size} total expenses")

                // Filter by userType if specified
                val expenses = if (userType != null) {
                    Log.d("ActivityAnalysis", "Filtering expenses by user type: $userType")
                    val filtered = allExpenses.filter { it.userType == userType }
                    Log.d("ActivityAnalysis", "Filtered to ${filtered.size} expenses")
                    filtered
                } else {
                    allExpenses
                }

                Log.d("ActivityAnalysis", "Retrieved ${expenses.size} expenses")
                expenses.forEach { expense ->
                    Log.d("ActivityAnalysis", "Expense: $expense")
                }

                runOnUiThread {
                    if (expenses.isEmpty()) {
                        Log.w("ActivityAnalysis", "No expenses found")
                        Toast.makeText(this@ActivityAnalysis,
                            "No expense data found for ${userType ?: "this user"}. Please add some expenses first.",
                            Toast.LENGTH_LONG).show()
                        showEmptyState()
                    } else {
                        Log.d("ActivityAnalysis", "Displaying analysis for ${expenses.size} expenses")
                        calculateStatistics(expenses, userType)
                        showCategoryBreakdown(expenses)
                        showSpendingTrend(expenses)
                        generateRecommendations(expenses, userType)
                    }
                }

            } catch (e: Exception) {
                Log.e("ActivityAnalysis", "Error loading expense data: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this@ActivityAnalysis, "Error loading data: ${e.message}", Toast.LENGTH_LONG).show()
                    showEmptyState()
                }
            }
        }
    }

    private fun showEmptyState() {
        val currentUser = auth.currentUser
        val userEmail = currentUser?.email ?: "Unknown"

        tvTotalExpenses.text = "Total Expenses: $0.00"
        tvAverageDaily.text = "Average Daily: $0.00"
        tvHighestCategory.text = "Highest Category: N/A"
        tvCategoryBreakdown.text = "No data available for $userEmail.\nPlease add some expenses first."
        tvSpendingTrend.text = "No trend data available."
        tvRecommendations.text = "• Start by adding your daily expenses\n• Track expenses for at least a week to get meaningful insights\n• Be consistent with your expense tracking"
    }

    private fun calculateStatistics(expenses: List<FirestoreExpense>, userType: String?) {
        Log.d("ActivityAnalysis", "Calculating statistics for ${expenses.size} expenses")

        val totalExpenses = expenses.sumOf { it.rent + it.shopping + it.food + it.misc }
        val averageDaily = if (expenses.isNotEmpty()) totalExpenses / expenses.size else 0.0

        Log.d("ActivityAnalysis", "Total expenses: $totalExpenses, Average daily: $averageDaily")

        val categoryTotals = mapOf(
            "Rent" to expenses.sumOf { it.rent },
            "Shopping" to expenses.sumOf { it.shopping },
            "Food" to expenses.sumOf { it.food },
            "Miscellaneous" to expenses.sumOf { it.misc }
        )

        Log.d("ActivityAnalysis", "Category totals: $categoryTotals")

        val highestCategory = categoryTotals.maxByOrNull { it.value }

        // Show user context in the display
        val currentUser = auth.currentUser
        val userInfo = "${currentUser?.email} (${userType?.replaceFirstChar { it.uppercase() }})"

        tvTotalExpenses.text = "Total Expenses: $${String.format("%.2f", totalExpenses)}\nUser: $userInfo"
        tvAverageDaily.text = "Average Daily: $${String.format("%.2f", averageDaily)}"
        tvHighestCategory.text = "Highest Category: ${highestCategory?.key ?: "N/A"} ($${String.format("%.2f", highestCategory?.value ?: 0.0)})"

        Log.d("ActivityAnalysis", "Statistics calculated and displayed")
    }

    private fun showCategoryBreakdown(expenses: List<FirestoreExpense>) {
        Log.d("ActivityAnalysis", "Showing category breakdown")

        val totalRent = expenses.sumOf { it.rent }
        val totalShopping = expenses.sumOf { it.shopping }
        val totalFood = expenses.sumOf { it.food }
        val totalMisc = expenses.sumOf { it.misc }
        val grandTotal = totalRent + totalShopping + totalFood + totalMisc

        Log.d("ActivityAnalysis", "Category totals - Rent: $totalRent, Shopping: $totalShopping, Food: $totalFood, Misc: $totalMisc, Grand Total: $grandTotal")

        val breakdown = StringBuilder()
        breakdown.append("Category Breakdown:\n\n")

        if (grandTotal > 0) {
            if (totalRent > 0) {
                val percentage = (totalRent / grandTotal * 100)
                breakdown.append("🏠 Rent: $${String.format("%.2f", totalRent)} (${String.format("%.1f", percentage)}%)\n")
            }

            if (totalShopping > 0) {
                val percentage = (totalShopping / grandTotal * 100)
                breakdown.append("🛒 Shopping: $${String.format("%.2f", totalShopping)} (${String.format("%.1f", percentage)}%)\n")
            }

            if (totalFood > 0) {
                val percentage = (totalFood / grandTotal * 100)
                breakdown.append("🍽️ Food: $${String.format("%.2f", totalFood)} (${String.format("%.1f", percentage)}%)\n")
            }

            if (totalMisc > 0) {
                val percentage = (totalMisc / grandTotal * 100)
                breakdown.append("📦 Miscellaneous: $${String.format("%.2f", totalMisc)} (${String.format("%.1f", percentage)}%)\n")
            }
        } else {
            breakdown.append("No expenses recorded yet.")
        }

        tvCategoryBreakdown.text = breakdown.toString()
        Log.d("ActivityAnalysis", "Category breakdown displayed")
    }

    private fun showSpendingTrend(expenses: List<FirestoreExpense>) {
        Log.d("ActivityAnalysis", "Showing spending trend")

        val sortedExpenses = expenses.sortedBy { it.timestamp }
        val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())

        val trend = StringBuilder()
        trend.append("Recent Spending Trend:\n\n")

        // Show last 5 entries or all if less than 5
        val recentExpenses = sortedExpenses.takeLast(5)

        Log.d("ActivityAnalysis", "Showing trend for ${recentExpenses.size} recent expenses")

        recentExpenses.forEach { expense ->
            val date = dateFormat.format(Date(expense.timestamp))
            val total = expense.rent + expense.shopping + expense.food + expense.misc
            trend.append("📅 $date: $${String.format("%.2f", total)}\n")
        }

        // Calculate trend direction
        if (recentExpenses.size >= 2) {
            val firstTotal = recentExpenses.first().let { it.rent + it.shopping + it.food + it.misc }
            val lastTotal = recentExpenses.last().let { it.rent + it.shopping + it.food + it.misc }

            trend.append("\n")
            when {
                lastTotal > firstTotal * 1.1 -> trend.append("📈 Spending is increasing")
                lastTotal < firstTotal * 0.9 -> trend.append("📉 Spending is decreasing")
                else -> trend.append("📊 Spending is stable")
            }
        }

        tvSpendingTrend.text = trend.toString()
        Log.d("ActivityAnalysis", "Spending trend displayed")
    }

    private fun generateRecommendations(expenses: List<FirestoreExpense>, userType: String?) {
        Log.d("ActivityAnalysis", "Generating recommendations")
        val currentUser = auth.currentUser

        // Show loading state
        tvRecommendations.text = "🤖 Generating AI recommendations..."

        // Generate AI recommendations asynchronously
        lifecycleScope.launch {
            try {
                Log.d("ActivityAnalysis", "Requesting AI recommendations")
                val aiRecommendations = aiRecommendationService.generateRecommendations(
                    expenses = expenses,
                    userType = userType,
                    userEmail = currentUser?.email
                )

                runOnUiThread {
                    tvRecommendations.text = aiRecommendations
                    Log.d("ActivityAnalysis", "AI recommendations displayed successfully")
                }

            } catch (e: Exception) {
                Log.e("ActivityAnalysis", "Error generating AI recommendations: ${e.message}", e)
                runOnUiThread {
                    tvRecommendations.text = "❌ Error generating recommendations. Please check your internet connection and try again."
                }
            }
        }
    }
}