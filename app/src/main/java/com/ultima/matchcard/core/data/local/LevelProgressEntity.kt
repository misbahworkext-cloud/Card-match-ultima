package com.ultima.matchcard.core.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Best result per level (stars, score). */
@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    @ColumnInfo(name = "best_stars") val bestStars: Int,
    @ColumnInfo(name = "best_score") val bestScore: Int,
    @ColumnInfo(name = "completed") val completed: Boolean,
    @ColumnInfo(name = "completed_at_millis") val completedAtMillis: Long?
)

/** Owned quantity of one power-up. */
@Entity(tableName = "powerup_inventory")
data class PowerupInventoryEntity(
    @PrimaryKey val powerupId: String,
    @ColumnInfo(name = "quantity") val quantity: Int
)

/** One achievement; unlockedAtMillis == null means still locked. */
@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    @ColumnInfo(name = "unlocked_at_millis") val unlockedAtMillis: Long?
)
