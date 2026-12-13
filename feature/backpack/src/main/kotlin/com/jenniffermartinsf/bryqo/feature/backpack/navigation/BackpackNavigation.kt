package com.jenniffermartinsf.bryqo.feature.backpack.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.jenniffermartinsf.bryqo.feature.backpack.BackpackScreen
import com.jenniffermartinsf.bryqo.feature.backpack.NotesScreen
import kotlinx.serialization.Serializable

/** A aba Mochila é um grafo: as notas empilham dentro dela e a aba continua marcada. */
@Serializable
data object BackpackGraph

@Serializable
data object BackpackRoute

@Serializable
data class BackpackNotesRoute(val unitId: String)

fun NavController.navigateToBackpack(navOptions: NavOptions? = null) = navigate(BackpackGraph, navOptions)

fun NavController.navigateToBackpackNotes(unitId: String, navOptions: NavOptions? = null) =
    navigate(BackpackNotesRoute(unitId), navOptions)

/** A revisão e a lição são de outras features: quem liga os destinos é o `app`. */
fun NavGraphBuilder.backpackScreen(
    onReviewClick: () -> Unit,
    onLessonReviewClick: (String) -> Unit,
    onNotesClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    navigation<BackpackGraph>(startDestination = BackpackRoute) {
        composable<BackpackRoute> {
            BackpackScreen(
                onReviewClick = onReviewClick,
                onLessonReviewClick = onLessonReviewClick,
                onNotesClick = onNotesClick,
            )
        }
        composable<BackpackNotesRoute> { NotesScreen(onBack = onBack) }
    }
}
