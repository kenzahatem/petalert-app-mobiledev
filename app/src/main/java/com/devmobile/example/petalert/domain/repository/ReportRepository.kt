package com.devmobile.example.petalert.domain.repository
import com.devmobile.example.petalert.domain.models.NewReport
import com.devmobile.example.petalert.domain.models.Report


// suspend : pour effecture des appels asynchrones appel réseau sans bloquer le thread principal
// ici c'est la définition limplémentation on la fait  ailleurs
interface ReportRepository {

    suspend fun getReports(): List<Report>

    suspend fun getReportById(id: String): Report?

    suspend fun createReport(newReport: NewReport): Report
}