package com.example.teste

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.teste.ui.theme.TesteTheme
import com.example.teste.interfaceui.AppNavigation
import com.example.teste.preferences.AppPreferences
import com.example.teste.notifications.Notifications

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
            TesteTheme(darkTheme = isDarkTheme, dynamicColor = false) {
                AppNavigation()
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
