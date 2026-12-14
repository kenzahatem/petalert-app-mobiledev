package com.devmobile.example.petalert.presentation.addreport

import com.devmobile.example.petalert.domain.models.ReportStatus

data class AddReportUiState(
    val animalType: String = "",
    val status: ReportStatus = ReportStatus.LOST,
    val description: String = "",
    val location: String = "",
    val contact: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUri: String? = null,
    val isGettingLocation: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isPublished: Boolean = false
)