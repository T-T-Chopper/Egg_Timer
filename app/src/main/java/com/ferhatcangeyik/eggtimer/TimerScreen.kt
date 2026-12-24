package com.ferhatcangeyik.eggtimer

import android.text.format.DateFormat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleStartEffect
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay

fun formatTime(seconds: Int): String =
    String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)

/** Zamanlayıcının durumu değişebildiği sürece ilerleyen saat. */
@Composable
fun rememberSessionClock(session: TimerSession): Long {
    var now by remember(session) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(session) {
        while (session.phase(now) == TimerPhase.RUNNING || session.phase(now) == TimerPhase.RINGING) {
            delay(200)
            now = System.currentTimeMillis()
        }
    }
    // Arka plandan dönünce ilk karede eski süre görünmesin
    LifecycleStartEffect(session) {
        now = System.currentTimeMillis()
        onStopOrDispose { }
    }
    return now
}

/** Çalışan, duraklatılmış ve bitmiş zamanlayıcının ekranı. */
@Composable
fun TimerScreen(
    session: TimerSession,
    now: Long,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onSilence: () -> Unit,
    onClear: () -> Unit,
    notificationsOff: Boolean,
    onOpenNotificationSettings: () -> Unit,
    strings: LocalizedStrings,
    language: AppLanguage
) {
    val phase = session.phase(now)
    var confirmCancel by rememberSaveable { mutableStateOf(false) }

    if (confirmCancel && phase == TimerPhase.RUNNING) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text(strings.cancelQuestion, fontSize = 20.sp) },
            confirmButton = {
                TextButton(onClick = onClear) { Text(strings.cancel) }
            },
            dismissButton = {
                TextButton(onClick = { confirmCancel = false }) { Text(strings.keepGoing) }
            }
        )
    }

    val header: @Composable () -> Unit = {
        if (phase == TimerPhase.RUNNING || phase == TimerPhase.PAUSED) {
            CookingSummary(session, language)
        }
    }
    val status: @Composable () -> Unit = {
        TimerStatus(session, phase, strings)
        if (phase == TimerPhase.RUNNING && notificationsOff) {
            NotificationsOffNotice(strings, onOpenNotificationSettings)
        }
    }
    val buttons: @Composable () -> Unit = {
        when (phase) {
            TimerPhase.RUNNING -> {
                PrimaryButton(strings.pause, onPause)
                SecondaryButton(strings.cancel, onClick = { confirmCancel = true })
            }

            TimerPhase.PAUSED -> {
                PrimaryButton(strings.resume, onResume)
                SecondaryButton(strings.cancel, onClear)
            }

            TimerPhase.RINGING -> {
                PrimaryButton(strings.silence, onSilence)
                SecondaryButton(strings.newEgg, onClear)
            }

            TimerPhase.DONE -> PrimaryButton(strings.newEgg, onClear)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RingArea(session, now, phase, language, Modifier.weight(1f).fillMaxHeight())
                Spacer(Modifier.width(24.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    header()
                    status()
                    Spacer(Modifier.height(16.dp))
                    buttons()
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(24.dp))
                header()
                RingArea(session, now, phase, language, Modifier.weight(1f).fillMaxWidth())
                status()
                Spacer(Modifier.height(20.dp))
                buttons()
            }
        }
    }
}

@Composable
private fun CookingSummary(session: TimerSession, language: AppLanguage) {
    val colors = LocalEggColors.current
    Text(
        text = session.choice.level.displayName(language),
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = colors.title,
        modifier = Modifier.semantics { heading() }
    )
    Text(
        text = session.choice.summary(language),
        fontSize = 16.sp,
        color = colors.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun TimerStatus(session: TimerSession, phase: TimerPhase, strings: LocalizedStrings) {
    val colors = LocalEggColors.current
    val context = LocalContext.current

    when (phase) {
        TimerPhase.RUNNING -> StatusText(
            strings.readyAt(DateFormat.getTimeFormat(context).format(Date(session.endAt)))
        )

        TimerPhase.PAUSED -> StatusText(strings.paused)

        TimerPhase.RINGING, TimerPhase.DONE -> {
            Text(
                text = strings.readyTitle,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = colors.title,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )
            StatusText(strings.iceBathTip)
        }
    }
}

@Composable
private fun StatusText(text: String) {
    Text(
        text = text,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        color = LocalEggColors.current.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
private fun NotificationsOffNotice(strings: LocalizedStrings, onOpenSettings: () -> Unit) {
    val colors = LocalEggColors.current
    Text(
        text = strings.notificationsOff,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = colors.danger,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
    TextButton(onClick = onOpenSettings) {
        Text(strings.openSettings, fontWeight = FontWeight.Bold, color = colors.accentText)
    }
}

/** Kalan süreyi gösteren halka; bulunduğu alana sığacak kadar büyür. */
@Composable
private fun RingArea(
    session: TimerSession,
    now: Long,
    phase: TimerPhase,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalEggColors.current
    val isFinished = phase == TimerPhase.RINGING || phase == TimerPhase.DONE
    val level = session.choice.level
    val remaining = session.remainingSeconds(now)
    val progress by animateFloatAsState(
        targetValue = if (isFinished) 1f else remaining.toFloat() / session.totalSeconds,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "timer_progress"
    )
    val ringColor = when {
        isFinished -> colors.success
        phase == TimerPhase.PAUSED -> colors.accent.copy(alpha = 0.45f)
        else -> colors.accent
    }

    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val ringSize: Dp = min(min(maxWidth, maxHeight) - 16.dp, 320.dp)

        Box(modifier = Modifier.size(ringSize), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = Stroke(width = size.width * 0.045f, cap = StrokeCap.Round)
                val topLeft = Offset(stroke.width / 2, stroke.width / 2)
                val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
                drawArc(colors.ringTrack, -90f, 360f, false, topLeft, arcSize, style = stroke)
                drawArc(ringColor, -90f, 360f * progress, false, topLeft, arcSize, style = stroke)
            }

            if (phase == TimerPhase.RUNNING) {
                Bubbles(modifier = Modifier.fillMaxSize().clip(CircleShape))
            }

            // Kabuklu yumurta pişerken küçüktür; süre dolunca büyüyüp çatlar ve
            // içinden seçilen kıvamda yumurta çıkar.
            val eggWidth by animateDpAsState(
                targetValue = ringSize * if (isFinished) 0.44f else 0.27f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
                label = "egg_width"
            )
            val opened = animateFloatAsState(
                targetValue = if (isFinished) 1f else 0f,
                animationSpec = tween(durationMillis = 700),
                label = "egg_opened"
            )
            val eggDescription = level.description(language)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                EggCharacter(
                    level = level,
                    eyesOpen = rememberBlink(awake = phase != TimerPhase.PAUSED),
                    opened = { opened.value },
                    modifier = Modifier
                        .width(eggWidth)
                        .rotate(
                            when (phase) {
                                TimerPhase.RUNNING -> swingAngle(maxAngle = 5f, durationMillis = 1300)
                                TimerPhase.RINGING -> swingAngle(maxAngle = 8f, durationMillis = 350)
                                else -> 0f
                            }
                        )
                        .semantics { if (isFinished) contentDescription = eggDescription }
                )
                if (!isFinished) {
                    Text(
                        text = formatTime(remaining),
                        // Halkanın içine sığması gerektiği için yazı boyutu halkaya bağlı
                        fontSize = with(LocalDensity.current) { (ringSize * 0.21f).toSp() },
                        fontWeight = FontWeight.Bold,
                        color = colors.title,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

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
private fun Bubbles(modifier: Modifier = Modifier) {
    val color = LocalEggColors.current.accent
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
                alpha = 0.38f * sin(rise * PI.toFloat())
            )
        }
    }
}

@Composable
private fun swingAngle(maxAngle: Float, durationMillis: Int): Float {
    val angle by rememberInfiniteTransition(label = "egg_swing").animateFloat(
        initialValue = -maxAngle,
        targetValue = maxAngle,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "egg_rotation"
    )
    return angle
}
