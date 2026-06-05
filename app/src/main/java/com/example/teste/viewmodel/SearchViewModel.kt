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

    fun searchLocalidade(query: String, limit: Int) {
        if (query.isBlank()) {
            _uiState.update { it.copy(results = emptyList()) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Chama a Geocoding API real do Open-Meteo
                val response = GeocodingApiService.instance.searchLocations(
                    name = query,
                    count = limit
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

                _uiState.update {
                    it.copy(results = localidades, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Erro na pesquisa: ${e.message}", isLoading = false)
                }
            }
        }
    }
}