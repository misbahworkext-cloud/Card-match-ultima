package com.ultima.matchcard.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** All database operations for the player profile. */
@Dao
interface PlayerProfileDao {

    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfile(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: PlayerProfileEntity)

    /** Adds coins, clamped so the balance can never go negative. */
    @Query("UPDATE player_profile SET coins = MAX(0, coins + :amount) WHERE id = 1")
    suspend fun addCoins(amount: Int)

    @Query("UPDATE player_profile SET nickname = :nickname WHERE id = 1")
    suspend fun setNickname(nickname: String)

    @Query("UPDATE player_profile SET difficulty = :difficulty WHERE id = 1")
    suspend fun setDifficulty(difficulty: String?)

    @Query("UPDATE player_profile SET selected_mascot = :mascot WHERE id = 1")
    suspend fun setSelectedMascot(mascot: String)

    // Lifetime counters used by achievements.

    @Query("UPDATE player_profile SET powerups_bought = powerups_bought + 1 WHERE id = 1")
    suspend fun incrementPowerupsBought()

    @Query("UPDATE player_profile SET powerups_used = powerups_used + 1 WHERE id = 1")
    suspend fun incrementPowerupsUsed()

    @Query("UPDATE player_profile SET duel_matches = duel_matches + 1 WHERE id = 1")
    suspend fun incrementDuelMatches()

    @Query("SELECT powerups_bought FROM player_profile WHERE id = 1")
    suspend fun getPowerupsBought(): Int?

    @Query("SELECT powerups_used FROM player_profile WHERE id = 1")
    suspend fun getPowerupsUsed(): Int?

    @Query("SELECT duel_matches FROM player_profile WHERE id = 1")
    suspend fun getDuelMatches(): Int?
}

/** All database operations for per-level progress. */
@Dao
interface LevelProgressDao {

    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun observeAll(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress")
    suspend fun getAll(): List<LevelProgressEntity>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber")
    suspend fun getLevel(levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAll()
}

/** All database operations for the power-up inventory. */
@Dao
interface PowerupInventoryDao {

    @Query("SELECT * FROM powerup_inventory")
    fun observeAll(): Flow<List<PowerupInventoryEntity>>

    @Query("SELECT * FROM powerup_inventory WHERE powerupId = :powerupId")
    suspend fun get(powerupId: String): PowerupInventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: PowerupInventoryEntity)

    @Query("DELETE FROM powerup_inventory")
    suspend fun clearAll()
}

/** All database operations for achievements. */
@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE achievementId = :achievementId")
    suspend fun get(achievementId: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(achievement: AchievementEntity)

    @Query("DELETE FROM achievements")
    suspend fun clearAll()
}
