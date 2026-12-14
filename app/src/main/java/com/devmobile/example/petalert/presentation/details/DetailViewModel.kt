package com.devmobile.example.petalert.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devmobile.example.petalert.domain.usecase.GetReportByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// cette page reçoit un identifiant
class DetailViewModel(
    private val getReportByIdUseCase: GetReportByIdUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DetailUiState>(DetailUiState.Loading)

    val uiState: StateFlow<DetailUiState> =
        _uiState.asStateFlow()

    fun loadReport(id: String) {

        viewModelScope.launch {

            _uiState.value = DetailUiState.Loading

            try {

                val report = getReportByIdUseCase(id)

                _uiState.value = if (report != null) {
                    DetailUiState.Success(report)
                } else {
                    DetailUiState.NotFound
                }

            } catch (e: Exception) {

                _uiState.value = DetailUiState.Error(
                    message = e.message ?: "Une erreur est survenue"
                )
            }
        }
    }
}