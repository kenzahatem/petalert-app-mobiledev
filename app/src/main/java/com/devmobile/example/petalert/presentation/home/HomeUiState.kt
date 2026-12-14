package com.devmobile.example.petalert.presentation.home

import com.devmobile.example.petalert.domain.models.Report

// une sealed interface permet de définir un ensemble limité d'états possibles
// elle epu etre que dans 1 de ces 4 états
// success et error c des classes puisue elle doivent transporter des données
enum class ReportFilter {
    ALL,
    LOST,
    FOUND
}

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Success(
        val reports: List<Report>,
        val searchQuery: String = "",
        val filter: ReportFilter = ReportFilter.ALL
    ) : HomeUiState

    data object Empty : HomeUiState

    data class Error(
        val message: String
    ) : HomeUiState
}