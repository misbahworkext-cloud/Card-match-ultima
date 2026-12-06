package com.ultima.matchcard.ui.daily

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.data.DailyRepository
import com.ultima.matchcard.core.model.LevelDefinition
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class DailyUiState(
    val isCompletedToday: Boolean = false,
    val streak: Int = 0,
    val level: LevelDefinition? = null,
    val calendarDays: List<String> = emptyList()
)

/**
 * Prepares the Daily Challenge screen: today's level, streak and a small
 * calendar of the last 14 days (completed days get a badge in the UI).
 */
class DailyViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication
    private val repo: DailyRepository = app.dailyRepository

    val uiState: StateFlow<DailyUiState> = repo.state.map { dailyState ->
        DailyUiState(
            isCompletedToday = dailyState.isCompletedToday,
            streak = dailyState.streak,
            level = repo.todayLevel(),
            calendarDays = repo.lastDaysCodes(14)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyUiState())
}
