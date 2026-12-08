package com.devmobile.example.petalert.domain.models

// classe destinée à transporter les données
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