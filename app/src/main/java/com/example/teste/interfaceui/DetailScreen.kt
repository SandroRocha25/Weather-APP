package com.example.teste.interfaceui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.teste.preferences.AppPreferences
import com.example.teste.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navController: NavController,
    cityName: String,
    lat: Double,
    lon: Double,
    detailViewModel: DetailViewModel = viewModel()
) {
    // Carrega os dados quando o ecrã aparece
    LaunchedEffect(lat, lon) {
        detailViewModel.loadData(lat, lon)
    }

    val prefs = AppPreferences(LocalContext.current)
    val temperatureUnit by prefs.temperatureUnit.collectAsState(initial = "C")

    val forecast by detailViewModel.forecast.collectAsState()
    val airQuality by detailViewModel.airQuality.collectAsState()
    val isLoading by detailViewModel.isLoading.collectAsState()
    val error by detailViewModel.error.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cityName) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                error != null -> {
                    Text(
                        text = error ?: "Erro desconhecido",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }

                forecast != null -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // --- Secção: Previsão Horária ---
                        item {
                            Text(
                                text = "Previsão Horária",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val hourly = forecast!!.hourly
                                items(minOf(24, hourly.time.size)) { i ->
                                    HourlyCard(
                                        time = hourly.time[i].takeLast(5),
                                        temp = hourly.temperature_2m[i],
                                        precip = hourly.precipitation[i],
                                        wind = hourly.windspeed_10m[i],
                                        temperatureUnit = temperatureUnit
                                    )
                                }
                            }
                        }

                        // --- Secção: Previsão Diária ---
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Previsão Diária",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val daily = forecast!!.daily
                        itemsIndexed(daily.time) { i, day ->
                            DailyCard(
                                date = day,
                                tempMax = daily.temperature_2m_max[i],
                                tempMin = daily.temperature_2m_min[i],
                                precip = daily.precipitation_sum[i],
                                wind = daily.windspeed_10m_max[i],
                                temperatureUnit = temperatureUnit
                            )
                        }

                        // --- Secção: Qualidade do Ar ---
                        if (airQuality != null) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Qualidade do Ar (agora)",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            item {
                                val aq = airQuality!!.hourly
                                AirQualityCard(
                                    pm10 = aq.pm10.firstOrNull(),
                                    pm25 = aq.pm2_5.firstOrNull(),
                                    aqi = aq.european_aqi.firstOrNull()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Card horário ---
@Composable
fun HourlyCard(time: String, temp: Double, precip: Double, wind: Double, temperatureUnit: String = "C") {
    val tempFormatada = if (temperatureUnit == "F") {
        "%.1f°F".format((temp * 9 / 5) + 32)
    } else {
        "${temp}°C"
    }
    Card(modifier = Modifier.width(90.dp)) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = time, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = "🌡️ $tempFormatada", fontSize = 11.sp)
            Text(text = "🌧️ ${precip}mm", fontSize = 11.sp)
            Text(text = "💨 ${wind}km/h", fontSize = 11.sp)
        }
    }
}

// --- Card diário ---
@Composable
fun DailyCard(date: String, tempMax: Double, tempMin: Double, precip: Double, wind: Double, temperatureUnit: String = "C") {
    val maxFormatada = if (temperatureUnit == "F") {
        "%.1f°F".format((tempMax * 9 / 5) + 32)
    } else {
        "${tempMax}°C"
    }
    val minFormatada = if (temperatureUnit == "F") {
        "%.1f°F".format((tempMin * 9 / 5) + 32)
    } else {
        "${tempMin}°C"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = date, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Max $maxFormatada Min $minFormatada", fontSize = 12.sp)
                Text(text = "🌧️ ${precip}mm", fontSize = 12.sp)
                Text(text = "💨 ${wind}km/h", fontSize = 12.sp)
            }
        }
    }
}

// --- Card qualidade do ar ---
@Composable
fun AirQualityCard(pm10: Double?, pm25: Double?, aqi: Int?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "AQI Europeu: ${aqi ?: "N/D"}", fontWeight = FontWeight.Bold)
            Text(text = "PM10: ${pm10?.let { "%.1f µg/m³".format(it) } ?: "N/D"}")
            Text(text = "PM2.5: ${pm25?.let { "%.1f µg/m³".format(it) } ?: "N/D"}")
        }
    }
}
//