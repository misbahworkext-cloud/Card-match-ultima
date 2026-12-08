package com.ultima.matchcard.core.model

/**
 * Every achievement in the game. Each one pays its coin reward exactly once
 * (the unlocked date in the database is the "already paid" marker).
 *
 * `icon` is an emoji used on the badge. `category` groups badges into
 * sections on the Achievements page. `target` is the number the player must
 * reach for counter-style achievements (0 = a one-off event, so no progress
 * bar is shown).
 */
enum class AchievementCategory(val label: String) {
    STARTER("Getting Started"),
    STARS("Star Collector"),
    SPEED("Speed Runs"),
    SHOP("Shop & Power-ups"),
    SOCIAL("Daily & Duel"),
    MASTERY("Ultima Mastery")
}

enum class AchievementDef(
    val displayName: String,
    val description: String,
    val coinReward: Int,
    val icon: String,
    val category: AchievementCategory,
    val target: Int
) {
    // --- Getting Started ---
    FIRST_MATCH("First Match", "Match your very first pair.", 25, "🃏", AchievementCategory.STARTER, 0),
    GETTING_WARMER("Getting Warmer", "Complete 5 different levels.", 50, "🔥", AchievementCategory.STARTER, 5),
    LEVEL_EXPLORER("Level Explorer", "Complete 10 different levels.", 150, "🧭", AchievementCategory.STARTER, 10),
    HALFWAY_THERE("Halfway There", "Complete 50 different levels.", 300, "🏔️", AchievementCategory.STARTER, 50),

    // --- Star Collector ---
    PERFECT_MEMORY("Perfect Memory", "Earn 3 stars on any level.", 75, "🌟", AchievementCategory.STARS, 0),
    STAR_STRUCK("Star Struck", "Collect 25 stars in total.", 150, "✨", AchievementCategory.STARS, 25),
    PERFECTIONIST("Perfectionist", "Earn 3 stars on 10 levels.", 250, "💎", AchievementCategory.STARS, 10),
    ULTIMA_LEGEND("Ultima Legend", "Collect 100 stars in total.", 500, "👑", AchievementCategory.STARS, 100),

    // --- Speed Runs ---
    SPEED_MASTER("Speed Master", "Win a level with 60% time still left.", 75, "⏱️", AchievementCategory.SPEED, 0),
    SPEED_DEMON("Speed Demon", "Win a level with 80% time still left.", 150, "🚀", AchievementCategory.SPEED, 0),

    // --- Shop & Power-ups ---
    SHOPPER("First Purchase", "Buy your first power-up.", 50, "🛍️", AchievementCategory.SHOP, 0),
    BIG_SPENDER("Big Spender", "Buy 5 power-ups from the shop.", 150, "🤑", AchievementCategory.SHOP, 5),
    POWER_PLAYER("Power Player", "Use 10 power-ups in levels.", 200, "⚡", AchievementCategory.SHOP, 10),

    // --- Daily & Duel ---
    DUELIST("Duelist", "Finish a Two Player match.", 100, "⚔️", AchievementCategory.SOCIAL, 1),
    DAILY_CHAMPION("Daily Champion", "Complete a Daily Challenge.", 100, "📅", AchievementCategory.SOCIAL, 0),
    STREAK_STARTER("Streak Starter", "Reach a 3-day Daily Challenge streak.", 150, "🎯", AchievementCategory.SOCIAL, 3),
    WEEK_WARRIOR("Week Warrior", "Reach a 7-day Daily Challenge streak.", 300, "🗓️", AchievementCategory.SOCIAL, 7),

    // --- Ultima Mastery ---
    COIN_COLLECTOR("Coin Collector", "Hold 1,000 coins at once.", 100, "🪙", AchievementCategory.MASTERY, 1000),
    SHADOW_READER("Shadow Reader", "Earn 3 stars on a Shadow Matching level.", 150, "👤", AchievementCategory.MASTERY, 0),
    WORD_WIZARD("Word Wizard", "Earn 3 stars on a Word-Picture level.", 150, "🔤", AchievementCategory.MASTERY, 0),
    CATEGORY_MASTER("Category Master", "Earn 3 stars on a Category Matching level.", 150, "🧩", AchievementCategory.MASTERY, 0),
    COIN_TYCOON("Coin Tycoon", "Hold 5,000 coins at once.", 300, "💰", AchievementCategory.MASTERY, 5000),
    ULTIMA_MASTER("Ultima Master", "Complete Level 100.", 500, "🏆", AchievementCategory.MASTERY, 100)
}
