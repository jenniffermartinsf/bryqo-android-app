package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.isDigitsOnly
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.component.shake
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.age.AgeRules
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun AgeScreen(viewModel: AgeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AgeContent(
        uiState = uiState,
        onDateChange = viewModel::onDateChange,
        onContinue = viewModel::onContinue,
        onFixDate = viewModel::onFixDate,
        onConfirmDate = viewModel::onConfirmDate,
    )
}

/** A pergunta não diz qual é a idade mínima: assim ninguém é levado a inventar uma data. */
@Composable
internal fun AgeContent(
    uiState: AgeUiState,
    onDateChange: (String) -> Unit,
    onContinue: () -> Unit,
    onFixDate: () -> Unit,
    onConfirmDate: () -> Unit,
) {
    BryqoScreen {
        if (uiState.isBlocked) {
            Underage()
        } else {
            Column {
                BirthDate(uiState, onDateChange, onContinue, Modifier.weight(1f))
                BryqoPrimaryButton(
                    text = stringResource(R.string.feature_onboarding_continue),
                    onClick = onContinue,
                    state = if (uiState.canContinue) {
                        BryqoButtonState.Normal
                    } else {
                        BryqoButtonState.Disabled(stringResource(R.string.feature_onboarding_age_missing))
                    },
                    modifier = Modifier
                        .padding(horizontal = BryqoTheme.spacing.xl)
                        .padding(top = BryqoTheme.spacing.sm, bottom = BryqoTheme.spacing.xl),
                )
            }
        }
    }
    uiState.confirming?.let { date -> ConfirmDateDialog(date, onFixDate, onConfirmDate) }
}

@Composable
private fun BirthDate(
    uiState: AgeUiState,
    onDateChange: (String) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StepBody(modifier) {
        LivingBrix(mood = BrixMood.HAPPY, size = 88.dp)
        StepTitle(stringResource(R.string.feature_onboarding_age_title), Modifier.padding(top = BryqoTheme.spacing.lg))
        StepDescription(stringResource(R.string.feature_onboarding_age_description))
        DateField(uiState.digits, uiState.isInvalid, onDateChange, onContinue)
        if (uiState.isInvalid) {
            Text(
                stringResource(R.string.feature_onboarding_age_invalid),
                style = MaterialTheme.typography.bodyMedium,
                color = BryqoTheme.colors.error,
                modifier = Modifier
                    .padding(top = BryqoTheme.spacing.sm)
                    .semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Só números: as barras aparecem sozinhas, e o que falta digitar fica apagado. */
@Composable
private fun DateField(digits: String, isInvalid: Boolean, onDateChange: (String) -> Unit, onDone: () -> Unit) {
    val colors = BryqoTheme.colors
    val label = stringResource(R.string.feature_onboarding_age_label)
    val template = stringResource(R.string.feature_onboarding_age_placeholder)
    var focused by remember { mutableStateOf(false) }
    val fieldState = rememberTextFieldState(initialText = digits)
    val currentOnDateChange by rememberUpdatedState(onDateChange)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { currentOnDateChange(it) }
    }
    val style = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        fontWeight = FontWeight.Bold,
    )
    // Dez letras na mesma linha: elas param de crescer antes de a data quebrar.
    LimitedFontScale(max = 1.3f) {
        BasicTextField(
            state = fieldState,
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = DigitsOnly,
            outputTransformation = DateSlashes,
            textStyle = style.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            onKeyboardAction = { onDone() },
            modifier = Modifier
                .padding(top = BryqoTheme.spacing.xl)
                .fillMaxWidth()
                .shake(isInvalid)
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = label },
            decorator = { inner ->
                Column(verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm)) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.fillMaxWidth().heightIn(min = BryqoLayout.minTouchTarget),
                    ) {
                        // Letras de largura fixa: o que falta começa onde o digitado termina.
                        val typed = fieldState.text.length.let { it + slashesIn(it) }
                        Text(
                            " ".repeat(typed) + template.drop(typed),
                            style = style,
                            color = colors.textSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.clearAndSetSemantics { },
                        )
                        inner()
                    }
                    WritingLine(isActive = focused, isError = isInvalid)
                }
            },
        )
    }
}

/** Quantas barras já aparecem depois de [digits] números. */
private fun slashesIn(digits: Int): Int = when {
    digits > 4 -> 2
    digits > 2 -> 1
    else -> 0
}

private val DigitsOnly = InputTransformation {
    if (!asCharSequence().isDigitsOnly() || length > AgeRules.DATE_DIGITS) revertAllChanges()
}

private val DateSlashes = OutputTransformation {
    if (length > 4) insert(4, "/")
    if (length > 2) insert(2, "/")
}

@Composable
private fun ConfirmDateDialog(date: LocalDate, onFix: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onFix,
        title = { Text(stringResource(R.string.feature_onboarding_age_confirm_title)) },
        text = { Text(stringResource(R.string.feature_onboarding_age_confirm_message, birthDateLabel(date))) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.feature_onboarding_age_confirm_yes)) }
        },
        dismissButton = {
            TextButton(onClick = onFix) { Text(stringResource(R.string.feature_onboarding_age_confirm_fix)) }
        },
        containerColor = BryqoTheme.colors.surface,
    )
}

/** "3 de maio de 2010"; o primeiro dia do mês é "1º". */
internal fun birthDateLabel(date: LocalDate): String {
    val day = if (date.dayOfMonth == 1) "1º" else "d"
    return date.format(DateTimeFormatter.ofPattern("$day 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR")))
}

@Composable
private fun Underage() {
    StepBody(horizontalAlignment = Alignment.CenterHorizontally) {
        LivingBrix(mood = BrixMood.NEUTRAL, size = 144.dp)
        StepTitle(
            stringResource(R.string.feature_onboarding_age_blocked_title, AgeRules.MIN_AGE),
            Modifier.padding(top = BryqoTheme.spacing.xl),
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.feature_onboarding_age_blocked_message),
            style = MaterialTheme.typography.bodyLarge,
            color = OnboardingBody,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = BryqoTheme.spacing.md),
        )
    }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun AgePreview() {
    BryqoTheme { AgeContent(AgeUiState(digits = "0305"), {}, {}, {}, {}) }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun AgeBlockedPreview() {
    BryqoTheme { AgeContent(AgeUiState(isBlocked = true), {}, {}, {}, {}) }
}
