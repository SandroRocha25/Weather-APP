package com.example.teste.interfaceui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.teste.preferences.AppPreferences
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val prefs = AppPreferences(context)
    val scope = rememberCoroutineScope()

    val isDarkTheme by prefs.isDarkTheme.collectAsState(initial = false)
    val temperatureUnit by prefs.temperatureUnit.collectAsState(initial = "C")
    val itemsPerOrder by prefs.itemsPerOrder.collectAsState(initial = 5)
    val notificationTime by prefs.notificationTime.collectAsState(initial = "08:00")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Definições") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Tema escuro
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Tema escuro")
                Switch(
                    checked = isDarkTheme,
                    onCheckedChange = {
                        scope.launch { prefs.setDarkTheme(it) }
                    }
                )
            }

            HorizontalDivider()

            // Unidade de temperatura
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Temperatura em Cª")
                Switch(
                    checked = temperatureUnit == "C",
                    onCheckedChange = {
                        scope.launch {
                            prefs.setTemperatureUnit(if (it) "C" else "F")
                        }
                    }
                )
            }

            HorizontalDivider()

            // Nº de itens por pedido
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Items por pesquisa: $itemsPerOrder")
                Row {
                    Button(onClick = {
                        scope.launch {
                            if (itemsPerOrder > 1) prefs.setItemsPerOrder(itemsPerOrder - 1)
                        }
                    }) { Text("-") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        scope.launch { prefs.setItemsPerOrder(itemsPerOrder + 1) }
                    }) { Text("+") }
                }
            }

            HorizontalDivider()

            // Hora de notificação
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Hora de notificação: $notificationTime ")
                Text(text = notificationTime)
            }
        }
    }
}