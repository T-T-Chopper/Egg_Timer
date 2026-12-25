package com.ferhatcangeyik.eggtimer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

// Metinler boyutunu kendisi belirler. Material'in sabit satır yüksekliği büyük
// yazılarda satırları üst üste bindirdiği için burada kaldırılır.
private val EggTypography = Typography(bodyLarge = TextStyle(fontSize = 16.sp))

@Composable
fun EggTimerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkEggColors else LightEggColors

    // Material bileşenleri (pencere, dalga efekti) da aynı paletten beslensin
    val scheme = (if (darkTheme) darkColorScheme() else lightColorScheme()).copy(
        primary = colors.accentText,
        background = colors.background,
        onBackground = colors.title,
        surface = colors.background,
        onSurface = colors.title,
        onSurfaceVariant = colors.body,
        surfaceContainerHigh = colors.background
    )

    CompositionLocalProvider(LocalEggColors provides colors) {
        MaterialTheme(colorScheme = scheme, typography = EggTypography, content = content)
    }
}
