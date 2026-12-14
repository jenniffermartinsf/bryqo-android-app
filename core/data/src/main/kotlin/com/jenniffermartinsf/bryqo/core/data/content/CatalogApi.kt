package com.jenniffermartinsf.bryqo.core.data.content

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

/**
 * O catálogo publicado neste repositório e servido pelo GitHub: é o mesmo arquivo que vai dentro
 * do APK, então corrigir uma lição e dar push já atualiza quem tem o app instalado.
 */
interface CatalogApi {
    @GET("jenniffermartinsf/bryqo-android-app/main/core/data/src/main/assets/catalog.json")
    suspend fun catalog(@Header("If-None-Match") etag: String?): Response<ResponseBody>

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/"
    }
}
