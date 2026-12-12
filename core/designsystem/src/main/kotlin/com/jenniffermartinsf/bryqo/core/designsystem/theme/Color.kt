package com.jenniffermartinsf.bryqo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Paleta do Bryqo. O app só tem tema escuro; o fundo segue o protótipo da splash. */
@Immutable
data class BryqoColors(
    val background: Color,
    val surface: Color,
    val elevatedSurface: Color,
    val primary: Color,
    val river: Color,
    val wood: Color,
    val coral: Color,
    val stone: Color,
    val sun: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
)

val BryqoDarkColors = BryqoColors(
    background = Color(0xFF101411),
    surface = Color(0xFF232628),
    elevatedSurface = Color(0xFF1C1F22),
    primary = Color(0xFF4CAF6A),
    river = Color(0xFF58A6FF),
    wood = Color(0xFFB08258),
    coral = Color(0xFFFF6B4A),
    stone = Color(0xFF8A9099),
    sun = Color(0xFFF5B83D),
    success = Color(0xFF4CAF6A),
    warning = Color(0xFFFFB545),
    error = Color(0xFFEF5350),
    textPrimary = Color(0xFFF1F3EE),
    textSecondary = Color(0xFF9AA1A8),
    border = Color.White.copy(alpha = 0.10f),
)

val LocalBryqoColors = staticCompositionLocalOf { BryqoDarkColors }

/** Versão mais escura de uma cor: a "base" do botão 3D. */
fun Color.shadowed(factor: Float = 0.72f): Color = Color(red * factor, green * factor, blue * factor, alpha)
