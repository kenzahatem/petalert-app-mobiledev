package com.devmobile.example.petalert.sensors.camera

import android.content.Context
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.File

class CameraManager(
    private val context: Context
) {

    private var imageCapture: ImageCapture? = null

    fun startCamera(
        previewView: PreviewView,
        lifecycleOwner: LifecycleOwner,
        onError: (String) -> Unit
    ) {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            try {
                val cameraProvider = cameraProviderFuture.get()

                // Configuration de l'aperçu
                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                // Configuration de la prise de photo
                imageCapture = ImageCapture.Builder()
                    .build()

                // Utilisation de la caméra arrière
                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                // Supprimer les anciennes associations
                cameraProvider.unbindAll()

                // Associer la caméra au cycle de vie de l'écran
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )

            } catch (e: Exception) {
                onError(
                    e.message ?: "Impossible de démarrer la caméra"
                )
            }

        }, ContextCompat.getMainExecutor(context))
    }

    fun takePhoto(
        onPhotoSaved: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {

        val capture = imageCapture

        if (capture == null) {
            onError("La caméra n'est pas encore prête")
            return
        }

        // Créer un fichier pour stocker la photo
        val photoFile = File(
            context.cacheDir,
            "petalert_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions =
            ImageCapture.OutputFileOptions.Builder(photoFile)
                .build()

        // Prendre la photo
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults: ImageCapture.OutputFileResults
                ) {
                    onPhotoSaved(Uri.fromFile(photoFile))
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(
                        exception.message ?: "Erreur lors de la prise de photo"
                    )
                }
            }
        )
    }
}