package com.example.teste.interfaceui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.teste.viewmodel.SearchViewModel
import com.example.teste.viewmodel.Localidade



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = viewModel(),
    onLocationSelected: (Localidade) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val uiState by searchViewModel.uiState.collectAsState()

    val limitFromSettings = 5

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

            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                // Resultados em LazyColumn eficiente (Enunciado, pág. 7)
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(uiState.results) { localidade ->
                        Row(modifier = Modifier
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
                                IconButton(onClick = { /* Amanhã: Guardar na Room */ }) {
                                    Icon(Icons.Default.FavoriteBorder, contentDescription = "Favorito")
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