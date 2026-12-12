package com.jenniffermartinsf.bryqo.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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

    NavigationSuiteScaffold(
        state = navigationState,
        containerColor = BryqoTheme.colors.background,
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
                    label = { Text(stringResource(destination.label)) },
                )
            }
        },
    ) {
        Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            BryqoNavHost(appState = appState, startWithOnboarding = startWithOnboarding)
        }
    }
}

