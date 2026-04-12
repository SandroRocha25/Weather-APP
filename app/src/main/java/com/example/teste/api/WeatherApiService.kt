package com.example.teste.api

import retrofit2.http.GET
import retrofit2.http.Query

// Interface que define os pedidos que podemos fazer à API
interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current_weather") currentWeather: Boolean = true
    ): WeatherResponse
}
