package com.example.teste.dao

import androidx.room.*

@Dao
interface CachedAirQualityDao {

    @Query("SELECT * FROM cached_air_quality WHERE locationKey = :key LIMIT 1")
    fun getByLocation(key: String): CachedAirQuality?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(entry: CachedAirQuality)

    @Query("DELETE FROM cached_air_quality WHERE timestamp < :cutoff")
    fun deleteExpired(cutoff: Long)

    @Query("DELETE FROM cached_air_quality")
    fun deleteAll()
}