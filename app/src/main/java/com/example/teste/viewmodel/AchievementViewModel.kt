package com.example.teste.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.dao.Achievement
import com.example.teste.dao.DataBase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AchievementViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = DataBase.getDatabase(application).achievementDao()

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements: StateFlow<List<Achievement>> = _achievements

    // Lista de todos os achievements possíveis com os seus objetivos
    private val allAchievements = listOf(
        Achievement("first_detail",   "Primeira Consulta", "Abriste o detalhe de uma localidade", false, 0, 1),
        Achievement("explorer",       "Explorador",        "Abriste o detalhe de 10 localidades", false, 0, 10),
        Achievement("first_favorite", "Viajante",          "Adicionaste o primeiro favorito",      false, 0, 1),
        Achievement("collector",      "Colecionador",      "Adicionaste 5 favoritos",              false, 0, 5)
    )

    init {
        viewModelScope.launch {
            // Insere os achievements na base de dados se ainda não existirem (IGNORE faz isso automaticamente)
            withContext(Dispatchers.IO) {
                allAchievements.forEach { dao.insert(it) }
            }
            loadAchievements()
        }
    }

    fun loadAchievements() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { dao.getAll() }
            _achievements.value = list
        }
    }

    // Chamado sempre que o utilizador abre o detalhe de uma localidade
    fun onDetailViewed() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                incrementAndCheck("first_detail")
                incrementAndCheck("explorer")
            }
            loadAchievements()
        }
    }

    // Chamado sempre que o utilizador adiciona um favorito
    fun onFavoriteAdded() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                incrementAndCheck("first_favorite")
                incrementAndCheck("collector")
            }
            loadAchievements()
        }
    }

    // Incrementa o progresso e desbloqueia se atingiu o objetivo
    private fun incrementAndCheck(id: String) {
        val achievement = dao.getById(id) ?: return
        if (achievement.isUnlocked) return  // já desbloqueado, não conta mais

        val newProgress = achievement.progress + 1
        val unlocked = newProgress >= achievement.target
        dao.update(achievement.copy(progress = newProgress, isUnlocked = unlocked))
    }
}