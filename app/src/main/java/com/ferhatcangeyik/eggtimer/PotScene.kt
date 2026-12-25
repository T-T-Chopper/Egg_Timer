package com.ferhatcangeyik.eggtimer

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.ferhatcangeyik.eggtimer.ui.theme.EggColors
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors
import kotlin.math.PI
import kotlin.math.sin

// Sahne 360x340'lık bir alanda çizildi; tezgâh alt kenara oturur, artan yer duvardır.
private const val SCENE_WIDTH = 360f
private const val SCENE_HEIGHT = 340f
private const val WATER_TOP = 124f
private const val WAVE_LENGTH = 55f

private val Water = eggPath("M70,124H290V228a28,28 0 0 1 -28,28H98a28,28 0 0 1 -28,-28Z")
private val Wave = eggPath(
    "M15,124 q14,-9 27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0 t27.5,0"
)
private val PotBody = eggPath("M66,90V228a32,32 0 0 0 32,32H262a32,32 0 0 0 32,-32V90")
private val PotHandles = eggPath(
    "M66,136h-24a10,10 0 0 0 0,24h24 M294,136h24a10,10 0 0 1 0,24h-24"
)
private val Steam = eggPath("M0,0 q-10,-14 0,-28 q10,-14 0,-28")
private val SceneFlame = eggPath("M0,0 q-11,-13 0,-30 q11,17 0,30z")
private val SceneFlameCore = eggPath("M0,0 q-5,-7 0,-16 q5,9 0,16z")

/**
 * Seçimlerin canlandığı mutfak sahnesi. Kaynayan suda ocak yanar, soğuk suda
 * buz yüzer; yumurta seçilen boydadır ve dolaptan çıktıysa üşür.
 */
@Composable
fun PotScene(choice: CookingChoice, modifier: Modifier = Modifier) {
    val colors = LocalEggColors.current
    val isBoiling = choice.method == CookingMethod.BOILING_WATER
    val wall by animateColorAsState(
        if (isBoiling) colors.wallWarm else colors.wallCold, tween(500), label = "wall"
    )
    val water by animateColorAsState(
        if (isBoiling) colors.waterWarm else colors.waterCold, tween(500), label = "water"
    )
    // 0: ocak sönük, 1: harıl harıl yanıyor
    val heat = animateFloatAsState(if (isBoiling) 1f else 0f, tween(600), label = "heat")
    val ice = animateFloatAsState(
        targetValue = if (isBoiling) 0f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
        label = "ice"
    )
    val time = rememberInfiniteTransition(label = "scene").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "scene_time"
    )

    BoxWithConstraints(
        modifier = modifier
            .background(wall)
            .clipToBounds()
            // Süs amaçlı: ekran okuyucuya gereken bilgi seçim kartlarında var
            .clearAndSetSemantics { }
    ) {
        val unit = min(maxWidth / SCENE_WIDTH, maxHeight / SCENE_HEIGHT)
        val left = (maxWidth - unit * SCENE_WIDTH) / 2
        val top = maxHeight - unit * SCENE_HEIGHT

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCounter(colors)
            scene {
                drawSteam(time.value, heat.value, colors)
                drawPath(Water, water)
                if (heat.value > 0f) {
                    clipRect(70f, WATER_TOP - 14f, 290f, WATER_TOP + 14f) {
                        translate(left = WAVE_LENGTH * ((time.value * 2f) % 1f)) {
                            drawPath(Wave, Color.White, 0.9f * heat.value, Stroke(5f))
                        }
                    }
                }
            }
        }

        PotEgg(
            choice = choice,
            modifier = Modifier
                .offset(x = left + unit * 136f, y = top + unit * 130f)
                .width(unit * 88f)
        )

        Box(
            modifier = Modifier
                .offset(x = left + unit * 70f, y = top + unit * WATER_TOP)
                .size(width = unit * 220f, height = unit * 132f)
                .clip(RoundedCornerShape(bottomStart = unit * 28f, bottomEnd = unit * 28f))
                .background(water.copy(alpha = 0.12f))
        ) {
            if (isBoiling) {
                Bubbles(color = Color.White, maxAlpha = 0.8f, modifier = Modifier.fillMaxSize())
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            scene {
                if (ice.value > 0.01f) {
                    val bob = 2f * sin(time.value * 4f * PI.toFloat())
                    val drop = 130f * (1f - ice.value)
                    drawIceCube(Offset(100f, WATER_TOP + 4f + bob - drop), 26f, -12f, colors, ice.value)
                    drawIceCube(Offset(257f, WATER_TOP + 7f - bob - drop), 23f, 14f, colors, ice.value)
                }
                drawFlames(time.value, heat.value)
                drawPath(PotBody, colors.pot, style = Stroke(7f, cap = StrokeCap.Round))
                drawPath(PotHandles, colors.pot, style = Stroke(7f, cap = StrokeCap.Round))
                drawLine(colors.pot, Offset(58f, 90f), Offset(302f, 90f), 9f, StrokeCap.Round)
                drawRoundRect(colors.burner, Offset(92f, 292f), Size(176f, 20f), CornerRadius(7f))
            }
        }
    }
}

@Composable
private fun PotEgg(choice: CookingChoice, modifier: Modifier = Modifier) {
    val colors = LocalEggColors.current
    val isChilled = choice.method == CookingMethod.BOILING_WATER &&
        choice.startTemp == EggStartTemp.FRIDGE

    val scale by animateFloatAsState(
        targetValue = when (choice.size) {
            EggSize.SMALL -> 0.8f
            EggSize.MEDIUM -> 1f
            EggSize.LARGE -> 1.2f
        },
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow),
        label = "egg_scale"
    )
    // Gözleri seçilen kıvamın kartına döner
    val gaze by animateFloatAsState(choice.level.ordinal - 1f, tween(250), label = "egg_gaze")
    val frost by animateFloatAsState(if (isChilled) 1f else 0f, tween(300), label = "egg_frost")

    // Ekran açılınca tencereye atlar; kıvam değişince ya da dokununca zıplar
    val height = remember { Animatable(-2.6f) }
    val squash = remember { Animatable(0f) }
    var pokes by remember { mutableIntStateOf(0) }
    LaunchedEffect(choice.level, pokes) {
        if (height.value == 0f) height.animateTo(-0.22f, tween(140, easing = EaseOut))
        height.animateTo(0f, tween(if (height.value < -1f) 420 else 140, easing = EaseIn))
        squash.animateTo(0.13f, tween(60))
        squash.animateTo(0f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMedium))
    }

    val shiver = remember { Animatable(0f) }
    LaunchedEffect(isChilled) {
        if (isChilled) repeat(8) { shiver.animateTo(if (it % 2 == 0) 0.025f else -0.025f, tween(45)) }
        shiver.animateTo(0f, tween(45))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                translationX = shiver.value * size.width
                translationY = height.value * size.height
                scaleX = scale * (1f + squash.value)
                scaleY = scale * (1f - squash.value)
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { pokes++ }
            )
    ) {
        EggCharacter(
            level = choice.level,
            eyesOpen = rememberBlink(awake = true),
            opened = { 0f },
            gaze = { gaze },
            modifier = Modifier.fillMaxWidth()
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            if (frost > 0f) {
                drawSnowflake(0.08f, 0.20f, 0.10f, colors.frost, frost)
                drawSnowflake(0.95f, 0.32f, 0.08f, colors.frost, frost)
                drawSnowflake(0.84f, 0.06f, 0.055f, colors.frost, frost)
            }
        }
    }
}

/** [draw] sahne biriminde çizer; sahne yatayda ortalı, dikeyde alta yaslıdır. */
private fun DrawScope.scene(draw: DrawScope.() -> Unit) {
    val unit = minOf(size.width / SCENE_WIDTH, size.height / SCENE_HEIGHT)
    translate((size.width - unit * SCENE_WIDTH) / 2, size.height - unit * SCENE_HEIGHT) {
        scale(unit, pivot = Offset.Zero) { draw() }
    }
}

/** Tezgâh ekranın iki kenarına kadar uzanır, o yüzden sahnenin dışında çizilir. */
private fun DrawScope.drawCounter(colors: EggColors) {
    val unit = minOf(size.width / SCENE_WIDTH, size.height / SCENE_HEIGHT)
    val top = size.height - unit * 28f
    drawRect(colors.counter, Offset(0f, top), Size(size.width, size.height - top))
    drawRect(colors.counterEdge, Offset(0f, top), Size(size.width, unit * 3f))
}

private fun DrawScope.drawSteam(time: Float, heat: Float, colors: EggColors) {
    if (heat == 0f) return
    listOf(128f to 0f, 180f to 0.4f, 232f to 0.7f).forEach { (x, phase) ->
        val rise = (time * 2f + phase) % 1f
        translate(left = x, top = 82f - 26f * rise) {
            drawPath(
                Steam,
                colors.steam,
                alpha = heat * 0.85f * sin(rise * PI.toFloat()),
                style = Stroke(7f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawFlames(time: Float, heat: Float) {
    if (heat == 0f) return
    for (i in 0 until 5) {
        val flicker = 1f + 0.14f * sin((time * 11f + i * 0.37f) * 2f * PI.toFloat())
        translate(left = 120f + i * 30f, top = 293f) {
            scale(scaleX = heat, scaleY = heat * flicker, pivot = Offset.Zero) {
                drawPath(SceneFlame, FlameColor)
                drawPath(SceneFlameCore, FlameCoreColor)
            }
        }
    }
}
