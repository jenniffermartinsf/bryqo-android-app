package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal

@Composable
internal fun OnboardingScreen(onFinished: () -> Unit, viewModel: OnboardingViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OnboardingContent(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onDailyGoalChange = viewModel::onDailyGoalChange,
        onStart = { viewModel.finish(onFinished) },
    )
}

@Composable
internal fun OnboardingContent(
    uiState: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onDailyGoalChange: (DailyGoal) -> Unit,
    onStart: () -> Unit,
) {
    BryqoScreen {
        BryqoPlaceholder(
            title = stringResource(R.string.feature_onboarding_title),
            description = stringResource(R.string.feature_onboarding_description),
        ) {
            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.feature_onboarding_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.feature_onboarding_daily_goal),
                style = MaterialTheme.typography.titleMedium,
                color = BryqoTheme.colors.textPrimary,
            )
            FlowRow {
                DailyGoal.entries.forEach { goal ->
                    FilterChip(
                        selected = goal == uiState.dailyGoal,
                        onClick = { onDailyGoalChange(goal) },
                        label = { Text("${goal.title} · ${goal.xp} XP") },
                    )
                }
            }
            BryqoPrimaryButton(stringResource(R.string.feature_onboarding_start), onStart, enabled = !uiState.isSaving)
        }
    }
}
