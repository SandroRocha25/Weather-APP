package com.example.teste

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.teste.notifications.Notifications
import com.example.teste.ui.theme.TesteTheme
import com.example.teste.interfaceui.AppNavigation
import com.example.teste.preferences.AppPreferences


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = AppPreferences(this)
            val isDarkTheme by prefs.isDarkTheme.collectAsState(initial = false)

            TesteTheme(darkTheme = isDarkTheme) {
                AppNavigation()
            }
        }
    }
}
