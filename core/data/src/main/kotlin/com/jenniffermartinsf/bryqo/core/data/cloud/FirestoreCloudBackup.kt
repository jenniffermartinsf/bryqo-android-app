package com.jenniffermartinsf.bryqo.core.data.cloud

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import com.jenniffermartinsf.bryqo.domain.repository.LessonRecord
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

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
                data.mapValues { (_, v) -> v.fromFirestore() }.let {
                    CloudLoadResult.Found(
                        UserDocument.decode(it, clock.zone),
                        UserDocument.decodeReviews(it),
                        UserDocument.decodeMastery(it),
                        UserDocument.decodeSolvedChallenges(it),
                        UserDocument.decodePhoto(it),
                    )
                }
            else -> CloudLoadResult.NotFound
        }
    }

    override suspend fun saveReconciled(
        state: UserState,
        reviews: List<ReviewState>,
        mastery: Map<String, MasteryLevel>,
        solvedChallengeIds: Set<String>,
    ) {
        val uid = auth.currentUser?.uid ?: return
        reconciledUid = uid
        write(uid, encode(state) + UserDocument.encodeReviews(reviews))
        saveMastery(mastery)
        saveSolvedChallenges(solvedChallengeIds)
    }

    override suspend fun save(state: UserState) {
        val uid = auth.currentUser?.uid ?: return
        if (uid == reconciledUid) write(uid, encode(state))
    }

    override suspend fun saveReviews(reviews: List<ReviewState>) {
        val uid = auth.currentUser?.uid ?: return
        if (uid == reconciledUid && reviews.isNotEmpty()) write(uid, UserDocument.encodeReviews(reviews))
    }

    override suspend fun deleteReviews() {
        val uid = auth.currentUser?.uid ?: return
        if (uid == reconciledUid) write(uid, mapOf("reviews" to FieldValue.delete()))
    }

    /** Numa gravação só dela: se as regras publicadas ainda não aceitarem o campo, o resto do backup segue. */
    override suspend fun saveMastery(mastery: Map<String, MasteryLevel>) {
        val uid = auth.currentUser?.uid ?: return
        if (uid == reconciledUid && mastery.isNotEmpty()) write(uid, UserDocument.encodeMastery(mastery))
    }

    /** Separada pelo mesmo motivo de [saveMastery]. */
    override suspend fun saveSolvedChallenges(ids: Set<String>) {
        val uid = auth.currentUser?.uid ?: return
        if (uid == reconciledUid && ids.isNotEmpty()) write(uid, UserDocument.encodeSolvedChallenges(ids))
    }

    override suspend fun savePhoto(image: ByteArray?, uid: String): Boolean {
        if (uid != auth.currentUser?.uid || uid != reconciledUid) return false
        val value = image?.toFirestore() ?: FieldValue.delete()
        return try {
            // Sem internet o envio fica na fila do Firestore; sem a confirmação, a próxima abertura repete.
            withTimeoutOrNull(PHOTO_TIMEOUT_MILLIS) {
                document(uid).set(mapOf(UserDocument.PHOTO to value), SetOptions.merge()).await()
                true
            } ?: false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun saveLessonProgress(lessonId: String, mistakes: Int) {
        val uid = auth.currentUser?.uid ?: return
        if (uid != reconciledUid) return
        document(uid).collection(LESSON_PROGRESS).document(lessonId)
            .set(mapOf("completedAt" to Timestamp.now(), "mistakes" to mistakes.coerceIn(0, 1000)))
    }

    override suspend fun loadLessonRecords(): List<LessonRecord>? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            withTimeoutOrNull(DELETE_TIMEOUT_MILLIS) {
                document(uid).collection(LESSON_PROGRESS).get(Source.SERVER).await().documents.map {
                    LessonRecord(
                        lessonId = it.id,
                        completedAt = it.getTimestamp("completedAt")?.toInstant(),
                        mistakes = it.getLong("mistakes")?.toInt() ?: 0,
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun deleteAll(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        // Nenhum espelho grava no meio; se falhar, a próxima sincronização refaz o backup.
        reconciledUid = null
        return try {
            // Sem internet o Firestore esperaria para sempre: depois deste tempo, conta como falha.
            withTimeoutOrNull(DELETE_TIMEOUT_MILLIS) {
                val document = document(uid)
                // Apagar o documento não apaga as subcoleções dele.
                val lessons = document.collection(LESSON_PROGRESS).get(Source.SERVER).await().documents
                lessons.chunked(MAX_BATCH_WRITES).forEach { chunk ->
                    firestore.runBatch { batch -> chunk.forEach { batch.delete(it.reference) } }.await()
                }
                document.delete().await()
                true
            } ?: false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    private fun encode(state: UserState) = UserDocument.encode(state, clock.zone, clock.instant())

    private fun write(uid: String, fields: Map<String, Any>) {
        document(uid).set(fields.mapValues { (_, v) -> v.toFirestore() }, SetOptions.merge())
    }

    private fun document(uid: String): DocumentReference = firestore.collection("users").document(uid)

    private companion object {
        const val LESSON_PROGRESS = "lessonProgress"
        const val MAX_BATCH_WRITES = 500
        const val DELETE_TIMEOUT_MILLIS = 30_000L
        const val PHOTO_TIMEOUT_MILLIS = 15_000L
    }
}

private fun Any.toFirestore(): Any = when (this) {
    is Instant -> Timestamp(epochSecond, nano)
    is ByteArray -> Blob.fromBytes(this)
    is Map<*, *> -> mapValues { (_, v) -> v?.toFirestore() }
    else -> this
}

private fun Any?.fromFirestore(): Any? = when (this) {
    is Timestamp -> Instant.ofEpochSecond(seconds, nanoseconds.toLong())
    is Blob -> toBytes()
    is Map<*, *> -> mapValues { (_, v) -> v.fromFirestore() }
    else -> this
}
