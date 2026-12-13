package com.jenniffermartinsf.bryqo.feature.auth.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.auth.LoginScreen
import com.jenniffermartinsf.bryqo.feature.auth.SignUpScreen
import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute

@Serializable
data object SignUpRoute

fun NavGraphBuilder.loginScreen(onBack: () -> Unit, onSignUpClick: () -> Unit, onAuthenticated: () -> Unit) {
    composable<LoginRoute> {
        LoginScreen(onBack = onBack, onSignUpClick = onSignUpClick, onAuthenticated = onAuthenticated)
    }
}

fun NavGraphBuilder.signUpScreen(onBack: () -> Unit, onSignInClick: () -> Unit, onAuthenticated: () -> Unit) {
    composable<SignUpRoute> {
        SignUpScreen(onBack = onBack, onSignInClick = onSignInClick, onAuthenticated = onAuthenticated)
    }
}
