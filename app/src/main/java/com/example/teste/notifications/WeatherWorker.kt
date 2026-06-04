package com.example.teste.notifications

import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import android.content.Context


class WeatherWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params){
    override suspend fun doWork(): Result {
        val notifications = Notifications(applicationContext)
        notifications.createNotificationChannel()
        notifications.showNotification(
            "Previão do tempo sol",
            "Consulte a previsão do tempo para hoje"
        )
        return Result.success()
    }
}