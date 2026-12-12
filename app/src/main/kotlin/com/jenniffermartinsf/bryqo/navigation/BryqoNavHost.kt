package com.jenniffermartinsf.bryqo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.navOptions
import com.jenniffermartinsf.bryqo.feature.achievements.navigation.achievementsScreen
import com.jenniffermartinsf.bryqo.feature.backpack.navigation.backpackScreen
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
        )
        valleyScreen()
        learnSection(
            onLessonClick = { navController.navigateToLesson(it) },
            onReviewClick = { navController.navigateToReview() },
        ) {
            lessonScreen(onClose = { navController.popBackStack() })
            reviewScreen(onLessonClick = { navController.navigateToLesson(it, isReview = true) })
        }
        backpackScreen()
        achievementsScreen()
        profileScreen()
    }
}
