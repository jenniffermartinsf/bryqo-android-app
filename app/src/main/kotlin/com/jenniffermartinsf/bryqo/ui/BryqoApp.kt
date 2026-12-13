package com.jenniffermartinsf.bryqo.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.navigation.BryqoNavHost
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.navigation.TopLevelDestination

/**
 * Casca do app: barra de abas adaptável (inferior no celular, lateral no tablet) em volta do
 * NavHost. É o equivalente à `TabView` com `.sidebarAdaptable` do iOS.
 */
@Composable
fun BryqoApp(
    startWithOnboarding: Boolean,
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

    LaunchedEffect(pendingDeepLink, startWithOnboarding) {
        // Antes do onboarding não há trilha para abrir: o link espera.
        if (pendingDeepLink != null && !startWithOnboarding) {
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
            BryqoNavHost(appState = appState, startWithOnboarding = startWithOnboarding)
        }
    }
}

/** Cores da barra de abas, tiradas dos protótipos. */
private object NavBarColors {
    val Container = Color(0xFF181D19)
    val Indicator = Color(0xFF2A392D)
    val Unselected = Color(0xFFCFD4CF)
}
