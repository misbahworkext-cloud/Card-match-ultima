package com.ultima.matchcard.ui.leaderboard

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
import com.ultima.matchcard.core.designsystem.components.StarRating
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton

/**
 * Leaderboard (Part 13), offline edition: your personal best scores with
 * rank, level, stars and score. An honest banner explains that global
 * online leaderboards require a Firebase setup.
 */
@Composable
fun LeaderboardScreen(onBack: () -> Unit) {
    val viewModel: LeaderboardViewModel = viewModel()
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
                        text = "Leaderboard",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "Offline mode: your personal best scores.",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                UltimaTonalButton(text = "Back", onClick = onBack)
            }
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = UltimaColors.PurpleDeep.copy(alpha = 0.5f)
            ) {
                Text(
                    text = "Global online rankings need a Firebase project " +
                        "(free tier). The game works fully offline meanwhile.",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltimaColors.TextOnDark,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            if (state.rows.isEmpty()) {
                Text(
                    text = "Complete a level to enter your first score!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = UltimaColors.TextMuted
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.rows) { row ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = UltimaColors.SurfaceRaised
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${row.rank}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = UltimaColors.Amber,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Text(
                                    text = row.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = UltimaColors.TextOnDark,
                                    modifier = Modifier.weight(1f)
                                )
                                StarRating(stars = row.stars, starSize = 12)
                                Spacer(Modifier.padding(4.dp))
                                Text(
                                    text = "${row.score}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = UltimaColors.TextOnDark
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
