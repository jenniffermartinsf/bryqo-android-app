package com.jenniffermartinsf.bryqo.core.data.content

import kotlinx.serialization.Serializable

// Formato do catálogo remoto (content/catalog.json do repositório bryqo-app, o mesmo do iOS).
// Estes tipos espelham o JSON, não o app: `CatalogMapping` converte para o domínio e descarta
// o que quebraria uma lição.

@Serializable
data class CatalogDto(
    /** Sobe a cada mudança de conteúdo, para um cache antigo nunca substituir um mais novo. */
    val version: Int,
    val units: List<UnitDto>,
    /** Sem trilhas declaradas, tudo fica na base. */
    val tracks: List<TrackDto> = emptyList(),
)

@Serializable
data class TrackDto(val id: String, val title: String, val subtitle: String)

@Serializable
data class UnitDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val lessons: List<LessonDto>,
    val trackId: String? = null,
)

@Serializable
data class LessonDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val xpReward: Int,
    val materialReward: String,
    val steps: List<StepDto>,
)

@Serializable
data class StepDto(
    val id: String,
    /** Texto livre: um tipo novo, enviado por um servidor mais novo, é ignorado em vez de falhar. */
    val kind: String,
    val title: String,
    val body: String,
    val exercise: ExerciseDto? = null,
    val variableTrace: VariableTraceDto? = null,
    val binarySearch: BinarySearchDto? = null,
)

@Serializable
data class ExerciseDto(
    val prompt: String,
    val options: List<OptionDto>,
    val correctOptionIds: List<String>,
    val explanation: String,
    val codeSnippet: CodeSnippetDto? = null,
)

@Serializable
data class OptionDto(val id: String, val text: String)

@Serializable
data class CodeSnippetDto(val code: String, val language: String)

@Serializable
data class VariableTraceDto(
    val intro: String,
    val codeLines: List<String>,
    val language: String,
    val steps: List<VariableTraceStepDto>,
)

@Serializable
data class VariableTraceStepDto(
    val highlightedLine: Int,
    val prompt: String,
    val variable: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
)

@Serializable
data class BinarySearchDto(val intro: String, val array: List<Int>, val target: Int)
