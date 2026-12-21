package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.models.ReportStatus
import com.devmobile.example.petalert.domain.repository.ReportRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetReportsUseCaseTest {

    private lateinit var repository: ReportRepository
    private lateinit var useCase: GetReportsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetReportsUseCase(repository)
    }

    @Test
    fun `invoke should return reports from repository`() = runTest {
        val reports = listOf(
            Report(
                id = "1",
                animalType = "Chat",
                status = ReportStatus.LOST,
                description = "Chat perdu",
                location = "Paris",
                latitude = 48.8566,
                longitude = 2.3522,
                photoUrl = null,
                contact = "test@example.com",
                reportDate = "2026-12-07"
            )
        )

        coEvery { repository.getReports() } returns reports

        val result = useCase()

        assertEquals(reports, result)
        coVerify(exactly = 1) { repository.getReports() }
    }

    @Test
    fun `invoke should return empty list when repository has no reports`() = runTest {
        coEvery { repository.getReports() } returns emptyList()

        val result = useCase()

        assertEquals(emptyList<Report>(), result)
    }
}