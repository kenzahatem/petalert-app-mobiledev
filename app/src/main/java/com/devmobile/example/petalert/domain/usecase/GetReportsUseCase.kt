package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.repository.ReportRepository

// invoke  : permet d'utiliser l'pbjet comme une fonction
class GetReportsUseCase(
    private val repository: ReportRepository
) {

    suspend operator fun invoke(): List<Report> {
        return repository.getReports()
    }
}