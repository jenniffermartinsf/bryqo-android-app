package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.scene.ValleyPanorama
import com.jenniffermartinsf.bryqo.core.scene.panoramaHeight
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName

/** A barragem quase pronta: é o que a pessoa está para construir. */
private const val PROMISE_LESSONS_DONE = 4
private const val PROMISE_LESSONS = 5

/** O Brix no vale, com a barragem que a pessoa está para construir. */
@Composable
internal fun PromiseScene(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.feature_onboarding_promise_scene)
    ValleyPanorama(
        PROMISE_LESSONS_DONE,
        PROMISE_LESSONS,
        modifier.clearAndSetSemantics { contentDescription = description },
    )
}

/** Uma promessa só, com a cena em cima, de uma borda à outra da tela, ou [ao lado][isBeside]. */
@Composable
internal fun PromiseStep(isBeside: Boolean, onSkip: () -> Unit) {
    val spacing = BryqoTheme.spacing
    if (isBeside) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
            PromiseTopBar(onSkip)
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            ) { PromiseText(Modifier.padding(top = spacing.sm)) }
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sceneHeight = panoramaHeight(maxWidth, maxHeight, perWidth = 1.2f, share = 0.7f)
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        ) {
            PromiseScene(Modifier.fillMaxWidth().height(sceneHeight))
            // O texto começa sobre o fim da cena, onde ela já está escura.
            PromiseText(Modifier.padding(top = sceneHeight - spacing.xxl))
        }
        PromiseTopBar(onSkip, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun PromiseText(modifier: Modifier) {
    val spacing = BryqoTheme.spacing
    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxWidth()
            .padding(horizontal = spacing.xl)
            .padding(bottom = spacing.lg),
    ) {
        Text(
            stringResource(R.string.feature_onboarding_promise_greeting),
            style = MaterialTheme.typography.bodyLarge,
            color = BryqoTheme.colors.textPrimary,
        )
        // "programador" precisa caber na linha com qualquer letra.
        BryqoTopicTitle(stringResource(R.string.feature_onboarding_promise_title), size = 34.sp)
        Text(
            stringResource(R.string.feature_onboarding_promise_description),
            style = MaterialTheme.typography.bodyLarge,
            color = OnboardingBody,
        )
    }
}

/** Os três primeiros passos (a promessa, o jogo e como ele funciona) são o que "Pular" pula. */
@Composable
private fun PromiseTopBar(onSkip: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val partDescription = stringResource(R.string.feature_onboarding_promise_part)
    val skipHint = stringResource(R.string.feature_onboarding_skip_hint)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .statusBarsPadding()
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxWidth()
            .padding(start = BryqoTheme.spacing.xl, end = BryqoTheme.spacing.sm, top = BryqoTheme.spacing.xs),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = partDescription },
        ) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .size(width = if (index == 0) 26.dp else 9.dp, height = 7.dp)
                        .background(if (index == 0) colors.primary else colors.stone, CircleShape),
                )
            }
        }
        LimitedFontScale(max = 1.5f) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clickable(role = Role.Button, onClickLabel = skipHint, onClick = onSkip)
                    .heightIn(min = BryqoLayout.minTouchTarget)
                    .padding(horizontal = BryqoTheme.spacing.md),
            ) {
                Text(
                    stringResource(R.string.feature_onboarding_skip),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
            }
        }
    }
}

@Composable
internal fun NameStep(name: String, onNameChange: (String) -> Unit, onDone: () -> Unit) {
    val colors = BryqoTheme.colors
    var focused by remember { mutableStateOf(false) }
    val label = stringResource(R.string.feature_onboarding_name_label)
    // O campo guarda o próprio texto (e sobrevive à rotação); o ViewModel recebe cada mudança.
    val fieldState = rememberTextFieldState(initialText = name)
    val currentOnNameChange by rememberUpdatedState(onNameChange)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { currentOnNameChange(it) }
    }
    val style = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary,
    )
    StepBody {
        StepTitle(stringResource(R.string.feature_onboarding_name_title))
        StepDescription(stringResource(R.string.feature_onboarding_name_description))
        BasicTextField(
            state = fieldState,
            lineLimits = TextFieldLineLimits.SingleLine,
            // O campo não aceita mais do que as regras da nuvem guardam.
            inputTransformation = InputTransformation.maxLengthTrim(DisplayName.MAX_LENGTH),
            textStyle = style,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { onDone() },
            modifier = Modifier
                .padding(top = BryqoTheme.spacing.xxl)
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = label },
            decorator = { inner ->
                Column(verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm)) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.fillMaxWidth().heightIn(min = BryqoLayout.minTouchTarget),
                    ) {
                        if (fieldState.text.isEmpty()) Text(label, style = style, color = colors.textSecondary)
                        inner()
                    }
                    WritingLine(isActive = focused || name.isNotBlank())
                }
            },
        )
        AnimatedVisibility(visible = name.isNotBlank(), enter = fadeIn(), exit = fadeOut()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md),
                modifier = Modifier.padding(top = BryqoTheme.spacing.md),
            ) {
                BrixAvatar(mood = BrixMood.HAPPY, size = 36.dp)
                Text(
                    stringResource(R.string.feature_onboarding_name_greeting, name.trim()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnboardingBody,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
