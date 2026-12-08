package com.ultima.matchcard.ui.achievements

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.model.AchievementCategory
import com.ultima.matchcard.core.model.AchievementDef
import java.util.concurrent.TimeUnit

private enum class BadgeFilter(val label: String) {
    ALL("All"),
    UNLOCKED("Unlocked"),
    LOCKED("Locked")
}

/**
 * Achievements (Part 9): the badge collection grouped into category
 * sections, with All/Unlocked/Locked filters, live progress bars and
 * one-time coin rewards.
 */
@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val viewModel: AchievementsViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(BadgeFilter.ALL) }

    val unlockedCount = state.unlockedAtMillis.count { it.value != null }
    val totalCount = AchievementDef.entries.size

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Achievements",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "$unlockedCount of $totalCount badges earned",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                UltimaBackButton(onBack)
            }
            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { unlockedCount.toFloat() / totalCount.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = UltimaColors.Amber,
                trackColor = UltimaColors.SurfaceDark
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeFilter.entries.forEach { option ->
                    FilterPill(
                        label = option.label,
                        selected = filter == option,
                        onClick = { filter = option }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AchievementCategory.entries.forEach { category ->
                    val badges = AchievementDef.entries
                        .filter { it.category == category }
                        .filter {
                            val unlocked = state.unlockedAtMillis[it.name] != null
                            when (filter) {
                                BadgeFilter.ALL -> true
                                BadgeFilter.UNLOCKED -> unlocked
                                BadgeFilter.LOCKED -> !unlocked
                            }
                        }
                    if (badges.isNotEmpty()) {
                        categorySection(category, badges, state, viewModel)
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

/** One category header followed by its badge cards. */
private fun LazyListScope.categorySection(
    category: AchievementCategory,
    badges: List<AchievementDef>,
    state: AchievementsUiState,
    viewModel: AchievementsViewModel
) {
    val unlockedInSection = badges.count { state.unlockedAtMillis[it.name] != null }
    item(key = "header-${category.name}") {
        Text(
            text = "${category.label}  ·  $unlockedInSection/${badges.size}",
            style = MaterialTheme.typography.titleMedium,
            color = UltimaColors.Amber,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
    items(badges.size, key = { badges[it].name }) { index ->
        BadgeCard(
            def = badges[index],
            unlockedMillis = state.unlockedAtMillis[badges[index].name],
            progress = viewModel.progressValue(badges[index], state.counters)
        )
    }
}

@Composable
private fun BadgeCard(
    def: AchievementDef,
    unlockedMillis: Long?,
    progress: Int?
) {
    val unlocked = unlockedMillis != null
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (unlocked) UltimaColors.SurfaceRaised else UltimaColors.SurfaceDark,
        modifier = Modifier.alpha(if (unlocked) 1f else 0.82f)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (unlocked) {
                            Brush.linearGradient(
                                listOf(
                                    UltimaColors.Amber.copy(alpha = 0.25f),
                                    UltimaColors.PinkAccent.copy(alpha = 0.18f)
                                )
                            )
                        } else {
                            Brush.linearGradient(
                                listOf(UltimaColors.SurfaceDark, UltimaColors.SurfaceDark)
                            )
                        }
                    )
            ) {
                if (unlocked) {
                    Text(text = def.icon, fontSize = 26.sp)
                } else {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "${def.displayName} locked",
                        tint = UltimaColors.TextMuted
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = def.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) UltimaColors.Amber else UltimaColors.TextOnDark
                )
                Text(
                    text = def.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = UltimaColors.TextMuted
                )
                if (progress != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = {
                                (progress.toFloat() / def.target.toFloat()).coerceIn(0f, 1f)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (unlocked) UltimaColors.Success else UltimaColors.Sky,
                            trackColor = UltimaColors.SurfaceDark
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${progress.coerceAtMost(def.target)} / ${def.target}",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltimaColors.TextMuted
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (unlocked) {
                        val days = TimeUnit.MILLISECONDS.toDays(
                            System.currentTimeMillis() - (unlockedMillis ?: 0)
                        )
                        if (days <= 0) "Unlocked today" else "Unlocked $days day(s) ago"
                    } else {
                        "Reward: ${def.coinReward} coins"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (unlocked) UltimaColors.Success else UltimaColors.Amber
                )
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) UltimaColors.PurplePrimary else UltimaColors.SurfaceDark,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .then(
                if (selected) {
                    Modifier.border(1.dp, UltimaColors.Amber, RoundedCornerShape(50))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) UltimaColors.TextOnDark else UltimaColors.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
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
