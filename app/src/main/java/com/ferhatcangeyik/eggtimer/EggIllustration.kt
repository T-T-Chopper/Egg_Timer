package com.ferhatcangeyik.eggtimer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors

// Çizim 108x130'luk bir alanda, sol üst köşesi (10, 14) olacak şekilde tasarlandı.
private const val ART_WIDTH = 108f
private const val ART_HEIGHT = 130f

private val EggShape = PathParser().parsePathString(
    "M64,18C38,18 14,54 14,88c0,31 21,52 50,52s50,-21 50,-52C114,54 90,18 64,18z"
).toPath()

private val RunnyYolk = PathParser().parsePathString(
    "M64,62c-15,0 -25,11 -25,25 0,10 5,15 7,23 2,7 8,6 9,0 1,-5 5,-4 7,1 " +
        "2,6 9,5 11,-1 2,-7 16,-10 16,-23 0,-14 -10,-25 -25,-25z"
).toPath()

private val YolkCenter = Offset(64f, 87f)

/** Ortadan kesilmiş yumurta; sarısı seçilen pişme derecesini gösterir. */
@Composable
fun EggIllustration(
    level: EggLevel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalEggColors.current
    val description = level.description(language)

    Canvas(
        modifier = modifier
            .aspectRatio(ART_WIDTH / ART_HEIGHT)
            .semantics { contentDescription = description }
    ) {
        scale(size.width / ART_WIDTH, pivot = Offset.Zero) {
            translate(left = -10f, top = -14f) {
                drawPath(EggShape, colors.eggWhite)
                drawPath(EggShape, colors.eggOutline, style = Stroke(2.5f))

                when (level) {
                    EggLevel.SOFT -> {
                        drawPath(RunnyYolk, Color(0xFFFF9800))
                        drawShine(Offset(55f, 78f), alpha = 0.6f)
                    }

                    EggLevel.MEDIUM -> {
                        drawCircle(Color(0xFFFFB300), radius = 25f, center = YolkCenter)
                        drawCircle(Color(0xFFFF8F00), radius = 15f, center = YolkCenter)
                        drawShine(Offset(54f, 76f), alpha = 0.45f)
                    }

                    EggLevel.HARD -> {
                        drawCircle(Color(0xFFFFE082), radius = 25f, center = YolkCenter)
                        drawCircle(
                            Color(0xFFE6CF7E),
                            radius = 24f,
                            center = YolkCenter,
                            style = Stroke(2f)
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawShine(center: Offset, alpha: Float) {
    val shine = Size(13f, 9f)
    rotate(degrees = -25f, pivot = center) {
        drawOval(
            Color.White,
            topLeft = Offset(center.x - shine.width / 2, center.y - shine.height / 2),
            size = shine,
            alpha = alpha
        )
    }
}
