package com.jenniffermartinsf.bryqo.feature.review

import com.jenniffermartinsf.bryqo.domain.gamification.GamificationRules
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

data class ReviewUiState(
    val summary: ReviewSummary,
    /** A agenda já achatada para a lista: cada seção é um cabeçalho seguido das revisões dela. */
    val agenda: List<AgendaItem>,
)

/** O destaque do topo: o que fazer agora, quando é a próxima, ou por onde começar. */
sealed interface ReviewSummary {
    data class Due(val count: Int, val minutes: Int, val maxXp: Int, val firstLessonId: String) : ReviewSummary

    data class UpToDate(val next: AgendaItem.Review) : ReviewSummary

    data object Empty : ReviewSummary
}

enum class AgendaSection { NOW, LATER_TODAY, TOMORROW, THIS_WEEK, LATER }

sealed interface AgendaItem {
    data class Header(val section: AgendaSection, val count: Int) : AgendaItem

    data class Review(
        val lessonId: String,
        val lessonTitle: String,
        val unitTitle: String,
        val section: AgendaSection,
        /** Quando a revisão vence, no fuso do aparelho. */
        val dueAt: LocalDateTime,
        /** Dias até o vencimento: negativo é atraso. */
        val daysUntil: Int,
        val strength: Int,
        /** A primeira do grupo dela. */
        val isFirst: Boolean = false,
    ) : AgendaItem
}

private const val WEEK = 7

/** Uma revisão com perguntas são quatro delas; sem perguntas, é a lição inteira. */
private const val QUESTIONS_REVIEW_MINUTES = 2

internal fun reviewUiState(
    units: List<LearningUnit>,
    reviews: List<ReviewState>,
    lessonsWithQuestions: Set<String>,
    clock: Clock,
): ReviewUiState {
    val now = clock.instant()
    val today = LocalDate.now(clock)
    val lessons = units.flatMap { unit -> unit.lessons.map { it.id to (unit to it) } }.toMap()
    // Uma lição que saiu do catálogo não tem o que abrir: fica fora da agenda.
    val items = reviews.sortedBy(ReviewState::nextReviewAt).mapNotNull { review ->
        val (unit, lesson) = lessons[review.lessonId] ?: return@mapNotNull null
        val dueAt = LocalDateTime.ofInstant(review.nextReviewAt, clock.zone)
        val days = ChronoUnit.DAYS.between(today, dueAt.toLocalDate()).toInt()
        AgendaItem.Review(
            lessonId = lesson.id,
            lessonTitle = lesson.title,
            unitTitle = unit.title,
            section = when {
                review.isDue(now) -> AgendaSection.NOW
                days == 0 -> AgendaSection.LATER_TODAY
                days == 1 -> AgendaSection.TOMORROW
                days < WEEK -> AgendaSection.THIS_WEEK
                else -> AgendaSection.LATER
            },
            dueAt = dueAt,
            daysUntil = days,
            strength = review.memoryStrength,
        )
    }
    val due = items.filter { it.section == AgendaSection.NOW }
    return ReviewUiState(
        summary = when {
            due.isNotEmpty() -> ReviewSummary.Due(
                count = due.size,
                minutes = due.sumOf {
                    if (it.lessonId in lessonsWithQuestions) {
                        QUESTIONS_REVIEW_MINUTES
                    } else {
                        lessons.getValue(it.lessonId).second.estimatedMinutes
                    }
                },
                maxXp = due.size * GamificationRules.REVIEW_XP,
                firstLessonId = due.first().lessonId,
            )
            items.isNotEmpty() -> ReviewSummary.UpToDate(items.first())
            else -> ReviewSummary.Empty
        },
        agenda = items.groupBy(AgendaItem.Review::section).toSortedMap().flatMap { (section, rows) ->
            listOf(AgendaItem.Header(section, rows.size)) +
                rows.mapIndexed { index, row -> row.copy(isFirst = index == 0) }
        },
    )
}
