package com.ultima.matchcard.ui.leaderboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LeaderboardRow(
    val rank: Int,
    val label: String,
    val score: Int,
    val stars: Int
)

data class LeaderboardUiState(
    val rows: List<LeaderboardRow> = emptyList()
)

/**
 * The local (offline) leaderboard: your best scores across all levels.
 * Online global leaderboards need a Firebase project of your own - the
 * app flags this honestly in the UI instead of pretending.
 */
class LeaderboardViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<LeaderboardUiState> = app.levelProgressRepository.allProgress
        .map { progress ->
            LeaderboardUiState(
                rows = progress
                    .filter { it.completed }
                    .sortedByDescending { it.bestScore }
                    .take(25)
                    .mapIndexed { index, row ->
                        LeaderboardRow(
                            rank = index + 1,
                            label = "Level ${row.levelNumber}",
                            score = row.bestScore,
                            stars = row.bestStars
                        )
                    }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LeaderboardUiState())
}
