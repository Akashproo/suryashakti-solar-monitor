package com.suryasakthi.solar.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object Analytics : Screen("analytics")
    object Suggestions : Screen("suggestions")
    object Savings : Screen("savings")
    object Profile : Screen("profile")
    object ConsumptionTracker : Screen("consumption_tracker")
}
