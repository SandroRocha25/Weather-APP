package com.example.teste.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class AppPreferences(private val context: Context) {

    companion object {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit") // "C" ou "F"
        val ITEMS_PER_ORDER = intPreferencesKey("items_per_order")
        val NOTIFICATION_TIME = stringPreferencesKey("notification_time") // ex: "08:00"
        val CACHE_TTL_HOURS = intPreferencesKey("cache_ttl_hours")       // horas de validade da cache
        val LAST_LAT = stringPreferencesKey("last_lat")
        val LAST_LON = stringPreferencesKey("last_lon")
        val LAST_CITY = stringPreferencesKey("last_city")
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data
        .map { it[DARK_THEME] ?: false }

    suspend fun setDarkTheme(value: Boolean) {
        context.dataStore.edit { it[DARK_THEME] = value }
    }

    val temperatureUnit: Flow<String> = context.dataStore.data
        .map { it[TEMPERATURE_UNIT] ?: "C" }

    suspend fun setTemperatureUnit(value: String) {
        context.dataStore.edit { it[TEMPERATURE_UNIT] = value }
    }

    val itemsPerOrder: Flow<Int> = context.dataStore.data
        .map { it[ITEMS_PER_ORDER] ?: 5 }

    suspend fun setItemsPerOrder(value: Int) {
        context.dataStore.edit { it[ITEMS_PER_ORDER] = value }
    }

    val notificationTime: Flow<String> = context.dataStore.data
        .map { it[NOTIFICATION_TIME] ?: "08:00" }

    suspend fun setNotificationTime(value: String) {
        context.dataStore.edit { it[NOTIFICATION_TIME] = value }
    }

    // Cache TTL — default 1 hora
    val cacheTtlHours: Flow<Int> = context.dataStore.data
        .map { it[CACHE_TTL_HOURS] ?: 1 }

    suspend fun setCacheTtlHours(value: Int) {
        context.dataStore.edit { it[CACHE_TTL_HOURS] = value }
    }

    val lastLat: Flow<String> = context.dataStore.data
        .map { it[LAST_LAT] ?: "0.0" }

    val lastLon: Flow<String> = context.dataStore.data
        .map { it[LAST_LON] ?: "0.0" }

    val lastCity: Flow<String> = context.dataStore.data
        .map { it[LAST_CITY] ?: "" }

    suspend fun setLastLocation(lat: Double, lon: Double, city: String) {
        context.dataStore.edit {
            it[LAST_LAT] = lat.toString()
            it[LAST_LON] = lon.toString()
            it[LAST_CITY] = city
        }
    }
}