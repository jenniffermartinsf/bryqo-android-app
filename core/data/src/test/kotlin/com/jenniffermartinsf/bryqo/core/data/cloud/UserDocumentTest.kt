package com.jenniffermartinsf.bryqo.core.data.cloud

import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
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

    private val review = ReviewState(
        lessonId = "l1",
        repetitions = 2,
        easeFactor = 2.6,
        intervalDays = 6,
        lastReviewedAt = Instant.parse("2026-12-14T20:00:00Z"),
        nextReviewAt = Instant.parse("2026-12-20T20:00:00Z"),
    )

    /** A lista de campos que o `firestore.rules` aceita: qualquer outro recusa o documento inteiro. */
    private val allowed = setOf(
        "xp", "streakDays", "hearts", "heartsUpdatedAt", "lastActivityDate", "completedLessonIds",
        "earnedMaterials", "earnedAchievementIds", "perfectLessonCount", "streakFreezeCount",
        "dailyMinutesStudied", "dailyXpEarned", "displayName", "experience", "goal", "dailyGoalMinutes",
        "accountCreatedDate", "activityDates", "xpByDate", "reviews", "mastery",
        "solvedChallengeIds", "updatedAt",
    )

    @Test
    fun `only fields the shared rules accept are written`() {
        val fields = UserDocument.encode(state, zone, now)
        assertTrue(allowed.containsAll(fields.keys + UserDocument.encodeReviews(listOf(review)).keys))
        assertEquals(listOf("l1", "l2"), fields["completedLessonIds"])
    }

    @Test
    fun `a round trip keeps everything the cloud stores`() {
        val decoded = UserDocument.decode(UserDocument.encode(state, zone, now), zone)
        assertEquals(state.profile, decoded.profile)
        assertEquals(state.progress, decoded.progress)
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

    @Test
    fun `reviews survive the round trip and broken ones are left out`() {
        assertEquals(listOf(review), UserDocument.decodeReviews(UserDocument.encodeReviews(listOf(review))))
        val broken = mapOf("reviews" to mapOf("l1" to mapOf("repetitions" to 2L), "l2" to "texto"))
        assertTrue(UserDocument.decodeReviews(broken).isEmpty())
        assertTrue(UserDocument.decodeReviews(emptyMap()).isEmpty())
    }

    @Test
    fun `invalid days in the history are ignored`() {
        val data = mapOf(
            "activityDates" to listOf("2026-12-14", "ontem"),
            "xpByDate" to mapOf("2026-12-14" to 20L, "x" to 5L),
        )
        val progress = UserDocument.decode(data, zone).progress
        assertEquals(setOf(LocalDate.of(2026, 12, 14)), progress.activityDates)
        assertEquals(mapOf(LocalDate.of(2026, 12, 14) to 20), progress.xpByDate)
    }

    @Test
    fun `solved challenges survive the round trip and anything else stays out`() {
        val ids = setOf("maior-de-dois", "busca-binaria")
        val fields = UserDocument.encodeSolvedChallenges(ids)
        assertTrue(allowed.containsAll(fields.keys))
        assertEquals(ids, UserDocument.decodeSolvedChallenges(fields))
        assertEquals(setOf("a"), UserDocument.decodeSolvedChallenges(mapOf("solvedChallengeIds" to listOf("a", 3L))))
        assertTrue(UserDocument.decodeSolvedChallenges(mapOf("solvedChallengeIds" to "x")).isEmpty())
    }

    @Test
    fun `mastery survives the round trip and unknown levels stay out`() {
        val mastery = mapOf("l1" to MasteryLevel.UNDERSTAND, "l2" to MasteryLevel.INTERVIEW)
        assertEquals(mastery, UserDocument.decodeMastery(UserDocument.encodeMastery(mastery)))

        val dirty = mapOf("mastery" to mapOf("l1" to 2L, "l2" to 9L, "l3" to "3", 4 to 1L))
        assertEquals(mapOf("l1" to MasteryLevel.APPLY), UserDocument.decodeMastery(dirty))
        assertTrue(UserDocument.decodeMastery(mapOf("mastery" to "x")).isEmpty())
    }
}
