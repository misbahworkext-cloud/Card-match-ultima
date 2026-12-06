package com.ultima.matchcard.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.MascotAvatar
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.CoinBadge
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import com.ultima.matchcard.core.model.Mascot
import kotlinx.coroutines.launch

/**
 * Home screen (Part 7): profile, coin balance and the main menu.
 * Menu entries whose screens arrive in later stages show an honest
 * "arrives in Stage X" message instead of pretending to work.
 */
@Composable
fun HomeScreen() {
    val viewModel: HomeViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showStageMessage: (String, Int) -> Unit = { feature, stage ->
        scope.launch {
            snackbarHostState.showSnackbar("$feature arrives in Stage $stage of our build plan.")
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // --- Header: profile + coins ---
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MascotAvatar(Mascot.PUFF, size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.nickname,
                            style = MaterialTheme.typography.titleMedium,
                            color = UltimaColors.TextOnDark
                        )
                        Text(
                            text = state.difficulty?.let { "${it.displayName} · starts Level ${it.startLevel}" }
                                ?: "Difficulty not chosen yet",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltimaColors.TextMuted
                        )
                    }
                    CoinBadge(coins = state.coins)
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "MATCH CARD: ULTIMA",
                    style = MaterialTheme.typography.headlineMedium,
                    color = UltimaColors.Amber
                )
                Spacer(Modifier.height(18.dp))

                UltimaButton(
                    text = "Continue Game",
                    leadingIcon = Icons.Filled.PlayArrow,
                    onClick = { showStageMessage("Continue Game", 1) }
                )
                Spacer(Modifier.height(12.dp))
                UltimaButton(
                    text = "Single Player",
                    leadingIcon = Icons.Filled.Star,
                    onClick = { showStageMessage("Single Player levels", 1) },
                    container = UltimaColors.Mint
                )
                Spacer(Modifier.height(12.dp))
                UltimaTonalButton(
                    text = "Two Player (pass & play)",
                    onClick = { showStageMessage("Two Player mode", 2) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))

                MenuGrid(
                    onDaily = { showStageMessage("Daily Challenge", 4) },
                    onShop = { showStageMessage("Power-up Shop", 3) },
                    onAchievements = { showStageMessage("Achievements", 4) },
                    onLeaderboard = { showStageMessage("Leaderboards", 6) },
                    onSettings = { showStageMessage("Settings", 5) }
                )

                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun MenuGrid(
    onDaily: () -> Unit,
    onShop: () -> Unit,
    onAchievements: () -> Unit,
    onLeaderboard: () -> Unit,
    onSettings: () -> Unit
) {
    val rows = listOf(
        listOf(
            MenuTileData("Daily", Icons.Filled.DateRange, onDaily),
            MenuTileData("Shop", Icons.Filled.ShoppingCart, onShop),
            MenuTileData("Awards", Icons.Filled.Star, onAchievements)
        ),
        listOf(
            MenuTileData("Ranks", Icons.Filled.List, onLeaderboard),
            MenuTileData("Profile", Icons.Filled.Person, onLeaderboard),
            MenuTileData("Settings", Icons.Filled.Settings, onSettings)
        )
    )
    rows.forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            row.forEach { tile ->
                MenuTile(tile, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

private data class MenuTileData(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun MenuTile(tile: MenuTileData, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(UltimaColors.SurfaceRaised)
            .clickable(onClick = tile.onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = tile.icon, contentDescription = tile.label, tint = UltimaColors.TextOnDark)
        Spacer(Modifier.height(6.dp))
        Text(text = tile.label, style = MaterialTheme.typography.labelLarge, color = UltimaColors.TextOnDark)
    }
}
