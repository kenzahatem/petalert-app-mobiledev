package com.devmobile.example.petalert.domain.models

// classe destinée à transporter les données
// lutilisateur pourra ne pas mettre la localisation ni la photo
data class Report(
    val id: String,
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

enum class ReportStatus {
    LOST,
    FOUND
}