package com.jenniffermartinsf.bryqo.core.data.content

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

/**
 * O conteúdo publicado neste repositório e servido pelo GitHub: são os mesmos arquivos que vão dentro
 * do APK, então corrigir uma lição ou pergunta e dar push já atualiza quem tem o app instalado.
 */
interface CatalogApi {
    @GET("jenniffermartinsf/bryqo-android-app/main/core/data/src/main/assets/{file}")
    suspend fun file(@Path("file") fileName: String, @Header("If-None-Match") etag: String?): Response<ResponseBody>

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/"
    }
}
