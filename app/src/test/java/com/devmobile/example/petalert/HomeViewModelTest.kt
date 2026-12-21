package com.devmobile.example.petalert.presentation.home

import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.models.ReportStatus
import com.devmobile.example.petalert.domain.repository.ReportRepository
import com.devmobile.example.petalert.domain.usecase.GetReportsUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: ReportRepository
    private lateinit var viewModel: HomeViewModel

    private val reports = listOf(
        Report(
            id = "1",
            animalType = "Chat",
            status = ReportStatus.LOST,
            description = "Chat noir perdu",
            location = "Paris",
            latitude = 48.8566,
            longitude = 2.3522,
            photoUrl = null,
            contact = "test1@example.com",
            reportDate = "2026-12-07"
        ),
        Report(
            id = "2",
            animalType = "Chien",
            status = ReportStatus.FOUND,
            description = "Chien marron trouvé",
            location = "Lyon",
            latitude = 45.7640,
            longitude = 4.8357,
            photoUrl = null,
            contact = "test2@example.com",
            reportDate = "2026-12-08"
        )
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reports received should produce Success state`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))

        advanceUntilIdle()

        assertEquals(
            HomeUiState.Success(reports),
            viewModel.uiState.value
        )
    }

    @Test
    fun `empty response should produce Empty state`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns emptyList()

        viewModel = HomeViewModel(GetReportsUseCase(repository))

        advanceUntilIdle()

        assertEquals(HomeUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun `repository error should produce Error state`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } throws RuntimeException("Erreur réseau")

        viewModel = HomeViewModel(GetReportsUseCase(repository))

        advanceUntilIdle()

        assertEquals(
            HomeUiState.Error(
                "Impossible de charger les signalements. Vérifiez votre connexion Internet puis réessayez."
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun `search should filter reports by animal type`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onSearchChange("chat")

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(listOf(reports[0]), state.reports)
        assertEquals("chat", state.searchQuery)
    }

    @Test
    fun `search should filter reports by location`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onSearchChange("Lyon")

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(listOf(reports[1]), state.reports)
    }

    @Test
    fun `search should be case insensitive`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onSearchChange("CHAT")

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(listOf(reports[0]), state.reports)
    }

    @Test
    fun `search with no match should return empty list`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onSearchChange("Oiseau")

        val state = viewModel.uiState.value as HomeUiState.Success

        assertTrue(state.reports.isEmpty())
    }

    @Test
    fun `LOST filter should display only lost reports`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onFilterChange(ReportFilter.LOST)

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(listOf(reports[0]), state.reports)
        assertEquals(ReportFilter.LOST, state.filter)
    }

    @Test
    fun `FOUND filter should display only found reports`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onFilterChange(ReportFilter.FOUND)

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(listOf(reports[1]), state.reports)
        assertEquals(ReportFilter.FOUND, state.filter)
    }

    @Test
    fun `ALL filter should display all reports`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onFilterChange(ReportFilter.LOST)
        viewModel.onFilterChange(ReportFilter.ALL)

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(reports, state.reports)
        assertEquals(ReportFilter.ALL, state.filter)
    }

    @Test
    fun `search and filter should work together`() = runTest(testDispatcher) {
        coEvery { repository.getReports() } returns reports

        viewModel = HomeViewModel(GetReportsUseCase(repository))
        advanceUntilIdle()

        viewModel.onSearchChange("Paris")
        viewModel.onFilterChange(ReportFilter.LOST)

        val state = viewModel.uiState.value as HomeUiState.Success

        assertEquals(listOf(reports[0]), state.reports)
    }
}