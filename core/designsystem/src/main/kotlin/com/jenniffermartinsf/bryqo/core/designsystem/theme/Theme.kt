package com.jenniffermartinsf.bryqo.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver

/**
 * Tema do Bryqo. As cores da marca ficam em [BryqoTheme.colors]; o Material 3 recebe um
 * `ColorScheme` derivado delas, para que componentes do sistema (diálogos, campos) combinem.
 */
@Composable
fun BryqoTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkBryqoColors else LightBryqoColors
    CompositionLocalProvider(LocalBryqoColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toColorScheme(),
            typography = BryqoTypography,
            shapes = Shapes(
                small = RoundedCornerShape(BryqoRadius.input),
                medium = RoundedCornerShape(BryqoRadius.button),
                large = RoundedCornerShape(BryqoRadius.card),
            ),
            content = content,
        )
    }
}

object BryqoTheme {
    val colors: BryqoColors
        @Composable @ReadOnlyComposable
        get() = LocalBryqoColors.current

    val spacing = BryqoSpacing
    val radius = BryqoRadius
}

private fun BryqoColors.toColorScheme() = if (isDark) {
    darkColorScheme(
        primary = primary,
        onPrimary = Color.White,
        secondary = river,
        secondaryContainer = primary.copy(alpha = 0.22f).compositeOver(surface),
        onSecondaryContainer = textPrimary,
        tertiary = sun,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = elevatedSurface,
        onSurfaceVariant = textSecondary,
        surfaceContainer = surface,
        outline = border,
        error = error,
    )
} else {
    lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        secondary = river,
        secondaryContainer = primary.copy(alpha = 0.22f).compositeOver(surface),
        onSecondaryContainer = textPrimary,
        tertiary = sun,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = textPrimary,
        surfaceVariant = elevatedSurface,
        onSurfaceVariant = textSecondary,
        surfaceContainer = surface,
        outline = border,
        error = error,
    )
}
