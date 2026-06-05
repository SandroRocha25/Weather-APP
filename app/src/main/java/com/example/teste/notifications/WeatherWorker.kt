package com.example.teste.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.teste.api.RetrofitInstance
import com.example.teste.preferences.AppPreferences
import kotlinx.coroutines.flow.first

class WeatherWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = AppPreferences(applicationContext)

        // Lê a última localização guardada nas preferências
        val lat = prefs.lastLat.first().toDoubleOrNull() ?: 0.0
        val lon = prefs.lastLon.first().toDoubleOrNull() ?: 0.0
        val city = prefs.lastCity.first()
        val unit = prefs.temperatureUnit.first()

        val notifications = Notifications(applicationContext)
        notifications.createNotificationChannel()

        // Se não tiver localização guardada, mostra notificação genérica
        if (lat == 0.0 && lon == 0.0) {
            notifications.showNotification(
                "☀️ Previsão do tempo",
                "Abre a app para ver o tempo na tua localização!"
            )
            return Result.success()
        }

        return try {
            // Vai buscar o tempo à API para a última localização conhecida
            val response = RetrofitInstance.api.getWeather(lat, lon)
            val weather = response.current_weather

            val tempFormatada = if (unit == "F") {
                val fahrenheit = (weather.temperature * 9 / 5) + 32
                "%.1f°F".format(fahrenheit)
            } else {
                "${weather.temperature}°C"
            }

            val icone = when (weather.weathercode) {
                0 -> "☀️"
                1, 2, 3 -> "⛅"
                45, 48 -> "🌫️"
                51, 53, 55 -> "🌦️"
                61, 63, 65 -> "🌧️"
                71, 73, 75 -> "❄️"
                80, 81, 82 -> "🌧️"
                95 -> "⛈️"
                else -> "🌤️"
            }

            notifications.showNotification(
                "$icone Tempo em $city",
                "Temperatura atual: $tempFormatada — Toca para mais detalhes"
            )

            Result.success()
        } catch (e: Exception) {
            // Se falhar a API, mostra notificação genérica
            notifications.showNotification(
                "☀️ Previsão do tempo",
                "Abre a app para ver o tempo na tua localização!"
            )
            Result.success()
        }
    }
}