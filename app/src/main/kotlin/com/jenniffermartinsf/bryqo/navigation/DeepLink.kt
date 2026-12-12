package com.jenniffermartinsf.bryqo.navigation

import java.net.URI
import java.net.URISyntaxException

/** Só dois deep links existem, como no iOS. Qualquer outro endereço é ignorado. */
enum class DeepLink {
    /** `bryqo://learn`: aba Aprender, de volta ao início da trilha. */
    LEARN,

    /** `bryqo://review`: aba Aprender com a tela de revisão aberta (usado pelo widget). */
    REVIEW,
    ;

    companion object {
        const val SCHEME = "bryqo"

        fun parse(url: String?): DeepLink? {
            if (url.isNullOrBlank()) return null
            val uri = try {
                URI(url)
            } catch (_: URISyntaxException) {
                return null
            }
            if (!uri.scheme.equals(SCHEME, ignoreCase = true)) return null
            if (!uri.path.isNullOrEmpty() && uri.path != "/") return null
            return when (uri.host?.lowercase()) {
                "learn" -> LEARN
                "review" -> REVIEW
                else -> null
            }
        }
    }
}
