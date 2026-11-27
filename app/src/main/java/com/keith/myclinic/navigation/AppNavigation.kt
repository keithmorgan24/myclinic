package com.keith.myclinic.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.screens.HomeScreen
import com.keith.myclinic.ui.screens.ResourceDetailScreen
import com.keith.myclinic.ui.screens.SplashScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: ClinicViewModel
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash.route
    ) {
        composable(NavRoutes.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToDetail = { resourceId ->
                    navController.navigate(NavRoutes.Detail.createRoute(resourceId))
                }
            )
        }

        composable(
            route = NavRoutes.Detail.route,
            arguments = listOf(
                navArgument("resourceId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val resourceId = backStackEntry.arguments?.getString("resourceId")
            LaunchedEffect(resourceId) {
                viewModel.selectResource(resourceId)
            }

            ResourceDetailScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
