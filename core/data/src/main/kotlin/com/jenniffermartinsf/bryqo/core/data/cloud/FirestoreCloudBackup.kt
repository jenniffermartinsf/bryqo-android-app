package com.jenniffermartinsf.bryqo.core.data.cloud

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Backup no Firestore, no documento `users/{uid}` que o app iOS também usa.
 *
 * As gravações não esperam o servidor: sem internet, o Firestore guarda a fila e envia quando a
 * conexão volta. Esperar a confirmação travaria a lição até lá.
 */
@Singleton
class FirestoreCloudBackup @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val clock: Clock,
) : CloudBackup {
    /** A conta que já foi sincronizada nesta sessão do app: só ela recebe gravações. */
    @Volatile
    private var reconciledUid: String? = null

    override suspend fun load(): CloudLoadResult {
        val uid = auth.currentUser?.uid ?: return CloudLoadResult.Unavailable
        val snapshot = try {
            // Só a resposta do servidor vale: juntar com uma cópia antiga mandaria dado velho de volta.
            document(uid).get(Source.SERVER).await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Sem internet, tempo esgotado, permissão: não dá para saber o que há lá.
            return CloudLoadResult.Unavailable
        }
        val data = snapshot.data
        return when {
            snapshot.exists() && data != null ->
                CloudLoadResult.Found(UserDocument.decode(data.mapValues { (_, v) -> v.fromFirestore() }, clock.zone))
            else -> CloudLoadResult.NotFound
        }
    }

    override suspend fun saveReconciled(state: UserState) {
        val uid = auth.currentUser?.uid ?: return
        reconciledUid = uid
        write(uid, state)
    }

    override suspend fun save(state: UserState) {
        val uid = auth.currentUser?.uid ?: return
        if (uid == reconciledUid) write(uid, state)
    }

    override suspend fun saveLessonProgress(lessonId: String, mistakes: Int) {
        val uid = auth.currentUser?.uid ?: return
        if (uid != reconciledUid) return
        document(uid).collection("lessonProgress").document(lessonId)
            .set(mapOf("completedAt" to Timestamp.now(), "mistakes" to mistakes.coerceIn(0, 1000)))
    }

    private fun write(uid: String, state: UserState) {
        val fields = UserDocument.encode(state, clock.zone, clock.instant()).mapValues { (_, v) -> v.toFirestore() }
        document(uid).set(fields, SetOptions.merge())
    }

    private fun document(uid: String): DocumentReference = firestore.collection("users").document(uid)
}

private fun Any.toFirestore(): Any = if (this is Instant) Timestamp(epochSecond, nano) else this

private fun Any?.fromFirestore(): Any? =
    if (this is Timestamp) Instant.ofEpochSecond(seconds, nanoseconds.toLong()) else this
