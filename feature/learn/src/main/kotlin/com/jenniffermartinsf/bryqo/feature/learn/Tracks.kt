package com.jenniffermartinsf.bryqo.feature.learn

import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit

data class TrackUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val completedLessons: Int,
    val totalLessons: Int,
    /** Quantas lições da base faltam para ela abrir; zero com a trilha aberta. */
    val lessonsToOpen: Int = 0,
) {
    val isLocked: Boolean get() = lessonsToOpen > 0

    val progress: Float get() = if (totalLessons == 0) 0f else completedLessons.toFloat() / totalLessons
}

/** As trilhas do catálogo, na ordem em que aparecem nele. */
internal fun List<LearningUnit>.toTracks(completed: Set<String>, allUnitsOpen: Boolean): List<TrackUi> =
    groupBy { it.track }.map { (track, units) ->
        val lessons = units.flatMap { it.lessons }
        TrackUi(
            id = track.id,
            title = track.title,
            subtitle = track.subtitle,
            completedLessons = lessons.count { it.id in completed },
            totalLessons = lessons.size,
            lessonsToOpen = LessonUnlock.lessonsToOpenTrack(this, track.id, completed, allUnitsOpen),
        )
    }

/** A trilha escolhida, ou a primeira se ela não existe mais ou está fechada (outra conta, por exemplo). */
internal fun List<TrackUi>.current(selectedId: String?): TrackUi? =
    firstOrNull { it.id == selectedId && !it.isLocked } ?: firstOrNull()
