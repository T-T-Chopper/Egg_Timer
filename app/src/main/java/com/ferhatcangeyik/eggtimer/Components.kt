package com.ferhatcangeyik.eggtimer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ferhatcangeyik.eggtimer.ui.theme.LocalEggColors

/** Tablette ve katlanabilir telefonda düğmelerle seçenekler bundan geniş olmaz. */
val MaxContentWidth = 520.dp

/**
 * Dar alandaki kısa yazının boyutu: telefonun yazı ayarıyla büyür ama kelime
 * ortadan bölünecek kadar değil.
 */
@Composable
fun cappedFontSize(size: Float, maxScale: Float): TextUnit =
    with(LocalDensity.current) { (size * fontScale.coerceAtMost(maxScale)).dp.toSp() }

/** [labels] içindeki en uzun kelimenin kalın yazıldığında kapladığı genişlik. */
@Composable
private fun widestWord(labels: List<String>, fontSize: TextUnit): Dp {
    val measurer = rememberTextMeasurer()
    val style = LocalTextStyle.current.copy(fontSize = fontSize, fontWeight = FontWeight.Bold)
    val widest = labels.flatMap { it.split(' ') }.maxOf { measurer.measure(it, style).size.width }
    return with(LocalDensity.current) { widest.toDp() }
}

/** [cappedFontSize] gibi, ayrıca en uzun kelime [width] içine sığacak kadar küçülür. */
@Composable
fun fittingFontSize(labels: List<String>, width: Dp, size: Float, maxScale: Float): TextUnit {
    val fontSize = cappedFontSize(size, maxScale)
    val widest = widestWord(labels, fontSize)
    return if (widest > width) fontSize * (width / widest * 0.98f) else fontSize
}

/** Ekranın tek ana düğmesi. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 62.dp
) {
    val colors = LocalEggColors.current
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onAccent
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(
            text = text,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = LocalEggColors.current.body
        )
    }
}

/** Birkaç kısa seçenekten birini seçtiren yatay düğme grubu. */
@Composable
fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    onSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    iconWidth: (T) -> Dp = { 18.dp },
    icon: (@Composable (T) -> Unit)? = null
) {
    val colors = LocalEggColors.current
    val haptics = LocalHapticFeedback.current
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Bir düğmenin iç genişliği: kenar ve ara boşlukları çıkınca kalan
        val width = (maxWidth - 4.dp) / options.size - 10.dp
        val textSize = fittingFontSize(options.map(label), width, 14.5f, maxScale = 1.35f)
        // Dar düğmede kelime ortadan bölünmesin: yer yetmeyince önce simge kalkar
        val showIcon = icon != null && LocalDensity.current.fontScale <= 1.15f &&
            options.map { widestWord(listOf(label(it)), textSize) + iconWidth(it) + 5.dp }.max() <= width
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(colors.surface, RoundedCornerShape(14.dp))
                .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                .padding(4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) colors.selected else colors.surface)
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelected(option)
                            }
                        )
                        .padding(horizontal = 3.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showIcon) icon?.invoke(option)
                    Text(
                        text = label(option),
                        fontSize = textSize,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) colors.title else colors.body,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
