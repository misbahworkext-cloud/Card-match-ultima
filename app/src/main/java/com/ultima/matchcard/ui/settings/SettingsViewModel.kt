package com.ultima.matchcard.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.data.settings.UltimaSettings
import com.ultima.matchcard.core.model.Difficulty
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: UltimaSettings = UltimaSettings(),
    val difficulty: Difficulty? = null
)

/**
 * Settings logic (Part 14): volumes, vibration, animations, difficulty
 * change (progress is never deleted) and the full reset action.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<SettingsUiState> =
        combine(
            app.settingsRepository.settings,
            app.profileRepository.profile.map { it.difficulty }
        ) { settings, difficulty ->
            SettingsUiState(settings = settings, difficulty = difficulty)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setMusicVolume(value: Float) = viewModelScope.launch { app.settingsRepository.setMusicVolume(value) }
    fun setSfxVolume(value: Float) = viewModelScope.launch { app.settingsRepository.setSoundEffectsVolume(value) }
    fun setVibration(enabled: Boolean) = viewModelScope.launch { app.settingsRepository.setVibrationEnabled(enabled) }
    fun setAnimations(enabled: Boolean) = viewModelScope.launch { app.settingsRepository.setAnimationsEnabled(enabled) }

    fun setDifficulty(difficulty: Difficulty) = viewModelScope.launch {
        app.profileRepository.setDifficulty(difficulty)
    }

    /** Wipes progress, coins, inventory, achievements, daily streak, settings. */
    fun resetProgress() = viewModelScope.launch {
        app.levelProgressRepository.clearAll()
        app.powerupRepository.clearAll()
        app.achievementRepository.clearAll()
        app.settingsRepository.clearAll()
        app.profileRepository.ensureProfileExists()
    }
}
