package com.example.moneyguru.domain.model

data class Message(
    val senderUid: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)