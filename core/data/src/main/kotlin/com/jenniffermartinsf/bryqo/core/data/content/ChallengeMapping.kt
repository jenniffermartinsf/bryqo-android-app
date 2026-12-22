package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeLevel
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeTopic
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.CodeValue
import com.jenniffermartinsf.bryqo.domain.challenge.FunctionSignature
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.domain.challenge.TestCase
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.longOrNull

// Formato do challenges.json, os desafios da Oficina.

@Serializable
data class ChallengesDto(
    /** Sobe a cada mudança de conteúdo, para um cache antigo nunca substituir um mais novo. */
    val version: Int,
    val challenges: List<ChallengeDto>,
)

@Serializable
data class ChallengeDto(
    val id: String,
    val title: String,
    /** Texto livre, como [topic]: um valor novo descarta o desafio em vez de falhar. */
    val level: String,
    val topic: String,
    val lessonIds: List<String>,
    val statement: String,
    val function: String,
    val params: List<String>,
    val blocks: List<CodeBlockDto>,
    val solution: List<PlacedBlockDto>,
    val cases: List<TestCaseDto>,
    val hint: String,
    val explanation: String,
    /** Uma linha por item, para o arquivo continuar legível. */
    val python: List<String>,
)

@Serializable
data class CodeBlockDto(val id: String, val text: String, val gaps: List<List<String>> = emptyList())

@Serializable
data class PlacedBlockDto(val block: String, val indent: Int = 0, val choices: List<String> = emptyList())

@Serializable
data class TestCaseDto(val args: List<JsonElement>, val expected: JsonElement)

data class MappedChallenges(override val version: Int, val challenges: List<Challenge>, val droppedIds: List<String>) :
    Versioned {
    override val isEmpty: Boolean get() = challenges.isEmpty()
}

/** Como no [QuestionMapping], um desafio quebrado ou repetido é descartado sozinho. */
object ChallengeMapping {
    private val levels = mapOf(
        "warmUp" to ChallengeLevel.WARM_UP,
        "base" to ChallengeLevel.BASE,
        "interview" to ChallengeLevel.INTERVIEW,
    )
    private val topics = mapOf(
        "conditions" to ChallengeTopic.CONDITIONS,
        "loops" to ChallengeTopic.LOOPS,
        "texts" to ChallengeTopic.TEXTS,
        "lists" to ChallengeTopic.LISTS,
        "search" to ChallengeTopic.SEARCH,
        "sorting" to ChallengeTopic.SORTING,
        "stacksAndQueues" to ChallengeTopic.STACKS_AND_QUEUES,
        "dictionaries" to ChallengeTopic.DICTIONARIES,
        "recursion" to ChallengeTopic.RECURSION,
        "booleanLogic" to ChallengeTopic.BOOLEAN_LOGIC,
    )

    fun map(dto: ChallengesDto): MappedChallenges {
        val dropped = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        val challenges = dto.challenges.mapNotNull { challenge ->
            challenge.toDomain()?.takeIf { seen.add(it.id) }.also { if (it == null) dropped += challenge.id }
        }
        return MappedChallenges(dto.version, challenges, dropped)
    }

    private fun ChallengeDto.toDomain(): Challenge? {
        val blocks = blocks.map { CodeBlock(it.id, it.text, it.gaps) }
        val blockIds = blocks.map { it.id }.toSet()
        // O id vai para a nuvem com os mesmos limites do id de uma lição.
        val isValid = CatalogMapping.isValidLessonId(id) &&
            lessonIds.isNotEmpty() &&
            lessonIds.all(CatalogMapping::isValidLessonId) &&
            blockIds.size == blocks.size &&
            blocks.all { it.parts.size == it.gaps.size + 1 && it.gaps.none(List<String>::isEmpty) } &&
            solution.isNotEmpty() &&
            solution.all { it.block in blockIds } &&
            cases.isNotEmpty() &&
            cases.all { it.args.size == params.size }
        if (!isValid) return null
        return Challenge(
            id = id,
            title = title,
            level = levels[level] ?: return null,
            topic = topics[topic] ?: return null,
            lessonIds = lessonIds,
            statement = statement,
            function = FunctionSignature(function, params),
            blocks = blocks,
            cases = cases.map { TestCase(it.args.map(::value), value(it.expected)) },
            solution = solution.map { PlacedBlock(it.block, it.indent, it.choices) },
            hint = hint,
            explanation = explanation,
            python = python.joinToString("\n"),
        )
    }

    private fun value(json: JsonElement): CodeValue = when (json) {
        JsonNull -> CodeValue.Nothing
        is JsonPrimitive -> when {
            json.isString -> CodeValue.Text(json.content)
            json.booleanOrNull != null -> CodeValue.Bool(json.content.toBoolean())
            else -> json.longOrNull?.let(CodeValue::Whole) ?: CodeValue.decimal(json.double)
        }
        is JsonArray -> CodeValue.Items(json.mapTo(mutableListOf(), ::value))
        is JsonObject -> CodeValue.Table(
            json.entries.associateTo(mutableMapOf()) { (key, item) -> CodeValue.Text(key) to value(item) },
        )
    }
}
