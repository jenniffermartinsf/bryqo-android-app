package com.jenniffermartinsf.bryqo.domain.usecase

import com.jenniffermartinsf.bryqo.core.testing.FakeAuthRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeCloudBackup
import com.jenniffermartinsf.bryqo.core.testing.FakePracticeRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProfilePhotoRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeReviewRepository
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeProgress
import com.jenniffermartinsf.bryqo.domain.model.OnboardingProfile
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import com.jenniffermartinsf.bryqo.domain.practice.MasteryLevel
import com.jenniffermartinsf.bryqo.domain.privacy.PrivacyPolicy
import com.jenniffermartinsf.bryqo.domain.profile.PhotoSync
import com.jenniffermartinsf.bryqo.domain.repository.CloudLoadResult
import com.jenniffermartinsf.bryqo.domain.review.ReviewState
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncProgressUseCaseTest {
    private val profile =
        OnboardingProfile("Jenni", "learning", "interviews", 10, Instant.parse("2026-11-20T12:00:00Z"))
    private val auth = FakeAuthRepository()
    private val progress = FakeProgressRepository(
        UserState(profile = profile, progress = UserProgress(xp = 100, completedLessonIds = setOf("l1"))),
    )
    private val reviews = FakeReviewRepository()
    private val practice = FakePracticeRepository()
    private val preferences = FakePreferencesRepository().apply { seenPolicy.value = PrivacyPolicy.CURRENT_VERSION }
    private val photo = FakeProfilePhotoRepository()
    private val cloud = FakeCloudBackup()
    private val syncPhoto = SyncProfilePhotoUseCase(photo, preferences, cloud)
    private val sync = SyncProgressUseCase(
        authRepository = auth,
        progressRepository = progress,
        reviewRepository = reviews,
        practiceRepository = practice,
        preferencesRepository = preferences,
        photoRepository = photo,
        syncPhoto = syncPhoto,
        cloudBackup = cloud,
        clock = MutableClock.at("2026-12-15T10:00:00"),
    )

    private fun signIn(uid: String) {
        auth.accountState.value = Account(uid, "$uid@bryqo.app", isEmailVerified = true)
    }

    private fun remote(xp: Int, lessons: Set<String>, name: String? = "Nuvem") = CloudLoadResult.Found(
        UserState(
            profile = name?.let { profile.copy(displayName = it) },
            progress = UserProgress(xp = xp, completedLessonIds = lessons),
        ),
    )

    @Test
    fun `without an account nothing is read or written`() = runTest {
        assertEquals(SyncResult.SIGNED_OUT, sync())
        assertTrue(cloud.reconciled.isEmpty())
    }

    @Test
    fun `an unreachable cloud changes nothing and writes nothing`() = runTest {
        signIn("a")
        cloud.loadResult = CloudLoadResult.Unavailable
        assertEquals(SyncResult.UNAVAILABLE, sync())
        assertEquals(100, progress.state.value.progress.xp)
        assertTrue(cloud.reconciled.isEmpty())
        assertEquals(null, preferences.syncedAccount.value)
    }

    @Test
    fun `the same account adds both sides and becomes the owner`() = runTest {
        signIn("a")
        cloud.loadResult = remote(xp = 250, lessons = setOf("l2"))
        assertEquals(SyncResult.SYNCED, sync())
        val merged = progress.state.value
        assertEquals(250, merged.progress.xp)
        assertEquals(setOf("l1", "l2"), merged.progress.completedLessonIds)
        // O nome do aparelho vale mais que o da nuvem.
        assertEquals("Jenni", merged.profile?.displayName)
        assertEquals(listOf(merged), cloud.reconciled)
        assertEquals("a", preferences.syncedAccount.value)
    }

    @Test
    fun `a first backup uploads what the device has`() = runTest {
        signIn("a")
        cloud.loadResult = CloudLoadResult.NotFound
        sync()
        assertEquals(100, cloud.reconciled.single().progress.xp)
    }

    @Test
    fun `another account never receives the progress of who signed out`() = runTest {
        preferences.syncedAccount.value = "a"
        reviews.upsert(ReviewState(lessonId = "l1", lastReviewedAt = Instant.EPOCH, nextReviewAt = Instant.EPOCH))
        signIn("b")
        cloud.loadResult = remote(xp = 30, lessons = setOf("l9"), name = "Bia")
        sync()
        val state = progress.state.value
        assertEquals(30, state.progress.xp)
        assertEquals(setOf("l9"), state.progress.completedLessonIds)
        assertEquals("Bia", state.profile?.displayName)
        assertTrue(reviews.state.value.isEmpty())
        assertEquals("b", preferences.syncedAccount.value)
    }

    @Test
    fun `another account without a backup starts from zero and keeps the device profile`() = runTest {
        preferences.syncedAccount.value = "a"
        signIn("b")
        cloud.loadResult = CloudLoadResult.NotFound
        sync()
        val state = progress.state.value
        assertEquals(0, state.progress.xp)
        assertTrue(state.progress.completedLessonIds.isEmpty())
        assertEquals("Jenni", state.profile?.displayName)
    }

    @Test
    fun `the photo stays with its owner and never shows up in another account`() = runTest {
        photo.save("content://foto")
        signIn("a")
        cloud.loadResult = CloudLoadResult.NotFound
        sync()
        assertEquals("content://foto", photo.state.value?.path)

        signIn("b")
        sync()
        assertEquals(null, photo.state.value)
        assertEquals(listOf<Pair<String, String?>>("a" to "content://foto"), cloud.photos)
    }

    @Test
    fun `a photo the previous account never managed to send does not go to the next one`() = runTest {
        signIn("a")
        cloud.loadResult = CloudLoadResult.NotFound
        sync()
        cloud.acceptsPhotos = false
        photo.save("content://foto")
        syncPhoto.upload("a")

        signIn("b")
        cloud.acceptsPhotos = true
        sync()
        assertEquals(null, photo.state.value)
        assertTrue(cloud.photos.isEmpty())
    }

    private suspend fun syncWithPhoto(image: String?) {
        cloud.loadResult = CloudLoadResult.Found(UserState(), photo = image?.toByteArray())
        sync()
    }

    @Test
    fun `a new phone with the same account gets the photo back`() = runTest {
        signIn("a")
        syncWithPhoto("foto")
        assertEquals("foto", photo.state.value?.path)
        assertTrue(cloud.photos.isEmpty())
    }

    @Test
    fun `a photo picked offline wins and is sent again until the server accepts it`() = runTest {
        signIn("a")
        cloud.acceptsPhotos = false
        syncWithPhoto("antiga")
        photo.save("nova")
        syncWithPhoto("antiga")
        assertEquals("nova", photo.state.value?.path)

        cloud.acceptsPhotos = true
        syncWithPhoto("antiga")
        syncWithPhoto("nova")
        assertEquals("nova", photo.state.value?.path)
        assertEquals(listOf<Pair<String, String?>>("a" to "nova"), cloud.photos)
    }

    @Test
    fun `a photo from before the account kept them is sent once`() = runTest {
        photo.save("antiga")
        photo.sync = PhotoSync.Unknown
        signIn("a")
        syncWithPhoto(null)
        syncWithPhoto("antiga")
        assertEquals(listOf<Pair<String, String?>>("a" to "antiga"), cloud.photos)
        assertEquals("antiga", photo.state.value?.path)
    }

    @Test
    fun `no photo leaves the device before the person sees the policy that allows it`() = runTest {
        preferences.seenPolicy.value = "2026-12-30"
        photo.save("foto")
        signIn("a")
        syncWithPhoto(null)
        assertTrue(cloud.photos.isEmpty())
        assertEquals("foto", photo.state.value?.path)

        preferences.seenPolicy.value = PrivacyPolicy.CURRENT_VERSION
        syncPhoto.upload("a")
        assertEquals(listOf<Pair<String, String?>>("a" to "foto"), cloud.photos)
    }

    @Test
    fun `changed or removed on another phone it changes here too`() = runTest {
        signIn("a")
        syncWithPhoto("primeira")
        syncWithPhoto("segunda")
        assertEquals("segunda", photo.state.value?.path)
        syncWithPhoto(null)
        assertEquals(null, photo.state.value)
        assertTrue(cloud.photos.isEmpty())
    }

    @Test
    fun `going back to the Brix removes the photo from the account`() = runTest {
        signIn("a")
        syncWithPhoto("foto")
        photo.remove()
        syncWithPhoto("foto")
        assertEquals(null, photo.state.value)
        assertEquals(listOf<Pair<String, String?>>("a" to null), cloud.photos)
    }

    @Test
    fun `a photo picked during the download is not replaced by the older one`() = runTest {
        signIn("a")
        syncWithPhoto("antiga")
        cloud.onLoad = { photo.save("nova") }
        syncWithPhoto("antiga")
        assertEquals("nova", photo.state.value?.path)
        assertEquals("a" to "nova", cloud.photos.last())
    }

    @Test
    fun `a broken photo in the account does not take away the good one`() = runTest {
        signIn("a")
        syncWithPhoto("boa")
        photo.unreadable += "quebrada"
        syncWithPhoto("quebrada")
        assertEquals("boa", photo.state.value?.path)
    }

    private fun review(lesson: String, reviewed: String, interval: Int) = ReviewState(
        lessonId = lesson,
        intervalDays = interval,
        lastReviewedAt = Instant.parse(reviewed),
        nextReviewAt = Instant.parse(reviewed).plusSeconds(interval * 86_400L),
    )

    @Test
    fun `for each lesson the latest review wins on both sides`() = runTest {
        signIn("a")
        val localNewer = review("l1", "2026-12-14T10:00:00Z", 6)
        val remoteNewer = review("l2", "2026-12-14T10:00:00Z", 15)
        val onlyRemote = review("l3", "2026-12-10T10:00:00Z", 1)
        reviews.upsert(localNewer)
        reviews.upsert(review("l2", "2026-12-12T10:00:00Z", 1))
        cloud.loadResult = CloudLoadResult.Found(
            UserState(),
            listOf(review("l1", "2026-12-11T10:00:00Z", 1), remoteNewer, onlyRemote),
        )
        sync()
        val expected = setOf(localNewer, remoteNewer, onlyRemote)
        assertEquals(expected, reviews.state.value.values.toSet())
        assertEquals(expected, cloud.reconciledReviews.single().toSet())
    }

    @Test
    fun `another account brings its own reviews and not the previous ones`() = runTest {
        preferences.syncedAccount.value = "a"
        reviews.upsert(review("l1", "2026-12-14T10:00:00Z", 6))
        signIn("b")
        val hers = review("l9", "2026-12-01T10:00:00Z", 3)
        cloud.loadResult = CloudLoadResult.Found(UserState(), listOf(hers))
        sync()
        assertEquals(listOf(hers), reviews.state.value.values.toList())
        assertEquals(listOf(hers), cloud.reconciledReviews.single())
    }

    @Test
    fun `mastery keeps the highest level of both sides`() = runTest {
        signIn("a")
        practice.setMastery(mapOf("l1" to MasteryLevel.APPLY))
        cloud.loadResult = remote(xp = 10, lessons = setOf("l2")).copy(
            mastery = mapOf("l1" to MasteryLevel.UNDERSTAND, "l2" to MasteryLevel.INTERVIEW),
        )
        sync()

        val expected = mapOf("l1" to MasteryLevel.APPLY, "l2" to MasteryLevel.INTERVIEW)
        assertEquals(expected, practice.masteryState.value)
        assertEquals(expected, cloud.reconciledMastery.last())
    }

    @Test
    fun `a challenge solved on any side is solved on both`() = runTest {
        signIn("a")
        val solvedHere = ChallengeProgress("c1", solvedAt = Instant.parse("2026-12-14T10:00:00Z"))
        practice.saveChallenge(solvedHere)
        practice.saveChallenge(ChallengeProgress("c2", failures = 3))
        practice.saveChallenge(ChallengeProgress("c3", failures = 1))
        cloud.loadResult = remote(xp = 10, lessons = setOf("l2")).copy(solvedChallengeIds = setOf("c1", "c2"))
        sync()

        assertEquals(setOf("c1", "c2"), cloud.reconciledChallenges.last())
        assertEquals(solvedHere, practice.challengesState.value["c1"])
        assertTrue(practice.challengesState.value.getValue("c2").isSolved)
        assertEquals(1, practice.challengesState.value.getValue("c3").failures)
    }

    @Test
    fun `another account never receives the challenges of who signed out`() = runTest {
        preferences.setSyncedAccountId("a")
        practice.saveChallenge(ChallengeProgress("c1", solvedAt = Instant.EPOCH))
        signIn("b")
        cloud.loadResult = remote(xp = 10, lessons = emptySet()).copy(solvedChallengeIds = setOf("c9"))
        sync()

        assertEquals(setOf("c9"), practice.challengesState.value.keys)
        assertEquals(setOf("c9"), cloud.reconciledChallenges.last())
    }

    @Test
    fun `another account never receives the mastery of who signed out`() = runTest {
        preferences.setSyncedAccountId("a")
        practice.setMastery(mapOf("l1" to MasteryLevel.APPLY))
        signIn("b")
        cloud.loadResult = CloudLoadResult.NotFound
        sync()

        assertTrue(practice.masteryState.value.isEmpty())
        assertTrue(cloud.reconciledMastery.last().isEmpty())
    }
}
