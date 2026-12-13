package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/** Cores que só aparecem no onboarding, tiradas dos protótipos. */
internal object OnboardingColors {
    val Track = Color(0xFF313631)
    val Dot = Color(0xFF2F342F)
    val Body = Color(0xFFB5BDB7)
    val Tag = Color(0xFF7FB6E1)
    val Amber = Color(0xFFDBA63A)
    val AmberTagBackground = Color(0xFF2B2F28)
    val AmberTagBorder = Color(0xFF725E2E)
    val MintTagBackground = Color(0xFF202B23)
    val MintTagBorder = Color(0xFF4B6752)
    val SelectedTile = Color(0xFF39523F)
    val SelectedBorder = Color(0xFF4F7358)
    val BlueTile = Color(0xFF2D3B3F)
    val GreenTile = Color(0xFF2D3C31)
    val AmberTile = Color(0xFF3D3822)
    val Blue = Color(0xFF82B9E4)
    val Coral = Color(0xFFF26B4E)
    val Inset = Color(0xFF181D19)
    val InsetBorder = Color(0xFF242B25)
    val Ring = Color(0xFF618E6C)
    val GoldRing = Color(0xFFCA9935)
    val OuterRing = Color(0xFF43614B)
}

internal val MonoLabel = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 1.sp,
    fontWeight = FontWeight.Medium,
)

internal val TitleStyle = TextStyle(
    fontSize = 30.sp,
    lineHeight = 36.sp,
    fontWeight = FontWeight.ExtraBold,
    letterSpacing = (-0.3).sp,
)

internal val OptionCardShape = RoundedCornerShape(16.dp)

/** Pontinhos do primeiro passo, com o "Pular" à direita. */
@Composable
internal fun WelcomeTopBar(onSkip: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 20.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.clearAndSetSemantics { }) {
            Box(Modifier.size(width = 24.dp, height = 6.dp).background(BryqoTheme.colors.primary, CircleShape))
            repeat(2) { Box(Modifier.size(6.dp).background(OnboardingColors.Dot, CircleShape)) }
        }
        Spacer(Modifier.weight(1f))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onSkip)
                .heightIn(min = 48.dp)
                .padding(horizontal = 8.dp),
        ) {
            Text(
                stringResource(R.string.feature_onboarding_skip),
                style = MaterialTheme.typography.labelMedium,
                color = BryqoTheme.colors.textPrimary.copy(alpha = 0.85f),
            )
        }
    }
}

/** Voltar, barra de progresso e "n/8". */
@Composable
internal fun StepTopBar(step: OnboardingStep, onBack: () -> Unit) {
    val description =
        stringResource(R.string.feature_onboarding_progress_description, step.number, OnboardingStep.count)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = 20.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).background(BryqoTheme.colors.elevatedSurface, CircleShape),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.feature_onboarding_back),
                    tint = BryqoTheme.colors.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        BryqoProgressBar(
            progress = step.number / OnboardingStep.count.toFloat(),
            height = 8.dp,
            trackColor = OnboardingColors.Track,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = description },
        )
        Spacer(Modifier.width(12.dp))
        Text(
            stringResource(R.string.feature_onboarding_progress, step.number, OnboardingStep.count),
            style = MonoLabel.copy(letterSpacing = 0.sp),
            color = BryqoTheme.colors.textSecondary,
            modifier = Modifier.clearAndSetSemantics { },
        )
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            content = content,
        )
    }
}

@Composable
internal fun StepTitle(text: String, modifier: Modifier = Modifier, textAlign: TextAlign? = null) {
    Text(
        text,
        style = TitleStyle,
        color = BryqoTheme.colors.textPrimary,
        textAlign = textAlign,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
internal fun StepDescription(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = OnboardingColors.Body, modifier = modifier)
}

/** Rótulo em caixa alta acima do título ("EXPERIÊNCIA"). */
@Composable
internal fun StepTag(text: String, color: Color = OnboardingColors.Tag) {
    Text(text.uppercase(), style = MonoLabel, color = color)
}

/** Etiqueta com ícone e borda ("AQUECIMENTO", "RITMO"). */
@Composable
internal fun StepChip(text: String, icon: ImageVector, color: Color, background: Color, border: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(background, CircleShape)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(6.dp))
        Text(text.uppercase(), style = MonoLabel, color = color)
    }
}

/** Quadradinho colorido com o ícone de uma opção. */
@Composable
internal fun IconTile(icon: ImageVector, tint: Color, background: Color, size: Dp = 40.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size).background(background, RoundedCornerShape(12.dp)),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}

/** Cartão de escolha única: borda verde e fundo esverdeado quando selecionado. */
@Composable
internal fun SelectableCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = BryqoTheme.colors
    val background by animateColorAsState(if (selected) colors.selectedSurface else colors.surface, label = "bg")
    val borderColor by animateColorAsState(if (selected) colors.primary else colors.border, label = "border")
    val borderWidth by animateDpAsState(if (selected) 1.5.dp else 1.dp, label = "borderWidth")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(OptionCardShape)
            .background(background)
            .border(borderWidth, borderColor, OptionCardShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        content = content,
    )
}

/** Opção com ícone, título e descrição: passos de nível e de objetivo. */
@Composable
internal fun IconOption(
    title: String,
    description: String,
    icon: ImageVector,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    SelectableCard(selected = selected, onClick = onClick) {
        IconTile(
            icon = icon,
            tint = tint,
            background = if (selected) OnboardingColors.SelectedTile else BryqoTheme.colors.elevatedSurface,
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = BryqoTheme.colors.textPrimary)
            Spacer(Modifier.height(2.dp))
            Text(description, style = OptionDescription, color = OnboardingColors.Body)
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = BryqoTheme.colors.primary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

internal val OptionDescription = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)

/** "Já tenho conta", abaixo do botão da boas-vindas. */
@Composable
internal fun SignInLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
    ) {
        Text(
            stringResource(R.string.feature_onboarding_sign_in),
            style = MaterialTheme.typography.labelMedium,
            color = OnboardingColors.Tag,
        )
    }
}
