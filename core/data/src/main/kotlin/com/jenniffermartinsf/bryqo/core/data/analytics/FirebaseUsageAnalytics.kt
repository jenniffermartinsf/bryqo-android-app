package com.jenniffermartinsf.bryqo.core.data.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import javax.inject.Inject

/** Os nomes dos eventos e dos parâmetros são os do iOS, para os dois apps somarem no mesmo painel. */
class FirebaseUsageAnalytics @Inject constructor(private val analytics: FirebaseAnalytics) : UsageAnalytics {
    override fun lessonStarted(lessonId: String) = log("lesson_start") {
        putString("lesson_id", lessonId)
    }

    override fun lessonCompleted(lessonId: String, xpEarned: Int, perfect: Boolean) = log("lesson_complete") {
        putString("lesson_id", lessonId)
        putLong("xp_earned", xpEarned.toLong())
        putLong("perfect", if (perfect) 1 else 0)
    }

    override fun exerciseAnswered(lessonId: String, stepId: String, correct: Boolean) = log("exercise_answered") {
        putString("lesson_id", lessonId)
        putString("step_id", stepId)
        putLong("correct", if (correct) 1 else 0)
    }

    override fun streakMilestone(days: Int) = log("streak_milestone") {
        putLong("days", days.toLong())
    }

    override fun paywallViewed() = log("paywall_view") {}

    override fun onboardingStepViewed(number: Int, name: String) = log("onboarding_step") {
        putLong("step_number", number.toLong())
        putString("step_name", name)
    }

    private fun log(event: String, parameters: Bundle.() -> Unit) =
        analytics.logEvent(event, Bundle().apply(parameters))
}
