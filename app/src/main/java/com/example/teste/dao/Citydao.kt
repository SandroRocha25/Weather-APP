package com.example.teste.dao

import androidx.room.*

@Dao
interface CityDao {

    @Query("SELECT * FROM cities") // Garante que 'cities' é o nome da tua tabela na Room
    fun getAll(): List<City>

    // SOLUÇÃO DO ERRO: Declara a função exatamente com o nome que o ViewModel está a chamar
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCity(city: City)

    @Delete
    fun delete(city: City)
}