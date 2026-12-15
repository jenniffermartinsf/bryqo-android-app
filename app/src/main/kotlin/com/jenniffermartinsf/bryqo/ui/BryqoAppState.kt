package com.jenniffermartinsf.bryqo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.jenniffermartinsf.bryqo.feature.auth.navigation.LoginRoute
import com.jenniffermartinsf.bryqo.feature.auth.navigation.SignUpRoute
import com.jenniffermartinsf.bryqo.feature.learn.navigation.LearnGraph
import com.jenniffermartinsf.bryqo.feature.learn.navigation.LearnRoute
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.LessonRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingRoute
import com.jenniffermartinsf.bryqo.feature.review.navigation.navigateToReview
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.navigation.TopLevelDestination

@Composable
fun rememberBryqoAppState(navController: NavHostController = rememberNavController()): BryqoAppState =
    remember(navController) { BryqoAppState(navController) }

/**
 * Estado de navegação do app, fora das telas (o equivalente ao `AppRouter` do iOS): aba atual,
 * quando esconder a barra e o que cada deep link faz.
 */
@Stable
class BryqoAppState(val navController: NavHostController) {
    val currentDestination: NavDestination?
        @Composable get() {
            val entry by navController.currentBackStackEntryAsState()
            return entry?.destination
        }

    /** A barra some durante a lição, no onboarding e nas telas de conta, como no iOS. */
    val shouldShowNavigationBar: Boolean
        @Composable get() {
            val destination = currentDestination ?: return false
            return fullScreenRoutes.none { destination.hasRoute(it) }
        }

    /** Troca de aba guardando a pilha da aba anterior: voltar a ela devolve a pessoa onde estava. */
    fun navigateToTopLevel(destination: TopLevelDestination) {
        navController.navigate(
            destination.route,
            navOptions {
                // A trilha é a base da pilha das abas. O início do grafo não serve: pode ser o
                // onboarding ou o login, que já saíram da pilha.
                popUpTo<LearnRoute> { saveState = true }
                launchSingleTop = true
                restoreState = true
            },
        )
    }

    /** Entra no app com a conta pronta: onboarding e telas de conta saem da pilha. */
    fun navigateToApp() {
        // Já na trilha (o onboarding e a sincronização podem pedir isto juntos): nada a fazer.
        if (navController.currentDestination?.hierarchy?.any { it.hasRoute<LearnGraph>() } == true) return
        navController.navigate(LearnGraph, navOptions { popUpTo(navController.graph.id) { inclusive = true } })
    }

    /** Sem conta, só o login: a pilha inteira some, e voltar fecha o app. */
    fun navigateToSignIn() {
        navController.navigate(LoginRoute, navOptions { popUpTo(navController.graph.id) { inclusive = true } })
    }

    /** Recomeço depois de excluir a conta: nada do app antigo fica na pilha. */
    fun navigateToOnboarding() {
        navController.navigate(OnboardingRoute, navOptions { popUpTo(navController.graph.id) { inclusive = true } })
    }

    fun handle(deepLink: DeepLink) {
        navigateToTopLevel(TopLevelDestination.LEARN)
        navController.popBackStack(LearnRoute, inclusive = false)
        if (deepLink == DeepLink.REVIEW) navController.navigateToReview()
    }
}

/** A aba está selecionada quando o destino atual está dentro dela (inclusive uma lição dentro de Aprender). */
fun NavDestination?.isInHierarchyOf(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true

private val fullScreenRoutes = listOf(LessonRoute::class, OnboardingRoute::class, LoginRoute::class, SignUpRoute::class)
