package com.example.teste.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


//RetrofitInstance é o ponto de ligação entre a app e a API do Open-Meteo

object `RetrofitInstance.kt`  {
    private const val BASE_URL = "https://api.open-meteo.com/"

    val api: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
    }

