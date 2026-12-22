package com.jenniffermartinsf.bryqo.domain.practice

/** O que o cartão do Treino do dia mostra. */
sealed interface TrainingStatus {
    /** Ainda não há lição concluída: o treino começa depois da primeira. */
    data object NeedsLesson : TrainingStatus

    /** As lições concluídas ainda não têm perguntas: o cartão não aparece. */
    data object Unavailable : TrainingStatus

    /** Dá para treinar; [completedToday] conta os treinos já feitos hoje. */
    data class Ready(val completedToday: Int) : TrainingStatus

    companion object {
        fun of(
            questions: List<PracticeQuestion>,
            completedLessonIds: Set<String>,
            completedToday: Int,
        ): TrainingStatus = when {
            completedLessonIds.isEmpty() -> NeedsLesson
            questions.none { it.lessonId in completedLessonIds } -> Unavailable
            else -> Ready(completedToday)
        }
    }
}
