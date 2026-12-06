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
import androidx.compose.material.icons.filled.Face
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

/**
 * Home screen (Part 7): profile, coin balance and the complete main menu.
 * Every button navigates to a real screen.
 */
@Composable
fun HomeScreen(
    onPlay: () -> Unit,
    onContinue: (Int) -> Unit,
    onDuelSetup: () -> Unit,
    onDaily: () -> Unit,
    onShop: () -> Unit,
    onAchievements: () -> Unit,
    onLeaderboard: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: HomeViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // --- Header: profile + coins ---
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onProfile)
                        .padding(4.dp)
                ) {
                    MascotAvatar(state.difficulty?.let { Mascot.PUFF } ?: Mascot.PUFF, size = 44.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.nickname,
                            style = MaterialTheme.typography.titleMedium,
                            color = UltimaColors.TextOnDark
                        )
                        Text(
                            text = state.difficulty?.let { "${it.displayName} · ${state.completedLevels} levels done" }
                                ?: "Choose difficulty in Settings",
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
                    text = if (state.hasSavedRun) "Continue Game (saved)" else "Continue Game - Level ${state.continueLevel}",
                    leadingIcon = Icons.Filled.PlayArrow,
                    onClick = { onContinue(state.continueLevel) }
                )
                Spacer(Modifier.height(12.dp))
                UltimaButton(
                    text = "Single Player - Level Map",
                    leadingIcon = Icons.Filled.Star,
                    onClick = onPlay,
                    container = UltimaColors.Mint
                )
                Spacer(Modifier.height(12.dp))
                UltimaTonalButton(
                    text = "Two Player (pass & play)",
                    onClick = onDuelSetup,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                MenuGrid(
                    onDaily = onDaily,
                    onShop = onShop,
                    onAchievements = onAchievements,
                    onLeaderboard = onLeaderboard,
                    onProfile = onProfile,
                    onSettings = onSettings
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
    onProfile: () -> Unit,
    onSettings: () -> Unit
) {
    val rows = listOf(
        listOf(
            MenuTileData("Daily", Icons.Filled.DateRange, onDaily),
            MenuTileData("Shop", Icons.Filled.ShoppingCart, onShop),
            MenuTileData("Awards", Icons.Filled.Face, onAchievements)
        ),
        listOf(
            MenuTileData("Ranks", Icons.Filled.List, onLeaderboard),
            MenuTileData("Profile", Icons.Filled.Person, onProfile),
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
