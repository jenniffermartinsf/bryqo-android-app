package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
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
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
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
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(Modifier.widthIn(max = BryqoLayout.readableWidth).weight(1f)) {
            if (uiState.isBlocked) {
                Underage(Modifier.weight(1f))
            } else {
                BirthDate(uiState, onDateChange, onContinue, Modifier.weight(1f))
                BryqoPrimaryButton(
                    text = stringResource(R.string.feature_onboarding_continue),
                    onClick = onContinue,
                    enabled = uiState.canContinue,
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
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
        BrixAvatar(mood = BrixMood.HAPPY, size = 88.dp)
        Spacer(Modifier.height(16.dp))
        StepTag(stringResource(R.string.feature_onboarding_age_tag))
        Spacer(Modifier.height(10.dp))
        StepTitle(stringResource(R.string.feature_onboarding_age_title))
        Spacer(Modifier.height(10.dp))
        StepDescription(stringResource(R.string.feature_onboarding_age_description))
        Spacer(Modifier.height(24.dp))
        DateField(uiState.digits, uiState.isInvalid, onDateChange, onContinue)
        if (uiState.isInvalid) {
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.feature_onboarding_age_invalid),
                style = MaterialTheme.typography.bodySmall,
                color = BryqoTheme.colors.error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** Só números: as barras aparecem sozinhas. */
@Composable
private fun DateField(digits: String, isInvalid: Boolean, onDateChange: (String) -> Unit, onDone: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val label = stringResource(R.string.feature_onboarding_age_label)
    val fieldState = rememberTextFieldState(initialText = digits)
    val currentOnDateChange by rememberUpdatedState(onDateChange)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { currentOnDateChange(it) }
    }
    BasicTextField(
        state = fieldState,
        lineLimits = TextFieldLineLimits.SingleLine,
        inputTransformation = DigitsOnly,
        outputTransformation = DateSlashes,
        textStyle = DateStyle.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        onKeyboardAction = { onDone() },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        decorator = { inner ->
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface, shape)
                    .border(1.5.dp, if (isInvalid) colors.error else colors.border, shape)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                if (fieldState.text.isEmpty()) {
                    Text(
                        stringResource(R.string.feature_onboarding_age_placeholder),
                        style = DateStyle,
                        color = colors.textSecondary,
                    )
                }
                inner()
            }
        },
    )
}

private val DateStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    fontWeight = FontWeight.SemiBold,
)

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
private fun Underage(modifier: Modifier = Modifier) {
    StepBody(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        BrixAvatar(mood = BrixMood.NEUTRAL, size = 144.dp)
        Spacer(Modifier.height(24.dp))
        StepTitle(
            stringResource(R.string.feature_onboarding_age_blocked_title, AgeRules.MIN_AGE),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.feature_onboarding_age_blocked_message),
            style = MaterialTheme.typography.bodyMedium,
            color = OnboardingColors.Body,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun AgePreview() {
    BryqoTheme { AgeContent(AgeUiState(digits = "03052001"), {}, {}, {}, {}) }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun AgeBlockedPreview() {
    BryqoTheme { AgeContent(AgeUiState(isBlocked = true), {}, {}, {}, {}) }
}
