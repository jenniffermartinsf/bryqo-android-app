package com.jenniffermartinsf.bryqo.core.data.profile

import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.repository.LessonRecord
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.time.Instant
import java.time.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Tudo o que o app guarda sobre a pessoa, reunido para a cópia que ela pede. */
internal data class PersonalData(
    val exportedAt: Instant,
    val login: LoginData?,
    val user: UserState,
    val lessons: List<LessonRecord>,
    val reviews: List<ReviewState>,
    val mastery: Map<String, MasteryLevel>,
    val answers: List<PracticeAnswer>,
    val trainings: Map<LocalDate, Int>,
    val challenges: Collection<ChallengeProgress>,
    val subscription: SubscriptionStatus.Active?,
    val obstacle: String?,
    val reminderEnabled: Boolean,
    val hasPhoto: Boolean,
    val isPhotoInAccount: Boolean,
)

internal data class LoginData(
    val uid: String,
    val email: String?,
    val name: String?,
    val photoUrl: String?,
    val createdAt: Instant?,
    val lastSignInAt: Instant?,
)

private val prettyJson = Json { prettyPrint = true }

/** Nomes em português: o arquivo é para a pessoa ler, não só para outro programa. */
internal fun PersonalData.toJson(): String {
    val profile = user.profile
    val progress = user.progress
    return prettyJson.encodeToString(
        JsonElement.serializer(),
        json(
            "sobre" to json(
                "app" to "Bryqo",
                "gerado_em" to exportedAt,
                "observacao" to NOTE,
            ),
            "conta" to login?.let {
                json(
                    "codigo" to it.uid,
                    "email" to it.email,
                    "nome" to it.name,
                    "endereco_da_foto_do_google" to it.photoUrl,
                    "criada_em" to it.createdAt,
                    "ultimo_acesso_em" to it.lastSignInAt,
                )
            },
            "suas_escolhas" to json(
                "nome" to profile?.displayName,
                "experiencia" to profile?.experience,
                "objetivo" to profile?.goal,
                "meta_diaria_em_minutos" to profile?.dailyGoalMinutes,
                "o_que_mais_travou" to obstacle,
                "lembrete_diario" to reminderEnabled,
                "tem_foto_neste_aparelho" to hasPhoto,
                "foto_guardada_na_conta" to isPhotoInAccount,
                "comecou_em" to profile?.accountCreatedAt,
            ),
            "progresso" to json(
                "xp" to progress.xp,
                "sequencia_em_dias" to progress.streakDays,
                "protecoes_de_sequencia" to progress.streakFreezeCount,
                "coracoes" to progress.hearts,
                "ultimo_dia_de_estudo" to progress.lastActivityDate,
                "minutos_estudados_hoje" to progress.dailyMinutesStudied,
                "xp_ganho_hoje" to progress.dailyXpEarned,
                "licoes_concluidas" to progress.completedLessonIds.sorted(),
                "licoes_sem_erros" to progress.perfectLessonCount,
                "materiais" to progress.earnedMaterials,
                "conquistas" to progress.earnedAchievementIds.sorted(),
                "dias_de_estudo" to progress.activityDates.sorted(),
                "xp_por_dia" to progress.xpByDate.toSortedMap().mapKeys { it.key.toString() },
            ),
            "registro_das_licoes" to lessons.map {
                json("licao" to it.lessonId, "concluida_em" to it.completedAt, "erros" to it.mistakes)
            },
            "revisoes" to reviews.map {
                json(
                    "licao" to it.lessonId,
                    "repeticoes" to it.repetitions,
                    "facilidade" to it.easeFactor,
                    "intervalo_em_dias" to it.intervalDays,
                    "ultima_em" to it.lastReviewedAt,
                    "proxima_em" to it.nextReviewAt,
                )
            },
            "firmeza_por_fundamento" to mastery.mapValues { it.value.number },
            "respostas_dos_treinos" to answers.map {
                json(
                    "pergunta" to it.questionId,
                    "licao" to it.lessonId,
                    "nivel" to it.level.number,
                    "acertou" to it.correct,
                    "em" to it.answeredAt,
                )
            },
            "treinos_por_dia" to trainings.toSortedMap().mapKeys { it.key.toString() },
            "desafios" to challenges.map {
                json(
                    "desafio" to it.challengeId,
                    "tentativas_sem_passar" to it.failures,
                    "resolvido_em" to it.solvedAt,
                    "viu_a_solucao_em" to it.revealedAt,
                )
            },
            "assinatura" to subscription?.let {
                json("plano" to it.period?.name, "valida_ate" to it.until, "renova_sozinha" to it.willRenew)
            },
        ),
    )
}

private const val NOTE = "Este arquivo reúne o que o app guarda neste aparelho e na sua conta. Os registros da " +
    "assinatura na Superwall e os dados técnicos de acesso são enviados por e-mail: " +
    "escreva para contato@bryqo.com.br."

private fun json(vararg fields: Pair<String, Any?>): JsonObject =
    JsonObject(fields.associate { (key, value) -> key to value.toJsonElement() })

private fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is JsonElement -> this
    is Number -> JsonPrimitive(this)
    is Boolean -> JsonPrimitive(this)
    is Map<*, *> -> JsonObject(entries.associate { (key, value) -> key.toString() to value.toJsonElement() })
    is Iterable<*> -> JsonArray(map { it.toJsonElement() })
    else -> JsonPrimitive(toString())
}
