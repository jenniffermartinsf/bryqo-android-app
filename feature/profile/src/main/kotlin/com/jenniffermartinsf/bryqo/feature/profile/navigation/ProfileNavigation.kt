package com.jenniffermartinsf.bryqo.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.profile.ProfileScreen
import kotlinx.serialization.Serializable

@Serializable
data object ProfileRoute

/** O mesmo Perfil fora das abas: quem está sem assinatura ainda pode sair e excluir a conta. */
@Serializable
data object AccountRoute

fun NavController.navigateToProfile(navOptions: NavOptions? = null) = navigate(ProfileRoute, navOptions)

fun NavController.navigateToAccount() = navigate(AccountRoute)

fun NavGraphBuilder.profileScreen(onReviewOnboarding: () -> Unit) {
    composable<ProfileRoute> { ProfileScreen(onReviewOnboarding = onReviewOnboarding) }
}

fun NavGraphBuilder.accountScreen(onBack: () -> Unit) {
    composable<AccountRoute> { ProfileScreen(onBack = onBack) }
}
