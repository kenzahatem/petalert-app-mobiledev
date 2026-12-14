package com.devmobile.example.petalert.presentation.navigation

sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object AddReport : Screen("add_report")

    data object Detail : Screen("detail/{reportId}") {

        fun createRoute(reportId: String): String {
            return "detail/$reportId"
        }
    }
}