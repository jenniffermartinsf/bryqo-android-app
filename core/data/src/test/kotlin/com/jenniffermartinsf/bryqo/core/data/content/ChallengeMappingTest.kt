package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeRunner
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.domain.challenge.RunResult
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Barra desafio quebrado, fácil demais ou sem solução antes de ele chegar ao app. */
class ChallengeMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val bundled = ChallengeMapping.map(json.decodeFromString<ChallengesDto>(asset("challenges.json")))
    private val catalog = CatalogMapping.map(json.decodeFromString<CatalogDto>(asset("catalog.json")))

    private fun asset(name: String) = File("src/main/assets/$name").readText()

    private fun Challenge.passes(placed: List<PlacedBlock>) = ChallengeRunner.run(this, placed) is RunResult.Passed

    /** Todas as formas de preencher as lacunas de um bloco. */
    private fun CodeBlock.fillings(): List<List<String>> = gaps.fold(listOf(emptyList())) { all, options ->
        all.flatMap { filled -> options.map { filled + it } }
    }

    @Test
    fun `every bundled challenge is valid and belongs to lessons`() {
        assertEquals(emptyList<String>(), bundled.droppedIds)
        val lessonIds = catalog.units.flatMap { it.lessons }.map { it.id }.toSet()
        bundled.challenges.forEach { assertTrue(it.id, lessonIds.containsAll(it.lessonIds)) }
    }

    @Test
    fun `the reference solution passes in every case`() {
        bundled.challenges.forEach { challenge ->
            val result = ChallengeRunner.run(challenge, challenge.solution)
            assertEquals(challenge.id, RunResult.Passed(challenge.cases.size), result)
        }
    }

    @Test
    fun `no challenge passes empty or with a single line`() {
        bundled.challenges.forEach { challenge ->
            assertFalse(challenge.id, challenge.passes(emptyList()))
            challenge.blocks.forEach { block ->
                block.fillings().forEach {
                    assertFalse("${challenge.id}/${block.id}", challenge.passes(listOf(PlacedBlock(block.id, 0, it))))
                }
            }
        }
    }

    @Test
    fun `changing any gap of the solution breaks it`() {
        bundled.challenges.forEach { challenge ->
            challenge.solution.forEachIndexed { line, placed ->
                val options = challenge.block(placed.blockId)!!.fillings()
                assertTrue("${challenge.id}/${placed.blockId}", placed.choices in options)
                (options - listOf(placed.choices)).forEach { choices ->
                    val changed = challenge.solution.toMutableList().apply { set(line, placed.copy(choices = choices)) }
                    assertFalse("${challenge.id}/${placed.blockId}/$choices", challenge.passes(changed))
                }
            }
        }
    }

    @Test
    fun `every block reads as code with any choice`() {
        bundled.challenges.forEach { challenge ->
            val support = listOf(CodeBlock("support-if", "se verdadeiro:"), CodeBlock("support-body", "devolva 0"))
            val lab = challenge.copy(blocks = challenge.blocks + support)
            challenge.blocks.forEach { block ->
                block.fillings().forEach { choices ->
                    val program = buildList {
                        if (block.text.startsWith("senão")) {
                            add(PlacedBlock("support-if"))
                            add(PlacedBlock("support-body", 1))
                        }
                        add(PlacedBlock(block.id, 0, choices))
                        if (block.text.endsWith(":")) add(PlacedBlock("support-body", 1))
                    }
                    val result = ChallengeRunner.run(lab, program)
                    assertFalse("${challenge.id}/${block.id}: $result", result is RunResult.NotReady)
                }
            }
        }
    }

    @Test
    fun `each challenge has enough cases a block to discard and all the texts`() {
        bundled.challenges.forEach { challenge ->
            assertTrue(challenge.id, challenge.cases.size >= 3)
            assertTrue(challenge.id, challenge.blocks.size > challenge.solution.size)
            val used = challenge.solution.map { it.blockId }
            assertEquals(challenge.id, used.distinct(), used)
            listOf(challenge.title, challenge.statement, challenge.hint, challenge.explanation, challenge.python)
                .forEach { assertTrue(challenge.id, it.isNotBlank()) }
        }
    }

    @Test
    fun `broken unknown and repeated challenges are dropped one by one`() {
        val ok = ChallengeDto(
            id = "ok",
            title = "t",
            level = "base",
            topic = "lists",
            lessonIds = listOf("l1"),
            statement = "s",
            function = "f",
            params = listOf("x"),
            blocks = listOf(CodeBlockDto("a", "devolva ___", listOf(listOf("x", "1")))),
            solution = listOf(PlacedBlockDto("a", choices = listOf("x"))),
            cases = listOf(TestCaseDto(listOf(JsonPrimitive(1)), JsonPrimitive(1))),
            hint = "h",
            explanation = "e",
            python = listOf("p"),
        )
        val mapped = ChallengeMapping.map(
            ChallengesDto(
                1,
                listOf(
                    ok,
                    ok,
                    ok.copy(id = "a/b"),
                    ok.copy(id = "level", level = "expert"),
                    ok.copy(id = "topic", topic = "magic"),
                    ok.copy(id = "lessons", lessonIds = emptyList()),
                    ok.copy(id = "gaps", blocks = listOf(CodeBlockDto("a", "devolva x", listOf(listOf("x"))))),
                    ok.copy(id = "blocks", blocks = ok.blocks + ok.blocks),
                    ok.copy(id = "solution", solution = listOf(PlacedBlockDto("z"))),
                    ok.copy(id = "args", params = emptyList()),
                ),
            ),
        )
        assertEquals(listOf("ok"), mapped.challenges.map { it.id })
        assertEquals(
            listOf("ok", "a/b", "level", "topic", "lessons", "gaps", "blocks", "solution", "args"),
            mapped.droppedIds,
        )
    }
}
