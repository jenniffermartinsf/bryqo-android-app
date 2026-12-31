package com.jenniffermartinsf.bryqo.feature.paywall.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.jenniffermartinsf.bryqo.feature.paywall.PaywallScreen
import kotlinx.serialization.Serializable

@Serializable
data object PaywallRoute

/** Quem percebe a assinatura ativa e segue adiante é o app: a tela só vende. */
fun NavGraphBuilder.paywallScreen(onAccountClick: () -> Unit) {
    composable<PaywallRoute> { PaywallScreen(onAccountClick = onAccountClick) }
}
