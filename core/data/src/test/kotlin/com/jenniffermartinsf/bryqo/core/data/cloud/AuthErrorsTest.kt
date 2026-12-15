package com.jenniffermartinsf.bryqo.core.data.cloud

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import org.junit.Assert.assertEquals
import org.junit.Test

class AuthErrorsTest {
    @Test
    fun weakPasswordWinsOverInvalidCredentials() {
        val error = FirebaseAuthWeakPasswordException("ERROR_WEAK_PASSWORD", "fraca", "curta")
        assertEquals(AuthError.WEAK_PASSWORD, error.toAuthError())
    }

    @Test
    fun wrongPasswordAndUnknownUserLookTheSame() {
        // Não revelar se o e-mail tem conta: os dois casos viram a mesma mensagem.
        val wrongPassword = FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIAL", "senha")
        val noUser = FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "sem conta")
        assertEquals(AuthError.INVALID_CREDENTIALS, wrongPassword.toAuthError())
        assertEquals(AuthError.INVALID_CREDENTIALS, noUser.toAuthError())
    }

    @Test
    fun emailAlreadyInUse() {
        val error = FirebaseAuthUserCollisionException("ERROR_EMAIL_ALREADY_IN_USE", "em uso")
        assertEquals(AuthError.EMAIL_IN_USE, error.toAuthError())
    }

    @Test
    fun providerTurnedOffInTheConsoleIsUnavailable() {
        val error = FirebaseAuthException("ERROR_OPERATION_NOT_ALLOWED", "desligado")
        assertEquals(AuthError.UNAVAILABLE, error.toAuthError())
    }

    @Test
    fun networkAndGoogleWindow() {
        assertEquals(AuthError.NETWORK, FirebaseNetworkException("offline").toAuthError())
        assertEquals(AuthError.TOO_MANY_REQUESTS, FirebaseTooManyRequestsException("espere").toAuthError())
        assertEquals(AuthError.CANCELLED, GetCredentialCancellationException().toAuthError())
        assertEquals(AuthError.UNAVAILABLE, NoCredentialException().toAuthError())
        assertEquals(AuthError.UNKNOWN, IllegalStateException().toAuthError())
    }
}
