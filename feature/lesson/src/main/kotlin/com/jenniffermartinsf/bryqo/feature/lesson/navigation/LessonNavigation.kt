package com.jenniffermartinsf.bryqo.feature.lesson.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.lesson.LessonScreen
import kotlinx.serialization.Serializable

/** [isReview] diferencia uma lição nova de uma revisão espaçada (que rende 5 XP e não mexe na sequência). */
@Serializable
data class LessonRoute(val lessonId: String, val isReview: Boolean = false)

fun NavController.navigateToLesson(lessonId: String, isReview: Boolean = false, navOptions: NavOptions? = null) =
    navigate(LessonRoute(lessonId, isReview), navOptions)

fun NavGraphBuilder.lessonScreen(onClose: () -> Unit, onShowValley: () -> Unit) {
    composable<LessonRoute> {
        LessonScreen(onClose = onClose, onShowValley = onShowValley)
    }
}
