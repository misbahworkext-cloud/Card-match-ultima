package com.ultima.matchcard.navigation

/**
 * Every screen in the game has one route string.
 * Adding a screen later = adding a constant here + one `composable(...)`
 * entry in the graph; no existing screen needs to change.
 */
object UltimaDestinations {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val DIFFICULTY = "difficulty"
    const val HOME = "home"
}
