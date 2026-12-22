package com.jenniffermartinsf.bryqo.core.data.content

import com.jenniffermartinsf.bryqo.domain.model.LessonStep
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `the bundled catalog decodes with every unit and lesson`() {
        val text = File("src/main/assets/catalog.json").readText()
        val mapped = CatalogMapping.map(json.decodeFromString<CatalogDto>(text))

        val lessonsByTrack = mapped.units.groupBy({ it.track.id }, { it.lessons.size }).mapValues { it.value.sum() }
        assertEquals(25, mapped.units.size)
        assertEquals(mapOf("base" to 41, "engenharia" to 28, "ia" to 16), lessonsByTrack)
        assertEquals(emptyList<String>(), mapped.droppedLessonIds)
        assertTrue(mapped.units.flatMap { it.lessons }.flatMap { it.steps }.any { it is LessonStep.BinarySearch })
    }

    @Test
    fun `a lesson with a broken step is dropped and reported`() {
        val broken = lesson("bad", steps = listOf(StepDto("s", "singleChoice", "t", "b", exercise = null)))
        val mapped = CatalogMapping.map(catalog(lesson("ok"), broken))

        assertEquals(listOf("ok"), mapped.units.single().lessons.map { it.id })
        assertEquals(listOf("bad"), mapped.droppedLessonIds)
    }

    @Test
    fun `an unknown step kind drops the lesson instead of failing the decode`() {
        val future = lesson("future", steps = listOf(StepDto("s", "hologram", "t", "b")))
        assertEquals(listOf("future"), CatalogMapping.map(catalog(lesson("ok"), future)).droppedLessonIds)
    }

    @Test
    fun `correct answers must be among the options`() {
        val exercise = ExerciseDto("p", listOf(OptionDto("a", "A")), listOf("z"), "e")
        val bad = lesson("bad", steps = listOf(StepDto("s", "singleChoice", "t", "b", exercise = exercise)))
        assertEquals(listOf("bad"), CatalogMapping.map(catalog(bad)).droppedLessonIds)
    }

    @Test
    fun `out of range xp and minutes are rejected`() {
        val mapped = CatalogMapping.map(catalog(lesson("a", xp = 101), lesson("b", minutes = 0), lesson("c")))
        assertEquals(listOf("a", "b"), mapped.droppedLessonIds)
    }

    @Test
    fun `lesson ids must be valid firestore document ids`() {
        assertTrue(CatalogMapping.isValidLessonId("logica-instrucoes"))
        assertFalse(CatalogMapping.isValidLessonId("a/b"))
        assertFalse(CatalogMapping.isValidLessonId(".."))
        assertFalse(CatalogMapping.isValidLessonId("__name__"))
        assertFalse(CatalogMapping.isValidLessonId("x".repeat(101)))
    }

    @Test
    fun `binary search arrays must be sorted`() {
        val step = StepDto("s", "binarySearch", "t", "b", binarySearch = BinarySearchDto("i", listOf(3, 1, 2), 2))
        assertEquals(listOf("bad"), CatalogMapping.map(catalog(lesson("bad", steps = listOf(step)))).droppedLessonIds)
    }

    @Test
    fun `units join the declared track and fall back to the base`() {
        val units = listOf("ia", null, "sumiu").mapIndexed { index, track ->
            UnitDto("u$index", "U", "s", listOf(lesson("l$index")), track)
        }
        val mapped = CatalogMapping.map(CatalogDto(1, units, listOf(TrackDto("ia", "Fundamentos de IA", "s"))))

        assertEquals(listOf("ia", "base", "base"), mapped.units.map { it.track.id })
        assertEquals("Fundamentos de IA", mapped.units.first().track.title)
    }

    private fun catalog(vararg lessons: LessonDto) = CatalogDto(1, listOf(UnitDto("u", "U", "s", lessons.toList())))

    private fun lesson(
        id: String,
        xp: Int = 20,
        minutes: Int = 4,
        steps: List<StepDto> = listOf(StepDto("$id-s", "story", "t", "b")),
    ) = LessonDto(id, "T", "S", minutes, xp, "M", steps)
}
