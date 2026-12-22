package com.jenniffermartinsf.bryqo.domain.practice

import com.jenniffermartinsf.bryqo.domain.model.Exercise
import java.time.Instant

/** Uma pergunta rápida sobre um conceito (uma lição), usada no treino e nas revisões. */
data class PracticeQuestion(
    val id: String,
    val lessonId: String,
    val level: MasteryLevel,
    val kind: Kind,
    val exercise: Exercise,
) {
    enum class Kind { SINGLE_CHOICE, TRUE_FALSE }
}

/** A firmeza de um conceito, do mais simples ao mais exigente. O [number] é o valor salvo. */
enum class MasteryLevel(val number: Int) {
    UNDERSTAND(1),
    APPLY(2),
    INTERVIEW(3),
    ;

    companion object {
        fun fromNumber(number: Int?): MasteryLevel? = entries.firstOrNull { it.number == number }
    }
}

/** Uma resposta dada. O histórico decide o que ainda não apareceu e quanto cada conceito firmou. */
data class PracticeAnswer(
    val questionId: String,
    val lessonId: String,
    val level: MasteryLevel,
    val correct: Boolean,
    val answeredAt: Instant,
)
