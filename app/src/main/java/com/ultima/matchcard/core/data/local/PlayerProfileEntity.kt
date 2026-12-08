package com.ultima.matchcard.core.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room table that holds the single player profile (row with id = 1).
 * Room generates all the database code for us from these annotations.
 *
 * The counter columns track lifetime stats used by achievements:
 * power-ups bought, power-ups used and two-player matches finished.
 */
@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    @ColumnInfo(name = "nickname") val nickname: String,
    @ColumnInfo(name = "coins") val coins: Int,
    @ColumnInfo(name = "difficulty") val difficulty: String?,
    @ColumnInfo(name = "selected_mascot") val selectedMascot: String?,
    @ColumnInfo(name = "created_at_millis") val createdAtMillis: Long,
    @ColumnInfo(name = "powerups_bought", defaultValue = "0") val powerupsBought: Int = 0,
    @ColumnInfo(name = "powerups_used", defaultValue = "0") val powerupsUsed: Int = 0,
    @ColumnInfo(name = "duel_matches", defaultValue = "0") val duelMatches: Int = 0
)
