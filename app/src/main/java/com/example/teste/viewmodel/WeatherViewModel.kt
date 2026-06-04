package com.example.teste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class WeatherUiState(
    val cidadeNome: String = "A carregar...",
    val icone: String = "?",
    val temperatura : String = "--°C",
    val condicao: String = "Desconhecido"
)

class WeatherViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun loadWeatherForLocation( nome: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            // Simulação da Forecast API
            kotlinx.coroutines.delay(400)
            _uiState.update {
                it.copy(
                    cidadeNome = nome,
                    temperatura = "24°C",
                    condicao = "Céu Limpo"
                )
            }
        }
    }
}

//