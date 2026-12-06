package com.ultima.matchcard.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ultima.matchcard.core.model.Mascot

/**
 * The six mascots are drawn with Compose Canvas primitives (circles,
 * arcs, rounded rectangles) instead of image files. That keeps the app
 * small, keeps the art crisp on every screen, and needs no downloads.
 *
 * Every helper below receives a [DrawScope], which is Compose's drawing
 * "canvas pen", and uses fractions of the available size so the art
 * scales to any card size. [MascotAvatar] with silhouette=true renders
 * the whole character in one dark color, used by Shadow Matching levels.
 */
private val SILHOUETTE_COLOR = Color(0xFF2A2158)
private var drawSilhouette = false

private fun c(color: Color) = if (drawSilhouette) SILHOUETTE_COLOR else color

@Composable
fun MascotAvatar(
    mascot: Mascot,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    silhouette: Boolean = false
) {
    Canvas(modifier = modifier.size(size)) {
        drawSilhouette = silhouette
        if (!silhouette) {
            drawCircle(color = mascot.color.copy(alpha = 0.22f), radius = this.size.minDimension * 0.5f)
        }
        when (mascot) {
            Mascot.BOLT -> drawBolt()
            Mascot.NANA -> drawNana()
            Mascot.ZORB -> drawZorb()
            Mascot.PUFF -> drawPuff()
            Mascot.WHISKERS -> drawWhiskers()
            Mascot.GLOOP -> drawGloop()
        }
        drawSilhouette = false
    }
}

private fun DrawScope.eye(center: Offset, radius: Float, open: Boolean, pupilColor: Color = Color(0xFF2B2140)) {
    if (open) {
        drawCircle(c(Color.White), radius, center)
        drawCircle(c(pupilColor), radius * 0.52f, center.copy(x = center.x + radius * 0.18f))
    } else {
        // Closed / sleeping eye: a gentle downward arc.
        drawArc(
            color = c(pupilColor),
            startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius * 0.6f),
            size = Size(radius * 2f, radius * 1.6f),
            style = Stroke(width = radius * 0.34f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.smile(center: Offset, width: Float, happy: Boolean = true, color: Color = Color(0xFF2B2140)) {
    drawArc(
        color = c(color),
        startAngle = if (happy) 25f else 205f,
        sweepAngle = 130f, useCenter = false,
        topLeft = Offset(center.x - width / 2f, center.y - width * 0.42f),
        size = Size(width, width * 0.84f),
        style = Stroke(width = width * 0.14f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.blush(center: Offset, radius: Float, color: Color) {
    drawCircle(c(color).copy(alpha = 0.55f), radius, center)
}

private fun DrawScope.drawBolt() {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f)
    // Antenna
    drawLine(c(mascotGray()), Offset(c.x, c.y - s * 0.30f), Offset(c.x, c.y - s * 0.16f), strokeWidth = s * 0.035f, cap = StrokeCap.Round)
    drawCircle(c(Color(0xFFFF6B6B)), s * 0.045f, Offset(c.x, c.y - s * 0.34f))
    // Head
    drawRoundRect(
        color = c(Mascot.BOLT.color),
        topLeft = Offset(c.x - s * 0.32f, c.y - s * 0.18f),
        size = Size(s * 0.64f, s * 0.60f),
        cornerRadius = CornerRadius(s * 0.14f)
    )
    // Ear bolts
    drawCircle(c(mascotGray()), s * 0.05f, Offset(c.x - s * 0.32f, c.y))
    drawCircle(c(mascotGray()), s * 0.05f, Offset(c.x + s * 0.32f, c.y))
    // Sleepy face: closed eyes and a tiny "o" mouth
    eye(Offset(c.x - s * 0.14f, c.y + s * 0.05f), s * 0.085f, open = false)
    eye(Offset(c.x + s * 0.14f, c.y + s * 0.05f), s * 0.085f, open = false)
    drawCircle(c(Color(0xFF2B2140)), s * 0.035f, Offset(c.x, c.y + s * 0.24f))
    blush(Offset(c.x - s * 0.24f, c.y + s * 0.14f), s * 0.045f, Color(0xFF7FA8D8))
    blush(Offset(c.x + s * 0.24f, c.y + s * 0.14f), s * 0.045f, Color(0xFF7FA8D8))
}

private fun DrawScope.drawNana() {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f)
    // Banana body: a thick crescent arc
    drawArc(
        color = c(Mascot.NANA.color),
        startAngle = 200f, sweepAngle = 180f, useCenter = false,
        topLeft = Offset(c.x - s * 0.34f, c.y - s * 0.30f),
        size = Size(s * 0.68f, s * 0.72f),
        style = Stroke(width = s * 0.22f, cap = StrokeCap.Round)
    )
    // Brown tips
    drawCircle(c(Color(0xFF8D6E3A)), s * 0.055f, Offset(c.x - s * 0.26f, c.y - s * 0.28f))
    drawCircle(c(Color(0xFF8D6E3A)), s * 0.055f, Offset(c.x + s * 0.26f, c.y + s * 0.02f))
    // Dancing face on the upper curve
    eye(Offset(c.x - s * 0.05f, c.y - s * 0.16f), s * 0.06f, open = true)
    eye(Offset(c.x + s * 0.14f, c.y - s * 0.20f), s * 0.06f, open = true)
    smile(Offset(c.x + s * 0.03f, c.y - s * 0.02f), s * 0.16f)
    blush(Offset(c.x - s * 0.14f, c.y - s * 0.05f), s * 0.035f, Color(0xFFFFB25E))
}

private fun DrawScope.drawZorb() {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f)
    // Antenna
    drawLine(c(Mascot.ZORB.colorDark), Offset(c.x, c.y - s * 0.36f), Offset(c.x, c.y - s * 0.20f), strokeWidth = s * 0.035f, cap = StrokeCap.Round)
    drawCircle(c(Color(0xFFFF5FA2)), s * 0.05f, Offset(c.x, c.y - s * 0.40f))
    // Big oval alien head
    drawOval(color = c(Mascot.ZORB.color), topLeft = Offset(c.x - s * 0.28f, c.y - s * 0.22f), size = Size(s * 0.56f, s * 0.66f))
    // Huge curious eyes looking sideways
    drawCircle(c(Color.White), s * 0.115f, Offset(c.x - s * 0.12f, c.y + s * 0.02f))
    drawCircle(c(Color.White), s * 0.115f, Offset(c.x + s * 0.12f, c.y + s * 0.02f))
    drawCircle(c(Color(0xFF2B2140)), s * 0.055f, Offset(c.x - s * 0.07f, c.y + s * 0.02f))
    drawCircle(c(Color(0xFF2B2140)), s * 0.055f, Offset(c.x + s * 0.17f, c.y + s * 0.02f))
    smile(Offset(c.x, c.y + s * 0.26f), s * 0.14f)
}

private fun DrawScope.drawPuff() {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f)
    // Cloud made of three overlapping puffs
    drawCircle(c(Mascot.PUFF.color), s * 0.20f, Offset(c.x - s * 0.16f, c.y + s * 0.06f))
    drawCircle(c(Mascot.PUFF.color), s * 0.26f, Offset(c.x + s * 0.04f, c.y - s * 0.04f))
    drawCircle(c(Mascot.PUFF.color), s * 0.17f, Offset(c.x + s * 0.24f, c.y + s * 0.08f))
    // Happy face
    eye(Offset(c.x - s * 0.09f, c.y), s * 0.055f, open = true)
    eye(Offset(c.x + s * 0.11f, c.y), s * 0.055f, open = true)
    smile(Offset(c.x + s * 0.01f, c.y + s * 0.10f), s * 0.15f)
    blush(Offset(c.x - s * 0.18f, c.y + s * 0.08f), s * 0.035f, Color(0xFFFF9DB8))
    blush(Offset(c.x + s * 0.20f, c.y + s * 0.08f), s * 0.035f, Color(0xFFFF9DB8))
}

private fun DrawScope.drawWhiskers() {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f)
    // Triangular ears
    val ear = Path().apply {
        moveTo(c.x - s * 0.30f, c.y - s * 0.10f)
        lineTo(c.x - s * 0.34f, c.y - s * 0.38f)
        lineTo(c.x - s * 0.10f, c.y - s * 0.26f)
        close()
    }
    drawPath(ear, c(Mascot.WHISKERS.colorDark))
    val ear2 = Path().apply {
        moveTo(c.x + s * 0.30f, c.y - s * 0.10f)
        lineTo(c.x + s * 0.34f, c.y - s * 0.38f)
        lineTo(c.x + s * 0.10f, c.y - s * 0.26f)
        close()
    }
    drawPath(ear2, c(Mascot.WHISKERS.colorDark))
    // Head
    drawCircle(c(Mascot.WHISKERS.color), s * 0.32f, c)
    // One open eye, one wink
    eye(Offset(c.x - s * 0.12f, c.y - s * 0.04f), s * 0.075f, open = true)
    eye(Offset(c.x + s * 0.12f, c.y - s * 0.04f), s * 0.075f, open = false)
    // Nose + smile
    val nose = Path().apply {
        moveTo(c.x - s * 0.035f, c.y + s * 0.08f)
        lineTo(c.x + s * 0.035f, c.y + s * 0.08f)
        lineTo(c.x, c.y + s * 0.125f)
        close()
    }
    drawPath(nose, c(Color(0xFFB35A2A)))
    smile(Offset(c.x, c.y + s * 0.14f), s * 0.16f)
    // Whiskers
    val whiskerColor = c(Color(0xFF2B2140))
    drawLine(whiskerColor, Offset(c.x - s * 0.20f, c.y + s * 0.10f), Offset(c.x - s * 0.34f, c.y + s * 0.06f), strokeWidth = s * 0.02f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(c.x - s * 0.20f, c.y + s * 0.16f), Offset(c.x - s * 0.34f, c.y + s * 0.20f), strokeWidth = s * 0.02f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(c.x + s * 0.20f, c.y + s * 0.10f), Offset(c.x + s * 0.34f, c.y + s * 0.06f), strokeWidth = s * 0.02f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(c.x + s * 0.20f, c.y + s * 0.16f), Offset(c.x + s * 0.34f, c.y + s * 0.20f), strokeWidth = s * 0.02f, cap = StrokeCap.Round)
}

private fun DrawScope.drawGloop() {
    val s = size.minDimension
    val c = Offset(size.width / 2f, size.height / 2f)
    // Blob body: circle on a rounded base
    drawRoundRect(
        color = c(Mascot.GLOOP.color),
        topLeft = Offset(c.x - s * 0.26f, c.y),
        size = Size(s * 0.52f, s * 0.30f),
        cornerRadius = CornerRadius(s * 0.12f)
    )
    drawCircle(c(Mascot.GLOOP.color), s * 0.28f, Offset(c.x, c.y - s * 0.02f))
    // Drip
    drawCircle(c(Mascot.GLOOP.colorDark), s * 0.05f, Offset(c.x - s * 0.20f, c.y + s * 0.26f))
    // Big happy eyes and open smile
    drawCircle(c(Color.White), s * 0.085f, Offset(c.x - s * 0.11f, c.y - s * 0.06f))
    drawCircle(c(Color.White), s * 0.085f, Offset(c.x + s * 0.11f, c.y - s * 0.06f))
    drawCircle(c(Color(0xFF2B2140)), s * 0.045f, Offset(c.x - s * 0.09f, c.y - s * 0.05f))
    drawCircle(c(Color(0xFF2B2140)), s * 0.045f, Offset(c.x + s * 0.13f, c.y - s * 0.05f))
    drawArc(
        color = c(Color(0xFF2B2140)),
        startAngle = 0f, sweepAngle = 180f, useCenter = true,
        topLeft = Offset(c.x - s * 0.10f, c.y + s * 0.06f),
        size = Size(s * 0.20f, s * 0.14f)
    )
}

private fun mascotGray() = Color(0xFF9AA7C7)
