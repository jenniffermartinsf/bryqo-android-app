package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Escuro o bastante para o texto claro por cima. */
private val HoldFill = Color(0xFF8C1D18)
private const val HOLD_MILLIS = 1_500L

/**
 * Para o que não dá para desfazer: o botão enche enquanto é segurado, e soltar antes cancela. Com o leitor
 * de tela, que não segura, um toque pede a confirmação numa janela.
 */
@Composable
fun HoldToConfirmButton(
    text: String,
    workingText: String,
    /** O nome da ação na janela que substitui o segurar. */
    confirmation: String,
    isWorking: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(BryqoTheme.radius.button)
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val fill = remember { Animatable(0f) }
    val confirm by rememberUpdatedState(onConfirm)
    var isAsking by remember { mutableStateOf(false) }

    LaunchedEffect(isWorking) { if (isWorking) fill.snapTo(1f) else fill.animateTo(0f, tween(200)) }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(colors.elevatedSurface)
            .drawBehind { drawRect(HoldFill, size = Size(size.width * fill.value, size.height)) }
            .border(1.5.dp, colors.error, shape)
            .pointerInput(isWorking) {
                if (isWorking) return@pointerInput
                detectTapGestures(
                    onPress = {
                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                        val filling = scope.launch {
                            fill.animateTo(1f, tween(HOLD_MILLIS.toInt(), easing = LinearEasing))
                        }
                        // O tempo é do relógio, e não da animação: sem animações, segurar continua valendo.
                        val released = withTimeoutOrNull(HOLD_MILLIS) { tryAwaitRelease() }
                        if (released == null) {
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            confirm()
                            // Se nada começou, o botão volta a ficar vazio.
                            scope.launch {
                                delay(600)
                                if (!isWorking) fill.animateTo(0f, tween(200))
                            }
                        } else {
                            filling.cancel()
                            scope.launch { fill.animateTo(0f, tween(200)) }
                        }
                    },
                )
            }
            .clearAndSetSemantics {
                contentDescription = if (isWorking) workingText else confirmation
                role = Role.Button
                if (isWorking) disabled()
                onClick {
                    if (!isWorking) isAsking = true
                    true
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (isWorking) {
            CircularProgressIndicator(Modifier.size(20.dp), color = colors.textPrimary, strokeWidth = 2.5.dp)
        }
        Text(
            if (isWorking) workingText else text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
    if (isAsking) {
        AlertDialog(
            onDismissRequest = { isAsking = false },
            title = { Text(confirmation) },
            text = { Text(stringResource(R.string.core_designsystem_cannot_undo)) },
            confirmButton = {
                TextButton(onClick = {
                    isAsking = false
                    confirm()
                }) { Text(confirmation, color = colors.error) }
            },
            dismissButton = {
                TextButton(onClick = { isAsking = false }) {
                    Text(stringResource(R.string.core_designsystem_cancel))
                }
            },
            containerColor = colors.surface,
        )
    }
}
