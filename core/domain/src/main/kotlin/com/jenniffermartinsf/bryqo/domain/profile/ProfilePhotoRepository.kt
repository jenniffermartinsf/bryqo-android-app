package com.jenniffermartinsf.bryqo.domain.profile

import kotlinx.coroutines.flow.Flow

/** A foto de perfil: um arquivo neste aparelho, com uma cópia na conta para voltar em outro. */
interface ProfilePhotoRepository {
    /** A foto atual; `null` enquanto a pessoa usa o Brix. */
    val photo: Flow<ProfilePhoto?>

    /** Reduz e guarda a imagem escolhida em [uri]. Devolve `false` se ela não puder ser lida. */
    suspend fun save(uri: String): Boolean

    /** A pessoa voltou para o Brix: a foto sai daqui e, no próximo envio, da conta. */
    suspend fun remove()

    /** Apaga a foto só deste aparelho, sem mudar a da conta. */
    suspend fun erase()

    /** A foto como está agora, para comparar com a da conta. */
    suspend fun copy(): ProfilePhotoCopy

    /**
     * Passa a usar a foto que está na conta [uid], ou o Brix se [image] for `null`. Não faz nada se
     * a foto mudou depois da [revision] ou se a imagem não abre: a que está aqui continua.
     */
    suspend fun adopt(image: ByteArray?, uid: String, revision: Int)

    /** A conta [uid] tem a mesma foto daqui, a não ser que ela tenha mudado depois da [revision]. */
    suspend fun markSynced(uid: String, revision: Int)
}

/** [version] muda a cada troca, para a tela não mostrar a foto antiga guardada em cache. */
data class ProfilePhoto(val path: String, val version: Long)

/** [revision] muda a cada troca feita neste aparelho. */
class ProfilePhotoCopy(val image: ByteArray?, val sync: PhotoSync, val revision: Int)

sealed interface PhotoSync {
    /** Nunca foi comparada com a de uma conta. */
    data object Unknown : PhotoSync

    /** A pessoa mudou a foto aqui e a conta ainda não sabe. */
    data object ChangedHere : PhotoSync

    data class InAccount(val uid: String) : PhotoSync
}
