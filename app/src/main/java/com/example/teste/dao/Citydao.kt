package com.example.teste.dao

import androidx.room3.Dao
import androidx.room3.Delete

@Dao
interface CityDao {
    @insert
    fun insert(city: City)

    @Delete
    fun delete(city: City)




}

annotation class insert
