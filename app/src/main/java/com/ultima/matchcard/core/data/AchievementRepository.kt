package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.local.AchievementDao
import com.ultima.matchcard.core.data.local.AchievementEntity
import com.ultima.matchcard.core.model.AchievementDef
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Unlocks achievements and pays their coin reward exactly once
 * (the unlocked date is the "already paid" marker).
 */
class AchievementRepository(
    private val dao: AchievementDao,
    private val profileRepository: ProfileRepository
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

    suspend fun clearAll() = dao.clearAll()
}
