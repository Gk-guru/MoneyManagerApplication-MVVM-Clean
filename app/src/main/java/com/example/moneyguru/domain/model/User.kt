package com.example.moneyguru.domain.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val occupation: String = "",
    val age: Int = 0,
    val income: Double = 0.0,
    val phone: String = "",
    val profileImageUrl: String? = null,
    val fcm: String=""
)