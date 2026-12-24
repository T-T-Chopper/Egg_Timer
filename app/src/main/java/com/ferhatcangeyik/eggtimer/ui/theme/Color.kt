package com.ferhatcangeyik.eggtimer.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Uygulamanın renk paleti.
 *
 * Renkler doğrudan değil rolleriyle kullanılır (zemin, başlık, vurgu…);
 * böylece aynı ekran kodu hem açık hem karanlık temada çalışır.
 */
@Immutable
data class EggColors(
    val background: Color,
    val surface: Color,
    val outline: Color,
    val selected: Color,
    val title: Color,
    val body: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    /** Vurgulu yazı: [accent] açık zeminde okunmadığı için daha koyudur. */
    val accentText: Color,
    val ringTrack: Color,
    val danger: Color,
    val success: Color,
    val eggWhite: Color,
    val eggShell: Color,
    val eggShellOutline: Color,
    val eggOutline: Color
)

val LightEggColors = EggColors(
    background = Color(0xFFFEF5E7),
    surface = Color(0xFFFFFFFF),
    outline = Color(0xFFEBD9BF),
    selected = Color(0xFFFFE3B5),
    title = Color(0xFF3E2723),
    body = Color(0xFF4E342E),
    muted = Color(0xFF795548),
    accent = Color(0xFFFFA726),
    onAccent = Color(0xFF3E2723),
    accentText = Color(0xFFA84300),
    ringTrack = Color(0xFFFFE5C0),
    danger = Color(0xFFC62828),
    success = Color(0xFF4CAF50),
    eggWhite = Color(0xFFFFFFFF),
    eggShell = Color(0xFFFFDDB3),
    eggShellOutline = Color(0xFFDDB07A),
    eggOutline = Color(0xFFE9D5B8)
)

val DarkEggColors = EggColors(
    background = Color(0xFF17120F),
    surface = Color(0xFF2A211C),
    outline = Color(0xFF43352B),
    selected = Color(0xFF5A3F20),
    title = Color(0xFFF6EBDF),
    body = Color(0xFFE6D8CA),
    muted = Color(0xFFBBA795),
    accent = Color(0xFFFFA726),
    onAccent = Color(0xFF2A1B10),
    accentText = Color(0xFFFFB74D),
    ringTrack = Color(0xFF33261C),
    danger = Color(0xFFFF8A80),
    success = Color(0xFF66BB6A),
    eggWhite = Color(0xFFF7EBDC),
    eggShell = Color(0xFFFFDDB3),
    eggShellOutline = Color(0xFFC99A63),
    eggOutline = Color(0xFFC9B49B)
)

val LocalEggColors = staticCompositionLocalOf { LightEggColors }
