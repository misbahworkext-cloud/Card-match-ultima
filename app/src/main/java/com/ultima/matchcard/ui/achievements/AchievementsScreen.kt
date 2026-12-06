package com.ultima.matchcard.ui.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import com.ultima.matchcard.core.model.AchievementDef
import java.util.concurrent.TimeUnit

/**
 * Achievements (Part 9): the badge collection with clear locked and
 * unlocked states. Unlocked badges pay their coin reward exactly once.
 */
@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val viewModel: AchievementsViewModel = viewModel()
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
                        text = "Achievements",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    val unlockedCount = state.unlockedAtMillis.count { it.value != null }
                    Text(
                        text = "$unlockedCount of ${AchievementDef.entries.size} unlocked",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                UltimaTonalButton(text = "Back", onClick = onBack)
            }
            Spacer(Modifier.height(14.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(AchievementDef.entries.toList()) { def ->
                    val unlockedMillis = state.unlockedAtMillis[def.name]
                    val unlocked = unlockedMillis != null
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (unlocked) UltimaColors.SurfaceRaised else UltimaColors.SurfaceDark
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (unlocked) "🏅" else "",
                                style = MaterialTheme.typography.displayMedium
                            )
                            if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = UltimaColors.TextMuted
                                )
                            }
                            Spacer(Modifier.padding(6.dp))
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
                                Text(
                                    text = if (unlocked) {
                                        val days = TimeUnit.MILLISECONDS.toDays(
                                            System.currentTimeMillis() - unlockedMillis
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
            }
        }
    }
}
