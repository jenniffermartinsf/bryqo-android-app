package com.jenniffermartinsf.bryqo.feature.profile

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.AppearancePreference

@Composable
internal fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(uiState, onAppearanceChange = viewModel::setAppearance)
}

@Composable
internal fun ProfileContent(uiState: ProfileUiState?, onAppearanceChange: (AppearancePreference) -> Unit) {
    BryqoScreen {
        if (uiState == null) return@BryqoScreen
        BryqoPlaceholder(
            title = uiState.displayName.ifEmpty { stringResource(R.string.feature_profile_title) },
            description = stringResource(
                R.string.feature_profile_summary,
                uiState.level.number,
                uiState.level.name,
                uiState.xp,
                pluralStringResource(R.plurals.feature_profile_streak, uiState.streakDays, uiState.streakDays),
            ),
        ) {
            Text(
                stringResource(R.string.feature_profile_appearance),
                style = MaterialTheme.typography.titleMedium,
                color = BryqoTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            Row(Modifier.selectableGroup()) {
                AppearancePreference.entries.forEach { option ->
                    FilterChip(
                        selected = option == uiState.appearance,
                        onClick = { onAppearanceChange(option) },
                        label = { Text(option.title) },
                    )
                }
            }
        }
    }
}
