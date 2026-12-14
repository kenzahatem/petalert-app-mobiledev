package com.devmobile.example.petalert.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.devmobile.example.petalert.presentation.addreport.AddReportViewModel
import com.devmobile.example.petalert.presentation.details.DetailViewModel
import com.devmobile.example.petalert.presentation.home.HomeViewModel

class PetAlertViewModelFactory(
    private val appContainer: AppContainer
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        val viewModel = when {

            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                appContainer.createHomeViewModel()
            }

            modelClass.isAssignableFrom(DetailViewModel::class.java) -> {
                appContainer.createDetailViewModel()
            }

            modelClass.isAssignableFrom(AddReportViewModel::class.java) -> {
                appContainer.createAddReportViewModel()
            }

            else -> throw IllegalArgumentException(
                "ViewModel inconnu : ${modelClass.name}"
            )
        }

        @Suppress("UNCHECKED_CAST")
        return viewModel as T
    }
}