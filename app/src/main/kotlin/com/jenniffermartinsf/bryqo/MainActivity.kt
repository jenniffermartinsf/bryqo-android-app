package com.jenniffermartinsf.bryqo

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.navigation.DeepLink
import com.jenniffermartinsf.bryqo.ui.BryqoApp
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        // A splash fica até o progresso local carregar, para não piscar o onboarding.
        splash.setKeepOnScreenCondition { viewModel.uiState.value is MainUiState.Loading }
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
            val ready = uiState as? MainUiState.Ready ?: return@setContent
            BryqoTheme {
                BryqoApp(
                    startWithOnboarding = !ready.hasCompletedOnboarding,
                    pendingDeepLink = deepLink,
                    onDeepLinkHandled = viewModel::onDeepLinkHandled,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.onDeepLink(DeepLink.parse(intent.dataString))
    }
}
