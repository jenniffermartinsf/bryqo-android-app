package com.jenniffermartinsf.bryqo.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import com.jenniffermartinsf.bryqo.MainUiState
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.StartDestination
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.core.designsystem.component.LimitedFontScale
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.feature.auth.navigation.EntryRoute
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.LessonRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.AgeRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingRoute
import com.jenniffermartinsf.bryqo.feature.paywall.navigation.PaywallRoute
import com.jenniffermartinsf.bryqo.navigation.BryqoNavHost
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.navigation.TopLevelDestination
import com.jenniffermartinsf.bryqo.privacy.PolicyNotice
import com.jenniffermartinsf.bryqo.privacy.PolicyNoticeDialog
import com.jenniffermartinsf.bryqo.update.UpdateDialog
import kotlinx.coroutines.delay

/**
 * Casca do app: barra de abas adaptável (inferior no celular, lateral no tablet) em volta do
 * NavHost. É o equivalente à `TabView` com `.sidebarAdaptable` do iOS.
 */
@Composable
fun BryqoApp(
    state: MainUiState.Ready,
    pendingDeepLink: DeepLink?,
    onDeepLinkHandled: () -> Unit,
    isUpdatePromptVisible: Boolean,
    onUpdate: () -> Unit,
    onUpdateLater: () -> Unit,
    policyNotice: PolicyNotice?,
    onPolicyUnderstood: () -> Unit,
    onPolicyRemovePhoto: () -> Unit,
    onPolicyPostponed: () -> Unit,
    appState: BryqoAppState = rememberBryqoAppState(),
) {
    val navigationState = rememberNavigationSuiteScaffoldState()
    val showBar = appState.shouldShowNavigationBar
    val currentDestination = appState.currentDestination
    LaunchedEffect(showBar) {
        if (showBar) navigationState.show() else navigationState.hide()
    }

    // A primeira tela é decidida uma vez; depois, quem muda de tela é a navegação.
    val startDestination = state.startDestination
    val initialDestination = remember { startDestination }
    val isSignedIn = state.isSignedIn
    val hasCompletedOnboarding = state.hasCompletedOnboarding

    // Sair da conta, de qualquer aba, leva à entrada e apaga a pilha: voltar não reabre o app.
    var wasSignedIn by remember { mutableStateOf(isSignedIn) }
    LaunchedEffect(isSignedIn) {
        if (wasSignedIn && !isSignedIn) appState.navigateTo(StartDestination.ACCOUNT)
        wasSignedIn = isSignedIn
    }

    // Só a exclusão da conta apaga o perfil: o app recomeça do zero.
    var wasOnboarded by remember { mutableStateOf(hasCompletedOnboarding) }
    val context = LocalContext.current
    LaunchedEffect(hasCompletedOnboarding) {
        if (wasOnboarded && !hasCompletedOnboarding) {
            Toast.makeText(context, R.string.app_account_deleted, Toast.LENGTH_LONG).show()
            appState.navigateTo(startDestination)
        }
        wasOnboarded = hasCompletedOnboarding
    }

    // Cada etapa da entrada termina quando o estado muda, não quando a tela avisa: vale para quem
    // aceitou o plano, para o perfil que chegou da nuvem e para a compra confirmada mais tarde.
    val onAge = currentDestination?.hasRoute<AgeRoute>() == true
    val onOnboarding = currentDestination?.hasRoute<OnboardingRoute>() == true
    val onPaywall = currentDestination?.hasRoute<PaywallRoute>() == true
    LaunchedEffect(startDestination, onAge, onOnboarding, onPaywall) {
        val ageIsOver = onAge && state.isAdult
        val onboardingIsOver = onOnboarding && hasCompletedOnboarding
        val paywallIsOver = onPaywall && state.isSubscribed
        // Tempo de ver que a compra, ou a restauração, deu certo.
        if (paywallIsOver) delay(PURCHASE_SUCCESS_MILLIS)
        if (ageIsOver || onboardingIsOver || paywallIsOver) appState.navigateTo(startDestination)
    }

    // A assinatura acabou com o app aberto. Uma lição em andamento termina antes.
    val insideApp = TopLevelDestination.entries.any { currentDestination.isInHierarchyOf(it) }
    val inLesson = currentDestination?.hasRoute<LessonRoute>() == true
    LaunchedEffect(state.isSubscribed, insideApp, inLesson) {
        if (!state.isSubscribed && insideApp && !inLesson) appState.navigateTo(StartDestination.PAYWALL)
    }

    LaunchedEffect(pendingDeepLink, startDestination) {
        // Sem onboarding, assinatura e conta não há trilha para abrir: o link espera.
        if (pendingDeepLink != null && startDestination == StartDestination.APP) {
            appState.handle(pendingDeepLink)
            onDeepLinkHandled()
        }
    }

    // Só nas abas e na entrada: o aviso espera a lição, o treino, o onboarding e a compra terminarem.
    val onEntry = currentDestination?.hasRoute<EntryRoute>() == true
    if (isUpdatePromptVisible && (showBar || onEntry)) {
        UpdateDialog(onUpdate = onUpdate, onDismiss = onUpdateLater)
    } else if (policyNotice != null && showBar) {
        PolicyNoticeDialog(
            notice = policyNotice,
            onUnderstood = onPolicyUnderstood,
            onRemovePhoto = onPolicyRemovePhoto,
            onDismiss = onPolicyPostponed,
        )
    }

    val navItemColors = NavigationSuiteDefaults.itemColors(
        navigationBarItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = BryqoTheme.colors.primary,
            selectedTextColor = BryqoTheme.colors.primary,
            indicatorColor = NavBarColors.Indicator,
            unselectedIconColor = NavBarColors.Unselected,
            unselectedTextColor = NavBarColors.Unselected,
        ),
        navigationRailItemColors = NavigationRailItemDefaults.colors(
            selectedIconColor = BryqoTheme.colors.primary,
            selectedTextColor = BryqoTheme.colors.primary,
            indicatorColor = NavBarColors.Indicator,
            unselectedIconColor = NavBarColors.Unselected,
            unselectedTextColor = NavBarColors.Unselected,
        ),
    )

    NavigationSuiteScaffold(
        state = navigationState,
        containerColor = BryqoTheme.colors.background,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = NavBarColors.Container,
            navigationRailContainerColor = NavBarColors.Container,
        ),
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                val selected = currentDestination.isInHierarchyOf(destination)
                item(
                    selected = selected,
                    onClick = { appState.navigateToTopLevel(destination) },
                    icon = {
                        val icon = if (selected) destination.selectedIcon else destination.unselectedIcon
                        if (icon != null) {
                            Icon(icon, contentDescription = null)
                        } else {
                            Image(
                                painterResource(DesignR.drawable.brix_head),
                                contentDescription = null,
                                modifier = Modifier.size(33.dp, 28.dp),
                            )
                        }
                    },
                    label = {
                        // Cinco abas dividem a largura: com a letra maior, "Conquistas" quebraria no meio.
                        LimitedFontScale(MAX_TAB_FONT_SCALE) {
                            Text(
                                stringResource(destination.label),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    },
                    colors = navItemColors,
                )
            }
        },
    ) {
        // O topo fica por conta de cada tela: algumas têm uma cena que passa por baixo da barra de status.
        Box(
            Modifier.windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            ),
        ) {
            BryqoNavHost(appState = appState, startDestination = initialDestination, isSubscribed = state.isSubscribed)
        }
    }
}

private const val MAX_TAB_FONT_SCALE = 1f

private const val PURCHASE_SUCCESS_MILLIS = 1_200L

/** Cores da barra de abas, tiradas dos protótipos. */
private object NavBarColors {
    val Container = Color(0xFF181D19)
    val Indicator = Color(0xFF2A392D)
    val Unselected = Color(0xFFCFD4CF)
}
