package com.jenniffermartinsf.bryqo.core.data.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

/** Perfil e progresso: uma linha só, com id fixo. */
@Entity(tableName = "user_state")
data class UserStateEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    // Perfil (nulo até o onboarding terminar)
    val displayName: String?,
    val experience: String?,
    val goal: String?,
    val dailyGoalMinutes: Int?,
    val accountCreatedAt: Instant?,
    // Progresso
    val completedLessonIds: Set<String>,
    val xp: Int,
    val streakDays: Int,
    val earnedMaterials: List<String>,
    val hearts: Int,
    val heartsUpdatedAt: Instant,
    val lastActivityDate: LocalDate?,
    val earnedAchievementIds: Set<String>,
    val perfectLessonCount: Int,
    val streakFreezeCount: Int,
    val dailyMinutesStudied: Int,
    val dailyXpEarned: Int,
    // Histórico de dias de estudo (versão 2)
    @ColumnInfo(defaultValue = "[]") val activityDates: Set<LocalDate>,
    // XP de cada dia, para o ranking semanal (versão 3)
    @ColumnInfo(defaultValue = "{}") val xpByDate: Map<LocalDate, Int>,
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}
