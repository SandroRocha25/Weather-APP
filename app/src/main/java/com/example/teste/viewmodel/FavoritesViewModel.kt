package com.example.teste.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.dao.City
import com.example.teste.dao.DataBase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val cityDao = DataBase.getDatabase(application).cityDao()

    private val _cities = MutableStateFlow<List<City>>(emptyList())
    val cities: StateFlow<List<City>> = _cities

    init {
        loadCities()
    }

    // Dispatchers.IO significa "corre isto numa thread de background"
    // é obrigatório para operações de base de dados
    fun loadCities() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                _cities.value = cityDao.getAll()
            }
        }
    }

    fun insertCity(city: City) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                cityDao.insertCity(city)
            }
            loadCities() // Atualiza a lista após inserir
        }
    }

    fun deleteCity(city: City) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                cityDao.delete(city)
            }
            loadCities()
        }
    }
}