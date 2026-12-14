package com.jenniffermartinsf.bryqo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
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
fun BryqoNavHost(appState: BryqoAppState, startWithOnboarding: Boolean, modifier: Modifier = Modifier) {
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = if (startWithOnboarding) OnboardingRoute else LearnGraph,
        modifier = modifier,
    ) {
        onboardingScreen(
            onFinished = {
                navController.navigate(LearnGraph, navOptions { popUpTo(OnboardingRoute) { inclusive = true } })
            },
            onSignInClick = { navController.navigate(LoginRoute) },
        )
        // Login e cadastro trocam de lugar entre si, sem empilhar um sobre o outro. Com a conta
        // criada ou aberta, a pessoa volta para onde estava; trazer o progresso da nuvem é a
        // sincronização da Fase 5.
        loginScreen(
            onBack = { navController.popBackStack() },
            onSignUpClick = {
                navController.navigate(SignUpRoute, navOptions { popUpTo(LoginRoute) { inclusive = true } })
            },
            onAuthenticated = { navController.popBackStack(LoginRoute, inclusive = true) },
        )
        signUpScreen(
            onBack = { navController.popBackStack() },
            onSignInClick = {
                navController.navigate(LoginRoute, navOptions { popUpTo(SignUpRoute) { inclusive = true } })
            },
            onAuthenticated = { navController.popBackStack(SignUpRoute, inclusive = true) },
        )
        valleyScreen(onLessonClick = { navController.navigateToLesson(it) })
        learnSection(
            onLessonClick = { navController.navigateToLesson(it) },
            onReviewClick = { navController.navigateToReview() },
        ) {
            lessonScreen(onClose = { navController.popBackStack() })
            reviewScreen(onLessonClick = { navController.navigateToLesson(it, isReview = true) })
        }
        backpackScreen(
            onReviewClick = { navController.navigateToReview() },
            onLessonReviewClick = { navController.navigateToLesson(it, isReview = true) },
            onNotesClick = { navController.navigateToBackpackNotes(it) },
            onBack = { navController.popBackStack() },
        )
        achievementsScreen()
        profileScreen(onSignInClick = { navController.navigate(LoginRoute) })
    }
}
