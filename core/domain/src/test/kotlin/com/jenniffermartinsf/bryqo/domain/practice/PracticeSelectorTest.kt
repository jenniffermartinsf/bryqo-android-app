package com.jenniffermartinsf.bryqo.domain.practice

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.LearningGoal
import java.time.Instant
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeSelectorTest {
    private val questions = TestContent.questions
    private val now = Instant.parse("2026-12-22T12:00:00Z")

    private fun training(context: PracticeContext, seed: Int = 1) =
        PracticeSelector.training(questions, context, Random(seed))

    private fun answer(id: String, correct: Boolean = true, at: Instant = now): PracticeAnswer {
        val question = questions.first { it.id == id }
        return PracticeAnswer(id, question.lessonId, question.level, correct, at)
    }

    @Test
    fun `only finished lessons are asked about`() {
        val picked = training(PracticeContext(setOf("l1")))
        assertEquals(5, picked.size)
        assertEquals(setOf("l1"), picked.map { it.lessonId }.toSet())
        assertTrue(training(PracticeContext(emptySet())).isEmpty())
    }

    @Test
    fun `at most two questions per lesson when there are others`() {
        repeat(20) { seed ->
            val picked = training(PracticeContext(setOf("l1", "l2", "l3")), seed)
            assertEquals(5, picked.toSet().size)
            assertTrue(picked.groupBy { it.lessonId }.values.all { it.size <= 2 })
        }
    }

    @Test
    fun `due lessons come first and then the least firm`() {
        val context = PracticeContext(
            completedLessonIds = setOf("l1", "l2", "l3"),
            dueLessonIds = listOf("l3"),
            mastery = mapOf("l1" to MasteryLevel.APPLY),
        )
        val count = training(context).groupingBy { it.lessonId }.eachCount()
        assertEquals(mapOf("l3" to 2, "l2" to 2, "l1" to 1), count)
    }

    @Test
    fun `nothing repeats before the new questions run out`() {
        val answered = listOf("l1-1", "l1-2", "l1-3").map(::answer)
        val picked = training(PracticeContext(setOf("l1", "l2"), answers = answered)).map { it.id }
        assertTrue(picked.none { id -> answered.any { it.questionId == id } })
    }

    @Test
    fun `when all were seen the missed ones return first`() {
        val seen = questions.filter { it.lessonId == "l1" || it.lessonId == "l2" }
        val answers = seen.map { answer(it.id, correct = it.id !in setOf("l1-5", "l2-4")) }
        val picked = training(PracticeContext(setOf("l1", "l2"), answers = answers)).map { it.id }
        assertTrue(picked.containsAll(listOf("l1-5", "l2-4")))
    }

    @Test
    fun `interviews prefer their units and the hardest questions`() {
        val context = PracticeContext(
            completedLessonIds = setOf("l1", "l2", "l3"),
            goal = LearningGoal.INTERVIEWS,
            interviewLessonIds = setOf("l2", "l3"),
        )
        val picked = training(context)
        assertEquals(1, picked.count { it.lessonId == "l1" })
        assertEquals(3, picked.count { it.level == MasteryLevel.INTERVIEW })
    }

    @Test
    fun `filling gaps prefers the lessons with more mistakes`() {
        val answers = listOf(answer("l3-1", correct = false), answer("l3-2", correct = false), answer("l2-1"))
        val context = PracticeContext(setOf("l1", "l2", "l3"), answers = answers, goal = LearningGoal.FILL_GAPS)
        assertEquals(2, training(context).count { it.lessonId == "l3" })
    }

    @Test
    fun `a review asks four questions of one lesson and brings new ones first`() {
        val picked = PracticeSelector.review(questions, "l2", listOf(answer("l2-1")), Random(1)).map { it.id }
        assertEquals(listOf("l2-2", "l2-5"), listOf(picked.first(), picked.last()))
        assertEquals(setOf("l2-2", "l2-3", "l2-4", "l2-5"), picked.toSet())
        assertTrue(PracticeSelector.review(questions, "none", emptyList()).isEmpty())
    }
}
