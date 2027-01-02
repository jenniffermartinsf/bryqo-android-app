package com.jenniffermartinsf.bryqo.privacy

import com.jenniffermartinsf.bryqo.core.testing.FakeAuthRepository
import com.jenniffermartinsf.bryqo.core.testing.FakePreferencesRepository
import com.jenniffermartinsf.bryqo.core.testing.FakeProfilePhotoRepository
import com.jenniffermartinsf.bryqo.core.testing.MainDispatcherRule
import com.jenniffermartinsf.bryqo.domain.auth.Account
import com.jenniffermartinsf.bryqo.domain.privacy.PrivacyPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class PolicyNoticeViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val photo = FakeProfilePhotoRepository()
    private val preferences = FakePreferencesRepository()
    private val viewModel by lazy { PolicyNoticeViewModel(auth, photo, preferences) }

    private fun TestScope.open(signedIn: Boolean = true) {
        auth.accountState.value = if (signedIn) Account("a", "a@bryqo.app", isEmailVerified = true) else null
        viewModel.notice.launchIn(
            CoroutineScope(
                backgroundScope.coroutineContext + UnconfinedTestDispatcher(testScheduler),
            ),
        )
    }

    @Test
    fun `quem ja usava o app ve o aviso ate responder`() = runTest {
        preferences.seenPolicy.value = "2026-12-30"
        open()
        assertEquals(PolicyNotice(hasPhoto = false), viewModel.notice.value)
        viewModel.onUnderstood()
        assertNull(viewModel.notice.value)
        assertEquals(PrivacyPolicy.CURRENT_VERSION, preferences.seenPolicy.value)
    }

    @Test
    fun `sem conta ou com a politica ja vista nao ha aviso`() = runTest {
        open(signedIn = false)
        assertNull(viewModel.notice.value)
        preferences.seenPolicy.value = PrivacyPolicy.CURRENT_VERSION
        open()
        assertNull(viewModel.notice.value)
    }

    @Test
    fun `remover a foto responde ao aviso`() = runTest {
        photo.save("foto")
        open()
        assertEquals(PolicyNotice(hasPhoto = true), viewModel.notice.value)
        viewModel.onRemovePhoto()
        assertNull(photo.state.value)
        assertNull(viewModel.notice.value)
        assertEquals(PrivacyPolicy.CURRENT_VERSION, preferences.seenPolicy.value)
    }

    @Test
    fun `fechar sem responder nao vale como resposta`() = runTest {
        open()
        viewModel.onPostpone()
        assertNull(viewModel.notice.value)
        assertNull(preferences.seenPolicy.value)
    }
}
