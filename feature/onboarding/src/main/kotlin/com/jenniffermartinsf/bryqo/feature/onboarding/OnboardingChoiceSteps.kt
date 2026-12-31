package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Foundation
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.Experience
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle

private data class ChoiceContent(val icon: ImageVector, val title: Int, val description: Int? = null)

private val Experience.content: ChoiceContent
    get() = when (this) {
        Experience.NEVER_CODED -> ChoiceContent(
            Icons.Rounded.Eco,
            R.string.feature_onboarding_experience_never_title,
            R.string.feature_onboarding_experience_never_description,
        )
        Experience.LEARNING -> ChoiceContent(
            Icons.AutoMirrored.Rounded.MenuBook,
            R.string.feature_onboarding_experience_learning_title,
            R.string.feature_onboarding_experience_learning_description,
        )
        Experience.KNOWS_BASICS -> ChoiceContent(
            Icons.Rounded.Terminal,
            R.string.feature_onboarding_experience_basics_title,
            R.string.feature_onboarding_experience_basics_description,
        )
        Experience.WORKS_IN_TECH -> ChoiceContent(
            Icons.Rounded.BusinessCenter,
            R.string.feature_onboarding_experience_work_title,
            R.string.feature_onboarding_experience_work_description,
        )
    }

private val LearningGoal.content: ChoiceContent
    get() = when (this) {
        LearningGoal.SOLID_FOUNDATION -> ChoiceContent(
            Icons.Rounded.Foundation,
            R.string.feature_onboarding_goal_foundation_title,
            R.string.feature_onboarding_goal_foundation_description,
        )
        LearningGoal.INTERVIEWS -> ChoiceContent(
            Icons.Rounded.TrackChanges,
            R.string.feature_onboarding_goal_interviews_title,
            R.string.feature_onboarding_goal_interviews_description,
        )
        LearningGoal.FILL_GAPS -> ChoiceContent(
            Icons.Rounded.Search,
            R.string.feature_onboarding_goal_gaps_title,
            R.string.feature_onboarding_goal_gaps_description,
        )
        LearningGoal.REVIEW_FUNDAMENTALS -> ChoiceContent(
            Icons.Rounded.Autorenew,
            R.string.feature_onboarding_goal_review_title,
            R.string.feature_onboarding_goal_review_description,
        )
    }

private val LearningObstacle.content: ChoiceContent
    get() = when (this) {
        LearningObstacle.CANT_DO_ALONE ->
            ChoiceContent(Icons.Rounded.Extension, R.string.feature_onboarding_obstacle_alone)
        LearningObstacle.KEEPS_STOPPING ->
            ChoiceContent(Icons.Rounded.PauseCircle, R.string.feature_onboarding_obstacle_stopping)
        LearningObstacle.FORGETS ->
            ChoiceContent(Icons.Rounded.CloudOff, R.string.feature_onboarding_obstacle_forgets)
        LearningObstacle.NOT_STARTED ->
            ChoiceContent(Icons.Rounded.Flag, R.string.feature_onboarding_obstacle_not_started)
    }

@Composable
internal fun ExperienceStep(selected: Experience?, onSelect: (Experience) -> Unit) = ChoiceStep(
    title = stringResource(R.string.feature_onboarding_experience_title),
    options = Experience.entries,
    selected = selected,
    onSelect = onSelect,
    content = { it.content },
)

@Composable
internal fun GoalStep(selected: LearningGoal?, onSelect: (LearningGoal) -> Unit) = ChoiceStep(
    title = stringResource(R.string.feature_onboarding_goal_title),
    options = LearningGoal.entries,
    selected = selected,
    onSelect = onSelect,
    content = { it.content },
)

@Composable
internal fun ObstacleStep(selected: LearningObstacle?, onSelect: (LearningObstacle) -> Unit) = ChoiceStep(
    title = stringResource(R.string.feature_onboarding_obstacle_title),
    options = LearningObstacle.entries,
    selected = selected,
    onSelect = onSelect,
    content = { it.content },
)

/** Uma pergunta, uma resposta. A primeira escolha de cada pergunta vibra de leve. */
@Composable
private fun <T> ChoiceStep(
    title: String,
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    content: (T) -> ChoiceContent,
) {
    val colors = BryqoTheme.colors
    val haptics = LocalHapticFeedback.current
    val tints = listOf(colors.primary, colors.river, colors.sun, colors.coral)
    StepBody {
        StepTitle(title)
        Column(Modifier.padding(top = BryqoTheme.spacing.xl).selectableGroup()) {
            BryqoDivider()
            options.forEachIndexed { index, option ->
                val item = content(option)
                OptionRow(
                    title = stringResource(item.title),
                    description = item.description?.let { stringResource(it) },
                    selected = option == selected,
                    onClick = {
                        if (selected == null) haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        onSelect(option)
                    },
                    leading = {
                        Icon(
                            item.icon,
                            contentDescription = null,
                            tint = tints[index % tints.size],
                            modifier = Modifier.size(26.dp),
                        )
                    },
                    trailing = {
                        // O lugar fica guardado: escolher não empurra o texto.
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp).alpha(if (option == selected) 1f else 0f),
                        )
                    },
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
        StepTitle(stringResource(R.string.feature_onboarding_daily_goal_title))
        StepDescription(stringResource(R.string.feature_onboarding_daily_goal_description))
        Column(Modifier.padding(top = BryqoTheme.spacing.xl).selectableGroup()) {
            BryqoDivider()
            DailyGoal.entries.forEach { goal ->
                val isSelected = goal == selected
                OptionRow(
                    title = goal.title,
                    description = stringResource(goal.description),
                    selected = isSelected,
                    onClick = { onSelect(goal) },
                    trailing = {
                        Text(
                            stringResource(R.string.feature_onboarding_minutes, goal.minutes),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isSelected) colors.primary else colors.textSecondary,
                        )
                    },
                )
            }
        }
    }
}
