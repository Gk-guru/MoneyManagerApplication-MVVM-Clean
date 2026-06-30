package com.example.moneyguru

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.moneyguru.ui.theme.MoneyGuruTheme
import com.example.moneyguru.data.notifications.NotificationHelper
import com.example.moneyguru.presentation.Navigator

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createNotificationChannel(this)
        enableEdgeToEdge()
        setContent {
            MoneyGuruTheme {
                Navigator()
            }
        }
    }
}

