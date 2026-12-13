package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Conta que ainda não existe: toda tentativa responde [AuthError.UNAVAILABLE], e a tela explica
 * que o progresso segue salvo no aparelho. Fica no lugar do Firebase Auth até a Fase 5; trocar
 * um pelo outro é mudar um `@Binds` no [com.jenniffermartinsf.bryqo.core.data.di.DataModule].
 */
class LocalOnlyAuthRepository @Inject constructor() : AuthRepository {
    private val unavailable = AuthResult.Failure(AuthError.UNAVAILABLE)

    override val account: Flow<Account?> = flowOf(null)

    override suspend fun signInWithEmail(email: String, password: String): AuthResult = unavailable

    override suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult = unavailable

    override suspend fun signInWithGoogle(): AuthResult = unavailable

    override suspend fun sendPasswordReset(email: String): AuthResult = unavailable
}
