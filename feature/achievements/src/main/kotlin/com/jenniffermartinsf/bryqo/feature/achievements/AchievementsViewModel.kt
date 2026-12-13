package com.jenniffermartinsf.bryqo.feature.achievements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jenniffermartinsf.bryqo.domain.model.Achievement
import com.jenniffermartinsf.bryqo.domain.model.Achievements
import com.jenniffermartinsf.bryqo.domain.model.Level
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AchievementsViewModel @Inject constructor(progressRepository: ProgressRepository, clock: Clock) : ViewModel() {
    val uiState: StateFlow<AchievementsUiState?> = progressRepository.userState
        .map { user -> achievementsUiState(user.progress, LocalDate.now(clock)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class AchievementsUiState(
    val level: Level,
    val xp: Int,
    val streakDays: Int,
    val completedLessons: Int,
    /** Os últimos [ACTIVITY_DAYS] dias, do mais antigo para hoje. */
    val activity: List<ActivityDay>,
    /** Conquistas desbloqueadas primeiro, depois as em andamento na ordem do catálogo. */
    val achievements: List<AchievementUi>,
) {
    companion object {
        const val ACTIVITY_DAYS = 35
    }
}

data class ActivityDay(val date: LocalDate, val active: Boolean, val isToday: Boolean)

data class AchievementUi(val achievement: Achievement, val earned: Boolean, val current: Int, val target: Int)

internal fun achievementsUiState(progress: UserProgress, today: LocalDate): AchievementsUiState {
    val activeDays = streakDays(progress, today)
    val activity = (AchievementsUiState.ACTIVITY_DAYS - 1 downTo 0).map { back ->
        val date = today.minusDays(back.toLong())
        ActivityDay(date, date in activeDays, back == 0)
    }
    val achievements = Achievements.all
        .map { achievement ->
            val (current, target) = progressOf(achievement.id, progress)
            AchievementUi(
                achievement,
                achievement.id in progress.earnedAchievementIds,
                current.coerceAtMost(target),
                target,
            )
        }
        .sortedByDescending { it.earned }
    return AchievementsUiState(
        level = Level.forXp(progress.xp),
        xp = progress.xp,
        streakDays = progress.streakDays,
        completedLessons = progress.completedLessonIds.size,
        activity = activity,
        achievements = achievements,
    )
}

/**
 * Dias de estudo que dá para afirmar: o app guarda a sequência e o último dia ativo, não um
 * histórico. Então são os dias da sequência atual, terminando no último dia de estudo.
 */
private fun streakDays(progress: UserProgress, today: LocalDate): Set<LocalDate> {
    val last = progress.lastActivityDate ?: return emptySet()
    if (progress.streakDays <= 0 || last.isAfter(today)) return emptySet()
    return (0 until progress.streakDays).map { last.minusDays(it.toLong()) }.toSet()
}

/** Quanto falta para cada conquista, com as mesmas metas de `GamificationRules.evaluateAchievements`. */
private fun progressOf(id: String, progress: UserProgress): Pair<Int, Int> {
    val lessons = progress.completedLessonIds.size
    return when (id) {
        "first_lesson" -> lessons to 1
        "lessons_5" -> lessons to 5
        "lessons_10" -> lessons to 10
        "streak_3" -> progress.streakDays to 3
        "streak_7" -> progress.streakDays to 7
        "xp_100" -> progress.xp to 100
        "xp_500" -> progress.xp to 500
        "perfect" -> progress.perfectLessonCount to 1
        "materials_5" -> progress.earnedMaterials.size to 5
        "level_3" -> Level.forXp(progress.xp).number to 3
        else -> 0 to 1
    }
}
