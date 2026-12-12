package com.jenniffermartinsf.bryqo.feature.backpack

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
internal fun BackpackScreen(viewModel: BackpackViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackpackContent(uiState)
}

@Composable
internal fun BackpackContent(uiState: BackpackUiState) {
    BryqoScreen {
        BryqoPlaceholder(
            title = stringResource(R.string.feature_backpack_title),
            description = if (uiState.materials.isEmpty()) {
                stringResource(R.string.feature_backpack_empty)
            } else {
                uiState.materials.sumOf {
                    it.count
                }.let { pluralStringResource(R.plurals.feature_backpack_count, it, it) }
            },
        ) {
            uiState.materials.forEach {
                Text(
                    "${it.name} × ${it.count}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = BryqoTheme.colors.textPrimary,
                )
            }
        }
    }
}
