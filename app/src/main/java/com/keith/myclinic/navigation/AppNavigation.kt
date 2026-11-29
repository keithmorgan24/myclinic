package com.keith.myclinic.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.keith.myclinic.ui.ClinicViewModel
import com.keith.myclinic.ui.screens.AddClinicScreen
import com.keith.myclinic.ui.screens.ClinicSelectionScreen
import com.keith.myclinic.ui.screens.ForgotPasswordScreen
import com.keith.myclinic.ui.screens.HomeScreen
import com.keith.myclinic.ui.screens.LoginScreen
import com.keith.myclinic.ui.screens.RegisterScreen
import com.keith.myclinic.ui.screens.ResourceDetailScreen
import com.keith.myclinic.ui.screens.SplashScreen
import com.keith.myclinic.ui.screens.SuperAdminScreen
import com.keith.myclinic.ui.screens.WelcomeScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: ClinicViewModel
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash.route
    ) {
        // Splash Screen
        composable(NavRoutes.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    val destination = if (viewModel.currentUser.value != null) {
                        NavRoutes.Home.route
                    } else {
                        NavRoutes.ClinicSelection.route
                    }
                    navController.navigate(destination) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 1. Clinic Selection Screen (First step: find your respective clinic)
        composable(NavRoutes.ClinicSelection.route) {
            ClinicSelectionScreen(
                viewModel = viewModel,
                onClinicSelected = { clinic ->
                    // After selecting clinic, proceed to Welcome ("Who are you?")
                    navController.navigate(NavRoutes.Welcome.route)
                },
                onNavigateToAddClinic = {
                    navController.navigate(NavRoutes.AddClinic.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Add New Clinic Screen -> If clinic not listed, user adds it, then automatically taken to Register (New User)
        composable(NavRoutes.AddClinic.route) {
            AddClinicScreen(
                viewModel = viewModel,
                onClinicCreated = { clinic ->
                    navController.navigate(NavRoutes.Register.route) {
                        popUpTo(NavRoutes.ClinicSelection.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 2. Welcome Screen ("Who are you?" - Existing vs New User after clinic selection)
        composable(NavRoutes.Welcome.route) {
            WelcomeScreen(
                onSelectExistingUser = {
                    navController.navigate(NavRoutes.Login.route)
                },
                onSelectNewUser = {
                    navController.navigate(NavRoutes.Register.route)
                }
            )
        }

        // Login Screen
        composable(NavRoutes.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(NavRoutes.Register.route)
                },
                onNavigateToForgotPassword = {
                    navController.navigate(NavRoutes.ForgotPassword.route)
                },
                onPerformLogin = { email, pass, onResult ->
                    viewModel.login(email, pass, onResult)
                }
            )
        }

        // Register Screen
        composable(NavRoutes.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
                onNavigateBackToLogin = {
                    navController.popBackStack()
                },
                onPerformSignUp = { email, pass, fullName, role, onResult ->
                    viewModel.signUp(email, pass, fullName, role, onResult)
                }
            )
        }

        // Forgot Password Screen
        composable(NavRoutes.ForgotPassword.route) {
            ForgotPasswordScreen(
                onNavigateBackToLogin = {
                    navController.popBackStack()
                },
                onSendResetEmail = { email, onResult ->
                    viewModel.recoverPassword(email, onResult)
                }
            )
        }

        // Home Screen with Collapsing Top Bar & Bottom Nav
        composable(NavRoutes.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToDetail = { resourceId ->
                    navController.navigate(NavRoutes.Detail.createRoute(resourceId))
                },
                onNavigateToSuperAdmin = {
                    navController.navigate(NavRoutes.SuperAdmin.route)
                },
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Home.route) { inclusive = true }
                    }
                },
                onExitClinic = {
                    navController.navigate(NavRoutes.ClinicSelection.route) {
                        popUpTo(NavRoutes.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // Super Admin Command Center Screen
        composable(NavRoutes.SuperAdmin.route) {
            SuperAdminScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Detail Screen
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

