package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import com.jenniffermartinsf.bryqo.core.testing.FakeAuthRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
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

    @Test
    fun `login checks the fields before calling the cloud`() {
        val viewModel = LoginViewModel(auth)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals(FieldError.INVALID_EMAIL, state.emailError)
        assertEquals(FieldError.REQUIRED, state.passwordError)
        assertTrue(auth.calls.isEmpty())
    }

    @Test
    fun `login sends the trimmed email and finishes on success`() {
        val viewModel = LoginViewModel(auth)
        viewModel.email.setTextAndPlaceCursorAtEnd("  jenni@bryqo.app ")
        viewModel.password.setTextAndPlaceCursorAtEnd("123")
        viewModel.onSubmit()

        assertEquals(listOf("signIn:jenni@bryqo.app"), auth.calls)
        assertTrue(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun `a cloud error becomes a message and keeps the person on the screen`() {
        auth.result = AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        val viewModel = LoginViewModel(auth)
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
        val viewModel = LoginViewModel(auth)
        viewModel.onGoogleClick()

        assertEquals(listOf("google"), auth.calls)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun `forgot password asks for the email first, then confirms the link`() {
        val viewModel = LoginViewModel(auth)
        viewModel.onForgotPassword()
        assertEquals(FieldError.REQUIRED, viewModel.uiState.value.emailError)

        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.onForgotPassword()
        assertEquals(listOf("reset:jenni@bryqo.app"), auth.calls)
        assertEquals(AuthMessage.RESET_SENT, viewModel.uiState.value.message)
        assertFalse(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun `sign up requires a name and an eight character password`() {
        val viewModel = SignUpViewModel(auth)
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.password.setTextAndPlaceCursorAtEnd("1234567")
        viewModel.onSubmit()

        val state = viewModel.uiState.value
        assertEquals(FieldError.REQUIRED, state.nameError)
        assertNull(state.emailError)
        assertEquals(FieldError.SHORT_PASSWORD, state.passwordError)
        assertTrue(auth.calls.isEmpty())
    }

    @Test
    fun `sign up sends the cleaned name`() {
        val viewModel = SignUpViewModel(auth)
        viewModel.name.setTextAndPlaceCursorAtEnd("  Jenni ")
        viewModel.email.setTextAndPlaceCursorAtEnd("jenni@bryqo.app")
        viewModel.password.setTextAndPlaceCursorAtEnd("12345678")
        viewModel.onSubmit()

        assertEquals(listOf("signUp:Jenni:jenni@bryqo.app"), auth.calls)
        assertTrue(viewModel.uiState.value.isAuthenticated)
    }

    @Test
    fun `without the cloud configured, the screen explains progress stays on the device`() {
        auth.result = AuthResult.Failure(AuthError.UNAVAILABLE)
        val viewModel = SignUpViewModel(auth)
        viewModel.onGoogleClick()

        assertEquals(AuthMessage.UNAVAILABLE, viewModel.uiState.value.message)
    }
}
