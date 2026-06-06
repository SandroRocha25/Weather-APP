package com.example.teste.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.api.AirQualityApiService
import com.example.teste.api.AirQualityResponse
import com.example.teste.api.ForecastResponse
import com.example.teste.api.RetrofitInstance
import com.example.teste.dao.CachedAirQuality
import com.example.teste.dao.CachedForecast
import com.example.teste.dao.DataBase
import com.example.teste.preferences.AppPreferences
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val db = DataBase.getDatabase(application)
    private val prefs = AppPreferences(application)
    private val gson = Gson()

    private val _forecast = MutableStateFlow<ForecastResponse?>(null)
    val forecast: StateFlow<ForecastResponse?> = _forecast

    private val _airQuality = MutableStateFlow<AirQualityResponse?>(null)
    val airQuality: StateFlow<AirQualityResponse?> = _airQuality

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadData(lat: Double, lon: Double) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val locationKey = "${lat}_${lon}"
            val ttlHours = prefs.cacheTtlHours.first()
            val cutoff = System.currentTimeMillis() - ttlHours * 3_600_000L

            // --- FORECAST ---
            // withContext(Dispatchers.IO) garante que o Room não corre na main thread
            val cachedForecast = withContext(Dispatchers.IO) {
                db.cachedForecastDao().getByLocation(locationKey)
            }

            if (cachedForecast != null && cachedForecast.timestamp > cutoff) {
                // Cache válida: usa sem ir à rede
                _forecast.value = gson.fromJson(cachedForecast.jsonData, ForecastResponse::class.java)
            } else {
                try {
                    val result = RetrofitInstance.api.getForecast(lat, lon)
                    _forecast.value = result
                    withContext(Dispatchers.IO) {
                        db.cachedForecastDao().insert(
                            CachedForecast(locationKey, gson.toJson(result), System.currentTimeMillis())
                        )
                        db.cachedForecastDao().deleteExpired(cutoff)
                    }
                } catch (e: Exception) {
                    // Sem rede: usa cache expirada como fallback se existir
                    if (cachedForecast != null) {
                        _forecast.value = gson.fromJson(cachedForecast.jsonData, ForecastResponse::class.java)
                    } else {
                        _error.value = "Erro ao carregar previsão: ${e.message}"
                    }
                }
            }

            // --- AIR QUALITY ---
            val cachedAirQuality = withContext(Dispatchers.IO) {
                db.cachedAirQualityDao().getByLocation(locationKey)
            }

            if (cachedAirQuality != null && cachedAirQuality.timestamp > cutoff) {
                _airQuality.value = gson.fromJson(cachedAirQuality.jsonData, AirQualityResponse::class.java)
            } else {
                try {
                    val result = AirQualityApiService.instance.getAirQuality(lat, lon)
                    _airQuality.value = result
                    withContext(Dispatchers.IO) {
                        db.cachedAirQualityDao().insert(
                            CachedAirQuality(locationKey, gson.toJson(result), System.currentTimeMillis())
                        )
                        db.cachedAirQualityDao().deleteExpired(cutoff)
                    }
                } catch (e: Exception) {
                    if (cachedAirQuality != null) {
                        _airQuality.value = gson.fromJson(cachedAirQuality.jsonData, AirQualityResponse::class.java)
                    }
                }
            }

            _isLoading.value = false
        }
    }
}