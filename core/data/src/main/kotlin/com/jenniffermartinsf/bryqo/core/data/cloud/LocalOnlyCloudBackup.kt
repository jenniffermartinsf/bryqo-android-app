package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import javax.inject.Inject

/**
 * Backup que não sai do aparelho. Fica no lugar do Firestore até a Fase 5 do planejamento;
 * trocar um pelo outro é mudar um `@Binds` no [com.jenniffermartinsf.bryqo.core.data.di.DataModule].
 */
class LocalOnlyCloudBackup @Inject constructor() : CloudBackup {
    override suspend fun load(): CloudLoadResult = CloudLoadResult.Unavailable

    override suspend fun save(state: UserState) = Unit

    override suspend fun saveLessonProgress(lessonId: String, mistakes: Int) = Unit
}
