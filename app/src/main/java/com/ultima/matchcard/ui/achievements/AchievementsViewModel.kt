package com.ultima.matchcard.ui.achievements

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class AchievementsUiState(
    val unlockedAtMillis: Map<String, Long?> = emptyMap()
)

/** Streams the achievement unlock states for the badge collection. */
class AchievementsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<AchievementsUiState> = app.achievementRepository.achievements
        .map { AchievementsUiState(unlockedAtMillis = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AchievementsUiState())
}
