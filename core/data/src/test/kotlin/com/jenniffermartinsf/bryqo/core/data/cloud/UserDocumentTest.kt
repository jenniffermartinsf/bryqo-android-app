package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserDocumentTest {
    private val zone = ZoneId.of("America/Sao_Paulo")
    private val now = Instant.parse("2026-12-15T13:00:00Z")
    private val state = UserState(
        profile = OnboardingProfile("Jenni", "learning", "interviews", 10, Instant.parse("2026-11-20T12:00:00Z")),
        progress = UserProgress(
            completedLessonIds = setOf("l2", "l1"),
            xp = 115,
            streakDays = 3,
            hearts = 4,
            heartsUpdatedAt = Instant.parse("2026-12-14T20:00:00Z"),
            lastActivityDate = LocalDate.of(2026, 12, 14),
            earnedAchievementIds = setOf("first-lesson"),
            dailyXpEarned = 20,
            activityDates = setOf(LocalDate.of(2026, 12, 14)),
            xpByDate = mapOf(LocalDate.of(2026, 12, 14) to 20),
        ),
    )

    /** A lista de campos que o `firestore.rules` aceita: qualquer outro recusa o documento inteiro. */
    private val allowed = setOf(
        "xp", "streakDays", "hearts", "heartsUpdatedAt", "lastActivityDate", "completedLessonIds",
        "earnedMaterials", "earnedAchievementIds", "perfectLessonCount", "streakFreezeCount",
        "dailyMinutesStudied", "dailyXpEarned", "displayName", "experience", "goal", "dailyGoalMinutes",
        "accountCreatedDate", "updatedAt",
    )

    @Test
    fun `only fields the shared rules accept are written`() {
        val fields = UserDocument.encode(state, zone, now)
        assertTrue(allowed.containsAll(fields.keys))
        assertEquals(listOf("l1", "l2"), fields["completedLessonIds"])
    }

    @Test
    fun `a round trip keeps everything the cloud stores`() {
        val decoded = UserDocument.decode(UserDocument.encode(state, zone, now), zone)
        assertEquals(state.profile, decoded.profile)
        // O histórico por dia fica só no aparelho.
        assertEquals(state.progress.copy(activityDates = emptySet(), xpByDate = emptyMap()), decoded.progress)
    }

    @Test
    fun `the study day is written at noon so it is the same day in any nearby time zone`() {
        val written = UserDocument.encode(state, zone, now)["lastActivityDate"] as Instant
        assertEquals(LocalDate.of(2026, 12, 14), written.atZone(ZoneId.of("America/Manaus")).toLocalDate())
    }

    @Test
    fun `values outside the rules are clamped before writing`() {
        val big = state.copy(
            progress = state.progress.copy(
                hearts = 9,
                completedLessonIds = (1..600).map {
                    "l$it"
                }.toSet(),
            ),
        )
        val fields = UserDocument.encode(big, zone, now)
        assertEquals(5, fields["hearts"])
        assertEquals(500, (fields["completedLessonIds"] as List<*>).size)
    }

    @Test
    fun `wrong types from the cloud become defaults and no name means no profile`() {
        val decoded = UserDocument.decode(
            mapOf(
                "xp" to "muito",
                "hearts" to 50L,
                "completedLessonIds" to listOf("l1", 3),
            ),
            zone,
        )
        assertEquals(0, decoded.progress.xp)
        assertEquals(5, decoded.progress.hearts)
        assertEquals(setOf("l1"), decoded.progress.completedLessonIds)
        assertNull(decoded.profile)
    }
}
