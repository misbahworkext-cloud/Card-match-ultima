package com.ultima.matchcard.core.model

/**
 * The matching mechanic of a level. Each one has its own face style and a
 * short instruction line shown on the gameplay screen (Part 3.1).
 */
enum class Mechanic(val title: String, val instructions: String, val iconEmoji: String) {
    CLASSIC(
        title = "Classic Matching",
        instructions = "Find two identical mascot friends!",
        iconEmoji = "🎴"
    ),
    EMOJI(
        title = "Emoji Matching",
        instructions = "Flip cards and match identical emojis!",
        iconEmoji = "😄"
    ),
    PICTURE(
        title = "Picture Matching",
        instructions = "Match pairs of identical character portraits!",
        iconEmoji = "🖼️"
    ),
    SHADOW(
        title = "Shadow Matching",
        instructions = "Match each character to its dark silhouette!",
        iconEmoji = "👤"
    ),
    WORD_PICTURE(
        title = "Word-Picture Matching",
        instructions = "Match each written name to its character!",
        iconEmoji = "🔤"
    ),
    CATEGORY(
        title = "Category Matching",
        instructions = "Match emojis that belong together, like rain and cloud!",
        iconEmoji = "🧩"
    ),
    ADVANCED(
        title = "Advanced Matching",
        instructions = "A mix of shadows and emojis - read every card carefully!",
        iconEmoji = "🔥"
    )
}
