package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.local.PowerupInventoryDao
import com.ultima.matchcard.core.data.local.PowerupInventoryEntity
import com.ultima.matchcard.core.model.PowerUp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Owns the power-up inventory: buying (with coin validation) and using.
 * Quantities are stored per power-up id and persist across restarts.
 */
class PowerupRepository(
    private val inventoryDao: PowerupInventoryDao,
    private val profileRepository: ProfileRepository
) {

    /** Live quantities keyed by power-up id. */
    val inventory: Flow<Map<String, Int>> = inventoryDao.observeAll().map { list ->
        list.associate { it.powerupId to it.quantity }
    }

    /**
     * Tries to buy one [powerUp]. Validates the balance first so the coin
     * economy can never go negative or grant a free item.
     */
    suspend fun purchase(powerUp: PowerUp): Boolean {
        val paid = profileRepository.spendCoins(powerUp.price)
        if (!paid) return false
        val current = inventoryDao.get(powerUp.name)?.quantity ?: 0
        inventoryDao.upsert(
            PowerupInventoryEntity(powerUp.name, current + 1)
        )
        profileRepository.incrementPowerupsBought()
        return true
    }

    /** Uses one unit; returns false if the player has none left. */
    suspend fun consume(powerUp: PowerUp): Boolean {
        val current = inventoryDao.get(powerUp.name)?.quantity ?: 0
        if (current <= 0) return false
        inventoryDao.upsert(PowerupInventoryEntity(powerUp.name, current - 1))
        return true
    }

    suspend fun quantity(powerUp: PowerUp): Int =
        inventoryDao.get(powerUp.name)?.quantity ?: 0

    suspend fun clearAll() = inventoryDao.clearAll()
}
