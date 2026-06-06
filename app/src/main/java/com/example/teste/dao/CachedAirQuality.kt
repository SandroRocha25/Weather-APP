package com.example.teste.dao

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_air_quality")
data class CachedAirQuality(
    @PrimaryKey
    val locationKey: String,   // formato "lat_lon"
    val jsonData: String,      // AirQualityResponse serializado em JSON
    val timestamp: Long        // System.currentTimeMillis() quando foi guardado
)