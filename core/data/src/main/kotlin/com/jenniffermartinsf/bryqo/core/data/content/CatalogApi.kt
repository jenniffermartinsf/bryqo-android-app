package com.jenniffermartinsf.bryqo.core.data.content

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header

/** O catálogo publicado no repositório do app iOS e servido pelo GitHub. */
interface CatalogApi {
    @GET("jenniffermartinsf/bryqo-app/main/content/catalog.json")
    suspend fun catalog(@Header("If-None-Match") etag: String?): Response<ResponseBody>

    companion object {
        const val BASE_URL = "https://raw.githubusercontent.com/"
    }
}
