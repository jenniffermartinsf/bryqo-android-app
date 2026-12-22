package com.jenniffermartinsf.bryqo.feature.learn

import app.cash.turbine.test
import com.jenniffermartinsf.bryqo.core.testing.FakeContentRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProgressRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.TestContent
import com.jenniffermartinsf.bryqo.domain.model.LearningUnit
import com.jenniffermartinsf.bryqo.domain.model.Track
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import com.jenniffermartinsf.bryqo.domain.model.UserState
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TrackMapViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val ai = LearningUnit("ai1", "IA 1", "", listOf(TestContent.lesson("a1")), Track("ia", "IA", ""))
    private val progress = FakeProgressRepository()
    private val preferences = FakePreferencesRepository()

    private fun viewModel() = TrackMapViewModel(FakeContentRepository(TestContent.units + ai), progress, preferences)

    @Test
    fun `it counts the lessons of each track and of the whole river`() = runTest {
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2", "a1")))
        val state = viewModel().uiState.filterNotNull().first()
        assertEquals(listOf(2 to 3, 1 to 1), state.tracks.map { it.completedLessons to it.totalLessons })
        assertEquals(3, state.completedLessons)
        assertEquals(4, state.totalLessons)
    }

    @Test
    fun `choosing an open track saves it and closes`() = runTest {
        progress.state.value = UserState(progress = UserProgress(completedLessonIds = setOf("l1", "l2")))
        val viewModel = viewModel()
        viewModel.uiState.filterNotNull().test {
            awaitItem()
            viewModel.select("ia")
            var last = awaitItem()
            while (!last.isDone) last = awaitItem()
            assertTrue(last.isDone)
            assertEquals("ia", preferences.selectedTrack.value)
        }
    }

    @Test
    fun `a locked track cannot be chosen`() = runTest {
        val viewModel = viewModel()
        viewModel.uiState.filterNotNull().test {
            awaitItem()
            viewModel.select("ia")
            expectNoEvents()
            assertNull(preferences.selectedTrack.value)
        }
    }
}
