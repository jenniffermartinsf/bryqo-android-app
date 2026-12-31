package com.jenniffermartinsf.bryqo.feature.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetric
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetricStrip
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel

/** O fim do treino ou da revisão: o Brix, o que foi conquistado e que base ficou mais firme. */
@Composable
internal fun PracticeCompletion(state: PracticeUiState.Completed, actions: PracticeActions) {
    val wentWell = state.correctCount * 2 >= state.questionCount
    var cheers by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(Unit) {
        if (!wentWell) return@LaunchedEffect
        cheers++
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
    }
    BryqoScreen {
        Column(Modifier.fillMaxSize()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 16.dp),
            ) {
                LivingBrix(
                    mood = if (wentWell) BrixMood.HAPPY else BrixMood.THINKING,
                    size = 168.dp,
                    cheers = cheers,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BryqoTopicTitle(
                        stringResource(
                            if (state.reviewedLessonId != null) {
                                R.string.feature_practice_review_done
                            } else {
                                R.string.feature_practice_done
                            },
                        ),
                    )
                    Text(
                        message(state),
                        style = MaterialTheme.typography.bodyLarge,
                        color = BryqoTheme.colors.textSecondary,
                    )
                }
                BryqoDivider()
                BryqoMetricStrip(metrics(state))
                if (state.firmed.isNotEmpty()) Column { state.firmed.forEach { FirmedRow(it) } }
            }
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 4.dp)) {
                BryqoPrimaryButton(stringResource(R.string.feature_practice_close), actions.onClose)
                val lessonId = state.reviewedLessonId
                if (lessonId != null) {
                    BryqoTextButton(
                        stringResource(R.string.feature_practice_read_lesson),
                        onClick = { actions.onReadLesson(lessonId) },
                    )
                } else {
                    BryqoTextButton(stringResource(R.string.feature_practice_train_more), actions.onTrainMore)
                }
            }
        }
    }
}

@Composable
private fun message(state: PracticeUiState.Completed): String = when {
    state.reviewedLessonTitle != null ->
        stringResource(R.string.feature_practice_done_review, state.reviewedLessonTitle)
    state.challengeSolved -> stringResource(R.string.feature_practice_done_challenge)
    state.isPastDailyReward && state.xpEarned == 0 -> stringResource(R.string.feature_practice_no_more_xp)
    else -> stringResource(R.string.feature_practice_done_message)
}

@Composable
private fun metrics(state: PracticeUiState.Completed): List<BryqoMetric> = buildList {
    val colors = BryqoTheme.colors
    if (state.xpEarned > 0) {
        add(BryqoMetric("+${state.xpEarned}", stringResource(R.string.feature_practice_xp_earned), colors.sun))
    }
    add(
        BryqoMetric(
            stringResource(R.string.feature_practice_counter, state.correctCount, state.questionCount),
            pluralStringResource(R.plurals.feature_practice_correct, state.questionCount),
            colors.success,
        ),
    )
    state.streakDays?.let {
        add(BryqoMetric(it.formatted(), pluralStringResource(R.plurals.feature_practice_streak, it), colors.coral))
    }
}

@Composable
private fun FirmedRow(concept: FirmedConcept) {
    BryqoDivider()
    BryqoRow(
        title = stringResource(R.string.feature_practice_firmed_label),
        detail = stringResource(
            R.string.feature_practice_firmed,
            concept.lessonTitle,
            stringResource(concept.level.label),
        ),
        modifier = Modifier.semantics(mergeDescendants = true) {},
        leading = {
            Icon(
                Icons.Rounded.Verified,
                contentDescription = null,
                tint = BryqoTheme.colors.success,
                modifier = Modifier.size(28.dp),
            )
        },
    )
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun CompletedPreview() {
    BryqoTheme {
        PracticeContent(
            PracticeUiState.Completed(
                correctCount = 4,
                questionCount = 5,
                xpEarned = 12,
                firmed = listOf(FirmedConcept("Busca Linear", MasteryLevel.UNDERSTAND)),
                streakDays = 6,
            ),
            PracticeActions(),
        )
    }
}
