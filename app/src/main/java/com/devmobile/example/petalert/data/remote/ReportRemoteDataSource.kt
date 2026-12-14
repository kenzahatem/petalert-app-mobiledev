package com.devmobile.example.petalert.data.remote

import com.devmobile.example.petalert.data.dto.CreateReportRequest
import com.devmobile.example.petalert.data.dto.ReportDto

// cette classe sert d'intérmediaire entre le repository et l'API, elle centralise les appels réseau
class ReportRemoteDataSource(
    private val api: SupabaseApi,
    private val apiKey: String
) {

    suspend fun getReports(): List<ReportDto> {
        return api.getReports(apiKey = apiKey)
    }

    suspend fun getReportById(id: String): ReportDto? {
        return api.getReportById(
            apiKey = apiKey,
            idFilter = "eq.$id"
        ).firstOrNull()
    }

    suspend fun createReport(
        request: CreateReportRequest
    ): ReportDto {
        return api.createReport(
            apiKey = apiKey,
            request = request
        ).firstOrNull()
            ?: throw IllegalStateException(
                "Supabase n'a retourné aucun signalement créé."
            )
    }
}