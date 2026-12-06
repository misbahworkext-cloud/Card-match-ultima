package com.ultima.matchcard.ui.levels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.StarRating
import com.ultima.matchcard.core.model.LevelCatalog

/**
 * The level map (Part 7): all 100 levels with locked/unlocked states and
 * up to three stars each. Locked levels show a lock icon and number.
 */
@Composable
fun LevelSelectScreen(
    onOpenLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    val viewModel: LevelSelectViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Level Map",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "Difficulty: ${state.difficultyName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                Surface(shape = RoundedCornerShape(12.dp), color = UltimaColors.SurfaceRaised) {
                    Text(
                        text = "${state.totalStars} / ${LevelCatalog.TOTAL_LEVELS * 3} stars",
                        style = MaterialTheme.typography.labelLarge,
                        color = UltimaColors.Amber,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
                Spacer(Modifier.padding(4.dp))
                UltimaBackButton(onBack)
            }
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                LevelCatalog.all.forEach { level ->
                    val unlocked = level.number <= state.unlockedUpTo
                    item(
                        key = "level-${level.number}",
                        span = { if (level.number % 20 == 1) GridItemSpan(4) else GridItemSpan(1) }
                    ) {
                        if (level.number % 20 == 1) {
                            Column(Modifier.padding(top = 6.dp)) {
                                Text(
                                    text = "Level ${level.number}-${(level.number + 19).coerceAtMost(100)} · ${level.tierName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = UltimaColors.Amber
                                )
                                Text(
                                    text = "Featuring: ${level.mechanic.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UltimaColors.TextMuted
                                )
                            }
                        } else {
                            LevelCell(
                                number = level.number,
                                stars = state.starsByLevel[level.number] ?: 0,
                                unlocked = unlocked,
                                onClick = { if (unlocked) onOpenLevel(level.number) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelCell(
    number: Int,
    stars: Int,
    unlocked: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (unlocked) UltimaColors.SurfaceRaised else UltimaColors.SurfaceDark)
            .then(
                if (unlocked) {
                    Modifier.border(1.dp, UltimaColors.PurplePrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (unlocked) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = UltimaColors.TextOnDark
            )
            StarRating(stars = stars, starSize = 10)
        } else {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Level $number locked",
                tint = UltimaColors.TextMuted
            )
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = UltimaColors.TextMuted
            )
        }
    }
}

@Composable
private fun UltimaBackButton(onBack: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = UltimaColors.SurfaceRaised,
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onBack)
    ) {
        Text(
            text = "Back",
            style = MaterialTheme.typography.labelLarge,
            color = UltimaColors.TextOnDark,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}
