package com.example.teste.api

data class AirQualityResponse(
    val hourly: AirQualityHourly
)

data class AirQualityHourly(
    val time: List<String>,
    val pm10: List<Double?>,
    val pm2_5: List<Double?>,
    val european_aqi: List<Int?>
)