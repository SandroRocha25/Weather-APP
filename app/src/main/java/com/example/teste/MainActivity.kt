package com.example.teste

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.teste.ui.theme.TesteTheme
import com.example.teste.interfaceui.AppNavigation
import com.example.teste.preferences.AppPreferences
import com.example.teste.notifications.Notifications
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*

class MainActivity : ComponentActivity() {

    // pedido de permissão para aparecer o pop-up
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {

            enviarNotificacaoTeste()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val prefs = AppPreferences(this)
        checkNotificationPermission()

        setContent {
            val isDarkTheme by prefs.isDarkTheme.collectAsState(initial = false)
            val navController = rememberNavController()

            // Seleciona o icone a ir trocando de pagina
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            TesteTheme(darkTheme = isDarkTheme, dynamicColor = false) {
                NavigationSuiteScaffold(
                    navigationSuiteItems = {
                        // HOME
                        item(
                            selected = currentRoute == "home",
                            onClick = { navController.navigate("home") { launchSingleTop = true } },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") }
                        )
                        // PESQUISA
                        item(
                            selected = currentRoute == "search",
                            onClick = { navController.navigate("search") { launchSingleTop = true } },
                            icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                            label = { Text("Pesquisar") }
                        )
                        // FAVORITOS
                        item(
                            selected = currentRoute == "favorites",
                            onClick = { navController.navigate("favorites") { launchSingleTop = true } },
                            icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                            label = { Text("Favoritos") }
                        )
                    }
                ) {
                    AppNavigation(navController = navController)
                }
            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                enviarNotificacaoTeste()
            }
        } else {
            enviarNotificacaoTeste()
        }
    }

    private fun enviarNotificacaoTeste() {
        val notifications = Notifications(this)
        notifications.createNotificationChannel()
        notifications.showNotification("Tempo em Porto", "18°C, céu limpo")
    }
}