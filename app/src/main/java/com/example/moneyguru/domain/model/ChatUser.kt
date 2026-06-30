package com.example.moneyguru.domain.model

data class ChatUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val fcmToken: String = "",
    val fcm: String
)