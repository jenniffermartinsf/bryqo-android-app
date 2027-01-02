package com.jenniffermartinsf.bryqo.core.scene

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isWideScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

private const val SCENE_SHARE = 0.4f

/**
 * Em tela larga, põe a cena à esquerda, de uma borda à outra, e a página ao lado. Nas outras fica só a
 * página, que então mostra a cena ela mesma, em cima.
 *
 * A página recebe se a cena está fora dela, e guarda o próprio estado quando a tela muda de forma.
 */
@Composable
fun SceneBeside(
    scene: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
    page: @Composable (isBeside: Boolean) -> Unit,
) {
    val background = BryqoTheme.colors.background
    BoxWithConstraints(modifier.fillMaxSize()) {
        val isBeside = isActive && isWideScreen(maxWidth, maxHeight)
        // Com a letra muito grande o texto precisa da largura toda.
        val showsScene = isBeside && !isHugeFont
        Row(Modifier.fillMaxSize()) {
            if (showsScene) {
                Box(
                    Modifier
                        .weight(SCENE_SHARE)
                        .fillMaxHeight()
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                Brush.horizontalGradient(0.7f to background.copy(alpha = 0f), 1f to background),
                            )
                        },
                ) { scene(Modifier.fillMaxSize()) }
            }
            Box(Modifier.weight(if (showsScene) 1f - SCENE_SHARE else 1f).fillMaxHeight()) { page(isBeside) }
        }
    }
}
