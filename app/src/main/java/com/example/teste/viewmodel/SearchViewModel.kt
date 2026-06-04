package com.example.teste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class Localidade(
    val id: Int,
    val nome: String,
    val paisRegiao: String,
    val latitude: Double,
    val longitude: Double
)
// amostra os estados - lista das ciadades ou o loading
data class SearchUiState(
    val results: List<Localidade> = emptyList(),
    val isLoading: Boolean = false,
)

// os dados nao vao desaparecer quando o tele rodar
class SearchViewModel : ViewModel() {
    //é privado para ninguém fazer asneiras fora desta classe e alterar os dados
    private val _uiState = MutableStateFlow(SearchUiState())

    // uiState é o que o ecrã Compose vai ler apenas de leitura
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // Função para pesquisar que usa Coroutines para não bloquear a interface do utilizador
    fun searchLocalidade(query: String, limit: Int) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            kotlinx.coroutines.delay(500)

            val mockResults = List(limit) { i ->
                Localidade(
                    id = i,
                    nome = "$query ${i + 1}",
                    paisRegiao = "Região $i, Portugal",
                    latitude = 41.366 + (i * 0.01),
                    longitude = -8.199 - (i * 0.01)
                )
            }
 // desliga a cena de loading e mete a lista das cidades no ecra
            _uiState.update { it.copy(results = mockResults, isLoading = false) }

        }
    }
}