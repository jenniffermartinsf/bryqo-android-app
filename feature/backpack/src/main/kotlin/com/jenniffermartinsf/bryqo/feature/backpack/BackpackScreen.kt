package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreenTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSectionTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isLargeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PtBr = Locale.forLanguageTag("pt-BR")
private val DateFormat = DateTimeFormatter.ofPattern("d 'de' MMM", PtBr)

@Composable
internal fun BackpackScreen(
    onReviewClick: () -> Unit,
    onLessonReviewClick: (String) -> Unit,
    onNotesClick: (String) -> Unit,
    viewModel: BackpackViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BryqoScreen { uiState?.let { BackpackContent(it, onReviewClick, onLessonReviewClick, onNotesClick) } }
}

/** O que a pessoa carrega: como está a memória, as próximas revisões, as notas e os materiais. */
@Composable
internal fun BackpackContent(
    uiState: BackpackUiState,
    onReviewClick: () -> Unit,
    onLessonReviewClick: (String) -> Unit,
    onNotesClick: (String) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        Header(uiState.dueCount)
        MemoryStatus(uiState, onReviewClick)
        if (uiState.scheduled.isNotEmpty()) {
            BryqoDivider()
            UpcomingReviews(uiState.scheduled, onLessonReviewClick)
        }
        if (uiState.notes.isNotEmpty()) {
            Column {
                uiState.notes.forEach { unit ->
                    BryqoDivider()
                    NotesRow(unit) { onNotesClick(unit.unitId) }
                }
            }
        }
        if (uiState.materials.isNotEmpty()) {
            Column {
                BryqoDivider()
                BryqoRow(
                    stringResource(R.string.feature_backpack_materials),
                    detail = listed(uiState.materials),
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                ) { BigNumber(uiState.materials.size.formatted(), isDue = true) }
            }
        }
    }
}

@Composable
private fun Header(dueCount: Int) {
    val colors = BryqoTheme.colors
    val isUpToDate = dueCount == 0
    val tint = if (isUpToDate) colors.success else colors.sun
    val status: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                if (isUpToDate) Icons.Rounded.Verified else Icons.Rounded.Replay,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
            Text(
                if (isUpToDate) {
                    stringResource(R.string.feature_backpack_up_to_date)
                } else {
                    pluralStringResource(R.plurals.feature_backpack_due_chip, dueCount, dueCount)
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = tint,
            )
        }
    }
    val title = stringResource(R.string.feature_backpack_title)
    if (isLargeFont) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BryqoScreenTitle(title)
            status()
        }
    } else {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BryqoScreenTitle(title, Modifier.weight(1f))
            status()
        }
    }
}

/** Três situações: revisões vencidas, tudo em dia, ou mochila ainda vazia. */
@Composable
private fun MemoryStatus(uiState: BackpackUiState, onReviewClick: () -> Unit) {
    val due = uiState.dueCount
    val next = uiState.scheduled.firstOrNull()
    val title: String
    val message: String
    val mood: BrixMood
    when {
        due > 0 -> {
            title = pluralStringResource(R.plurals.feature_backpack_due_title, due, due)
            message = stringResource(R.string.feature_backpack_due_description)
            mood = BrixMood.THINKING
        }
        next == null -> {
            title = stringResource(R.string.feature_backpack_empty_title)
            message = stringResource(R.string.feature_backpack_empty_description)
            mood = BrixMood.NEUTRAL
        }
        else -> {
            title = stringResource(R.string.feature_backpack_strong_title)
            message = stringResource(
                R.string.feature_backpack_strong_description,
                relativeDay(next).lowercase(PtBr),
            )
            mood = BrixMood.HAPPY
        }
    }
    val texts: @Composable (Modifier) -> Unit = {
        Column(it.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = BryqoTheme.colors.textPrimary)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = BryqoTheme.colors.textSecondary,
            )
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (isHugeFont) {
            BrixAvatar(mood = mood, size = 84.dp)
            texts(Modifier)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                BrixAvatar(mood = mood, size = 84.dp)
                texts(Modifier.weight(1f))
            }
        }
        if (due > 0) BryqoPrimaryButton(stringResource(R.string.feature_backpack_due_action), onReviewClick)
    }
}

@Composable
private fun UpcomingReviews(reviews: List<ScheduledReview>, onLessonReviewClick: (String) -> Unit) {
    val title = stringResource(R.string.feature_backpack_upcoming)
    val count: @Composable () -> Unit = {
        Text(
            pluralStringResource(R.plurals.feature_backpack_scheduled_count, reviews.size, reviews.size),
            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 18.sp),
            color = BryqoTheme.colors.textSecondary,
        )
    }
    Column {
        if (isLargeFont) {
            BryqoSectionTitle(title)
            count()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BryqoSectionTitle(title, Modifier.weight(1f))
                count()
            }
        }
        reviews.forEachIndexed { index, review ->
            if (index > 0) BryqoDivider()
            ReviewRow(review, onClick = { onLessonReviewClick(review.lessonId) })
        }
    }
}

/** Só uma revisão vencida abre: refazer antes da hora estragaria o intervalo do SM-2. */
@Composable
private fun ReviewRow(review: ScheduledReview, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val whenText = relativeDay(review)
    val detail = if (review.isDue) {
        whenText
    } else {
        stringResource(R.string.feature_backpack_review_date, whenText, review.date.format(DateFormat))
    }
    val description = stringResource(R.string.feature_backpack_review_a11y, review.lessonTitle, detail, review.strength)
    BryqoRow(
        title = review.lessonTitle,
        detail = detail,
        onClick = if (review.isDue) onClick else null,
        leading = {
            Spacer(Modifier.size(9.dp).background(if (review.isDue) colors.sun else colors.river, CircleShape))
        },
        trailing = { BigNumber(stringResource(R.string.feature_backpack_strength, review.strength), review.isDue) },
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = description
            if (review.isDue) {
                onClick {
                    onClick()
                    true
                }
            }
        },
    )
}

@Composable
private fun BigNumber(text: String, isDue: Boolean) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
        color = if (isDue) BryqoTheme.colors.sun else BryqoTheme.colors.success,
    )
}

@Composable
private fun NotesRow(unit: UnitNotes, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    BryqoRow(
        title = stringResource(R.string.feature_backpack_notes_title, unit.unitTitle),
        detail = pluralStringResource(R.plurals.feature_backpack_notes_count, unit.notes.size, unit.notes.size),
        onClick = onClick,
        leading = {
            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = colors.sun)
        },
        trailing = {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
            )
        },
    )
}

@Composable
private fun relativeDay(review: ScheduledReview): String = when {
    review.isDue -> stringResource(R.string.feature_backpack_available)
    review.daysUntil <= 0 -> stringResource(R.string.feature_backpack_today)
    review.daysUntil == 1 -> stringResource(R.string.feature_backpack_tomorrow)
    else -> pluralStringResource(R.plurals.feature_backpack_in_days, review.daysUntil, review.daysUntil)
}

/** "Madeira, Pedra e Corda". */
@Composable
private fun listed(names: List<String>): String = if (names.size < 2) {
    names.joinToString()
} else {
    stringResource(R.string.feature_backpack_list_and, names.dropLast(1).joinToString(), names.last())
}

@Preview(widthDp = 390, heightDp = 860)
@Preview(widthDp = 360, heightDp = 1500, fontScale = 2f)
@Composable
private fun BackpackPreview() {
    val tomorrow = LocalDate.of(2026, 11, 3)
    BryqoTheme {
        BryqoScreen {
            BackpackContent(
                BackpackUiState(
                    dueCount = 1,
                    scheduled = listOf(
                        ScheduledReview("l1", "Instruções Precisas", tomorrow, 0, 100, isDue = true),
                        ScheduledReview("l2", "Decisões e Condições", tomorrow, 1, 100, isDue = false),
                    ),
                    notes = listOf(
                        UnitNotes(
                            "u1",
                            "Lógica de Programação",
                            listOf(
                                Note("Instruções Precisas", "Precisão é tudo", "…"),
                                Note("Decisões", "Se, senão", "…"),
                            ),
                        ),
                    ),
                    materials = listOf("Pedra", "Madeira"),
                ),
                onReviewClick = {},
                onLessonReviewClick = {},
                onNotesClick = {},
            )
        }
    }
}
