package com.example.moneyguru.data.repository

import com.example.moneyguru.domain.model.TransactionList
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TransactionRepository {

    private val firestore = FirebaseFirestore.getInstance()

    fun getTransactions(
        uid: String,
        onResult: (List<TransactionList>) -> Unit
    ) {
        firestore.collection("users")
            .document(uid)
            .collection("transactions")
            .get()
            .addOnSuccessListener { result ->
                val list = result.documents.map { doc ->
                    TransactionList(
                        id = doc.id,
                        money = doc.getDouble("money") ?: 0.0,
                        state = doc.getString("state") ?: ""
                    )
                }
                onResult(list)
            }
    }

    suspend fun addTransaction(
        uid: String,
        transaction: TransactionList
    ) {
        firestore.collection("users")
            .document(uid)
            .collection("transactions")
            .add(transaction)
            .await()
    }

    suspend fun deleteTransaction(
        uid: String,
        transactionId: String
    ): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(uid)
                .collection("transactions")
                .document(transactionId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
