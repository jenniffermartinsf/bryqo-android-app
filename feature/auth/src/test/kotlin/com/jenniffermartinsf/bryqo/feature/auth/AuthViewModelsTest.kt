package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import com.jenniffermartinsf.bryqo.core.testing.FakeAuthRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.auth.SignInMethod
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.privacy.PrivacyPolicy
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelsTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val preferences = FakePreferencesRepository()
    private val progress = FakeProgressRepository(
        UserState(profile = OnboardingProfile("Jenni", "learning", "interviews", 10, Instant.EPOCH)),
    )

    private fun emailViewModel(isCreating: Boolean) =
        EmailViewModel(auth, preferences, progress, SavedStateHandle(mapOf("isCreating" to isCreating)))

    @Test
    fun `login checks the fields before calling the cloud`() {
        val viewModel = emailViewModel(isCreating = false)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals(FieldError.INVALID_EMAIL, state.emailError)
        assertEquals(FieldError.REQUIRED, state.passwordError)
        assertTrue(auth.calls.isEmpty())
    }

    @Test
    fun `login sends the trimmed email and finishes on success`() {
        val viewModel = emailViewModel(isCreating = false)
        viewModel.email.setTextAndPlaceCursorAtEnd("  jenni@bryqo.app ")
        viewModel.password.setTextAndPlaceCursorAtEnd("123")
        viewModel.onSubmit()

        assertEquals(listOf("signIn:jenni@bryqo.app"), auth.calls)
        assertTrue(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun `a cloud error becomes a message and keeps the person on the screen`() {
        auth.result = AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        val viewModel = emailViewModel(isCreating = false)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.password.setTextAndPlaceCursorAtEnd("12345678")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals(AuthMessage.INVALID_CREDENTIALS, state.message)
        assertFalse(state.isAuthenticated)
        assertFalse(state.isLoading)
    }

    @Test
    fun `closing the Google window shows nothing`() {
        auth.result = AuthResult.Failure(AuthError.CANCELLED)
        val viewModel = EntryViewModel(auth, preferences)
        viewModel.onGoogleClick()

        assertEquals(listOf("google"), auth.calls)
        assertNull(viewModel.uiState.value.message)
        assertNull(viewModel.history.value.lastUsed)
    }

    @Test
    fun `the way the person got in is remembered on the device`() {
        EntryViewModel(auth, preferences).onGoogleClick()
        assertEquals(
            SignInHistory(SignInMethod.GOOGLE, hasHadAccount = true),
            EntryViewModel(auth, preferences).history.value,
        )

        val viewModel = emailViewModel(isCreating = false)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.password.setTextAndPlaceCursorAtEnd("123")
        viewModel.onSubmit()
        assertEquals(SignInMethod.EMAIL, EntryViewModel(auth, preferences).history.value.lastUsed)
    }

    @Test
    fun `only the first account on the device takes the current policy as seen`() {
        EntryViewModel(auth, preferences).onGoogleClick()
        assertEquals(PrivacyPolicy.CURRENT_VERSION, preferences.seenPolicy.value)

        // Quem já usava o app e saiu da conta ainda precisa ver o aviso.
        preferences.seenPolicy.value = null
        EntryViewModel(auth, preferences).onGoogleClick()
        assertEquals(null, preferences.seenPolicy.value)
    }

    @Test
    fun `an account from before the app remembered still counts`() {
        preferences.syncedAccount.value = "uid"
        assertEquals(
            SignInHistory(lastUsed = null, hasHadAccount = true),
            EntryViewModel(auth, preferences).history.value,
        )
    }

    @Test
    fun `forgot password asks for the email first, then confirms the link`() {
        val viewModel = emailViewModel(isCreating = false)
        viewModel.onForgotPassword()
        assertEquals(FieldError.REQUIRED, viewModel.uiState.value.emailError)

        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.onForgotPassword()
        assertEquals(listOf("reset:jenni@bryqo.app"), auth.calls)
        assertEquals(AuthMessage.RESET_SENT, viewModel.uiState.value.message)
        assertFalse(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun `creating an account asks for an eight character password, and each try counts`() {
        val viewModel = emailViewModel(isCreating = true)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.password.setTextAndPlaceCursorAtEnd("1234567")
        repeat(2) { viewModel.onSubmit() }

        val state = viewModel.uiState.value
        assertNull(state.emailError)
        assertEquals(FieldError.SHORT_PASSWORD, state.passwordError)
        assertEquals(2, state.invalidTries)
        assertTrue(auth.calls.isEmpty())
    }

    @Test
    fun `a new account uses the name from the onboarding`() {
        val viewModel = emailViewModel(isCreating = true)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.password.setTextAndPlaceCursorAtEnd("12345678")
        viewModel.onSubmit()

        assertEquals(listOf("signUp:Jenni:jenni@bryqo.app"), auth.calls)
        assertTrue(viewModel.uiState.value.isAuthenticated)
        // A tela ainda mostra que deu certo: outro toque não cria outra conta.
        viewModel.onSubmit()
        assertEquals(1, auth.calls.size)
    }

    @Test
    fun `switching between creating and signing in clears the errors and keeps the email`() {
        val viewModel = emailViewModel(isCreating = true)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.onSubmit()
        viewModel.onModeSwitch()

        assertFalse(viewModel.isCreating.value)
        assertEquals(AuthFormState(), viewModel.uiState.value)
        assertEquals("jenni@bryqo.app", viewModel.email.text.toString())
    }

    @Test
    fun `without the cloud configured, the screen explains progress stays on the device`() {
        auth.result = AuthResult.Failure(AuthError.UNAVAILABLE)
        val viewModel = EntryViewModel(auth, preferences)
        viewModel.onGoogleClick()

        assertEquals(AuthMessage.UNAVAILABLE, viewModel.uiState.value.message)
    }
}
