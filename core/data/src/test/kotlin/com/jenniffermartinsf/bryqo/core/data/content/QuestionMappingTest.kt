package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Barra conteúdo quebrado antes de ele chegar ao app. */
class QuestionMappingTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val bundled = QuestionMapping.map(json.decodeFromString<QuestionsDto>(asset("exercises.json")))
    private val catalog = CatalogMapping.map(json.decodeFromString<CatalogDto>(asset("catalog.json")))

    private fun asset(name: String) = File("src/main/assets/$name").readText()

    private fun question(
        id: String = "q",
        lessonId: String = "l1",
        level: String = "apply",
        kind: String = "singleChoice",
        correct: List<String> = listOf("a"),
    ) = QuestionDto(
        id,
        lessonId,
        level,
        kind,
        ExerciseDto("p", listOf(OptionDto("a", "A"), OptionDto("b", "B")), correct, "e"),
    )

    @Test
    fun `every bundled question is valid and belongs to a lesson`() {
        assertEquals(emptyList<String>(), bundled.droppedIds)
        val lessonIds = catalog.units.flatMap { it.lessons }.map { it.id }.toSet()
        assertEquals(emptyList<String>(), bundled.questions.filter { it.lessonId !in lessonIds }.map { it.id })
    }

    @Test
    fun `every lesson has two questions to understand two to apply and one of interview`() {
        val expected = mapOf(MasteryLevel.UNDERSTAND to 2, MasteryLevel.APPLY to 2, MasteryLevel.INTERVIEW to 1)
        val byLesson = bundled.questions.groupBy { it.lessonId }
        catalog.units.flatMap { it.lessons }.forEach { lesson ->
            assertEquals(lesson.id, expected, byLesson[lesson.id].orEmpty().groupingBy { it.level }.eachCount())
        }
    }

    @Test
    fun `no bundled question has repeated options or lacks an explanation`() {
        bundled.questions.forEach { question ->
            val texts = question.exercise.options.map { it.text }
            assertEquals(question.id, texts.distinct(), texts)
            assertTrue(question.id, question.exercise.explanation.isNotBlank())
            val expected = if (question.kind == PracticeQuestion.Kind.TRUE_FALSE) 2 else 4
            assertEquals(question.id, expected, texts.size)
        }
    }

    @Test
    fun `broken unknown and repeated questions are dropped one by one`() {
        val mapped = QuestionMapping.map(
            QuestionsDto(
                1,
                listOf(
                    question("ok"),
                    question("ok"),
                    question("level", level = "expert"),
                    question("kind", kind = "hologram"),
                    question("answer", correct = listOf("z")),
                    question("two", correct = listOf("a", "b")),
                    question("lesson", lessonId = "a/b"),
                ),
            ),
        )
        assertEquals(listOf("ok"), mapped.questions.map { it.id })
        assertEquals(listOf("ok", "level", "kind", "answer", "two", "lesson"), mapped.droppedIds)
    }
}
