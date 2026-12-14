package com.devmobile.example.petalert.presentation.details

import com.devmobile.example.petalert.domain.models.Report

sealed interface DetailUiState {

    data object Loading : DetailUiState

    data class Success(
        val report: Report
    ) : DetailUiState

    data object NotFound : DetailUiState

    data class Error(
        val message: String
    ) : DetailUiState
}