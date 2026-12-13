package com.jenniffermartinsf.bryqo.domain.profile

import kotlinx.coroutines.flow.Flow

/** A foto de perfil fica só neste aparelho, num arquivo do app. */
interface ProfilePhotoRepository {
    /** A foto atual; `null` enquanto a pessoa usa o Brix. */
    val photo: Flow<ProfilePhoto?>

    /** Reduz e guarda a imagem escolhida em [uri]. Devolve `false` se ela não puder ser lida. */
    suspend fun save(uri: String): Boolean

    suspend fun remove()
}

/** [version] muda a cada troca, para a tela não mostrar a foto antiga guardada em cache. */
data class ProfilePhoto(val path: String, val version: Long)
