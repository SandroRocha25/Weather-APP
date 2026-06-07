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
import com.example.teste.notifications.WorkManagerScheduler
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
    val cacheTtlHours by prefs.cacheTtlHours.collectAsState(initial = 1)

    var showTimePicker by remember { mutableStateOf(false) }

    val timePickerState = rememberTimePickerState(
        initialHour = notificationTime.split(":")[0].toIntOrNull() ?: 8,
        initialMinute = notificationTime.split(":")[1].toIntOrNull() ?: 0,
        is24Hour = true
    )

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Escolhe a hora da notificação") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val hour = timePickerState.hour.toString().padStart(2, '0')
                    val minute = timePickerState.minute.toString().padStart(2, '0')
                    scope.launch {
                        prefs.setNotificationTime("$hour:$minute")
                        WorkManagerScheduler.scheduleDaily(context, timePickerState.hour, timePickerState.minute)
                    }
                    showTimePicker = false
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            }
        )
    }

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
                Text("Tema escuro")
                Switch(checked = isDarkTheme, onCheckedChange = {
                    scope.launch { prefs.setDarkTheme(it) }
                })
            }

            HorizontalDivider()

            // Unidade de temperatura
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Temperatura em Cº")
                Switch(checked = temperatureUnit == "C", onCheckedChange = {
                    scope.launch { prefs.setTemperatureUnit(if (it) "C" else "F") }
                })
            }

            HorizontalDivider()

            // Nº de itens por pesquisa
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Itens por pesquisa: $itemsPerOrder")
                Row {
                    Button(onClick = { scope.launch { if (itemsPerOrder > 1) prefs.setItemsPerOrder(itemsPerOrder - 1) } }) { Text("-") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { scope.launch { prefs.setItemsPerOrder(itemsPerOrder + 1) } }) { Text("+") }
                }
            }

            HorizontalDivider()

            // Hora de notificação
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Hora da notificação")
                    Text(notificationTime, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = { showTimePicker = true }) { Text("Alterar") }
            }

            HorizontalDivider()

            // Validade da cache
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Validade da cache")
                    Text(
                        text = if (cacheTtlHours == 1) "1 hora" else "$cacheTtlHours horas",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    Button(onClick = { scope.launch { if (cacheTtlHours > 1) prefs.setCacheTtlHours(cacheTtlHours - 1) } }) { Text("-") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { scope.launch { if (cacheTtlHours < 24) prefs.setCacheTtlHours(cacheTtlHours + 1) } }) { Text("+") }
                }
            }

            HorizontalDivider()

            // Achievements
            Button(
                onClick = { navController.navigate("achievements") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver Achievements")
            }
        }
    }
}