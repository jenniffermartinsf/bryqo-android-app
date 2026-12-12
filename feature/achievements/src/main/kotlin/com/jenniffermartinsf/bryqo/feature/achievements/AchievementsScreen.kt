package com.jenniffermartinsf.bryqo.feature.achievements

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

@Composable
internal fun AchievementsScreen(viewModel: AchievementsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    AchievementsContent(uiState)
}

@Composable
internal fun AchievementsContent(uiState: AchievementsUiState) {
    BryqoScreen {
        BryqoPlaceholder(
            title = stringResource(R.string.feature_achievements_title),
            description = pluralStringResource(
                R.plurals.feature_achievements_count,
                uiState.achievements.size,
                uiState.earnedCount,
                uiState.achievements.size,
            ),
        ) {
            uiState.achievements.forEach { item ->
                val status = stringResource(
                    if (item.earned) R.string.feature_achievements_earned else R.string.feature_achievements_locked,
                )
                Text(
                    "${item.achievement.title} · $status",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.earned) BryqoTheme.colors.textPrimary else BryqoTheme.colors.textSecondary,
                )
            }
        }
    }
}
