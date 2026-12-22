package com.jenniffermartinsf.bryqo.domain.learning

import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.Track

/**
 * Quais lições estão liberadas: em ordem dentro da unidade, e uma unidade só depois da anterior da
 * mesma trilha. As trilhas além da base abrem com a primeira unidade dela concluída, para quem está
 * começando não ter de escolher um caminho no primeiro dia. Com `allUnitsOpen`, tudo começa aberto.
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
    ): Boolean {
        val track = units[index].track
        val previous = units.take(index).lastOrNull { it.track.id == track.id }
        return when {
            allUnitsOpen -> true
            previous != null -> previous.lessons.all { it.id in completed }
            else -> lessonsToOpenTrack(units, track.id, completed) == 0
        }
    }

    /** Quantas lições da base ainda faltam para a trilha abrir; zero com ela aberta. */
    fun lessonsToOpenTrack(
        units: List<LearningUnit>,
        trackId: String,
        completed: Set<String>,
        allUnitsOpen: Boolean = false,
    ): Int {
        if (allUnitsOpen || trackId == Track.Base.id) return 0
        val firstBaseUnit = units.firstOrNull { it.track.id == Track.Base.id } ?: return 0
        return firstBaseUnit.lessons.count { it.id !in completed }
    }

    /** A trilha escolhida, ou a primeira se ela não existe mais ou está fechada (outra conta, por exemplo). */
    fun currentTrackId(
        units: List<LearningUnit>,
        selectedId: String?,
        completed: Set<String>,
        allUnitsOpen: Boolean = false,
    ): String? {
        val trackIds = units.map { it.track.id }
        val isOpen = selectedId in trackIds &&
            lessonsToOpenTrack(units, selectedId.orEmpty(), completed, allUnitsOpen) == 0
        return if (isOpen) selectedId else trackIds.firstOrNull()
    }

    /** Lições que dá para abrir agora e ainda não foram concluídas, em todas as unidades liberadas. */
    fun startableLessonIds(
        units: List<LearningUnit>,
        completed: Set<String>,
        allUnitsOpen: Boolean = false,
    ): List<String> {
        val ids = mutableListOf<String>()
        for ((index, unit) in units.withIndex()) {
            if (!isUnitOpen(units, index, completed, allUnitsOpen)) continue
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
