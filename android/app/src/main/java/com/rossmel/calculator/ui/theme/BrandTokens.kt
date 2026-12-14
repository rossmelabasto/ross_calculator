package com.rossmel.calculator.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Exact design tokens from ross_brand/dist/marca.json (v1.2.0).
 * Dark mode: OLED #000000 + Lima #afff00.
 * Light mode: #f3f3f3 + Morado #8002fe.
 */
@Immutable
data class RossColors(
    val isDark: Boolean,
    val bg: Color,
    val bgElevated: Color,
    val bg2: Color,
    val bg3: Color,
    val line: Color,
    val muted: Color,
    val fg: Color,
    val accent: Color,
    val accentInk: Color,
    val accentText: Color,
    val second: Color,
    val secondText: Color,
    val success: Color,
    val danger: Color,
    val warning: Color,
    val highlight: Color,
    val info: Color,
    val link: Color,
    val pink: Color,
    val equalsBg: Color,
    val equalsInk: Color
)

val DarkRossColors = RossColors(
    isDark = true,
    bg = Color(0xFF000000),         // OLED pure black (rOS / mobile)
    bgElevated = Color(0xFF0A0A0A), // Web/card surface
    bg2 = Color(0xFF171717),
    bg3 = Color(0xFF222222),
    line = Color(0xFF2E2E2E),
    muted = Color(0xFF929292),
    fg = Color(0xFFEBEBEB),
    accent = Color(0xFFAFFF00),     // lima-200
    accentInk = Color(0xFF0A0A0A),
    accentText = Color(0xFFAFFF00),
    second = Color(0xFF8002FE),     // morado-600
    secondText = Color(0xFFA685FE), // morado-400 (never morado-600 for small text on dark)
    success = Color(0xFFAFFF00),
    danger = Color(0xFFFF3658),
    warning = Color(0xFFFD9905),
    highlight = Color(0xFFFDDC09),
    info = Color(0xFF00D9FC),
    link = Color(0xFF0F87FF),
    pink = Color(0xFFFF12A3),
    equalsBg = Color(0xFF929292),
    equalsInk = Color(0xFF0A0A0A)
)

val LightRossColors = RossColors(
    isDark = false,
    bg = Color(0xFFF3F3F3),
    bgElevated = Color(0xFFF3F3F3),
    bg2 = Color(0xFFE8E8E8),
    bg3 = Color(0xFFDEDEDE),
    line = Color(0xFFD1D1D1),
    muted = Color(0xFF636363),
    fg = Color(0xFF121212),
    accent = Color(0xFF8002FE),     // morado-600
    accentInk = Color(0xFFFFFFFF),
    accentText = Color(0xFF8002FE),
    second = Color(0xFFAFFF00),     // lima-200
    secondText = Color(0xFF4B7101), // lima-700 (high contrast on light)
    success = Color(0xFF4B7101),
    danger = Color(0xFFDD0141),
    warning = Color(0xFFA16004),
    highlight = Color(0xFF806E05),
    info = Color(0xFF037A8F),
    link = Color(0xFF036ED4),
    pink = Color(0xFFD30186),
    equalsBg = Color(0xFF121212),
    equalsInk = Color(0xFFF3F3F3)
)

val LocalRossColors = staticCompositionLocalOf { DarkRossColors }
