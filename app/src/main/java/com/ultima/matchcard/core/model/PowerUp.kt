package com.ultima.matchcard.core.model

/**
 * The six shop power-ups (Part 6). Prices live here so tuning them never
 * touches UI code. Power-ups only help the player; they can never cause a
 * wrong match or skip an objective.
 */
enum class PowerUp(
    val displayName: String,
    val description: String,
    val price: Int,
    val iconEmoji: String
) {
    PEEK_POWER(
        "Peek Power",
        "Reveals every card for 3 seconds.",
        80, "👀"
    ),
    PAIR_FINDER(
        "Pair Finder",
        "Highlights one matching pair.",
        60, "🔍"
    ),
    SHUFFLE_POWER(
        "Shuffle Power",
        "Shuffles the positions of unmatched cards.",
        50, "🔀"
    ),
    TIME_FREEZE(
        "Time Freeze",
        "Pauses the countdown for 8 seconds.",
        70, "❄️"
    ),
    EXTRA_MOVES(
        "Extra Moves",
        "Adds 5 moves to the current level.",
        90, "➕"
    ),
    SECOND_CHANCE(
        "Second Chance",
        "One extra opportunity after failing a level.",
        150, "❤️"
    )
}
