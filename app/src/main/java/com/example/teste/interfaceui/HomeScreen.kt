package com.example.teste.interfaceui

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.teste.preferences.AppPreferences
import com.example.teste.viewmodel.WeatherViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    weatherViewModel: WeatherViewModel = viewModel()
) {
    val context = LocalContext.current
    val prefs = AppPreferences(context)
    val uiState by weatherViewModel.uiState.collectAsState()

    // null = ainda não carregou do DataStore — evita flash de C para F
    val temperatureUnit by prefs.temperatureUnit.collectAsState(initial = null)

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Tenta obter GPS e carrega o tempo
    fun tryLoadLocation(unit: String) {
        // Tenta primeiro a última localização conhecida (mais rápido)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    weatherViewModel.loadWeatherForLocation(
                        "A minha localização",
                        location.latitude,
                        location.longitude,
                        unit
                    )
                } else {
                    // Se não tiver última localização, tenta obter uma nova
                    fusedLocationClient.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY, null
                    ).addOnSuccessListener { currentLocation ->
                        if (currentLocation != null) {
                            weatherViewModel.loadWeatherForLocation(
                                "A minha localização",
                                currentLocation.latitude,
                                currentLocation.longitude,
                                unit
                            )
                        }
                    }
                }
            }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            tryLoadLocation(temperatureUnit ?: "C")
        }
    }

    var primeiraVez by remember { mutableStateOf(true) }

    LaunchedEffect(temperatureUnit) {
        val unit = temperatureUnit ?: return@LaunchedEffect
        if (primeiraVez) {
            primeiraVez = false
            // Primeira vez — pede permissão GPS automaticamente
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            // Mudou a unidade — recarrega mantendo cidade atual
            weatherViewModel.reloadWithUnit(unit)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("WeatherApp") },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }
                uiState.error != null -> {
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
                uiState.cidadeNome.isEmpty() -> {
                    // Sem localização ainda
                    Text(text = "📍", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ativa a localização para ver o tempo na tua cidade",
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    Text(text = uiState.cidadeNome, fontSize = 32.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = uiState.icone, fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = uiState.temperatura, fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = uiState.condicao, fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = "GPS")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Usar a minha localização")
            }
        }
    }
}