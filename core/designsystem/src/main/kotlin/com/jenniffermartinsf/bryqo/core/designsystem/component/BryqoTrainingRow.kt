package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

enum class TrainingRowState { NEEDS_LESSON, READY, DONE_TODAY }

/** A entrada do Treino do dia, igual no Vale e em Aprender. Antes da primeira lição, só diz quando começa. */
@Composable
fun BryqoTrainingRow(state: TrainingRowState, onStart: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val done = state == TrainingRowState.DONE_TODAY
    BryqoRow(
        title = stringResource(
            if (done) R.string.core_designsystem_training_done_title else R.string.core_designsystem_training_title,
        ),
        detail = stringResource(
            when (state) {
                TrainingRowState.NEEDS_LESSON -> R.string.core_designsystem_training_locked_detail
                TrainingRowState.READY -> R.string.core_designsystem_training_ready_detail
                TrainingRowState.DONE_TODAY -> R.string.core_designsystem_training_done_detail
            },
        ),
        onClick = onStart.takeIf { state != TrainingRowState.NEEDS_LESSON },
        leading = {
            BrixAvatar(
                size = 56.dp,
                mood = when (state) {
                    TrainingRowState.NEEDS_LESSON -> BrixMood.NEUTRAL
                    TrainingRowState.READY -> BrixMood.THINKING
                    TrainingRowState.DONE_TODAY -> BrixMood.HAPPY
                },
            )
        },
        trailing = {
            Icon(
                when (state) {
                    TrainingRowState.NEEDS_LESSON -> Icons.Rounded.Lock
                    TrainingRowState.READY -> Icons.Rounded.PlayCircle
                    TrainingRowState.DONE_TODAY -> Icons.Rounded.CheckCircle
                },
                contentDescription = null,
                tint = if (state == TrainingRowState.NEEDS_LESSON) colors.stone else colors.primary,
                modifier = Modifier.size(28.dp),
            )
        },
        modifier = modifier.semantics(mergeDescendants = true) {},
    )
}

@Preview(widthDp = 360)
@Composable
private fun BryqoTrainingRowPreview() {
    BryqoTheme {
        Column {
            TrainingRowState.entries.forEach { BryqoTrainingRow(it, onStart = {}) }
        }
    }
}
