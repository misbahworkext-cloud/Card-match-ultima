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
}

/** All database operations for per-level progress. */
@Dao
interface LevelProgressDao {

    @Query("SELECT * FROM level_progress ORDER BY levelNumber ASC")
    fun observeAll(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelNumber = :levelNumber")
    suspend fun getLevel(levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LevelProgressEntity)
}
