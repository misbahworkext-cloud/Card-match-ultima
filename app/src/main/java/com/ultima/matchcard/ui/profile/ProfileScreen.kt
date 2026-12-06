package com.ultima.matchcard.ui.profile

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.MascotAvatar
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import com.ultima.matchcard.core.model.Mascot

/**
 * Profile screen (Part 13): change display name, pick a mascot avatar,
 * review stats. Only a nickname and avatar are stored - no personal data.
 */
@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val viewModel: ProfileViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var nameInput by remember(state.profile.nickname) { mutableStateOf(state.profile.nickname) }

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
                        text = "Profile",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "No personal information is stored - just a name and an avatar.",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                UltimaTonalButton(text = "Back", onClick = onBack)
            }
            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Display name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = UltimaColors.TextOnDark,
                    unfocusedTextColor = UltimaColors.TextOnDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            UltimaButton(text = "Save name", onClick = { viewModel.rename(nameInput) })

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Choose your avatar",
                style = MaterialTheme.typography.titleMedium,
                color = UltimaColors.TextOnDark
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Mascot.entries.take(3).forEach { mascot -> AvatarChip(mascot, state.profile.selectedMascot == mascot) { viewModel.selectMascot(mascot) } }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Mascot.entries.drop(3).forEach { mascot -> AvatarChip(mascot, state.profile.selectedMascot == mascot) { viewModel.selectMascot(mascot) } }
            }

            Spacer(Modifier.height(20.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = UltimaColors.SurfaceRaised) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                        text = "Your stats",
                        style = MaterialTheme.typography.titleMedium,
                        color = UltimaColors.Amber
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Coins: ${state.profile.coins}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "Levels completed: ${state.completedLevels}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "Stars earned: ${state.totalStars}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = UltimaColors.TextOnDark
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AvatarChip(mascot: Mascot, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(UltimaColors.SurfaceRaised)
            .border(
                width = 2.dp,
                color = if (selected) UltimaColors.Amber else UltimaColors.SurfaceRaised,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        MascotAvatar(mascot, size = 48.dp)
        Spacer(Modifier.height(4.dp))
        Text(
            text = mascot.displayName,
            style = MaterialTheme.typography.labelSmall,
            color = UltimaColors.TextOnDark
        )
    }
}
