package com.example.teste.api

import retrofit2.http.GET
import retrofit2.http.Query

// Interface que define os pedidos da API
interface WeatherApiService {

    // Usado no HomeScreen, mostra o tempo atual
    @GET("v1/forecast")

    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current_weather") currentWeather: Boolean = true
    ): WeatherResponse

    // Usado no DetailScreen, mostra a previsão horária e diária

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("hourly") hourly: String = "temperature_2m,precipitation,windspeed_10m",
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,precipitation_sum,windspeed_10m_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): ForecastResponse

    @GET("v1/search")
    suspend fun searchLocations(
        @Query("name") name: String,
        @Query("count") count: Int = 5,
        @Query("language") language: String = "pt",
        @Query("format") format: String = "json"
    ): GeocodingResponse

}
