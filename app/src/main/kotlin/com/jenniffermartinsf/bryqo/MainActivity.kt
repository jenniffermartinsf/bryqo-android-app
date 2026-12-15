package com.jenniffermartinsf.bryqo

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.ui.BryqoApp
import com.jenniffermartinsf.bryqo.ui.splash.BryqoSplash
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainActivityViewModel by viewModels()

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

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val deepLink by viewModel.pendingDeepLink.collectAsStateWithLifecycle()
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
                            startDestination = ready.startDestination,
                            isSignedIn = ready.isSignedIn,
                            hasCompletedOnboarding = ready.hasCompletedOnboarding,
                            pendingDeepLink = deepLink,
                            onDeepLinkHandled = viewModel::onDeepLinkHandled,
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
}

private const val SPLASH_EXIT_MILLIS = 400
