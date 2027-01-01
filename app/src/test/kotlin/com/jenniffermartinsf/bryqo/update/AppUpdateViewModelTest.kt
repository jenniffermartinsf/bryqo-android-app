package com.jenniffermartinsf.bryqo.update

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.jenniffermartinsf.bryqo.core.testing.MutableClock
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateViewModelTest {
    private val updater = FakeAppUpdater()
    private val clock = MutableClock.at("2027-01-01T10:00:00")
    private val viewModel = AppUpdateViewModel(updater, clock)

    @Test
    fun `app em dia nao mostra o aviso`() = runTest {
        assertFalse(viewModel.check())
        assertFalse(viewModel.isPromptVisible.value)
    }

    @Test
    fun `versao nova mostra o aviso`() = runTest {
        updater.status = UpdateStatus.AVAILABLE
        assertFalse(viewModel.check())
        assertTrue(viewModel.isPromptVisible.value)
    }

    @Test
    fun `depois do agora nao, voltar ao app no mesmo dia nao repete o aviso`() = runTest {
        updater.status = UpdateStatus.AVAILABLE
        viewModel.check()
        viewModel.onPromptAnswered()
        assertFalse(viewModel.isPromptVisible.value)
        viewModel.check()
        assertFalse(viewModel.isPromptVisible.value)
    }

    @Test
    fun `no dia seguinte o aviso volta`() = runTest {
        updater.status = UpdateStatus.AVAILABLE
        viewModel.check()
        viewModel.onPromptAnswered()
        clock.advanceBy(Duration.ofDays(1))
        viewModel.check()
        assertTrue(viewModel.isPromptVisible.value)
    }

    @Test
    fun `abrir o app de novo mostra o aviso outra vez`() = runTest {
        updater.status = UpdateStatus.AVAILABLE
        viewModel.check()
        viewModel.onPromptAnswered()
        val reopened = AppUpdateViewModel(updater, clock)
        reopened.check()
        assertTrue(reopened.isPromptVisible.value)
    }

    @Test
    fun `atualizacao pela metade e retomada uma vez so, sem aviso`() = runTest {
        updater.status = UpdateStatus.INTERRUPTED
        assertTrue(viewModel.check())
        assertFalse(viewModel.isPromptVisible.value)
        assertFalse(viewModel.check())
    }
}

private class FakeAppUpdater(var status: UpdateStatus = UpdateStatus.NONE) : AppUpdater {
    override suspend fun check(): UpdateStatus = status

    override suspend fun start(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean = true
}
