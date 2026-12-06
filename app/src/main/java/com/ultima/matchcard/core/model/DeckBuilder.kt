package com.ultima.matchcard.core.model

import kotlin.random.Random

/** A card as the engine builds it: a pair id plus the face to draw. */
data class CardSpec(val pairId: Int, val content: CardContent)

/**
 * Turns a [LevelDefinition] into a shuffled deck. The shuffle seed is the
 * level number, so the same level always produces the same layout - which
 * also lets us rebuild a saved game exactly.
 */
object DeckBuilder {

    private val EMOJI_POOL = listOf("🍌", "👽", "☁️", "🐱", "🤖", "🌟", "🎈", "🍩", "🐌", "🌙")

    /** Related-emoji pairs for Category Matching (all emojis unique). */
    private val CATEGORY_PAIRS = listOf(
        "☁️" to "🌧️", "🍌" to "🐒", "⚡" to "🤖", "🌙" to "⭐",
        "🍩" to "☕", "🐱" to "🐶", "🌊" to "🐟", "🌸" to "🦋"
    )

    fun build(def: LevelDefinition): List<CardSpec> {
        val rnd = Random(def.number * 1000L + def.pairs)
        val cards = ArrayList<CardSpec>(def.pairs * 2)

        when (def.mechanic) {
            Mechanic.CLASSIC, Mechanic.PICTURE, Mechanic.EMOJI -> {
                if (def.mechanic == Mechanic.EMOJI) {
                    EMOJI_POOL.shuffled(rnd).take(def.pairs).forEachIndexed { index, emoji ->
                        cards += CardSpec(index, CardContent.EmojiArt(emoji))
                        cards += CardSpec(index, CardContent.EmojiArt(emoji))
                    }
                } else {
                    Mascot.entries.shuffled(rnd).take(def.pairs).forEachIndexed { index, mascot ->
                        cards += CardSpec(index, CardContent.MascotFace(mascot))
                        cards += CardSpec(index, CardContent.MascotFace(mascot))
                    }
                }
            }

            Mechanic.SHADOW -> {
                Mascot.entries.shuffled(rnd).take(def.pairs).forEachIndexed { index, mascot ->
                    cards += CardSpec(index, CardContent.MascotFace(mascot, silhouette = true))
                    cards += CardSpec(index, CardContent.MascotFace(mascot, silhouette = false))
                }
            }

            Mechanic.WORD_PICTURE -> {
                Mascot.entries.shuffled(rnd).take(def.pairs).forEachIndexed { index, mascot ->
                    cards += CardSpec(index, CardContent.Word(mascot.displayName.uppercase()))
                    cards += CardSpec(index, CardContent.MascotFace(mascot, silhouette = false))
                }
            }

            Mechanic.CATEGORY -> {
                CATEGORY_PAIRS.shuffled(rnd).take(def.pairs).forEachIndexed { index, (a, b) ->
                    cards += CardSpec(index, CardContent.EmojiArt(a))
                    cards += CardSpec(index, CardContent.EmojiArt(b))
                }
            }

            Mechanic.ADVANCED -> {
                val mascots = Mascot.entries.shuffled(rnd)
                val emojis = EMOJI_POOL.shuffled(rnd)
                repeat(def.pairs) { index ->
                    if (index % 2 == 0 && index / 2 < mascots.size) {
                        val mascot = mascots[index / 2]
                        cards += CardSpec(index, CardContent.MascotFace(mascot, silhouette = true))
                        cards += CardSpec(index, CardContent.MascotFace(mascot, silhouette = false))
                    } else {
                        val emoji = emojis[index % emojis.size]
                        cards += CardSpec(index, CardContent.EmojiArt(emoji))
                        cards += CardSpec(index, CardContent.EmojiArt(emoji))
                    }
                }
            }
        }

        cards.shuffle(rnd)
        return cards
    }
}
