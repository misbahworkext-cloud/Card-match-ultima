package com.ultima.matchcard.core.model

/**
 * A clean, UI-facing picture of the player.
 * The database stores its own version of this; mapping between the two
 * keeps Room details out of the screens (MVVM separation).
 */
data class PlayerProfile(
    val id: Int = 1,
    val nickname: String = "Player",
    val coins: Int = STARTING_COINS,
    val difficulty: Difficulty? = null,
    val selectedMascot: Mascot = Mascot.PUFF,
    val createdAtMillis: Long = 0L,
    val powerupsBought: Int = 0,
    val powerupsUsed: Int = 0,
    val duelMatches: Int = 0
) {
    companion object {
        /** Every new player starts with 500 coins (Part 6 of the design). */
        const val STARTING_COINS = 500
    }
}
