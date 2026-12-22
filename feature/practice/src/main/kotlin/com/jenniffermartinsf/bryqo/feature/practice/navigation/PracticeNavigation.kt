package com.jenniffermartinsf.bryqo.feature.practice.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.practice.PracticeScreen
import kotlinx.serialization.Serializable

/** O Treino do dia. */
@Serializable
data object TrainingRoute

/** A revisão de um conceito, com perguntas sobre a lição. */
@Serializable
data class ConceptReviewRoute(val lessonId: String)

fun NavController.navigateToTraining() = navigate(TrainingRoute) { launchSingleTop = true }

fun NavController.navigateToConceptReview(lessonId: String) = navigate(ConceptReviewRoute(lessonId)) {
    launchSingleTop = true
}

/**
 * [onLessonReview] recebe a revisão de uma lição que ainda não tem perguntas: ela segue pela lição
 * inteira. [onReadLesson] reabre a lição só para leitura.
 */
fun NavGraphBuilder.practiceScreens(
    onClose: () -> Unit,
    onLessonReview: (String) -> Unit,
    onReadLesson: (String) -> Unit,
) {
    composable<TrainingRoute> { PracticeScreen(onClose, onLessonReview, onReadLesson) }
    composable<ConceptReviewRoute> { PracticeScreen(onClose, onLessonReview, onReadLesson) }
}
