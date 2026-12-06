package com.ultima.matchcard.ui.shop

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.CoinBadge
import com.ultima.matchcard.core.designsystem.components.UltimaTonalButton
import com.ultima.matchcard.core.model.PowerUp

/**
 * The power-up shop (Part 6): six power-ups, each with icon, description,
 * price, owned quantity and a working purchase button. Coins are validated
 * before any purchase succeeds.
 */
@Composable
fun ShopScreen(onBack: () -> Unit) {
    val viewModel: ShopViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }

    Scaffold(containerColor = androidx.compose.ui.graphics.Color.Transparent, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
        ) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Power-up Shop",
                            style = MaterialTheme.typography.headlineMedium,
                            color = UltimaColors.TextOnDark
                        )
                        Text(
                            text = "Virtual coins only - nothing here costs real money.",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltimaColors.TextMuted
                        )
                    }
                    CoinBadge(coins = state.coins)
                    Spacer(Modifier.padding(4.dp))
                    UltimaTonalButton(text = "Back", onClick = onBack)
                }
                Spacer(Modifier.height(14.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(PowerUp.entries.toList()) { powerUp ->
                        val qty = state.quantities[powerUp.name] ?: 0
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = UltimaColors.SurfaceRaised
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = powerUp.iconEmoji, style = MaterialTheme.typography.displayMedium)
                                Spacer(Modifier.padding(6.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = powerUp.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = UltimaColors.TextOnDark
                                    )
                                    Text(
                                        text = powerUp.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = UltimaColors.TextMuted
                                    )
                                    Text(
                                        text = "Owned: $qty",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = UltimaColors.Amber
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    UltimaTonalButton(
                                        text = "${powerUp.price} coins",
                                        onClick = { viewModel.buy(powerUp) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
