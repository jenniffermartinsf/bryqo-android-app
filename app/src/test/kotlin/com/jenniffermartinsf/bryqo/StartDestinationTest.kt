package com.jenniffermartinsf.bryqo

import org.junit.Assert.assertEquals
import org.junit.Test

class StartDestinationTest {
    private fun start(
        adult: Boolean = true,
        onboarding: Boolean = true,
        subscribed: Boolean = true,
        signedIn: Boolean = true,
        hadAccount: Boolean = true,
    ) = MainUiState.Ready(adult, onboarding, subscribed, signedIn, hadAccount).startDestination

    @Test
    fun `nothing opens before the age is known, not even for whoever has everything else`() {
        assertEquals(StartDestination.AGE, start(adult = false))
        assertEquals(StartDestination.AGE, start(adult = false, onboarding = false, subscribed = false))
    }

    @Test
    fun `a first launch starts with the onboarding, with or without an account`() {
        assertEquals(StartDestination.ONBOARDING, start(onboarding = false, subscribed = false, signedIn = false))
        // Entrou pelo "Já tenho conta" e fechou o app antes de terminar: o onboarding continua.
        assertEquals(StartDestination.ONBOARDING, start(onboarding = false))
    }

    @Test
    fun `without a subscription the app opens on the paywall, even with an account`() {
        assertEquals(StartDestination.PAYWALL, start(subscribed = false, signedIn = false, hadAccount = false))
        assertEquals(StartDestination.PAYWALL, start(subscribed = false))
    }

    @Test
    fun `whoever paid and has no account yet goes on to create one`() {
        assertEquals(StartDestination.SIGN_UP, start(signedIn = false, hadAccount = false))
    }

    @Test
    fun `whoever signed out opens on the sign in`() {
        assertEquals(StartDestination.SIGN_IN, start(signedIn = false))
    }

    @Test
    fun `with onboarding, subscription and account the app opens on the trail`() {
        assertEquals(StartDestination.APP, start())
    }
}
