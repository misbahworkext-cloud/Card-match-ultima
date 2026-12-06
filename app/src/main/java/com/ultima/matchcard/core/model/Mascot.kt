package com.ultima.matchcard.core.model

import androidx.compose.ui.graphics.Color

/**
 * The six mascot characters that hide behind the cards.
 * Each has a name, a bright color and a short personality line,
 * so the game feels like a cast of characters instead of plain symbols.
 */
enum class Mascot(
    val displayName: String,
    val personality: String,
    val color: Color,
    val colorDark: Color
) {
    BOLT(
        displayName = "Bolt",
        personality = "The Sleepy Robot",
        color = Color(0xFF8FB8E8),
        colorDark = Color(0xFF5E88BD)
    ),
    NANA(
        displayName = "Nana",
        personality = "The Dancing Banana",
        color = Color(0xFFFFD54F),
        colorDark = Color(0xFFE0A93C)
    ),
    ZORB(
        displayName = "Zorb",
        personality = "The Curious Alien",
        color = Color(0xFFA5E88F),
        colorDark = Color(0xFF77BD63)
    ),
    PUFF(
        displayName = "Puff",
        personality = "The Happy Cloud",
        color = Color(0xFFE4F2FF),
        colorDark = Color(0xFFAECDF0)
    ),
    WHISKERS(
        displayName = "Whiskers",
        personality = "The Winking Cat",
        color = Color(0xFFFFB25E),
        colorDark = Color(0xFFDD8A38)
    ),
    GLOOP(
        displayName = "Gloop",
        personality = "The Bouncing Slime",
        color = Color(0xFFD89FF5),
        colorDark = Color(0xFFAC6FD1)
    )
}
