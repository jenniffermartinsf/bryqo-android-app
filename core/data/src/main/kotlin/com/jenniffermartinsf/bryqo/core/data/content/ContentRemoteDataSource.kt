package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.core.data.analytics.CrashReporter
import java.io.IOException
import javax.inject.Inject
import kotlin.random.Random
import kotlinx.coroutines.delay

sealed interface RemoteCatalog {
    data class Updated(val json: String, val etag: String?) : RemoteCatalog

    /** `304`: nada mudou desde o ETag salvo, nada foi baixado. */
    data object NotModified : RemoteCatalog

    data class Failed(val failure: NetworkFailure) : RemoteCatalog
}

class ContentRemoteDataSource @Inject constructor(
    private val api: CatalogApi,
    private val crashReporter: CrashReporter,
) {
    suspend fun fetch(file: ContentFile, etag: String?, random: Random = Random.Default): RemoteCatalog {
        var attempt = 1
        while (true) {
            val result = fetchOnce(file, etag)
            val failure = (result as? RemoteCatalog.Failed)?.failure
            if (failure == null || !failure.isRetryable || attempt >= RetryPolicy.MAX_ATTEMPTS) {
                if (failure?.shouldReport == true) crashReporter.contentIssue(file.fileName, failure.issue)
                return result
            }
            delay(RetryPolicy.delayBefore(attempt, failure, random.nextDouble()))
            attempt++
        }
    }

    /** O arquivo chegou, mas o app não conseguiu ler: só uma correção nossa resolve. */
    fun reportUnreadable(file: ContentFile) = crashReporter.contentIssue(file.fileName, "unreadable")

    private suspend fun fetchOnce(file: ContentFile, etag: String?): RemoteCatalog = try {
        val response = api.file(file.fileName, etag)
        when {
            response.code() == 304 -> RemoteCatalog.NotModified
            response.isSuccessful -> {
                val body = response.body()?.string()
                if (body.isNullOrBlank()) {
                    RemoteCatalog.Failed(NetworkFailure.InvalidResponse)
                } else {
                    RemoteCatalog.Updated(body, response.headers()["ETag"])
                }
            }
            else -> RemoteCatalog.Failed(
                NetworkFailure.fromStatus(response.code(), response.headers()["Retry-After"]?.toLongOrNull()),
            )
        }
    } catch (error: IOException) {
        RemoteCatalog.Failed(NetworkFailure.fromException(error))
    }
}
