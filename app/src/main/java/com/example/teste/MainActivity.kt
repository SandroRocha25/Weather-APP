package com.example.teste

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.teste.ui.theme.TesteTheme
import com.example.teste.interfaceui.AppNavigation
import com.example.teste.preferences.AppPreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val prefs = AppPreferences(this)

        setContent {
            val isDarkTheme by prefs.isDarkTheme.collectAsState(initial = false)

            TesteTheme(darkTheme = isDarkTheme, dynamicColor = false) {
                AppNavigation()
            }
        }
    }
}