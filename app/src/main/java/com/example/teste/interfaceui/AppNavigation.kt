package com.example.teste.interfaceui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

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
            SearchScreen(
                onLocationSelected = { localidade ->
                    navController.navigate("detail/${localidade.latitude}/${localidade.longitude}/${localidade.nome}")
                }
            )
        }
        composable("favorites") {
            FavoriteScreen(navController = navController)
        }
        composable("achievements") {
            AchievementsScreen(navController = navController)
        }
        composable("detail/{latitude}/{longitude}/{name}") { backStackEntry ->
            val lat = backStackEntry.arguments?.getString("latitude")?.toDoubleOrNull() ?: 0.0
            val lon = backStackEntry.arguments?.getString("longitude")?.toDoubleOrNull() ?: 0.0
            val name = backStackEntry.arguments?.getString("name") ?: ""

            DetailScreen(
                navController = navController,
                cityName = name,
                lat = lat,
                lon = lon
            )
        }
    }
}