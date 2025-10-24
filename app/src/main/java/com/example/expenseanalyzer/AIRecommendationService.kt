package com.example.expenseanalyzer

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class AIRecommendationService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    // Google Gemini API Key
    private val apiKey = "AIzaSyBfJ_7EFM3evLOAg7BYugdXMA7ja0Wp9eU"
    private val apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent"

    data class GeminiRequest(
        val contents: List<Content>,
        val generationConfig: GenerationConfig = GenerationConfig()
    )

    data class Content(
        val parts: List<Part>
    )

    data class Part(
        val text: String
    )

    data class GenerationConfig(
        val temperature: Double = 0.7,
        val topK: Int = 40,
        val topP: Double = 0.95,
        val maxOutputTokens: Int = 1024
    )

    data class GeminiResponse(
        val candidates: List<Candidate>
    )

    data class Candidate(
        val content: Content,
        val finishReason: String? = null,
        val safetyRatings: List<SafetyRating>? = null
    )

    data class SafetyRating(
        val category: String,
        val probability: String
    )

    suspend fun generateRecommendations(
        expenses: List<FirestoreExpense>,
        userType: String?,
        userEmail: String?
    ): String = withContext(Dispatchers.IO) {
        try {
            Log.d("AIRecommendation", "Generating Gemini AI recommendations for ${expenses.size} expenses")
            Log.d("AIRecommendation", "API Key status: ${if (apiKey.isNullOrEmpty()) "EMPTY/NULL" else "Present (${apiKey.take(10)}...)"}")

            if (apiKey.isNullOrEmpty() || apiKey == "YOUR_GEMINI_API_KEY_HERE" || apiKey == "") {
                Log.w("AIRecommendation", "Gemini API key not configured, using fallback recommendations")
                Log.w("AIRecommendation", "API Key value: '$apiKey'")
                return@withContext generateFallbackRecommendations(expenses, userType)
            }

            val prompt = buildPrompt(expenses, userType, userEmail)
            Log.d("AIRecommendation", "Generated prompt: $prompt")

            val request = GeminiRequest(
                contents = listOf(
                    Content(
                        parts = listOf(
                            Part(text = prompt)
                        )
                    )
                )
            )

            val requestBody = gson.toJson(request)
                .toRequestBody("application/json".toMediaType())

            val httpRequest = Request.Builder()
                .url("$apiUrl?key=$apiKey")
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()

            Log.d("AIRecommendation", "Making API request to Gemini")

            client.newCall(httpRequest).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e("AIRecommendation", "API request failed: ${response.code} - ${response.message}")
                    val errorBody = response.body?.string()
                    Log.e("AIRecommendation", "Response body: $errorBody")
                    return@withContext generateFallbackRecommendations(expenses, userType)
                }

                val responseBody = response.body?.string()
                Log.d("AIRecommendation", "API response received: $responseBody")

                if (responseBody.isNullOrEmpty()) {
                    Log.e("AIRecommendation", "Empty response from API")
                    return@withContext generateFallbackRecommendations(expenses, userType)
                }

                val geminiResponse = gson.fromJson(responseBody, GeminiResponse::class.java)
                val aiRecommendation = geminiResponse.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (aiRecommendation.isNullOrEmpty()) {
                    Log.e("AIRecommendation", "No recommendation content in API response")
                    return@withContext generateFallbackRecommendations(expenses, userType)
                }

                Log.d("AIRecommendation", "Gemini AI recommendation generated successfully")
                return@withContext formatAIRecommendation(aiRecommendation, userEmail, userType)
            }

        } catch (e: IOException) {
            Log.e("AIRecommendation", "Network error: ${e.message}", e)
            return@withContext generateFallbackRecommendations(expenses, userType)
        } catch (e: Exception) {
            Log.e("AIRecommendation", "Unexpected error: ${e.message}", e)
            return@withContext generateFallbackRecommendations(expenses, userType)
        }
    }

    private fun buildPrompt(expenses: List<FirestoreExpense>, userType: String?, userEmail: String?): String {
        val totalExpenses = expenses.sumOf { it.rent + it.shopping + it.food + it.misc }
        val averageDaily = if (expenses.isNotEmpty()) totalExpenses / expenses.size else 0.0

        val categoryTotals = mapOf(
            "Rent" to expenses.sumOf { it.rent },
            "Shopping" to expenses.sumOf { it.shopping },
            "Food" to expenses.sumOf { it.food },
            "Miscellaneous" to expenses.sumOf { it.misc }
        )

        val recentTrend = if (expenses.size >= 2) {
            val sortedExpenses = expenses.sortedBy { it.timestamp }
            val firstTotal = sortedExpenses.first().let { it.rent + it.shopping + it.food + it.misc }
            val lastTotal = sortedExpenses.last().let { it.rent + it.shopping + it.food + it.misc }

            when {
                lastTotal > firstTotal * 1.1 -> "increasing"
                lastTotal < firstTotal * 0.9 -> "decreasing"
                else -> "stable"
            }
        } else "insufficient data"

        return """
            You are a financial advisor AI specialized in Indian personal finance. Provide personalized expense management recommendations based on the following data:
            
            User Profile:
            - Email: ${userEmail ?: "Unknown"}
            - Type: ${userType ?: "Unknown"} (student or salaried employee)
            - Currency: Indian Rupees (₹)
            
            Expense Summary:
            - Total Expenses: ₹${String.format("%.2f", totalExpenses)}
            - Average per Entry: ₹${String.format("%.2f", averageDaily)}
            - Number of Entries: ${expenses.size}
            - Spending Trend: $recentTrend
            
            Category Breakdown:
            - Rent: ₹${String.format("%.2f", categoryTotals["Rent"] ?: 0.0)} (${if (totalExpenses > 0) String.format("%.1f", (categoryTotals["Rent"] ?: 0.0) / totalExpenses * 100) else "0"}%)
            - Shopping: ₹${String.format("%.2f", categoryTotals["Shopping"] ?: 0.0)} (${if (totalExpenses > 0) String.format("%.1f", (categoryTotals["Shopping"] ?: 0.0) / totalExpenses * 100) else "0"}%)
            - Food: ₹${String.format("%.2f", categoryTotals["Food"] ?: 0.0)} (${if (totalExpenses > 0) String.format("%.1f", (categoryTotals["Food"] ?: 0.0) / totalExpenses * 100) else "0"}%)
            - Miscellaneous: ₹${String.format("%.2f", categoryTotals["Miscellaneous"] ?: 0.0)} (${if (totalExpenses > 0) String.format("%.1f", (categoryTotals["Miscellaneous"] ?: 0.0) / totalExpenses * 100) else "0"}%)
            
            Please provide:
            1. 3-5 specific, actionable recommendations based on this data
            2. Consider the user type (student vs salaried) in your advice
            3. Focus on practical tips for the Indian context
            4. Include both cost-cutting and financial planning advice
            5. Format with bullet points and relevant emojis
            6. Keep recommendations concise but helpful
            
            Start directly with recommendations, no introductory text.
        """.trimIndent()
    }

    private fun formatAIRecommendation(aiRecommendation: String, userEmail: String?, userType: String?): String {
        val header = "🤖 Gemini AI Analysis for: ${userEmail ?: "User"} (${userType?.replaceFirstChar { it.uppercase() } ?: "Unknown"})\n\n"
        return header + aiRecommendation
    }

    private fun generateFallbackRecommendations(expenses: List<FirestoreExpense>, userType: String?): String {
        val totalExpenses = expenses.sumOf { it.rent + it.shopping + it.food + it.misc }
        val averageDaily = if (expenses.isNotEmpty()) totalExpenses / expenses.size else 0.0

        val recommendations = mutableListOf<String>()
        recommendations.add("🔄 Gemini AI recommendations temporarily unavailable - using smart analysis:")
        recommendations.add("")

        // Category-specific recommendations
        val avgRent = if (expenses.isNotEmpty()) expenses.sumOf { it.rent } / expenses.size else 0.0
        val avgShopping = if (expenses.isNotEmpty()) expenses.sumOf { it.shopping } / expenses.size else 0.0
        val avgFood = if (expenses.isNotEmpty()) expenses.sumOf { it.food } / expenses.size else 0.0

        if (avgRent > averageDaily * 0.4) {
            recommendations.add("🏠 Your rent is high (${String.format("%.1f", avgRent/averageDaily*100)}% of expenses) - consider shared accommodation")
        }

        if (avgShopping > averageDaily * 0.3) {
            recommendations.add("🛒 Shopping expenses are significant - try creating monthly budgets and shopping lists")
        }

        if (avgFood > averageDaily * 0.25) {
            recommendations.add("🍽️ Food costs are high - consider meal planning and cooking at home more often")
        }

        // User type specific recommendations
        when (userType) {
            "student" -> {
                recommendations.add("🎓 Student tip: Look for campus discounts and free events")
                recommendations.add("📚 Consider part-time work or freelancing for extra income")
                if (averageDaily > 1000) {
                    recommendations.add("💡 Try to keep daily expenses under ₹1000 as a student")
                }
            }
            "salaried" -> {
                recommendations.add("💼 Build an emergency fund covering 6 months of expenses")
                recommendations.add("📊 Consider investing 20% of income in SIP/mutual funds")
                recommendations.add("💰 Use salary account benefits and corporate discounts")
            }
        }

        // General recommendations
        if (expenses.size >= 7) {
            recommendations.add("📈 Great job tracking expenses consistently!")
        } else {
            recommendations.add("📱 Track expenses daily for better insights")
        }

        recommendations.add("🎯 Set specific monthly savings goals")
        recommendations.add("📊 Review and adjust your budget monthly")

        return recommendations.joinToString("\n")
    }
}