package com.devmobile.example.petalert.presentation.addreport

import com.devmobile.example.petalert.domain.models.NewReport
import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.models.ReportStatus
import com.devmobile.example.petalert.domain.usecase.CreateReportUseCase
import com.devmobile.example.petalert.domain.usecase.UploadPhotoUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddReportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var createReportUseCase: CreateReportUseCase
    private lateinit var uploadPhotoUseCase: UploadPhotoUseCase
    private lateinit var viewModel: AddReportViewModel

    private val createdReport = Report(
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

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        createReportUseCase = mockk()
        uploadPhotoUseCase = mockk()

        viewModel = AddReportViewModel(
            createReportUseCase,
            uploadPhotoUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun fillForm() {
        viewModel.onAnimalTypeChange("Chat")
        viewModel.onStatusChange(ReportStatus.LOST)
        viewModel.onDescriptionChange("Chat noir perdu")
        viewModel.onLocationChange("Paris")
        viewModel.onContactChange("test@example.com")
    }

    @Test
    fun `initial state should be empty`() {
        assertEquals(AddReportUiState(), viewModel.uiState.value)
    }

    @Test
    fun `animal type should be updated`() {
        viewModel.onAnimalTypeChange("Chat")

        assertEquals("Chat", viewModel.uiState.value.animalType)
    }

    @Test
    fun `status should be updated`() {
        viewModel.onStatusChange(ReportStatus.FOUND)

        assertEquals(ReportStatus.FOUND, viewModel.uiState.value.status)
    }

    @Test
    fun `description should be updated`() {
        viewModel.onDescriptionChange("Chat perdu")

        assertEquals("Chat perdu", viewModel.uiState.value.description)
    }

    @Test
    fun `location should be updated`() {
        viewModel.onLocationChange("Paris")

        assertEquals("Paris", viewModel.uiState.value.location)
    }

    @Test
    fun `contact should be updated`() {
        viewModel.onContactChange("test@example.com")

        assertEquals("test@example.com", viewModel.uiState.value.contact)
    }

    @Test
    fun `photo should be selected`() {
        viewModel.onPhotoSelected("content://photo")

        assertEquals("content://photo", viewModel.uiState.value.photoUri)
    }

    @Test
    fun `blank photo should become null`() {
        viewModel.onPhotoSelected("")

        assertNull(viewModel.uiState.value.photoUri)
    }

    @Test
    fun `location loading should update state`() {
        viewModel.onLocationLoading()

        assertTrue(viewModel.uiState.value.isGettingLocation)
    }

    @Test
    fun `location received should update coordinates and address`() {
        viewModel.onLocationLoading()

        viewModel.onLocationReceived(
            latitude = 48.8566,
            longitude = 2.3522,
            address = "Paris"
        )

        val state = viewModel.uiState.value

        assertEquals(48.8566, state.latitude!!, 0.0001)
        assertEquals(2.3522, state.longitude!!, 0.0001)
        assertEquals("Paris", state.location)
        assertFalse(state.isGettingLocation)
        assertNull(state.errorMessage)
    }

    @Test
    fun `location received without address should keep previous location`() {
        viewModel.onLocationChange("Paris")

        viewModel.onLocationReceived(
            latitude = 48.8566,
            longitude = 2.3522,
            address = null
        )

        assertEquals("Paris", viewModel.uiState.value.location)
    }

    @Test
    fun `location error should update state`() {
        viewModel.onLocationError("Localisation impossible")

        val state = viewModel.uiState.value

        assertFalse(state.isGettingLocation)
        assertEquals("Localisation impossible", state.errorMessage)
    }

    @Test
    fun `empty form should be invalid`() {
        assertFalse(viewModel.isFormValid())
    }

    @Test
    fun `complete form should be valid`() {
        fillForm()

        assertTrue(viewModel.isFormValid())
    }

    @Test
    fun `publish with invalid form should display error`() = runTest(testDispatcher) {
        viewModel.publishReport()

        advanceUntilIdle()

        assertEquals(
            "Veuillez remplir tous les champs obligatoires.",
            viewModel.uiState.value.errorMessage
        )

        assertFalse(viewModel.uiState.value.isSubmitting)

        coVerify(exactly = 0) { createReportUseCase(any()) }
    }

    @Test
    fun `publish without photo should create report`() = runTest(testDispatcher) {
        fillForm()

        coEvery { createReportUseCase(any()) } returns createdReport

        viewModel.publishReport()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.isPublished)
        assertFalse(state.isSubmitting)
        assertNull(state.errorMessage)

        coVerify(exactly = 1) { createReportUseCase(any()) }
        coVerify(exactly = 0) { uploadPhotoUseCase(any()) }
    }

    @Test
    fun `publish with photo should upload photo first`() = runTest(testDispatcher) {
        fillForm()
        viewModel.onPhotoSelected("content://photo")

        coEvery { uploadPhotoUseCase("content://photo") } returns "https://example.com/photo.jpg"
        coEvery { createReportUseCase(any()) } returns createdReport

        viewModel.publishReport()

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isPublished)

        coVerify(exactly = 1) { uploadPhotoUseCase("content://photo") }
        coVerify(exactly = 1) {
            createReportUseCase(
                match { it.photoUrl == "https://example.com/photo.jpg" }
            )
        }
    }

    @Test
    fun `publication error should display error message`() = runTest(testDispatcher) {
        fillForm()

        coEvery { createReportUseCase(any()) } throws RuntimeException("Erreur réseau")

        viewModel.publishReport()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isSubmitting)
        assertFalse(state.isPublished)
        assertEquals(
            "Impossible de publier le signalement. Vérifiez votre connexion Internet.",
            state.errorMessage
        )
    }

    @Test
    fun `reset form should restore initial state`() {
        fillForm()
        viewModel.onPhotoSelected("content://photo")

        viewModel.resetForm()

        assertEquals(AddReportUiState(), viewModel.uiState.value)
    }
}