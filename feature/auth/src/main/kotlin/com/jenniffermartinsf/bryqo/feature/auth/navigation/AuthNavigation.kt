package com.jenniffermartinsf.bryqo.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.auth.EmailScreen
import com.jenniffermartinsf.bryqo.feature.auth.EntryScreen
import kotlinx.serialization.Serializable

@Serializable
data object EntryRoute

@Serializable
data class EmailRoute(val isCreating: Boolean)

/** A entrada e a tela de e-mail. A entrada só tem "voltar" quando foi aberta por cima de outra tela. */
fun NavGraphBuilder.entryScreens(navController: NavController, onAuthenticated: () -> Unit) {
    composable<EntryRoute> {
        val canGoBack = navController.previousBackStackEntry != null
        EntryScreen(
            onBack = if (canGoBack) ({ navController.popBackStack() }) else null,
            onEmailClick = { signIn -> navController.navigate(EmailRoute(isCreating = !signIn)) },
            onAuthenticated = onAuthenticated,
        )
    }
    composable<EmailRoute> {
        EmailScreen(onBack = { navController.popBackStack() }, onAuthenticated = onAuthenticated)
    }
}
