package com.jenniffermartinsf.bryqo.feature.review

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen

@Composable
internal fun ReviewScreen(onLessonClick: (String) -> Unit, viewModel: ReviewViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReviewContent(uiState, onLessonClick)
}

/** Esqueleto: a Fase 4 traz a lista de revisões e a agenda em RecyclerView (interop com Views). */
@Composable
internal fun ReviewContent(uiState: ReviewUiState, onLessonClick: (String) -> Unit) {
    BryqoScreen {
        BryqoPlaceholder(
            title = stringResource(R.string.feature_review_title),
            description = if (uiState.due.isEmpty()) {
                stringResource(R.string.feature_review_empty)
            } else {
                pluralStringResource(R.plurals.feature_review_due, uiState.due.size, uiState.due.size)
            },
        ) {
            uiState.due.forEach { review -> BryqoPrimaryButton(review.title, { onLessonClick(review.lessonId) }) }
        }
    }
}
