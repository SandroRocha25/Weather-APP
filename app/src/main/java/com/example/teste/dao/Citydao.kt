package com.example.teste.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query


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

annotation class insert
