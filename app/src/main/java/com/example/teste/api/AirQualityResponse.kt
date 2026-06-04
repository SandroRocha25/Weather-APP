package com.example.teste.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Interface que define os pedidos à Air Quality API do Open-Meteo
interface AirQualityApiService {

    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("hourly") hourly: String = "pm10,pm2_5,european_aqi",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 1
    ): AirQualityResponse

    companion object {
        private const val BASE_URL = "https://air-quality-api.open-meteo.com/"

        val instance: AirQualityApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(AirQualityApiService::class.java)
        }
    }
}