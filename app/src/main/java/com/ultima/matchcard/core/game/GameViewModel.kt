package com.ultima.matchcard.core.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.audio.SoundEvent
import com.ultima.matchcard.core.audio.SoundPlayer
import com.ultima.matchcard.core.model.AchievementDef
import com.ultima.matchcard.core.model.DeckBuilder
import com.ultima.matchcard.core.model.LevelCatalog
import com.ultima.matchcard.core.model.PowerUp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * The game engine for one level, for both single-player and pass-and-play
 * two-player mode. All rules live here; the screen only displays state
 * and forwards taps (MVVM).
 */
class GameViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val app = application as UltimaApplication

    val levelNumber: Int = savedStateHandle.get<Int>("level") ?: 1
    val isDuel: Boolean = (savedStateHandle.get<String>("mode") ?: "single") == "duel"
    val isDaily: Boolean = savedStateHandle.get<Boolean>("daily") ?: false

    val level = LevelCatalog.level(levelNumber)
    private val sound = SoundPlayer(application, app.settingsRepository)

    private val _state = MutableStateFlow(initialState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    /** Blocks extra taps while a two-card flip is being resolved. */
    private var resolving = false

    init {
        viewModelScope.launch { restoreSavedGameIfAny() }
        viewModelScope.launch {
            app.powerupRepository.inventory.collect { inv ->
                _state.update { it.copy(powerups = inv) }
            }
        }
        startTimer()
    }

    // ------------------------------------------------------------------
    // Setup / restore
    // ------------------------------------------------------------------

    private fun initialState(): GameState {
        val specs = DeckBuilder.build(level)
        val cards = specs.mapIndexed { index, spec ->
            UiCard(id = index, pairId = spec.pairId, content = spec.content)
        }
        val players = if (isDuel) {
            listOf(
                DuelPlayer(savedStateHandle.get<String>("p1") ?: "Player 1", 0),
                DuelPlayer(savedStateHandle.get<String>("p2") ?: "Player 2", 0)
            )
        } else {
            emptyList()
        }
        return GameState(
            level = level,
            isDuel = isDuel,
            cards = cards,
            movesUsed = 0,
            movesLimit = level.moveLimit,
            timeLeft = level.timeLimitSec,
            score = 0,
            status = GameStatus.PLAYING,
            players = players,
            currentPlayer = 0,
            turnGate = isDuel
        )
    }

    private suspend fun restoreSavedGameIfAny() {
        val raw = app.settingsRepository.savedGameJson.firstOrNull() ?: return
        val saved = SavedGame.fromJson(raw) ?: return
        if (saved.levelNumber != levelNumber || saved.isDuel != isDuel) return

        val matched = saved.matchedPairIds.toSet()
        _state.update { s ->
            s.copy(
                cards = s.cards.map {
                    it.copy(isMatched = it.pairId in matched, isFaceUp = it.pairId in matched)
                },
                movesUsed = saved.movesUsed,
                timeLeft = saved.timeLeft.coerceAtLeast(1),
                score = saved.score,
                players = if (saved.isDuel) {
                    listOf(
                        DuelPlayer(saved.playerOneName, saved.playerOneScore),
                        DuelPlayer(saved.playerTwoName, saved.playerTwoScore)
                    )
                } else {
                    s.players
                },
                currentPlayer = saved.currentPlayerIndex.coerceIn(0, 1),
                turnGate = saved.isDuel
            )
        }
        app.settingsRepository.clearSavedGame()
    }

    // ------------------------------------------------------------------
    // Timer
    // ------------------------------------------------------------------

    private fun startTimer() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val s = _state.value
                if (s.status != GameStatus.PLAYING || s.level.timeLimitSec <= 0) continue
                if (s.freezeSecondsLeft > 0) {
                    _state.update { it.copy(freezeSecondsLeft = it.freezeSecondsLeft - 1) }
                    continue
                }
                val next = s.timeLeft - 1
                if (next <= 0) {
                    onTimeUp()
                } else {
                    _state.update { it.copy(timeLeft = next) }
                }
            }
        }
    }

    private fun onTimeUp() {
        if (_state.value.isDuel) {
            finishDuel()
        } else {
            _state.update { it.copy(status = GameStatus.LOST) }
        }
    }

    // ------------------------------------------------------------------
    // Card flipping
    // ------------------------------------------------------------------

    fun flipCard(cardId: Int) {
        val s = _state.value
        if (s.status != GameStatus.PLAYING || resolving || s.turnGate) return
        val card = s.cards.firstOrNull { it.id == cardId } ?: return
        if (card.isMatched || card.isFaceUp) return

        val openCards = s.cards.filter { it.isFaceUp && !it.isMatched }
        if (openCards.size >= 2) return

        sound.play(SoundEvent.FLIP)
        updateCard(cardId) { it.copy(isFaceUp = true) }

        if (openCards.isEmpty()) return

        // This is the second card of the move.
        resolving = true
        val first = openCards.first()
        _state.update { it.copy(movesUsed = it.movesUsed + 1) }

        viewModelScope.launch {
            delay(450)
            val second = _state.value.cards.first { it.id == cardId }
            if (first.pairId == second.pairId) {
                onMatch(first.cardId(), second.cardId())
            } else {
                onMismatch(first.cardId(), second.cardId())
            }
            resolving = false
            checkMoveLimit()
        }
    }

    private fun UiCard.cardId() = id

    private fun updateCard(cardId: Int, transform: (UiCard) -> UiCard) {
        _state.update { s ->
            s.copy(cards = s.cards.map { if (it.id == cardId) transform(it) else it })
        }
    }

    private suspend fun onMatch(firstId: Int, secondId: Int) {
        sound.play(SoundEvent.MATCH)
        val isDuel = _state.value.isDuel
        _state.update { s ->
            s.copy(
                cards = s.cards.map {
                    when (it.id) {
                        firstId, secondId -> it.copy(isMatched = true, isFaceUp = true, matchTick = it.matchTick + 1)
                        else -> it
                    }
                },
                score = if (isDuel) s.score else s.score + 100,
                players = if (isDuel) {
                    s.players.mapIndexed { index, player ->
                        if (index == s.currentPlayer) player.copy(score = player.score + 100) else player
                    }
                } else {
                    s.players
                }
            )
        }
        tryUnlock(AchievementDef.FIRST_MATCH)

        val s = _state.value
        if (s.matchedPairs == s.totalPairs) {
            if (s.isDuel) finishDuel() else onLevelWon()
        }
    }

    private suspend fun onMismatch(firstId: Int, secondId: Int) {
        sound.play(SoundEvent.MISMATCH)
        _state.update { s ->
            s.copy(
                cards = s.cards.map {
                    when (it.id) {
                        firstId, secondId -> it.copy(mismatchTick = it.mismatchTick + 1)
                        else -> it
                    }
                }
            )
        }
        delay(600)
        _state.update { s ->
            s.copy(
                cards = s.cards.map {
                    when (it.id) {
                        firstId, secondId -> it.copy(isFaceUp = false, mismatchTick = it.mismatchTick)
                        else -> it
                    }
                },
                players = if (s.isDuel) s.players else s.players,
                currentPlayer = if (s.isDuel) 1 - s.currentPlayer else s.currentPlayer,
                turnGate = s.isDuel
            )
        }
    }

    private fun checkMoveLimit() {
        val s = _state.value
        if (s.status == GameStatus.PLAYING && s.movesUsed >= s.movesLimit && s.matchedPairs < s.totalPairs) {
            _state.update { it.copy(status = GameStatus.LOST) }
        }
    }

    fun startTurn() {
        _state.update { it.copy(turnGate = false) }
    }

    // ------------------------------------------------------------------
    // Level finished: scoring, stars, coins, achievements
    // ------------------------------------------------------------------

    private suspend fun onLevelWon() {
        val s = _state.value
        val stars = s.starsSoFar
        val timeBonus = s.timeLeft * 5
        val finalScore = s.score + timeBonus

        val progressCoins = if (isDaily) 0 else {
            app.levelProgressRepository.recordResult(level, stars, finalScore)
        }
        val dailyCoins = if (isDaily) app.dailyRepository.completeToday() else 0
        val coins = progressCoins + dailyCoins

        app.profileRepository.addCoins(coins)

        // One-off achievements that need info from this exact win.
        if (isDaily && dailyCoins > 0) tryUnlock(AchievementDef.DAILY_CHAMPION)
        if (level.timeLimitSec > 0 && s.timeLeft * 100 / level.timeLimitSec >= 60) {
            tryUnlock(AchievementDef.SPEED_MASTER)
        }
        if (level.timeLimitSec > 0 && s.timeLeft * 100 / level.timeLimitSec >= 80) {
            tryUnlock(AchievementDef.SPEED_DEMON)
        }
        // Everything else (stars, levels, coins, streaks, purchases...)
        // is checked from one fresh stats snapshot.
        if (app.achievementRepository.checkAll() > 0) {
            sound.play(SoundEvent.ACHIEVEMENT)
        }

        _state.update {
            it.copy(
                status = GameStatus.WON,
                earnedStars = stars,
                earnedCoins = coins,
                timeBonus = timeBonus,
                score = finalScore
            )
        }
        app.settingsRepository.clearSavedGame()
        sound.play(SoundEvent.VICTORY)
        if (coins > 0) sound.play(SoundEvent.COIN)
    }

    private fun finishDuel() {
        _state.update { it.copy(status = GameStatus.WON, earnedStars = 0, earnedCoins = 0) }
        sound.play(SoundEvent.VICTORY)
        viewModelScope.launch {
            app.profileRepository.incrementDuelMatches()
            if (app.achievementRepository.checkAll() > 0) {
                sound.play(SoundEvent.ACHIEVEMENT)
            }
        }
    }

    // ------------------------------------------------------------------
    // Power-ups (Part 6)
    // ------------------------------------------------------------------

    fun usePowerUp(powerUp: PowerUp) {
        viewModelScope.launch {
            // Second Chance is spent from the failure screen, not mid-level.
            if (powerUp == PowerUp.SECOND_CHANCE && _state.value.status != GameStatus.LOST) return@launch
            if (powerUp != PowerUp.SECOND_CHANCE && _state.value.status != GameStatus.PLAYING) return@launch

            val consumed = app.powerupRepository.consume(powerUp)
            if (!consumed) return@launch
            sound.play(SoundEvent.POWERUP)
            app.profileRepository.incrementPowerupsUsed()
            viewModelScope.launch { app.achievementRepository.checkAll() }

            when (powerUp) {
                PowerUp.PEEK_POWER -> {
                    _state.update { it.copy(peekActive = true) }
                    delay(3000)
                    _state.update { it.copy(peekActive = false) }
                }
                PowerUp.PAIR_FINDER -> {
                    val hint = _state.value.cards
                        .filter { !it.isMatched }
                        .groupBy { it.pairId }
                        .entries.firstOrNull { it.value.size == 2 }?.key
                    _state.update { it.copy(hintPairId = hint) }
                    delay(3000)
                    _state.update { it.copy(hintPairId = null) }
                }
                PowerUp.SHUFFLE_POWER -> _state.update { s ->
                    val indices = s.cards.withIndex().filter { !it.value.isMatched }.map { it.index }
                    val shuffled = indices.map { s.cards[it] }.shuffled()
                    val newCards = s.cards.toMutableList()
                    indices.forEachIndexed { i, cardIndex -> newCards[cardIndex] = shuffled[i].copy(isFaceUp = false) }
                    s.copy(cards = newCards)
                }
                PowerUp.TIME_FREEZE -> _state.update { it.copy(freezeSecondsLeft = it.freezeSecondsLeft + 8) }
                PowerUp.EXTRA_MOVES -> _state.update { it.copy(movesLimit = it.movesLimit + 5) }
                PowerUp.SECOND_CHANCE -> reviveAfterFailure()
            }
        }
    }

    private fun reviveAfterFailure() {
        if (_state.value.secondChanceUsed) return
        _state.update { s ->
            s.copy(
                status = GameStatus.PLAYING,
                timeLeft = maxOf(10, s.level.timeLimitSec / 3),
                secondChanceUsed = true,
                movesLimit = maxOf(s.movesLimit, s.movesUsed + 5)
            )
        }
    }

    // ------------------------------------------------------------------
    // Pause / resume / restart / quit (Part 11)
    // ------------------------------------------------------------------

    fun pause() {
        if (_state.value.status != GameStatus.PLAYING) return
        _state.update { it.copy(status = GameStatus.PAUSED) }
        saveSnapshot()
    }

    fun resume() {
        if (_state.value.status == GameStatus.PAUSED) {
            _state.update { it.copy(status = GameStatus.PLAYING) }
        }
    }

    fun restart() {
        _state.value = initialState()
    }

    fun quitWithoutSaving() {
        viewModelScope.launch { app.settingsRepository.clearSavedGame() }
    }

    private fun saveSnapshot() {
        val s = _state.value
        if (s.status == GameStatus.WON) return
        val saved = SavedGame(
            levelNumber = levelNumber,
            isDuel = isDuel,
            movesUsed = s.movesUsed,
            timeLeft = s.timeLeft,
            score = s.score,
            matchedPairIds = s.cards.filter { it.isMatched }.map { it.pairId }.distinct(),
            playerOneName = s.players.getOrNull(0)?.name ?: "Player 1",
            playerTwoName = s.players.getOrNull(1)?.name ?: "Player 2",
            playerOneScore = s.players.getOrNull(0)?.score ?: 0,
            playerTwoScore = s.players.getOrNull(1)?.score ?: 0,
            currentPlayerIndex = s.currentPlayer
        )
        viewModelScope.launch { app.settingsRepository.saveGame(saved.toJson()) }
    }

    private suspend fun tryUnlock(def: AchievementDef) {
        if (app.achievementRepository.unlock(def)) {
            sound.play(SoundEvent.ACHIEVEMENT)
        }
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }
}
