package com.ultima.matchcard

import android.app.Application
import com.ultima.matchcard.core.data.ProfileRepository
import com.ultima.matchcard.core.data.local.UltimaDatabase
import com.ultima.matchcard.core.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application class: created once by Android before any screen appears.
 * It owns the shared objects (database, repositories) that every
 * screen needs, so we never create duplicates.
 */
class UltimaApplication : Application() {

    /** A safe scope for work that must outlive any single screen. */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: UltimaDatabase by lazy { UltimaDatabase.getInstance(this) }
    val profileRepository: ProfileRepository by lazy { ProfileRepository(database.playerProfileDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }

    override fun onCreate() {
        super.onCreate()
        // Make sure the player profile (with the 500 starting coins)
        // exists the very first time the game runs.
        applicationScope.launch { profileRepository.ensureProfileExists() }
    }
}
