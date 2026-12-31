package com.jenniffermartinsf.bryqo.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.challenge.Workshop
import com.jenniffermartinsf.bryqo.domain.learning.LessonStatus
import com.jenniffermartinsf.bryqo.domain.learning.LessonUnlock
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.practice.TrainingStatus
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveTrainingStatusUseCase
import com.jenniffermartinsf.bryqo.domain.usecase.ObserveWorkshopUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class LearnViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    reviewRepository: ReviewRepository,
    preferencesRepository: PreferencesRepository,
    observeTrainingStatus: ObserveTrainingStatusUseCase,
    observeWorkshop: ObserveWorkshopUseCase,
    clock: Clock,
) : ViewModel() {
    private val trail = combine(
        contentRepository.units,
        progressRepository.userState,
        preferencesRepository.selectedTrackId,
    ) { units, user, selectedId ->
        val completed = user.progress.completedLessonIds
        val tracks = units.toTracks(completed, user.opensAllUnits)
        val current = LessonUnlock.currentTrackId(units, selectedId, completed, user.opensAllUnits)
            .let { id -> tracks.firstOrNull { it.id == id } }
        Trail(tracks, current, units.toUi(current?.id, completed, user.opensAllUnits), user.progress.xp)
    }

    val uiState: StateFlow<LearnUiState> = combine(
        trail,
        reviewRepository.observeDueCount(clock.instant()),
        observeTrainingStatus(),
        observeWorkshop(),
    ) { trail, dueCount, training, workshop ->
        LearnUiState.Ready(
            units = trail.units,
            xp = trail.xp,
            tracks = trail.tracks,
            currentTrack = trail.current,
            dueReviewCount = dueCount,
            training = training,
            workshop = workshop.toUi(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearnUiState.Loading)
}

private data class Trail(val tracks: List<TrackUi>, val current: TrackUi?, val units: List<UnitUi>, val xp: Int)

sealed interface LearnUiState {
    data object Loading : LearnUiState

    data class Ready(
        /** Só as unidades da trilha atual. */
        val units: List<UnitUi>,
        val xp: Int,
        val dueReviewCount: Int,
        val training: TrainingStatus,
        /** Sem desafios no conteúdo, a Oficina não aparece. */
        val workshop: WorkshopUi? = null,
        val tracks: List<TrackUi> = emptyList(),
        val currentTrack: TrackUi? = null,
    ) : LearnUiState {
        /** Com uma trilha só, não há o que escolher. */
        val canSwitchTrack: Boolean get() = tracks.size > 1

        private val stops: List<TrailStop>
            get() = units.flatMap { unit -> unit.lessons.indices.map { TrailStop(unit, it) } }

        /** Onde o Brix espera: na lição para começar agora ou, com a trilha pronta, na última. */
        val currentStop: TrailStop?
            get() = stops.firstOrNull { it.lesson.status == LessonStatus.AVAILABLE }
                ?: stops.lastOrNull { it.lesson.status == LessonStatus.COMPLETED }
                ?: stops.firstOrNull()

        fun stopOf(lessonId: String): TrailStop? = stops.firstOrNull { it.lesson.id == lessonId }

        /** A lição que abriu esta: a anterior, mesmo que seja de outra unidade. */
        fun stopBefore(lessonId: String): TrailStop? =
            stops.getOrNull(stops.indexOfFirst { it.lesson.id == lessonId } - 1)
    }
}

/** O lugar de uma lição no rio. */
data class TrailStop(val unit: UnitUi, val index: Int) {
    val lesson: LessonUi get() = unit.lessons[index]
}

data class WorkshopUi(val solved: Int, val total: Int, val isLocked: Boolean)

private fun Workshop.toUi(): WorkshopUi? = if (items.isEmpty()) {
    null
} else {
    WorkshopUi(solvedCount, items.size, isLocked = items.all { it.status == ChallengeStatus.LOCKED })
}

enum class UnitStatus { COMPLETED, ACTIVE, LOCKED }

data class UnitUi(
    val id: String,
    /** Posição na trilha, a partir de 1. */
    val number: Int,
    val title: String,
    val status: UnitStatus,
    val lessons: List<LessonUi>,
) {
    val completedLessons: Int get() = lessons.count { it.status == LessonStatus.COMPLETED }

    /** A lição para começar agora: a primeira liberada e ainda não feita. */
    val currentLessonId: String? get() = lessons.firstOrNull { it.status == LessonStatus.AVAILABLE }?.id
}

data class LessonUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpReward: Int,
    val estimatedMinutes: Int,
    val status: LessonStatus,
)

/** As unidades de uma trilha, numeradas dentro dela. O desbloqueio olha o catálogo inteiro. */
internal fun List<LearningUnit>.toUi(
    trackId: String?,
    completed: Set<String>,
    allUnitsOpen: Boolean = false,
): List<UnitUi> = withIndex().filter { it.value.track.id == trackId }.mapIndexed { position, (index, unit) ->
    val unlocked = LessonUnlock.isUnitOpen(this, index, completed, allUnitsOpen)
    val status = when {
        unit.lessons.all { it.id in completed } -> UnitStatus.COMPLETED
        unlocked -> UnitStatus.ACTIVE
        else -> UnitStatus.LOCKED
    }
    UnitUi(
        id = unit.id,
        number = position + 1,
        title = unit.title,
        status = status,
        lessons = unit.lessons.map {
            LessonUi(
                id = it.id,
                title = it.title,
                subtitle = it.subtitle,
                xpReward = it.xpReward,
                estimatedMinutes = it.estimatedMinutes,
                status = LessonUnlock.status(it, unit, completed, unlocked),
            )
        },
    )
}
