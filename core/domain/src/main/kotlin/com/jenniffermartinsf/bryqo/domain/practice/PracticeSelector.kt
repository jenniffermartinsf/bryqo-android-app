package com.jenniffermartinsf.bryqo.domain.practice

import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import kotlin.random.Random

/** O que a pessoa já fez, para escolher as próximas perguntas. */
data class PracticeContext(
    val completedLessonIds: Set<String>,
    /** Conceitos com revisão vencida, do mais atrasado ao mais recente. */
    val dueLessonIds: List<String> = emptyList(),
    val mastery: Map<String, MasteryLevel> = emptyMap(),
    val answers: List<PracticeAnswer> = emptyList(),
    val goal: LearningGoal? = null,
    /** Conceitos das unidades que mais caem em entrevistas. */
    val interviewLessonIds: Set<String> = emptySet(),
)

/** Escolhe as perguntas do treino e das revisões. O acaso só desempata, e o teste escolhe a semente. */
object PracticeSelector {
    const val TRAINING_SIZE = 5

    /** Com um desafio de código no fim, que ocupa o lugar de uma pergunta. */
    const val TRAINING_SIZE_WITH_CHALLENGE = 4
    const val REVIEW_SIZE = 4
    const val MAX_PER_LESSON = 2

    /** Unidades com preferência no treino de quem se prepara para entrevistas. */
    val INTERVIEW_UNIT_IDS = setOf("algoritmos", "big-o-notation", "recursao", "estrutura-de-dados")

    /**
     * O treino do dia, só com conceitos de lições concluídas. Pergunta nova sempre vem antes de uma
     * repetida; entre as repetidas, as erradas primeiro.
     */
    fun training(
        questions: List<PracticeQuestion>,
        context: PracticeContext,
        random: Random = Random.Default,
        size: Int = TRAINING_SIZE,
    ): List<PracticeQuestion> {
        val available = questions.filter { it.lessonId in context.completedLessonIds }
        val history = History(context.answers)
        val lessons = rankLessons(available.map { it.lessonId }.distinct().shuffled(random), context)
        val preferHarder = context.goal == LearningGoal.INTERVIEWS
        val ranked = available.shuffled(random).sortedWith(
            compareBy<PracticeQuestion> { lessons.indexOf(it.lessonId) }
                .thenBy { if (preferHarder) -it.level.number else it.level.number },
        )
        val (fresh, seen) = ranked.partition { it.id !in history }
        return pick(fresh, history.sorted(seen), size).sortedBy { it.level.number }
    }

    /** A revisão de um conceito: perguntas diferentes sobre ele, do mais simples ao mais exigente. */
    fun review(
        questions: List<PracticeQuestion>,
        lessonId: String,
        answers: List<PracticeAnswer>,
        random: Random = Random.Default,
    ): List<PracticeQuestion> {
        val history = History(answers)
        val (fresh, seen) = questions.filter { it.lessonId == lessonId }
            .shuffled(random)
            .sortedBy { it.level.number }
            .partition { it.id !in history }
        return (fresh + history.sorted(seen)).take(REVIEW_SIZE).sortedBy { it.level.number }
    }

    /** Vencidos, depois os menos firmes, depois a preferência do objetivo, depois os menos treinados. */
    private fun rankLessons(lessonIds: List<String>, context: PracticeContext): List<String> {
        val answers = context.answers.groupBy(PracticeAnswer::lessonId)
        return lessonIds.sortedWith(
            compareBy<String> { id -> context.dueLessonIds.indexOf(id).let { if (it < 0) Int.MAX_VALUE else it } }
                .thenBy { context.mastery[it]?.number ?: 0 }
                .thenBy { id ->
                    when (context.goal) {
                        LearningGoal.INTERVIEWS -> if (id in context.interviewLessonIds) 0 else 1
                        LearningGoal.FILL_GAPS -> -answers[id].orEmpty().count { !it.correct }
                        else -> 0
                    }
                }
                .thenBy { answers[it].orEmpty().size },
        )
    }

    /** Primeiro com o limite por conceito; ele só cede quando não há outra pergunta do mesmo tipo. */
    private fun pick(fresh: List<PracticeQuestion>, seen: List<PracticeQuestion>, size: Int): List<PracticeQuestion> {
        val picked = LinkedHashSet<PracticeQuestion>()
        for (pool in listOf(fresh, seen)) {
            for (question in pool) {
                if (picked.size == size) return picked.toList()
                if (picked.count { it.lessonId == question.lessonId } < MAX_PER_LESSON) picked += question
            }
            for (question in pool) {
                if (picked.size == size) return picked.toList()
                picked += question
            }
        }
        return picked.toList()
    }

    private class History(answers: List<PracticeAnswer>) {
        private val last = answers.groupBy(PracticeAnswer::questionId)
            .mapValues { (_, same) -> same.maxBy(PracticeAnswer::answeredAt) }

        operator fun contains(questionId: String) = questionId in last

        /** As que a pessoa errou voltam primeiro; depois, as que não aparecem há mais tempo. */
        fun sorted(seen: List<PracticeQuestion>) = seen.sortedWith(
            compareBy({ last.getValue(it.id).correct }, { last.getValue(it.id).answeredAt }),
        )
    }
}
