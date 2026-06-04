package com.example.teste.api

// --- Resposta para getWeather (tempo atual) ---

data class WeatherResponse(
    val current_weather: CurrentWeather
)

data class CurrentWeather(
    val temperature: Double,
    val windspeed: Double,
    val weathercode: Int
)

// Resposta para o getForecast (detalhe horário + diário)

data class ForecastResponse(
    val hourly: HourlyData,
    val daily: DailyData
)
// Dados de uma hora pretendida, cada campo é uma list
data class HourlyData(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val precipitation: List<Double>,
    val windspeed_10m: List<Double>
)
// Dados de um dia pretendido, cada campo é uma list
data class DailyData(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val precipitation_sum: List<Double>,
    val windspeed_10m_max: List<Double>
)

data class GeocodingResponse(
    val results: List<GeocodingResult>?
)

data class GeocodingResult(
    val id: Int,
    val name: String,
    val country: String?,
    val admin1: String?,
    val latitude: Double,
    val longitude: Double
)