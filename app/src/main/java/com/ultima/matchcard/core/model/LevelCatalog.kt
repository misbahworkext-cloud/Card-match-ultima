package com.ultima.matchcard.core.model

/**
 * One level of the game. All 100 levels are produced from the
 * [LevelCatalog] rules below - never hand-written screens - so new levels
 * can be added by editing data only (Part 5).
 */
data class LevelDefinition(
    val number: Int,
    val tierName: String,
    val mechanic: Mechanic,
    val pairs: Int,
    val cols: Int,
    val rows: Int,
    val timeLimitSec: Int,
    val moveLimit: Int,
    val coinReward: Int,
    val threeStarMaxMoves: Int,
    val twoStarMaxMoves: Int
)

/**
 * The level-definition system. Every level is a pure function of its number,
 * so decks are reproducible and save/restore can rebuild the exact layout.
 */
object LevelCatalog {

    const val TOTAL_LEVELS = 100

    val all: List<LevelDefinition> = (1..TOTAL_LEVELS).map { level(it) }

    fun level(number: Int): LevelDefinition {
        val n = number.coerceIn(1, TOTAL_LEVELS)
        val mechanic = mechanicFor(n)
        val pairs = pairsFor(n, mechanic)
        val (cols, rows) = gridFor(pairs)
        val tierIndex = tierIndexFor(n)
        return LevelDefinition(
            number = n,
            tierName = tierNameFor(n),
            mechanic = mechanic,
            pairs = pairs,
            cols = cols,
            rows = rows,
            timeLimitSec = pairs * secondsPerPair(mechanic) + 8,
            moveLimit = pairs * 3 + 2,
            coinReward = 15 + tierIndex * 10 + pairs * 3,
            threeStarMaxMoves = pairs + pairs / 4 + 1,
            twoStarMaxMoves = pairs * 2 + 1
        )
    }

    /** A reproducible "special level" for a given calendar day (Part 9). */
    fun dailyLevelFor(dateCode: Int): LevelDefinition = level(15 + (dateCode % 70))

    private fun tierNameFor(n: Int) = when {
        n <= 10 -> "Beginner"
        n <= 25 -> "Basic"
        n <= 50 -> "Intermediate"
        n <= 75 -> "Advanced"
        else -> "Expert"
    }

    private fun tierIndexFor(n: Int) = when {
        n <= 10 -> 0
        n <= 25 -> 1
        n <= 50 -> 2
        n <= 75 -> 3
        else -> 4
    }

    /** Mechanics appear one at a time, then rotate in the higher tiers. */
    private fun mechanicFor(n: Int): Mechanic = when {
        n <= 3 -> Mechanic.CLASSIC
        n <= 6 -> Mechanic.EMOJI
        n <= 9 -> Mechanic.PICTURE
        n <= 12 -> Mechanic.SHADOW
        n <= 16 -> Mechanic.WORD_PICTURE
        n <= 21 -> Mechanic.CATEGORY
        n <= 25 -> if (n % 2 == 0) Mechanic.EMOJI else Mechanic.CLASSIC
        n <= 50 -> listOf(Mechanic.EMOJI, Mechanic.CATEGORY, Mechanic.SHADOW, Mechanic.WORD_PICTURE)[n % 4]
        n <= 75 -> listOf(Mechanic.CATEGORY, Mechanic.EMOJI, Mechanic.WORD_PICTURE, Mechanic.SHADOW)[(n + 1) % 4]
        else -> Mechanic.ADVANCED
    }

    /** How many pairs this mechanic can offer without ambiguity. */
    private fun poolSize(mechanic: Mechanic): Int = when (mechanic) {
        Mechanic.CLASSIC, Mechanic.PICTURE, Mechanic.SHADOW, Mechanic.WORD_PICTURE -> 6
        Mechanic.EMOJI -> 10
        Mechanic.CATEGORY -> 8
        Mechanic.ADVANCED -> 16
    }

    private fun secondsPerPair(mechanic: Mechanic): Int = when (mechanic) {
        Mechanic.CLASSIC, Mechanic.EMOJI -> 6
        Mechanic.PICTURE -> 7
        Mechanic.SHADOW -> 8
        Mechanic.WORD_PICTURE, Mechanic.CATEGORY -> 9
        Mechanic.ADVANCED -> 10
    }

    private fun pairsFor(n: Int, mechanic: Mechanic): Int {
        val desired = when {
            n <= 10 -> 3 + (n - 1) / 3
            n <= 25 -> 5 + (n - 11) / 5
            n <= 50 -> 6 + (n - 26) / 6
            n <= 75 -> 8 + (n - 51) / 8
            else -> 10 + (n - 76) / 9
        }
        return desired.coerceIn(2, poolSize(mechanic))
    }

    /** Rows/cols chosen so every card stays big enough to tap comfortably. */
    private fun gridFor(pairs: Int): Pair<Int, Int> = when (pairs) {
        2, 3 -> 2 to 3
        4 -> 2 to 4
        5, 6 -> 3 to 4
        7, 8 -> 4 to 4
        9, 10 -> 4 to 5
        else -> 4 to 6
    }
}
