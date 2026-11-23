package com.example.rescueomar.ui.navigation

sealed class AppRoute(val route: String) {
    data object Splash : AppRoute("splash")
    data object Login : AppRoute("login")
    data object Home : AppRoute("home")
    data object Catalog : AppRoute("catalog")
    data object Favorites : AppRoute("favorites")
    data object Nearby : AppRoute("nearby")
    data object ReportForm : AppRoute("report_form")
    data object MyReports : AppRoute("my_reports")

    data object PetDetail : AppRoute("pet_detail/{petId}") {
        fun createRoute(petId: String) = "pet_detail/$petId"
    }

    data object ReportDetail : AppRoute("report_detail/{reportId}") {
        fun createRoute(reportId: String) = "report_detail/$reportId"
    }
}