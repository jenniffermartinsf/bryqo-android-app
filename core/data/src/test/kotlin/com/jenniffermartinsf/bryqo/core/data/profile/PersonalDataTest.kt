package com.jenniffermartinsf.bryqo.core.data.profile

import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.repository.LessonRecord
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.time.Instant
import java.time.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalDataTest {
    private val day = LocalDate.of(2026, 12, 20)
    private val moment = Instant.parse("2026-12-20T12:00:00Z")
    private val full = PersonalData(
        exportedAt = moment,
        login = LoginData("uid", "jenni@bryqo.app", "Jenni \"aspas\"", null, moment, moment),
        user = UserState(
            profile = OnboardingProfile("Jenni", "learning", "interviews", 10, moment),
            progress = UserProgress(xp = 30, completedLessonIds = setOf("l2", "l1"), xpByDate = mapOf(day to 30)),
        ),
        lessons = listOf(LessonRecord("l1", moment, 2)),
        reviews = listOf(ReviewState(lessonId = "l1", lastReviewedAt = moment, nextReviewAt = moment)),
        mastery = mapOf("l1" to MasteryLevel.UNDERSTAND),
        answers = listOf(PracticeAnswer("q1", "l1", MasteryLevel.UNDERSTAND, true, moment)),
        trainings = mapOf(day to 2),
        challenges = listOf(ChallengeProgress("c1", failures = 1)),
        subscription = SubscriptionStatus.Active(PlanPeriod.ANNUAL, day),
        obstacle = "forget",
        reminderEnabled = true,
        hasPhoto = true,
        isPhotoInAccount = true,
    )

    @Test
    fun `the copy has everything kept about the person, in valid json`() {
        val json = Json.parseToJsonElement(full.toJson()).jsonObject
        assertEquals("jenni@bryqo.app", json.getValue("conta").jsonObject.getValue("email").jsonPrimitive.content)
        assertEquals("Jenni \"aspas\"", json.getValue("conta").jsonObject.getValue("nome").jsonPrimitive.content)
        val progress = json.getValue("progresso").jsonObject
        assertEquals(30, progress.getValue("xp").jsonPrimitive.int)
        assertEquals(30, progress.getValue("xp_por_dia").jsonObject.getValue("2026-12-20").jsonPrimitive.int)
        assertEquals(
            listOf("l1", "l2"),
            progress.getValue("licoes_concluidas").jsonArray.map {
                it.jsonPrimitive.content
            },
        )
        listOf("registro_das_licoes", "revisoes", "respostas_dos_treinos", "desafios").forEach {
            assertEquals(it, 1, json.getValue(it).jsonArray.size)
        }
        assertEquals("ANNUAL", json.getValue("assinatura").jsonObject.getValue("plano").jsonPrimitive.content)
        assertTrue(
            json.getValue("suas_escolhas").jsonObject.getValue("lembrete_diario").jsonPrimitive.content.toBoolean(),
        )
        assertEquals(
            "true",
            json.getValue("suas_escolhas").jsonObject.getValue("foto_guardada_na_conta").jsonPrimitive.content,
        )
    }

    @Test
    fun `without an account or subscription the fields stay, empty`() {
        val json = Json.parseToJsonElement(full.copy(login = null, subscription = null).toJson()).jsonObject
        assertEquals(JsonNull, json["conta"])
        assertEquals(JsonNull, json["assinatura"])
    }
}
