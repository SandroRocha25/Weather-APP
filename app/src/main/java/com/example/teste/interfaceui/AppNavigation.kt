package com.example.teste.interfaceui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.material3.Text

@Composable
fun AppNavigation(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = "home"

    ) {
        composable("home") {
            HomeScreen(navController = navController)
        }
        composable("settings") {
            SettingsScreen(navController = navController)
        }
        composable("search") {
            SearchScreen(navController = navController)
        }
        composable("favorites") {
            FavoriteScreen(navController = navController)
        }
        composable("detail/{latitude}/{longitude}/{name}") { backStackEntry ->
            val latitude = backStackEntry.arguments?.getString("latitude") ?: "0.0"
            val longitude = backStackEntry.arguments?.getString("longitude") ?: "0.0"
            val name = backStackEntry.arguments?.getString("name") ?: ""
            Text("Detalhe de $name")
        }
    }
}