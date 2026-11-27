package com.keith.myclinic.navigation

sealed class NavRoutes(val route: String) {
    data object Splash : NavRoutes("splash")
    data object Home : NavRoutes("home")
    data object Detail : NavRoutes("detail/{resourceId}") {
        fun createRoute(resourceId: String) = "detail/$resourceId"
    }
    data object ConflictLog : NavRoutes("conflicts")
}
