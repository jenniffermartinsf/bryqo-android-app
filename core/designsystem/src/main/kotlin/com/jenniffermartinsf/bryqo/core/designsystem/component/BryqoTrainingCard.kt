package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

enum class TrainingCardState { NEEDS_LESSON, READY, DONE_TODAY }

/** O Treino do dia, igual no Vale e na Trilha. Antes da primeira lição, só explica quando começa. */
@Composable
fun BryqoTrainingCard(state: TrainingCardState, onStart: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    val ready = state == TrainingCardState.READY
    Column(
        modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, if (ready) colors.primary.copy(alpha = 0.45f) else colors.border, shape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.core_designsystem_training_label).uppercase(),
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, letterSpacing = 1.sp),
                    color = colors.primary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(
                        when (state) {
                            TrainingCardState.NEEDS_LESSON -> R.string.core_designsystem_training_locked_title
                            TrainingCardState.READY -> R.string.core_designsystem_training_ready_title
                            TrainingCardState.DONE_TODAY -> R.string.core_designsystem_training_done_title
                        },
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(
                        when (state) {
                            TrainingCardState.NEEDS_LESSON -> R.string.core_designsystem_training_locked_detail
                            TrainingCardState.READY -> R.string.core_designsystem_training_ready_detail
                            TrainingCardState.DONE_TODAY -> R.string.core_designsystem_training_done_detail
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
            Spacer(Modifier.width(12.dp))
            BrixAvatar(
                size = 72.dp,
                mood = when (state) {
                    TrainingCardState.NEEDS_LESSON -> BrixMood.NEUTRAL
                    TrainingCardState.READY -> BrixMood.THINKING
                    TrainingCardState.DONE_TODAY -> BrixMood.HAPPY
                },
            )
        }
        when (state) {
            TrainingCardState.NEEDS_LESSON -> Unit
            TrainingCardState.READY -> {
                Spacer(Modifier.height(16.dp))
                BryqoPrimaryButton(stringResource(R.string.core_designsystem_training_start), onStart)
            }
            TrainingCardState.DONE_TODAY -> {
                Spacer(Modifier.height(16.dp))
                BryqoSecondaryButton(
                    stringResource(R.string.core_designsystem_training_again),
                    onStart,
                    leadingIcon = Icons.Rounded.Replay,
                )
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun BryqoTrainingCardPreview() {
    BryqoTheme {
        Column {
            TrainingCardState.entries.forEach { BryqoTrainingCard(it, onStart = {}) }
        }
    }
}
