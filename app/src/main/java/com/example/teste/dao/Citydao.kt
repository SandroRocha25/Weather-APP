package com.example.teste.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query



@Dao
interface CityDao {
    @Insert
    fun insert(city: City)

    @Delete
    fun delete(city: City)

    @Query("SELECT * FROM cities")
    fun getAll(): List<City>

    @Query("SELECT * FROM cities WHERE id = :id")
    fun getById(id: Int): City
}