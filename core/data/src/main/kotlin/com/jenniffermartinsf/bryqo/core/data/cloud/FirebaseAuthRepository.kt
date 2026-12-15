package com.jenniffermartinsf.bryqo.core.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await

/** Conta no Firebase Auth, o mesmo projeto do app iOS: e-mail e senha ou conta Google. */
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    @param:ApplicationContext private val context: Context,
    private val foregroundActivity: ForegroundActivity,
    @param:GoogleWebClientId private val googleWebClientId: String,
) : AuthRepository {

    /** O Firebase não avisa quando um `reload()` muda a conta: este contador faz a releitura. */
    private val reloads = MutableStateFlow(0)

    private val authState = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(Unit) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override val account: Flow<Account?> = combine(authState, reloads) { _, _ -> auth.currentUser?.toAccount() }
        .distinctUntilChanged()

    override suspend fun signInWithEmail(email: String, password: String): AuthResult = attempt {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult = attempt {
        val user = checkNotNull(auth.createUserWithEmailAndPassword(email, password).await().user)
        // A conta já existe neste ponto: se o nome ou o e-mail de confirmação falharem, o
        // cadastro continua valendo e não deve aparecer como erro.
        runCatching { user.updateProfile(userProfileChangeRequest { displayName = name }).await() }
        runCatching { user.sendEmailVerification().await() }
    }

    override suspend fun signInWithGoogle(): AuthResult {
        val activity = foregroundActivity.activity ?: return AuthResult.Failure(AuthError.UNAVAILABLE)
        return attempt { auth.signInWithCredential(googleCredential(activity)).await() }
    }

    /** Abre a escolha de conta do Google e devolve a credencial da conta escolhida. */
    private suspend fun googleCredential(activity: Activity): AuthCredential {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId = googleWebClientId).build())
            .build()
        val credential = CredentialManager.create(activity).getCredential(activity, request).credential
        check(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
        )
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        return GoogleAuthProvider.getCredential(idToken, null)
    }

    override suspend fun reauthenticate(password: String?): AuthResult {
        val user = auth.currentUser ?: return AuthResult.Failure(AuthError.UNKNOWN)
        if (password != null) {
            return attempt {
                user.reauthenticate(EmailAuthProvider.getCredential(user.email.orEmpty(), password)).await()
            }
        }
        val activity = foregroundActivity.activity ?: return AuthResult.Failure(AuthError.UNAVAILABLE)
        // Outra conta Google é recusada pelo Firebase: só a dona da conta confirma.
        return attempt { user.reauthenticate(googleCredential(activity)).await() }
    }

    override suspend fun deleteAccount(): AuthResult {
        val result = attempt { checkNotNull(auth.currentUser).delete().await() }
        if (result is AuthResult.Success) forgetGoogleChoice()
        return result
    }

    override suspend fun sendPasswordReset(email: String): AuthResult = attempt {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun sendEmailVerification(): AuthResult = attempt {
        checkNotNull(auth.currentUser).sendEmailVerification().await()
    }

    override suspend fun refreshAccount() {
        val user = auth.currentUser ?: return
        // Sem internet a conta fica como estava; na próxima volta ao app tenta de novo.
        try {
            user.reload().await()
            reloads.update { it + 1 }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    override suspend fun signOut() {
        auth.signOut()
        forgetGoogleChoice()
    }

    private suspend fun forgetGoogleChoice() {
        // Sem isto, o próximo "Continuar com Google" entraria direto na mesma conta, sem perguntar.
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // A conta já saiu do Firebase; esquecer a escolha do Google é só um cuidado a mais.
        }
    }

    private suspend fun attempt(call: suspend () -> Unit): AuthResult = try {
        call()
        AuthResult.Success
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AuthResult.Failure(e.toAuthError())
    }
}

/** Sem e-mail (uma conta anônima, por exemplo) o progresso conta como só deste aparelho. */
private fun FirebaseUser.toAccount(): Account? = email?.let {
    Account(
        uid = uid,
        email = it,
        isEmailVerified = isEmailVerified,
        hasPassword = providerData.any { provider -> provider.providerId == EmailAuthProvider.PROVIDER_ID },
    )
}
