package com.ferhatcangeyik.eggtimer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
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
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        if (maxWidth > maxHeight) {
            Row {
                PotScene(choice, Modifier.weight(1f).fillMaxHeight())
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) { Choices(choice, onChoiceChange, strings, language) }
                    StartArea(choice, onStart, strings)
                }
            }
        } else {
            // Seçimler ve başlat düğmesi ne kadar yer kaplıyorsa kalanı sahnenindir;
            // çok küçük ekranda ya da büyük yazıda sahne küçülür, sayfa kayar.
            var choicesHeight by remember { mutableIntStateOf(0) }
            var startHeight by remember { mutableIntStateOf(0) }
            val controlsHeight = with(LocalDensity.current) { (choicesHeight + startHeight).toDp() }
            val sceneHeight = (maxHeight - controlsHeight).coerceIn(170.dp, 460.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PotScene(choice, Modifier.fillMaxWidth().height(sceneHeight))
                    Column(
                        modifier = Modifier
                            .onSizeChanged { choicesHeight = it.height }
                            .widthIn(max = 520.dp)
                            .padding(start = 20.dp, end = 20.dp, top = 14.dp)
                    ) { Choices(choice, onChoiceChange, strings, language) }
                }
                Column(
                    modifier = Modifier
                        .onSizeChanged { startHeight = it.height }
                        .widthIn(max = 520.dp)
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                ) { StartArea(choice, onStart, strings) }
            }
        }
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .align(if (maxWidth > maxHeight) Alignment.TopStart else Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = strings.settings,
                tint = LocalEggColors.current.body
            )
        }
    }
}

@Composable
private fun Choices(
    choice: CookingChoice,
    onChoiceChange: (CookingChoice) -> Unit,
    strings: LocalizedStrings,
    language: AppLanguage
) {
    val colors = LocalEggColors.current
    val panel = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, panel)
            .border(1.dp, colors.outline, panel)
            .padding(6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CycleCard(
            options = CookingMethod.entries,
            selected = choice.method,
            onSelected = { onChoiceChange(choice.copy(method = it)) },
            label = { it.displayName(language) },
            category = strings.waterCategory,
            changeLabel = strings.change
        ) { MethodIcon(it, Modifier.size(24.dp)) }

        CycleCard(
            options = EggSize.entries,
            selected = choice.size,
            onSelected = { onChoiceChange(choice.copy(size = it)) },
            label = { it.displayName(language) },
            category = strings.sizeCategory,
            changeLabel = strings.change
        ) { ShellIcon(Modifier.width(14.dp + 3.dp * it.ordinal)) }

        // Soğuk suyla başlarken yumurta suyla birlikte ısınır, nereden çıktığı
        // süreyi değiştirmez; boşuna sormayız.
        if (choice.method == CookingMethod.BOILING_WATER) {
            CycleCard(
                options = EggStartTemp.entries,
                selected = choice.startTemp,
                onSelected = { onChoiceChange(choice.copy(startTemp = it)) },
                label = { it.displayName(language) },
                category = strings.eggCategory,
                changeLabel = strings.change
            ) { StartTempIcon(it, Modifier.size(24.dp)) }
        }
    }
}

/**
 * Dokundukça sıradaki seçeneğe geçen kart. Alttaki noktalar kaç seçenek olduğunu
 * ve hangisinde durulduğunu gösterir.
 */
@Composable
private fun <T> RowScope.CycleCard(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    label: (T) -> String,
    category: String,
    changeLabel: String,
    icon: @Composable (T) -> Unit
) {
    val colors = LocalEggColors.current
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outline, shape)
            .clickable(role = Role.Button, onClickLabel = changeLabel) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onSelected(options[(options.indexOf(selected) + 1) % options.size])
            }
            .padding(horizontal = 4.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "card_icon"
        ) { shown ->
            Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon(shown) }
        }
        Text(
            text = label(selected),
            // Dar kartta kelime ortadan bölünmesin diye yazı büyütme sınırlı
            fontSize = with(LocalDensity.current) { (15f * fontScale.coerceAtMost(1.25f)).dp.toSp() },
            fontWeight = FontWeight.Bold,
            color = colors.title,
            textAlign = TextAlign.Center
        )
        Text(text = category, fontSize = 13.sp, color = colors.muted)
        Row(
            modifier = Modifier.padding(top = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(if (option == selected) colors.accent else colors.outline, CircleShape)
                )
            }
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
private fun EggLevelOption(
    level: EggLevel,
    minutes: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalEggColors.current
    val shape = RoundedCornerShape(16.dp)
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
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        EggIllustration(
            level = level,
            language = language,
            modifier = Modifier
                .width(46.dp)
                .graphicsLayer {
                    scaleX = appear.value * (1f + hop.value * 0.10f)
                    scaleY = appear.value * (1f - hop.value * 0.12f)
                    transformOrigin = TransformOrigin(0.5f, 1f)
                }
        )
        Text(
            text = level.displayName(language),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.title,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(text = minutes, fontSize = 14.sp, color = colors.body)
    }
}
