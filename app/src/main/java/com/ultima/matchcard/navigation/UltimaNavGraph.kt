package com.ultima.matchcard.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ultima.matchcard.ui.difficulty.DifficultyScreen
import com.ultima.matchcard.ui.home.HomeScreen
import com.ultima.matchcard.ui.splash.SplashScreen
import com.ultima.matchcard.ui.welcome.WelcomeScreen

/**
 * The navigation skeleton: Splash -> Welcome -> Difficulty -> Home.
 * Gameplay, shop, achievements, etc. will be attached here in later
 * stages without restructuring anything.
 */
@Composable
fun UltimaNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = UltimaDestinations.SPLASH) {
        composable(UltimaDestinations.SPLASH) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(UltimaDestinations.WELCOME) {
                        popUpTo(UltimaDestinations.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(UltimaDestinations.WELCOME) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(UltimaDestinations.DIFFICULTY) }
            )
        }
        composable(UltimaDestinations.DIFFICULTY) {
            DifficultyScreen(
                onConfirmed = {
                    navController.navigate(UltimaDestinations.HOME) {
                        popUpTo(UltimaDestinations.WELCOME) { inclusive = true }
                    }
                }
            )
        }
        composable(UltimaDestinations.HOME) {
            HomeScreen()
        }
    }
}
