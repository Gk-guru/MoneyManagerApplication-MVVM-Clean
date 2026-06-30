package com.example.moneyguru.presentation.auth

import android.app.Activity
import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyguru.data.repository.AuthRepository
import com.example.moneyguru.data.repository.SchedulingRepository
import com.example.moneyguru.data.repository.TransactionRepository
import com.example.moneyguru.data.repository.UserRepository
import com.example.moneyguru.domain.model.ChatUser
import com.example.moneyguru.domain.model.SchedulingTask
import com.example.moneyguru.domain.model.TransactionList
import com.example.moneyguru.domain.model.User
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: FirebaseUser?) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository(),
    private val transactionRepository: TransactionRepository = TransactionRepository(),
    private val schedulingRepository: SchedulingRepository = SchedulingRepository()
) : ViewModel() {

    private val _authState = mutableStateOf<AuthState>(AuthState.Idle)
    val authState: State<AuthState> = _authState

    private val _verificationId = mutableStateOf<String?>(null)
    private val _isPhoneVerified = mutableStateOf(false)
    val isPhoneVerified: State<Boolean> = _isPhoneVerified

    private val _userProfile = mutableStateOf<User?>(null)
    val userProfile: State<User?> = _userProfile

    private val _transactions = MutableStateFlow<List<TransactionList>>(emptyList())
    val transactions: StateFlow<List<TransactionList>> = _transactions.asStateFlow()

    private val _scheduledTasks = MutableStateFlow<List<SchedulingTask>>(emptyList())
    val scheduledTasks: StateFlow<List<SchedulingTask>> = _scheduledTasks.asStateFlow()

    init {
        checkAuthStatus()
    }

    fun fetchUserProfile() {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            val result = userRepository.getUserDetails(uid)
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
        income: Double,
        onSuccess: () -> Unit = {}
    ) {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            try {
                userRepository.updateUserProfile(uid, name, occupation, age, phone, income)
                onSuccess()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Update failed")
            }
        }
    }

    fun updateProfileImage(uri: String) {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            try {
                userRepository.updateProfileImage(uid, uri)
                fetchUserProfile()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Image update failed")
            }
        }
    }

    fun checkAuthStatus() {
        val user = repository.getCurrentUser()
        if (user != null) {
            _authState.value = AuthState.Authenticated(user)
        } else {
            _authState.value = AuthState.Idle
        }
    }

    fun login(email: String, pass: String) {
        if (email.isEmpty() || pass.isEmpty()) {
            _authState.value = AuthState.Error("Email And Pass Cannot Be Empty")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.value = AuthState.Error("Invalid email Formati")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.login(email, pass)
            if (result.isSuccess) {
                _authState.value = AuthState.Authenticated(result.getOrNull())
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Login failed"
                _authState.value = AuthState.Error(errorMsg)
            }
        }
    }

    fun signup(
        email: String,
        pass: String,
        name: String,
        occupation: String,
        age: String,
        income: String,
        phone: String,
        token: String
    ) {
        if (email.isEmpty() || pass.isEmpty()) {
            _authState.value = AuthState.Error("Email and Password cannot be empty")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.value = AuthState.Error("Invalid email format")
            return
        }

        _authState.value = AuthState.Loading

        viewModelScope.launch {
            val result = repository.signup(email, pass)
            if (result.isSuccess) {
                val uid = result.getOrNull()?.uid ?: return@launch
                val user = User(
                    uid = uid,
                    name = name,
                    email = email,
                    occupation = occupation,
                    age = age.toIntOrNull() ?: 0,
                    income = income.toDoubleOrNull() ?: 0.0,
                    phone = phone,
                    profileImageUrl = null,
                    fcm = token
                )

                val firestoreResult = userRepository.saveUserToFirestore(user)
                if (firestoreResult.isSuccess) {
                    _authState.value = AuthState.Authenticated(result.getOrNull())
                } else {
                    val error = firestoreResult.exceptionOrNull()?.message ?: "Failed to save user"
                    _authState.value = AuthState.Error(error)
                }
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Signup failed"
                _authState.value = AuthState.Error(errorMsg)
            }
        }
    }

    fun resetPassword(email: String, onSuccess: () -> Unit) {
        if (email.isEmpty()) {
            _authState.value = AuthState.Error("Enter email")
            return
        }
        viewModelScope.launch {
            val result = repository.resetPassword(email)
            if (result.isSuccess) {
                onSuccess()
            } else {
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Failed to send reset email"
                )
            }
        }
    }

    fun logout() {
        repository.logout()
        _authState.value = AuthState.Idle
    }

    fun sendOtp(phoneNumber: String, activity: Activity) {
        _authState.value = AuthState.Loading
        repository.sendOtp(
            phoneNumber = phoneNumber,
            activity = activity,
            onCodeSent = { verificationId, _ ->
                _verificationId.value = verificationId
                _authState.value = AuthState.Idle
            },
            onVerificationCompleted = { credential ->
                _isPhoneVerified.value = true
                _authState.value = AuthState.Idle
            },
            onVerificationFailed = { e ->
                _authState.value = AuthState.Error(e.message ?: "Verification failed")
            }
        )
    }

    fun verifyOtp(otp: String) {
        val verificationId = _verificationId.value ?: return
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val credential = PhoneAuthProvider.getCredential(verificationId, otp)
            val result = repository.verifyOtp(credential)
            if (result.isSuccess) {
                _isPhoneVerified.value = true
                _authState.value = AuthState.Idle
            } else {
                _isPhoneVerified.value = false
                _authState.value = AuthState.Error(
                    result.exceptionOrNull()?.message ?: "Invalid OTP"
                )
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.signInWithGoogle(idToken)
            if (result.isSuccess) {
                _authState.value = AuthState.Authenticated(result.getOrNull())
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Google Sign Failed"
                _authState.value = AuthState.Error(errorMsg)
            }
        }
    }

    fun getUserByEmail(email: String, onResult: (ChatUser?) -> Unit) {
        viewModelScope.launch {
            val result = userRepository.getUserByEmail(email)
            if (result.isSuccess) {
                val user = result.getOrNull()
                val chatUser = user?.let {
                    ChatUser(
                        uid = it.uid,
                        name = it.name,
                        email = it.email,
                        fcm = it.fcm,
                        fcmToken = it.fcm
                    )
                }
                onResult(chatUser)
            } else {
                onResult(null)
            }
        }
    }

    // Transaction methods
    fun loadTransactions() {
        val uid = repository.getCurrentUser()?.uid ?: return
        transactionRepository.getTransactions(uid) { list ->
            _transactions.value = list
        }
    }

    fun addTransaction(transaction: TransactionList) {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            transactionRepository.addTransaction(uid, transaction)
            loadTransactions()
        }
    }

    fun deleteTransaction(transactionId: String) {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            transactionRepository.deleteTransaction(uid, transactionId)
            loadTransactions()
        }
    }

    // Scheduling methods
    fun loadScheduledTasks() {
        val uid = repository.getCurrentUser()?.uid ?: return
        schedulingRepository.getScheduledTasks(uid) { tasks ->
            _scheduledTasks.value = tasks
        }
    }

    fun addSchedulingTask(task: SchedulingTask) {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            schedulingRepository.addSchedulingTask(uid, task)
            loadScheduledTasks()
        }
    }

    fun deleteScheduledTask(taskId: String) {
        val uid = repository.getCurrentUser()?.uid ?: return
        viewModelScope.launch {
            schedulingRepository.deleteScheduledTask(uid, taskId)
            loadScheduledTasks()
        }
    }
}
