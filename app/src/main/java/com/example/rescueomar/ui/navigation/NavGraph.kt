package com.example.rescueomar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.rescueomar.RescueApplication
import com.example.rescueomar.ui.screens.catalog.CatalogScreen
import com.example.rescueomar.ui.screens.catalog.CatalogViewModel
import com.example.rescueomar.ui.screens.detail.PetDetailScreen
import com.example.rescueomar.ui.screens.detail.PetDetailViewModel
import com.example.rescueomar.ui.screens.favorites.FavoritesScreen
import com.example.rescueomar.ui.screens.favorites.FavoritesViewModel
import com.example.rescueomar.ui.screens.home.HomeScreen
import com.example.rescueomar.ui.screens.home.HomeViewModel
import com.example.rescueomar.ui.screens.login.LoginScreen
import com.example.rescueomar.ui.screens.login.LoginViewModel
import com.example.rescueomar.ui.screens.nearby.NearbyPetsScreen
import com.example.rescueomar.ui.screens.nearby.NearbyPetsViewModel
import com.example.rescueomar.ui.screens.report.ReportFormScreen
import com.example.rescueomar.ui.screens.report.ReportViewModel
import com.example.rescueomar.ui.screens.reports.MyReportsScreen
import com.example.rescueomar.ui.screens.reports.ReportDetailScreen
import com.example.rescueomar.ui.screens.reports.ReportsViewModel
import com.example.rescueomar.ui.screens.splash.SplashScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    app: RescueApplication,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash.route,
        modifier = modifier
    ) {
        composable(AppRoute.Splash.route) {
            SplashScreen(
                onFinished = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(AppRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Login.route) {
            val vm: LoginViewModel = viewModel(
                factory = LoginViewModel.Factory(app.sessionRepository)
            )
            LoginScreen(
                viewModel = vm,
                onLoginSuccess = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Home.route) {
            val vm: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(app.sessionRepository, app.petRepository)
            )
            HomeScreen(
                viewModel = vm,
                onNavigateToCatalog = { navController.navigate(AppRoute.Catalog.route) },
                onNavigateToFavorites = { navController.navigate(AppRoute.Favorites.route) },
                onNavigateToNearby = { navController.navigate(AppRoute.Nearby.route) },
                onNavigateToReportForm = { navController.navigate(AppRoute.ReportForm.route) },
                onNavigateToMyReports = { navController.navigate(AppRoute.MyReports.route) },
                onLogout = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onPetClick = { petId ->
                    navController.navigate(AppRoute.PetDetail.createRoute(petId))
                }
            )
        }

        composable(AppRoute.Catalog.route) {
            val vm: CatalogViewModel = viewModel(
                factory = CatalogViewModel.Factory(app.petRepository)
            )
            CatalogScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onPetClick = { petId ->
                    navController.navigate(AppRoute.PetDetail.createRoute(petId))
                }
            )
        }

        composable(
            route = AppRoute.PetDetail.route,
            arguments = listOf(navArgument("petId") { type = NavType.StringType })
        ) { backStackEntry ->
            val petId = backStackEntry.arguments?.getString("petId").orEmpty()
            val vm: PetDetailViewModel = viewModel(
                factory = PetDetailViewModel.Factory(petId, app.petRepository)
            )
            PetDetailScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.Favorites.route) {
            val vm: FavoritesViewModel = viewModel(
                factory = FavoritesViewModel.Factory(app.petRepository)
            )
            FavoritesScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onPetClick = { petId ->
                    navController.navigate(AppRoute.PetDetail.createRoute(petId))
                }
            )
        }

        composable(AppRoute.Nearby.route) {
            val vm: NearbyPetsViewModel = viewModel(
                factory = NearbyPetsViewModel.Factory(app.locationTracker, app.petRepository)
            )
            NearbyPetsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onPetDetailClick = { petId ->
                    navController.navigate(AppRoute.PetDetail.createRoute(petId))
                }
            )
        }

        composable(AppRoute.ReportForm.route) {
            val vm: ReportViewModel = viewModel(
                factory = ReportViewModel.Factory(
                    app.reportRepository,
                    app.sessionRepository,
                    app.locationTracker,
                    app.imageStorageManager
                )
            )
            ReportFormScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onReportSaved = {
                    navController.navigate(AppRoute.MyReports.route) {
                        popUpTo(AppRoute.ReportForm.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.MyReports.route) {
            val vm: ReportsViewModel = viewModel(
                factory = ReportsViewModel.Factory(app.reportRepository, app.sessionRepository)
            )
            MyReportsScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onReportClick = { reportId ->
                    navController.navigate(AppRoute.ReportDetail.createRoute(reportId))
                },
                onCreateNewReport = { navController.navigate(AppRoute.ReportForm.route) }
            )
        }

        composable(
            route = AppRoute.ReportDetail.route,
            arguments = listOf(navArgument("reportId") { type = NavType.StringType })
        ) { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId").orEmpty()
            val vm: ReportsViewModel = viewModel(
                factory = ReportsViewModel.Factory(app.reportRepository, app.sessionRepository)
            )
            ReportDetailScreen(
                reportId = reportId,
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}