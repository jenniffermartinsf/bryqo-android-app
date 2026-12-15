package com.jenniffermartinsf.bryqo.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.jenniffermartinsf.bryqo.StartDestination
import com.jenniffermartinsf.bryqo.feature.achievements.navigation.achievementsScreen
import com.jenniffermartinsf.bryqo.feature.auth.navigation.LoginRoute
import com.jenniffermartinsf.bryqo.feature.auth.navigation.SignUpRoute
import com.jenniffermartinsf.bryqo.feature.auth.navigation.loginScreen
import com.jenniffermartinsf.bryqo.feature.auth.navigation.signUpScreen
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.backpackScreen
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.navigateToBackpackNotes
import com.jenniffermartinsf.bryqo.feature.learn.navigation.LearnGraph
import com.jenniffermartinsf.bryqo.feature.learn.navigation.learnSection
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.lessonScreen
import com.jenniffermartinsf.bryqo.feature.lesson.navigation.navigateToLesson
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.OnboardingRoute
import com.jenniffermartinsf.bryqo.feature.onboarding.navigation.onboardingScreen
import com.jenniffermartinsf.bryqo.feature.profile.navigation.profileScreen
import com.jenniffermartinsf.bryqo.feature.review.navigation.navigateToReview
import com.jenniffermartinsf.bryqo.feature.review.navigation.reviewScreen
import com.jenniffermartinsf.bryqo.feature.valley.navigation.valleyScreen
import com.jenniffermartinsf.bryqo.ui.BryqoAppState

/** Liga as features entre si. Nenhuma feature conhece outra: as rotas se encontram aqui. */
@Composable
fun BryqoNavHost(
    appState: BryqoAppState,
    startDestination: StartDestination,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier,
) {
    val navController = appState.navController
    val activity = LocalActivity.current
    // Na base da pilha (login depois do onboarding, ou depois de sair da conta) não há para onde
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
    // Login aberto pelo "Já tenho conta" do onboarding volta para terminá-lo: o progresso ainda
    // não vem da nuvem. Nos outros casos a conta pronta abre o app.
    val onAuthenticated: () -> Unit = {
        if (navController.previousBackStackEntry?.destination?.hasRoute<OnboardingRoute>() == true) {
            navController.popBackStack()
        } else {
            appState.navigateToApp()
        }
    }
    NavHost(
        navController = navController,
        startDestination = when (startDestination) {
            StartDestination.ONBOARDING -> OnboardingRoute
            StartDestination.SIGN_IN -> LoginRoute
            StartDestination.APP -> LearnGraph
        },
        modifier = modifier,
    ) {
        onboardingScreen(
            onFinished = {
                if (isSignedIn) {
                    appState.navigateToApp()
                } else {
                    // A conta é obrigatória: terminado o onboarding, o cadastro toma o lugar dele.
                    navController.navigate(SignUpRoute, navOptions { popUpTo(OnboardingRoute) { inclusive = true } })
                }
            },
            onSignInClick = { navController.navigate(LoginRoute) },
        )
        // Login e cadastro trocam de lugar entre si, sem empilhar um sobre o outro.
        loginScreen(
            onBack = back,
            onSignUpClick = {
                navController.navigate(SignUpRoute, navOptions { popUpTo(LoginRoute) { inclusive = true } })
            },
            onAuthenticated = onAuthenticated,
        )
        signUpScreen(
            onBack = back,
            onSignInClick = {
                navController.navigate(LoginRoute, navOptions { popUpTo(SignUpRoute) { inclusive = true } })
            },
            onAuthenticated = onAuthenticated,
        )
        valleyScreen(onLessonClick = { navController.navigateToLesson(it) })
        learnSection(
            onLessonClick = { navController.navigateToLesson(it) },
            onReviewClick = { navController.navigateToReview() },
        ) {
            lessonScreen(onClose = { navController.popBackStack() })
            reviewScreen(
                onLessonClick = { navController.navigateToLesson(it, isReview = true) },
                onBack = { navController.popBackStack() },
            )
        }
        backpackScreen(
            onReviewClick = { navController.navigateToReview() },
            onLessonReviewClick = { navController.navigateToLesson(it, isReview = true) },
            onNotesClick = { navController.navigateToBackpackNotes(it) },
            onBack = { navController.popBackStack() },
        )
        achievementsScreen()
        profileScreen()
    }
}
