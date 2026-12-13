package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Foundation
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TrackChanges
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal

private data class ChoiceContent(val icon: ImageVector, val tint: Color, val title: Int, val description: Int)

private fun Experience.content(primary: Color, sun: Color) = when (this) {
    Experience.NEVER_CODED -> ChoiceContent(
        Icons.Rounded.Eco,
        primary,
        R.string.feature_onboarding_experience_never_title,
        R.string.feature_onboarding_experience_never_description,
    )
    Experience.LEARNING -> ChoiceContent(
        Icons.AutoMirrored.Rounded.MenuBook,
        OnboardingColors.Blue,
        R.string.feature_onboarding_experience_learning_title,
        R.string.feature_onboarding_experience_learning_description,
    )
    Experience.KNOWS_BASICS -> ChoiceContent(
        Icons.Rounded.Terminal,
        sun,
        R.string.feature_onboarding_experience_basics_title,
        R.string.feature_onboarding_experience_basics_description,
    )
    Experience.WORKS_IN_TECH -> ChoiceContent(
        Icons.Rounded.RocketLaunch,
        OnboardingColors.Coral,
        R.string.feature_onboarding_experience_work_title,
        R.string.feature_onboarding_experience_work_description,
    )
}

private fun LearningGoal.content(primary: Color, sun: Color) = when (this) {
    LearningGoal.SOLID_FOUNDATION -> ChoiceContent(
        Icons.Rounded.Foundation,
        primary,
        R.string.feature_onboarding_goal_foundation_title,
        R.string.feature_onboarding_goal_foundation_description,
    )
    LearningGoal.INTERVIEWS -> ChoiceContent(
        Icons.Rounded.TrackChanges,
        sun,
        R.string.feature_onboarding_goal_interviews_title,
        R.string.feature_onboarding_goal_interviews_description,
    )
    LearningGoal.FILL_GAPS -> ChoiceContent(
        Icons.Rounded.Search,
        OnboardingColors.Blue,
        R.string.feature_onboarding_goal_gaps_title,
        R.string.feature_onboarding_goal_gaps_description,
    )
    LearningGoal.REVIEW_FUNDAMENTALS -> ChoiceContent(
        Icons.Rounded.Autorenew,
        OnboardingColors.Coral,
        R.string.feature_onboarding_goal_review_title,
        R.string.feature_onboarding_goal_review_description,
    )
}

@Composable
internal fun ExperienceStep(selected: Experience?, onSelect: (Experience) -> Unit) {
    val colors = BryqoTheme.colors
    ChoiceStep(
        tag = stringResource(R.string.feature_onboarding_experience_tag),
        title = stringResource(R.string.feature_onboarding_experience_title),
        options = Experience.entries,
        selected = selected,
        onSelect = onSelect,
        content = { it.content(colors.primary, colors.sun) },
    )
}

@Composable
internal fun GoalStep(selected: LearningGoal?, onSelect: (LearningGoal) -> Unit) {
    val colors = BryqoTheme.colors
    ChoiceStep(
        tag = stringResource(R.string.feature_onboarding_goal_tag),
        title = stringResource(R.string.feature_onboarding_goal_title),
        options = LearningGoal.entries,
        selected = selected,
        onSelect = onSelect,
        content = { it.content(colors.primary, colors.sun) },
    )
}

@Composable
private fun <T> ChoiceStep(
    tag: String,
    title: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    content: (T) -> ChoiceContent,
) {
    StepBody {
        StepTag(tag)
        Spacer(Modifier.height(6.dp))
        StepTitle(title)
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.selectableGroup()) {
            options.forEach { option ->
                val item = content(option)
                IconOption(
                    title = stringResource(item.title),
                    description = stringResource(item.description),
                    icon = item.icon,
                    tint = item.tint,
                    selected = option == selected,
                    onClick = { onSelect(option) },
                )
            }
        }
    }
}

private val QuizAnswer.label: Int
    get() = when (this) {
        QuizAnswer.ALGORITHM -> R.string.feature_onboarding_quiz_algorithm
        QuizAnswer.VIRUS -> R.string.feature_onboarding_quiz_virus
        QuizAnswer.RAM -> R.string.feature_onboarding_quiz_ram
        QuizAnswer.PIXEL -> R.string.feature_onboarding_quiz_pixel
    }

@Composable
internal fun QuizStep(answer: QuizAnswer?, onAnswer: (QuizAnswer) -> Unit) {
    val colors = BryqoTheme.colors
    val cardShape = RoundedCornerShape(20.dp)
    StepBody {
        StepChip(
            text = stringResource(R.string.feature_onboarding_quiz_tag),
            icon = Icons.Rounded.AutoAwesome,
            color = OnboardingColors.Amber,
            background = OnboardingColors.AmberTagBackground,
            border = OnboardingColors.AmberTagBorder,
        )
        Spacer(Modifier.height(10.dp))
        StepTitle(stringResource(R.string.feature_onboarding_quiz_title))
        Spacer(Modifier.height(8.dp))
        StepDescription(stringResource(R.string.feature_onboarding_quiz_description))
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, cardShape)
                .border(1.dp, colors.border, cardShape)
                .padding(20.dp),
        ) {
            Text(
                stringResource(R.string.feature_onboarding_quiz_question),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
                QuizAnswer.entries.forEach { option ->
                    QuizOption(
                        text = stringResource(option.label),
                        state = when {
                            option == answer && option.isCorrect -> QuizOptionState.CORRECT
                            option == answer -> QuizOptionState.WRONG
                            // Depois de um erro, o Brix mostra qual era a resposta.
                            answer != null && option.isCorrect -> QuizOptionState.REVEALED
                            else -> QuizOptionState.IDLE
                        },
                        selected = option == answer,
                        onClick = { onAnswer(option) },
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        AnimatedContent(
            targetState = answer?.isCorrect,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "brixReaction",
        ) { correct ->
            if (correct != null) BrixReaction(correct)
        }
    }
}

private enum class QuizOptionState { IDLE, CORRECT, WRONG, REVEALED }

@Composable
private fun QuizOption(text: String, state: QuizOptionState, selected: Boolean, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val background by animateColorAsState(
        when (state) {
            QuizOptionState.CORRECT -> OnboardingColors.GreenTile
            QuizOptionState.WRONG -> OnboardingColors.AmberTile
            else -> OnboardingColors.Inset
        },
        label = "quizBg",
    )
    val border by animateColorAsState(
        when (state) {
            QuizOptionState.CORRECT, QuizOptionState.REVEALED -> colors.primary
            QuizOptionState.WRONG -> colors.sun
            QuizOptionState.IDLE -> colors.border
        },
        label = "quizBorder",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(if (state == QuizOptionState.IDLE) 1.dp else 1.5.dp, border, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 50.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (state == QuizOptionState.CORRECT) {
            Icon(
                Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** O Brix comemora o acerto ou pensa junto no erro. Lido em voz alta pelo TalkBack. */
@Composable
private fun BrixReaction(correct: Boolean) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(OnboardingColors.Inset, shape)
            .border(1.dp, OnboardingColors.InsetBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        BrixAvatar(mood = if (correct) BrixMood.HAPPY else BrixMood.THINKING, size = 52.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(
                if (correct) R.string.feature_onboarding_quiz_correct else R.string.feature_onboarding_quiz_wrong,
            ),
            style = OptionDescription,
            color = OnboardingColors.Body,
        )
    }
}

private val DailyGoal.description: Int
    get() = when (this) {
        DailyGoal.CASUAL -> R.string.feature_onboarding_daily_goal_casual
        DailyGoal.REGULAR -> R.string.feature_onboarding_daily_goal_regular
        DailyGoal.SERIOUS -> R.string.feature_onboarding_daily_goal_serious
        DailyGoal.INTENSE -> R.string.feature_onboarding_daily_goal_intense
    }

@Composable
internal fun DailyGoalStep(selected: DailyGoal, onSelect: (DailyGoal) -> Unit) {
    val colors = BryqoTheme.colors
    StepBody {
        StepChip(
            text = stringResource(R.string.feature_onboarding_daily_goal_tag),
            icon = Icons.Rounded.CalendarMonth,
            color = colors.primary,
            background = OnboardingColors.MintTagBackground,
            border = OnboardingColors.MintTagBorder,
        )
        Spacer(Modifier.height(10.dp))
        StepTitle(stringResource(R.string.feature_onboarding_daily_goal_title))
        Spacer(Modifier.height(8.dp))
        StepDescription(stringResource(R.string.feature_onboarding_daily_goal_description))
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.selectableGroup()) {
            DailyGoal.entries.forEach { goal ->
                val isSelected = goal == selected
                SelectableCard(selected = isSelected, onClick = { onSelect(goal) }) {
                    Column(Modifier.weight(1f)) {
                        Text(goal.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text(stringResource(goal.description), style = OptionDescription, color = OnboardingColors.Body)
                    }
                    Spacer(Modifier.width(8.dp))
                    MinutesPill(minutes = goal.minutes, selected = isSelected)
                }
            }
        }
    }
}

@Composable
private fun MinutesPill(minutes: Int, selected: Boolean) {
    val colors = BryqoTheme.colors
    val background by animateColorAsState(if (selected) colors.primary else colors.elevatedSurface, label = "pillBg")
    val content by animateColorAsState(if (selected) colors.onPrimary else colors.textSecondary, label = "pillText")
    Text(
        stringResource(R.string.feature_onboarding_minutes, minutes),
        style = MonoLabel.copy(letterSpacing = 0.sp),
        color = content,
        modifier = Modifier
            .background(background, CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
