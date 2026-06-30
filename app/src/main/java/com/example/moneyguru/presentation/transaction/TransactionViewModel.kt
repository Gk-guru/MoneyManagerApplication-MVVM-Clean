package com.example.moneyguru.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneyguru.data.repository.TransactionRepository
import com.example.moneyguru.domain.model.TransactionList
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val repository: TransactionRepository = TransactionRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _transactions = MutableStateFlow<List<TransactionList>>(emptyList())
    val transactions = _transactions.asStateFlow()

    fun loadTransactions() {
        val uid = auth.currentUser?.uid ?: return
        repository.getTransactions(uid) {
            _transactions.value = it
        }
    }

    fun addTransaction(transaction: TransactionList) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.addTransaction(uid, transaction)
            loadTransactions()
        }
    }

    fun deleteTransaction(transactionId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.deleteTransaction(uid, transactionId)
            loadTransactions()
        }
    }
}
