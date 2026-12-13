package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.gamification.DisplayName

private object HeroColors {
    val Hill = Color(0xFF1B442B)
    val River = Color(0xFF2A6264)
    val Sun = Color(0xFFD4A139)
    val PillBackground = Color(0xFF111512)
    val ChipBackground = Color(0xFF131C19)
    val ChipBorder = Color(0xFF2D3532)
    val RingGap = Color(0xFF1D221E)
}

@Composable
internal fun WelcomeStep() {
    StepBody(horizontalAlignment = Alignment.CenterHorizontally) {
        WelcomeHero()
        Spacer(Modifier.height(28.dp))
        StepTitle(stringResource(R.string.feature_onboarding_welcome_title), textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text(
            stringResource(R.string.feature_onboarding_welcome_description),
            style = MaterialTheme.typography.bodyMedium,
            color = OnboardingColors.Body,
            textAlign = TextAlign.Center,
        )
    }
}

/** O cartão do vale: o Brix no centro, colinas, rio e sol desenhados atrás. */
@Composable
private fun WelcomeHero() {
    val shape = RoundedCornerShape(18.dp)
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(HERO_WIDTH / HERO_HEIGHT)
            .clip(shape)
            .background(BryqoTheme.colors.surface)
            .border(1.dp, BryqoTheme.colors.border, shape),
    ) {
        Canvas(Modifier.fillMaxSize()) { drawHeroLandscape() }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(top = 20.dp, bottom = 18.dp),
        ) {
            GreetingPill()
            Spacer(Modifier.weight(1f))
            LogoBadge(size = 150.dp, ringColor = OnboardingColors.Ring, gapColor = HeroColors.RingGap)
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TopicChip(stringResource(R.string.feature_onboarding_welcome_topic_logic))
                TopicChip(stringResource(R.string.feature_onboarding_welcome_topic_algorithms))
                TopicChip(stringResource(R.string.feature_onboarding_welcome_topic_big_o))
            }
        }
    }
}

@Composable
private fun GreetingPill() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(HeroColors.PillBackground, CircleShape)
            .border(1.dp, OnboardingColors.Ring, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Box(Modifier.size(7.dp).background(BryqoTheme.colors.primary, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(
            stringResource(R.string.feature_onboarding_welcome_greeting),
            style = HeroMono,
            color = BryqoTheme.colors.primary,
        )
    }
}

@Composable
private fun TopicChip(text: String) {
    Text(
        text,
        style = HeroMono,
        color = BryqoTheme.colors.textPrimary,
        modifier = Modifier
            .background(HeroColors.ChipBackground, CircleShape)
            .border(1.dp, HeroColors.ChipBorder, CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

private val HeroMono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 18.sp)

/** O logo do Bryqo num círculo, com um anel em volta. Usado na boas-vindas e na tela final. */
@Composable
internal fun LogoBadge(size: Dp, ringColor: Color, gapColor: Color, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.feature_onboarding_logo_description)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .background(gapColor, CircleShape)
            .border(2.dp, ringColor, CircleShape)
            .semantics { contentDescription = description },
    ) {
        Image(
            painter = painterResource(DesignR.drawable.bryqo_logo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size - 14.dp)
                .clip(CircleShape),
        )
    }
}

private const val HERO_WIDTH = 350f
private const val HERO_HEIGHT = 276f

/** Colinas, rio e sol numa grade de 350×276, esticada para o tamanho do cartão. */
private fun DrawScope.drawHeroLandscape() {
    val sx = size.width / HERO_WIDTH
    val sy = size.height / HERO_HEIGHT
    fun path(block: Path.() -> Unit) = Path().apply(block)
    fun Path.m(x: Float, y: Float) = moveTo(x * sx, y * sy)
    fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x: Float, y: Float) =
        cubicTo(x1 * sx, y1 * sy, x2 * sx, y2 * sy, x * sx, y * sy)
    fun Path.l(x: Float, y: Float) = lineTo(x * sx, y * sy)

    drawCircle(HeroColors.Sun, radius = 18f * sx, center = Offset(293f * sx, 186f * sy))
    drawPath(
        path {
            m(0f, 214f)
            c(90f, 198f, 150f, 222f, 230f, 210f)
            c(290f, 201f, 330f, 206f, 350f, 212f)
            l(350f, 276f)
            l(0f, 276f)
            close()
        },
        HeroColors.Hill,
    )
    drawPath(
        path {
            m(0f, 246f)
            c(100f, 240f, 210f, 256f, 350f, 244f)
            l(350f, 276f)
            l(0f, 276f)
            close()
        },
        HeroColors.River,
    )
}

private data class Highlight(
    val icon: ImageVector,
    val tint: Color,
    val tile: Color,
    val title: Int,
    val description: Int,
)

@Composable
internal fun FundamentalsStep() {
    val highlights = listOf(
        Highlight(
            Icons.Rounded.Timer,
            OnboardingColors.Blue,
            OnboardingColors.BlueTile,
            R.string.feature_onboarding_fundamentals_short_title,
            R.string.feature_onboarding_fundamentals_short_description,
        ),
        Highlight(
            Icons.Rounded.EmojiEvents,
            BryqoTheme.colors.primary,
            OnboardingColors.GreenTile,
            R.string.feature_onboarding_fundamentals_progress_title,
            R.string.feature_onboarding_fundamentals_progress_description,
        ),
        Highlight(
            Icons.Rounded.Architecture,
            BryqoTheme.colors.sun,
            OnboardingColors.AmberTile,
            R.string.feature_onboarding_fundamentals_solid_title,
            R.string.feature_onboarding_fundamentals_solid_description,
        ),
    )
    StepBody {
        StepTitle(stringResource(R.string.feature_onboarding_fundamentals_title))
        Spacer(Modifier.height(10.dp))
        StepDescription(stringResource(R.string.feature_onboarding_fundamentals_description))
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            highlights.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BryqoTheme.colors.surface, OptionCardShape)
                        .border(1.dp, BryqoTheme.colors.border, OptionCardShape)
                        .padding(16.dp),
                ) {
                    IconTile(item.icon, item.tint, item.tile, size = 44.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(item.title),
                            style = MaterialTheme.typography.titleMedium,
                            color = BryqoTheme.colors.textPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            stringResource(item.description),
                            style = OptionDescription,
                            color = OnboardingColors.Body,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun NameStep(name: String, onNameChange: (String) -> Unit, onDone: () -> Unit) {
    val colors = BryqoTheme.colors
    var focused by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(14.dp)
    val label = stringResource(R.string.feature_onboarding_name_label)
    // O campo guarda o próprio texto (e sobrevive à rotação); o ViewModel recebe cada mudança.
    val fieldState = rememberTextFieldState(initialText = name)
    val currentOnNameChange by rememberUpdatedState(onNameChange)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { currentOnNameChange(it) }
    }
    StepBody {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .background(colors.selectedSurface, RoundedCornerShape(14.dp))
                .border(1.dp, OnboardingColors.SelectedBorder, RoundedCornerShape(14.dp)),
        ) {
            Icon(
                Icons.Rounded.Person,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        StepTitle(stringResource(R.string.feature_onboarding_name_title))
        Spacer(Modifier.height(10.dp))
        StepDescription(stringResource(R.string.feature_onboarding_name_description))
        Spacer(Modifier.height(24.dp))
        StepTag(label)
        Spacer(Modifier.height(10.dp))
        BasicTextField(
            state = fieldState,
            lineLimits = TextFieldLineLimits.SingleLine,
            // O campo não aceita mais do que as regras da nuvem guardam.
            inputTransformation = InputTransformation.maxLengthTrim(DisplayName.MAX_LENGTH),
            textStyle = TextStyle(
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
            ),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            onKeyboardAction = { onDone() },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = label },
            decorator = { inner ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface, fieldShape)
                        .border(
                            width = if (focused) 1.5.dp else 1.dp,
                            color = if (focused) NameFieldFocused else colors.border,
                            shape = fieldShape,
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) { inner() }
            },
        )
        Spacer(Modifier.height(12.dp))
        AnimatedVisibility(
            visible = name.isNotBlank(),
            enter = fadeIn() + slideInVertically { -it / 3 },
            exit = fadeOut(),
        ) {
            BrixGreeting(stringResource(R.string.feature_onboarding_name_greeting, name.trim()))
        }
    }
}

private val NameFieldFocused = Color(0xFF6DA079)

/** Linha com o Brix pequeno e uma frase dele, como um balão discreto. */
@Composable
private fun BrixGreeting(text: String) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(OnboardingColors.Inset, shape)
            .border(1.dp, OnboardingColors.InsetBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Image(
            painter = painterResource(DesignR.drawable.bryqo_logo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(24.dp).clip(CircleShape),
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = OptionDescription, color = OnboardingColors.Body)
    }
}
