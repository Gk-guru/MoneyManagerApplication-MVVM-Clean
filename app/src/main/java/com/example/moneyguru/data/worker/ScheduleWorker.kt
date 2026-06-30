package com.example.moneyguru.data.worker

import com.example.moneyguru.data.notifications.NotificationHelper

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class ScheduleWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {

        val message =
            inputData.getString("message") ?: "Reminder"

        val notification =
            NotificationCompat.Builder(
                applicationContext,
                NotificationHelper.CHANNEL_ID
            )
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Money Reminder")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()

        NotificationManagerCompat.from(applicationContext).notify(System.currentTimeMillis().toInt(),notification)
        return Result.success()

    }
}