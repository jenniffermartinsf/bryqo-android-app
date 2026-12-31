package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.component.isLargeFont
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
        LivingBrix(mood = BrixMood.HAPPY, size = 172.dp)
        StepTitle(stringResource(title), Modifier.padding(top = 28.dp), textAlign = TextAlign.Center)
        Text(
            stringResource(description),
            style = MaterialTheme.typography.bodyLarge,
            color = OnboardingBody,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = BryqoTheme.spacing.md),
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
    val goal = uiState.goal ?: LearningGoal.SOLID_FOUNDATION
    val dailyGoal = uiState.dailyGoal
    val lessons = uiState.units.sumOf { it.lessons.size }
    StepBody(horizontalAlignment = Alignment.CenterHorizontally) {
        LivingBrix(mood = BrixMood.HAPPY, size = 132.dp)
        StepTitle(
            stringResource(R.string.feature_onboarding_plan_title, uiState.displayName),
            Modifier.padding(top = BryqoTheme.spacing.xl),
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.feature_onboarding_plan_description),
            style = MaterialTheme.typography.bodyLarge,
            color = OnboardingBody,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp, bottom = BryqoTheme.spacing.xl),
        )
        BryqoDivider()
        PlanRow(
            label = stringResource(R.string.feature_onboarding_plan_pace_label),
            value = stringResource(R.string.feature_onboarding_plan_pace, dailyGoal.title, dailyGoal.minutes),
            highlight = stringResource(R.string.feature_onboarding_plan_pace_xp, dailyGoal.xp),
        )
        uiState.plan?.let { plan ->
            PlanRow(
                label = stringResource(R.string.feature_onboarding_plan_date_label),
                value = dayAndMonth(plan.finishDate),
                highlight = pluralStringResource(R.plurals.feature_onboarding_plan_lessons, lessons, lessons),
            )
        }
        PlanRow(
            label = stringResource(R.string.feature_onboarding_plan_focus_label),
            value = stringResource(goal.focus),
        )
    }
}

@Composable
private fun PlanRow(label: String, value: String, highlight: String? = null) {
    val colors = BryqoTheme.colors
    val texts: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
    }
    val number: @Composable () -> Unit = {
        if (highlight != null) {
            Text(
                highlight,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.primary,
            )
        }
    }
    val row = Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics(mergeDescendants = true) {}
    if (isLargeFont) {
        Column(row, verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.xs)) {
            texts(Modifier.fillMaxWidth())
            number()
        }
    } else {
        Row(
            row,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md),
        ) {
            texts(Modifier.weight(1f))
            number()
        }
    }
    BryqoDivider()
}

/** "18 de janeiro": o plano termina em até três meses, então o ano só atrapalharia. */
internal fun dayAndMonth(date: LocalDate): String {
    val day = if (date.dayOfMonth == 1) "1º" else "d"
    return date.format(DateTimeFormatter.ofPattern("$day 'de' MMMM", Locale.forLanguageTag("pt-BR")))
}
