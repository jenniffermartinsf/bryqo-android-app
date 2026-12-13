package com.jenniffermartinsf.bryqo.core.data.database.model

import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.review.ReviewState

fun UserStateEntity.toDomain(): UserState {
    val profile = if (displayName != null && experience != null && goal != null && accountCreatedAt != null) {
        OnboardingProfile(displayName, experience, goal, dailyGoalMinutes ?: 10, accountCreatedAt)
    } else {
        null
    }
    return UserState(
        profile = profile,
        progress = UserProgress(
            completedLessonIds = completedLessonIds,
            xp = xp,
            streakDays = streakDays,
            earnedMaterials = earnedMaterials,
            hearts = hearts,
            lastActivityDate = lastActivityDate,
            earnedAchievementIds = earnedAchievementIds,
            perfectLessonCount = perfectLessonCount,
            streakFreezeCount = streakFreezeCount,
            dailyMinutesStudied = dailyMinutesStudied,
            dailyXpEarned = dailyXpEarned,
            heartsUpdatedAt = heartsUpdatedAt,
            activityDates = activityDates,
            xpByDate = xpByDate,
        ),
    )
}

fun UserState.toEntity(): UserStateEntity = UserStateEntity(
    displayName = profile?.displayName,
    experience = profile?.experience,
    goal = profile?.goal,
    dailyGoalMinutes = profile?.dailyGoalMinutes,
    accountCreatedAt = profile?.accountCreatedAt,
    completedLessonIds = progress.completedLessonIds,
    xp = progress.xp,
    streakDays = progress.streakDays,
    earnedMaterials = progress.earnedMaterials,
    hearts = progress.hearts,
    heartsUpdatedAt = progress.heartsUpdatedAt,
    lastActivityDate = progress.lastActivityDate,
    earnedAchievementIds = progress.earnedAchievementIds,
    perfectLessonCount = progress.perfectLessonCount,
    streakFreezeCount = progress.streakFreezeCount,
    dailyMinutesStudied = progress.dailyMinutesStudied,
    dailyXpEarned = progress.dailyXpEarned,
    activityDates = progress.activityDates,
    xpByDate = progress.xpByDate,
)

fun LessonReviewEntity.toDomain() = ReviewState(
    lessonId = lessonId,
    repetitions = repetitions,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    lastReviewedAt = lastReviewedAt,
    nextReviewAt = nextReviewAt,
)

fun ReviewState.toEntity() = LessonReviewEntity(
    lessonId = lessonId,
    repetitions = repetitions,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    lastReviewedAt = lastReviewedAt,
    nextReviewAt = nextReviewAt,
)
