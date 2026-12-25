package com.ferhatcangeyik.eggtimer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.ferhatcangeyik.eggtimer.ui.theme.EggColors
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors
import kotlinx.coroutines.delay

// Çizimler 108x130'luk bir alanda, sol üst köşesi (10, 14) olacak şekilde tasarlandı.
private const val ART_WIDTH = 108f
private const val ART_HEIGHT = 130f

fun eggPath(data: String): Path = PathParser().parsePathString(data).toPath()

private val EggShape = eggPath(
    "M64,18C38,18 14,54 14,88c0,31 21,52 50,52s50,-21 50,-52C114,54 90,18 64,18z"
)

private val RunnyYolk = eggPath(
    "M64,62c-15,0 -25,11 -25,25 0,10 5,15 7,23 2,7 8,6 9,0 1,-5 5,-4 7,1 " +
        "2,6 9,5 11,-1 2,-7 16,-10 16,-23 0,-14 -10,-25 -25,-25z"
)

// Kabuğun zikzak çatlaktan ayrılan iki parçası; çatlak yüzün hemen üstünden geçer.
private const val CRACK = "10,68 L22,60 L32,70 L43,59 L54,70 L65,59 L76,70 L87,59 L97,69 L118,60"
private val ShellTop = eggPath("M10,10 L$CRACK L118,10z")
private val ShellBottom = eggPath("M10,146 L$CRACK L118,146z")

private val Smile = eggPath("M54.5,97.5 Q64,106 73.5,97.5")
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
        eggArt { drawCutEgg(level, colors) }
    }
}

/**
 * Uygulama simgesindeki gülümseyen yumurta.
 *
 * [eyesOpen] 0 iken gözleri kapalıdır. [opened] 0'dan 1'e giderken kabuk çatlayıp
 * ikiye ayrılır ve içinden [level] kıvamında yumurta çıkar. [gaze] gözlerin baktığı
 * yöndür: -1 sol, 1 sağ.
 */
@Composable
fun EggCharacter(
    level: EggLevel,
    eyesOpen: () -> Float,
    opened: () -> Float,
    modifier: Modifier = Modifier,
    gaze: () -> Float = { 0f }
) {
    val colors = LocalEggColors.current

    Canvas(modifier = modifier.aspectRatio(ART_WIDTH / ART_HEIGHT)) {
        val open = opened()
        eggArt {
            if (open == 0f) {
                drawShell(eyesOpen(), colors, gaze = gaze())
                return@eggArt
            }
            drawCutEgg(level, colors)
            if (open < 1f) {
                // Parçalar önce belirgin biçimde ayrılır, ancak sonra kaybolur
                val alpha = ((1f - open) / 0.45f).coerceAtMost(1f)
                translate(top = -46f * open) {
                    rotate(degrees = -24f * open, pivot = YolkCenter) {
                        clipPath(ShellTop) { drawShell(eyesOpen(), colors, alpha) }
                    }
                }
                translate(top = 34f * open) {
                    clipPath(ShellBottom) { drawShell(eyesOpen(), colors, alpha) }
                }
            }
        }
    }
}

/** Seçim kartında boyu gösteren küçük kabuklu yumurta. */
@Composable
fun ShellIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.aspectRatio(ART_WIDTH / ART_HEIGHT)) {
        eggArt {
            // Seçili düğmenin zemininde de seçilsin diye büyük çizimden koyudur
            drawPath(EggShape, Color(0xFFF3BE86))
            drawPath(EggShape, Color(0xFFB07A3F), style = Stroke(7f))
        }
    }
}

/** Arada bir göz kırpan gözlerin açıklığı; [awake] değilken kapalı durur. */
@Composable
fun rememberBlink(awake: Boolean): () -> Float {
    val eyes = remember { Animatable(if (awake) 1f else 0f) }
    LaunchedEffect(awake) {
        eyes.animateTo(if (awake) 1f else 0f, tween(200))
        while (awake) {
            delay(2600)
            eyes.animateTo(0f, tween(90))
            eyes.animateTo(1f, tween(130))
        }
    }
    return { eyes.value }
}

private fun DrawScope.eggArt(draw: DrawScope.() -> Unit) {
    scale(size.width / ART_WIDTH, pivot = Offset.Zero) {
        translate(left = -10f, top = -14f) { draw() }
    }
}

private fun DrawScope.drawShell(
    eyesOpen: Float,
    colors: EggColors,
    alpha: Float = 1f,
    gaze: Float = 0f
) {
    drawPath(EggShape, colors.eggShell, alpha)
    drawPath(EggShape, colors.eggShellOutline, alpha, Stroke(2.5f))
    rotate(degrees = 22f, pivot = Offset(43f, 48f)) {
        drawOval(Color.White, Offset(37f, 37f), Size(12f, 22f), alpha * 0.55f)
    }

    for (side in listOf(-1f, 1f)) {
        val eyeHeight = 13.5f * eyesOpen
        val eyeX = 64f + side * 16.5f + gaze * 4f
        if (eyeHeight > 2.5f) {
            drawOval(FaceColor, Offset(eyeX - 4.7f, 84f - eyeHeight / 2), Size(9.4f, eyeHeight), alpha)
        } else {
            drawLine(
                FaceColor, Offset(eyeX - 5f, 85f), Offset(eyeX + 5f, 85f),
                strokeWidth = 2.8f, cap = StrokeCap.Round, alpha = alpha
            )
        }
        drawOval(CheekColor, Offset(64f + side * 29f - 8f, 93f), Size(16f, 10f), alpha * 0.9f)
    }
    drawPath(Smile, FaceColor, alpha, Stroke(3.6f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCutEgg(level: EggLevel, colors: EggColors) {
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
            drawCircle(Color(0xFFE6CF7E), radius = 24f, center = YolkCenter, style = Stroke(2f))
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

private val FaceColor = Color(0xFF4E342E)
private val CheekColor = Color(0xFFFFAB7A)
