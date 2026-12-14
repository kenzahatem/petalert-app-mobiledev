
package com.devmobile.example.petalert.presentation.addreport

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.devmobile.example.petalert.sensors.location.LocationManager

@Composable
fun LocationCapture(
    onLocationReceived: (Double, Double, String?) -> Unit,
    onError: (String) -> Unit,
    onLoading: () -> Unit
) {
    val context = LocalContext.current
    val locationManager = remember { LocationManager(context) }

    var isLoading by remember { mutableStateOf(false) }

    fun hasLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    fun requestLocation() {
        isLoading = true
        onLoading()

        locationManager.getCurrentLocation(
            onLocationReceived = { latitude, longitude, address ->
                isLoading = false
                onLocationReceived(latitude, longitude, address)
            },
            onError = { message ->
                isLoading = false
                onError(message)
            }
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                requestLocation()
            } else {
                isLoading = false
                onError("Autorisation de localisation refusée.")
            }
        }

    Button(
        onClick = {
            if (hasLocationPermission()) {
                requestLocation()
            } else {
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Text("Utiliser ma position GPS")
        }
    }
}
