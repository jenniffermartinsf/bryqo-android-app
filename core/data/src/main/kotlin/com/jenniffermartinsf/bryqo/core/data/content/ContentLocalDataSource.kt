package com.jenniffermartinsf.bryqo.core.data.content

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/** Os arquivos de conteúdo do app. O mesmo nome vale no APK, no cache e no repositório. */
enum class ContentFile(val fileName: String) {
    CATALOG("catalog.json"),
    QUESTIONS("exercises.json"),
    CHALLENGES("challenges.json"),
}

/**
 * Duas fontes locais por arquivo: o último baixado (com o ETag dele), e o que vem dentro do APK,
 * usado quando o app nunca conseguiu falar com o servidor.
 */
class ContentLocalDataSource @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val directory get() = File(context.filesDir, "content").apply { mkdirs() }

    private fun cacheFile(file: ContentFile) = File(directory, file.fileName)

    private fun etagFile(file: ContentFile) = File(directory, file.fileName.replace(".json", ".etag"))

    fun bundled(file: ContentFile): String = context.assets.open(file.fileName).bufferedReader().use { it.readText() }

    fun cached(file: ContentFile): String? = cacheFile(file).takeIf(File::exists)?.readText()

    fun cachedEtag(file: ContentFile): String? =
        etagFile(file).takeIf(File::exists)?.readText()?.takeIf(String::isNotBlank)

    fun saveCache(file: ContentFile, json: String, etag: String?) {
        // Grava num arquivo temporário e troca de uma vez: um app fechado no meio não deixa JSON pela metade.
        val temp = File(directory, "${file.fileName}.tmp")
        temp.writeText(json)
        temp.renameTo(cacheFile(file))
        if (etag != null) etagFile(file).writeText(etag) else etagFile(file).delete()
    }
}
