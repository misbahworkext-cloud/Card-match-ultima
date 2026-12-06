package com.ultima.matchcard.ui.levels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LevelSelectUiState(
    val unlockedUpTo: Int = 1,
    val totalStars: Int = 0,
    val difficultyName: String = "Not chosen",
    val starsByLevel: Map<Int, Int> = emptyMap()
)

/**
 * Decides which levels are unlocked: everything up to the best completed
 * level + 1, and never below the chosen difficulty start level. Levels
 * below the start point stay open as practice (no duplicate rewards).
 */
class LevelSelectViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<LevelSelectUiState> =
        combine(app.levelProgressRepository.allProgress, app.profileRepository.profile) { progress, profile ->
            val bestCompleted = progress.filter { it.completed }.maxOfOrNull { it.levelNumber } ?: 0
            LevelSelectUiState(
                unlockedUpTo = maxOf(bestCompleted + 1, profile.difficulty?.startLevel ?: 1).coerceAtMost(100),
                totalStars = progress.sumOf { it.bestStars },
                difficultyName = profile.difficulty?.displayName ?: "Not chosen",
                starsByLevel = progress.associate { it.levelNumber to it.bestStars }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LevelSelectUiState())
}
