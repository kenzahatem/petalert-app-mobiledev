package com.devmobile.example.petalert.domain.usecase

import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.models.ReportStatus
import com.devmobile.example.petalert.domain.repository.ReportRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetReportByIdUseCaseTest {

    private lateinit var repository: ReportRepository
    private lateinit var useCase: GetReportByIdUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetReportByIdUseCase(repository)
    }

    @Test
    fun `invoke should return report when id exists`() = runTest {
        val report = Report(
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

        coEvery { repository.getReportById("1") } returns report

        val result = useCase("1")

        assertEquals(report, result)
        coVerify(exactly = 1) { repository.getReportById("1") }
    }

    @Test
    fun `invoke should return null when report does not exist`() = runTest {
        coEvery { repository.getReportById("999") } returns null

        val result = useCase("999")

        assertNull(result)
    }
}