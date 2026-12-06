package com.ultima.matchcard.core.game

import org.json.JSONArray
import org.json.JSONObject

/**
 * A mid-level snapshot (Part 11): lets the player close the app during a
 * level and return exactly where they were. We save only the small facts
 * (moves, time, score, which pairs are matched) - the card layout itself
 * is rebuilt from the level number, which is deterministic by design.
 */
data class SavedGame(
    val levelNumber: Int,
    val isDuel: Boolean,
    val movesUsed: Int,
    val timeLeft: Int,
    val score: Int,
    val matchedPairIds: List<Int>,
    val playerOneName: String,
    val playerTwoName: String,
    val playerOneScore: Int,
    val playerTwoScore: Int,
    val currentPlayerIndex: Int
) {
    fun toJson(): String {
        val json = JSONObject()
        json.put("level", levelNumber)
        json.put("duel", isDuel)
        json.put("moves", movesUsed)
        json.put("timeLeft", timeLeft)
        json.put("score", score)
        json.put("p1name", playerOneName)
        json.put("p2name", playerTwoName)
        json.put("p1score", playerOneScore)
        json.put("p2score", playerTwoScore)
        json.put("turn", currentPlayerIndex)
        val ids = JSONArray()
        matchedPairIds.forEach { ids.put(it) }
        json.put("matched", ids)
        return json.toString()
    }

    companion object {
        fun fromJson(raw: String): SavedGame? = runCatching {
            val json = JSONObject(raw)
            val ids = mutableListOf<Int>()
            val arr = json.optJSONArray("matched") ?: JSONArray()
            for (i in 0 until arr.length()) ids.add(arr.getInt(i))
            SavedGame(
                levelNumber = json.getInt("level"),
                isDuel = json.getBoolean("duel"),
                movesUsed = json.getInt("moves"),
                timeLeft = json.getInt("timeLeft"),
                score = json.getInt("score"),
                matchedPairIds = ids,
                playerOneName = json.optString("p1name", "Player 1"),
                playerTwoName = json.optString("p2name", "Player 2"),
                playerOneScore = json.optInt("p1score", 0),
                playerTwoScore = json.optInt("p2score", 0),
                currentPlayerIndex = json.optInt("turn", 0)
            )
        }.getOrNull()
    }
}
