package com.jenniffermartinsf.bryqo.domain.learning

import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Lesson

/**
 * Quais lições estão liberadas: em ordem dentro da unidade, e uma unidade só depois da anterior.
 * Com `allUnitsOpen`, todas as unidades começam abertas.
 */
object LessonUnlock {
    fun canStart(lesson: Lesson, unit: LearningUnit, completed: Set<String>): Boolean {
        val index = unit.lessons.indexOfFirst { it.id == lesson.id }
        if (index < 0) return false
        return index == 0 || unit.lessons[index - 1].id in completed
    }

    fun isUnitOpen(
        units: List<LearningUnit>,
        index: Int,
        completed: Set<String>,
        allUnitsOpen: Boolean = false,
    ): Boolean = allUnitsOpen || index == 0 || units[index - 1].lessons.all { it.id in completed }

    /** Lições que dá para abrir agora e ainda não foram concluídas, em todas as unidades liberadas. */
    fun startableLessonIds(
        units: List<LearningUnit>,
        completed: Set<String>,
        allUnitsOpen: Boolean = false,
    ): List<String> {
        val ids = mutableListOf<String>()
        for ((index, unit) in units.withIndex()) {
            if (!isUnitOpen(units, index, completed, allUnitsOpen)) break
            ids += unit.lessons.filter { it.id !in completed && canStart(it, unit, completed) }.map { it.id }
        }
        return ids
    }

    /** A lição que uma conclusão acabou de liberar, para o mapa revelar. */
    fun newlyUnlocked(
        units: List<LearningUnit>,
        before: Set<String>,
        after: Set<String>,
        allUnitsOpen: Boolean = false,
    ): String? {
        val startableBefore = startableLessonIds(units, before, allUnitsOpen).toSet()
        return startableLessonIds(units, after, allUnitsOpen).firstOrNull { it !in startableBefore }
    }

    fun status(lesson: Lesson, unit: LearningUnit, completed: Set<String>, unitUnlocked: Boolean): LessonStatus = when {
        lesson.id in completed -> LessonStatus.COMPLETED
        unitUnlocked && canStart(lesson, unit, completed) -> LessonStatus.AVAILABLE
        else -> LessonStatus.LOCKED
    }
}

enum class LessonStatus { COMPLETED, AVAILABLE, LOCKED }
