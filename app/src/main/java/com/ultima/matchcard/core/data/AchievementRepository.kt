package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.local.AchievementDao
import com.ultima.matchcard.core.data.local.AchievementEntity
import com.ultima.matchcard.core.data.settings.SettingsRepository
import com.ultima.matchcard.core.model.AchievementDef
import com.ultima.matchcard.core.model.Mechanic
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

/** A snapshot of every stat an achievement can depend on. */
data class AchievementSnapshot(
    val coins: Int = 0,
    val completedLevels: Int = 0,
    val bestCompletedLevel: Int = 0,
    val totalStars: Int = 0,
    val threeStarLevels: Int = 0,
    val threeStarMechanics: Set<Mechanic> = emptySet(),
    val powerupsBought: Int = 0,
    val powerupsUsed: Int = 0,
    val duelMatches: Int = 0,
    val dailyStreak: Int = 0
)

/**
 * Unlocks achievements and pays their coin reward exactly once
 * (the unlocked date is the "already paid" marker).
 *
 * [checkAll] reads one fresh [AchievementSnapshot] and unlocks every badge
 * whose condition is met, so any game flow (winning a level, buying in the
 * shop, finishing a duel) can call it after changing a stat.
 */
class AchievementRepository(
    private val dao: AchievementDao,
    private val profileRepository: ProfileRepository,
    private val levelProgressRepository: LevelProgressRepository,
    private val settingsRepository: SettingsRepository
) {

    /** Live map of achievement id -> unlocked millis (null = locked). */
    val achievements: Flow<Map<String, Long?>> = dao.observeAll().map { list ->
        list.associate { it.achievementId to it.unlockedAtMillis }
    }

    /**
     * Unlocks [def] if not already unlocked. Returns true when this call
     * was the unlock (and the reward was granted).
     */
    suspend fun unlock(def: AchievementDef): Boolean {
        val existing = dao.get(def.name)
        if (existing?.unlockedAtMillis != null) return false
        dao.upsert(
            AchievementEntity(
                achievementId = def.name,
                unlockedAtMillis = System.currentTimeMillis()
            )
        )
        profileRepository.addCoins(def.coinReward)
        return true
    }

    suspend fun isUnlocked(def: AchievementDef): Boolean =
        dao.get(def.name)?.unlockedAtMillis != null

    /**
     * Collects every stat the badges need, then unlocks all whose condition
     * is met. Returns how many badges were newly unlocked.
     */
    suspend fun checkAll(): Int {
        val snapshot = snapshot()
        var newlyUnlocked = 0

        suspend fun tryUnlock(def: AchievementDef, condition: Boolean) {
            if (condition && unlock(def)) newlyUnlocked++
        }

        tryUnlock(AchievementDef.PERFECT_MEMORY, snapshot.threeStarLevels >= 1)
        tryUnlock(AchievementDef.GETTING_WARMER, snapshot.completedLevels >= 5)
        tryUnlock(AchievementDef.LEVEL_EXPLORER, snapshot.completedLevels >= 10)
        tryUnlock(AchievementDef.HALFWAY_THERE, snapshot.completedLevels >= 50)
        tryUnlock(AchievementDef.STAR_STRUCK, snapshot.totalStars >= 25)
        tryUnlock(AchievementDef.ULTIMA_LEGEND, snapshot.totalStars >= 100)
        tryUnlock(AchievementDef.PERFECTIONIST, snapshot.threeStarLevels >= 10)
        tryUnlock(AchievementDef.SHOPPER, snapshot.powerupsBought >= 1)
        tryUnlock(AchievementDef.BIG_SPENDER, snapshot.powerupsBought >= 5)
        tryUnlock(AchievementDef.POWER_PLAYER, snapshot.powerupsUsed >= 10)
        tryUnlock(AchievementDef.DUELIST, snapshot.duelMatches >= 1)
        tryUnlock(AchievementDef.STREAK_STARTER, snapshot.dailyStreak >= 3)
        tryUnlock(AchievementDef.WEEK_WARRIOR, snapshot.dailyStreak >= 7)
        tryUnlock(AchievementDef.COIN_COLLECTOR, snapshot.coins >= 1000)
        tryUnlock(AchievementDef.COIN_TYCOON, snapshot.coins >= 5000)
        tryUnlock(AchievementDef.SHADOW_READER, Mechanic.SHADOW in snapshot.threeStarMechanics)
        tryUnlock(AchievementDef.WORD_WIZARD, Mechanic.WORD_PICTURE in snapshot.threeStarMechanics)
        tryUnlock(AchievementDef.CATEGORY_MASTER, Mechanic.CATEGORY in snapshot.threeStarMechanics)
        tryUnlock(AchievementDef.ULTIMA_MASTER, snapshot.bestCompletedLevel >= 100)

        return newlyUnlocked
    }

    private suspend fun snapshot(): AchievementSnapshot {
        val streak = settingsRepository.dailyState.firstOrNull()?.second ?: 0
        return AchievementSnapshot(
            coins = profileRepository.currentCoins(),
            completedLevels = levelProgressRepository.completedLevelCount(),
            bestCompletedLevel = levelProgressRepository.bestCompletedLevel(),
            totalStars = levelProgressRepository.totalStars(),
            threeStarLevels = levelProgressRepository.threeStarCount(),
            threeStarMechanics = levelProgressRepository.threeStarMechanics(),
            powerupsBought = profileRepository.powerupsBought(),
            powerupsUsed = profileRepository.powerupsUsed(),
            duelMatches = profileRepository.duelMatches(),
            dailyStreak = streak
        )
    }

    suspend fun clearAll() = dao.clearAll()
}
