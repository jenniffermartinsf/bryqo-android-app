package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.content.ChallengeMapping
import com.jenniffermartinsf.bryqo.core.data.content.ChallengesDto
import com.jenniffermartinsf.bryqo.core.data.content.ContentFile
import com.jenniffermartinsf.bryqo.core.data.content.ContentLocalDataSource
import com.jenniffermartinsf.bryqo.core.data.content.ContentRemoteDataSource
import com.jenniffermartinsf.bryqo.core.data.content.VersionedContent
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.repository.ChallengeRepository
import com.jenniffermartinsf.bryqo.domain.repository.ContentRefreshResult
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** Os desafios do `challenges.json`, com as regras de atualização do [VersionedContent]. */
@Singleton
class OfflineFirstChallengeRepository @Inject constructor(
    local: ContentLocalDataSource,
    remote: ContentRemoteDataSource,
    json: Json,
    @Dispatcher(BryqoDispatchers.IO) ioDispatcher: CoroutineDispatcher,
) : ChallengeRepository {
    private val file = VersionedContent(ContentFile.CHALLENGES, local, remote, ioDispatcher) { text ->
        ChallengeMapping.map(json.decodeFromString<ChallengesDto>(text))
    }

    override val challenges: Flow<List<Challenge>> = file.content.map { it.challenges }

    override suspend fun refresh(): ContentRefreshResult = file.refresh()
}
