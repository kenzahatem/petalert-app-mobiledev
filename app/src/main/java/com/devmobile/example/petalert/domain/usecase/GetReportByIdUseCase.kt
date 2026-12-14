package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.repository.ReportRepository

// pour obtenir les ifnos d'une annonce en cliquant dessus a partir de son id
// null si il n'existe pas

class GetReportByIdUseCase(
    private val repository: ReportRepository
) {

    suspend operator fun invoke(id: String): Report? {
        return repository.getReportById(id)
    }
}