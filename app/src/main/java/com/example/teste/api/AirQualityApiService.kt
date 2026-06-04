package com.example.teste.api

// Representa a resposta completa da Air Quality API

data class AirQualityResponse(
    val hourly: AirQualityHourly
)

// Dados horários de qualidade do ar
data class AirQualityHourly(
    val time: List<String>,
    val pm10: List<Double?>,
    val pm2_5: List<Double?>,
    val european_aqi: List<Int?>
)