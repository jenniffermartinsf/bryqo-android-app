package com.jenniffermartinsf.bryqo.core.testing

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

/** Um relógio que os testes controlam: começa onde mandarem e só anda quando mandarem. */
class MutableClock(
    private var current: Instant,
    private val zoneId: ZoneId = ZoneId.of("America/Sao_Paulo"),
) : Clock() {
    override fun getZone(): ZoneId = zoneId

    override fun withZone(zone: ZoneId): Clock = MutableClock(current, zone)

    override fun instant(): Instant = current

    fun advanceBy(duration: Duration) {
        current = current.plus(duration)
    }

    fun set(instant: Instant) {
        current = instant
    }

    companion object {
        fun at(dateTime: String, zone: ZoneId = ZoneId.of("America/Sao_Paulo")) =
            MutableClock(LocalDateTime.parse(dateTime).atZone(zone).toInstant(), zone)
    }
}
