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

/** Vem antes de tudo e some sozinha quando a idade é confirmada. */
fun NavGraphBuilder.ageScreen() {
    composable<AgeRoute> { AgeScreen() }
}

fun NavGraphBuilder.onboardingScreen(onSignInClick: () -> Unit) {
    composable<OnboardingRoute> { OnboardingScreen(onSignInClick = onSignInClick) }
}
