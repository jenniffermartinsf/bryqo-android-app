package com.jenniffermartinsf.bryqo.domain.challenge

/** Um desafio da Oficina: a pessoa monta o corpo de uma função com blocos e o app o executa. */
data class Challenge(
    val id: String,
    val title: String,
    val level: ChallengeLevel,
    val topic: ChallengeTopic,
    /** As lições que ensinam o que o desafio usa: ele abre quando todas estiverem concluídas. */
    val lessonIds: List<String>,
    val statement: String,
    val function: FunctionSignature,
    /** Os blocos certos e os que não servem. Cada um pode ser usado uma vez. */
    val blocks: List<CodeBlock>,
    /** O primeiro caso é o exemplo do enunciado. */
    val cases: List<TestCase>,
    /** Uma solução de referência. Outras também valem: quem decide são os casos. */
    val solution: List<PlacedBlock>,
    val hint: String,
    val explanation: String,
    /** A mesma solução em Python. */
    val python: String,
) {
    private val blocksById = blocks.associateBy(CodeBlock::id)

    fun block(id: String): CodeBlock? = blocksById[id]

    fun program(placed: List<PlacedBlock>): List<ProgramLine> = placed.mapNotNull { line ->
        block(line.blockId)?.let { ProgramLine(it.fill(line.choices), line.indent) }
    }
}

enum class ChallengeLevel { WARM_UP, BASE, INTERVIEW }

enum class ChallengeTopic {
    CONDITIONS,
    LOOPS,
    TEXTS,
    LISTS,
    SEARCH,
    SORTING,
    STACKS_AND_QUEUES,
    DICTIONARIES,
    RECURSION,
    BOOLEAN_LOGIC,
}

data class FunctionSignature(val name: String, val parameters: List<String>) {
    val header: String get() = "função $name(${parameters.joinToString()}):"

    fun callWith(arguments: List<CodeValue>): String = "$name(${arguments.joinToString { it.format() }})"
}

/** Uma linha de código para encaixar. Cada [GAP] do [text] tem uma lista de valores em [gaps], na ordem. */
data class CodeBlock(val id: String, val text: String, val gaps: List<List<String>> = emptyList()) {
    /** O texto em volta das lacunas: sempre um pedaço a mais que [gaps]. */
    val parts: List<String> get() = text.split(GAP)

    /** Uma lacuna sem escolha continua como [GAP], e o código não roda. */
    fun fill(choices: List<String?>): String = parts.reduceIndexed { index, filled, part ->
        filled + (choices.getOrNull(index - 1) ?: GAP) + part
    }

    companion object {
        const val GAP = "___"
    }
}

data class PlacedBlock(val blockId: String, val indent: Int = 0, val choices: List<String?> = emptyList())

data class TestCase(val arguments: List<CodeValue>, val expected: CodeValue)
