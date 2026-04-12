package com.example.teste.api

// Representa a resposta completa que vem da API
data class WeatherResponse(
    val current_weather: CurrentWeather
)

// Representa os dados meteorológicos
data class CurrentWeather(
    val temperature: Double,
    val windspeed: Double,
    val weathercode: Int
)