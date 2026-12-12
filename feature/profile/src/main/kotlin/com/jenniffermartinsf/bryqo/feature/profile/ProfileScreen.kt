package com.jenniffermartinsf.bryqo.feature.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen

@Composable
internal fun ProfileScreen(viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileContent(uiState)
}

@Composable
internal fun ProfileContent(uiState: ProfileUiState?) {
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
        )
    }
}
