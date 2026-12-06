package com.ultima.matchcard.ui.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.UltimaApplication
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.StarRating
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import com.ultima.matchcard.core.game.DuelPlayer
import com.ultima.matchcard.core.game.GameStatus
import com.ultima.matchcard.core.game.GameViewModel
import com.ultima.matchcard.core.model.PowerUp
import kotlinx.coroutines.launch

/**
 * The gameplay screen: instructions, timer, moves, score, star progress,
 * the card grid, and the six power-up buttons (Part 8). Overlays handle
 * pause, pass-and-play turn gates, and win/lose results.
 */
@Composable
fun GameScreen(
    onExitToHome: () -> Unit,
    onPlayNextLevel: (Int) -> Unit
) {
    val app = LocalContext.current.applicationContext as UltimaApplication
    val viewModel: GameViewModel = viewModel {
        GameViewModel(app, createSavedStateHandle())
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Save the run when Android stops the app (Part 11).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) viewModel.pause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(containerColor = Color.Transparent, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
        ) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                GameTopBar(
                    mechanicTitle = state.level.mechanic.title,
                    instructions = state.level.mechanic.instructions,
                    movesUsed = state.movesUsed,
                    movesLimit = state.movesLimit,
                    timeLeft = state.timeLeft,
                    timeLimit = state.level.timeLimitSec,
                    score = state.score,
                    starsSoFar = state.starsSoFar,
                    onPause = { viewModel.pause() }
                )

                Spacer(Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(state.level.cols),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.cards, key = { it.id }) { card ->
                        FlipCard(
                            card = card,
                            faceUp = card.isMatched || card.isFaceUp || state.peekActive,
                            highlighted = state.hintPairId != null && card.pairId == state.hintPairId && !card.isMatched,
                            onClick = { viewModel.flipCard(card.id) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                PowerupBar(
                    quantities = state.powerups,
                    playing = state.status == GameStatus.PLAYING,
                    onUse = { powerUp ->
                        if (powerUp == PowerUp.SECOND_CHANCE && state.status != GameStatus.LOST) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Second Chance is offered automatically after a failed level.")
                            }
                        } else {
                            viewModel.usePowerUp(powerUp)
                        }
                    }
                )
            }

            // Turn gate for pass-and-play privacy
            if (state.isDuel && state.turnGate && state.status == GameStatus.PLAYING) {
                TurnGateOverlay(
                    playerName = state.players.getOrNull(state.currentPlayer)?.name ?: "Player",
                    onReady = { viewModel.startTurn() }
                )
            }

            if (state.status == GameStatus.PAUSED) {
                PauseOverlay(
                    onResume = { viewModel.resume() },
                    onRestart = { viewModel.restart() },
                    onQuit = {
                        viewModel.quitWithoutSaving()
                        onExitToHome()
                    }
                )
            }

            when (state.status) {
                GameStatus.WON -> ResultOverlay(
                    won = true,
                    isDuel = state.isDuel,
                    players = state.players,
                    stars = state.earnedStars,
                    coins = state.earnedCoins,
                    score = state.score,
                    timeBonus = state.timeBonus,
                    isDaily = viewModel.isDaily,
                    hasNextLevel = !state.isDuel && !viewModel.isDaily && viewModel.levelNumber < 100,
                    secondChanceAvailable = false,
                    onNext = { onPlayNextLevel(viewModel.levelNumber + 1) },
                    onRetry = { viewModel.restart() },
                    onHome = onExitToHome,
                    onUseSecondChance = {}
                )
                GameStatus.LOST -> {
                    val secondChanceQty = state.powerups[PowerUp.SECOND_CHANCE.name] ?: 0
                    ResultOverlay(
                        won = false,
                        isDuel = state.isDuel,
                        players = state.players,
                        stars = 0,
                        coins = 0,
                        score = state.score,
                        timeBonus = 0,
                        isDaily = viewModel.isDaily,
                        hasNextLevel = false,
                        secondChanceAvailable = secondChanceQty > 0 && !state.secondChanceUsed,
                        onNext = {},
                        onRetry = { viewModel.restart() },
                        onHome = onExitToHome,
                        onUseSecondChance = { viewModel.usePowerUp(PowerUp.SECOND_CHANCE) }
                    )
                }
                else -> Unit
            }

            if (state.status == GameStatus.WON && !state.isDuel) {
                Confetti(modifier = Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun GameTopBar(
    mechanicTitle: String,
    instructions: String,
    movesUsed: Int,
    movesLimit: Int,
    timeLeft: Int,
    timeLimit: Int,
    score: Int,
    starsSoFar: Int,
    onPause: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = UltimaColors.SurfaceRaised.copy(alpha = 0.85f)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = mechanicTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = instructions,
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                Text(
                    text = "❚❚",
                    style = MaterialTheme.typography.titleLarge,
                    color = UltimaColors.TextOnDark,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPause)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (timeLimit > 0) "Time $timeLeft" else "Free play",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (timeLimit > 0 && timeLeft * 4 < timeLimit) UltimaColors.Error else UltimaColors.TextOnDark
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Moves $movesUsed/$movesLimit",
                    style = MaterialTheme.typography.titleMedium,
                    color = UltimaColors.TextOnDark
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Score $score",
                    style = MaterialTheme.typography.titleMedium,
                    color = UltimaColors.TextOnDark
                )
                Spacer(Modifier.weight(1f))
                StarRating(stars = starsSoFar, starSize = 14)
            }
        }
    }
}

@Composable
private fun PowerupBar(
    quantities: Map<String, Int>,
    playing: Boolean,
    onUse: (PowerUp) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = UltimaColors.SurfaceRaised.copy(alpha = 0.85f)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PowerUp.entries.forEach { powerUp ->
                val qty = quantities[powerUp.name] ?: 0
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = qty > 0 && (playing || powerUp == PowerUp.SECOND_CHANCE)) {
                            onUse(powerUp)
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = powerUp.iconEmoji,
                        fontSize = 22.sp,
                        color = if (qty > 0) Color.White else UltimaColors.TextMuted
                    )
                    Text(
                        text = "x$qty",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (qty > 0) UltimaColors.Amber else UltimaColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun TurnGateOverlay(playerName: String, onReady: () -> Unit) {
    OverlayContainer {
        Text(
            text = "Pass the device to",
            style = MaterialTheme.typography.titleLarge,
            color = UltimaColors.TextOnDark,
            textAlign = TextAlign.Center
        )
        Text(
            text = playerName,
            style = MaterialTheme.typography.displayMedium,
            color = UltimaColors.Amber
        )
        Spacer(Modifier.height(18.dp))
        UltimaButton(text = "I'm $playerName - Play", onClick = onReady)
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onQuit: () -> Unit
) {
    OverlayContainer {
        Text(
            text = "Paused",
            style = MaterialTheme.typography.headlineMedium,
            color = UltimaColors.TextOnDark
        )
        Spacer(Modifier.height(16.dp))
        UltimaButton(text = "Resume", onClick = onResume)
        Spacer(Modifier.height(10.dp))
        UltimaTonalButton(text = "Restart level", onClick = onRestart, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        UltimaTonalButton(text = "Save & quit to Home", onClick = onQuit, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun ResultOverlay(
    won: Boolean,
    isDuel: Boolean,
    players: List<DuelPlayer>,
    stars: Int,
    coins: Int,
    score: Int,
    timeBonus: Int,
    isDaily: Boolean,
    hasNextLevel: Boolean,
    secondChanceAvailable: Boolean,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onUseSecondChance: () -> Unit
) {
    OverlayContainer {
        if (won) {
            if (isDuel) {
                val p1 = players.getOrNull(0)
                val p2 = players.getOrNull(1)
                val winner = when {
                    p1 == null || p2 == null -> null
                    p1.score > p2.score -> p1.name
                    p2.score > p1.score -> p2.name
                    else -> null
                }
                Text(
                    text = winner?.let { "$it wins!" } ?: "It's a tie!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = UltimaColors.Amber
                )
                Spacer(Modifier.height(10.dp))
                players.forEach { player ->
                    Text(
                        text = "${player.name}: ${player.score} points",
                        style = MaterialTheme.typography.titleMedium,
                        color = UltimaColors.TextOnDark
                    )
                }
            } else {
                Text(
                    text = if (isDaily) "Daily Challenge complete!" else "Level Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = UltimaColors.Amber
                )
                Spacer(Modifier.height(10.dp))
                val starScale by animateFloatAsState(
                    targetValue = 1f,
                    animationSpec = tween(400),
                    label = "starPop"
                )
                StarRating(stars = stars, starSize = 34, modifier = Modifier.scale(starScale))
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Score: $score (includes +$timeBonus time bonus)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UltimaColors.TextOnDark
                )
                if (coins > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "+$coins coins",
                        style = MaterialTheme.typography.titleLarge,
                        color = UltimaColors.Amber
                    )
                }
                if (coins == 0 && !isDaily) {
                    Text(
                        text = "No new coins - replay and earn more stars!",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
            }
        } else {
            Text(
                text = "Level Failed",
                style = MaterialTheme.typography.headlineMedium,
                color = UltimaColors.Error
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Out of time or moves. Every try teaches you the board!",
                style = MaterialTheme.typography.bodyMedium,
                color = UltimaColors.TextMuted,
                textAlign = TextAlign.Center
            )
        }
        Spacer(Modifier.height(18.dp))
        if (won && hasNextLevel) {
            UltimaButton(text = "Next Level", onClick = onNext)
            Spacer(Modifier.height(10.dp))
        }
        if (!won && secondChanceAvailable) {
            UltimaButton(text = "Use Second Chance", onClick = onUseSecondChance, container = UltimaColors.PinkAccent)
            Spacer(Modifier.height(10.dp))
        }
        UltimaTonalButton(
            text = if (won) "Play again" else "Retry",
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        UltimaTonalButton(text = "Home", onClick = onHome, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun OverlayContainer(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = UltimaColors.SurfaceDark
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
            }
        }
    }
}
