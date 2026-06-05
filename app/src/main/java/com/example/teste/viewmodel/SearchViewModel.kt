package com.example.teste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.teste.api.GeocodingApiService

data class Localidade(
    val id: Int,
    val nome: String,
    val paisRegiao: String,
    val latitude: Double,
    val longitude: Double
)

data class SearchUiState(
    val results: List<Localidade> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class SearchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    // PONTO 8: Parâmetro paisFiltro gere a filtragem por país e a pesquisa global
    fun searchLocalidade(query: String, limit: Int, paisFiltro: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(results = emptyList()) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Se for "Mundo Inteiro" (paisFiltro vazio), pede o limite exato.
                // Se for um país específico, pede mais resultados (limit * 4) para garantir que sobram cidades após o filtro.
                val response = GeocodingApiService.instance.searchLocations(
                    name = query,
                    count = if (paisFiltro.isBlank()) limit else limit * 4
                )
                val localidades = response.results?.map { result ->
                    Localidade(
                        id = result.id,
                        nome = result.name,
                        paisRegiao = listOfNotNull(result.admin1, result.country).joinToString(", "),
                        latitude = result.latitude,
                        longitude = result.longitude
                    )
                } ?: emptyList()

                // LOGICA MUNDO INTEIRO VS FILTRO POR PAÍS
                val resultadosFinais = if (paisFiltro.isBlank()) {
                    // SE FOR MUNDO INTEIRO: Não filtra por país, aceita todas as localidades do planeta devolvidas pela API
                    localidades.take(limit)
                } else {
                    // SE FOR PORTUGAL / ESPANHA: Aplica o filtro correspondente
                    localidades.filter {
                        val textoPais = it.paisRegiao.lowercase()
                        if (paisFiltro.lowercase() == "spain" || paisFiltro.lowercase() == "espanha") {
                            textoPais.contains("spain") || textoPais.contains("espanha")
                        } else {
                            textoPais.contains(paisFiltro.lowercase())
                        }
                    }.take(limit)
                }

                _uiState.update {
                    it.copy(results = resultadosFinais, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Erro na pesquisa: ${e.message}", isLoading = false)
                }
            }
        }
    }
}