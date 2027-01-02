package com.jenniffermartinsf.bryqo.core.data.profile

import android.content.Context
import androidx.core.net.toUri
import com.google.firebase.auth.FirebaseAuth
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.profile.PersonalDataExporter
import com.jenniffermartinsf.bryqo.domain.profile.PhotoSync
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import com.jenniffermartinsf.bryqo.domain.repository.CloudBackup
import com.jenniffermartinsf.bryqo.domain.repository.PracticeRepository
import com.jenniffermartinsf.bryqo.domain.repository.PreferencesRepository
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionRepository
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.time.Clock
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class JsonPersonalDataExporter @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val auth: FirebaseAuth,
    private val cloudBackup: CloudBackup,
    private val progressRepository: ProgressRepository,
    private val reviewRepository: ReviewRepository,
    private val practiceRepository: PracticeRepository,
    private val preferencesRepository: PreferencesRepository,
    private val photoRepository: ProfilePhotoRepository,
    private val subscriptionRepository: SubscriptionRepository,
    private val clock: Clock,
    @param:Dispatcher(BryqoDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : PersonalDataExporter {
    override suspend fun gather(): String? {
        val login = login()
        val lessons = if (login == null) {
            emptyList()
        } else {
            cloudBackup.loadLessonRecords() ?: return null
        }
        val photo = photoRepository.copy()
        return PersonalData(
            exportedAt = clock.instant(),
            login = login,
            user = progressRepository.userState.first(),
            lessons = lessons,
            reviews = reviewRepository.reviews.first(),
            mastery = practiceRepository.mastery.first(),
            answers = practiceRepository.answers.first(),
            trainings = practiceRepository.trainingsByDay.first(),
            challenges = practiceRepository.challenges.first().values,
            subscription = subscriptionRepository.status.first() as? SubscriptionStatus.Active,
            obstacle = preferencesRepository.learningObstacle.first()?.key,
            reminderEnabled = preferencesRepository.dailyReminderEnabled.first(),
            hasPhoto = photo.image != null,
            isPhotoInAccount = photo.image != null && login != null && photo.sync == PhotoSync.InAccount(login.uid),
        ).toJson()
    }

    private fun login(): LoginData? = auth.currentUser?.let { user ->
        LoginData(
            uid = user.uid,
            email = user.email,
            name = user.displayName,
            photoUrl = user.photoUrl?.toString(),
            createdAt = user.metadata?.creationTimestamp?.let(Instant::ofEpochMilli),
            lastSignInAt = user.metadata?.lastSignInTimestamp?.let(Instant::ofEpochMilli),
        )
    }

    override suspend fun save(uri: String, content: String): Boolean = withContext(ioDispatcher) {
        try {
            // "wt": por cima de uma cópia antiga maior, não sobra o fim dela.
            context.contentResolver.openOutputStream(uri.toUri(), "wt")?.use { it.write(content.toByteArray()) } != null
        } catch (_: IOException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
