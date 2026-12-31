package com.jenniffermartinsf.bryqo.feature.lesson

import com.jenniffermartinsf.bryqo.domain.algorithms.BinarySearchChoice
import com.jenniffermartinsf.bryqo.domain.model.BinarySearchExercise
import com.jenniffermartinsf.bryqo.domain.model.CodeLanguage
import com.jenniffermartinsf.bryqo.domain.model.Exercise
import com.jenniffermartinsf.bryqo.domain.model.ExerciseOption
import com.jenniffermartinsf.bryqo.domain.model.Lesson
import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import com.jenniffermartinsf.bryqo.domain.model.VariableTraceExercise
import com.jenniffermartinsf.bryqo.domain.model.VariableTraceStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonFlowTest {
    private val options = listOf("a", "b", "c").map { ExerciseOption(it, it.uppercase()) }

    private fun lesson(vararg steps: LessonStep) = Lesson("l", "Lição", "", 3, 20, "Material", steps.toList())

    private val story = LessonStep.Story("s", "História", "Era uma vez")
    private val trueFalse = LessonStep.TrueFalse(
        "tf",
        "Verdadeiro ou falso",
        "",
        Exercise(
            "Condições são binárias.",
            listOf(ExerciseOption("true", "Verdadeiro"), ExerciseOption("false", "Falso")),
            listOf("true"),
            "Sim.",
        ),
    )
    private val ordering = LessonStep.Ordering(
        "o",
        "Ordene",
        "",
        Exercise("Ordene", options, listOf("a", "b", "c"), "Assim."),
    )
    private val trace = LessonStep.VariableTrace(
        "vt",
        "Rastreie",
        "",
        VariableTraceExercise(
            "Execute",
            listOf("x = 1", "x = x + 1"),
            CodeLanguage.GENERIC,
            listOf(
                VariableTraceStep(0, "Quanto vale x?", "x", listOf("0", "1"), "1", "Criado com 1."),
                VariableTraceStep(1, "E agora?", "x", listOf("2", "3"), "2", "1 + 1."),
            ),
        ),
    )
    private val search = LessonStep.BinarySearch(
        "bs",
        "Busque",
        "",
        BinarySearchExercise("Guie", listOf(3, 7, 11, 18, 25), 18),
    )

    @Test
    fun `an ordering exercise never opens already solved and keeps its order`() {
        repeat(200) { index ->
            val step = ordering.copy(id = "step-$index")
            val displayed = LessonFlow.displayedOptions(step)
            assertNotEquals(step.id, step.exercise.correctOptionIds, displayed.map { it.id })
            assertEquals(step.id, options.toSet(), displayed.toSet())
            assertEquals(step.id, displayed, LessonFlow.displayedOptions(step))
        }
        assertEquals(trueFalse.exercise.options, LessonFlow.displayedOptions(trueFalse))
    }

    @Test
    fun `a reading step continues without an answer`() {
        val lesson = lesson(story, trueFalse)
        val session = LessonFlow.start(lesson)
        assertTrue(LessonFlow.canVerify(lesson, session))
        assertEquals(1, LessonFlow.advance(lesson, session).stepIndex)
        assertEquals(0.5f, LessonFlow.progress(lesson, LessonFlow.advance(lesson, session)))
    }

    @Test
    fun `verify waits for a choice and a wrong answer costs one heart`() {
        val lesson = lesson(trueFalse)
        var session = LessonFlow.start(lesson)
        assertFalse(LessonFlow.canVerify(lesson, session))
        assertEquals(session, LessonFlow.verify(lesson, session).session)

        session = LessonFlow.select(lesson, session, "false")
        val update = LessonFlow.verify(lesson, session)
        assertEquals(1, update.heartsLost)
        assertEquals(1, update.session.mistakeCount)
        assertTrue(update.session.hasAnswered)
        // Depois de verificar, a escolha fica travada.
        assertEquals(listOf("false"), LessonFlow.select(lesson, update.session, "true").selectedOptionIds)
    }

    @Test
    fun `a right answer counts and costs nothing`() {
        val lesson = lesson(trueFalse)
        val update = LessonFlow.verify(lesson, LessonFlow.select(lesson, LessonFlow.start(lesson), "true"))
        assertEquals(0, update.heartsLost)
        assertEquals(1, update.session.correctCount)
        assertTrue(LessonFlow.advance(lesson, update.session).isComplete)
    }

    @Test
    fun `ordering keeps the tap order, a second tap removes and only the exact order is right`() {
        val lesson = lesson(ordering)
        var session = LessonFlow.start(lesson)
        session = LessonFlow.select(lesson, session, "b")
        session = LessonFlow.select(lesson, session, "a")
        session = LessonFlow.select(lesson, session, "b")
        assertEquals(listOf("a"), session.selectedOptionIds)
        // Só dá para verificar com a sequência inteira.
        assertEquals(2, LessonFlow.missingOptions(lesson, session))
        assertFalse(LessonFlow.verify(lesson, session).session.hasAnswered)
        session = LessonFlow.select(lesson, LessonFlow.select(lesson, session, "b"), "c")
        assertTrue(LessonFlow.isAnswerCorrect(lesson, session))
        assertFalse(LessonFlow.isAnswerCorrect(lesson, session.copy(selectedOptionIds = listOf("b", "a", "c"))))
    }

    @Test
    fun `the trace charges its mistakes at once when it ends and always reveals the right value`() {
        val lesson = lesson(trace, story)
        var session = LessonFlow.start(lesson)
        session = LessonFlow.traceVerify(lesson, LessonFlow.traceSelect(session, "0"))
        assertEquals(listOf("x" to "1"), session.trace?.revealed)
        val middle = LessonFlow.traceAdvance(lesson, session)
        assertEquals(0, middle.heartsLost)
        session = LessonFlow.traceVerify(lesson, LessonFlow.traceSelect(middle.session, "2"))

        val end = LessonFlow.traceAdvance(lesson, session)
        assertEquals(1, end.heartsLost)
        assertEquals(1, end.session.stepIndex)
        assertEquals(1, end.session.mistakeCount)
        assertEquals(1, end.session.correctCount)
    }

    @Test
    fun `the search narrows on right choices and a wrong one is a mistake to retry`() {
        val lesson = lesson(search)
        var session = LessonFlow.start(lesson)
        // Meio = 11; o alvo 18 é maior.
        session = LessonFlow.searchChoose(session, BinarySearchChoice.LOWER)
        assertTrue(session.search!!.lastWasWrong)
        session = LessonFlow.searchChoose(session, BinarySearchChoice.HIGHER)
        assertEquals(setOf(0, 1, 2), session.search!!.discarded)
        // Meio = 18.
        session = LessonFlow.searchChoose(session, BinarySearchChoice.EQUAL)
        assertTrue(session.search!!.state.found)

        val end = LessonFlow.searchFinish(lesson, session)
        assertEquals(1, end.heartsLost)
        assertTrue(end.session.isComplete)
    }
}
