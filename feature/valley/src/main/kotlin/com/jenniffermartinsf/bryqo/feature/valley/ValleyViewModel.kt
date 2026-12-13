package com.jenniffermartinsf.bryqo.feature.valley

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ValleyViewModel @Inject constructor(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
) : ViewModel() {
    val uiState: StateFlow<ValleyUiState?> = combine(contentRepository.units, progressRepository.userState) {
            units,
            user,
        ->
        valleyUiState(units, user)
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

data class NextLesson(val id: String, val title: String)

/**
 * A obra atual é a primeira unidade ainda não terminada: como as unidades liberam em ordem, a
 * primeira lição pendente dela é sempre a próxima que dá para abrir. Com tudo concluído, o vale
 * mostra a última obra pronta.
 */
internal fun valleyUiState(units: List<LearningUnit>, user: UserState): ValleyUiState {
    val completed = user.progress.completedLessonIds
    val unit = units.firstOrNull { unit -> unit.lessons.any { it.id !in completed } } ?: units.lastOrNull()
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
