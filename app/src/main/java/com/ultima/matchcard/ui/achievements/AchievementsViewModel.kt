package com.ultima.matchcard.ui.achievements

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.model.AchievementDef
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** The live numbers shown on badge progress bars. */
data class AchievementCounters(
    val coins: Int = 0,
    val completedLevels: Int = 0,
    val bestLevel: Int = 0,
    val totalStars: Int = 0,
    val threeStarLevels: Int = 0,
    val powerupsBought: Int = 0,
    val powerupsUsed: Int = 0,
    val duelMatches: Int = 0,
    val dailyStreak: Int = 0
)

data class AchievementsUiState(
    val unlockedAtMillis: Map<String, Long?> = emptyMap(),
    val counters: AchievementCounters = AchievementCounters()
)

/**
 * Streams the achievement unlock states plus the player stats, so each
 * badge can show how close the player is (e.g. "7 / 10 levels").
 */
class AchievementsViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as UltimaApplication

    val uiState: StateFlow<AchievementsUiState> = combine(
        app.achievementRepository.achievements,
        app.profileRepository.profile,
        app.levelProgressRepository.allProgress,
        app.powerupRepository.inventory,
        app.dailyRepository.state
    ) { unlocked, profile, progress, _, daily ->
        AchievementsUiState(
            unlockedAtMillis = unlocked,
            counters = AchievementCounters(
                coins = profile.coins,
                completedLevels = progress.count { it.completed },
                bestLevel = progress.filter { it.completed }.maxOfOrNull { it.levelNumber } ?: 0,
                totalStars = progress.sumOf { it.bestStars },
                threeStarLevels = progress.count { it.bestStars >= 3 },
                powerupsBought = profile.powerupsBought,
                powerupsUsed = profile.powerupsUsed,
                duelMatches = profile.duelMatches,
                dailyStreak = daily.streak
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AchievementsUiState())

    /**
     * The player's current value for a badge (its `target` is the goal).
     * Returns null for one-off event badges, which have no progress bar.
     */
    fun progressValue(def: AchievementDef, counters: AchievementCounters): Int? {
        if (def.target <= 0) return null
        return when (def) {
            AchievementDef.GETTING_WARMER,
            AchievementDef.LEVEL_EXPLORER,
            AchievementDef.HALFWAY_THERE -> counters.completedLevels

            AchievementDef.STAR_STRUCK,
            AchievementDef.ULTIMA_LEGEND -> counters.totalStars

            AchievementDef.PERFECTIONIST -> counters.threeStarLevels
            AchievementDef.ULTIMA_MASTER -> counters.bestLevel
            AchievementDef.SHOPPER,
            AchievementDef.BIG_SPENDER -> counters.powerupsBought

            AchievementDef.POWER_PLAYER -> counters.powerupsUsed
            AchievementDef.DUELIST -> counters.duelMatches
            AchievementDef.STREAK_STARTER,
            AchievementDef.WEEK_WARRIOR -> counters.dailyStreak

            AchievementDef.COIN_COLLECTOR,
            AchievementDef.COIN_TYCOON -> counters.coins

            else -> null
        }
    }
}
