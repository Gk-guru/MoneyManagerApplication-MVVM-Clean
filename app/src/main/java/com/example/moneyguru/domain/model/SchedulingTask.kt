package com.example.moneyguru.domain.model

data class SchedulingTask(
    var id: String = "",
    var Dat: String = "",
    var timestamp: Long = 0L,
    var amount: Double = 0.0,
    var message: String = "",
    var process: String = ""
)