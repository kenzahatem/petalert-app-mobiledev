package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.models.NewReport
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

class CreateReportUseCaseTest {

    private lateinit var repository: ReportRepository
    private lateinit var useCase: CreateReportUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = CreateReportUseCase(repository)
    }

    @Test
    fun `invoke should create report through repository`() = runTest {
        val newReport = NewReport(
            animalType = "Chat",
            status = ReportStatus.LOST,
            description = "Chat noir perdu",
            location = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            photoUrl = null,
            contact = "test@example.com",
            reportDate = "2026-12-07"
        )

        val expectedReport = Report(
            id = "1",
            animalType = "Chat",
            status = ReportStatus.LOST,
            description = "Chat noir perdu",
            location = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            photoUrl = null,
            contact = "test@example.com",
            reportDate = "2026-12-07"
        )

        coEvery { repository.createReport(newReport) } returns expectedReport

        val result = useCase(newReport)

        assertEquals(expectedReport, result)
        coVerify(exactly = 1) { repository.createReport(newReport) }
    }

    @Test
    fun `invoke should propagate repository exception`() = runTest {
        val newReport = NewReport(
            animalType = "Chien",
            status = ReportStatus.FOUND,
            description = "Chien trouvé",
            location = "Lyon",
            latitude = null,
            longitude = null,
            photoUrl = null,
            contact = "test@example.com",
            reportDate = "2026-12-07"
        )

        coEvery {
            repository.createReport(newReport)
        } throws RuntimeException("Erreur réseau")

        try {
            useCase(newReport)
            throw AssertionError("Une exception était attendue")
        } catch (e: RuntimeException) {
            assertEquals("Erreur réseau", e.message)
        }
    }
}