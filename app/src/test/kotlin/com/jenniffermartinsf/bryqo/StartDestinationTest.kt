package com.jenniffermartinsf.bryqo

import org.junit.Assert.assertEquals
import org.junit.Test

class StartDestinationTest {
    private fun start(
        adult: Boolean = true,
        onboarding: Boolean = true,
        subscribed: Boolean = true,
        signedIn: Boolean = true,
    ) = MainUiState.Ready(adult, onboarding, subscribed, signedIn).startDestination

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
    fun `the account comes before the price`() {
        assertEquals(StartDestination.ACCOUNT, start(subscribed = false, signedIn = false))
    }

    @Test
    fun `whoever paid without an account, or signed out, goes on to the entry`() {
        assertEquals(StartDestination.ACCOUNT, start(signedIn = false))
    }

    @Test
    fun `with an account and no subscription the app opens on the paywall`() {
        assertEquals(StartDestination.PAYWALL, start(subscribed = false))
    }

    @Test
    fun `with onboarding, subscription and account the app opens on the trail`() {
        assertEquals(StartDestination.APP, start())
    }
}
