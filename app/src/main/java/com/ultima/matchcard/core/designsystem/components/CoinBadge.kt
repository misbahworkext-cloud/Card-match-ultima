package com.ultima.matchcard.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ultima.matchcard.core.designsystem.UltimaColors

/** Small drawn coin + the player's balance. Coins are always visible (Part 6). */
@Composable
fun CoinBadge(coins: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(26.dp)) {
            drawCircle(Brush.linearGradient(UltimaColors.CoinGradient), radius = size.minDimension / 2f)
            drawCircle(
                Color(0xFFE8A13C).copy(alpha = 0.9f),
                radius = size.minDimension * 0.30f,
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = coins.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = UltimaColors.Amber
        )
    }
}

/**
 * Three-star rating display. A filled star means earned.
 * (Never rely on color alone: shape + count carry the meaning too.)
 */
@Composable
fun StarRating(stars: Int, modifier: Modifier = Modifier, total: Int = 3, starSize: Int = 18) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(total) { index ->
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = if (index < stars) "Star ${index + 1} earned" else "Star ${index + 1} not earned",
                tint = if (index < stars) UltimaColors.Amber else UltimaColors.TextMuted.copy(alpha = 0.35f),
                modifier = Modifier.size(starSize.dp)
            )
        }
    }
}
