package com.evolvarc.touchsomegrass.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Stats : Screen("stats")
    object Settings : Screen("settings")
    object Camera : Screen("camera")
    object Onboarding : Screen("onboarding")
}
