package com.jenniffermartinsf.bryqo.feature.practice.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.jenniffermartinsf.bryqo.feature.practice.PracticeScreen
import com.jenniffermartinsf.bryqo.feature.practice.challenge.ChallengeScreen
import com.jenniffermartinsf.bryqo.feature.practice.workshop.WorkshopScreen
import kotlinx.serialization.Serializable

/** O Treino do dia. */
@Serializable
data object TrainingRoute

/** A revisão de um conceito, com perguntas sobre a lição. */
@Serializable
data class ConceptReviewRoute(val lessonId: String)

/** A Oficina do Brix: todos os desafios de código. */
@Serializable
data object WorkshopRoute

@Serializable
data class ChallengeRoute(val challengeId: String)

fun NavController.navigateToTraining() = navigate(TrainingRoute) { launchSingleTop = true }

fun NavController.navigateToConceptReview(lessonId: String) = navigate(ConceptReviewRoute(lessonId)) {
    launchSingleTop = true
}

fun NavController.navigateToWorkshop() = navigate(WorkshopRoute) { launchSingleTop = true }

fun NavController.navigateToChallenge(challengeId: String) = navigate(ChallengeRoute(challengeId)) {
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
    onChallengeClick: (String) -> Unit,
) {
    composable<TrainingRoute> { PracticeScreen(onClose, onLessonReview, onReadLesson) }
    composable<ConceptReviewRoute> { PracticeScreen(onClose, onLessonReview, onReadLesson) }
    composable<WorkshopRoute> { WorkshopScreen(onBack = onClose, onChallengeClick = onChallengeClick) }
    composable<ChallengeRoute> { entry ->
        ChallengeScreen(entry.toRoute<ChallengeRoute>().challengeId, onClose, onFinished = { onClose() })
    }
}
