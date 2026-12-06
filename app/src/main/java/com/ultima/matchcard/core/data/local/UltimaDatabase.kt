package com.ultima.matchcard.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The single Room database for the whole game.
 * `getInstance` lazily creates one shared connection (a database per
 * connection would be slow and wasteful).
 */
@Database(
    entities = [
        PlayerProfileEntity::class,
        LevelProgressEntity::class,
        PowerupInventoryEntity::class,
        AchievementEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class UltimaDatabase : RoomDatabase() {

    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun levelProgressDao(): LevelProgressDao
    abstract fun powerupInventoryDao(): PowerupInventoryDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: UltimaDatabase? = null

        fun getInstance(context: Context): UltimaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UltimaDatabase::class.java,
                    "ultima_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
