package com.devmobile.example.petalert.data.repository

import com.devmobile.example.petalert.data.dto.CreateReportRequest
import com.devmobile.example.petalert.data.remote.ReportRemoteDataSource
import com.devmobile.example.petalert.domain.models.NewReport
import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.repository.ReportRepository

// relier la couche domain et la couche data

class ReportRepositoryImpl(
    private val remoteDataSource: ReportRemoteDataSource
) : ReportRepository {

    override suspend fun getReports(): List<Report> {
        return remoteDataSource.getReports().map { it.toDomain() }
    }

    override suspend fun getReportById(id: String): Report? {
        return remoteDataSource.getReportById(id)?.toDomain()
    }

    override suspend fun createReport(report: NewReport): Report{

        val request = CreateReportRequest(
            animalType = report.animalType,
            status = report.status.name, // on transforme l'enum en texte pour l'evoyer a la bdd
            description = report.description,
            location = report.location,
            latitude = report.latitude,
            longitude = report.longitude,
            photoUrl = report.photoUrl,
            contact = report.contact,
            reportDate = report.reportDate
        )

        return remoteDataSource.createReport(request).toDomain()
        // elle récupère une liste de ReportDto et elle transforme chaque element en Report(le modèle métier)
    }
}
