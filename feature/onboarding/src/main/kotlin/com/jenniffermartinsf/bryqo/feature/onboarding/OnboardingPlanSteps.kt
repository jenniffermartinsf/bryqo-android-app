package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LearningObstacle.answer: Pair<Int, Int>
    get() = when (this) {
        LearningObstacle.CANT_DO_ALONE ->
            R.string.feature_onboarding_answer_alone_title to R.string.feature_onboarding_answer_alone_description
        LearningObstacle.KEEPS_STOPPING ->
            R.string.feature_onboarding_answer_stopping_title to
                R.string.feature_onboarding_answer_stopping_description
        LearningObstacle.FORGETS ->
            R.string.feature_onboarding_answer_forgets_title to R.string.feature_onboarding_answer_forgets_description
        LearningObstacle.NOT_STARTED ->
            R.string.feature_onboarding_answer_not_started_title to
                R.string.feature_onboarding_answer_not_started_description
    }

/** O Brix responde ao que travou a pessoa. */
@Composable
internal fun AnswerStep(obstacle: LearningObstacle) {
    val (title, description) = obstacle.answer
    StepBody(horizontalAlignment = Alignment.CenterHorizontally) {
        BrixBadge(mood = BrixMood.HAPPY, ringColor = OnboardingColors.Ring, size = 172.dp)
        Spacer(Modifier.height(28.dp))
        StepTag(stringResource(R.string.feature_onboarding_answer_tag))
        Spacer(Modifier.height(8.dp))
        StepTitle(stringResource(title), textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(description),
            style = MaterialTheme.typography.bodyLarge,
            color = OnboardingColors.Body,
            textAlign = TextAlign.Center,
        )
    }
}

private val LearningGoal.focus: Int
    get() = when (this) {
        LearningGoal.SOLID_FOUNDATION -> R.string.feature_onboarding_plan_focus_foundation
        LearningGoal.INTERVIEWS -> R.string.feature_onboarding_plan_focus_interviews
        LearningGoal.FILL_GAPS -> R.string.feature_onboarding_plan_focus_gaps
        LearningGoal.REVIEW_FUNDAMENTALS -> R.string.feature_onboarding_plan_focus_review
    }

/** O plano com números que a pessoa pode conferir: a meta dela, o tamanho da trilha e o foco. */
@Composable
internal fun PlanStep(uiState: OnboardingUiState) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    val goal = uiState.goal ?: LearningGoal.SOLID_FOUNDATION
    val lessons = uiState.units.sumOf { it.lessons.size }
    StepBody {
        StepTag(stringResource(R.string.feature_onboarding_plan_tag), color = OnboardingColors.Amber)
        Spacer(Modifier.height(6.dp))
        StepTitle(stringResource(R.string.feature_onboarding_plan_title, uiState.displayName))
        Spacer(Modifier.height(24.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, shape)
                .border(1.dp, colors.border, shape)
                .padding(20.dp),
        ) {
            PlanRow(
                icon = Icons.Rounded.Timer,
                tint = OnboardingColors.Blue,
                tile = OnboardingColors.BlueTile,
                title = stringResource(R.string.feature_onboarding_plan_pace_title, uiState.dailyGoal.minutes),
                description = stringResource(R.string.feature_onboarding_plan_pace_description),
            )
            uiState.plan?.let { plan ->
                PlanRow(
                    icon = Icons.Rounded.CalendarMonth,
                    tint = colors.primary,
                    tile = OnboardingColors.GreenTile,
                    title = stringResource(R.string.feature_onboarding_plan_date_title, dayAndMonth(plan.finishDate)),
                    description =
                    pluralStringResource(R.plurals.feature_onboarding_plan_date_description, lessons, lessons),
                )
            }
            PlanRow(
                icon = Icons.Rounded.TrackChanges,
                tint = colors.sun,
                tile = OnboardingColors.AmberTile,
                title = stringResource(goal.focus),
                description = stringResource(
                    if (uiState.experience?.opensAllUnits == true) {
                        R.string.feature_onboarding_plan_all_open
                    } else {
                        R.string.feature_onboarding_plan_in_order
                    },
                ),
            )
        }
    }
}

@Composable
private fun PlanRow(icon: ImageVector, tint: Color, tile: Color, title: String, description: String) {
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        IconTile(icon, tint, tile, size = 44.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = BryqoTheme.colors.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(description, style = OptionDescription, color = OnboardingColors.Body)
        }
    }
}

/** "18 de janeiro": o plano termina em até três meses, então o ano só atrapalharia. */
internal fun dayAndMonth(date: LocalDate): String {
    val day = if (date.dayOfMonth == 1) "1º" else "d"
    return date.format(DateTimeFormatter.ofPattern("$day 'de' MMMM", Locale.forLanguageTag("pt-BR")))
}
