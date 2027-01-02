package com.jenniffermartinsf.bryqo

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.StartIntentSenderForResult
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.play.core.install.model.ActivityResult.RESULT_IN_APP_UPDATE_FAILED
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.privacy.PolicyNoticeViewModel
import com.jenniffermartinsf.bryqo.ui.BryqoApp
import com.jenniffermartinsf.bryqo.ui.splash.BryqoSplash
import com.jenniffermartinsf.bryqo.update.AppUpdateViewModel
import com.jenniffermartinsf.bryqo.update.AppUpdater
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainActivityViewModel by viewModels()
    private val updateViewModel: AppUpdateViewModel by viewModels()
    private val policyViewModel: PolicyNoticeViewModel by viewModels()

    @Inject
    lateinit var appUpdater: AppUpdater

    // Desistir na tela da loja só volta para o app; se a loja falhar, a página do app é o outro caminho.
    private val updateLauncher = registerForActivityResult(StartIntentSenderForResult()) { result ->
        if (result.resultCode == RESULT_IN_APP_UPDATE_FAILED) openStorePage()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // A splash do sistema sai no primeiro quadro; a abertura desenhada segura até os dados chegarem.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // O app só tem tema escuro: barras transparentes com ícones claros.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        if (savedInstanceState == null) viewModel.onDeepLink(DeepLink.parse(intent?.dataString))

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { viewModel.onAppForeground() }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                if (updateViewModel.check()) appUpdater.start(updateLauncher)
            }
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val deepLink by viewModel.pendingDeepLink.collectAsStateWithLifecycle()
            val isUpdatePromptVisible by updateViewModel.isPromptVisible.collectAsStateWithLifecycle()
            val policyNotice by policyViewModel.notice.collectAsStateWithLifecycle()
            val ready = uiState as? MainUiState.Ready
            // Salvo no estado da Activity: girar a tela ou voltar do segundo plano não repete a abertura.
            var splashFinished by rememberSaveable { mutableStateOf(false) }

            BryqoTheme {
                Crossfade(
                    targetState = splashFinished && ready != null,
                    animationSpec = tween(SPLASH_EXIT_MILLIS),
                    label = "splash",
                ) { showApp ->
                    if (showApp && ready != null) {
                        BryqoApp(
                            state = ready,
                            pendingDeepLink = deepLink,
                            onDeepLinkHandled = viewModel::onDeepLinkHandled,
                            isUpdatePromptVisible = isUpdatePromptVisible,
                            onUpdate = ::startUpdate,
                            onUpdateLater = updateViewModel::onPromptAnswered,
                            policyNotice = policyNotice,
                            onPolicyUnderstood = policyViewModel::onUnderstood,
                            onPolicyRemovePhoto = policyViewModel::onRemovePhoto,
                            onPolicyPostponed = policyViewModel::onPostpone,
                        )
                    } else {
                        BryqoSplash(
                            versionName = BuildConfig.VERSION_NAME,
                            isReady = ready != null,
                            onFinished = { splashFinished = true },
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.onDeepLink(DeepLink.parse(intent.dataString))
    }

    private fun startUpdate() {
        updateViewModel.onPromptAnswered()
        lifecycleScope.launch {
            if (!appUpdater.start(updateLauncher)) openStorePage()
        }
    }

    private fun openStorePage() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.update_store_missing, Toast.LENGTH_LONG).show()
        }
    }
}

private const val SPLASH_EXIT_MILLIS = 400
