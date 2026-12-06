package com.ultima.matchcard.ui.welcome

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ultima.matchcard.core.designsystem.MascotAvatar
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.designsystem.components.UltimaButton
import com.ultima.matchcard.core.model.Mascot

/**
 * Welcome / onboarding screen: introduces the mascot cast and
 * leads into difficulty selection.
 */
@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome to",
                style = MaterialTheme.typography.titleLarge,
                color = UltimaColors.TextMuted
            )
            Text(
                text = "MATCH CARD: ULTIMA",
                style = MaterialTheme.typography.displayMedium,
                color = UltimaColors.TextOnDark,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Six playful friends are hiding behind the cards. " +
                    "Flip, find the pairs, and become the Ultima memory master!",
                style = MaterialTheme.typography.bodyLarge,
                color = UltimaColors.TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = UltimaColors.SurfaceRaised.copy(alpha = 0.6f)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Meet the cast",
                        style = MaterialTheme.typography.labelLarge,
                        color = UltimaColors.TextMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(Mascot.entries.toList()) { mascot ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                MascotAvatar(mascot, size = 64.dp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = mascot.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = UltimaColors.TextOnDark
                                )
                                Text(
                                    text = mascot.personality,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UltimaColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            UltimaButton(
                text = "Get Started",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(64.dp))
        }
    }
}
