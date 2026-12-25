package com.ferhatcangeyik.eggtimer

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import com.ferhatcangeyik.eggtimer.ui.theme.EggColors
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors

// 24x24'lük alanda çizildi
private val Flame = eggPath("M12,24q-13,-9 0,-24q13,15 0,24z")
private val FlameCore = eggPath("M12,24q-6,-5 0,-13q6,8 0,13z")
private val Drop = eggPath("M12,1q-16,20 0,22q16,-2 0,-22z")

@Composable
fun MethodIcon(method: CookingMethod, modifier: Modifier = Modifier) {
    val colors = LocalEggColors.current
    IconCanvas(modifier) {
        when (method) {
            CookingMethod.BOILING_WATER -> {
                drawPath(Flame, FlameColor)
                drawPath(FlameCore, FlameCoreColor)
            }

            CookingMethod.COLD_WATER -> drawPath(Drop, colors.frost)
        }
    }
}

@Composable
fun StartTempIcon(startTemp: EggStartTemp, modifier: Modifier = Modifier) {
    val colors = LocalEggColors.current
    Canvas(modifier = modifier) {
        when (startTemp) {
            EggStartTemp.FRIDGE -> drawSnowflake(0.5f, 0.5f, 0.44f, colors.frost, alpha = 1f)
            EggStartTemp.ROOM -> drawSun(Color(0xFFFFB300))
        }
    }
}

@Composable
private fun IconCanvas(modifier: Modifier, draw: DrawScope.() -> Unit) {
    Canvas(modifier = modifier) {
        scale(size.width / 24f, pivot = Offset.Zero) { draw() }
    }
}

/** Konum ve boyut, çizim alanının genişlik ve yüksekliğine oranla verilir. */
fun DrawScope.drawSnowflake(x: Float, y: Float, radius: Float, color: Color, alpha: Float) {
    val center = Offset(x * size.width, y * size.height)
    val arm = radius * size.width
    for (angle in listOf(0f, 60f, 120f)) {
        rotate(degrees = angle, pivot = center) {
            drawLine(
                color, center - Offset(0f, arm), center + Offset(0f, arm),
                strokeWidth = arm * 0.24f, cap = StrokeCap.Round, alpha = alpha
            )
        }
    }
}

private fun DrawScope.drawSun(color: Color) {
    val radius = size.width / 2
    drawCircle(color, radius * 0.48f)
    for (angle in 0 until 360 step 45) {
        rotate(degrees = angle.toFloat()) {
            drawLine(
                color, center - Offset(0f, radius * 0.94f), center - Offset(0f, radius * 0.72f),
                strokeWidth = radius * 0.19f, cap = StrokeCap.Round
            )
        }
    }
}

fun DrawScope.drawIceCube(center: Offset, width: Float, angle: Float, colors: EggColors, alpha: Float) {
    val cube = Size(width, width * 0.92f)
    val topLeft = center - Offset(cube.width / 2, cube.height / 2)
    val corner = CornerRadius(width * 0.24f)
    val visible = alpha.coerceIn(0f, 1f)
    rotate(degrees = angle, pivot = center) {
        drawRoundRect(Color.White, topLeft, cube, corner, alpha = 0.75f * visible)
        drawRoundRect(colors.frost, topLeft, cube, corner, Stroke(width * 0.07f), alpha = 0.6f * visible)
    }
}

val FlameColor = Color(0xFFFF8A3D)
val FlameCoreColor = Color(0xFFFFD166)
