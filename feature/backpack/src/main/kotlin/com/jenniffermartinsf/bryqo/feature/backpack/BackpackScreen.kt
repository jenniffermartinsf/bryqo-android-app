package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object BackpackColors {
    val Eyebrow = Color(0xFF6793B4)
    val Chip = Color(0xFF262B27)
    val IconBox = Color(0xFF262B27)
    val SuccessBox = Color(0xFF2D3C31)
    val SuccessBorder = Color(0xFF3A503F)
    val Calendar = Color(0xFF8FCDFF)
    val StrengthBorder = Color(0xFF3A4C3F)
    val NotesBox = Color(0xFF3D3822)
    val Divider = Color(0xFF2A312B)
}

internal val MonoSmall = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 1.sp,
    fontWeight = FontWeight.Medium,
)

private val DateFormat = DateTimeFormatter.ofPattern("d 'de' MMM", Locale.forLanguageTag("pt-BR"))

@Composable
internal fun BackpackScreen(
    onReviewClick: () -> Unit,
    onLessonReviewClick: (String) -> Unit,
    onNotesClick: (String) -> Unit,
    viewModel: BackpackViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    uiState?.let { BackpackContent(it, onReviewClick, onLessonReviewClick, onNotesClick) }
}

@Composable
internal fun BackpackContent(
    uiState: BackpackUiState,
    onReviewClick: () -> Unit,
    onLessonReviewClick: (String) -> Unit,
    onNotesClick: (String) -> Unit,
) {
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            BackpackHeader(uiState.dueCount)
            Spacer(Modifier.height(24.dp))
            StatusCard(uiState, onReviewClick)
            if (uiState.scheduled.isNotEmpty()) {
                Spacer(Modifier.height(28.dp))
                UpcomingReviews(uiState.scheduled, onLessonReviewClick)
            }
            uiState.notes.forEach { unit ->
                Spacer(Modifier.height(16.dp))
                NotesCard(unit, onClick = { onNotesClick(unit.unitId) })
            }
        }
    }
}

@Composable
private fun BackpackHeader(dueCount: Int) {
    val colors = BryqoTheme.colors
    Row(verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.feature_backpack_eyebrow).uppercase(),
                style = MonoSmall,
                color = BackpackColors.Eyebrow,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.feature_backpack_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
        }
        val upToDate = dueCount == 0
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(bottom = 6.dp)
                .background(BackpackColors.Chip, CircleShape)
                .border(1.dp, colors.border, CircleShape)
                .padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        ) {
            Icon(
                if (upToDate) Icons.Rounded.Verified else Icons.Rounded.Replay,
                contentDescription = null,
                tint = if (upToDate) colors.primary else colors.sun,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (upToDate) {
                    stringResource(R.string.feature_backpack_up_to_date)
                } else {
                    pluralStringResource(R.plurals.feature_backpack_due_chip, dueCount, dueCount)
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
            )
        }
    }
}

/** Três situações: revisões vencidas, tudo em dia, ou mochila ainda vazia. */
@Composable
private fun StatusCard(uiState: BackpackUiState, onReviewClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    val due = uiState.dueCount
    val empty = uiState.scheduled.isEmpty()
    val (icon, tint, box) = when {
        due > 0 -> Triple(Icons.Rounded.Replay, colors.sun, BackpackColors.NotesBox)
        empty -> Triple(Icons.Rounded.Backpack, colors.textSecondary, BackpackColors.IconBox)
        else -> Triple(Icons.Rounded.Psychology, colors.primary, BackpackColors.SuccessBox)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, if (due > 0) colors.sun.copy(alpha = 0.4f) else BackpackColors.SuccessBorder, shape)
            .padding(20.dp),
    ) {
        Row {
            IconBox(icon, tint, box, size = 48.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        due > 0 -> pluralStringResource(R.plurals.feature_backpack_due_title, due, due)
                        empty -> stringResource(R.string.feature_backpack_empty_title)
                        else -> stringResource(R.string.feature_backpack_strong_title)
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(
                        when {
                            due > 0 -> R.string.feature_backpack_due_description
                            empty -> R.string.feature_backpack_empty_description
                            else -> R.string.feature_backpack_strong_description
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }
        }
        if (due > 0) {
            Spacer(Modifier.height(18.dp))
            BryqoPrimaryButton(text = stringResource(R.string.feature_backpack_due_action), onClick = onReviewClick)
        }
    }
}

@Composable
private fun UpcomingReviews(reviews: List<ScheduledReview>, onLessonReviewClick: (String) -> Unit) {
    val colors = BryqoTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.feature_backpack_upcoming),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
            color = colors.textPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Text(
            pluralStringResource(R.plurals.feature_backpack_scheduled_count, reviews.size, reviews.size),
            style = MonoSmall,
            color = colors.textSecondary,
        )
    }
    Spacer(Modifier.height(12.dp))
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape),
    ) {
        reviews.forEachIndexed { index, review ->
            if (index > 0) HorizontalDivider(color = BackpackColors.Divider)
            ReviewRow(review, onClick = { onLessonReviewClick(review.lessonId) })
        }
    }
}

/** Uma revisão vencida já pode ser feita; as futuras só informam a data. */
@Composable
private fun ReviewRow(review: ScheduledReview, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val due = review.daysUntil <= 0
    val whenText = relativeDay(review.daysUntil)
    val dateText = stringResource(R.string.feature_backpack_review_date, whenText, review.date.format(DateFormat))
    val description =
        stringResource(R.string.feature_backpack_review_a11y, review.lessonTitle, dateText, review.strength)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (due) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        IconBox(
            Icons.Rounded.CalendarMonth,
            if (due) colors.sun else BackpackColors.Calendar,
            BackpackColors.IconBox,
            40.dp,
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                review.lessonTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                dateText,
                style = MaterialTheme.typography.bodyMedium,
                color = if (due) colors.sun else colors.textSecondary,
            )
        }
        Spacer(Modifier.width(8.dp))
        StrengthBadge(review.strength)
    }
}

@Composable
private fun StrengthBadge(strength: Int) {
    val colors = BryqoTheme.colors
    val tint = when {
        strength >= 80 -> colors.primary
        strength >= 50 -> colors.sun
        else -> colors.coral
    }
    Text(
        stringResource(R.string.feature_backpack_strength, strength),
        style = MonoSmall.copy(fontSize = 11.sp, letterSpacing = 0.5.sp),
        color = tint,
        modifier = Modifier
            .background(BackpackColors.Chip, RoundedCornerShape(8.dp))
            .border(1.dp, BackpackColors.StrengthBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

@Composable
private fun NotesCard(unit: UnitNotes, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        IconBox(Icons.AutoMirrored.Rounded.MenuBook, colors.sun, BackpackColors.NotesBox, 40.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.feature_backpack_notes_title, unit.unitTitle),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                pluralStringResource(R.plurals.feature_backpack_notes_count, unit.notes.size, unit.notes.size),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.textPrimary)
    }
}

@Composable
internal fun IconBox(icon: ImageVector, tint: Color, background: Color, size: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(background, RoundedCornerShape(size * 0.3f)),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun relativeDay(daysUntil: Int): String = when {
    daysUntil < 0 -> stringResource(R.string.feature_backpack_overdue)
    daysUntil == 0 -> stringResource(R.string.feature_backpack_today)
    daysUntil == 1 -> stringResource(R.string.feature_backpack_tomorrow)
    else -> pluralStringResource(R.plurals.feature_backpack_in_days, daysUntil, daysUntil)
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun BackpackPreview() {
    val tomorrow = LocalDate.of(2026, 11, 3)
    BryqoTheme {
        BackpackContent(
            BackpackUiState(
                dueCount = 0,
                scheduled = listOf(
                    ScheduledReview("l1", "Instruções Precisas", tomorrow, 1, 100),
                    ScheduledReview("l2", "Decisões e Condições", tomorrow, 1, 100),
                ),
                notes = listOf(
                    UnitNotes(
                        "u1",
                        "Lógica",
                        listOf(Note("Instruções Precisas", "Precisão é tudo", "…"), Note("Decisões", "Se, senão", "…")),
                    ),
                ),
            ),
            onReviewClick = {},
            onLessonReviewClick = {},
            onNotesClick = {},
        )
    }
}
