package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.model.BinarySearchExercise
import com.jenniffermartinsf.bryqo.domain.model.CodeLanguage
import com.jenniffermartinsf.bryqo.domain.model.CodeSnippet
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.model.VariableTraceExercise
import com.jenniffermartinsf.bryqo.domain.model.VariableTraceStep

/** As unidades válidas e os ids das lições descartadas, para reportar conteúdo quebrado. */
data class MappedCatalog(
    override val version: Int,
    val units: List<LearningUnit>,
    val droppedLessonIds: List<String>,
) : Versioned {
    override val isEmpty: Boolean get() = units.isEmpty()
}

/**
 * O catálogo vem da rede, então é validado lição por lição. Uma lição com um passo inválido é
 * descartada inteira; uma unidade sem lições válidas também. Uma lição ruim nunca derruba o app.
 */
object CatalogMapping {
    const val MAX_XP_REWARD = 100
    const val MAX_ID_LENGTH = 100
    private val MINUTES_RANGE = 1..60

    fun map(dto: CatalogDto): MappedCatalog {
        val dropped = mutableListOf<String>()
        val tracks = dto.tracks.associate { it.id to Track(it.id, it.title, it.subtitle) }
        val units = dto.units.mapNotNull { unit ->
            val lessons = unit.lessons.mapNotNull { lesson ->
                lesson.toDomain().also { mapped -> if (mapped == null) dropped += lesson.id }
            }
            // Uma trilha que o catálogo não declara não teria nome: a unidade fica na base, e não some.
            val track = tracks[unit.trackId] ?: tracks[Track.Base.id] ?: Track.Base
            lessons.takeIf { it.isNotEmpty() }?.let { LearningUnit(unit.id, unit.title, unit.subtitle, it, track) }
        }
        return MappedCatalog(dto.version, units, dropped)
    }

    /** O id vira id de documento no Firestore: uma "/" seria lida como caminho. */
    fun isValidLessonId(id: String): Boolean = id.isNotEmpty() &&
        id.length <= MAX_ID_LENGTH &&
        '/' !in id &&
        id != "." &&
        id != ".." &&
        !(id.startsWith("__") && id.endsWith("__"))

    private fun LessonDto.toDomain(): Lesson? {
        if (!isValidLessonId(id) || xpReward !in 0..MAX_XP_REWARD || estimatedMinutes !in MINUTES_RANGE) return null
        val mapped = steps.map { it.toDomain() }
        if (mapped.isEmpty() || mapped.any { it == null }) return null
        return Lesson(id, title, subtitle, estimatedMinutes, xpReward, materialReward, mapped.filterNotNull())
    }

    private fun StepDto.toDomain(): LessonStep? = when (kind) {
        "story" -> LessonStep.Story(id, title, body)
        "concept" -> LessonStep.Concept(id, title, body)
        "summary" -> LessonStep.Summary(id, title, body)
        "singleChoice" -> exercise?.toDomain()?.let { LessonStep.SingleChoice(id, title, body, it) }
        "trueFalse" -> exercise?.toDomain()?.let { LessonStep.TrueFalse(id, title, body, it) }
        "ordering" -> exercise?.toDomain()?.let { LessonStep.Ordering(id, title, body, it) }
        "codeCompletion" -> exercise?.toDomain()?.let { LessonStep.CodeCompletion(id, title, body, it) }
        "variableTrace" -> variableTrace?.toDomain()?.let { LessonStep.VariableTrace(id, title, body, it) }
        "binarySearch" -> binarySearch?.toDomain()?.let { LessonStep.BinarySearch(id, title, body, it) }
        else -> null
    }

    private fun VariableTraceDto.toDomain(): VariableTraceExercise? {
        val valid = steps.isNotEmpty() &&
            steps.all { it.highlightedLine in codeLines.indices && it.correctAnswer in it.options }
        if (!valid) return null
        return VariableTraceExercise(
            intro = intro,
            codeLines = codeLines,
            language = CodeLanguage.fromWireValue(language),
            steps = steps.map {
                VariableTraceStep(
                    it.highlightedLine,
                    it.prompt,
                    it.variable,
                    it.options,
                    it.correctAnswer,
                    it.explanation,
                )
            },
        )
    }

    private fun BinarySearchDto.toDomain(): BinarySearchExercise? {
        if (array.isEmpty() || array != array.sorted()) return null
        return BinarySearchExercise(intro, array, target)
    }
}

/** Uma resposta certa que não está entre as opções torna o exercício impossível. */
internal fun ExerciseDto.toDomain(): Exercise? {
    val optionIds = options.map { it.id }.toSet()
    if (options.isEmpty() || correctOptionIds.isEmpty() || !optionIds.containsAll(correctOptionIds)) return null
    return Exercise(
        prompt = prompt,
        options = options.map { ExerciseOption(it.id, it.text) },
        correctOptionIds = correctOptionIds,
        explanation = explanation,
        codeSnippet = codeSnippet?.let { CodeSnippet(it.code, CodeLanguage.fromWireValue(it.language)) },
    )
}
