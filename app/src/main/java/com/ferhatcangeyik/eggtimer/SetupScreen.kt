package com.ferhatcangeyik.eggtimer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors

/** Hata ayıklamadaki test turunun süresi: uygulamadan çıkmaya yetecek kadar. */
private const val DEBUG_TEST_SECONDS = 15

/**
 * Bütün seçimlerin yapıldığı tek ekran. Son kullanılan seçim hazır gelir, yani
 * aynı yumurtayı pişirmek tek dokunuştur.
 */
@Composable
fun SetupScreen(
    choice: CookingChoice,
    onChoiceChange: (CookingChoice) -> Unit,
    onStart: (totalSeconds: Int) -> Unit,
    onOpenSettings: () -> Unit,
    strings: LocalizedStrings,
    language: AppLanguage
) {
    val options: @Composable () -> Unit = {
        SetupOptions(choice, onChoiceChange, onOpenSettings, strings, language)
    }
    val startArea: @Composable ColumnScope.() -> Unit = {
        StartArea(choice, onStart, strings)
    }

    BoxWithConstraints {
        if (maxWidth > maxHeight) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) { options() }
                Column(modifier = Modifier.weight(2f)) { startArea() }
            }
        } else {
            Column(modifier = Modifier.widthIn(max = 520.dp)) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) { options() }
                startArea()
            }
        }
    }
}

@Composable
private fun SetupOptions(
    choice: CookingChoice,
    onChoiceChange: (CookingChoice) -> Unit,
    onOpenSettings: () -> Unit,
    strings: LocalizedStrings,
    language: AppLanguage
) {
    val colors = LocalEggColors.current

    Row(
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = strings.appTitle,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = colors.title,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        IconButton(onClick = onOpenSettings) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = strings.settings,
                tint = colors.body
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EggLevel.entries.forEach { level ->
            EggLevelOption(
                level = level,
                minutes = strings.minutes(choice.copy(level = level).totalSeconds / 60),
                isSelected = choice.level == level,
                onClick = { onChoiceChange(choice.copy(level = level)) },
                language = language,
                modifier = Modifier.weight(1f)
            )
        }
    }

    QuestionLabel(strings.methodQuestion)
    SegmentedChoice(
        options = CookingMethod.entries,
        selected = choice.method,
        onSelected = { onChoiceChange(choice.copy(method = it)) },
        label = { it.displayName(language) }
    )

    QuestionLabel(strings.sizeQuestion)
    SegmentedChoice(
        options = EggSize.entries,
        selected = choice.size,
        onSelected = { onChoiceChange(choice.copy(size = it)) },
        label = { it.displayName(language) }
    )

    // Soğuk suyla başlarken yumurta suyla birlikte ısınır, nerede
    // durduğu süreyi değiştirmez; boşuna sormayız.
    AnimatedVisibility(visible = choice.method == CookingMethod.BOILING_WATER) {
        Column {
            QuestionLabel(strings.startTempQuestion)
            SegmentedChoice(
                options = EggStartTemp.entries,
                selected = choice.startTemp,
                onSelected = { onChoiceChange(choice.copy(startTemp = it)) },
                label = { it.displayName(language) }
            )
        }
    }
}

@Composable
private fun ColumnScope.StartArea(
    choice: CookingChoice,
    onStart: (totalSeconds: Int) -> Unit,
    strings: LocalizedStrings
) {
    Text(
        text = when (choice.method) {
            CookingMethod.BOILING_WATER -> strings.startHintBoiling
            CookingMethod.COLD_WATER -> strings.startHintCold
        },
        fontSize = 14.sp,
        color = LocalEggColors.current.muted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    )

    PrimaryButton(
        text = "${strings.start}  ${formatTime(choice.totalSeconds)}",
        onClick = { onStart(choice.totalSeconds) }
    )

    // Alarmı dakikalarca beklemeden denemek için; yayınlanan sürümde yoktur.
    if (BuildConfig.DEBUG) {
        SecondaryButton(
            text = strings.test,
            onClick = { onStart(DEBUG_TEST_SECONDS) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun QuestionLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = LocalEggColors.current.body,
        modifier = Modifier.padding(top = 14.dp, bottom = 7.dp)
    )
}

@Composable
private fun EggLevelOption(
    level: EggLevel,
    minutes: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalEggColors.current
    val shape = RoundedCornerShape(20.dp)
    val haptics = LocalHapticFeedback.current

    // Ekran açılırken yumurtalar soldan sağa birer birer belirir
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        appear.animateTo(0f, tween(80 * level.ordinal))
        appear.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
    }
    // Seçilen yumurta jöle gibi basılıp geri yaylanır
    val hop = remember { Animatable(0f) }
    var wasSelected by remember { mutableStateOf(isSelected) }
    LaunchedEffect(isSelected) {
        if (isSelected && !wasSelected) {
            hop.animateTo(1f, tween(80))
            hop.animateTo(0f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMedium))
        }
        wasSelected = isSelected
    }

    Column(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) colors.selected else Color.Transparent)
            .border(2.dp, if (isSelected) colors.accent else Color.Transparent, shape)
            .selectable(
                selected = isSelected,
                role = Role.RadioButton,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EggIllustration(
            level = level,
            language = language,
            modifier = Modifier
                .width(80.dp)
                .graphicsLayer {
                    scaleX = appear.value * (1f + hop.value * 0.10f)
                    scaleY = appear.value * (1f - hop.value * 0.12f)
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
        )
        Text(
            text = level.displayName(language),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = colors.title,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(text = minutes, fontSize = 15.sp, color = colors.body)
    }
}
