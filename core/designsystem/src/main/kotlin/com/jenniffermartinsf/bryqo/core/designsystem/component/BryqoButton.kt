package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.designsystem.theme.shadowed

private val Depth = 4.dp

/**
 * Botão 3D do Bryqo: a face "afunda" sobre a base ao ser pressionado. Com Remover animações
 * ligado no sistema, a animação vira instantânea sozinha (o Compose respeita a escala do sistema).
 */
@Composable
fun BryqoPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = BryqoTheme.colors.primary,
    contentColor: Color = BryqoTheme.colors.onPrimary,
    enabled: Boolean = true,
    trailingIcon: ImageVector? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val offset by animateDpAsState(if (pressed && enabled) Depth else 0.dp, label = "press")
    val shape = RoundedCornerShape(BryqoTheme.radius.button)
    val colors = BryqoTheme.colors
    val face = if (enabled) color else colors.stone.copy(alpha = 0.4f)
    val base = if (enabled && color == colors.primary) colors.primaryShadow else face.shadowed()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = BryqoLayout.minTouchTarget + Depth)
            .selectable(
                selected = false,
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = Depth)
                .background(base, shape),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = BryqoLayout.minTouchTarget)
                .offset { IntOffset(0, offset.roundToPx()) }
                .background(face, shape)
                .padding(horizontal = BryqoTheme.spacing.lg, vertical = BryqoTheme.spacing.md),
        ) {
            val textColor = if (enabled) contentColor else colors.textSecondary
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = text,
                    color = textColor,
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center,
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(BryqoTheme.spacing.sm))
                    Icon(trailingIcon, contentDescription = null, tint = textColor, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Preview
@Composable
private fun BryqoPrimaryButtonPreview() {
    BryqoTheme {
        Box(Modifier.background(BryqoTheme.colors.background).padding(16.dp)) {
            BryqoPrimaryButton(text = "Continuar", onClick = {})
        }
    }
}
