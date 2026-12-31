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
import com.jenniffermartinsf.bryqo.StartDestination
import com.jenniffermartinsf.bryqo.feature.auth.navigation.EmailRoute
import com.jenniffermartinsf.bryqo.feature.auth.navigation.EntryRoute
import com.jenniffermartinsf.bryqo.feature.learn.navigation.LearnGraph
import com.jenniffermartinsf.bryqo.feature.learn.navigation.LearnRoute
import com.jenniffermartinsf.bryqo.feature.learn.navigation.TrackMapRoute
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.LessonRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.AgeRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingReviewRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingRoute
import com.jenniffermartinsf.bryqo.feature.paywall.navigation.PaywallRoute
import com.jenniffermartinsf.bryqo.feature.practice.navigation.ChallengeRoute
import com.jenniffermartinsf.bryqo.feature.practice.navigation.ConceptReviewRoute
import com.jenniffermartinsf.bryqo.feature.practice.navigation.TrainingRoute
import com.jenniffermartinsf.bryqo.feature.profile.navigation.AccountRoute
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

    /** A barra some durante a lição, no treino, no desafio, no rio das trilhas, no onboarding, no paywall e nas telas de conta. */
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

    /**
     * Muda de etapa: idade, onboarding, conta, paywall ou app. A pilha inteira some, e voltar fecha o app em
     * vez de reabrir a etapa anterior.
     */
    fun navigateTo(destination: StartDestination) {
        // Já no app (duas mudanças de estado podem pedir isto juntas): nada a fazer.
        val insideApp = navController.currentDestination?.hierarchy?.any { it.hasRoute<LearnGraph>() } == true
        if (destination == StartDestination.APP && insideApp) return
        navController.navigate(
            destination.route,
            navOptions { popUpTo(navController.graph.id) { inclusive = true } },
        )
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

private val fullScreenRoutes = listOf(
    LessonRoute::class,
    TrainingRoute::class,
    ConceptReviewRoute::class,
    ChallengeRoute::class,
    TrackMapRoute::class,
    AgeRoute::class,
    OnboardingRoute::class,
    OnboardingReviewRoute::class,
    PaywallRoute::class,
    AccountRoute::class,
    EntryRoute::class,
    EmailRoute::class,
)

/** A tela que abre cada etapa do app. */
val StartDestination.route: Any
    get() = when (this) {
        StartDestination.AGE -> AgeRoute
        StartDestination.ONBOARDING -> OnboardingRoute
        StartDestination.PAYWALL -> PaywallRoute
        StartDestination.ACCOUNT -> EntryRoute
        StartDestination.APP -> LearnGraph
    }
