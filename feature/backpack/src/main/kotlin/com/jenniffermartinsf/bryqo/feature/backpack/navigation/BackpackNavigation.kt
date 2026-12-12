package com.jenniffermartinsf.bryqo.feature.backpack.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.backpack.BackpackScreen
import kotlinx.serialization.Serializable

@Serializable
data object BackpackRoute

fun NavController.navigateToBackpack(navOptions: NavOptions? = null) = navigate(BackpackRoute, navOptions)

fun NavGraphBuilder.backpackScreen() {
    composable<BackpackRoute> { BackpackScreen() }
}
