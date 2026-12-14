package com.devmobile.example.petalert.domain.models

// un report quui vient d'etre crée sans id
data class NewReport(
    val animalType: String,
    val status: ReportStatus,
    val description: String,
    val location: String,
    val latitude: Double?,
    val longitude: Double?,
    val photoUrl: String?,
    val contact: String,
    val reportDate: String
)
