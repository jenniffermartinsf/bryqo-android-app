package com.jenniffermartinsf.bryqo.feature.valley

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

@Composable
internal fun ValleyScreen(viewModel: ValleyViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ValleyContent(uiState)
}

@Composable
internal fun ValleyContent(uiState: ValleyUiState?) {
    BryqoScreen {
        if (uiState == null) return@BryqoScreen
        BryqoPlaceholder(
            title = stringResource(R.string.feature_valley_greeting, uiState.displayName),
            description = pluralStringResource(
                R.plurals.feature_valley_description,
                uiState.totalLessons,
                uiState.completedLessons,
                uiState.totalLessons,
                uiState.level.number,
                uiState.level.name,
            ),
        ) {
            Text(
                stringResource(R.string.feature_valley_daily_goal, uiState.dailyXp, uiState.dailyGoalXp),
                style = MaterialTheme.typography.labelMedium,
                color = BryqoTheme.colors.ink.sun,
            )
            BryqoProgressBar(uiState.dailyGoalProgress, color = BryqoTheme.colors.sun)
        }
    }
}
