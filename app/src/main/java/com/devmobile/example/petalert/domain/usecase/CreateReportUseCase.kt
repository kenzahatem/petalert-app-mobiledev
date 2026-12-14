package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.models.NewReport
import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.repository.ReportRepository


// appelé lorsue lutilisateur va venir valider le formulaire

class CreateReportUseCase(
    private val repository: ReportRepository
) {
    suspend operator fun invoke(newReport: NewReport): Report {
        return repository.createReport(newReport)
    }
}