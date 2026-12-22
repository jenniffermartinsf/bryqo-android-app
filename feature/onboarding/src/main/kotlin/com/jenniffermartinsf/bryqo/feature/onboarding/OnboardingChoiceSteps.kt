package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Foundation
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle

private data class ChoiceContent(val icon: ImageVector, val tint: Color, val title: Int, val description: Int? = null)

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

private fun LearningObstacle.content(primary: Color, sun: Color) = when (this) {
    LearningObstacle.CANT_DO_ALONE -> ChoiceContent(
        Icons.Rounded.Extension,
        OnboardingColors.Blue,
        R.string.feature_onboarding_obstacle_alone,
    )
    LearningObstacle.KEEPS_STOPPING -> ChoiceContent(
        Icons.Rounded.PauseCircle,
        OnboardingColors.Coral,
        R.string.feature_onboarding_obstacle_stopping,
    )
    LearningObstacle.FORGETS -> ChoiceContent(
        Icons.Rounded.CloudOff,
        sun,
        R.string.feature_onboarding_obstacle_forgets,
    )
    LearningObstacle.NOT_STARTED -> ChoiceContent(
        Icons.Rounded.Flag,
        primary,
        R.string.feature_onboarding_obstacle_not_started,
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
internal fun ObstacleStep(selected: LearningObstacle?, onSelect: (LearningObstacle) -> Unit) {
    val colors = BryqoTheme.colors
    ChoiceStep(
        tag = stringResource(R.string.feature_onboarding_obstacle_tag),
        title = stringResource(R.string.feature_onboarding_obstacle_title),
        options = LearningObstacle.entries,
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
                    description = item.description?.let { stringResource(it) },
                    icon = item.icon,
                    tint = item.tint,
                    selected = option == selected,
                    onClick = { onSelect(option) },
                )
            }
        }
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
