package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.repository.ContentRefreshResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException

/** Um conteúdo já validado, com a versão do arquivo de onde veio. */
interface Versioned {
    val version: Int
    val isEmpty: Boolean
}

/**
 * Um arquivo de conteúdo offline-first: abre com o cache (ou com o que veio no APK) e atualiza pela
 * rede quando pedirem. Uma versão nova só entra se for válida, não estiver vazia e não for mais antiga.
 */
class VersionedContent<T : Versioned>(
    private val file: ContentFile,
    private val local: ContentLocalDataSource,
    private val remote: ContentRemoteDataSource,
    private val ioDispatcher: CoroutineDispatcher,
    private val parse: (String) -> T,
) {
    private val current = MutableStateFlow<T?>(null)
    private val mutex = Mutex()

    val content: Flow<T> = current.onStart { loadLocalIfNeeded() }.filterNotNull()

    suspend fun refresh(): ContentRefreshResult = withContext(ioDispatcher) {
        loadLocalIfNeeded()
        when (val result = remote.fetch(file, local.cachedEtag(file))) {
            RemoteCatalog.NotModified -> ContentRefreshResult.UNCHANGED
            is RemoteCatalog.Failed -> ContentRefreshResult.FAILED
            is RemoteCatalog.Updated -> {
                val parsed = parseOrNull(result.json)
                if (parsed == null) {
                    remote.reportUnreadable(file)
                    return@withContext ContentRefreshResult.FAILED
                }
                val existing = current.value
                if (parsed.isEmpty || (existing != null && parsed.version < existing.version)) {
                    ContentRefreshResult.UNCHANGED
                } else {
                    local.saveCache(file, result.json, result.etag)
                    current.value = parsed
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
                val cached = local.cached(file)?.let(::parseOrNull)?.takeIf { !it.isEmpty }
                val bundled = requireNotNull(parseOrNull(local.bundled(file))) { "${file.fileName} do APK inválido" }
                // Um APK novo pode trazer conteúdo mais recente que o último download.
                current.value = cached?.takeIf { it.version >= bundled.version } ?: bundled
            }
        }
    }

    private fun parseOrNull(text: String): T? = try {
        parse(text)
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
