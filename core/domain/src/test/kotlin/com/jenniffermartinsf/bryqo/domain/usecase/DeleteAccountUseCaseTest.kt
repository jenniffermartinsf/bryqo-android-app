package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.core.testing.FakeAuthRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeCloudBackup
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProfilePhotoRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReminderScheduler
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.auth.AuthError
import com.jenniffermartinsf.bryqo.domain.auth.AuthResult
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteAccountUseCaseTest {
    private val auth = FakeAuthRepository().apply {
        accountState.value = Account("a", "a@bryqo.app", isEmailVerified = true)
    }
    private val cloud = FakeCloudBackup()
    private val progress = FakeProgressRepository(UserState(progress = UserProgress(xp = 100)))
    private val reviews = FakeReviewRepository()
    private val practice = FakePracticeRepository()
    private val photos = FakeProfilePhotoRepository()
    private val preferences = FakePreferencesRepository().apply {
        syncedAccount.value = "a"
        reminderState.value = true
        reminderOfferedState.value = true
        ageState.value = AgeCheck.ADULT
    }
    private val scheduler = FakeReminderScheduler().apply { scheduled = true }
    private val delete =
        DeleteAccountUseCase(auth, cloud, progress, reviews, practice, photos, preferences, scheduler)

    private suspend fun fillDevice() {
        reviews.upsert(ReviewState(lessonId = "l1", lastReviewedAt = Instant.EPOCH, nextReviewAt = Instant.EPOCH))
        practice.setMastery(mapOf("l1" to MasteryLevel.UNDERSTAND))
        photos.save("content://foto")
    }

    private fun assertDeviceUntouched() {
        assertEquals(100, progress.state.value.progress.xp)
        assertEquals(1, reviews.state.value.size)
        assertEquals(1, practice.masteryState.value.size)
        assertNotNull(photos.state.value)
        assertEquals("a", preferences.syncedAccount.value)
        assertEquals(AgeCheck.ADULT, preferences.ageState.value)
        assertTrue(scheduler.scheduled)
    }

    @Test
    fun `nothing of the account is left in the cloud or on the device`() = runTest {
        fillDevice()
        assertEquals(AuthResult.Success, delete.confirmIdentity("senha"))
        assertDeviceUntouched()
        assertEquals(AuthResult.Success, delete())
        assertEquals(listOf("reauthenticate:senha", "delete"), auth.calls)
        assertTrue(cloud.deleted)
        assertNull(auth.accountState.value)
        assertEquals(UserState(), progress.state.value)
        assertTrue(reviews.state.value.isEmpty())
        assertTrue(practice.masteryState.value.isEmpty())
        assertNull(photos.state.value)
        assertNull(preferences.syncedAccount.value)
        assertEquals(AgeCheck.PENDING, preferences.ageState.value)
        assertFalse(preferences.reminderState.value)
        assertFalse(preferences.reminderOfferedState.value)
        assertFalse(scheduler.scheduled)
    }

    @Test
    fun `a wrong password deletes nothing`() = runTest {
        fillDevice()
        auth.result = AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        assertEquals(auth.result, delete.confirmIdentity("errada"))
        assertFalse(cloud.deleted)
        assertFalse("delete" in auth.calls)
        assertDeviceUntouched()
    }

    @Test
    fun `the login stays while the backup could not be deleted`() = runTest {
        fillDevice()
        cloud.canDelete = false
        assertEquals(AuthResult.Failure(AuthError.NETWORK), delete())
        assertFalse("delete" in auth.calls)
        assertDeviceUntouched()
    }

    @Test
    fun `the device keeps the progress when the login could not be deleted`() = runTest {
        fillDevice()
        auth.deleteResult = AuthResult.Failure(AuthError.NETWORK)
        assertEquals(auth.deleteResult, delete())
        assertDeviceUntouched()
    }
}
