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
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.StarRating
import com.ultima.matchcard.core.model.LevelCatalog
import com.ultima.matchcard.core.model.LevelDefinition
import com.ultima.matchcard.core.model.Mechanic

private val TIER_STARTS = listOf(1, 11, 26, 51, 76)
private const val LEVELS_PER_TIER = 20

/**
 * The level map (Part 7): all 100 levels grouped into tier sections with
 * mechanic badges, locked/unlocked states, up to three stars each, and a
 * glowing "PLAY" marker on the next level to beat.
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
                        text = "Difficulty: ${state.difficultyName}  ·  Next up: Level ${state.unlockedUpTo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                Surface(shape = RoundedCornerShape(12.dp), color = UltimaColors.SurfaceRaised) {
                    Text(
                        text = "⭐ ${state.totalStars} / ${LevelCatalog.TOTAL_LEVELS * 3}",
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
                TIER_STARTS.forEach { tierStart ->
                    val tierEnd = (tierStart + LEVELS_PER_TIER - 1).coerceAtMost(LevelCatalog.TOTAL_LEVELS)
                    val tierLevels = (tierStart..tierEnd).map { LevelCatalog.level(it) }

                    item(
                        key = "tier-$tierStart",
                        span = { GridItemSpan(4) }
                    ) {
                        TierHeader(
                            firstLevel = tierLevels.first(),
                            levels = tierLevels,
                            starsByLevel = state.starsByLevel
                        )
                    }

                    items(
                        count = tierLevels.size,
                        key = { tierLevels[it].number }
                    ) { index ->
                        val level = tierLevels[index]
                        val unlocked = level.number <= state.unlockedUpTo
                        LevelCell(
                            number = level.number,
                            mechanicEmoji = level.mechanic.iconEmoji,
                            stars = state.starsByLevel[level.number] ?: 0,
                            unlocked = unlocked,
                            isNext = level.number == state.unlockedUpTo,
                            onClick = { if (unlocked) onOpenLevel(level.number) }
                        )
                    }
                }
                item(span = { GridItemSpan(4) }) { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

/** Section header for one tier: name, range, mechanic emojis and star total. */
@Composable
private fun TierHeader(
    firstLevel: LevelDefinition,
    levels: List<LevelDefinition>,
    starsByLevel: Map<Int, Int>
) {
    val tierStars = levels.sumOf { starsByLevel[it.number] ?: 0 }
    val maxStars = levels.size * 3
    val mechanics = levels.map { it.mechanic }.distinct()

    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = firstLevel.tierName,
                style = MaterialTheme.typography.titleMedium,
                color = UltimaColors.Amber,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "⭐ $tierStars/$maxStars",
                style = MaterialTheme.typography.labelSmall,
                color = UltimaColors.TextMuted
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Levels ${firstLevel.number}-${levels.last().number}",
                style = MaterialTheme.typography.labelSmall,
                color = UltimaColors.TextMuted,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = mechanics.joinToString("") { it.iconEmoji },
                style = MaterialTheme.typography.labelSmall,
                color = UltimaColors.TextMuted
            )
        }
    }
}

@Composable
private fun LevelCell(
    number: Int,
    mechanicEmoji: String,
    stars: Int,
    unlocked: Boolean,
    isNext: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(
                when {
                    isNext -> UltimaColors.SurfaceRaised
                    unlocked -> UltimaColors.SurfaceRaised.copy(alpha = 0.85f)
                    else -> UltimaColors.SurfaceDark
                }
            )
            .then(
                when {
                    isNext -> Modifier.border(2.dp, UltimaColors.Amber, shape)
                    unlocked -> Modifier.border(1.dp, UltimaColors.PurplePrimary.copy(alpha = 0.5f), shape)
                    else -> Modifier
                }
            )
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (unlocked) {
            Text(
                text = mechanicEmoji,
                fontSize = 13.sp,
                color = UltimaColors.TextMuted
            )
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isNext) UltimaColors.Amber else UltimaColors.TextOnDark
            )
            StarRating(stars = stars, starSize = 9)
            if (isNext) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = UltimaColors.Amber,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = "PLAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.BackgroundDark,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
            }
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
