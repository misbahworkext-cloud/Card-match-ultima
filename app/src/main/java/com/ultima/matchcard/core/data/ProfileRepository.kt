package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.local.PlayerProfileDao
import com.ultima.matchcard.core.data.local.PlayerProfileEntity
import com.ultima.matchcard.core.model.Difficulty
import com.ultima.matchcard.core.model.Mascot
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
                    selectedMascot = Mascot.PUFF.name,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun setNickname(nickname: String) =
        dao.setNickname(nickname.trim().ifEmpty { "Player" })

    suspend fun setDifficulty(difficulty: Difficulty) = dao.setDifficulty(difficulty.name)

    suspend fun setSelectedMascot(mascot: Mascot) = dao.setSelectedMascot(mascot.name)

    /** Guards the coin economy: negative amounts are ignored. */
    suspend fun addCoins(amount: Int) {
        if (amount > 0) dao.addCoins(amount)
    }

    /** Spends coins; returns false (and changes nothing) if unaffordable. */
    suspend fun spendCoins(amount: Int): Boolean {
        val current = dao.getProfile()?.coins ?: 0
        if (amount <= 0 || current < amount) return false
        dao.addCoins(-amount)
        return true
    }

    suspend fun currentCoins(): Int = dao.getProfile()?.coins ?: 0

    // --- Lifetime counters (used by achievements) ---

    suspend fun incrementPowerupsBought() = dao.incrementPowerupsBought()

    suspend fun incrementPowerupsUsed() = dao.incrementPowerupsUsed()

    suspend fun incrementDuelMatches() = dao.incrementDuelMatches()

    suspend fun powerupsBought(): Int = dao.getPowerupsBought() ?: 0

    suspend fun powerupsUsed(): Int = dao.getPowerupsUsed() ?: 0

    suspend fun duelMatches(): Int = dao.getDuelMatches() ?: 0

    private fun PlayerProfileEntity.toDomain() = PlayerProfile(
        id = id,
        nickname = nickname,
        coins = coins,
        difficulty = Difficulty.fromName(difficulty),
        selectedMascot = Mascot.entries.firstOrNull { it.name == selectedMascot } ?: Mascot.PUFF,
        createdAtMillis = createdAtMillis,
        powerupsBought = powerupsBought,
        powerupsUsed = powerupsUsed,
        duelMatches = duelMatches
    )
}
