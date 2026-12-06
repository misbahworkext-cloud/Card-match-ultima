package com.ultima.matchcard.ui.duel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton

/**
 * Two Player setup (Part 3.2): both players type a display name and pick
 * a board size. The match is pass-and-play on one device.
 */
@Composable
fun DuelSetupScreen(
    onStart: (playerOne: String, playerTwo: String, levelNumber: Int) -> Unit,
    onBack: () -> Unit
) {
    var playerOne by rememberSaveable { mutableStateOf("Player 1") }
    var playerTwo by rememberSaveable { mutableStateOf("Player 2") }
    var selectedLevel by remember { mutableStateOf(15) }

    val sizes = listOf(
        5 to "Quick (8 cards)",
        15 to "Standard (10 cards)",
        35 to "Marathon (12-14 cards)"
    )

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
                        text = "Two Player",
                        style = MaterialTheme.typography.headlineMedium,
                        color = UltimaColors.TextOnDark
                    )
                    Text(
                        text = "Pass and play on one device. Correct match = points + another turn. Wrong match = pass the device!",
                        style = MaterialTheme.typography.labelSmall,
                        color = UltimaColors.TextMuted
                    )
                }
                UltimaTonalButton(text = "Back", onClick = onBack)
            }
            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = playerOne,
                onValueChange = { playerOne = it },
                label = { Text("Player 1 name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = UltimaColors.TextOnDark,
                    unfocusedTextColor = UltimaColors.TextOnDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = playerTwo,
                onValueChange = { playerTwo = it },
                label = { Text("Player 2 name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = UltimaColors.TextOnDark,
                    unfocusedTextColor = UltimaColors.TextOnDark
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(18.dp))
            Text(
                text = "Board size",
                style = MaterialTheme.typography.titleMedium,
                color = UltimaColors.TextOnDark
            )
            Spacer(Modifier.height(8.dp))
            sizes.forEach { (level, label) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedLevel == level) UltimaColors.PurpleDeep else UltimaColors.SurfaceRaised,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedLevel = level }
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = UltimaColors.TextOnDark,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            UltimaButton(
                text = "Start match",
                onClick = {
                    onStart(
                        playerOne.trim().ifEmpty { "Player 1" },
                        playerTwo.trim().ifEmpty { "Player 2" },
                        selectedLevel
                    )
                }
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
