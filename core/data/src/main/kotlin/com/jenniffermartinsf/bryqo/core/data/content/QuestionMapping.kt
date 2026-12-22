package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import kotlinx.serialization.Serializable

// Formato do exercises.json, as perguntas rápidas do treino e das revisões.

@Serializable
data class QuestionsDto(
    /** Sobe a cada mudança de conteúdo, para um cache antigo nunca substituir um mais novo. */
    val version: Int,
    val questions: List<QuestionDto>,
)

@Serializable
data class QuestionDto(
    val id: String,
    val lessonId: String,
    /** Texto livre, como [kind]: um valor novo descarta a pergunta em vez de falhar. */
    val level: String,
    val kind: String,
    val exercise: ExerciseDto,
)

data class MappedQuestions(
    override val version: Int,
    val questions: List<PracticeQuestion>,
    val droppedIds: List<String>,
) : Versioned {
    override val isEmpty: Boolean get() = questions.isEmpty()
}

/** Como no [CatalogMapping], uma pergunta quebrada ou repetida é descartada sozinha. */
object QuestionMapping {
    fun map(dto: QuestionsDto): MappedQuestions {
        val dropped = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        val questions = dto.questions.mapNotNull { question ->
            question.toDomain()?.takeIf { seen.add(it.id) }.also { if (it == null) dropped += question.id }
        }
        return MappedQuestions(dto.version, questions, dropped)
    }

    private fun QuestionDto.toDomain(): PracticeQuestion? {
        if (id.isBlank() || !CatalogMapping.isValidLessonId(lessonId)) return null
        val level = when (level) {
            "understand" -> MasteryLevel.UNDERSTAND
            "apply" -> MasteryLevel.APPLY
            "interview" -> MasteryLevel.INTERVIEW
            else -> return null
        }
        val kind = when (kind) {
            "singleChoice" -> PracticeQuestion.Kind.SINGLE_CHOICE
            "trueFalse" -> PracticeQuestion.Kind.TRUE_FALSE
            else -> return null
        }
        // Os dois tipos têm uma resposta certa só.
        val exercise = exercise.toDomain()?.takeIf { it.correctOptionIds.size == 1 } ?: return null
        return PracticeQuestion(id, lessonId, level, kind, exercise)
    }
}
