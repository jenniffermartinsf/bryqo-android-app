package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

private val FieldShape = RoundedCornerShape(14.dp)
private val FocusedBorder = Color(0xFF6DA079)

/**
 * Campo de texto do Bryqo: rótulo em cima, caixa arredondada e, se houver, o erro embaixo.
 * Com [isPassword], esconde o texto e mostra o botão de olho para revelar.
 *
 * [labelAction] fica à direita do rótulo (o "Esqueci a senha" do login). Com [focusRequester],
 * quem chama decide o próximo campo do "Próximo" do teclado, sem passar pelos links no meio.
 */
@Composable
fun BryqoTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    labelAction: (@Composable () -> Unit)? = null,
    focusRequester: FocusRequester? = null,
) {
    val colors = BryqoTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var revealed by rememberSaveable { mutableStateOf(false) }
    val textStyle = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, color = colors.textPrimary)
    val borderColor = when {
        error != null -> colors.error
        focused -> FocusedBorder
        else -> colors.border
    }
    val fieldSemantics = Modifier
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .semantics {
            contentDescription = label
            if (error != null) error(error)
        }
    val decorator = TextFieldDecorator { inner ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(colors.surface, FieldShape)
                .border(if (focused || error != null) 1.5.dp else 1.dp, borderColor, FieldShape)
                .padding(start = 16.dp, end = if (isPassword) 4.dp else 16.dp),
        ) {
            Box(Modifier.weight(1f).padding(vertical = 14.dp)) {
                if (state.text.isEmpty() && placeholder != null) {
                    Text(placeholder, style = textStyle, color = colors.textSecondary)
                }
                inner()
            }
            if (isPassword) {
                IconButton(onClick = { revealed = !revealed }) {
                    Icon(
                        if (revealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = stringResource(
                            if (revealed) {
                                R.string.core_designsystem_hide_password
                            } else {
                                R.string.core_designsystem_show_password
                            },
                        ),
                        tint = colors.textSecondary,
                    )
                }
            }
        }
    }

    Column(modifier.fillMaxWidth().shake(error != null)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f),
            )
            labelAction?.invoke()
        }
        Spacer(Modifier.height(8.dp))
        if (isPassword) {
            BasicSecureTextField(
                state = state,
                textStyle = textStyle,
                cursorBrush = SolidColor(colors.primary),
                textObfuscationMode = if (revealed) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                keyboardOptions = keyboardOptions.copy(keyboardType = KeyboardType.Password),
                onKeyboardAction = onKeyboardAction,
                inputTransformation = inputTransformation,
                interactionSource = interaction,
                decorator = decorator,
                modifier = fieldSemantics.fillMaxWidth(),
            )
        } else {
            BasicTextField(
                state = state,
                textStyle = textStyle,
                cursorBrush = SolidColor(colors.primary),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                inputTransformation = inputTransformation,
                interactionSource = interaction,
                decorator = decorator,
                modifier = fieldSemantics.fillMaxWidth(),
            )
        }
        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                error,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = colors.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Botão redondo de voltar, com área de toque de 48 dp. */
@Composable
fun BryqoBackButton(onClick: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(40.dp).background(BryqoTheme.colors.elevatedSurface, CircleShape),
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = contentDescription,
                tint = BryqoTheme.colors.textPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Preview
@Composable
private fun BryqoTextFieldPreview() {
    BryqoTheme {
        Column(Modifier.background(BryqoTheme.colors.background).padding(16.dp)) {
            BryqoTextField(rememberTextFieldState("jenni@bryqo.app"), label = "E-mail")
            Spacer(Modifier.height(16.dp))
            BryqoTextField(rememberTextFieldState(), label = "Senha", isPassword = true, error = "Mínimo 8 caracteres")
        }
    }
}
