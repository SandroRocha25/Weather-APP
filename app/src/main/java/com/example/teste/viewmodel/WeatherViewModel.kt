package com.example.teste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.api.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cidadeNome: String = "A carregar...",
    val icone: String = "🌤️",
    val temperatura: String = "--°C",
    val condicao: String = "Desconhecido",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    // Carrega o tempo para Porto por defeito quando a app abre
    init {
        loadWeatherForLocation("Porto", 41.1496, -8.6109)
    }

    fun loadWeatherForLocation(nome: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // Chama a Forecast API real
                val response = RetrofitInstance.api.getWeather(lat, lon)
                val weather = response.current_weather

                // Converte o weathercode num ícone e descrição
                val (icone, condicao) = weatherCodeToInfo(weather.weathercode)

                _uiState.update {
                    it.copy(
                        cidadeNome = nome,
                        icone = icone,
                        temperatura = "${weather.temperature}°C",
                        condicao = condicao,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "Erro ao carregar tempo: ${e.message}",
                        isLoading = false
                    )
                }
            }
        }
    }

    // Converte o código meteorológico da API num ícone e texto legível
    private fun weatherCodeToInfo(code: Int): Pair<String, String> {
        return when (code) {
            0 -> Pair("☀️", "Céu limpo")
            1, 2, 3 -> Pair("⛅", "Parcialmente nublado")
            45, 48 -> Pair("🌫️", "Nevoeiro")
            51, 53, 55 -> Pair("🌦️", "Chuviscos")
            61, 63, 65 -> Pair("🌧️", "Chuva")
            71, 73, 75 -> Pair("❄️", "Neve")
            80, 81, 82 -> Pair("🌧️", "Aguaceiros")
            95 -> Pair("⛈️", "Trovoada")
            else -> Pair("🌤️", "Desconhecido")
        }
    }
}