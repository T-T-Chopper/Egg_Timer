package com.ferhatcangeyik.eggtimer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ferhatcangeyik.eggtimer.ui.theme.DarkEggColors
import com.ferhatcangeyik.eggtimer.ui.theme.EggColors
import com.ferhatcangeyik.eggtimer.ui.theme.LightEggColors
import org.junit.Assert.assertTrue
import org.junit.Test

/** Yazılar WCAG AA eşiğinin (4,5) üstünde kalsın; renk değişirse burada yakalanır. */
class ContrastTest {

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }

    private fun check(name: String, colors: EggColors) = with(colors) {
        mapOf(
            "onAccent/accent" to contrast(onAccent, accent),
            "title/background" to contrast(title, background),
            "title/selected" to contrast(title, selected),
            "body/background" to contrast(body, background),
            "body/surface" to contrast(body, surface),
            "body/selected" to contrast(body, selected),
            "muted/background" to contrast(muted, background),
            "accentText/background" to contrast(accentText, background),
            "danger/background" to contrast(danger, background)
        ).forEach { (pair, ratio) -> assertTrue("$name $pair = $ratio", ratio >= 4.5f) }
    }

    @Test
    fun lightTextIsReadable() = check("light", LightEggColors)

    @Test
    fun darkTextIsReadable() = check("dark", DarkEggColors)
}
