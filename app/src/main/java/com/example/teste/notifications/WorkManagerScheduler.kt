package com.example.teste.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit
import androidx.work.PeriodicWorkRequestBuilder

object WorkManagerScheduler{

    fun scheduleDaily(context: Context, hour: Int, minute: Int){
        // Calculamos quantos minutos faltam até à hora escolhida
        val now=Calendar.getInstance()
        val target=Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY,hour)
            set(Calendar.MINUTE,minute)
            set(Calendar.SECOND,0)
        }
        // Se a hora já passou hoje, agendamos para amanhã
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_MONTH, 1)
        }

        val delay=target.timeInMillis-now.timeInMillis
        // PeriodicWorkRequest significa que repete — neste caso de 24 em 24 horas
        val workRequest= PeriodicWorkRequestBuilder<WeatherWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        // replace significa que se já existir uma tarefa agendada com este nome substitui pela nova
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "weather_notification",
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }
}