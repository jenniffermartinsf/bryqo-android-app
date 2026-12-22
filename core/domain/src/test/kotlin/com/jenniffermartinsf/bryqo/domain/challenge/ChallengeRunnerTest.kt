package com.jenniffermartinsf.bryqo.domain.challenge

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import org.junit.Assert.assertEquals
import org.junit.Test

class ChallengeRunnerTest {
    private val challenge = TestContent.challenge("c")
    private val solution = challenge.solution

    @Test
    fun `any right program passes every case`() {
        assertEquals(RunResult.Passed(2), ChallengeRunner.run(challenge, solution))
        val another = listOf(
            PlacedBlock("if", choices = listOf("<")),
            PlacedBlock("b", indent = 1),
            PlacedBlock("a"),
        )
        assertEquals(RunResult.Passed(2), ChallengeRunner.run(challenge, another))
    }

    @Test
    fun `it stops at the first case that fails`() {
        val result = ChallengeRunner.run(challenge, listOf(PlacedBlock("b")))
        assertEquals(RunResult.Wrong(challenge.cases[1], CodeValue.Whole(2)), result)
    }

    @Test
    fun `code that is not ready does not run`() {
        assertEquals(RunResult.NotReady(CodeProblem.EmptyProgram, 0), ChallengeRunner.run(challenge, emptyList()))
        assertEquals(
            RunResult.NotReady(CodeProblem.EmptyGap, 0),
            ChallengeRunner.run(challenge, listOf(PlacedBlock("if"), PlacedBlock("a", indent = 1))),
        )
    }

    @Test
    fun `a crash tells the case and the line`() {
        val broken = challenge.copy(blocks = challenge.blocks + CodeBlock("c", "devolva c"))
        assertEquals(
            RunResult.Crashed(challenge.cases[0], CodeProblem.UnknownName("c"), 2),
            ChallengeRunner.run(broken, solution.take(2) + PlacedBlock("c")),
        )
    }

    @Test
    fun `the call and the gaps read as code`() {
        assertEquals("maior(3, 8)", challenge.function.callWith(challenge.cases[0].arguments))
        assertEquals("função maior(a, b):", challenge.function.header)
        assertEquals("se a > b:", challenge.block("if")!!.fill(listOf(">")))
        assertEquals("se a ___ b:", challenge.block("if")!!.fill(listOf(null)))
    }
}
