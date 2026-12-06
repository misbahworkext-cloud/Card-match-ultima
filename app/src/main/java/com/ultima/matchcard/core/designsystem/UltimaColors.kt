package com.ultima.matchcard.core.designsystem

import androidx.compose.ui.graphics.Color

/**
 * The game's brand palette (Part 2 of the design: vibrant, cartoon,
 * polished-commercial feel). Names describe their role, not their look,
 * so we can retune colors later without touching screens.
 */
object UltimaColors {
    val PurplePrimary = Color(0xFF7C4DFF)
    val PurpleDeep = Color(0xFF5433B8)
    val PinkAccent = Color(0xFFFF5FA2)
    val Amber = Color(0xFFFFC94D)
    val Mint = Color(0xFF4DD9A8)
    val Sky = Color(0xFF4DB8FF)
    val BackgroundDark = Color(0xFF14103A)
    val SurfaceDark = Color(0xFF1F1849)
    val SurfaceRaised = Color(0xFF2A2158)
    val TextOnDark = Color(0xFFF3EFFF)
    val TextMuted = Color(0xFFB9AEE6)
    val Error = Color(0xFFFF6B6B)
    val Success = Color(0xFF57E389)

    /** Bright background gradient used behind every screen. */
    val BackgroundGradient = listOf(
        Color(0xFF1B1035),
        Color(0xFF2B1A5E),
        Color(0xFF14103A)
    )

    /** Primary button gradient. */
    val ButtonGradient = listOf(PurplePrimary, Color(0xFF9C6BFF))

    /** Coin gold gradient. */
    val CoinGradient = listOf(Color(0xFFFFD54F), Color(0xFFFFA726))
}
