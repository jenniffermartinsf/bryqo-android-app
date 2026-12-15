package com.jenniffermartinsf.bryqo.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hasRoute
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.StartDestination
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingRoute
import com.jenniffermartinsf.bryqo.navigation.BryqoNavHost
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.navigation.TopLevelDestination

/**
 * Casca do app: barra de abas adaptável (inferior no celular, lateral no tablet) em volta do
 * NavHost. É o equivalente à `TabView` com `.sidebarAdaptable` do iOS.
 */
@Composable
fun BryqoApp(
    startDestination: StartDestination,
    isSignedIn: Boolean,
    hasCompletedOnboarding: Boolean,
    pendingDeepLink: DeepLink?,
    onDeepLinkHandled: () -> Unit,
    appState: BryqoAppState = rememberBryqoAppState(),
) {
    val navigationState = rememberNavigationSuiteScaffoldState()
    val showBar = appState.shouldShowNavigationBar
    val currentDestination = appState.currentDestination
    LaunchedEffect(showBar) {
        if (showBar) navigationState.show() else navigationState.hide()
    }

    // A primeira tela é decidida uma vez; depois, quem muda de tela é a navegação.
    val initialDestination = remember { startDestination }

    // Sair da conta, de qualquer aba, leva ao login e apaga a pilha: voltar não reabre o app.
    var wasSignedIn by remember { mutableStateOf(isSignedIn) }
    LaunchedEffect(isSignedIn) {
        if (wasSignedIn && !isSignedIn) appState.navigateToSignIn()
        wasSignedIn = isSignedIn
    }

    // Só a exclusão da conta apaga o perfil: o app recomeça do zero, pelo onboarding.
    var wasOnboarded by remember { mutableStateOf(hasCompletedOnboarding) }
    val context = LocalContext.current
    LaunchedEffect(hasCompletedOnboarding) {
        if (wasOnboarded && !hasCompletedOnboarding) {
            Toast.makeText(context, R.string.app_account_deleted, Toast.LENGTH_LONG).show()
            appState.navigateToOnboarding()
        }
        wasOnboarded = hasCompletedOnboarding
    }

    // Entrou pelo "Já tenho conta" e a nuvem trouxe o perfil: o onboarding já foi feito em outro aparelho.
    val onOnboarding = currentDestination?.hasRoute<OnboardingRoute>() == true
    LaunchedEffect(isSignedIn, hasCompletedOnboarding, onOnboarding) {
        if (isSignedIn && hasCompletedOnboarding && onOnboarding) appState.navigateToApp()
    }

    LaunchedEffect(pendingDeepLink, startDestination) {
        // Antes do onboarding e da conta não há trilha para abrir: o link espera.
        if (pendingDeepLink != null && startDestination == StartDestination.APP) {
            appState.handle(pendingDeepLink)
            onDeepLinkHandled()
        }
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
                        Icon(
                            if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            stringResource(destination.label),
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = navItemColors,
                )
            }
        },
    ) {
        Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            BryqoNavHost(appState = appState, startDestination = initialDestination, isSignedIn = isSignedIn)
        }
    }
}

/** Cores da barra de abas, tiradas dos protótipos. */
private object NavBarColors {
    val Container = Color(0xFF181D19)
    val Indicator = Color(0xFF2A392D)
    val Unselected = Color(0xFFCFD4CF)
}
