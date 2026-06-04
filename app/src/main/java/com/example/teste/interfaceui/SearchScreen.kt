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

        }