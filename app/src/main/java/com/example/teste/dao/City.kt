package com.example.teste.dao

import androidx.room3.Entity


import androidx.room3.PrimaryKey

@Entity(tableName = "cities")
data class City(
    @PrimaryKey(autoGenerate = true)
    val id : Int = 0,
    val name : String,
    val country : String,
    val latitude : Double,
    val longitude : Double
)


