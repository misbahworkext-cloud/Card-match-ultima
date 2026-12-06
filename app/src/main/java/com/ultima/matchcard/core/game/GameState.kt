package com.ultima.matchcard.core.game

import com.ultima.matchcard.core.model.CardContent
import com.ultima.matchcard.core.model.LevelDefinition

/** One card on the board plus its live flip/animation state. */
data class UiCard(
    val id: Int,
    val pairId: Int,
    val content: CardContent,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
    val matchTick: Int = 0,
    val mismatchTick: Int = 0
)

enum class GameStatus { PLAYING, PAUSED, WON, LOST }

data class DuelPlayer(val name: String, val score: Int)

/** Everything the gameplay screen draws, in one immutable snapshot. */
data class GameState(
    val level: LevelDefinition,
    val isDuel: Boolean,
    val cards: List<UiCard>,
    val movesUsed: Int,
    val movesLimit: Int,
    val timeLeft: Int,
    val score: Int,
    val status: GameStatus,
    val players: List<DuelPlayer> = emptyList(),
    val currentPlayer: Int = 0,
    val turnGate: Boolean = false,
    val hintPairId: Int? = null,
    val peekActive: Boolean = false,
    val freezeSecondsLeft: Int = 0,
    val secondChanceUsed: Boolean = false,
    val earnedCoins: Int = 0,
    val earnedStars: Int = 0,
    val timeBonus: Int = 0,
    val powerups: Map<String, Int> = emptyMap()
) {
    val matchedPairs: Int get() = cards.count { it.isMatched } / 2
    val totalPairs: Int get() = level.pairs

    /** Stars the player would earn if they finished right now. */
    val starsSoFar: Int
        get() = when {
            movesUsed <= level.threeStarMaxMoves -> 3
            movesUsed <= level.twoStarMaxMoves -> 2
            else -> 1
        }
}
