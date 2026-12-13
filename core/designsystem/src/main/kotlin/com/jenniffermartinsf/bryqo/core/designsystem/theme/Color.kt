package com.jenniffermartinsf.bryqo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Paleta do Bryqo. O app só tem tema escuro; as cores seguem os protótipos das telas. */
@Immutable
data class BryqoColors(
    val background: Color,
    val surface: Color,
    val elevatedSurface: Color,
    val primary: Color,
    /** Texto e ícones sobre [primary]. */
    val onPrimary: Color,
    /** Base do botão 3D primário. */
    val primaryShadow: Color,
    /** Fundo de um item selecionado (opção, cartão). */
    val selectedSurface: Color,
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
    surface = Color(0xFF1C211D),
    elevatedSurface = Color(0xFF262B27),
    primary = Color(0xFF90D6A1),
    onPrimary = Color(0xFF0E2A17),
    primaryShadow = Color(0xFF1A6136),
    selectedSurface = Color(0xFF233127),
    river = Color(0xFF58A6FF),
    wood = Color(0xFFB08258),
    coral = Color(0xFFFF6B4A),
    stone = Color(0xFF8A9099),
    sun = Color(0xFFF5B83D),
    success = Color(0xFF90D6A1),
    warning = Color(0xFFFFB545),
    error = Color(0xFFEF5350),
    textPrimary = Color(0xFFE6EAE7),
    textSecondary = Color(0xFF9BA39D),
    border = Color(0xFF2E352F),
)

val LocalBryqoColors = staticCompositionLocalOf { BryqoDarkColors }

/** Versão mais escura de uma cor: a "base" do botão 3D. */
fun Color.shadowed(factor: Float = 0.72f): Color = Color(red * factor, green * factor, blue * factor, alpha)
