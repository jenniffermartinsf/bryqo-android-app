package com.jenniffermartinsf.bryqo.core.data.content

import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Cada falha de rede tratada pelo tipo, nunca como "Erro ao carregar". Mesma tabela do iOS:
 * o que tenta de novo, quanto espera e o que vale reportar.
 */
sealed interface NetworkFailure {
    /** Sem internet: o app funciona offline, então ninguém precisa saber. */
    data object NoConnection : NetworkFailure

    data object Timeout : NetworkFailure

    data class Server(val code: Int) : NetworkFailure

    data class RateLimited(val retryAfter: Duration?) : NetworkFailure

    data class Client(val code: Int) : NetworkFailure

    data object InvalidResponse : NetworkFailure

    val isRetryable: Boolean
        get() = when (this) {
            Timeout, is Server, is RateLimited -> true
            NoConnection, is Client, InvalidResponse -> false
        }

    /** Só vale para Crashlytics o que não é culpa da conexão da pessoa. */
    val shouldReport: Boolean
        get() = this !is NoConnection && this !is Timeout

    /** Nome curto do problema, para agrupar os relatórios. */
    val issue: String
        get() = when (this) {
            NoConnection -> "no_connection"
            Timeout -> "timeout"
            is Server -> "server_$code"
            is RateLimited -> "rate_limited"
            is Client -> "client_$code"
            InvalidResponse -> "invalid_response"
        }

    companion object {
        fun fromStatus(code: Int, retryAfterSeconds: Long?): NetworkFailure = when (code) {
            408 -> Server(code)
            429 -> RateLimited(retryAfterSeconds?.seconds)
            in 500..599 -> Server(code)
            else -> Client(code)
        }

        fun fromException(error: IOException): NetworkFailure = when (error) {
            is SocketTimeoutException -> Timeout
            is UnknownHostException -> NoConnection
            else -> NoConnection
        }
    }
}

/** Espera crescente (1 s, 2 s, 4 s…) com variação aleatória, respeitando o `Retry-After`. */
object RetryPolicy {
    const val MAX_ATTEMPTS = 3

    fun delayBefore(attempt: Int, failure: NetworkFailure, jitter: Double): Duration {
        if (failure is NetworkFailure.RateLimited && failure.retryAfter != null) return failure.retryAfter
        val base = 1.seconds * (1 shl (attempt - 1).coerceIn(0, 5))
        return base * (1 + jitter.coerceIn(0.0, 1.0) * 0.5)
    }
}
