
package com.devmobile.example.petalert.sensors.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class LocationManager(context: Context) {

    private val appContext = context.applicationContext

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    private val geocoderExecutor = Executors.newSingleThreadExecutor()

    private val handler = Handler(Looper.getMainLooper())

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(
        onLocationReceived: (Double, Double, String?) -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("PETALERT_GPS", "Début récupération GPS")

        try {
            val cancellationToken = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            )
                .addOnSuccessListener { location ->

                    if (location != null) {
                        Log.d("PETALERT_GPS", "Position actuelle trouvée")
                        processLocation(location, onLocationReceived)
                    } else {
                        Log.d(
                            "PETALERT_GPS",
                            "Position actuelle null : tentative lastLocation"
                        )

                        getLastKnownLocation(onLocationReceived, onError)
                    }
                }
                .addOnFailureListener { exception ->

                    Log.e(
                        "PETALERT_GPS",
                        "Erreur getCurrentLocation",
                        exception
                    )

                    getLastKnownLocation(onLocationReceived, onError)
                }

        } catch (e: SecurityException) {
            Log.e("PETALERT_GPS", "Permission refusée", e)
            onError("Permission de localisation non accordée.")
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownLocation(
        onLocationReceived: (Double, Double, String?) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->

                    if (location != null) {
                        Log.d("PETALERT_GPS", "Dernière position trouvée")
                        processLocation(location, onLocationReceived)
                    } else {
                        Log.d(
                            "PETALERT_GPS",
                            "Aucune dernière position : demande active"
                        )

                        requestActiveLocation(onLocationReceived, onError)
                    }
                }
                .addOnFailureListener { exception ->

                    Log.e(
                        "PETALERT_GPS",
                        "Erreur lastLocation",
                        exception
                    )

                    requestActiveLocation(onLocationReceived, onError)
                }

        } catch (e: SecurityException) {
            Log.e("PETALERT_GPS", "Permission refusée", e)
            onError("Permission de localisation non accordée.")
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestActiveLocation(
        onLocationReceived: (Double, Double, String?) -> Unit,
        onError: (String) -> Unit
    ) {
        Log.d("PETALERT_GPS", "Demande active de position")

        val completed = AtomicBoolean(false)

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        )
            .setWaitForAccurateLocation(true)
            .setMaxUpdates(1)
            .build()

        lateinit var locationCallback: LocationCallback

        fun finishWithError() {
            if (completed.compareAndSet(false, true)) {
                fusedLocationClient.removeLocationUpdates(locationCallback)
                Log.e("PETALERT_GPS", "Délai GPS dépassé")
                onError(
                    "Position GPS introuvable. Vérifiez votre localisation et réessayez dehors."
                )
            }
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation

                if (location != null &&
                    completed.compareAndSet(false, true)
                ) {
                    handler.removeCallbacksAndMessages(null)
                    fusedLocationClient.removeLocationUpdates(this)

                    Log.d("PETALERT_GPS", "Nouvelle position obtenue")
                    processLocation(location, onLocationReceived)
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
                .addOnFailureListener { exception ->
                    Log.e(
                        "PETALERT_GPS",
                        "Échec demande active",
                        exception
                    )
                    finishWithError()
                }

            handler.postDelayed(
                { finishWithError() },
                20000L
            )

        } catch (e: SecurityException) {
            Log.e("PETALERT_GPS", "Permission refusée", e)
            onError("Permission de localisation non accordée.")
        }
    }

    private fun processLocation(
        location: Location,
        onLocationReceived: (Double, Double, String?) -> Unit
    ) {
        val latitude = location.latitude
        val longitude = location.longitude

        Log.d(
            "PETALERT_GPS",
            "Coordonnées obtenues : $latitude, $longitude"
        )

        geocoderExecutor.execute {
            val address = try {
                if (Geocoder.isPresent()) {
                    @Suppress("DEPRECATION")
                    Geocoder(
                        appContext,
                        Locale.getDefault()
                    ).getFromLocation(
                        latitude,
                        longitude,
                        1
                    )?.firstOrNull()?.getAddressLine(0)
                } else {
                    null
                }
            } catch (e: Exception) {
                Log.e("PETALERT_GPS", "Erreur Geocoder", e)
                null
            }

            Log.d("PETALERT_GPS", "Adresse obtenue : $address")

            handler.post {
                onLocationReceived(latitude, longitude, address)
            }
        }
    }
}
