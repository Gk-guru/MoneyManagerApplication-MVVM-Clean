package com.example.moneyguru.presentation.user

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyguru.data.repository.UserRepository
import com.example.moneyguru.domain.model.ChatUser
import com.example.moneyguru.domain.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class UserViewModel(
    private val repository: UserRepository = UserRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _userProfile = mutableStateOf<User?>(null)
    val userProfile: State<User?> = _userProfile

    fun fetchUserProfile() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val result = repository.getUserDetails(uid)
            if (result.isSuccess) {
                _userProfile.value = result.getOrNull()
            }
        }
    }

    fun updateUserProfile(
        name: String,
        occupation: String,
        age: Int,
        phone: String,
        income: Double
    ) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.updateUserProfile(uid, name, occupation, age, phone, income)
            fetchUserProfile()
        }
    }

    fun updateProfileImage(uri: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.updateProfileImage(uid, uri)
            fetchUserProfile()
        }
    }

    fun getUserByEmail(
        email: String,
        onResult: (ChatUser?) -> Unit
    ) {
        FirebaseFirestore.getInstance()
            .collection("users")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { result ->
                if (!result.isEmpty) {
                    val document = result.documents[0]
                    val user = ChatUser(
                        uid = document.id,
                        name = document.getString("name") ?: "",
                        email = document.getString("email") ?: "",
                        fcm = document.getString("fcm") ?: ""
                    )
                    onResult(user)
                } else {
                    onResult(null)
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }
}
