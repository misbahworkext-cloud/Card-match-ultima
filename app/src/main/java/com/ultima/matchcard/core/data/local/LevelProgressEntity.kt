package com.ultima.matchcard.core.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room table that stores the player's best result for each level.
 * It exists from Stage 0 so later stages only add data, not schema churn.
 */
@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelNumber: Int,
    @ColumnInfo(name = "best_stars") val bestStars: Int,
    @ColumnInfo(name = "best_score") val bestScore: Int,
    @ColumnInfo(name = "completed") val completed: Boolean,
    @ColumnInfo(name = "completed_at_millis") val completedAtMillis: Long?
)
