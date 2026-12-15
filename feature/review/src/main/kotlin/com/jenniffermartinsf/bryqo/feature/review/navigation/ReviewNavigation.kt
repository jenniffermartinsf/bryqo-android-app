package com.jenniffermartinsf.bryqo.feature.review.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.review.ReviewScreen
import kotlinx.serialization.Serializable

@Serializable
data object ReviewRoute

fun NavController.navigateToReview(navOptions: NavOptions? = null) = navigate(ReviewRoute, navOptions)

fun NavGraphBuilder.reviewScreen(onLessonClick: (String) -> Unit, onBack: () -> Unit) {
    composable<ReviewRoute> {
        ReviewScreen(onLessonClick = onLessonClick, onBack = onBack)
    }
}
