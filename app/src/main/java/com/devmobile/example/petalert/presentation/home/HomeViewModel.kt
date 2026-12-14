package com.devmobile.example.petalert.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devmobile.example.petalert.domain.models.Report
import com.devmobile.example.petalert.domain.models.ReportStatus
import com.devmobile.example.petalert.domain.usecase.GetReportsUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class HomeViewModel(
    private val getReportsUseCase: GetReportsUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<HomeUiState>(HomeUiState.Loading)

    val uiState: StateFlow<HomeUiState> =
        _uiState.asStateFlow()

    private var allReports: List<Report> = emptyList()

    init {
        loadReports()
    }

    fun loadReports() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            try {
                allReports = getReportsUseCase()

                if (allReports.isEmpty()) {
                    _uiState.value = HomeUiState.Empty
                } else {
                    updateDisplayedReports()
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    "Impossible de charger les signalements. Vérifiez votre connexion Internet puis réessayez."
                )
            }
        }
    }

    fun onSearchChange(query: String) {
        val current = _uiState.value as? HomeUiState.Success
            ?: return

        _uiState.value = current.copy(searchQuery = query)
        updateDisplayedReports()
    }

    fun onFilterChange(filter: ReportFilter) {
        val current = _uiState.value as? HomeUiState.Success
            ?: return

        _uiState.value = current.copy(filter = filter)
        updateDisplayedReports()
    }

    private fun updateDisplayedReports() {
        val current = _uiState.value as? HomeUiState.Success
            ?: HomeUiState.Success(allReports)

        val filtered = allReports.filter { report ->

            val matchesSearch =
                report.animalType.contains(
                    current.searchQuery,
                    ignoreCase = true
                ) ||
                        report.location.contains(
                            current.searchQuery,
                            ignoreCase = true
                        ) ||
                        report.description.contains(
                            current.searchQuery,
                            ignoreCase = true
                        )

            val matchesFilter = when (current.filter) {
                ReportFilter.ALL -> true
                ReportFilter.LOST -> report.status == ReportStatus.LOST
                ReportFilter.FOUND -> report.status == ReportStatus.FOUND
            }

            matchesSearch && matchesFilter
        }

        _uiState.value = current.copy(reports = filtered)
    }
}