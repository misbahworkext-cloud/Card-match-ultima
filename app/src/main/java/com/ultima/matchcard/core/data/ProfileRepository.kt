package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.local.PlayerProfileDao
import com.ultima.matchcard.core.data.local.PlayerProfileEntity
import com.ultima.matchcard.core.model.Difficulty
import com.ultima.matchcard.core.model.PlayerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

/**
 * The one place screens go to read or change the player profile.
 * Screens never talk to Room directly; that keeps the data layer swappable.
 */
class ProfileRepository(private val dao: PlayerProfileDao) {

    /** Live stream of the profile; the UI re-draws whenever it changes. */
    val profile: Flow<PlayerProfile> = dao.observeProfile().map { entity ->
        entity?.toDomain() ?: PlayerProfile()
    }

    /**
     * Creates the starting profile the first time the game ever runs:
     * a generated nickname and the starting 500 coins.
     */
    suspend fun ensureProfileExists() {
        if (dao.getProfile() == null) {
            dao.upsert(
                PlayerProfileEntity(
                    id = 1,
                    nickname = "Player-" + Random.nextInt(1000, 10000),
                    coins = PlayerProfile.STARTING_COINS,
                    difficulty = null,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun setNickname(nickname: String) = dao.setNickname(nickname.trim().ifEmpty { "Player" })

    suspend fun setDifficulty(difficulty: Difficulty) = dao.setDifficulty(difficulty.name)

    /** Guards the coin economy: negative amounts are ignored. */
    suspend fun addCoins(amount: Int) {
        if (amount > 0) dao.addCoins(amount)
    }

    private fun PlayerProfileEntity.toDomain() = PlayerProfile(
        id = id,
        nickname = nickname,
        coins = coins,
        difficulty = Difficulty.fromName(difficulty),
        createdAtMillis = createdAtMillis
    )
}
