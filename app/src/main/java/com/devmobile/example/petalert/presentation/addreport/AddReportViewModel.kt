package com.devmobile.example.petalert.presentation.addreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devmobile.example.petalert.domain.models.NewReport
import com.devmobile.example.petalert.domain.models.ReportStatus
import com.devmobile.example.petalert.domain.usecase.CreateReportUseCase
import com.devmobile.example.petalert.domain.usecase.UploadPhotoUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate


class AddReportViewModel(
    private val createReportUseCase: CreateReportUseCase,
    private val uploadPhotoUseCase: UploadPhotoUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(AddReportUiState())

    val uiState: StateFlow<AddReportUiState> =
        _uiState.asStateFlow()

    fun onAnimalTypeChange(animalType: String) {
        updateState { copy(animalType = animalType) }
    }

    fun onStatusChange(status: ReportStatus) {
        updateState { copy(status = status) }
    }

    fun onDescriptionChange(description: String) {
        updateState { copy(description = description) }
    }

    fun onLocationChange(location: String) {
        updateState { copy(location = location) }
    }

    fun onContactChange(contact: String) {
        updateState { copy(contact = contact) }
    }

    fun onPhotoSelected(photoUri: String) {
        updateState {
            copy(photoUri = photoUri.ifBlank { null })
        }
    }

    fun onLocationReceived(
        latitude: Double,
        longitude: Double,
        address: String?
    ) {
        _uiState.value = _uiState.value.copy(
            latitude = latitude,
            longitude = longitude,
            location = address ?: _uiState.value.location,
            isGettingLocation = false,
            errorMessage = null
        )
    }

    fun onLocationLoading() {
        updateState {
            copy(
                isGettingLocation = true,
                errorMessage = null
            )
        }
    }

    fun onLocationError(message: String) {
        updateState {
            copy(
                isGettingLocation = false,
                errorMessage = message
            )
        }
    }

    private inline fun updateState(
        update: AddReportUiState.() -> AddReportUiState
    ) {
        _uiState.value = _uiState.value.update()
    }

    fun isFormValid(): Boolean {
        val state = _uiState.value

        return state.animalType.isNotBlank() &&
                state.description.isNotBlank() &&
                state.location.isNotBlank() &&
                state.contact.isNotBlank()
    }

    fun publishReport() {

        val state = _uiState.value

        if (state.isSubmitting || state.isPublished) return

        if (!isFormValid()) {
            _uiState.value = state.copy(
                errorMessage = "Veuillez remplir tous les champs obligatoires."
            )
            return
        }

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null
            )

            try {

                // 1. Envoyer la photo si elle existe
                val photoUrl = state.photoUri?.let { uri ->
                    uploadPhotoUseCase(uri)
                }

                // 2. Construire le nouveau signalement
                val newReport = NewReport(
                    animalType = state.animalType.trim(),
                    status = state.status,
                    description = state.description.trim(),
                    location = state.location.trim(),
                    latitude = state.latitude,
                    longitude = state.longitude,
                    photoUrl = photoUrl,
                    contact = state.contact.trim(),
                    reportDate = LocalDate.now().toString()
                )

                // 3. Enregistrer le signalement dans PostgreSQL
                createReportUseCase(newReport)

                // 4. Signaler le succès à l'interface
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    isPublished = true
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    errorMessage = "Impossible de publier le signalement. Vérifiez votre connexion Internet."
                )
            }
        }
    }

    fun resetForm() {
        _uiState.value = AddReportUiState()
    }
}