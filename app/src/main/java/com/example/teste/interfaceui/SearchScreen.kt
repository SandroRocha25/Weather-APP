package com.example.teste.interfaceui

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teste.viewmodel.SearchViewModel
import com.example.teste.viewmodel.Localidade
import com.example.teste.viewmodel.FavoritesViewModel
import com.example.teste.dao.City
import com.example.teste.preferences.AppPreferences
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = viewModel(),
    onLocationSelected: (Localidade) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var paisFiltro by remember { mutableStateOf("") }

    val uiState by searchViewModel.uiState.collectAsState()
    val prefs = AppPreferences(LocalContext.current)
    val limitFromSettings by prefs.itemsPerOrder.collectAsState(initial = 5)

    LaunchedEffect(limitFromSettings) {
        if (query.isNotBlank()) {
            searchViewModel.searchLocalidade(query, limitFromSettings, paisFiltro)
        }
    }

    // INICIALIZAÇÃO IGUAL À TUA FAVORITESCREEN: Evita incompatibilidades e erros de factory
    val favoritesViewModel: FavoritesViewModel = viewModel()
    val favoritedCities by favoritesViewModel.cities.collectAsState()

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
                onValueChange = { newValue ->
                    query = newValue
                    searchViewModel.searchLocalidade(newValue, limitFromSettings, paisFiltro)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Escreva o nome de qualquer cidade do mundo...") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // PONTO 6: Filtros por país com FilterChip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = paisFiltro == "",
                    onClick = {
                        paisFiltro = ""
                        searchViewModel.searchLocalidade(query, limitFromSettings, paisFiltro)
                    },
                    label = { Text("🌍 Mundo Inteiro") }
                )

                FilterChip(
                    selected = paisFiltro == "Portugal",
                    onClick = {
                        paisFiltro = "Portugal"
                        searchViewModel.searchLocalidade(query, limitFromSettings, paisFiltro)
                    },
                    label = { Text("Portugal") }
                )

                FilterChip(
                    selected = paisFiltro == "Spain",
                    onClick = {
                        paisFiltro = "Spain"
                        searchViewModel.searchLocalidade(query, limitFromSettings, paisFiltro)
                    },
                    label = { Text("Espanha") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.results) { localidade ->

                        // PONTO 7: Compara pelo ID vindo da API para ver se já está na Room
                        val cidadeFavoritaExistente = favoritedCities.find { it.id == localidade.id }
                        val isFavorited = cidadeFavoritaExistente != null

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
                                // PONTO 7: Adiciona ou desfavorita (apaga)
                                IconButton(onClick = {
                                    if (isFavorited) {
                                        favoritesViewModel.deleteCity(cidadeFavoritaExistente!!)
                                    } else {
                                        val novaCidade = City(
                                            id = localidade.id,
                                            name = localidade.nome,
                                            latitude = localidade.latitude,
                                            longitude = localidade.longitude,
                                            country = localidade.paisRegiao
                                        )
                                        favoritesViewModel.insertCity(novaCidade)
                                    }
                                }) {
                                    Icon(
                                        imageVector = if (isFavorited) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorito",
                                        tint = if (isFavorited) MaterialTheme.colorScheme.primary else LocalContentColor.current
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