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

/** Provedor de login desligado no console do Firebase. */
private const val OPERATION_NOT_ALLOWED = "ERROR_OPERATION_NOT_ALLOWED"

/**
 * Traduz as exceções do Firebase e do Credential Manager para os erros que as telas sabem explicar.
 * A ordem importa: senha fraca é um tipo de credencial inválida, e precisa ser testada antes.
 */
internal fun Throwable.toAuthError(): AuthError = when (this) {
    is GetCredentialCancellationException -> AuthError.CANCELLED
    // Nenhuma conta Google no aparelho: o login com Google não tem como seguir aqui.
    is NoCredentialException -> AuthError.UNAVAILABLE
    is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AuthError.EMAIL_IN_USE
    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS
    is FirebaseAuthException ->
        if (errorCode == OPERATION_NOT_ALLOWED) AuthError.UNAVAILABLE else AuthError.UNKNOWN
    is FirebaseNetworkException -> AuthError.NETWORK
    is FirebaseTooManyRequestsException -> AuthError.TOO_MANY_REQUESTS
    else -> AuthError.UNKNOWN
}
