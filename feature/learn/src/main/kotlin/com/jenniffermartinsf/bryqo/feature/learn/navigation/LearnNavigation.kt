package com.jenniffermartinsf.bryqo.feature.learn.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navOptions
import com.jenniffermartinsf.bryqo.feature.learn.LearnScreen
import com.jenniffermartinsf.bryqo.feature.learn.TrackMapScreen
import kotlinx.serialization.Serializable

/** A aba Aprender é um grafo: trilha, lição e revisão empilham dentro dela e sobrevivem à troca de aba. */
@Serializable
data object LearnGraph

@Serializable
data object LearnRoute

/** O rio com as trilhas, em tela cheia. */
@Serializable
data object TrackMapRoute

fun NavController.navigateToTrackMap() = navigate(TrackMapRoute, navOptions { launchSingleTop = true })

fun NavController.navigateToLearn(navOptions: NavOptions? = null) = navigate(LearnGraph, navOptions)

/**
 * [nestedDestinations] recebe as telas que a trilha abre (lição, treino, Oficina, revisão). Assim esta feature não
 * depende das outras: quem as liga é o `app`.
 */
fun NavGraphBuilder.learnSection(
    onLessonClick: (String) -> Unit,
    onReviewClick: () -> Unit,
    onTrainingClick: () -> Unit,
    onWorkshopClick: () -> Unit,
    onTracksClick: () -> Unit,
    onTracksClose: () -> Unit,
    nestedDestinations: NavGraphBuilder.() -> Unit,
) {
    navigation<LearnGraph>(startDestination = LearnRoute) {
        composable<LearnRoute> {
            LearnScreen(
                onLessonClick = onLessonClick,
                onReviewClick = onReviewClick,
                onTrainingClick = onTrainingClick,
                onWorkshopClick = onWorkshopClick,
                onTracksClick = onTracksClick,
            )
        }
        composable<TrackMapRoute> { TrackMapScreen(onClose = onTracksClose) }
        nestedDestinations()
    }
}
