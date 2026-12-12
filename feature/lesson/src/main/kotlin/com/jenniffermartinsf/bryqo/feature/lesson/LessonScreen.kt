package com.jenniffermartinsf.bryqo.feature.lesson

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPlaceholder
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen

@Composable
internal fun LessonScreen(onClose: () -> Unit, viewModel: LessonViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LessonContent(uiState, onComplete = { viewModel.complete() }, onClose = onClose)
}

@Composable
internal fun LessonContent(uiState: LessonUiState, onComplete: () -> Unit, onClose: () -> Unit) {
    BryqoScreen {
        when (uiState) {
            LessonUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            LessonUiState.NotFound -> BryqoPlaceholder(
                title = stringResource(R.string.feature_lesson_not_found),
                description = stringResource(R.string.feature_lesson_not_found_description),
            ) { BryqoPrimaryButton(stringResource(R.string.feature_lesson_close), onClose) }
            is LessonUiState.InProgress -> BryqoPlaceholder(
                title = uiState.lesson.title,
                description = pluralStringResource(
                    R.plurals.feature_lesson_description,
                    uiState.lesson.steps.size,
                    uiState.lesson.steps.size,
                    uiState.lesson.estimatedMinutes,
                    uiState.lesson.xpReward,
                ),
            ) { BryqoPrimaryButton(stringResource(R.string.feature_lesson_complete), onComplete) }
            is LessonUiState.Completed -> BryqoPlaceholder(
                title = stringResource(R.string.feature_lesson_completed, uiState.result.xpEarned),
                description = uiState.lesson.title,
            ) { BryqoPrimaryButton(stringResource(R.string.feature_lesson_close), onClose) }
        }
    }
}
