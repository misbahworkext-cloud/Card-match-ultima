package com.ultima.matchcard.core.model

/**
 * The three difficulty options shown on first launch (Part 4 of the game design).
 *
 * `startLevel` controls where a new player begins:
 *  - Easy   -> Level 1
 *  - Normal -> Level 5
 *  - Hard   -> Level 10
 *
 * Levels before the chosen start point will remain available later as
 * practice levels that give no duplicate rewards (implemented in Stage 2).
 */
enum class Difficulty(
    val displayName: String,
    val startLevel: Int,
    val shortDescription: String,
    val detailPoints: List<String>
) {
    EASY(
        displayName = "Easy",
        startLevel = 1,
        shortDescription = "Gentle start for relaxed play",
        detailPoints = listOf(
            "Starts at Level 1",
            "Smaller card grids",
            "More time and moves",
            "Simpler challenges"
        )
    ),
    NORMAL(
        displayName = "Normal",
        startLevel = 5,
        shortDescription = "The balanced way to play",
        detailPoints = listOf(
            "Starts at Level 5",
            "Medium card grids",
            "Balanced time and moves",
            "A taste of every mechanic"
        )
    ),
    HARD(
        displayName = "Hard",
        startLevel = 10,
        shortDescription = "For true memory masters",
        detailPoints = listOf(
            "Starts at Level 10",
            "Larger card grids",
            "Tighter time and move limits",
            "Complex matching rules"
        )
    );

    companion object {
        /** Safely converts a stored name (like "HARD") back to the enum. */
        fun fromName(name: String?): Difficulty? = entries.firstOrNull { it.name == name }
    }
}
