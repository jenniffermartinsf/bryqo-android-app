package com.jenniffermartinsf.bryqo

import org.junit.Assert.assertEquals
import org.junit.Test

class StartDestinationTest {
    private fun start(onboarding: Boolean, signedIn: Boolean) =
        MainUiState.Ready(hasCompletedOnboarding = onboarding, isSignedIn = signedIn).startDestination

    @Test
    fun `a first launch starts with the onboarding, with or without an account`() {
        assertEquals(StartDestination.ONBOARDING, start(onboarding = false, signedIn = false))
        // Entrou pelo "Já tenho conta" e fechou o app antes de terminar: o onboarding continua.
        assertEquals(StartDestination.ONBOARDING, start(onboarding = false, signedIn = true))
    }

    @Test
    fun `without an account the app opens on the sign in`() {
        assertEquals(StartDestination.SIGN_IN, start(onboarding = true, signedIn = false))
    }

    @Test
    fun `with onboarding and account the app opens on the trail`() {
        assertEquals(StartDestination.APP, start(onboarding = true, signedIn = true))
    }
}
