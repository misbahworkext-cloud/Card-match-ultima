package com.ultima.matchcard.ui.difficulty

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.model.Difficulty

/**
 * First-launch difficulty selection (Part 4): each option explains
 * exactly what changes before the player commits. The choice is saved
 * to the profile and can be changed later in Settings without losing
 * progress.
 */
@Composable
fun DifficultyScreen(onConfirmed: () -> Unit) {
    val viewModel: DifficultyViewModel = viewModel()
    val selected by viewModel.selected.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                text = "Choose your challenge",
                style = MaterialTheme.typography.headlineMedium,
                color = UltimaColors.TextOnDark
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "This decides where you start. You can change it anytime in Settings - your progress is always kept.",
                style = MaterialTheme.typography.bodyMedium,
                color = UltimaColors.TextMuted
            )
            Spacer(Modifier.height(20.dp))

            Difficulty.entries.forEach { difficulty ->
                DifficultyCard(
                    difficulty = difficulty,
                    isSelected = selected == difficulty,
                    onClick = { viewModel.select(difficulty) }
                )
                Spacer(Modifier.height(14.dp))
            }

            Spacer(Modifier.height(10.dp))
            UltimaButton(
                text = if (selected == null) "Select a difficulty" else "Start with ${selected!!.displayName}",
                onClick = { viewModel.confirm(onConfirmed) },
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun DifficultyCard(
    difficulty: Difficulty,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) UltimaColors.Amber else Color.Transparent,
        label = "difficultyCardBorder"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(UltimaColors.SurfaceRaised)
            .border(2.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = difficulty.displayName,
                style = MaterialTheme.typography.headlineSmall,
                color = UltimaColors.TextOnDark,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selected",
                    tint = UltimaColors.Amber
                )
            }
        }
        Text(
            text = difficulty.shortDescription,
            style = MaterialTheme.typography.bodyMedium,
            color = UltimaColors.TextMuted
        )
        Spacer(Modifier.height(10.dp))
        difficulty.detailPoints.forEach { point ->
            Text(
                text = "•  $point",
                style = MaterialTheme.typography.bodyMedium,
                color = UltimaColors.TextOnDark
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}
