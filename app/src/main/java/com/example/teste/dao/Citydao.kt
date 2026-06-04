package com.example.teste.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query



@Dao
interface CityDao {
    @Insert
    suspend fun insert(city: City)

    @Delete
    suspend fun delete(city: City)

    @Query("SELECT * FROM cities")
    suspend fun getAll(): List<City>

    @Query("SELECT * FROM cities WHERE id = :id")
    suspend fun getById(id: Int): City
}