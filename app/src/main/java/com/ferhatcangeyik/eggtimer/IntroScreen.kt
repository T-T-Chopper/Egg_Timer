package com.ferhatcangeyik.eggtimer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Açılış: yumurta düşüp seker, göz kırpar, etrafında halka çizilir ve çatlayıp
 * açılır. Yaklaşık iki saniye sürer, dokununca hemen geçilir.
 */
@Composable
fun IntroScreen(onFinished: () -> Unit, strings: LocalizedStrings) {
    val colors = LocalEggColors.current
    // -1: ekranın üstünde, 0: yerinde
    val height = remember { Animatable(-1f) }
    // Yere çarpınca basılır (>0), zıplarken uzar (<0)
    val squash = remember { Animatable(-0.12f) }
    val ring = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }
    val eyes = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }
    val opened = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        height.animateTo(0f, tween(300, easing = EaseIn))
        squash.animateTo(0.2f, tween(70))
        coroutineScope {
            launch {
                height.animateTo(-0.1f, tween(150, easing = EaseOut))
                height.animateTo(0f, tween(150, easing = EaseIn))
            }
            launch { squash.animateTo(0f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMedium)) }
            launch { ring.animateTo(1f, tween(850, delayMillis = 150, easing = EaseInOut)) }
            launch { title.animateTo(1f, tween(400, delayMillis = 350)) }
            launch {
                eyes.animateTo(0f, tween(90, delayMillis = 520))
                eyes.animateTo(1f, tween(130))
            }
        }
        for (angle in listOf(-7f, 7f, -5f, 0f)) tilt.animateTo(angle, tween(60))
        opened.animateTo(1f, tween(550, easing = EaseOut))
        onFinished()
    }

    val screen = LocalConfiguration.current
    val ringSize = min(min(screen.screenWidthDp.dp, screen.screenHeightDp.dp) * 0.62f, 280.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = size.width * 0.05f, cap = StrokeCap.Round)
                if (ring.value > 0f) {
                    drawArc(
                        color = colors.accent,
                        startAngle = -90f,
                        sweepAngle = 360f * ring.value,
                        useCenter = false,
                        topLeft = Offset(stroke.width / 2, stroke.width / 2),
                        size = Size(size.width - stroke.width, size.height - stroke.width),
                        style = stroke
                    )
                }
            }
            EggCharacter(
                level = EggLevel.SOFT,
                eyesOpen = { eyes.value },
                opened = { opened.value },
                modifier = Modifier
                    .width(ringSize * 0.5f)
                    .graphicsLayer {
                        translationY = height.value * screen.screenHeightDp.dp.toPx()
                        scaleX = 1f + squash.value
                        scaleY = 1f - squash.value
                        rotationZ = tilt.value
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
            )
        }
        Text(
            text = strings.appTitle,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = colors.title,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = 28.dp)
                .graphicsLayer {
                    alpha = title.value
                    translationY = (1f - title.value) * 16.dp.toPx()
                }
        )
    }
}
