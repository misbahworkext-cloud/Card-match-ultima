package com.ultima.matchcard.ui.splash

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ultima.matchcard.core.designsystem.MascotAvatar
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.model.Mascot
import kotlinx.coroutines.delay

/**
 * Splash screen: the game logo, a bouncing mascot welcome line,
 * then automatic hand-off to the Welcome screen.
 */
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1800)
        onTimeout()
    }

    val transition = rememberInfiniteTransition(label = "splashBounce")
    val bounce by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "splashBounceScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(UltimaColors.BackgroundGradient)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Logo: two overlapping mini cards with the mascots peeking out
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(bounce)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(UltimaColors.ButtonGradient)),
                contentAlignment = Alignment.Center
            ) {
                Row {
                    MascotAvatar(Mascot.BOLT, size = 56.dp)
                    MascotAvatar(Mascot.NANA, size = 56.dp)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "MATCH CARD",
                style = MaterialTheme.typography.displayMedium,
                color = UltimaColors.TextOnDark
            )
            Text(
                text = "ULTIMA",
                style = MaterialTheme.typography.displayLarge,
                color = UltimaColors.Amber
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Match the mascots. Master your memory.",
                style = MaterialTheme.typography.bodyLarge,
                color = UltimaColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}
