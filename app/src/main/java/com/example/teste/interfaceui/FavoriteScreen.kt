package com.example.teste.interfaceui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.teste.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteScreen(navController: NavHostController) {

    val viewModel: FavoritesViewModel = viewModel()
    val cities by viewModel.cities.collectAsState()

    // Precisamos do contexto para lançar o Intent de partilha
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favoritos") }
            )
        }
    ) { padding ->

        if (cities.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ainda não tens favoritos!\nPesquisa uma cidade e adiciona-a.",
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(cities) { city ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                navController.navigate("detail/${city.latitude}/${city.longitude}/${city.name}")
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = city.country,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Lat: ${city.latitude}, Lon: ${city.longitude}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row {
                                IconButton(onClick = {
                                    val shareText = """
                                        🌤️ Previsão do tempo para ${city.name}, ${city.country}
                                        📍 Coordenadas: ${city.latitude}, ${city.longitude}
                                        
                                        Consulta mais detalhes na app WeatherApp!
                                    """.trimIndent()

                                    // Intent.ACTION_SEND é o mecanismo nativo do Android para partilhar conteúdo com outras apps
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        putExtra(Intent.EXTRA_SUBJECT, "Tempo em ${city.name}")
                                    }

                                    // Abre o menu nativo do Android com todas as apps que conseguem receber texto
                                    context.startActivity(
                                        Intent.createChooser(intent, "Partilhar via")
                                    )
                                }) {
                                    Icon(
                                        Icons.Default.Share,
                                        contentDescription = "Partilhar",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Botão de remover
                                IconButton(onClick = { viewModel.deleteCity(city) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remover favorito",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}