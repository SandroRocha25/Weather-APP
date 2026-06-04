package com.example.teste.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.api.AirQualityApiService
import com.example.teste.api.AirQualityResponse
import com.example.teste.api.ForecastResponse
import com.example.teste.api.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DetailViewModel : ViewModel() {

    private val _forecast = MutableStateFlow<ForecastResponse?>(null)
    val forecast: StateFlow<ForecastResponse?> = _forecast

    private val _airQuality = MutableStateFlow<AirQualityResponse?>(null)
    val airQuality: StateFlow<AirQualityResponse?> = _airQuality

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Chamado pelo DetailScreen com as coordenadas da cidade
    fun loadData(lat: Double, lon: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                // Chama a Forecast API e a Air Quality API em paralelo
                _forecast.value = RetrofitInstance.api.getForecast(lat, lon)
                _airQuality.value = AirQualityApiService.instance.getAirQuality(lat, lon)
            } catch (e: Exception) {
                _error.value = "Erro ao carregar dados: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}