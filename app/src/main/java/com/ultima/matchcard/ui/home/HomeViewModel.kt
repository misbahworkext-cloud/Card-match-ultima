package com.ultima.matchcard.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.model.Difficulty
import com.ultima.matchcard.core.model.LevelCatalog
import com.ultima.matchcard.core.model.PlayerProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val nickname: String = "Player",
    val coins: Int = PlayerProfile.STARTING_COINS,
    val difficulty: Difficulty? = null,
    /** Level to open with "Continue Game": saved run, else next level. */
    val continueLevel: Int = 1,
    val hasSavedRun: Boolean = false,
    val completedLevels: Int = 0
)

/**
 * Streams everything the Home screen shows, including the "Continue
 * Game" target: a saved mid-level run if one exists, otherwise the next
 * uncompleted level.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<HomeUiState> = combine(
        app.profileRepository.profile,
        app.levelProgressRepository.allProgress,
        app.settingsRepository.savedGameJson
    ) { profile, progress, savedJson ->
        val bestCompleted = progress.filter { it.completed }.maxOfOrNull { it.levelNumber } ?: 0
        val saved = savedJson?.let { com.ultima.matchcard.core.game.SavedGame.fromJson(it) }
        HomeUiState(
            nickname = profile.nickname,
            coins = profile.coins,
            difficulty = profile.difficulty,
            continueLevel = saved?.levelNumber
                ?: maxOf(bestCompleted + 1, profile.difficulty?.startLevel ?: 1)
                    .coerceAtMost(LevelCatalog.TOTAL_LEVELS),
            hasSavedRun = saved != null,
            completedLevels = progress.count { it.completed }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
