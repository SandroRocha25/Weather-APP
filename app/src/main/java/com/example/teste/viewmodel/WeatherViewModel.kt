package com.example.teste.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.api.RetrofitInstance
import com.example.teste.preferences.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeatherUiState(
    val cidadeNome: String = "",
    val icone: String = "🌤️",
    val temperatura: String = "",
    val condicao: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val prefs = AppPreferences(application)

    private var currentLat = 0.0
    private var currentLon = 0.0
    private var currentNome = ""

    fun loadWeatherForLocation(nome: String, lat: Double, lon: Double, temperatureUnit: String = "C") {
        currentLat = lat
        currentLon = lon
        currentNome = nome

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = RetrofitInstance.api.getWeather(lat, lon)
                val weather = response.current_weather
                val (icone, condicao) = weatherCodeToInfo(weather.weathercode)

                val tempFormatada = if (temperatureUnit == "F") {
                    val fahrenheit = (weather.temperature * 9 / 5) + 32
                    "%.1f°F".format(fahrenheit)
                } else {
                    "${weather.temperature}°C"
                }

                // Guarda a última localização para usar na notificação
                prefs.setLastLocation(lat, lon, nome)

                _uiState.update {
                    it.copy(
                        cidadeNome = nome,
                        icone = icone,
                        temperatura = tempFormatada,
                        condicao = condicao,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Erro ao carregar tempo: ${e.message}", isLoading = false)
                }
            }
        }
    }

    fun reloadWithUnit(temperatureUnit: String) {
        if (currentNome.isNotEmpty()) {
            loadWeatherForLocation(currentNome, currentLat, currentLon, temperatureUnit)
        }
    }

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