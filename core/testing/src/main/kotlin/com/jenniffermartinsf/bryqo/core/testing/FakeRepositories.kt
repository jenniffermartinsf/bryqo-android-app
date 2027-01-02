package com.jenniffermartinsf.bryqo.core.testing

import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.analytics.UsageAnalytics
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.auth.AuthRepository
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.auth.SignInMethod
import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.model.LearningObstacle
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.practice.PracticeAnswer
import com.jenniffermartinsf.bryqo.domain.practice.PracticeQuestion
import com.jenniffermartinsf.bryqo.domain.profile.PersonalDataExporter
import com.jenniffermartinsf.bryqo.domain.profile.PhotoSync
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhoto
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoCopy
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.reminder.ReminderScheduler
import com.jenniffermartinsf.bryqo.domain.repository.ChallengeRepository
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import com.jenniffermartinsf.bryqo.domain.repository.ContentRefreshResult
import com.jenniffermartinsf.bryqo.domain.repository.ContentRepository
import com.jenniffermartinsf.bryqo.domain.repository.LessonRecord
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.QuestionRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.Price
import com.jenniffermartinsf.bryqo.domain.subscription.PurchaseResult
import com.jenniffermartinsf.bryqo.domain.subscription.RestoreResult
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlan
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionPlans
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeContentRepository(units: List<LearningUnit> = TestContent.units) : ContentRepository {
    val state = MutableStateFlow(units)
    var refreshResult = ContentRefreshResult.UNCHANGED

    override val units: Flow<List<LearningUnit>> = state

    override suspend fun refresh(): ContentRefreshResult = refreshResult
}

class FakeProgressRepository(initial: UserState = UserState()) : ProgressRepository {
    val state = MutableStateFlow(initial)

    override val userState: Flow<UserState> = state

    override suspend fun update(transform: (UserState) -> UserState): UserState {
        state.update(transform)
        return state.value
    }
}

class FakeReviewRepository : ReviewRepository {
    val state = MutableStateFlow<Map<String, ReviewState>>(emptyMap())

    override val reviews: Flow<List<ReviewState>> = state.map { it.values.sortedBy(ReviewState::nextReviewAt) }

    override fun observeDueCount(at: Instant): Flow<Int> = state.map { map -> map.values.count { it.isDue(at) } }

    override suspend fun dueReviews(at: Instant): List<ReviewState> =
        state.value.values.filter { it.isDue(at) }.sortedBy(ReviewState::nextReviewAt)

    override suspend fun get(lessonId: String): ReviewState? = state.value[lessonId]

    override suspend fun upsert(review: ReviewState) = state.update { it + (review.lessonId to review) }

    override suspend fun deleteAll() = state.update { emptyMap() }
}

class FakeQuestionRepository(questions: List<PracticeQuestion> = TestContent.questions) : QuestionRepository {
    val state = MutableStateFlow(questions)

    override val questions: Flow<List<PracticeQuestion>> = state

    override suspend fun refresh(): ContentRefreshResult = ContentRefreshResult.UNCHANGED
}

class FakeChallengeRepository(challenges: List<Challenge> = emptyList()) : ChallengeRepository {
    val state = MutableStateFlow(challenges)

    override val challenges: Flow<List<Challenge>> = state

    override suspend fun refresh(): ContentRefreshResult = ContentRefreshResult.UNCHANGED
}

class FakePracticeRepository : PracticeRepository {
    val answersState = MutableStateFlow<List<PracticeAnswer>>(emptyList())
    val masteryState = MutableStateFlow<Map<String, MasteryLevel>>(emptyMap())
    val trainingsState = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())

    override val answers: Flow<List<PracticeAnswer>> = answersState
    override val mastery: Flow<Map<String, MasteryLevel>> = masteryState
    override val trainingsByDay: Flow<Map<LocalDate, Int>> = trainingsState

    val challengesState = MutableStateFlow<Map<String, ChallengeProgress>>(emptyMap())

    override val challenges: Flow<Map<String, ChallengeProgress>> = challengesState

    override suspend fun saveChallenge(progress: ChallengeProgress) =
        challengesState.update { it + (progress.challengeId to progress) }

    override suspend fun addAnswer(answer: PracticeAnswer) = answersState.update { it + answer }

    override suspend fun setMastery(levels: Map<String, MasteryLevel>) = masteryState.update { it + levels }

    override suspend fun addTraining(day: LocalDate): Int {
        trainingsState.update { it + (day to (it[day] ?: 0) + 1) }
        return trainingsState.value.getValue(day)
    }

    override suspend fun deleteAll() {
        answersState.value = emptyList()
        masteryState.value = emptyMap()
        trainingsState.value = emptyMap()
        challengesState.value = emptyMap()
    }
}

class FakePreferencesRepository : PreferencesRepository {
    val ageState = MutableStateFlow(AgeCheck.PENDING)

    override val ageCheck: Flow<AgeCheck> = ageState

    override suspend fun setAgeCheck(check: AgeCheck) {
        ageState.value = check
    }

    val reminderState = MutableStateFlow(false)

    override val dailyReminderEnabled: Flow<Boolean> = reminderState

    override suspend fun setDailyReminderEnabled(enabled: Boolean) {
        reminderState.value = enabled
    }

    val reminderOfferedState = MutableStateFlow(false)

    override val reminderOffered: Flow<Boolean> = reminderOfferedState

    override suspend fun setReminderOffered(offered: Boolean) {
        reminderOfferedState.value = offered
    }

    val syncedAccount = MutableStateFlow<String?>(null)

    override val syncedAccountId: Flow<String?> = syncedAccount

    override suspend fun setSyncedAccountId(uid: String?) {
        syncedAccount.value = uid
    }

    val seenPolicy = MutableStateFlow<String?>(null)

    override val seenPolicyVersion: Flow<String?> = seenPolicy

    override suspend fun setSeenPolicyVersion(version: String) {
        seenPolicy.value = version
    }

    val obstacle = MutableStateFlow<LearningObstacle?>(null)

    override val learningObstacle: Flow<LearningObstacle?> = obstacle

    override suspend fun setLearningObstacle(obstacle: LearningObstacle?) {
        this.obstacle.value = obstacle
    }

    val lastMethod = MutableStateFlow<SignInMethod?>(null)

    override val lastSignInMethod: Flow<SignInMethod?> = lastMethod

    override suspend fun setLastSignInMethod(method: SignInMethod) {
        lastMethod.value = method
    }

    val selectedTrack = MutableStateFlow<String?>(null)

    override val selectedTrackId: Flow<String?> = selectedTrack

    override suspend fun setSelectedTrackId(id: String) {
        selectedTrack.value = id
    }
}

class FakeCloudBackup : CloudBackup {
    var loadResult: CloudLoadResult = CloudLoadResult.Unavailable
    val saved = mutableListOf<UserState>()
    val lessonProgress = mutableListOf<Pair<String, Int>>()

    /** O que acontece no aparelho enquanto o backup é baixado. */
    var onLoad: suspend () -> Unit = {}

    override suspend fun load(): CloudLoadResult {
        onLoad()
        return loadResult
    }

    var acceptsPhotos = true

    /** As fotos que o servidor aceitou, com a conta; `null` é uma foto apagada. */
    val photos = mutableListOf<Pair<String, String?>>()

    override suspend fun savePhoto(image: ByteArray?, uid: String): Boolean {
        if (acceptsPhotos) photos += uid to image?.decodeToString()
        return acceptsPhotos
    }

    /** O que a sincronização gravou depois de juntar os dois lados. */
    val reconciled = mutableListOf<UserState>()

    override suspend fun save(state: UserState) {
        saved += state
    }

    val reconciledReviews = mutableListOf<List<ReviewState>>()

    val reconciledMastery = mutableListOf<Map<String, MasteryLevel>>()

    override suspend fun saveReconciled(
        state: UserState,
        reviews: List<ReviewState>,
        mastery: Map<String, MasteryLevel>,
        solvedChallengeIds: Set<String>,
    ) {
        reconciled += state
        reconciledChallenges += solvedChallengeIds
        reconciledMastery += mastery
        reconciledReviews += reviews
    }

    val reconciledChallenges = mutableListOf<Set<String>>()

    val savedChallenges = mutableListOf<Set<String>>()

    override suspend fun saveSolvedChallenges(ids: Set<String>) {
        savedChallenges += ids
    }

    val savedReviews = mutableListOf<List<ReviewState>>()

    override suspend fun saveReviews(reviews: List<ReviewState>) {
        savedReviews += reviews
    }

    var reviewsDeleted = false

    override suspend fun deleteReviews() {
        reviewsDeleted = true
    }

    val savedMastery = mutableListOf<Map<String, MasteryLevel>>()

    override suspend fun saveMastery(mastery: Map<String, MasteryLevel>) {
        savedMastery += mastery
    }

    override suspend fun saveLessonProgress(lessonId: String, mistakes: Int) {
        lessonProgress += lessonId to mistakes
    }

    override suspend fun loadLessonRecords(): List<LessonRecord>? =
        lessonProgress.map { (id, mistakes) -> LessonRecord(id, null, mistakes) }

    var canDelete = true
    var deleted = false

    override suspend fun deleteAll(): Boolean {
        deleted = canDelete
        return canDelete
    }
}

/** Conta de mentira: responde [result] e guarda as chamadas para o teste conferir. */
class FakeAuthRepository(var result: AuthResult = AuthResult.Success) : AuthRepository {
    val calls = mutableListOf<String>()
    val accountState = MutableStateFlow<Account?>(null)

    override val account: Flow<Account?> = accountState

    override suspend fun signInWithEmail(email: String, password: String): AuthResult {
        calls += "signIn:$email"
        return result
    }

    override suspend fun signUpWithEmail(name: String, email: String, password: String): AuthResult {
        calls += "signUp:$name:$email"
        return result
    }

    override suspend fun signInWithGoogle(): AuthResult {
        calls += "google"
        return result
    }

    override suspend fun sendPasswordReset(email: String): AuthResult {
        calls += "reset:$email"
        return result
    }

    override suspend fun sendEmailVerification(): AuthResult {
        calls += "verify"
        return result
    }

    override suspend fun refreshAccount() {
        calls += "refresh"
    }

    override suspend fun signOut() {
        calls += "signOut"
        accountState.value = null
    }

    override suspend fun reauthenticate(password: String?): AuthResult {
        calls += "reauthenticate:${password ?: "google"}"
        return result
    }

    /** Separado de [result]: a senha pode conferir e a exclusão falhar mesmo assim. */
    var deleteResult: AuthResult = AuthResult.Success

    override suspend fun deleteAccount(): AuthResult {
        calls += "delete"
        if (deleteResult is AuthResult.Success) accountState.value = null
        return deleteResult
    }
}

/** Cópia de mentira: responde [result] e guarda para onde iria o arquivo. */
class FakePersonalDataExporter(var content: String? = "{}", var canSave: Boolean = true) : PersonalDataExporter {
    val saved = mutableMapOf<String, String>()

    override suspend fun gather(): String? = content

    override suspend fun save(uri: String, content: String): Boolean {
        if (canSave) saved[uri] = content
        return canSave
    }
}

/** Foto de mentira: [save] aceita qualquer uri, menos as que estão em [unreadable]. */
class FakeProfilePhotoRepository : ProfilePhotoRepository {
    val state = MutableStateFlow<ProfilePhoto?>(null)
    val unreadable = mutableSetOf<String>()

    override val photo: Flow<ProfilePhoto?> = state

    override suspend fun save(uri: String): Boolean {
        if (uri in unreadable) return false
        change(uri.toByteArray(), PhotoSync.ChangedHere)
        return true
    }

    var image: ByteArray? = null
    var sync: PhotoSync = PhotoSync.Unknown
    private var revision = 0

    private fun change(image: ByteArray?, sync: PhotoSync) {
        revision++
        this.sync = sync
        show(image)
    }

    private fun show(image: ByteArray?) {
        this.image = image
        state.value = image?.let { ProfilePhoto(it.decodeToString(), (state.value?.version ?: 0) + 1) }
    }

    override suspend fun remove() = change(null, PhotoSync.ChangedHere)

    override suspend fun erase() = change(null, PhotoSync.Unknown)

    override suspend fun copy() = ProfilePhotoCopy(image, sync, revision)

    override suspend fun adopt(image: ByteArray?, uid: String, revision: Int) {
        if (revision != this.revision || image?.decodeToString() in unreadable) return
        if (!image.contentEquals(this.image)) show(image)
        sync = PhotoSync.InAccount(uid)
    }

    override suspend fun markSynced(uid: String, revision: Int) {
        if (revision == this.revision) sync = PhotoSync.InAccount(uid)
    }
}

/** Guarda se o lembrete está agendado. */
class FakeReminderScheduler : ReminderScheduler {
    var scheduled = false

    override fun schedule() {
        scheduled = true
    }

    override fun cancel() {
        scheduled = false
    }
}

/** Loja de mentira: responde o que o teste mandar, sem mudar o [state] sozinha. */
class FakeSubscriptionRepository(initial: SubscriptionStatus = SubscriptionStatus.Inactive()) :
    SubscriptionRepository {
    val state = MutableStateFlow(initial)
    var plans: SubscriptionPlans? = SubscriptionPlans(
        annual = SubscriptionPlan(PlanPeriod.ANNUAL, Price(BigDecimal("99.90"), "BRL")),
        monthly = SubscriptionPlan(PlanPeriod.MONTHLY, Price(BigDecimal("19.90"), "BRL")),
    )
    var purchaseResult = PurchaseResult.PURCHASED
    var restoreResult = RestoreResult.NOTHING_TO_RESTORE
    val calls = mutableListOf<String>()

    override val status: Flow<SubscriptionStatus> = state

    override suspend fun loadPlans(): SubscriptionPlans? {
        calls += "plans"
        return plans
    }

    override suspend fun purchase(period: PlanPeriod): PurchaseResult {
        calls += "purchase:$period"
        return purchaseResult
    }

    override suspend fun restore(): RestoreResult {
        calls += "restore"
        return restoreResult
    }

    override fun openManagement() {
        calls += "manage"
    }
}

/** Guarda cada evento como texto, na ordem em que chegou. */
class FakeUsageAnalytics : UsageAnalytics {
    val events = mutableListOf<String>()

    override fun lessonStarted(lessonId: String) {
        events += "lesson_start:$lessonId"
    }

    override fun lessonCompleted(lessonId: String, xpEarned: Int, perfect: Boolean) {
        events += "lesson_complete:$lessonId:$xpEarned:$perfect"
    }

    override fun exerciseAnswered(lessonId: String, stepId: String, correct: Boolean) {
        events += "exercise_answered:$lessonId:$stepId:$correct"
    }

    override fun streakMilestone(days: Int) {
        events += "streak_milestone:$days"
    }

    override fun paywallViewed() {
        events += "paywall_view"
    }

    override fun onboardingStepViewed(number: Int, name: String) {
        events += "onboarding_step:$number:$name"
    }
}
