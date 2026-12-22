package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.content.CatalogDto
import com.jenniffermartinsf.bryqo.core.data.content.CatalogMapping
import com.jenniffermartinsf.bryqo.core.data.content.ContentFile
import com.jenniffermartinsf.bryqo.core.data.content.ContentLocalDataSource
import com.jenniffermartinsf.bryqo.core.data.content.ContentRemoteDataSource
import com.jenniffermartinsf.bryqo.core.data.content.VersionedContent
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.repository.ContentRefreshResult
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** As lições do `catalog.json`, com as regras de atualização do [VersionedContent]. */
@Singleton
class OfflineFirstContentRepository @Inject constructor(
    local: ContentLocalDataSource,
    remote: ContentRemoteDataSource,
    json: Json,
    @Dispatcher(BryqoDispatchers.IO) ioDispatcher: CoroutineDispatcher,
) : ContentRepository {
    private val catalog = VersionedContent(ContentFile.CATALOG, local, remote, ioDispatcher) { text ->
        CatalogMapping.map(json.decodeFromString<CatalogDto>(text))
    }

    override val units: Flow<List<LearningUnit>> = catalog.content.map { it.units }

    override suspend fun refresh(): ContentRefreshResult = catalog.refresh()
}
