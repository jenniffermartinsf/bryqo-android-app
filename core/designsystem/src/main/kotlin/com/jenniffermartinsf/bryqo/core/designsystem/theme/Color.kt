package com.jenniffermartinsf.bryqo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Paleta do Bryqo, a mesma do app iOS (`BryqoTheme.swift`), com variante clara e escura. */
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
    val ink: BryqoInk,
    val isDark: Boolean,
)

/**
 * Cores de destaque para texto. No tema claro são escurecidas para cerca de 5,5:1 sobre o fundo
 * (WCAG AA pede 4,5:1); no escuro a própria cor já passa. Ícones e preenchimentos usam a cor da marca.
 */
@Immutable
data class BryqoInk(
    val sun: Color,
    val river: Color,
    val coral: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
)

private val Coral = Color(0xFFFF6B4A)
private val Stone = Color(0xFF8A9099)
private val Sun = Color(0xFFF5B83D)
private val Success = Color(0xFF4CAF6A)
private val Warning = Color(0xFFFFB545)
private val Error = Color(0xFFEF5350)

val LightBryqoColors = BryqoColors(
    background = Color(0xFFEFF3EC),
    surface = Color(0xFFFFFFFF),
    elevatedSurface = Color(0xFFF4F6F1),
    primary = Color(0xFF367A4D),
    river = Color(0xFF4EA9E8),
    wood = Color(0xFF8C6445),
    coral = Coral,
    stone = Stone,
    sun = Sun,
    success = Success,
    warning = Warning,
    error = Error,
    textPrimary = Color(0xFF1A1C1E),
    textSecondary = Color(0xFF5B616D),
    border = Color.Black.copy(alpha = 0.08f),
    ink = BryqoInk(
        sun = Color(0xFF825907),
        river = Color(0xFF14659D),
        coral = Color(0xFFBC2200),
        success = Color(0xFF2F6C42),
        warning = Color(0xFF8A5300),
        error = Color(0xFFC11512),
    ),
    isDark = false,
)

val DarkBryqoColors = BryqoColors(
    background = Color(0xFF14161A),
    surface = Color(0xFF232628),
    elevatedSurface = Color(0xFF1C1F22),
    primary = Color(0xFF4CAF6A),
    river = Color(0xFF58A6FF),
    wood = Color(0xFFB08258),
    coral = Coral,
    stone = Stone,
    sun = Sun,
    success = Success,
    warning = Warning,
    error = Error,
    textPrimary = Color(0xFFF1F3EE),
    textSecondary = Color(0xFF9AA1A8),
    border = Color.White.copy(alpha = 0.10f),
    ink = BryqoInk(
        sun = Sun,
        river = Color(0xFF58A6FF),
        coral = Coral,
        success = Success,
        warning = Warning,
        error = Error,
    ),
    isDark = true,
)

val LocalBryqoColors = staticCompositionLocalOf { LightBryqoColors }

/** Versão mais escura de uma cor: a "base" do botão 3D. */
fun Color.shadowed(factor: Float = 0.72f): Color = Color(red * factor, green * factor, blue * factor, alpha)
