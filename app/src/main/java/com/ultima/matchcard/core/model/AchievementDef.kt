package com.ultima.matchcard.core.model

/**
 * The seven achievements (Part 9). Each pays coins exactly once.
 */
enum class AchievementDef(
    val displayName: String,
    val description: String,
    val coinReward: Int
) {
    FIRST_MATCH("First Match", "Match your very first pair.", 25),
    PERFECT_MEMORY("Perfect Memory", "Earn 3 stars on any level.", 75),
    SPEED_MASTER("Speed Master", "Win a level with 60% time still left.", 75),
    COIN_COLLECTOR("Coin Collector", "Hold 1,000 coins at once.", 100),
    LEVEL_EXPLORER("Level Explorer", "Complete 10 different levels.", 150),
    DAILY_CHAMPION("Daily Champion", "Complete a Daily Challenge.", 100),
    ULTIMA_MASTER("Ultima Master", "Complete Level 100.", 500)
}
