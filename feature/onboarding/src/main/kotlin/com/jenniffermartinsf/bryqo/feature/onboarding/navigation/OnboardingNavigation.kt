package com.jenniffermartinsf.bryqo.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.onboarding.AgeScreen
import com.jenniffermartinsf.bryqo.feature.onboarding.OnboardingScreen
import kotlinx.serialization.Serializable

@Serializable
data object AgeRoute

@Serializable
data object OnboardingRoute

/** O onboarding aberto de novo pelo Perfil, por cima do app. */
@Serializable
data object OnboardingReviewRoute

/** Vem antes de tudo e some sozinha quando a idade é confirmada. */
fun NavGraphBuilder.ageScreen() {
    composable<AgeRoute> { AgeScreen() }
}

fun NavGraphBuilder.onboardingScreen(onSignInClick: () -> Unit) {
    composable<OnboardingRoute> { OnboardingScreen(onSignInClick = onSignInClick) }
}

fun NavGraphBuilder.onboardingReviewScreen(onFinished: () -> Unit) {
    composable<OnboardingReviewRoute> { OnboardingScreen(onSignInClick = null, onFinished = onFinished) }
}
