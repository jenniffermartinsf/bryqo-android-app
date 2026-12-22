package com.jenniffermartinsf.bryqo.domain.learning

import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyPlanTest {
    private val today = LocalDate.of(2026, 12, 22)

    /** 186 minutos, como o catálogo de hoje. */
    private val units = listOf(
        LearningUnit("u", "U", "", List(46) { TestContent.lesson("l$it") } + TestContent.lesson("x", minutes = 2)),
    )

    @Test
    fun `the plan leaves room for the daily training and rounds up`() {
        val days = DailyGoal.entries.associateWith { StudyPlan.of(units, it, today).days }
        assertEquals(
            mapOf(DailyGoal.CASUAL to 93, DailyGoal.REGULAR to 27, DailyGoal.SERIOUS to 16, DailyGoal.INTENSE to 11),
            days,
        )
    }

    @Test
    fun `the finish date crosses the year`() {
        assertEquals(LocalDate.of(2027, 1, 18), StudyPlan.of(units, DailyGoal.REGULAR, today).finishDate)
    }

    @Test
    fun `an empty catalog does not break the plan`() {
        assertEquals(StudyPlan(0, today), StudyPlan.of(emptyList(), DailyGoal.REGULAR, today))
    }
}
