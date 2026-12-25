package com.ferhatcangeyik.eggtimer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.sin

private class Bubble(val x: Float, val radius: Float, val phase: Float, val laps: Int)

// Tur sayıları tam olduğu için animasyon başa dönerken kabarcıklar sıçramaz
private val BUBBLES = listOf(
    Bubble(0.22f, 0.018f, 0.00f, 2), Bubble(0.31f, 0.028f, 0.55f, 1),
    Bubble(0.38f, 0.014f, 0.30f, 3), Bubble(0.46f, 0.020f, 0.80f, 2),
    Bubble(0.57f, 0.016f, 0.15f, 3), Bubble(0.64f, 0.026f, 0.45f, 1),
    Bubble(0.71f, 0.015f, 0.70f, 2), Bubble(0.79f, 0.021f, 0.25f, 2)
)

/** Kaynayan sudan yükselen kabarcıklar. */
@Composable
fun Bubbles(color: Color, modifier: Modifier = Modifier, maxAlpha: Float = 0.38f) {
    val time = rememberInfiniteTransition(label = "bubbles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "bubble_time"
    )
    Canvas(modifier = modifier) {
        for (bubble in BUBBLES) {
            val rise = (time.value * bubble.laps + bubble.phase) % 1f
            val wobble = sin((rise * 3f + bubble.phase) * 2f * PI.toFloat()) * 0.012f
            drawCircle(
                color = color,
                radius = bubble.radius * size.width * (0.6f + 0.4f * rise),
                center = Offset((bubble.x + wobble) * size.width, (1f - rise) * size.height),
                // Dipte belirir, yüzeye yaklaşırken kaybolur
                alpha = maxAlpha * sin(rise * PI.toFloat())
            )
        }
    }
}
