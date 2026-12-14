package com.jenniffermartinsf.bryqo.core.data.repository

import com.jenniffermartinsf.bryqo.core.data.content.CatalogDto
import com.jenniffermartinsf.bryqo.core.data.content.CatalogMapping
import com.jenniffermartinsf.bryqo.core.data.content.ContentLocalDataSource
import com.jenniffermartinsf.bryqo.core.data.content.ContentRemoteDataSource
import com.jenniffermartinsf.bryqo.core.data.content.MappedCatalog
import com.jenniffermartinsf.bryqo.core.data.content.RemoteCatalog
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.repository.ContentRefreshResult
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/**
 * Abre com o cache (ou o catálogo do APK) e atualiza pela rede quando pedirem. Um catálogo novo
 * só entra se for válido, não estiver vazio e não for de uma versão mais antiga.
 */
@Singleton
class OfflineFirstContentRepository @Inject constructor(
    private val local: ContentLocalDataSource,
    private val remote: ContentRemoteDataSource,
    private val json: Json,
    @param:Dispatcher(BryqoDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ContentRepository {
    private val current = MutableStateFlow<MappedCatalog?>(null)
    private val mutex = Mutex()

    override val units: Flow<List<LearningUnit>> = current
        .onStart { loadLocalIfNeeded() }
        .filterNotNull()
        .map { it.units }

    override suspend fun refresh(): ContentRefreshResult = withContext(ioDispatcher) {
        loadLocalIfNeeded()
        when (val result = remote.fetch(local.cachedEtag())) {
            RemoteCatalog.NotModified -> ContentRefreshResult.UNCHANGED
            is RemoteCatalog.Failed -> ContentRefreshResult.FAILED
            is RemoteCatalog.Updated -> {
                val mapped = decode(result.json) ?: return@withContext ContentRefreshResult.FAILED
                val existing = current.value
                if (mapped.units.isEmpty() || (existing != null && mapped.version < existing.version)) {
                    ContentRefreshResult.UNCHANGED
                } else {
                    local.saveCache(result.json, result.etag)
                    current.value = mapped
                    ContentRefreshResult.UPDATED
                }
            }
        }
    }

    private suspend fun loadLocalIfNeeded() {
        if (current.value != null) return
        mutex.withLock {
            if (current.value != null) return
            withContext(ioDispatcher) {
                val cached = local.cachedCatalog()?.let(::decode)?.takeIf { it.units.isNotEmpty() }
                val bundled = requireNotNull(decode(local.bundledCatalog())) { "Catálogo do APK inválido" }
                // Um APK novo pode trazer conteúdo mais recente que o último download.
                current.value = cached?.takeIf { it.version >= bundled.version } ?: bundled
            }
        }
    }

    private fun decode(text: String): MappedCatalog? = try {
        CatalogMapping.map(json.decodeFromString<CatalogDto>(text))
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
