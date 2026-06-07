package com.example.teste.dao

import androidx.room.*

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements")
    fun getAll(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE id = :id LIMIT 1")
    fun getById(id: String): Achievement?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(achievement: Achievement)

    @Update
    fun update(achievement: Achievement)
}