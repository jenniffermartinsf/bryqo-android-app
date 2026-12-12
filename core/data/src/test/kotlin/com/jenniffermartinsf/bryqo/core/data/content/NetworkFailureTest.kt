package com.jenniffermartinsf.bryqo.core.data.content

import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.time.Duration.Companion.seconds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkFailureTest {
    @Test
    fun `status codes map to failures`() {
        assertEquals(NetworkFailure.Server(503), NetworkFailure.fromStatus(503, null))
        assertEquals(NetworkFailure.Server(408), NetworkFailure.fromStatus(408, null))
        assertEquals(NetworkFailure.RateLimited(7.seconds), NetworkFailure.fromStatus(429, 7))
        assertEquals(NetworkFailure.Client(404), NetworkFailure.fromStatus(404, null))
    }

    @Test
    fun `server errors, timeouts and rate limits are retried, client errors are not`() {
        assertTrue(NetworkFailure.Server(500).isRetryable)
        assertTrue(NetworkFailure.Timeout.isRetryable)
        assertTrue(NetworkFailure.RateLimited(null).isRetryable)
        assertFalse(NetworkFailure.Client(404).isRetryable)
        assertFalse(NetworkFailure.InvalidResponse.isRetryable)
    }

    @Test
    fun `being offline is never reported`() {
        assertEquals(NetworkFailure.NoConnection, NetworkFailure.fromException(UnknownHostException()))
        assertEquals(NetworkFailure.Timeout, NetworkFailure.fromException(SocketTimeoutException()))
        assertFalse(NetworkFailure.NoConnection.shouldReport)
        assertTrue(NetworkFailure.Client(400).shouldReport)
    }

    @Test
    fun `backoff doubles and respects retry-after`() {
        assertEquals(1.seconds, RetryPolicy.delayBefore(1, NetworkFailure.Timeout, jitter = 0.0))
        assertEquals(2.seconds, RetryPolicy.delayBefore(2, NetworkFailure.Timeout, jitter = 0.0))
        assertEquals(30.seconds, RetryPolicy.delayBefore(1, NetworkFailure.RateLimited(30.seconds), jitter = 0.5))
    }
}
