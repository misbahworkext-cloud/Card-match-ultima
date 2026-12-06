package com.ultima.matchcard.ui.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ultima.matchcard.core.designsystem.MascotAvatar
import com.ultima.matchcard.core.designsystem.UltimaColors
import com.ultima.matchcard.core.game.UiCard
import com.ultima.matchcard.core.model.CardContent

/**
 * One card with a smooth 3D-style flip. Two animation loops add the
 * "happy bounce" on a match and a "head shake" on a mismatch.
 */
@Composable
fun FlipCard(
    card: UiCard,
    faceUp: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (faceUp) 180f else 0f,
        animationSpec = tween(350),
        label = "cardFlip"
    )

    val shake = remember { Animatable(0f) }
    LaunchedEffect(card.mismatchTick) {
        if (card.mismatchTick > 0) {
            shake.animateTo(
                0f,
                keyframes {
                    durationMillis = 320
                    0f at 0 using LinearEasing
                    -14f at 80 using LinearEasing
                    14f at 160 using LinearEasing
                    -9f at 240 using LinearEasing
                    0f at 320 using LinearEasing
                }
            )
        }
    }

    val bounce = remember { Animatable(1f) }
    LaunchedEffect(card.matchTick) {
        if (card.matchTick > 0) {
            bounce.animateTo(1.16f, tween(140))
            bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(0.85f)
            .graphicsLayer {
                translationX = shake.value
                scaleX = bounce.value
                scaleY = bounce.value
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        // Card back (visible while face down)
        CardBack(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = rotation
                    alpha = if (rotation < 90f) 1f else 0f
                }
        )
        // Card face (pre-rotated 180° so it reads correctly when flipped)
        CardFace(
            content = card.content,
            matched = card.isMatched,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationY = 180f + rotation
                    alpha = if (rotation >= 90f) 1f else 0f
                }
        )
        if (highlighted) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .border(3.dp, UltimaColors.Amber, RoundedCornerShape(14.dp))
            )
        }
    }
}

@Composable
private fun CardBack(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(UltimaColors.PurpleDeep, UltimaColors.PurplePrimary))),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.84f)
                .clip(RoundedCornerShape(10.dp))
                .background(UltimaColors.SurfaceRaised.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "?",
                style = MaterialTheme.typography.displayMedium,
                color = UltimaColors.Amber
            )
        }
    }
}

@Composable
private fun CardFace(
    content: CardContent,
    matched: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (matched) Color(0xFF1F4D38) else UltimaColors.SurfaceRaised
            )
            .then(
                if (matched) {
                    Modifier.border(2.dp, UltimaColors.Success, RoundedCornerShape(14.dp))
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when (content) {
            is CardContent.MascotFace -> MascotAvatar(
                mascot = content.mascot,
                silhouette = content.silhouette,
                size = 72.dp
            )
            is CardContent.EmojiArt -> Text(
                text = content.emoji,
                fontSize = 34.sp,
                textAlign = TextAlign.Center
            )
            is CardContent.Word -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = content.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = UltimaColors.TextOnDark,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "tap its friend",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltimaColors.TextMuted
                )
            }
        }
    }
}

/** Lightweight celebratory confetti drawn on a Canvas (no assets). */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(2600, easing = LinearEasing))
    }
    val colors = listOf(
        UltimaColors.Amber, UltimaColors.PinkAccent, UltimaColors.Mint,
        UltimaColors.Sky, UltimaColors.PurplePrimary
    )
    androidx.compose.foundation.Canvas(modifier = modifier) {
        repeat(44) { i ->
            val seed = i * 97f
            val x = (seed * 7.3f) % size.width
            val lane = (seed % 10f) / 10f
            val y = progress.value * (size.height * (0.7f + lane * 0.9f)) - size.height * 0.15f
            if (y > -20f && y < size.height) {
                val w = 9f + (i % 3) * 5f
                rotate(degrees = progress.value * 540f + (seed % 360f)) {
                    drawRect(
                        color = colors[i % colors.size],
                        topLeft = Offset(x, y),
                        size = Size(w, w * 0.6f)
                    )
                }
            }
        }
    }
}
