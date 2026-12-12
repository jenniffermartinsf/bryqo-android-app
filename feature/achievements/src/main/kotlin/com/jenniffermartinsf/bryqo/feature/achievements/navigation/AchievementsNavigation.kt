package com.jenniffermartinsf.bryqo.feature.achievements.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.achievements.AchievementsScreen
import kotlinx.serialization.Serializable

@Serializable
data object AchievementsRoute

fun NavController.navigateToAchievements(navOptions: NavOptions? = null) = navigate(AchievementsRoute, navOptions)

fun NavGraphBuilder.achievementsScreen() {
    composable<AchievementsRoute> { AchievementsScreen() }
}
