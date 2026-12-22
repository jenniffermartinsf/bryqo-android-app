package com.jenniffermartinsf.bryqo.feature.practice.challenge

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkspaceTest {
    private val challenge = TestContent.challenge("c")
    private val empty = Workspace(challenge)
    private val Workspace.shape get() = lines.map { it.blockId to it.indent }

    @Test
    fun `blocks enter with the indent the code asks for`() {
        val code = empty.add("if").add("a").add("b")
        assertEquals(listOf("if" to 0, "a" to 1, "b" to 0), code.shape)
        assertEquals(listOf(null), code.lines.first().choices)
    }

    @Test
    fun `an else lines up with its if`() {
        val blocks = challenge.blocks + CodeBlock("else", "senão:") + CodeBlock("set", "x = a")
        val code = Workspace(challenge.copy(blocks = blocks)).add("if").add("set").add("else").add("a")
        assertEquals(listOf("if" to 0, "set" to 1, "else" to 0, "a" to 1), code.shape)
    }

    @Test
    fun `each block is used once and enters after the selected line`() {
        val code = empty.add("if").add("a").select(0).add("sum").add("a")
        assertEquals(listOf("if", "sum", "a"), code.lines.map { it.blockId })
        assertEquals(1, code.selected)
    }

    @Test
    fun `the tools stop at the edges`() {
        val code = empty.add("if").add("a").select(0)
        assertFalse(code.canMove(-1))
        assertFalse(code.canIndent(-1))
        assertEquals(code, code.move(-1))
        val moved = code.move(1)
        assertEquals(listOf("a", "if"), moved.lines.map { it.blockId })
        assertEquals(1, moved.selected)
        assertFalse((1..9).fold(moved) { it, _ -> it.indent(1) }.canIndent(1))
        val removed = moved.remove()
        assertEquals(listOf("a"), removed.lines.map { it.blockId })
        assertNull(removed.selected)
        assertEquals(removed, removed.remove())
    }

    @Test
    fun `selecting again clears the selection`() {
        assertNull(empty.add("a").select(0).select(0).selected)
        assertNull(empty.select(3).selected)
    }

    @Test
    fun `a draft survives and one that no longer fits is dropped`() {
        val code = empty.add("if").choose(0, 0, ">").add("a")
        assertEquals(code, Workspace.decode(challenge, code.encode()))
        assertEquals(empty.add("if"), Workspace.decode(challenge, empty.add("if").encode()))
        assertEquals(empty, Workspace.decode(challenge, listOf("gone\t0")))
        assertEquals(empty, Workspace.decode(challenge, listOf("if\t0")))
        assertTrue(Workspace.decode(challenge, null).lines.isEmpty())
        assertEquals(
            listOf(PlacedBlock("if", 0, listOf(null))),
            Workspace.decode(challenge, listOf("if\t0\t!=")).lines,
        )
    }
}
