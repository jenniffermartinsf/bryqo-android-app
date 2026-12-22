package com.jenniffermartinsf.bryqo.domain.learning

import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import java.time.LocalDate

/**
 * O plano mostrado no fim do onboarding. Sai do catálogo e da meta escolhida: uma promessa que a
 * pessoa consegue conferir, não um número de propaganda.
 */
data class StudyPlan(val days: Int, val finishDate: LocalDate) {
    companion object {
        /** Parte da meta diária que vai para o treino; o resto é lição nova. */
        const val TRAINING_MINUTES = 3

        fun of(units: List<LearningUnit>, dailyGoal: DailyGoal, today: LocalDate): StudyPlan {
            val totalMinutes = units.sumOf { unit -> unit.lessons.sumOf { it.estimatedMinutes } }
            val lessonMinutesPerDay = dailyGoal.minutes - TRAINING_MINUTES
            val days = (totalMinutes + lessonMinutesPerDay - 1) / lessonMinutesPerDay
            return StudyPlan(days, today.plusDays(days.toLong()))
        }
    }
}
