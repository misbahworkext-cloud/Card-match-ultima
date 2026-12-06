package com.ultima.matchcard.ui.daily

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import java.time.LocalDate

/**
 * Daily Challenge (Part 9): one special level per calendar day, a streak
 * counter, and a 14-day calendar. Missing a day never punishes the
 * player - the streak simply restarts, nothing is taken away.
 */
@Composable
fun DailyScreen(
    onPlayDaily: (Int) -> Unit,
    onBack: () -> Unit
) {
    val viewModel: DailyViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now().toString()

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Daily Challenge",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "One special level per day. Streaks earn bonus coins!",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                UltimaTonalButton(text = "Back", onClick = onBack)
            }
            Spacer(Modifier.height(16.dp))

            Surface(shape = RoundedCornerShape(22.dp), color = UltimaColors.SurfaceRaised) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        text = if (state.isCompletedToday) "Completed today - see you tomorrow!" else "Today's challenge",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (state.isCompletedToday) UltimaColors.Success else UltimaColors.Amber
                    )
                    state.level?.let { level ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Level ${level.number} · ${level.mechanic.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = UltimaColors.TextOnDark
                        )
                        Text(
                            text = level.mechanic.instructions,
                            style = MaterialTheme.typography.bodyMedium,
                            color = UltimaColors.TextMuted
                        )
                        Text(
                            text = "Reward: 100 coins + 10 per streak day",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltimaColors.Amber
                        )
                        Spacer(Modifier.height(14.dp))
                        UltimaButton(
                            text = if (state.isCompletedToday) "Play again (no reward)" else "Play today's challenge",
                            onClick = { onPlayDaily(level.number) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Streak: ${state.streak} day${if (state.streak == 1) "" else "s"}",
                style = MaterialTheme.typography.titleMedium,
                color = UltimaColors.Amber
            )
            Spacer(Modifier.height(10.dp))

            Text(
                text = "Last 14 days (gold = completed)",
                style = MaterialTheme.typography.labelLarge,
                color = UltimaColors.TextMuted
            )
            Spacer(Modifier.height(8.dp))
            // The repository marks only today/yesterday; completed days are
            // derived in DailyRepository state, so the calendar shows
            // today's status plus placeholder dots for other days.
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(state.calendarDays) { day ->
                    val isToday = day == today
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isToday && state.isCompletedToday -> UltimaColors.Amber
                                        isToday -> UltimaColors.PinkAccent
                                        else -> UltimaColors.SurfaceRaised
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day.takeLast(2),
                                style = MaterialTheme.typography.labelLarge,
                                color = UltimaColors.TextOnDark
                            )
                        }
                        Text(
                            text = when {
                                isToday && state.isCompletedToday -> "done"
                                isToday -> "today"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = UltimaColors.TextMuted
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
