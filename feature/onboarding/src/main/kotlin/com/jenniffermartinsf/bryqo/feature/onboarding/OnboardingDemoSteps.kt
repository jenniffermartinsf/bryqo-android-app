package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.component.LivingBrix
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.pressScale
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice

private const val TOTAL_NUMBERS = 100f

/** O Brix adivinha o número que a pessoa pensou, em até sete palpites. */
@Composable
internal fun DemoStep(demo: NumberGuess) {
    val colors = BryqoTheme.colors
    DemoHaptics(demo)
    StepBody {
        StepTitle(stringResource(R.string.feature_onboarding_demo_title))
        StepDescription(stringResource(R.string.feature_onboarding_demo_description))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(top = BryqoTheme.spacing.xl)
                .fillMaxWidth()
                // Cada palpite novo é lido em voz alta pelo TalkBack.
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            // Com a letra muito grande o Brix dá lugar ao palpite, que precisa aparecer sem rolar.
            if (!isHugeFont) {
                LivingBrix(
                    mood = when {
                        demo.isFound -> BrixMood.HAPPY
                        demo.isContradictory -> BrixMood.SAD
                        else -> BrixMood.THINKING
                    },
                    size = 132.dp,
                    hop = demo.attempts,
                )
            }
            Text(
                demoStatus(demo),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(top = BryqoTheme.spacing.md),
            )
            val headlineSize = if (demo.isContradictory) 24.sp else 48.sp
            LimitedFontScale(max = 1.5f) {
                Text(
                    demoHeadline(demo),
                    style = TextStyle(
                        fontSize = headlineSize,
                        lineHeight = headlineSize * 1.17f,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = if (demo.isFound) colors.success else colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = BryqoTheme.spacing.xs),
                )
            }
            Text(
                demoDetail(demo),
                style = MaterialTheme.typography.bodyMedium,
                color = OnboardingBody,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = BryqoTheme.spacing.xs),
            )
            RemainingRange(demo, Modifier.padding(top = 18.dp))
        }
    }
}

/** Vibra ao achar o número ou quando a conta não fecha, e não ao voltar para uma partida que já acabou. */
@Composable
private fun DemoHaptics(demo: NumberGuess) {
    val haptics = LocalHapticFeedback.current
    var last by remember { mutableStateOf(demo) }
    LaunchedEffect(demo) {
        when {
            demo.isFound && !last.isFound -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            demo.isContradictory && !last.isContradictory -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
        }
        last = demo
    }
}

@Composable
private fun demoStatus(demo: NumberGuess): String = when {
    demo.isFound -> stringResource(R.string.feature_onboarding_demo_found_status)
    demo.isContradictory -> stringResource(R.string.feature_onboarding_demo_lost_status)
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
private fun RemainingRange(demo: NumberGuess, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val range = demo.range
    val start by animateFloatAsState((if (range.isEmpty()) 0 else range.first - 1) / TOTAL_NUMBERS, label = "start")
    val end by animateFloatAsState((if (range.isEmpty()) 0 else range.last) / TOTAL_NUMBERS, label = "end")
    Column(modifier.fillMaxWidth().clearAndSetSemantics { }) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(colors.elevatedSurface)
                .drawBehind {
                    // Um número sozinho seria um fio: a largura mínima mantém o trecho visível.
                    val width = ((end - start) * size.width).coerceAtLeast(if (range.isEmpty()) 0f else size.height)
                    val x = (start * size.width).coerceAtMost(size.width - width)
                    drawRoundRect(
                        colors.river,
                        Offset(x, 0f),
                        Size(width, size.height),
                        CornerRadius(size.height / 2),
                    )
                },
        )
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        ) {
            listOf("1", "100").forEach {
                Text(it, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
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
    // Lado a lado com qualquer letra: "menor" à esquerda e "maior" à direita.
    Row(
        horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm),
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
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
    val shape = RoundedCornerShape(BryqoTheme.radius.button)
    val interaction = remember { MutableInteractionSource() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .pressScale(interaction)
            .clip(shape)
            .background(if (highlighted) colors.selectedSurface else colors.elevatedSurface)
            .border(1.dp, if (highlighted) colors.primary else colors.border, shape)
            .clickable(
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = 54.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (highlighted) colors.primary else colors.textPrimary,
            textAlign = TextAlign.Center,
            // Com fonte grande, a palavra encolhe até caber em vez de quebrar no meio.
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 17.sp),
        )
    }
}

/** Com menos palpites que isto não há nada para ver sendo cortado pela metade. */
private const val MIN_GUESSES_TO_EXPLAIN = 3

/** Mostra a partida da própria pessoa; se o Brix acertou cedo demais, a mais longa possível. */
@Composable
internal fun RevealStep(demo: NumberGuess) {
    val isOwnGame = demo.attempts >= MIN_GUESSES_TO_EXPLAIN
    val options = (if (isOwnGame) demo else NumberGuess.LONGEST).optionsPerGuess
    StepBody {
        StepTitle(stringResource(R.string.feature_onboarding_reveal_title))
        StepDescription(stringResource(R.string.feature_onboarding_reveal_description))
        Text(
            stringResource(
                if (isOwnGame) {
                    R.string.feature_onboarding_reveal_yours
                } else {
                    R.string.feature_onboarding_reveal_longest
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            color = BryqoTheme.colors.textPrimary,
            modifier = Modifier.padding(top = 28.dp),
        )
        options.forEachIndexed { index, count -> OptionsBar(guess = index + 1, count = count) }
    }
}

@Composable
private fun OptionsBar(guess: Int, count: Int) {
    val description = pluralStringResource(R.plurals.feature_onboarding_reveal_row, count, guess, count)
    val river = BryqoTheme.colors.river
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Text(
            count.toString(),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = BryqoTheme.colors.textPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(with(LocalDensity.current) { 32.sp.toDp() }),
        )
        Box(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(count / TOTAL_NUMBERS)
                    .widthIn(min = 10.dp)
                    .height(14.dp)
                    .background(if (guess == 1) river.copy(alpha = 0.5f) else river, CircleShape),
            )
        }
    }
}
