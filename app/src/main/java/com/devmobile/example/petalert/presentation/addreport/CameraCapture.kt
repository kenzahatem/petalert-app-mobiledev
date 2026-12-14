package com.devmobile.example.petalert.presentation.addreport

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.devmobile.example.petalert.sensors.camera.CameraManager


@Composable
fun CameraCapture(
    onPhotoCaptured: (String) -> Unit
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Vérifier si la permission est déjà accordée
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    // Créer le gestionnaire de caméra
    val cameraManager = remember {
        CameraManager(context)
    }

    // Créer la vue de prévisualisation
    val previewView = remember {
        PreviewView(context)
    }

    // Gestion de la demande de permission
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasPermission = granted

            if (!granted) {
                errorMessage = "L'accès à la caméra est nécessaire."
            }
        }

    // Démarrer la caméra lorsque la permission est accordée
    LaunchedEffect(hasPermission) {

        if (hasPermission) {
            cameraManager.startCamera(
                previewView = previewView,
                lifecycleOwner = lifecycleOwner,
                onError = { message ->
                    errorMessage = message
                }
            )
        }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (hasPermission) {

            // Aperçu de la caméra Android dans Compose
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )

            Button(
                onClick = {
                    cameraManager.takePhoto(
                        onPhotoSaved = { uri: Uri ->
                            onPhotoCaptured(uri.toString())
                        },
                        onError = { message ->
                            errorMessage = message
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Prendre la photo")
            }

        } else {

            Button(
                onClick = {
                    permissionLauncher.launch(
                        Manifest.permission.CAMERA
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Autoriser la caméra")
            }
        }

        errorMessage?.let { message ->
            Text(message)
        }
    }
}