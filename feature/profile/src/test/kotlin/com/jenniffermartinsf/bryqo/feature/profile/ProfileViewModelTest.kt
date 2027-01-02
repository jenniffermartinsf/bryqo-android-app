package com.jenniffermartinsf.bryqo.feature.profile

import app.cash.turbine.test
import com.jenniffermartinsf.bryqo.core.testing.FakeAuthRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeCloudBackup
import com.jenniffermartinsf.bryqo.core.testing.FakePersonalDataExporter
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProfilePhotoRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReminderScheduler
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeSubscriptionRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import com.jenniffermartinsf.bryqo.domain.subscription.PlanPeriod
import com.jenniffermartinsf.bryqo.domain.subscription.SubscriptionStatus
import com.jenniffermartinsf.bryqo.domain.usecase.DeleteAccountUseCase
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val profile =
        OnboardingProfile("Jenni", "learning", "interviews", 10, Instant.parse("2026-11-20T12:00:00Z"))
    private val progress = FakeProgressRepository(
        UserState(
            profile = profile,
            progress = UserProgress(xp = 30, streakDays = 1, completedLessonIds = setOf("l1", "l2")),
        ),
    )
    private val photos = FakeProfilePhotoRepository()
    private val preferences = FakePreferencesRepository()
    private val scheduler = FakeReminderScheduler()
    private val auth = FakeAuthRepository()
    private val store = FakeSubscriptionRepository()
    private val exporter = FakePersonalDataExporter()
    private val clock = MutableClock.at("2026-12-13T10:00:00")

    private val reviews = FakeReviewRepository()
    private val cloud = FakeCloudBackup()

    private fun viewModel() = ProfileViewModel(
        progressRepository = progress,
        reviewRepository = reviews,
        cloudBackup = cloud,
        photoRepository = photos,
        preferencesRepository = preferences,
        reminderScheduler = scheduler,
        authRepository = auth,
        subscriptionRepository = store,
        deleteAccountUseCase = DeleteAccountUseCase(
            authRepository = auth,
            cloudBackup = cloud,
            progressRepository = progress,
            reviewRepository = reviews,
            practiceRepository = FakePracticeRepository(),
            photoRepository = photos,
            preferencesRepository = preferences,
            reminderScheduler = scheduler,
        ),
        dataExporter = exporter,
        clock = clock,
    )

    @Test
    fun `the copy is gathered before the person chooses where to save it`() = runTest {
        val viewModel = viewModel()
        viewModel.gatherExport()
        assertEquals(ExportStatus.READY, viewModel.exportStatus.value)
        viewModel.onExportPickerShown(opened = true)
        viewModel.saveExport("content://copia")
        assertEquals(mapOf("content://copia" to "{}"), exporter.saved)
        assertEquals(ExportStatus.SAVED, viewModel.exportStatus.value)
    }

    @Test
    fun `closing the window without choosing is not an error`() = runTest {
        val viewModel = viewModel()
        viewModel.gatherExport()
        viewModel.onExportPickerShown(opened = true)
        viewModel.saveExport(null)
        assertEquals(ExportStatus.IDLE, viewModel.exportStatus.value)
        assertTrue(exporter.saved.isEmpty())
    }

    @Test
    fun `without internet the copy is not made by halves`() = runTest {
        exporter.content = null
        val viewModel = viewModel()
        viewModel.gatherExport()
        assertEquals(ExportStatus.NETWORK, viewModel.exportStatus.value)
    }

    @Test
    fun `a device without a files app or a full folder explains that it could not save`() = runTest {
        val viewModel = viewModel()
        viewModel.gatherExport()
        viewModel.onExportPickerShown(opened = false)
        assertEquals(ExportStatus.ERROR, viewModel.exportStatus.value)
        exporter.canSave = false
        viewModel.saveExport("content://cheia")
        assertEquals(ExportStatus.ERROR, viewModel.exportStatus.value)
    }

    @Test
    fun `starting the reviews over clears the agenda and keeps lessons and XP`() = runTest {
        reviews.upsert(ReviewState(lessonId = "l1", lastReviewedAt = Instant.EPOCH, nextReviewAt = Instant.EPOCH))
        viewModel().resetReviews()
        assertTrue(reviews.state.value.isEmpty())
        assertTrue(cloud.reviewsDeleted)
        assertEquals(30, progress.state.value.progress.xp)
        assertEquals(setOf("l1", "l2"), progress.state.value.progress.completedLessonIds)
    }

    @Test
    fun `the header shows name, numbers and the month the learner started`() = runTest {
        val state = viewModel().uiState.filterNotNull().first()
        assertEquals("Jenni", state.displayName)
        assertEquals(YearMonth.of(2026, 11), state.memberSince)
        assertEquals(listOf(1, 30, 2), listOf(state.streakDays, state.xp, state.completedLessons))
        assertEquals("Aprendiz", state.level.name)
        assertNull(state.account)
    }

    @Test
    fun `the member since label adds the year only when it is not this year`() {
        assertEquals("novembro", memberSinceLabel(YearMonth.of(2026, 11), YearMonth.of(2026, 12)))
        assertEquals("março de 2025", memberSinceLabel(YearMonth.of(2025, 3), YearMonth.of(2026, 12)))
    }

    @Test
    fun `renaming trims the name and a blank name changes nothing`() = runTest {
        val viewModel = viewModel()
        viewModel.rename("  Jenniffer  ")
        assertEquals("Jenniffer", progress.state.value.profile?.displayName)
        viewModel.rename("   ")
        assertEquals("Jenniffer", progress.state.value.profile?.displayName)
    }

    @Test
    fun `a photo that cannot be read shows an error and the next one clears it`() = runTest {
        photos.unreadable += "content://broken"
        val viewModel = viewModel()
        viewModel.uiState.test {
            skipItems(1)
            viewModel.onPhotoPicked("content://broken")
            assertEquals(PhotoStatus.ERROR, expectMostRecentItem()?.photoStatus)
            viewModel.onPhotoPicked("content://ok")
            val state = expectMostRecentItem()
            assertEquals(PhotoStatus.IDLE, state?.photoStatus)
            assertEquals("content://ok", state?.photo?.path)
        }
    }

    @Test
    fun `closing the picker is not an error and the brix comes back on remove`() = runTest {
        val viewModel = viewModel()
        viewModel.onPhotoPicked("content://ok")
        viewModel.onPhotoPicked(null)
        viewModel.removePhoto()
        val state = viewModel.uiState.filterNotNull().first()
        assertEquals(PhotoStatus.IDLE, state.photoStatus)
        assertNull(state.photo)
    }

    @Test
    fun `the reminder is scheduled and cancelled with the switch`() = runTest {
        val viewModel = viewModel()
        viewModel.setReminderEnabled(true)
        assertTrue(preferences.reminderState.value)
        assertTrue(scheduler.scheduled)
        viewModel.setReminderEnabled(false)
        assertFalse(preferences.reminderState.value)
        assertFalse(scheduler.scheduled)
    }

    @Test
    fun `a denied permission keeps the reminder off and explains why`() = runTest {
        preferences.reminderState.value = true
        scheduler.scheduled = true
        val viewModel = viewModel()
        viewModel.onNotificationPermissionDenied()
        val state = viewModel.uiState.filterNotNull().first()
        assertFalse(state.reminderEnabled)
        assertTrue(state.reminderBlocked)
        assertFalse(scheduler.scheduled)
    }

    @Test
    fun `a connected account shows its e-mail`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true)
        val state = viewModel().uiState.filterNotNull().first()
        assertEquals("jenni@bryqo.app", state.account?.email)
    }

    @Test
    fun `signing out disconnects the account and keeps the progress`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true)
        val viewModel = viewModel()
        viewModel.uiState.filterNotNull().test {
            assertEquals("jenni@bryqo.app", awaitItem().account?.email)
            viewModel.signOut()
            val state = awaitItem()
            assertNull(state.account)
            assertEquals(30, state.xp)
        }
        assertEquals("signOut", auth.calls.last())
    }

    @Test
    fun `opening the profile asks the cloud whether the e-mail was confirmed`() = runTest {
        viewModel().uiState.filterNotNull().first()
        assertTrue("refresh" in auth.calls)
    }

    @Test
    fun `resending the confirmation link reports sent, too many and errors`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = false)
        val viewModel = viewModel()
        viewModel.uiState.filterNotNull().first()

        viewModel.resendVerification()
        assertEquals(VerificationStatus.SENT, viewModel.uiState.filterNotNull().first().verificationStatus)

        auth.result = AuthResult.Failure(AuthError.TOO_MANY_REQUESTS)
        viewModel.resendVerification()
        assertEquals(VerificationStatus.TOO_MANY, viewModel.uiState.filterNotNull().first().verificationStatus)

        auth.result = AuthResult.Failure(AuthError.NETWORK)
        viewModel.resendVerification()
        assertEquals(VerificationStatus.ERROR, viewModel.uiState.filterNotNull().first().verificationStatus)
        assertEquals(3, auth.calls.count { it == "verify" })
    }

    @Test
    fun `an identity that does not match explains why and deletes nothing`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true)
        val viewModel = viewModel()
        listOf(
            AuthError.INVALID_CREDENTIALS to DeletionStatus.WRONG_IDENTITY,
            AuthError.TOO_MANY_REQUESTS to DeletionStatus.TOO_MANY,
            AuthError.NETWORK to DeletionStatus.NETWORK,
            AuthError.CANCELLED to DeletionStatus.IDLE,
            AuthError.UNKNOWN to DeletionStatus.ERROR,
        ).forEach { (error, status) ->
            auth.result = AuthResult.Failure(error)
            viewModel.confirmIdentity("errada")
            assertEquals(AccountDeletion(isConfirmed = false, status), viewModel.deletion.value)
            viewModel.deleteAccount()
        }
        viewModel.clearDeletionError()
        assertEquals(AccountDeletion(), viewModel.deletion.value)
        assertFalse("delete" in auth.calls)
        assertEquals(30, progress.state.value.progress.xp)
    }

    @Test
    fun `deleting the account disconnects and clears the device`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true)
        val viewModel = viewModel()
        viewModel.confirmIdentity("senha")
        assertEquals(AccountDeletion(isConfirmed = true), viewModel.deletion.value)
        assertEquals(30, progress.state.value.progress.xp)
        viewModel.deleteAccount()
        assertNull(auth.accountState.value)
        assertEquals(UserState(), progress.state.value)
    }

    @Test
    fun `an old confirmation has to be made again`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true)
        val viewModel = viewModel()
        viewModel.confirmIdentity("senha")
        clock.advanceBy(Duration.ofMinutes(5))
        viewModel.deleteAccount()
        assertEquals(AccountDeletion(status = DeletionStatus.EXPIRED), viewModel.deletion.value)
        assertFalse("delete" in auth.calls)
    }

    @Test
    fun `a failed deletion keeps the confirmation, and closing the window drops it`() = runTest {
        auth.accountState.value = Account("uid-jenni", "jenni@bryqo.app", isEmailVerified = true)
        cloud.canDelete = false
        val viewModel = viewModel()
        viewModel.confirmIdentity("senha")
        viewModel.deleteAccount()
        assertEquals(AccountDeletion(isConfirmed = true, DeletionStatus.NOT_DELETED), viewModel.deletion.value)
        viewModel.cancelDeletion()
        assertEquals(AccountDeletion(), viewModel.deletion.value)
    }

    @Test
    fun `the subscription appears only while it is active`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.test {
            assertNull(expectMostRecentItem()?.subscription)
            val active = SubscriptionStatus.Active(PlanPeriod.ANNUAL, LocalDate.of(2027, 12, 22))
            store.state.value = active
            assertEquals(active, expectMostRecentItem()?.subscription)
            viewModel.manageSubscription()
            assertEquals(listOf("manage"), store.calls)
        }
    }

    @Test
    fun `the renewal date adds the year only when it is not this year`() {
        assertEquals("22 de dezembro de 2027", subscriptionDateLabel(LocalDate.of(2027, 12, 22), 2026))
        assertEquals("1º de março", subscriptionDateLabel(LocalDate.of(2026, 3, 1), 2026))
    }
}
