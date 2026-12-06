package com.ultima.matchcard.ui.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import com.ultima.matchcard.core.model.Difficulty

/**
 * Settings (Part 14): independent music/SFX volumes, vibration and
 * animation toggles, difficulty change (progress is kept), privacy note,
 * and reset-progress with a confirmation dialog.
 */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                }
                UltimaTonalButton(text = "Back", onClick = onBack)
            }
            Spacer(Modifier.height(16.dp))

            SettingsCard(title = "Audio") {
                Text(
                    text = "Music volume: ${(state.settings.musicVolume * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UltimaColors.TextOnDark
                )
                Slider(
                    value = state.settings.musicVolume,
                    onValueChange = { viewModel.setMusicVolume(it) },
                    colors = SliderDefaults.colors(thumbColor = UltimaColors.Amber),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Sound effects: ${(state.settings.soundEffectsVolume * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UltimaColors.TextOnDark
                )
                Slider(
                    value = state.settings.soundEffectsVolume,
                    onValueChange = { viewModel.setSfxVolume(it) },
                    colors = SliderDefaults.colors(thumbColor = UltimaColors.Amber),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Tip: slide both to 0% for a fully muted game.",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltimaColors.TextMuted
                )
            }

            Spacer(Modifier.height(12.dp))
            SettingsCard(title = "Feel") {
                ToggleRow(
                    label = "Vibration",
                    checked = state.settings.vibrationEnabled,
                    onChange = { viewModel.setVibration(it) }
                )
                ToggleRow(
                    label = "Animations",
                    checked = state.settings.animationsEnabled,
                    onChange = { viewModel.setAnimations(it) }
                )
            }

            Spacer(Modifier.height(12.dp))
            SettingsCard(title = "Difficulty") {
                Text(
                    text = "Change anytime - your levels, stars and coins are kept.",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltimaColors.TextMuted
                )
                Spacer(Modifier.height(8.dp))
                Difficulty.entries.forEach { difficulty ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.setDifficulty(difficulty) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "${difficulty.displayName} (starts Level ${difficulty.startLevel})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (state.difficulty == difficulty) UltimaColors.Amber else UltimaColors.TextOnDark,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (state.difficulty == difficulty) "selected" else "tap to choose",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltimaColors.TextMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            SettingsCard(title = "Privacy") {
                Text(
                    text = "MATCH CARD: ULTIMA stores your progress only on this " +
                        "device. It collects no personal data and shows no ads. " +
                        "Online leaderboards (optional, needs your own Firebase " +
                        "project) would store only a nickname and a score.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = UltimaColors.TextOnDark
                )
            }

            Spacer(Modifier.height(12.dp))
            SettingsCard(title = "Danger zone") {
                UltimaTonalButton(
                    text = "Reset all progress",
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Deletes levels, stars, coins, power-ups, achievements " +
                        "and daily streak. This cannot be undone.",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltimaColors.Error
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset all progress?") },
            text = { Text("Everything you earned will be permanently deleted on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    viewModel.resetProgress()
                }) { Text("Yes, reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = UltimaColors.SurfaceRaised) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = UltimaColors.Amber
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = UltimaColors.TextOnDark,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = UltimaColors.Mint)
        )
    }
}
