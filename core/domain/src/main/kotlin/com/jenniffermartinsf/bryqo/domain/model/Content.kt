package com.jenniffermartinsf.bryqo.domain.model

/** Uma unidade da trilha (ex.: "Lógica de programação"), com as lições em ordem. */
data class LearningUnit(
    val id: String,
    val title: String,
    val subtitle: String,
    val lessons: List<Lesson>,
    val track: Track = Track.Base,
)

/** Um caminho de estudo, com as próprias unidades em ordem. */
data class Track(val id: String, val title: String, val subtitle: String) {
    companion object {
        /** A trilha das unidades que não dizem a qual pertencem. */
        val Base = Track("base", "Base da programação", "Do primeiro algoritmo ao banco de dados.")
    }
}

data class Lesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val materialReward: String,
    val steps: List<LessonStep>,
)

/**
 * Um passo de lição. Cada tipo carrega só o que precisa: um passo de exercício sempre tem um
 * [Exercise], e o compilador garante isso (no iOS eram campos opcionais).
 */
sealed interface LessonStep {
    val id: String
    val title: String
    val body: String

    data class Story(override val id: String, override val title: String, override val body: String) : LessonStep

    data class Concept(override val id: String, override val title: String, override val body: String) : LessonStep

    data class Summary(override val id: String, override val title: String, override val body: String) : LessonStep

    data class SingleChoice(
        override val id: String,
        override val title: String,
        override val body: String,
        val exercise: Exercise,
    ) : LessonStep

    data class TrueFalse(
        override val id: String,
        override val title: String,
        override val body: String,
        val exercise: Exercise,
    ) : LessonStep

    data class Ordering(
        override val id: String,
        override val title: String,
        override val body: String,
        val exercise: Exercise,
    ) : LessonStep

    data class CodeCompletion(
        override val id: String,
        override val title: String,
        override val body: String,
        val exercise: Exercise,
    ) : LessonStep

    /** "Pense como a máquina": prever o valor das variáveis linha a linha. */
    data class VariableTrace(
        override val id: String,
        override val title: String,
        override val body: String,
        val trace: VariableTraceExercise,
    ) : LessonStep

    /** Playground interativo de busca binária. */
    data class BinarySearch(
        override val id: String,
        override val title: String,
        override val body: String,
        val search: BinarySearchExercise,
    ) : LessonStep
}

data class Exercise(
    val prompt: String,
    val options: List<ExerciseOption>,
    val correctOptionIds: List<String>,
    val explanation: String,
    val codeSnippet: CodeSnippet? = null,
)

data class ExerciseOption(val id: String, val text: String)

data class CodeSnippet(val code: String, val language: CodeLanguage)

enum class CodeLanguage(val wireValue: String) {
    PYTHON("Python"),
    SWIFT("Swift"),
    JAVASCRIPT("JavaScript"),
    GENERIC("Código"),
    ;

    companion object {
        /** Linguagens desconhecidas viram o rótulo genérico em vez de falhar. */
        fun fromWireValue(value: String): CodeLanguage = entries.firstOrNull { it.wireValue == value } ?: GENERIC
    }
}

data class VariableTraceExercise(
    val intro: String,
    val codeLines: List<String>,
    val language: CodeLanguage,
    val steps: List<VariableTraceStep>,
)

data class VariableTraceStep(
    /** Índice (a partir de 0) da linha de [VariableTraceExercise.codeLines] em destaque. */
    val highlightedLine: Int,
    val prompt: String,
    val variable: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
)

data class BinarySearchExercise(val intro: String, val array: List<Int>, val target: Int)
