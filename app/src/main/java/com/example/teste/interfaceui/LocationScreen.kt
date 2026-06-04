package com.example.teste.interfaceui

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable

// pedido de permissão para aparecer o pop-up
fun LocationScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationCliente = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // pedido de localização

var coordenadas by remember { mutableStateOf<Location?>(null) }}
var hasPermission by remember {
    mutableStateOf (
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    )
}



val launcher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
) { granted -> hasPermission = granted }

// pede a permissao quando o ecra abre
LaunchedEffect(Unit) {
if (!hasPermission) {
    launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
   }
}