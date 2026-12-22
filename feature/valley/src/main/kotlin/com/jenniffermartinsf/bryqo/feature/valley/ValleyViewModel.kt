package com.jenniffermartinsf.bryqo.feature.valley

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveTrainingStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ValleyViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    questionRepository: QuestionRepository,
    practiceRepository: PracticeRepository,
    reviewRepository: ReviewRepository,
    preferencesRepository: PreferencesRepository,
    observeTrainingStatus: ObserveTrainingStatusUseCase,
    clock: Clock,
) : ViewModel() {
    private val foundations = combine(
        contentRepository.units,
        progressRepository.userState,
        questionRepository.questions,
        practiceRepository.mastery,
        reviewRepository.reviews,
    ) { units, user, questions, mastery, reviews ->
        val now = clock.instant()
        foundations(
            units = units,
            completedLessonIds = user.progress.completedLessonIds,
            lessonsWithQuestions = questions.map { it.lessonId }.toSet(),
            mastery = mastery,
            dueLessonIds = reviews.filter { it.isDue(now) }.map { it.lessonId }.toSet(),
        )
    }

    val uiState: StateFlow<ValleyUiState?> = combine(
        contentRepository.units,
        progressRepository.userState,
        observeTrainingStatus(),
        foundations,
        preferencesRepository.selectedTrackId,
    ) { units, user, training, foundations, selectedTrackId ->
        valleyUiState(units, user, selectedTrackId).copy(training = training, foundations = foundations)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class ValleyUiState(
    val displayName: String,
    val streakDays: Int,
    val xp: Int,
    /** A obra da unidade atual; nulo só se o catálogo vier vazio. */
    val project: ValleyProject?,
    val dailyGoal: DailyGoal,
    val dailyXp: Int,
    val training: TrainingStatus = TrainingStatus.Unavailable,
    /** A firmeza de cada obra já começada. */
    val foundations: List<Foundation> = emptyList(),
) {
    val dailyGoalReached: Boolean get() = dailyXp >= dailyGoal.xp

    val dailyGoalProgress: Float get() = (dailyXp.toFloat() / dailyGoal.xp).coerceIn(0f, 1f)
}

/**
 * Cada unidade da trilha é uma obra no vale. As lições são as peças: as concluídas aparecem
 * prontas e a próxima, em construção.
 */
data class ValleyProject(
    val unitId: String,
    val unitTitle: String,
    val completedLessons: Int,
    val totalLessons: Int,
    /** A próxima lição da obra; nula quando a trilha inteira está concluída. */
    val nextLesson: NextLesson?,
) {
    val progress: Float get() = if (totalLessons > 0) completedLessons.toFloat() / totalLessons else 0f
}

/** Quanto da base de uma unidade está firme: os níveis firmados sobre todos os que ela tem. */
data class Foundation(
    val unitId: String,
    val unitTitle: String,
    val firmLevels: Int,
    val totalLevels: Int,
    /** Há revisão vencida em algum conceito da unidade. */
    val needsReinforcement: Boolean,
) {
    val progress: Float get() = firmLevels.toFloat() / totalLevels
}

data class NextLesson(val id: String, val title: String)

/**
 * A obra atual é a primeira unidade ainda não terminada da trilha escolhida em Aprender: como as
 * unidades liberam em ordem, a primeira lição pendente dela é sempre a próxima que dá para abrir.
 * Com a trilha concluída, a obra vem da próxima trilha com lições; com tudo concluído, o vale
 * mostra a última obra pronta.
 */
internal fun valleyUiState(
    units: List<LearningUnit>,
    user: UserState,
    selectedTrackId: String? = null,
): ValleyUiState {
    val completed = user.progress.completedLessonIds
    val trackId = LessonUnlock.currentTrackId(units, selectedTrackId, completed, user.opensAllUnits)
    val pending = units.filter { unit -> unit.lessons.any { it.id !in completed } }
    val unit = pending.firstOrNull { it.track.id == trackId } ?: pending.firstOrNull() ?: units.lastOrNull()
    val project = unit?.let {
        val next = it.lessons.firstOrNull { lesson -> lesson.id !in completed }
        ValleyProject(
            unitId = it.id,
            unitTitle = it.title,
            completedLessons = it.lessons.count { lesson -> lesson.id in completed },
            totalLessons = it.lessons.size,
            nextLesson = next?.let { lesson -> NextLesson(lesson.id, lesson.title) },
        )
    }
    return ValleyUiState(
        displayName = user.profile?.displayName.orEmpty(),
        streakDays = user.progress.streakDays,
        xp = user.progress.xp,
        project = project,
        dailyGoal = DailyGoal.fromMinutes(user.profile?.dailyGoalMinutes),
        dailyXp = user.progress.dailyXpEarned,
    )
}

/** Uma obra entra na lista com a primeira lição concluída, e só conta os conceitos que têm perguntas. */
internal fun foundations(
    units: List<LearningUnit>,
    completedLessonIds: Set<String>,
    lessonsWithQuestions: Set<String>,
    mastery: Map<String, MasteryLevel>,
    dueLessonIds: Set<String>,
): List<Foundation> = units.mapNotNull { unit ->
    val lessonIds = unit.lessons.map { it.id }
    val trainable = lessonIds.filter { it in lessonsWithQuestions }
    if (trainable.isEmpty() || lessonIds.none { it in completedLessonIds }) return@mapNotNull null
    Foundation(
        unitId = unit.id,
        unitTitle = unit.title,
        firmLevels = trainable.sumOf { mastery[it]?.number ?: 0 },
        totalLevels = trainable.size * MasteryLevel.entries.size,
        needsReinforcement = lessonIds.any { it in dueLessonIds },
    )
}
