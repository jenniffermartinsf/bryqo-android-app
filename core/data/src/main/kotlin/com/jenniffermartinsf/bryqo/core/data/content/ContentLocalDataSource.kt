package com.jenniffermartinsf.bryqo.core.data.content

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

/**
 * Duas fontes locais: o último catálogo baixado (com o ETag dele), e o que vem dentro do APK,
 * usado quando o app nunca conseguiu falar com o servidor.
 */
class ContentLocalDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val directory get() = File(context.filesDir, "content").apply { mkdirs() }
    private val catalogFile get() = File(directory, "catalog.json")
    private val etagFile get() = File(directory, "catalog.etag")

    fun bundledCatalog(): String = context.assets.open(BUNDLED_CATALOG).bufferedReader().use { it.readText() }

    fun cachedCatalog(): String? = catalogFile.takeIf(File::exists)?.readText()

    fun cachedEtag(): String? = etagFile.takeIf(File::exists)?.readText()?.takeIf(String::isNotBlank)

    fun saveCache(json: String, etag: String?) {
        // Grava num arquivo temporário e troca de uma vez: um app fechado no meio não deixa JSON pela metade.
        val temp = File(directory, "catalog.json.tmp")
        temp.writeText(json)
        temp.renameTo(catalogFile)
        if (etag != null) etagFile.writeText(etag) else etagFile.delete()
    }

    companion object {
        const val BUNDLED_CATALOG = "catalog.json"
    }
}
