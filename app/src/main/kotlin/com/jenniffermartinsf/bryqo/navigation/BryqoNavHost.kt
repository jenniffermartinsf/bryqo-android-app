package com.jenniffermartinsf.bryqo.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.jenniffermartinsf.bryqo.StartDestination
import com.jenniffermartinsf.bryqo.feature.achievements.navigation.achievementsScreen
import com.jenniffermartinsf.bryqo.feature.auth.navigation.EntryRoute
import com.jenniffermartinsf.bryqo.feature.auth.navigation.entryScreens
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.backpackScreen
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.navigateToBackpackNotes
import com.jenniffermartinsf.bryqo.feature.learn.navigation.TrackMapRoute
import com.jenniffermartinsf.bryqo.feature.learn.navigation.learnSection
import com.jenniffermartinsf.bryqo.feature.learn.navigation.navigateToTrackMap
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.LessonRoute
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.lessonScreen
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.navigateToLesson
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingReviewRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.ageScreen
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.onboardingReviewScreen
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.onboardingScreen
import com.jenniffermartinsf.bryqo.feature.paywall.navigation.paywallScreen
import com.jenniffermartinsf.bryqo.feature.practice.navigation.ConceptReviewRoute
import com.jenniffermartinsf.bryqo.feature.practice.navigation.navigateToChallenge
import com.jenniffermartinsf.bryqo.feature.practice.navigation.navigateToConceptReview
import com.jenniffermartinsf.bryqo.feature.practice.navigation.navigateToTraining
import com.jenniffermartinsf.bryqo.feature.practice.navigation.navigateToWorkshop
import com.jenniffermartinsf.bryqo.feature.practice.navigation.practiceScreens
import com.jenniffermartinsf.bryqo.feature.profile.navigation.accountScreen
import com.jenniffermartinsf.bryqo.feature.profile.navigation.navigateToAccount
import com.jenniffermartinsf.bryqo.feature.profile.navigation.profileScreen
import com.jenniffermartinsf.bryqo.feature.review.navigation.navigateToReview
import com.jenniffermartinsf.bryqo.feature.review.navigation.reviewScreen
import com.jenniffermartinsf.bryqo.feature.valley.navigation.valleyScreen
import com.jenniffermartinsf.bryqo.ui.BryqoAppState
import com.jenniffermartinsf.bryqo.ui.route

/** A lição entra no lugar da revisão: fechar volta para a agenda, e não para as perguntas. */
private val replacingConceptReview = navOptions { popUpTo<ConceptReviewRoute> { inclusive = true } }

/** Liga as features entre si. Nenhuma feature conhece outra: as rotas se encontram aqui. */
@Composable
fun BryqoNavHost(
    appState: BryqoAppState,
    startDestination: StartDestination,
    isSubscribed: Boolean,
    modifier: Modifier = Modifier,
) {
    val navController = appState.navController
    val activity = LocalActivity.current
    // Na base da pilha (a conta aberta logo depois da entrada, por exemplo) não há para onde
    // voltar: fechar o app é melhor que uma tela vazia.
    val back: () -> Unit = {
        if (navController.previousBackStackEntry ==
            null
        ) {
            activity?.finish()
        } else {
            navController.popBackStack()
        }
    }
    // Entrada aberta pelo "Já tenho conta" volta para o onboarding, que segue sozinho se a conta já
    // trouxer o plano. Nos outros casos a conta pronta segue para a assinatura ou para o app.
    val onAuthenticated: () -> Unit = {
        if (!navController.popBackStack<OnboardingRoute>(inclusive = false)) {
            appState.navigateTo(if (isSubscribed) StartDestination.APP else StartDestination.PAYWALL)
        }
    }
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier,
    ) {
        ageScreen()
        onboardingScreen(onSignInClick = { navController.navigate(EntryRoute) })
        onboardingReviewScreen(onFinished = { navController.popBackStack() })
        entryScreens(navController, onAuthenticated)
        paywallScreen(onAccountClick = { navController.navigateToAccount() })
        accountScreen(onBack = back)
        valleyScreen(
            onLessonClick = { navController.navigateToLesson(it) },
            onTrainingClick = { navController.navigateToTraining() },
        )
        learnSection(
            onLessonClick = { navController.navigateToLesson(it) },
            onReviewClick = { navController.navigateToReview() },
            onTrainingClick = { navController.navigateToTraining() },
            onWorkshopClick = { navController.navigateToWorkshop() },
            onTracksClick = { navController.navigateToTrackMap() },
            onTracksClose = { navController.popBackStack(TrackMapRoute, inclusive = true) },
        ) {
            lessonScreen(
                onClose = { navController.popBackStack() },
                onShowValley = {
                    navController.popBackStack()
                    appState.navigateToTopLevel(TopLevelDestination.VALLEY)
                },
            )
            practiceScreens(
                onClose = { navController.popBackStack() },
                onLessonReview = { navController.navigate(LessonRoute(it, isReview = true), replacingConceptReview) },
                onReadLesson = { navController.navigate(LessonRoute(it), replacingConceptReview) },
                onChallengeClick = { navController.navigateToChallenge(it) },
            )
            reviewScreen(
                onLessonClick = { navController.navigateToConceptReview(it) },
                onBack = { navController.popBackStack() },
            )
        }
        backpackScreen(
            onReviewClick = { navController.navigateToReview() },
            onLessonReviewClick = { navController.navigateToConceptReview(it) },
            onNotesClick = { navController.navigateToBackpackNotes(it) },
            onBack = { navController.popBackStack() },
        )
        achievementsScreen()
        profileScreen(onReviewOnboarding = { navController.navigate(OnboardingReviewRoute) })
    }
}
