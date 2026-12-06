package com.ultima.matchcard.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ultima.matchcard.ui.achievements.AchievementsScreen
import com.ultima.matchcard.ui.daily.DailyScreen
import com.ultima.matchcard.ui.difficulty.DifficultyScreen
import com.ultima.matchcard.ui.duel.DuelSetupScreen
import com.ultima.matchcard.ui.game.GameScreen
import com.ultima.matchcard.ui.home.HomeScreen
import com.ultima.matchcard.ui.leaderboard.LeaderboardScreen
import com.ultima.matchcard.ui.levels.LevelSelectScreen
import com.ultima.matchcard.ui.profile.ProfileScreen
import com.ultima.matchcard.ui.settings.SettingsScreen
import com.ultima.matchcard.ui.shop.ShopScreen
import com.ultima.matchcard.ui.splash.SplashScreen
import com.ultima.matchcard.ui.welcome.WelcomeScreen

/**
 * The full navigation map of the game. Every screen from Part 7 of the
 * design has a route here; adding future features means adding entries,
 * never restructuring.
 */
object UltimaDestinations {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val DIFFICULTY = "difficulty"
    const val HOME = "home"
    const val LEVELS = "levels"
    const val GAME = "game/{mode}/{level}?daily={daily}&p1={p1}&p2={p2}"
    const val DUEL_SETUP = "duelSetup"
    const val SHOP = "shop"
    const val DAILY = "daily"
    const val ACHIEVEMENTS = "achievements"
    const val LEADERBOARD = "leaderboard"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"

    fun gameRoute(mode: String, level: Int, daily: Boolean = false, p1: String = "", p2: String = ""): String =
        "game/$mode/$level?daily=$daily&p1=${Uri.encode(p1)}&p2=${Uri.encode(p2)}"
}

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
            HomeScreen(
                onPlay = { navController.navigate(UltimaDestinations.LEVELS) },
                onContinue = { level ->
                    navController.navigate(UltimaDestinations.gameRoute("single", level))
                },
                onDuelSetup = { navController.navigate(UltimaDestinations.DUEL_SETUP) },
                onDaily = { navController.navigate(UltimaDestinations.DAILY) },
                onShop = { navController.navigate(UltimaDestinations.SHOP) },
                onAchievements = { navController.navigate(UltimaDestinations.ACHIEVEMENTS) },
                onLeaderboard = { navController.navigate(UltimaDestinations.LEADERBOARD) },
                onProfile = { navController.navigate(UltimaDestinations.PROFILE) },
                onSettings = { navController.navigate(UltimaDestinations.SETTINGS) }
            )
        }
        composable(UltimaDestinations.LEVELS) {
            LevelSelectScreen(
                onOpenLevel = { level ->
                    navController.navigate(UltimaDestinations.gameRoute("single", level))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = UltimaDestinations.GAME,
            arguments = listOf(
                navArgument("mode") { type = NavType.StringType },
                navArgument("level") { type = NavType.IntType },
                navArgument("daily") { type = NavType.BoolType; defaultValue = false },
                navArgument("p1") { type = NavType.StringType; defaultValue = "" },
                navArgument("p2") { type = NavType.StringType; defaultValue = "" }
            )
        ) {
            GameScreen(
                onExitToHome = {
                    navController.navigate(UltimaDestinations.HOME) {
                        popUpTo(UltimaDestinations.HOME) { inclusive = true }
                    }
                },
                onPlayNextLevel = { level ->
                    navController.navigate(UltimaDestinations.gameRoute("single", level)) {
                        popUpTo(UltimaDestinations.HOME)
                    }
                }
            )
        }
        composable(UltimaDestinations.DUEL_SETUP) {
            DuelSetupScreen(
                onStart = { p1, p2, level ->
                    navController.navigate(UltimaDestinations.gameRoute("duel", level, p1 = p1, p2 = p2))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(UltimaDestinations.SHOP) {
            ShopScreen(onBack = { navController.popBackStack() })
        }
        composable(UltimaDestinations.DAILY) {
            DailyScreen(
                onPlayDaily = { level ->
                    navController.navigate(UltimaDestinations.gameRoute("single", level, daily = true))
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(UltimaDestinations.ACHIEVEMENTS) {
            AchievementsScreen(onBack = { navController.popBackStack() })
        }
        composable(UltimaDestinations.LEADERBOARD) {
            LeaderboardScreen(onBack = { navController.popBackStack() })
        }
        composable(UltimaDestinations.PROFILE) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable(UltimaDestinations.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
