package com.example.moneyguru.data.repository

import com.example.moneyguru.domain.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun saveUserToFirestore(user: User): Result<Unit> {
        return try {
            firestore.collection("users")
                .document(user.uid)
                .set(user)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserDetails(uid: String): Result<User?> {
        return try {
            val document = firestore.collection("users").document(uid).get().await()
            val user = document.toObject(User::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserByEmail(email: String): Result<User?> {
        return try {
            val querySnapshot = firestore.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()
            val user = querySnapshot.documents.firstOrNull()?.toObject(User::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        uid: String,
        name: String,
        occupation: String,
        age: Int,
        phone: String,
        income: Double
    ) {
        firestore.collection("users")
            .document(uid)
            .update(
                "name", name,
                "occupation", occupation,
                "age", age,
                "phone", phone,
                "income", income
            )
            .await()
    }

    suspend fun updateProfileImage(uid: String, uri: String) {
        firestore.collection("users")
            .document(uid)
            .update("profileImageUrl", uri)
            .await()
    }
}
