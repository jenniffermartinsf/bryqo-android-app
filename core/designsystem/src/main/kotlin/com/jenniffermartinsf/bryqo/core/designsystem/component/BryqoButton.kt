package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.designsystem.theme.shadowed

private val Depth = 4.dp
private val ErrorInk = Color(0xFF2B0605)
private val DisabledInk = Color(0xFFAAB3A9)

/** O que o botão principal está fazendo. "Apertado" é o sexto estado, e o próprio botão cuida dele. */
sealed interface BryqoButtonState {
    data object Normal : BryqoButtonState

    data object Loading : BryqoButtonState

    data object Success : BryqoButtonState

    data object Error : BryqoButtonState

    /** Ainda não dá para tocar: no lugar do nome, o botão diz o que falta. */
    data class Disabled(val missing: String) : BryqoButtonState

    val isTappable: Boolean get() = this is Normal || this is Error
}

/**
 * O botão em relevo da ação principal de cada tela: a face afunda sobre a base ao apertar, e cresce com o
 * texto. Ao dar erro, treme e vibra; ao dar certo, vibra e mostra um "check". Com "Remover animações"
 * ligado no sistema, os movimentos somem sozinhos.
 *
 * [leadingPainter] fica com as cores originais (um logo, como o do Google).
 * [color] é só para quem tem cor própria, como o painel de resposta; nos outros casos quem escolhe é [state].
 */
@Composable
fun BryqoPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: BryqoButtonState = BryqoButtonState.Normal,
    color: Color? = null,
    contentColor: Color? = null,
    leadingPainter: Painter? = null,
) {
    val colors = BryqoTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val offset by animateDpAsState(if (pressed && state.isTappable) Depth else 0.dp, label = "press")
    val shape = RoundedCornerShape(BryqoTheme.radius.button)
    val face = when (state) {
        is BryqoButtonState.Disabled -> colors.elevatedSurface
        BryqoButtonState.Error -> colors.error
        else -> color ?: colors.primary
    }
    val base = if (face == colors.primary) colors.primaryShadow else face.shadowed()
    val ink = when (state) {
        is BryqoButtonState.Disabled -> DisabledInk
        BryqoButtonState.Error -> ErrorInk
        else -> contentColor ?: colors.onPrimary
    }
    val loadingLabel = stringResource(R.string.core_designsystem_loading)

    StateHaptics(state)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shake(state == BryqoButtonState.Error)
            .heightIn(min = 50.dp + Depth)
            .clickable(
                enabled = state.isTappable,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .semantics {
                if (state == BryqoButtonState.Loading) {
                    stateDescription = loadingLabel
                    liveRegion = LiveRegionMode.Polite
                }
            },
    ) {
        Box(
            Modifier
                .matchParentSize()
                .padding(top = Depth)
                .background(base, shape),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Depth)
                .heightIn(min = 50.dp)
                .offset { IntOffset(0, offset.roundToPx()) }
                .background(face, shape)
                .padding(horizontal = BryqoTheme.spacing.lg, vertical = BryqoTheme.spacing.md),
        ) {
            when (state) {
                BryqoButtonState.Loading ->
                    CircularProgressIndicator(Modifier.size(20.dp), color = ink, strokeWidth = 2.5.dp)
                BryqoButtonState.Success ->
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = ink, modifier = Modifier.size(22.dp))
                else -> if (leadingPainter != null) {
                    Image(leadingPainter, contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = if (state is BryqoButtonState.Disabled) state.missing else text,
                color = ink,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/** O erro já vibra junto com o tremor. */
@Composable
private fun StateHaptics(state: BryqoButtonState) {
    val haptics = LocalHapticFeedback.current
    var last by remember { mutableStateOf(state) }
    LaunchedEffect(state) {
        if (state != last && state == BryqoButtonState.Success) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        last = state
    }
}

/** Treme de um lado para o outro e vibra cada vez que [active] passa a valer. */
fun Modifier.shake(active: Boolean): Modifier = composed {
    val haptics = LocalHapticFeedback.current
    val offset = remember { Animatable(0f) }
    var shakes by remember { mutableIntStateOf(0) }
    LaunchedEffect(active) {
        // O que já nasce com erro (a tela girou) não treme de novo.
        if (active && shakes++ > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.Reject)
            offset.animateTo(
                0f,
                keyframes {
                    durationMillis = 360
                    -8f at 60
                    8f at 130
                    -5f at 200
                    4f at 270
                },
            )
        } else {
            shakes++
        }
    }
    graphicsLayer { translationX = offset.value * density }
}

/** Encolhe um pouco sob o dedo. */
@Composable
fun Modifier.pressScale(interaction: InteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private val SecondaryBackground = Color(0xFF313631)
private val SecondaryBorder = Color(0xFF3C433C)

/**
 * Botão secundário, plano e escuro, com ícone opcional. [leadingIcon] é pintado com [iconTint];
 * [leadingPainter] fica com as cores originais (um logo, como o do Google).
 */
@Composable
fun BryqoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingPainter: Painter? = null,
    iconTint: Color = BryqoTheme.colors.river,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(BryqoTheme.radius.button)
    val colors = BryqoTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(SecondaryBackground)
            .border(1.dp, SecondaryBorder, shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = BryqoTheme.spacing.lg, vertical = BryqoTheme.spacing.md),
    ) {
        if (leadingPainter != null) {
            Image(leadingPainter, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(BryqoTheme.spacing.md))
        } else if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(BryqoTheme.spacing.sm))
        }
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = if (enabled) colors.textPrimary else colors.textSecondary,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

/** O outro caminho, embaixo do botão principal. */
@Composable
fun BryqoTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BryqoTheme.colors.textSecondary,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interaction)
            .heightIn(min = BryqoLayout.minTouchTarget)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (enabled) tint else tint.copy(alpha = 0.5f),
            textAlign = TextAlign.Center,
        )
    }
}

/** O X das telas cheias. */
@Composable
fun BryqoCloseButton(contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(BryqoLayout.minTouchTarget)) {
        Icon(
            Icons.Rounded.Close,
            contentDescription = contentDescription,
            tint = BryqoTheme.colors.textPrimary,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Preview
@Composable
private fun BryqoButtonsPreview() {
    BryqoTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.background(BryqoTheme.colors.background).padding(16.dp),
        ) {
            BryqoPrimaryButton("Continuar construindo", onClick = {})
            BryqoPrimaryButton("Verificar", {}, state = BryqoButtonState.Disabled("Escolha uma resposta"))
            BryqoPrimaryButton("Entrar", {}, state = BryqoButtonState.Loading)
            BryqoPrimaryButton("Continuar", {}, state = BryqoButtonState.Success)
            BryqoPrimaryButton("Continuar", {}, state = BryqoButtonState.Error)
            BryqoSecondaryButton("Treinar mais", onClick = {})
            BryqoTextButton("Já tenho conta", onClick = {})
        }
    }
}
