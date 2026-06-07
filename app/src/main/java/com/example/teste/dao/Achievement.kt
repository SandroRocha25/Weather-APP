package com.example.teste.dao

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")

data class Achievement(
    @PrimaryKey
    val id: String,            // ex: "first_detail", "explorer"
    val name: String,          // ex: "Primeira Consulta"
    val description: String,   // ex: "Abriste o detalhe de uma localidade"
    val isUnlocked: Boolean,   // true quando desbloqueado
    val progress: Int,         // progresso atual (ex: 3 de 10)
    val target: Int            // objetivo para desbloquear (ex: 10)
)