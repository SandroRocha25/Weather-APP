package com.example.teste.interfaceui

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teste.dao.City
import com.example.teste.dao.DataBase
import com.example.teste.viewmodel.Localidade
import com.example.teste.viewmodel.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.teste.preferences.AppPreferences
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = viewModel(),
    onLocationSelected: (Localidade) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val uiState by searchViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Guardamos os ids das cidades já nos favoritos para mudar o ícone
    var favoritosIds by remember { mutableStateOf(setOf<Int>()) }

    // Carrega os favoritos existentes para saber quais já estão guardados
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val db = DataBase.getDatabase(context)
            val cidades = db.cityDao().getAll()
            favoritosIds = cidades.map { it.id }.toSet()
        }
    }

    // Usa o nº de itens das definições
    val prefs = AppPreferences(LocalContext.current)
    val limitFromSettings by prefs.itemsPerOrder.collectAsState(initial = 5)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Pesquisar Localidade") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            TextField(
                value = query,
                onValueChange = {
                    query = it
                    searchViewModel.searchLocalidade(it, limitFromSettings)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Escreva o nome da cidade...") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                uiState.error != null -> {
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.results) { localidade ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(localidade.nome, style = MaterialTheme.typography.titleMedium)
                                    Text(localidade.paisRegiao, style = MaterialTheme.typography.bodySmall)
                                }
                                Row {
                                    // Botão favorito — muda de ícone consoante já está guardado ou não
                                    IconButton(onClick = {
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                val db = DataBase.getDatabase(context)
                                                val city = City(
                                                    name = localidade.nome,
                                                    country = localidade.paisRegiao,
                                                    latitude = localidade.latitude,
                                                    longitude = localidade.longitude
                                                )
                                                db.cityDao().insert(city)
                                            }
                                            // Recarrega os favoritos para atualizar o ícone
                                            withContext(Dispatchers.IO) {
                                                val db = DataBase.getDatabase(context)
                                                val cidades = db.cityDao().getAll()
                                                favoritosIds = cidades.map { it.id }.toSet()
                                            }
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.FavoriteBorder,
                                            contentDescription = "Adicionar aos favoritos",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Button(onClick = { onLocationSelected(localidade) }) {
                                        Text("Ver")
                                    }
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}