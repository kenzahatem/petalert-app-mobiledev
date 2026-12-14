package com.devmobile.example.petalert.presentation.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.devmobile.example.petalert.PetAlertApplication
import com.devmobile.example.petalert.presentation.addreport.AddReportScreen
import com.devmobile.example.petalert.presentation.details.DetailScreen
import com.devmobile.example.petalert.presentation.home.HomeScreen
import com.devmobile.example.petalert.ui.PetAlertViewModelFactory

import androidx.compose.runtime.LaunchedEffect


@Composable
fun PetAlertNavGraph() {

    // 1. Récupérer le contexte de l'application
    val context = LocalContext.current
    val application = context.applicationContext as PetAlertApplication

    // 2. Créer la Factory
    val factory = remember {
        PetAlertViewModelFactory(application.appContainer)
    }

    // 3. Créer le contrôleur de navigation
    val navController = rememberNavController()

    // 4. Définir les écrans
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {

        // ÉCRAN D'ACCUEIL
        composable(Screen.Home.route) {

            val homeViewModel: com.devmobile.example.petalert.presentation.home.HomeViewModel =
                viewModel(factory = factory)

            LaunchedEffect(Unit) {
                val savedStateHandle =
                    navController.currentBackStackEntry?.savedStateHandle

                savedStateHandle
                    ?.getStateFlow("report_published", false)
                    ?.collect { published ->

                        if (published) {
                            homeViewModel.loadReports()

                            savedStateHandle["report_published"] = false
                        }
                    }
            }

            HomeScreen(
                viewModel = homeViewModel,
                onReportClick = { reportId ->
                    navController.navigate(
                        Screen.Detail.createRoute(reportId)
                    )
                },
                onAddReportClick = {
                    navController.navigate(Screen.AddReport.route)
                }
            )
        }

        // ÉCRAN D'AJOUT
        composable(Screen.AddReport.route) {

            val addReportViewModel:
                    com.devmobile.example.petalert.presentation.addreport.AddReportViewModel =
                viewModel(factory = factory)



            AddReportScreen(
                viewModel = addReportViewModel,
                onBack = {
                    if (addReportViewModel.uiState.value.isPublished) {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("report_published", true)
                    }

                    navController.popBackStack()
                }
            )
        }

        // ÉCRAN DE DÉTAILS
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("reportId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val reportId =
                backStackEntry.arguments?.getString("reportId") ?: ""

            val detailViewModel:
                    com.devmobile.example.petalert.presentation.details.DetailViewModel =
                viewModel(factory = factory)

            if (reportId.isNotBlank()) {
                DetailScreen(
                    viewModel = detailViewModel,
                    reportId = reportId,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                Text("Identifiant du signalement invalide.")
            }
        }
    }
}