package com.jenniffermartinsf.bryqo.domain.auth

import kotlinx.coroutines.flow.Flow

/**
 * Conta na nuvem (Firebase Auth). Usar o app exige uma conta: é ela que guarda o vale, o XP e a
 * sequência entre aparelhos.
 */
interface AuthRepository {
    /** A conta conectada; `null` enquanto o progresso fica só neste aparelho. */
    val account: Flow<Account?>

    suspend fun signInWithEmail(email: String, password: String): AuthResult

    suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult

    suspend fun signInWithGoogle(): AuthResult

    suspend fun sendPasswordReset(email: String): AuthResult

    /** Manda de novo o link de confirmação para o e-mail da conta. */
    suspend fun sendEmailVerification(): AuthResult

    /**
     * Pergunta à nuvem se algo mudou na conta, como o e-mail confirmado em outro app. A conta
     * guardada no aparelho não sabe disso sozinha.
     */
    suspend fun refreshAccount()

    /** Desconecta a conta. O progresso continua no aparelho; o app volta para o login. */
    suspend fun signOut()

    /**
     * Confirma quem está no aparelho antes de uma ação sem volta: pela [password] ou, com `null`,
     * escolhendo de novo a conta Google.
     */
    suspend fun reauthenticate(password: String?): AuthResult

    /** Apaga o login da nuvem e desconecta. Pede um [reauthenticate] logo antes. */
    suspend fun deleteAccount(): AuthResult
}

/**
 * [uid] identifica a conta na nuvem: é o nome do documento `users/{uid}`. Sem senha
 * ([hasPassword]), a conta entra só pelo Google.
 */
data class Account(val uid: String, val email: String, val isEmailVerified: Boolean, val hasPassword: Boolean = true)

enum class SignInMethod { GOOGLE, EMAIL }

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

    /** Tentativas demais em pouco tempo: a nuvem pede para esperar. */
    TOO_MANY_REQUESTS,

    /** O login na nuvem ainda não foi configurado neste build. */
    UNAVAILABLE,

    /** A pessoa fechou a janela do Google: não é um erro para mostrar. */
    CANCELLED,

    UNKNOWN,
}
