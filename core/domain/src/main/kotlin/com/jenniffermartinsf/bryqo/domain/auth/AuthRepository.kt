package com.jenniffermartinsf.bryqo.domain.auth

import kotlinx.coroutines.flow.Flow

/**
 * Conta na nuvem (Firebase Auth). O app funciona sem conta: entrar serve para guardar o vale, o
 * XP e a sequência entre aparelhos. A implementação com Firebase entra na Fase 5 do planejamento.
 */
interface AuthRepository {
    /** A conta conectada; `null` enquanto o progresso fica só neste aparelho. */
    val account: Flow<Account?>

    suspend fun signInWithEmail(email: String, password: String): AuthResult

    suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult

    suspend fun signInWithGoogle(): AuthResult

    suspend fun sendPasswordReset(email: String): AuthResult
}

data class Account(val email: String, val isEmailVerified: Boolean)

sealed interface AuthResult {
    data object Success : AuthResult

    data class Failure(val error: AuthError) : AuthResult
}

enum class AuthError {
    /** E-mail ou senha não conferem. */
    INVALID_CREDENTIALS,

    /** Já existe uma conta com esse e-mail. */
    EMAIL_IN_USE,

    /** A nuvem recusou a senha, mesmo passando pela regra local. */
    WEAK_PASSWORD,

    /** Sem internet ou servidor fora do ar: dá para tentar de novo. */
    NETWORK,

    /** O login na nuvem ainda não foi configurado neste build. */
    UNAVAILABLE,

    /** A pessoa fechou a janela do Google: não é um erro para mostrar. */
    CANCELLED,

    UNKNOWN,
}
