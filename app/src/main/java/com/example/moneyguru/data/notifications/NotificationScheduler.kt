package com.example.moneyguru.data.notifications

import com.example.moneyguru.data.worker.ScheduleWorker

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit


object NotificationScheduler {

    fun scheduleReminder(
        context: Context,
        triggerTime: Long,
        message: String
    ) {
        NotificationHelper.createNotificationChannel(context)

        val delay =
            triggerTime - System.currentTimeMillis()

        if (delay <= 0) return

        val data =
            Data.Builder()
                .putString("message", message)
                .build()

        val request =
            OneTimeWorkRequestBuilder<ScheduleWorker>()
                .setInitialDelay(
                    delay,
                    TimeUnit.MILLISECONDS
                )
                .setInputData(data)
                .build()

        WorkManager
            .getInstance(context)
            .enqueue(request)
    }
}