package com.devmobile.example.petalert.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// id sera généré automtiquement par postgreSQl

@Serializable
data class CreateReportRequest(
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
)