package com.example.teste.dao

import androidx.room.*

@Dao
interface CachedForecastDao {

    @Query("SELECT * FROM cached_forecast WHERE locationKey = :key LIMIT 1")
    fun getByLocation(key: String): CachedForecast?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entry: CachedForecast)

    @Query("DELETE FROM cached_forecast WHERE timestamp < :cutoff")
    fun deleteExpired(cutoff: Long)

    @Query("DELETE FROM cached_forecast")
    fun deleteAll()
}