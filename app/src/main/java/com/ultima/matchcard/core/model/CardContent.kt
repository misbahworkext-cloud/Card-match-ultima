package com.ultima.matchcard.core.model

/**
 * What is drawn on the face of a card. Different mechanics use different
 * content types, which is what makes each challenge look and feel distinct.
 */
sealed class CardContent {
    /** A mascot character. [silhouette] renders the dark shadow version. */
    data class MascotFace(val mascot: Mascot, val silhouette: Boolean = false) : CardContent()

    /** An emoji symbol (rendered as text, no network images involved). */
    data class EmojiArt(val emoji: String) : CardContent()

    /** A written word (used for word-to-picture matching). */
    data class Word(val text: String) : CardContent()
}
