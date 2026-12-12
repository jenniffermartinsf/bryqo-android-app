package com.jenniffermartinsf.bryqo.feature.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCard
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoStatPill
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus

@Composable
internal fun LearnScreen(
    onLessonClick: (String) -> Unit,
    onReviewClick: () -> Unit,
    viewModel: LearnViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LearnContent(uiState, onLessonClick, onReviewClick)
}

/**
 * Esqueleto da trilha: lista as unidades e lições com o estado de cada uma. A Fase 4 troca esta
 * lista pelo mapa em zigue-zague e pela animação de desbloqueio.
 */
@Composable
internal fun LearnContent(uiState: LearnUiState, onLessonClick: (String) -> Unit, onReviewClick: () -> Unit) {
    BryqoScreen {
        when (uiState) {
            LearnUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
            is LearnUiState.Ready -> LearnReadyContent(uiState, onLessonClick, onReviewClick)
        }
    }
}

@Composable
private fun LearnReadyContent(state: LearnUiState.Ready, onLessonClick: (String) -> Unit, onReviewClick: () -> Unit) {
    val colors = BryqoTheme.colors
    LazyColumn(
        contentPadding = PaddingValues(BryqoTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm)) {
                BryqoStatPill(
                    Icons.Rounded.LocalFireDepartment,
                    "${state.streakDays}",
                    colors.coral,
                    colors.ink.coral,
                    pluralStringResource(R.plurals.feature_learn_streak, state.streakDays, state.streakDays),
                )
                BryqoStatPill(
                    Icons.Rounded.Star,
                    "${state.xp}",
                    colors.sun,
                    colors.ink.sun,
                    stringResource(R.string.feature_learn_xp, state.xp),
                )
                BryqoStatPill(
                    Icons.Rounded.Favorite,
                    "${state.hearts}",
                    colors.error,
                    colors.ink.error,
                    stringResource(R.string.feature_learn_hearts, state.hearts),
                )
            }
        }
        item {
            BryqoPrimaryButton(
                text = stringResource(R.string.feature_learn_reviews, state.dueReviewCount),
                onClick = onReviewClick,
                color = colors.river,
            )
        }
        items(state.units, key = { it.id }) { unit ->
            BryqoCard {
                Text(
                    unit.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Text(unit.subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                unit.lessons.forEach { lesson ->
                    LessonRow(lesson, onClick = { onLessonClick(lesson.id) })
                }
            }
        }
    }
}

@Composable
private fun LessonRow(lesson: LessonUi, onClick: () -> Unit) {
    val status = when (lesson.status) {
        LessonStatus.COMPLETED -> R.string.feature_learn_lesson_completed
        LessonStatus.AVAILABLE -> R.string.feature_learn_lesson_available
        LessonStatus.LOCKED -> R.string.feature_learn_lesson_locked
    }
    BryqoCard(onClick = onClick.takeIf { lesson.status != LessonStatus.LOCKED }) {
        Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = BryqoTheme.colors.textPrimary)
        Text(
            stringResource(status),
            style = MaterialTheme.typography.labelMedium,
            color = BryqoTheme.colors.textSecondary,
        )
    }
}

@Preview
@Composable
private fun LearnScreenPreview() {
    BryqoTheme {
        LearnContent(
            uiState = LearnUiState.Ready(
                units = listOf(
                    UnitUi(
                        "u1",
                        "Lógica de programação",
                        "Pensar passo a passo",
                        listOf(
                            LessonUi("l1", "Instruções", LessonStatus.COMPLETED),
                            LessonUi("l2", "Condições", LessonStatus.AVAILABLE),
                            LessonUi("l3", "Repetição", LessonStatus.LOCKED),
                        ),
                    ),
                ),
                xp = 120,
                streakDays = 4,
                hearts = 5,
                dueReviewCount = 2,
            ),
            onLessonClick = {},
            onReviewClick = {},
        )
    }
}
