package com.devmobile.example.petalert.data.dto


import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.models.ReportStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// faire la correspondance entre la classe et la base de données
// serialisable inidique queccet objet peut se convertir en json et inversement
// serial name => faire correspondre une propriété kotlin a une propriété postgreSQl
// toDomain => transforme  un ReportDto en Report

@Serializable
data class ReportDto(
    val id: String,

    @SerialName("animal_type")
    val animalType: String,

    val status: String,
    val description: String,
    val location: String,
    val latitude: Double?,
    val longitude: Double?,

    @SerialName("photo_url")
    val photoUrl: String?,

    val contact: String,

    @SerialName("report_date")
    val reportDate: String
) {
    fun toDomain(): Report {
        return Report(
            id = id,
            animalType = animalType,
            status = ReportStatus.valueOf(status),
            description = description,
            location = location,
            latitude = latitude,
            longitude = longitude,
            photoUrl = photoUrl,
            contact = contact,
            reportDate = reportDate
        )
    }
}