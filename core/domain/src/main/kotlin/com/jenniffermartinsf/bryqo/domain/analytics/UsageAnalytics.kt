package com.jenniffermartinsf.bryqo.domain.analytics

/**
 * Como o app é usado, com os mesmos eventos do iOS. Só ids de conteúdo e números: nunca nome,
 * e-mail, texto escrito pela pessoa nem o id da conta.
 */
interface UsageAnalytics {
    fun lessonStarted(lessonId: String)

    fun lessonCompleted(lessonId: String, xpEarned: Int, perfect: Boolean)

    fun exerciseAnswered(lessonId: String, stepId: String, correct: Boolean)

    fun streakMilestone(days: Int)

    fun paywallViewed()

    /** Um passo do onboarding apareceu pela primeira vez: mostra onde as pessoas desistem. */
    fun onboardingStepViewed(number: Int, name: String)
}
