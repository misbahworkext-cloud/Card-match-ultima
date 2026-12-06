package com.ultima.matchcard.core.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ultimaDataStore by preferencesDataStore(name = "ultima_settings")

/** Simple snapshot of everything the player can toggle in Settings. */
data class UltimaSettings(
    val musicVolume: Float = 0.8f,
    val soundEffectsVolume: Float = 1.0f,
    val vibrationEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val onboardingComplete: Boolean = false
)

/**
 * DataStore keeps small settings as key/value pairs on disk.
 * It also stores the daily-challenge state and the saved mid-level game
 * (as JSON produced by the game layer's SavedGame codec).
 */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val SFX_VOLUME = floatPreferencesKey("sound_effects_volume")
        val VIBRATION = booleanPreferencesKey("vibration_enabled")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_complete")
        val SAVED_GAME = stringPreferencesKey("saved_game_json")
        val DAILY_LAST_COMPLETE = stringPreferencesKey("daily_last_complete")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
    }

    val settings: Flow<UltimaSettings> = context.ultimaDataStore.data.map { prefs ->
        UltimaSettings(
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.8f,
            soundEffectsVolume = prefs[Keys.SFX_VOLUME] ?: 1.0f,
            vibrationEnabled = prefs[Keys.VIBRATION] ?: true,
            animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
            onboardingComplete = prefs[Keys.ONBOARDING_DONE] ?: false
        )
    }

    suspend fun setMusicVolume(value: Float) =
        context.ultimaDataStore.edit { it[Keys.MUSIC_VOLUME] = value.coerceIn(0f, 1f) }

    suspend fun setSoundEffectsVolume(value: Float) =
        context.ultimaDataStore.edit { it[Keys.SFX_VOLUME] = value.coerceIn(0f, 1f) }

    suspend fun setVibrationEnabled(enabled: Boolean) =
        context.ultimaDataStore.edit { it[Keys.VIBRATION] = enabled }

    suspend fun setAnimationsEnabled(enabled: Boolean) =
        context.ultimaDataStore.edit { it[Keys.ANIMATIONS] = enabled }

    suspend fun setOnboardingComplete(complete: Boolean) =
        context.ultimaDataStore.edit { it[Keys.ONBOARDING_DONE] = complete }

    // --- Saved mid-level game (Part 11) ---

    val savedGameJson: Flow<String?> = context.ultimaDataStore.data.map { it[Keys.SAVED_GAME] }

    suspend fun saveGame(json: String) =
        context.ultimaDataStore.edit { it[Keys.SAVED_GAME] = json }

    suspend fun clearSavedGame() =
        context.ultimaDataStore.edit { it.remove(Keys.SAVED_GAME) }

    // --- Daily challenge state (Part 9) ---

    val dailyState: Flow<Pair<String?, Int>> = context.ultimaDataStore.data.map { prefs ->
        prefs[Keys.DAILY_LAST_COMPLETE] to (prefs[Keys.DAILY_STREAK] ?: 0)
    }

    suspend fun recordDailyCompletion(today: String, newStreak: Int) =
        context.ultimaDataStore.edit {
            it[Keys.DAILY_LAST_COMPLETE] = today
            it[Keys.DAILY_STREAK] = newStreak
        }

    /** Wipes every preference (used by Reset Progress). */
    suspend fun clearAll() =
        context.ultimaDataStore.edit { it.clear() }
}
