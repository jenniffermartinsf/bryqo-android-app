package com.jenniffermartinsf.bryqo.feature.onboarding

import app.cash.turbine.test
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import com.jenniffermartinsf.bryqo.domain.age.AgeCheck
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AgeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val preferences = FakePreferencesRepository()
    private val viewModel by lazy { AgeViewModel(preferences, MutableClock.at("2026-12-22T10:00:00")) }

    @Test
    fun `an adult goes straight in`() = runTest {
        viewModel.onDateChange("22122008")
        viewModel.onContinue()
        assertEquals(AgeCheck.ADULT, preferences.ageState.value)
    }

    @Test
    fun `whoever is under 18 checks the date before being stopped`() = runTest {
        viewModel.uiState.test {
            viewModel.onDateChange("23122008")
            viewModel.onContinue()
            assertEquals(LocalDate.of(2008, 12, 23), expectMostRecentItem().confirming)
            assertEquals(AgeCheck.PENDING, preferences.ageState.value)

            viewModel.onConfirmDate()
            assertEquals(AgeCheck.UNDERAGE, preferences.ageState.value)
            assertTrue(expectMostRecentItem().isBlocked)
        }
    }

    @Test
    fun `a mistyped date can be fixed`() = runTest {
        viewModel.uiState.test {
            viewModel.onDateChange("03052021")
            viewModel.onContinue()
            viewModel.onFixDate()
            assertNull(expectMostRecentItem().confirming)

            viewModel.onDateChange("03052001")
            viewModel.onContinue()
            assertEquals(AgeCheck.ADULT, preferences.ageState.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a date that does not exist asks for another, and typing clears the warning`() = runTest {
        viewModel.uiState.test {
            viewModel.onDateChange("31022001")
            viewModel.onContinue()
            assertTrue(expectMostRecentItem().isInvalid)
            viewModel.onDateChange("3102200")
            assertFalse(expectMostRecentItem().isInvalid)
            assertEquals(AgeCheck.PENDING, preferences.ageState.value)
        }
    }

    @Test
    fun `the date is read the way people say it`() {
        assertEquals("3 de maio de 2010", birthDateLabel(LocalDate.of(2010, 5, 3)))
        assertEquals("1º de maio de 2010", birthDateLabel(LocalDate.of(2010, 5, 1)))
    }
}
