package com.ultima.matchcard.ui.home

import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.model.Difficulty
import com.ultima.matchcard.core.model.PlayerProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Everything the Home screen needs to draw itself. */
data class HomeUiState(
    val nickname: String = "Player",
    val coins: Int = PlayerProfile.STARTING_COINS,
    val difficulty: Difficulty? = null
)

/**
 * Streams the player profile from the repository into the UI.
 * When coins or the nickname change anywhere in the game,
 * the Home screen updates automatically.
 */
class HomeViewModel(application: android.app.Application) : AndroidViewModel(application) {

    private val app = application as UltimaApplication

    val uiState: StateFlow<HomeUiState> = app.profileRepository.profile
        .map { profile ->
            HomeUiState(
                nickname = profile.nickname,
                coins = profile.coins,
                difficulty = profile.difficulty
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
