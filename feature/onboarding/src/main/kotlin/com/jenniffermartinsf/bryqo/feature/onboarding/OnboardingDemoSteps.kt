package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice

private val CardShape = RoundedCornerShape(20.dp)
private const val TOTAL_NUMBERS = 100f

@Composable
internal fun DemoStep(demo: NumberGuess) {
    val colors = BryqoTheme.colors
    StepBody {
        StepTitle(stringResource(R.string.feature_onboarding_demo_title))
        Spacer(Modifier.height(10.dp))
        StepDescription(stringResource(R.string.feature_onboarding_demo_description))
        Spacer(Modifier.height(24.dp))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, CardShape)
                .border(1.dp, if (demo.isFound) colors.primary else colors.border, CardShape)
                .padding(20.dp)
                // Cada palpite novo é lido em voz alta pelo TalkBack.
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            BrixAvatar(
                mood = when {
                    demo.isFound -> BrixMood.HAPPY
                    demo.isContradictory -> BrixMood.SAD
                    else -> BrixMood.THINKING
                },
                size = 116.dp,
            )
            Spacer(Modifier.height(12.dp))
            StepTag(demoTag(demo), color = if (demo.isFound) colors.primary else OnboardingColors.Tag)
            Spacer(Modifier.height(4.dp))
            Text(
                demoHeadline(demo),
                style = TitleStyle.copy(fontSize = if (demo.isContradictory) 24.sp else 40.sp, lineHeight = 46.sp),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                demoDetail(demo),
                style = MaterialTheme.typography.bodyMedium,
                color = OnboardingColors.Body,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            RemainingRange(demo)
        }
    }
}

@Composable
private fun demoTag(demo: NumberGuess): String = when {
    demo.isFound -> stringResource(R.string.feature_onboarding_demo_found_tag)
    demo.isContradictory -> stringResource(R.string.feature_onboarding_demo_lost_tag)
    else -> stringResource(R.string.feature_onboarding_demo_attempt, demo.attempts + 1)
}

@Composable
private fun demoHeadline(demo: NumberGuess): String {
    val guess = demo.guess
    return when {
        guess == null -> stringResource(R.string.feature_onboarding_demo_lost)
        demo.isFound -> stringResource(R.string.feature_onboarding_demo_found, guess)
        else -> stringResource(R.string.feature_onboarding_demo_guess, guess)
    }
}

@Composable
private fun demoDetail(demo: NumberGuess): String = when {
    demo.isFound ->
        pluralStringResource(R.plurals.feature_onboarding_demo_found_attempts, demo.attempts, demo.attempts)
    demo.isContradictory -> stringResource(R.string.feature_onboarding_demo_lost_description)
    else -> {
        val remaining = demo.range.count()
        pluralStringResource(R.plurals.feature_onboarding_demo_remaining, remaining, remaining)
    }
}

/** A régua de 1 a 100: o trecho aceso é onde o número ainda pode estar. */
@Composable
private fun RemainingRange(demo: NumberGuess) {
    val colors = BryqoTheme.colors
    val range = demo.range
    val start by animateFloatAsState((if (range.isEmpty()) 0 else range.first - 1) / TOTAL_NUMBERS, label = "start")
    val end by animateFloatAsState((if (range.isEmpty()) 0 else range.last) / TOTAL_NUMBERS, label = "end")
    Column(Modifier.fillMaxWidth().clearAndSetSemantics { }) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(OnboardingColors.Track)
                .drawBehind {
                    // Um número sozinho seria um fio: a largura mínima mantém o trecho visível.
                    val width = ((end - start) * size.width).coerceAtLeast(if (range.isEmpty()) 0f else size.height)
                    val x = (start * size.width).coerceAtMost(size.width - width)
                    drawRoundRect(
                        colors.primary,
                        Offset(x, 0f),
                        Size(width, size.height),
                        CornerRadius(size.height / 2),
                    )
                },
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            listOf("1", "100").forEach { Text(it, style = MonoLabel, color = colors.textSecondary) }
        }
    }
}

/** As três respostas ou, se elas se contradisseram, o recomeço. */
@Composable
internal fun DemoControls(
    demo: NumberGuess,
    onAnswer: (BinarySearchChoice) -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (demo.isContradictory) {
        BryqoPrimaryButton(stringResource(R.string.feature_onboarding_demo_restart), onRestart, modifier)
        return
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.height(IntrinsicSize.Min),
    ) {
        val answerModifier = Modifier.weight(1f).fillMaxHeight()
        AnswerButton(R.string.feature_onboarding_demo_lower, answerModifier) { onAnswer(BinarySearchChoice.LOWER) }
        AnswerButton(R.string.feature_onboarding_demo_equal, answerModifier, highlighted = true) {
            onAnswer(BinarySearchChoice.EQUAL)
        }
        AnswerButton(R.string.feature_onboarding_demo_higher, answerModifier) { onAnswer(BinarySearchChoice.HIGHER) }
    }
}

@Composable
private fun AnswerButton(label: Int, modifier: Modifier, highlighted: Boolean = false, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(if (highlighted) colors.selectedSurface else colors.elevatedSurface)
            .border(1.dp, if (highlighted) colors.primary else colors.border, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (highlighted) colors.primary else colors.textPrimary,
            textAlign = TextAlign.Center,
            // Com fonte grande, a palavra encolhe até caber em vez de quebrar no meio.
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 16.sp),
        )
    }
}

/** Mostra a partida da própria pessoa; se o Brix acertou cedo demais, a mais longa possível. */
@Composable
internal fun RevealStep(demo: NumberGuess) {
    val colors = BryqoTheme.colors
    val isOwnGame = demo.attempts >= MIN_GUESSES_TO_EXPLAIN
    val options = (if (isOwnGame) demo else NumberGuess.LONGEST).optionsPerGuess
    StepBody {
        StepTag(stringResource(R.string.feature_onboarding_reveal_tag))
        Spacer(Modifier.height(6.dp))
        StepTitle(stringResource(R.string.feature_onboarding_reveal_title))
        Spacer(Modifier.height(10.dp))
        StepDescription(stringResource(R.string.feature_onboarding_reveal_description))
        Spacer(Modifier.height(24.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, CardShape)
                .border(1.dp, colors.border, CardShape)
                .padding(20.dp),
        ) {
            Text(
                stringResource(
                    if (isOwnGame) {
                        R.string.feature_onboarding_reveal_yours
                    } else {
                        R.string.feature_onboarding_reveal_longest
                    },
                ),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
            )
            options.forEachIndexed { index, count -> OptionsBar(guess = index + 1, count = count) }
        }
    }
}

private const val MIN_GUESSES_TO_EXPLAIN = 3

@Composable
private fun OptionsBar(guess: Int, count: Int) {
    val description = stringResource(R.string.feature_onboarding_reveal_row_description, guess, count)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
    ) {
        Text(
            count.toString(),
            style = MonoLabel.copy(fontSize = 14.sp, letterSpacing = 0.sp),
            color = BryqoTheme.colors.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = with(LocalDensity.current) { 32.sp.toDp() }),
        )
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(count / TOTAL_NUMBERS)
                    .widthIn(min = 10.dp)
                    .height(14.dp)
                    .background(barColor(guess), CircleShape),
            )
        }
    }
}

@Composable
private fun barColor(guess: Int): Color = if (guess == 1) OnboardingColors.Ring else BryqoTheme.colors.primary
