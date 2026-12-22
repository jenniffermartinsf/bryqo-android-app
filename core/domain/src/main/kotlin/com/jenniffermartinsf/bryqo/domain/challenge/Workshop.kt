package com.jenniffermartinsf.bryqo.domain.challenge

/** A Oficina do Brix: todos os desafios, na ordem do conteúdo, com o que a pessoa já pode fazer. */
data class Workshop(val items: List<WorkshopItem>) {
    val solvedCount: Int get() = items.count { it.status == ChallengeStatus.SOLVED }

    /** O desafio do treino: o primeiro aberto, que não esteja em descanso. */
    val next: Challenge? get() = items.firstOrNull { it.status == ChallengeStatus.OPEN && !it.isResting }?.challenge
}

data class WorkshopItem(
    val challenge: Challenge,
    val status: ChallengeStatus,
    /** As lições que faltam para abrir; vazio se já estiver aberto. */
    val missingLessonTitles: List<String> = emptyList(),
    /** A solução foi vista hoje: volta a valer amanhã. */
    val isResting: Boolean = false,
)

enum class ChallengeStatus { LOCKED, OPEN, SOLVED }
