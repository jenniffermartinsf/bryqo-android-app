package com.jenniffermartinsf.bryqo.feature.paywall

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSecondaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.core.scene.SceneBeside
import com.jenniffermartinsf.bryqo.core.scene.StatusBarCover
import com.jenniffermartinsf.bryqo.core.scene.ValleyPanorama
import com.jenniffermartinsf.bryqo.core.scene.panoramaHeight
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.Price
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlan
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlans
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

private val PlanShape = RoundedCornerShape(16.dp)
private val BodyText = Color(0xFFB5BDB7)

@Composable
internal fun PaywallScreen(onAccountClick: () -> Unit, viewModel: PaywallViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val privacyUrl = stringResource(R.string.feature_paywall_privacy_url)
    val termsUrl = stringResource(R.string.feature_paywall_terms_url)
    uiState?.let { state ->
        PaywallContent(
            uiState = state,
            actions = PaywallActions(
                onSelect = viewModel::onSelect,
                onSubscribe = viewModel::onSubscribe,
                onRetry = viewModel::loadPlans,
                onRestore = viewModel::onRestore,
                // Sem navegador no aparelho não há o que abrir: melhor nada do que fechar o app.
                onPrivacyClick = { runCatching { uriHandler.openUri(privacyUrl) } },
                onTermsClick = { runCatching { uriHandler.openUri(termsUrl) } },
                onAccountClick = onAccountClick,
            ),
        )
    }
}

internal data class PaywallActions(
    val onSelect: (PlanPeriod) -> Unit = {},
    val onSubscribe: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onRestore: () -> Unit = {},
    val onPrivacyClick: () -> Unit = {},
    val onTermsClick: () -> Unit = {},
    val onAccountClick: () -> Unit = {},
)

@Composable
internal fun PaywallContent(uiState: PaywallUiState, actions: PaywallActions) {
    SceneBeside(
        scene = { DawnValley(it) },
        modifier = Modifier.background(BryqoTheme.colors.background),
    ) { isBeside -> PaywallPage(uiState, actions, isBeside) }
}

@Composable
private fun PaywallPage(uiState: PaywallUiState, actions: PaywallActions, isBeside: Boolean) {
    val spacing = BryqoTheme.spacing
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sceneHeight = panoramaHeight(maxWidth, maxHeight, perWidth = 0.54f)
        val scroll = rememberScrollState()
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll),
            ) {
                if (isBeside) {
                    Spacer(Modifier.statusBarsPadding().height(spacing.xl))
                } else {
                    DawnValley(Modifier.fillMaxWidth().height(sceneHeight))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .then(if (isBeside) Modifier else Modifier.overlapAbove(spacing.xl))
                        .widthIn(max = BryqoLayout.readableWidth)
                        .fillMaxWidth()
                        .padding(horizontal = spacing.xl),
                ) {
                    Header(uiState)
                    Spacer(Modifier.height(18.dp))
                    Benefits(uiState)
                    if (!uiState.isExpired) FirstClassNote()
                    Spacer(Modifier.height(18.dp))
                    Plans(uiState, actions)
                    Spacer(Modifier.height(4.dp))
                    Links(uiState, actions)
                }
            }
            // Só o botão fica fixo: o preço e as condições nunca ficam escondidos atrás dele.
            BryqoPrimaryButton(
                text = subscribeLabel(uiState),
                onClick = actions.onSubscribe,
                state = buttonState(uiState),
                modifier = Modifier
                    .widthIn(max = BryqoLayout.readableWidth)
                    .padding(horizontal = spacing.xl)
                    .padding(top = spacing.sm, bottom = spacing.lg),
            )
        }
        val scenePixels = with(LocalDensity.current) { sceneHeight.toPx() }
        val sceneIsGone by remember(scenePixels, isBeside) {
            derivedStateOf {
                scroll.value >
                    if (isBeside) 0f else scenePixels * 0.8f
            }
        }
        StatusBarCover(isVisible = sceneIsGone)
    }
}

/** Sobe por cima do fim da cena, onde ela já está escura, sem deixar um vão embaixo. */
private fun Modifier.overlapAbove(overlap: Dp) = layout { measurable, constraints ->
    val content = measurable.measure(constraints)
    val shift = overlap.roundToPx()
    layout(content.width, (content.height - shift).coerceAtLeast(0)) { content.place(0, -shift) }
}

/** O vale clareia quando a tela abre, com a barragem pronta: o dia em que a base começa. */
@Composable
private fun DawnValley(modifier: Modifier = Modifier) {
    var hasRisen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { hasRisen = true }
    // Com "Remover animações" ligado no sistema, o dia já aparece claro.
    val light by animateFloatAsState(
        if (hasRisen) 1f else 0f,
        tween(DAWN_MILLIS, DAWN_DELAY_MILLIS, EaseInOut),
        label = "dawn",
    )
    val dawn = BryqoTheme.colors.sun
    val coral = BryqoTheme.colors.coral
    ValleyPanorama(
        completedLessons = 1,
        totalLessons = 1,
        modifier = modifier
            .clearAndSetSemantics { }
            .drawWithContent {
                drawContent()
                drawRect(
                    Brush.verticalGradient(
                        0f to coral.copy(alpha = 0.42f * light),
                        0.32f to dawn.copy(alpha = 0.3f * light),
                        0.72f to dawn.copy(alpha = 0f),
                    ),
                    blendMode = BlendMode.Plus,
                )
            },
    )
}

@Composable
private fun buttonState(uiState: PaywallUiState): BryqoButtonState = when {
    uiState.status.isActive -> BryqoButtonState.Success
    uiState.isBusy -> BryqoButtonState.Loading
    uiState.isPending -> BryqoButtonState.Disabled(stringResource(R.string.feature_paywall_missing_payment))
    uiState.plans == PlansUi.Loading -> BryqoButtonState.Disabled(stringResource(R.string.feature_paywall_loading))
    uiState.plans == PlansUi.Unavailable ->
        BryqoButtonState.Disabled(stringResource(R.string.feature_paywall_missing_plans))
    uiState.message == PaywallMessage.PURCHASE_FAILED -> BryqoButtonState.Error
    else -> BryqoButtonState.Normal
}

@Composable
private fun Header(uiState: PaywallUiState) {
    val colors = BryqoTheme.colors
    Text(
        title(uiState),
        style = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold),
        color = colors.textPrimary,
        modifier = Modifier.fillMaxWidth().semantics { heading() },
    )
    Spacer(Modifier.height(6.dp))
    Text(
        if (uiState.isExpired) savedProgress(uiState) else stringResource(R.string.feature_paywall_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = BodyText,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun title(uiState: PaywallUiState): String {
    if (uiState.name.isEmpty()) {
        return stringResource(
            if (uiState.isExpired) {
                R.string.feature_paywall_title_expired_no_name
            } else {
                R.string.feature_paywall_title_no_name
            },
        )
    }
    val title = when {
        uiState.isExpired -> R.string.feature_paywall_title_expired
        else -> when (uiState.goal) {
            LearningGoal.INTERVIEWS -> R.string.feature_paywall_title_interviews
            LearningGoal.FILL_GAPS -> R.string.feature_paywall_title_gaps
            LearningGoal.REVIEW_FUNDAMENTALS -> R.string.feature_paywall_title_review
            LearningGoal.SOLID_FOUNDATION, null -> R.string.feature_paywall_title_foundation
        }
    }
    return stringResource(title, uiState.name)
}

private const val DAWN_MILLIS = 2_400
private const val DAWN_DELAY_MILLIS = 300

/** O que a pessoa já construiu, com os números dela. */
@Composable
private fun savedProgress(uiState: PaywallUiState): String {
    if (uiState.completedLessons == 0) return stringResource(R.string.feature_paywall_expired_nothing)
    val lessons =
        pluralStringResource(R.plurals.feature_paywall_lessons, uiState.completedLessons, uiState.completedLessons)
    if (uiState.streakDays == 0) return stringResource(R.string.feature_paywall_expired_lessons_only, lessons)
    val streak = pluralStringResource(R.plurals.feature_paywall_streak, uiState.streakDays, uiState.streakDays)
    return stringResource(R.string.feature_paywall_expired_streak, lessons, streak)
}

@Composable
private fun Benefits(uiState: PaywallUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        uiState.benefits.forEach { benefit ->
            Row {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = BryqoTheme.colors.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    benefitText(benefit, uiState),
                    style = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
                    color = BryqoTheme.colors.textPrimary,
                )
            }
        }
    }
}

/** Sem avaliações ainda, a tela diz a verdade: quem assina agora está entre os primeiros. */
@Composable
private fun FirstClassNote() {
    Text(
        stringResource(R.string.feature_paywall_first_class),
        style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
        color = BryqoTheme.colors.sun,
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
    )
}

@Composable
private fun benefitText(benefit: PaywallBenefit, uiState: PaywallUiState): String = when (benefit) {
    PaywallBenefit.CHALLENGES -> stringResource(R.string.feature_paywall_benefit_challenges)
    PaywallBenefit.DAILY_TRAINING -> stringResource(R.string.feature_paywall_benefit_training)
    PaywallBenefit.FUNDAMENTALS -> if (uiState.trackCount > 1) {
        stringResource(R.string.feature_paywall_benefit_tracks, uiState.trackCount, uiState.lessonCount)
    } else {
        stringResource(R.string.feature_paywall_benefit_fundamentals, uiState.unitCount, uiState.lessonCount)
    }
    PaywallBenefit.REVIEWS -> stringResource(R.string.feature_paywall_benefit_reviews)
}

@Composable
private fun Plans(uiState: PaywallUiState, actions: PaywallActions) {
    val haptics = LocalHapticFeedback.current
    when (val plans = uiState.plans) {
        PlansUi.Loading -> LoadingPlans()
        PlansUi.Unavailable -> UnavailablePlans(actions.onRetry)
        is PlansUi.Ready -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
                PlanPeriod.entries.forEach { period ->
                    PlanCard(
                        plan = plans.plans[period],
                        savingsPercent = plans.plans.annualSavingsPercent.takeIf { period == PlanPeriod.ANNUAL },
                        selected = period == uiState.selected,
                        enabled = !uiState.isBusy && !uiState.isPending,
                        onClick = {
                            if (period != uiState.selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            }
                            actions.onSelect(period)
                        },
                    )
                }
            }
            StatusText(uiState)
            Spacer(Modifier.height(12.dp))
            Text(
                stringResource(
                    when (uiState.selected) {
                        PlanPeriod.ANNUAL -> R.string.feature_paywall_legal_annual
                        PlanPeriod.MONTHLY -> R.string.feature_paywall_legal_monthly
                    },
                    plans.plans[uiState.selected].price.format(),
                ),
                style = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
                color = BodyText,
                textAlign = TextAlign.Center,
            )
        }
    }
    if (uiState.plans !is PlansUi.Ready) StatusText(uiState)
}

@Composable
private fun PlanCard(
    plan: SubscriptionPlan,
    savingsPercent: Int?,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = BryqoTheme.colors
    val background by animateColorAsState(if (selected) colors.selectedSurface else colors.surface, label = "bg")
    val border by animateColorAsState(if (selected) colors.primary else colors.border, label = "border")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(PlanShape)
            .background(background)
            .border(if (selected) 2.dp else 1.dp, border, PlanShape)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Radio(selected)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(
                        if (plan.period == PlanPeriod.ANNUAL) {
                            R.string.feature_paywall_annual
                        } else {
                            R.string.feature_paywall_monthly
                        },
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = BodyText,
                )
                if (savingsPercent != null) SavingsTag(savingsPercent)
            }
            // O valor cobrado é o maior texto do cartão; a conta por mês é só apoio.
            Text(
                stringResource(
                    if (plan.period == PlanPeriod.ANNUAL) {
                        R.string.feature_paywall_annual_price
                    } else {
                        R.string.feature_paywall_monthly_price
                    },
                    plan.price.format(),
                ),
                style = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            if (plan.period == PlanPeriod.ANNUAL) {
                Text(
                    stringResource(R.string.feature_paywall_monthly_equivalent, plan.monthlyPrice.format()),
                    style = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
                    color = BodyText,
                )
            }
        }
    }
}

@Composable
private fun Radio(selected: Boolean) {
    val colors = BryqoTheme.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(22.dp)
            .border(2.dp, if (selected) colors.primary else colors.textSecondary, CircleShape),
    ) {
        if (selected) Box(Modifier.size(12.dp).background(colors.primary, CircleShape))
    }
}

@Composable
private fun SavingsTag(percent: Int) {
    Text(
        stringResource(R.string.feature_paywall_savings, percent),
        style = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold),
        color = BryqoTheme.colors.onPrimary,
        modifier = Modifier
            .background(BryqoTheme.colors.primary, CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

/** Espaço dos planos enquanto a loja responde: a tela não pula quando os preços chegam. */
@Composable
private fun LoadingPlans() {
    val description = stringResource(R.string.feature_paywall_loading)
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        listOf(92.dp, 72.dp).forEach { height ->
            Box(Modifier.fillMaxWidth().height(height).background(BryqoTheme.colors.surface, PlanShape))
        }
        Spacer(Modifier.height(56.dp))
    }
}

@Composable
private fun UnavailablePlans(onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .background(BryqoTheme.colors.surface, PlanShape)
            .border(1.dp, BryqoTheme.colors.border, PlanShape)
            .padding(20.dp),
    ) {
        Text(
            stringResource(R.string.feature_paywall_unavailable),
            style = MaterialTheme.typography.titleMedium,
            color = BryqoTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Spacer(Modifier.height(14.dp))
        BryqoSecondaryButton(stringResource(R.string.feature_paywall_retry), onClick = onRetry)
    }
}

/** Pagamento em confirmação ou o resultado da última ação, lido em voz alta. */
@Composable
private fun StatusText(uiState: PaywallUiState) {
    val colors = BryqoTheme.colors
    val (text, color) = when {
        uiState.isPending -> R.string.feature_paywall_pending to colors.sun
        else -> when (uiState.message) {
            PaywallMessage.RESTORED -> R.string.feature_paywall_restored to colors.success
            PaywallMessage.PURCHASE_FAILED -> R.string.feature_paywall_purchase_failed to colors.warning
            PaywallMessage.NOTHING_TO_RESTORE -> R.string.feature_paywall_nothing_to_restore to colors.warning
            PaywallMessage.RESTORE_FAILED -> R.string.feature_paywall_restore_failed to colors.warning
            null -> return
        }
    }
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun Links(uiState: PaywallUiState, actions: PaywallActions) {
    FlowRow(horizontalArrangement = Arrangement.Center) {
        Link(R.string.feature_paywall_restore, enabled = !uiState.isBusy, onClick = actions.onRestore)
        Link(R.string.feature_paywall_privacy, onClick = actions.onPrivacyClick)
        Link(R.string.feature_paywall_terms, onClick = actions.onTermsClick)
        Link(
            R.string.feature_paywall_account,
            onClick = actions.onAccountClick,
        )
    }
}

@Composable
private fun Link(label: Int, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = BryqoLayout.minTouchTarget)
            .padding(horizontal = 6.dp),
    ) {
        Text(
            stringResource(label),
            style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
            color = Color(0xFF7FB6E1),
        )
    }
}

/** O botão repete o preço e o período: ninguém assina sem saber quanto. */
@Composable
private fun subscribeLabel(uiState: PaywallUiState): String {
    if (uiState.status.isActive) return stringResource(R.string.feature_paywall_subscribed)
    if (uiState.isBusy) return stringResource(R.string.feature_paywall_busy)
    val plans = (uiState.plans as? PlansUi.Ready)?.plans ?: return stringResource(R.string.feature_paywall_subscribe)
    val price = plans[uiState.selected].price.format()
    return stringResource(
        when (uiState.selected) {
            PlanPeriod.ANNUAL -> R.string.feature_paywall_subscribe_annual
            PlanPeriod.MONTHLY -> R.string.feature_paywall_subscribe_monthly
        },
        price,
    )
}

/** "R$ 99,90", na moeda que a loja informou e no formato do Brasil. */
internal fun Price.format(): String = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    .also { it.currency = Currency.getInstance(currency) }
    .format(amount)

@Preview(widthDp = 384, heightDp = 800)
@Composable
private fun PaywallPreview() {
    BryqoTheme {
        PaywallContent(
            PaywallUiState(
                name = "Jenni",
                goal = LearningGoal.SOLID_FOUNDATION,
                benefits = PaywallBenefit.orderFor(null),
                trackCount = 1,
                unitCount = 12,
                lessonCount = 41,
                completedLessons = 0,
                streakDays = 0,
                status = SubscriptionStatus.Inactive(),
                plans = PlansUi.Ready(
                    SubscriptionPlans(
                        annual = SubscriptionPlan(PlanPeriod.ANNUAL, Price(BigDecimal("99.90"), "BRL")),
                        monthly = SubscriptionPlan(PlanPeriod.MONTHLY, Price(BigDecimal("19.90"), "BRL")),
                    ),
                ),
                selected = PlanPeriod.ANNUAL,
                isBusy = false,
                message = null,
            ),
            PaywallActions(),
        )
    }
}
