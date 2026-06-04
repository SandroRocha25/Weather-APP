package com.example.teste.interfaceui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.teste.viewmodel.WeatherViewModel
import androidx.compose.material.icons.Icons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    weatherViewModel: WeatherViewModel = viewModel() // injeta o viewmodel
) {
    // sempre q os dados da api mudaram o ecra vai "reagir"
    val uiState by weatherViewModel.uiState.collectAsState()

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
            Text(text = uiState.cidadeNome, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = uiState.icone, fontSize = 64.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = uiState.temperatura, fontSize = 48.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = uiState.condicao, fontSize = 20.sp)
        }
    }
}
