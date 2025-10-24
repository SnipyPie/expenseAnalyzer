package com.example.expenseanalyzer

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import android.util.Log
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun getCurrentUserId(): String? = auth.currentUser?.uid

    suspend fun saveExpense(expense: FirestoreExpense): Boolean {
        return try {
            val userId = getCurrentUserId() ?: return false
            Log.d("FirestoreRepo", "Attempting to save expense for user: $userId")
            Log.d("FirestoreRepo", "Expense data: $expense")

            firestore.collection("users")
                .document(userId)
                .collection("expenses")
                .add(expense)
                .await()

            Log.d("FirestoreRepo", "Expense saved successfully")
            true
        } catch (e: Exception) {
            Log.e("FirestoreRepo", "Failed to save expense: ${e.message}", e)
            false
        }
    }

    suspend fun getExpensesByUserType(userType: String): List<FirestoreExpense> {
        return try {
            val userId = getCurrentUserId()
            if (userId == null) {
                Log.e("FirestoreRepo", "User ID is null when fetching expenses by user type")
                return emptyList()
            }

            Log.d("FirestoreRepo", "=== FIRESTORE QUERY BY USER TYPE ===")
            Log.d("FirestoreRepo", "User ID: $userId")
            Log.d("FirestoreRepo", "Searching for userType: '$userType'")
            Log.d("FirestoreRepo", "Query path: users/$userId/expenses")

            val result = firestore.collection("users")
                .document(userId)
                .collection("expenses")
                .whereEqualTo("userType", userType)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            Log.d("FirestoreRepo", "=== QUERY RESULTS ===")
            Log.d("FirestoreRepo", "Documents found: ${result.documents.size}")

            // Log each document's raw data
            result.documents.forEachIndexed { index, doc ->
                Log.d("FirestoreRepo", "Document $index ID: ${doc.id}")
                Log.d("FirestoreRepo", "Document $index data: ${doc.data}")
                Log.d("FirestoreRepo", "Document $index userType field: '${doc.getString("userType")}'")
            }

            val expenses = result.documents.mapNotNull { document ->
                try {
                    val expense = document.toObject(FirestoreExpense::class.java)
                    Log.d("FirestoreRepo", "Successfully parsed expense: $expense")
                    expense
                } catch (e: Exception) {
                    Log.e("FirestoreRepo", "Error parsing document ${document.id}: ${e.message}")
                    Log.e("FirestoreRepo", "Document data was: ${document.data}")
                    null
                }
            }

            Log.d("FirestoreRepo", "=== PARSING COMPLETE ===")
            Log.d("FirestoreRepo", "Successfully parsed ${expenses.size} out of ${result.documents.size} documents")
            expenses
        } catch (e: Exception) {
            Log.e("FirestoreRepo", "=== FIRESTORE ERROR ===", e)
            Log.e("FirestoreRepo", "Error message: ${e.message}")
            Log.e("FirestoreRepo", "Error cause: ${e.cause}")
            emptyList()
        }
    }

    suspend fun getAllUserExpenses(): List<FirestoreExpense> {
        return try {
            val userId = getCurrentUserId()
            if (userId == null) {
                Log.e("FirestoreRepo", "User ID is null when fetching all expenses")
                return emptyList()
            }

            Log.d("FirestoreRepo", "=== FETCHING ALL USER EXPENSES ===")
            Log.d("FirestoreRepo", "User ID: $userId")
            Log.d("FirestoreRepo", "Query path: users/$userId/expenses")

            val result = firestore.collection("users")
                .document(userId)
                .collection("expenses")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()

            Log.d("FirestoreRepo", "=== ALL EXPENSES QUERY RESULTS ===")
            Log.d("FirestoreRepo", "Total documents found: ${result.documents.size}")

            if (result.documents.isEmpty()) {
                Log.w("FirestoreRepo", "No documents found in users/$userId/expenses")
                Log.w("FirestoreRepo", "Possible issues:")
                Log.w("FirestoreRepo", "1. No expenses have been saved yet")
                Log.w("FirestoreRepo", "2. User ID mismatch")
                Log.w("FirestoreRepo", "3. Firestore rules blocking access")
            }

            val expenses = result.documents.mapNotNull { document ->
                try {
                    val expense = document.toObject(FirestoreExpense::class.java)
                    Log.d("FirestoreRepo", "Parsed expense from ${document.id}: $expense")
                    expense
                } catch (e: Exception) {
                    Log.e("FirestoreRepo", "Error parsing document ${document.id}: ${e.message}")
                    Log.e("FirestoreRepo", "Raw document data: ${document.data}")
                    null
                }
            }

            Log.d("FirestoreRepo", "=== PARSING SUMMARY ===")
            Log.d("FirestoreRepo", "Successfully parsed: ${expenses.size}/${result.documents.size} documents")
            expenses
        } catch (e: Exception) {
            Log.e("FirestoreRepo", "=== ERROR FETCHING ALL EXPENSES ===", e)
            Log.e("FirestoreRepo", "Error details: ${e.message}")
            emptyList()
        }
    }

    suspend fun deleteAllUserExpenses(): Boolean {
        return try {
            val userId = getCurrentUserId() ?: return false

            val batch = firestore.batch()
            val expenses = firestore.collection("users")
                .document(userId)
                .collection("expenses")
                .get()
                .await()

            expenses.documents.forEach { document ->
                batch.delete(document.reference)
            }

            batch.commit().await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreRepo", "Error deleting all user expenses: ${e.message}", e)
            false
        }
    }
}