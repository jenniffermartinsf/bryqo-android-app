package com.jenniffermartinsf.bryqo.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.onboarding.OnboardingScreen
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute

fun NavGraphBuilder.onboardingScreen(onFinished: () -> Unit, onSignInClick: () -> Unit) {
    composable<OnboardingRoute> { OnboardingScreen(onFinished = onFinished, onSignInClick = onSignInClick) }
}
