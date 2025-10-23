package com.evolvarc.touchsomegrass.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.evolvarc.touchsomegrass.ui.screens.camera.CameraScreen
import com.evolvarc.touchsomegrass.ui.screens.home.HomeScreen
import com.evolvarc.touchsomegrass.ui.screens.onboarding.OnboardingScreen
import com.evolvarc.touchsomegrass.ui.screens.settings.SettingsScreen
import com.evolvarc.touchsomegrass.ui.screens.stats.StatsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }
        
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        
        composable(Screen.Stats.route) {
            StatsScreen(navController = navController)
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        
        composable(Screen.Camera.route) {
            CameraScreen(navController = navController)
        }
    }
}
