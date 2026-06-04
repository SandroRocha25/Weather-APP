package com.example.teste.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.teste.dao.City
import com.example.teste.dao.DataBase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel (application: Application) : AndroidViewModel(application) {
    private val cityDao = DataBase.getDatabase(application).cityDao()

    private val _cities= MutableStateFlow<List<City>>(emptyList())
    val cities: StateFlow<List<City>> = _cities

    init{
        loadCities()
    }

    fun loadCities() {
        viewModelScope.launch {
            _cities.value = cityDao.getAll()
        }
    }

    fun deleteCity(city: City) {
        viewModelScope.launch {
            cityDao.delete(city)
            loadCities()
        }
    }
}