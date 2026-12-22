package com.jenniffermartinsf.bryqo.feature.valley.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.valley.ValleyScreen
import kotlinx.serialization.Serializable

@Serializable
data object ValleyRoute

fun NavController.navigateToValley(navOptions: NavOptions? = null) = navigate(ValleyRoute, navOptions)

fun NavGraphBuilder.valleyScreen(onLessonClick: (String) -> Unit, onTrainingClick: () -> Unit) {
    composable<ValleyRoute> { ValleyScreen(onLessonClick = onLessonClick, onTrainingClick = onTrainingClick) }
}
