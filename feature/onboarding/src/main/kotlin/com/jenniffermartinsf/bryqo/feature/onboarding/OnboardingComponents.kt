package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.pressScale
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** O texto de apoio do onboarding: mais claro que o secundário do app, porque aqui ele explica a escolha. */
internal val OnboardingBody = Color(0xFFB5BDB7)

/** Até que tamanho cresce o texto que divide a linha com outra coisa. */
private const val MAX_BAR_FONT_SCALE = 1.3f

/** Voltar, barra de progresso e "3/10". */
@Composable
internal fun StepTopBar(step: OnboardingStep, onBack: () -> Unit) {
    val description =
        stringResource(R.string.feature_onboarding_progress_description, step.number, OnboardingStep.count)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(start = 8.dp, end = BryqoTheme.spacing.xl),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(BryqoLayout.minTouchTarget)) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.feature_onboarding_back),
                tint = BryqoTheme.colors.textPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        BryqoProgressBar(
            progress = step.number / OnboardingStep.count.toFloat(),
            height = 6.dp,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = description },
        )
        LimitedFontScale(MAX_BAR_FONT_SCALE) {
            Text(
                stringResource(R.string.feature_onboarding_progress, step.number, OnboardingStep.count),
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = BryqoTheme.colors.textSecondary,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}

/**
 * Corpo de um passo: centralizado na vertical quando cabe, rolável quando não cabe (fonte
 * grande, tela pequena, teclado aberto).
 */
@Composable
internal fun StepBody(
    modifier: Modifier = Modifier,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier) {
        Column(
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = BryqoTheme.spacing.xl, vertical = BryqoTheme.spacing.lg),
            content = content,
        )
    }
}

@Composable
internal fun StepTitle(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    // Com a letra do sistema muito grande, parte de um tamanho menor: a palavra mais longa cabe na linha.
    val size = if (isHugeFont) 25.sp else 30.sp
    Text(
        text,
        style = TextStyle(
            fontSize = size,
            lineHeight = size * 1.2f,
            fontWeight = FontWeight.ExtraBold,
            // Títulos quebram em linhas equilibradas, sem uma palavra sozinha no fim.
            lineBreak = LineBreak.Heading,
        ),
        color = BryqoTheme.colors.textPrimary,
        textAlign = textAlign,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
internal fun StepDescription(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = OnboardingBody,
        modifier = modifier.padding(top = 10.dp),
    )
}

/**
 * Uma linha em que só uma pode ser escolhida, com um traço fino embaixo. Com a letra muito grande, o que
 * fica dos lados vai para cima e para baixo do texto.
 */
@Composable
internal fun OptionRow(
    title: String,
    description: String?,
    selected: Boolean,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val row = Modifier
        .fillMaxWidth()
        .pressScale(interaction)
        .selectable(
            selected = selected,
            interactionSource = interaction,
            indication = null,
            role = Role.RadioButton,
            onClick = onClick,
        )
        .heightIn(min = 72.dp)
        .padding(vertical = 14.dp)
    val texts: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = BryqoTheme.colors.textPrimary)
            if (description != null) {
                Text(description, style = MaterialTheme.typography.bodyMedium, color = OnboardingBody)
            }
        }
    }
    if (isHugeFont) {
        Column(row, verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm)) {
            leading?.invoke()
            texts(Modifier.fillMaxWidth())
            trailing()
        }
    } else {
        Row(
            row,
            horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()
            texts(Modifier.weight(1f))
            trailing()
        }
    }
    BryqoDivider()
}

/** O traço de 2 dp embaixo do que se escreve: verde com o campo em uso ou preenchido, vermelho com erro. */
@Composable
internal fun WritingLine(isActive: Boolean, isError: Boolean = false) {
    val colors = BryqoTheme.colors
    val color by animateColorAsState(
        when {
            isError -> colors.error
            isActive -> colors.primary
            else -> colors.stone
        },
        label = "line",
    )
    Box(Modifier.fillMaxWidth().height(2.dp).background(color, CircleShape))
}
