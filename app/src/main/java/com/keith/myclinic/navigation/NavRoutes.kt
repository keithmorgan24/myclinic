package com.keith.myclinic.navigation

sealed class NavRoutes(val route: String) {
    data object Splash : NavRoutes("splash")
    data object Welcome : NavRoutes("welcome")
    data object ClinicSelection : NavRoutes("clinic_selection")
    data object AddClinic : NavRoutes("add_clinic")
    data object Login : NavRoutes("login")
    data object Register : NavRoutes("register")
    data object ForgotPassword : NavRoutes("forgot_password")
    data object SuperAdmin : NavRoutes("super_admin")
    data object Home : NavRoutes("home")
    data object Detail : NavRoutes("detail/{resourceId}") {
        fun createRoute(resourceId: String) = "detail/$resourceId"
    }
    data object ConflictLog : NavRoutes("conflicts")
}


