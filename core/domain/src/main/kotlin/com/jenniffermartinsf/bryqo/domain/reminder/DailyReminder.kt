package com.jenniffermartinsf.bryqo.domain.reminder

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime

/** Regras do lembrete diário: a hora em que ele roda e quando vale avisar. */
object DailyReminder {
    val TIME: LocalTime = LocalTime.of(19, 0)

    /** Quanto falta até o próximo lembrete: hoje às 19h ou, se já passou, amanhã às 19h. */
    fun delayUntilNext(now: ZonedDateTime): Duration {
        var next = now.with(TIME).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = now.toLocalDate().plusDays(1).atTime(TIME).atZone(now.zone)
        return Duration.between(now, next)
    }

    /** Só avisa quando há uma sequência a perder e ainda não houve estudo hoje. */
    fun shouldNotify(progress: UserProgress, today: LocalDate): Boolean =
        GamificationRules.isStreakAtRisk(progress, today)
}

/** Agenda e cancela o lembrete diário no sistema. */
interface ReminderScheduler {
    fun schedule()

    fun cancel()
}
