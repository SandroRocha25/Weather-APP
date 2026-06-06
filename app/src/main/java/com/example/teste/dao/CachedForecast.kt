package com.example.teste.dao

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_forecast")
data class CachedForecast(
    @PrimaryKey
    val locationKey: String,   // formato "lat_lon", ex: "41.15_-8.61"
    val jsonData: String,      // ForecastResponse serializado em JSON
    val timestamp: Long        // System.currentTimeMillis() quando foi guardado
)