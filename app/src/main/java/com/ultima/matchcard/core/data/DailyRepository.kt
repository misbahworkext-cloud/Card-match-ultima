package com.ultima.matchcard.core.data

import com.ultima.matchcard.core.data.settings.SettingsRepository
import com.ultima.matchcard.core.model.LevelCatalog
import com.ultima.matchcard.core.model.LevelDefinition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The Daily Challenge (Part 9): one special level per calendar day,
 * generated offline from the date, with a streak and bonus coins.
 * The date is stored as yyyy-MM-dd, so changing device clock tricks
 * (timezone, format) cannot create duplicate rewards.
 */
class DailyRepository(private val settings: SettingsRepository) {

    data class DailyState(
        val isCompletedToday: Boolean,
        val streak: Int,
        val completedYesterday: Boolean
    )

    val state: Flow<DailyState> = settings.dailyState.map { (lastComplete, streak) ->
        DailyState(
            isCompletedToday = lastComplete == todayCode(),
            streak = streak,
            completedYesterday = lastComplete == yesterdayCode()
        )
    }

    fun todayLevel(): LevelDefinition = LevelCatalog.dailyLevelFor(
        todayCode().replace("-", "").toInt()
    )

    /** Current Daily Challenge streak (used by streak achievements). */
    suspend fun currentStreak(): Int = settings.dailyState.firstOrNull()?.second ?: 0

    /**
     * Marks today complete (if not already). Returns the coins earned:
     * 0 when already claimed today, otherwise streak-based bonus coins.
     */
    suspend fun completeToday(): Int {
        val today = todayCode()
        val (lastComplete, streak) = settings.dailyState.firstOrNull() ?: (null to 0)
        if (lastComplete == today) return 0

        val newStreak = if (lastComplete == yesterdayCode()) streak + 1 else 1
        settings.recordDailyCompletion(today, newStreak)

        var coins = 100 + (newStreak - 1) * 10
        if (newStreak % 7 == 0) coins += 100
        return coins
    }

    private fun todayCode(): String =
        LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

    private fun yesterdayCode(): String =
        LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)

    /** Codes for the last [days] days, oldest first (calendar display). */
    fun lastDaysCodes(days: Int): List<String> =
        (days - 1 downTo 0).map {
            LocalDate.now().minusDays(it.toLong()).format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
}
