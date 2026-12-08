package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.local.LevelProgressDao
import com.ultima.matchcard.core.data.local.LevelProgressEntity
import com.ultima.matchcard.core.model.LevelCatalog
import com.ultima.matchcard.core.model.LevelDefinition
import com.ultima.matchcard.core.model.Mechanic
import kotlinx.coroutines.flow.Flow

/**
 * Records and reads level results. Rewards are only paid when the player
 * improves their star rating, so replaying a level never duplicates coins.
 */
class LevelProgressRepository(private val dao: LevelProgressDao) {

    val allProgress: Flow<List<LevelProgressEntity>> = dao.observeAll()

    suspend fun getLevel(levelNumber: Int): LevelProgressEntity? = dao.getLevel(levelNumber)

    suspend fun completedLevelCount(): Int = dao.getAll().count { it.completed }

    /** Highest completed level number (0 when nothing is done yet). */
    suspend fun bestCompletedLevel(): Int =
        dao.getAll().filter { it.completed }.maxOfOrNull { it.levelNumber } ?: 0

    /** Stars collected across every completed level. */
    suspend fun totalStars(): Int = dao.getAll().sumOf { it.bestStars }

    /** How many levels have a full 3-star rating. */
    suspend fun threeStarCount(): Int = dao.getAll().count { it.bestStars >= 3 }

    /** Mechanics the player has scored 3 stars on (used by achievements). */
    suspend fun threeStarMechanics(): Set<Mechanic> =
        dao.getAll()
            .filter { it.bestStars >= 3 }
            .map { LevelCatalog.level(it.levelNumber).mechanic }
            .toSet()

    /**
     * Stores the result. Returns the coins earned (0 if no improvement,
     * so replaying cannot farm rewards).
     */
    suspend fun recordResult(
        level: LevelDefinition,
        stars: Int,
        score: Int
    ): Int {
        val existing = dao.getLevel(level.number)
        val starsImproved = stars > (existing?.bestStars ?: 0)

        dao.upsert(
            LevelProgressEntity(
                levelNumber = level.number,
                bestStars = maxOf(stars, existing?.bestStars ?: 0),
                bestScore = maxOf(score, existing?.bestScore ?: 0),
                completed = true,
                completedAtMillis = existing?.completedAtMillis ?: System.currentTimeMillis()
            )
        )

        return if (starsImproved) level.coinReward + (stars - 1) * 15 else 0
    }

    suspend fun clearAll() = dao.clearAll()
}
