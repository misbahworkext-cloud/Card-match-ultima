package com.ultima.matchcard.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.model.Mascot
import com.ultima.matchcard.core.model.PlayerProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: PlayerProfile = PlayerProfile(),
    val completedLevels: Int = 0,
    val totalStars: Int = 0
)

/** Profile screen logic: rename, pick an avatar mascot, show stats. */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<ProfileUiState> =
        combine(app.profileRepository.profile, app.levelProgressRepository.allProgress) { profile, progress ->
            ProfileUiState(
                profile = profile,
                completedLevels = progress.count { it.completed },
                totalStars = progress.sumOf { it.bestStars }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun rename(nickname: String) {
        viewModelScope.launch { app.profileRepository.setNickname(nickname) }
    }

    fun selectMascot(mascot: Mascot) {
        viewModelScope.launch { app.profileRepository.setSelectedMascot(mascot) }
    }
}
