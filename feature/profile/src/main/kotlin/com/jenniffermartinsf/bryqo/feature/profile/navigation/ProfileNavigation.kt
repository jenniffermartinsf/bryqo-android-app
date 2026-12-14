package com.jenniffermartinsf.bryqo.feature.profile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.profile.ProfileScreen
import kotlinx.serialization.Serializable

@Serializable
data object ProfileRoute

fun NavController.navigateToProfile(navOptions: NavOptions? = null) = navigate(ProfileRoute, navOptions)

fun NavGraphBuilder.profileScreen(onSignInClick: () -> Unit) {
    composable<ProfileRoute> { ProfileScreen(onSignInClick = onSignInClick) }
}
