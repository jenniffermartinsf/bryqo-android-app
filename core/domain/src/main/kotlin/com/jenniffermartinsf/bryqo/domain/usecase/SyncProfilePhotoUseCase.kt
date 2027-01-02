package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.domain.privacy.PrivacyPolicy
import com.jenniffermartinsf.bryqo.domain.profile.PhotoSync
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/**
 * Junta a foto do aparelho com a da conta. O que a pessoa mudou aqui vence e é reenviado até o
 * servidor aceitar; sem mudança pendente vale a da conta, também quando ela foi removida em outro celular.
 */
class SyncProfilePhotoUseCase @Inject constructor(
    private val photoRepository: ProfilePhotoRepository,
    private val preferencesRepository: PreferencesRepository,
    private val cloudBackup: CloudBackup,
) {
    /**
     * Compara com a foto baixada da conta [uid]. [revision] é a de antes do download: uma foto
     * escolhida no meio dele não é trocada pela antiga.
     */
    suspend fun reconcile(remote: ByteArray?, uid: String, revision: Int) {
        val local = photoRepository.copy()
        if (local.sync == PhotoSync.ChangedHere || local.revision != revision) return
        // Uma foto de antes de a conta guardar fotos: o envio que vem em seguida cuida dela.
        val neverSent = remote == null && local.image != null && local.sync == PhotoSync.Unknown
        if (!neverSent) photoRepository.adopt(remote, uid, revision)
    }

    /**
     * Envia a foto, ou a falta dela, se a conta [uid] ainda não a tem. Antes, a foto ficava só no
     * aparelho: nada sai daqui enquanto a pessoa não vir o aviso da política que mudou isso.
     */
    suspend fun upload(uid: String) {
        if (preferencesRepository.seenPolicyVersion.first() != PrivacyPolicy.CURRENT_VERSION) return
        val local = photoRepository.copy()
        val isPending = local.sync == PhotoSync.ChangedHere ||
            (local.sync == PhotoSync.Unknown && local.image != null)
        if (isPending && cloudBackup.savePhoto(local.image, uid)) photoRepository.markSynced(uid, local.revision)
    }
}
