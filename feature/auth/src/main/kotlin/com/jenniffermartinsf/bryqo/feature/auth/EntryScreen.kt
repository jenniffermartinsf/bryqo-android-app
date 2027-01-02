package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTextButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.component.isWideScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.auth.SignInMethod

/** Até onde os botões crescem no tablet. */
internal val EntryWidth = 440.dp

/**
 * Entrar ou criar conta, numa tela só: com o Google é o mesmo toque. [onBack] só existe para quem veio do
 * "Já tenho conta" e ainda pode voltar ao onboarding.
 */
@Composable
internal fun EntryScreen(
    onBack: (() -> Unit)?,
    onEmailClick: (signIn: Boolean) -> Unit,
    onAuthenticated: () -> Unit,
    viewModel: EntryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    OnAuthenticated(uiState.isAuthenticated, onAuthenticated)
    EntryContent(
        uiState = uiState,
        lastUsed = history.lastUsed,
        onBack = onBack,
        onGoogleClick = viewModel::onGoogleClick,
        onEmailClick = {
            viewModel.onMessageShown()
            onEmailClick(onBack != null || history.hasHadAccount)
        },
    )
}

@Composable
internal fun EntryContent(
    uiState: AuthFormState,
    lastUsed: SignInMethod?,
    onBack: (() -> Unit)?,
    onGoogleClick: () -> Unit,
    onEmailClick: () -> Unit,
) {
    val spacing = BryqoTheme.spacing
    val isBusy = uiState.isLoading || uiState.isAuthenticated
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        ValleyBackdrop()
        // Em tela larga o Brix fica à esquerda, e os botões ao lado dele.
        val isBeside = isWideScreen(maxWidth, maxHeight) && !isHugeFont
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = if (isBeside) maxWidth * 0.42f else 0.dp)
                .widthIn(max = EntryWidth)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = spacing.xl)
                .padding(top = BryqoLayout.minTouchTarget, bottom = spacing.md),
        ) {
            Wordmark()
            Text(
                stringResource(R.string.feature_auth_entry_description),
                style = MaterialTheme.typography.bodyMedium,
                color = EntryColors.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = spacing.lg, bottom = spacing.xl),
            )
            AuthMessageLabel(uiState.message, Modifier.padding(bottom = spacing.lg))
            Box {
                BryqoPrimaryButton(
                    text = stringResource(
                        when {
                            uiState.isAuthenticated -> R.string.feature_auth_success
                            uiState.isLoading -> R.string.feature_auth_signing_in
                            else -> R.string.feature_auth_entry_google
                        },
                    ),
                    onClick = onGoogleClick,
                    state = uiState.buttonState,
                    leadingPainter = painterResource(R.drawable.ic_google_logo),
                )
                if (lastUsed == SignInMethod.GOOGLE) {
                    LastUsedBadge(Modifier.align(Alignment.TopEnd).offset(x = (-12).dp, y = (-12).dp))
                }
            }
            BryqoTextButton(
                stringResource(R.string.feature_auth_entry_email),
                onClick = onEmailClick,
                tint = EntryColors.TextSecondary,
                enabled = !isBusy,
                modifier = Modifier.padding(top = spacing.sm),
            )
            if (lastUsed == SignInMethod.EMAIL) LastUsedBadge()
            LegalNotice(Modifier.padding(top = spacing.md))
        }
        if (onBack != null) {
            Box(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 8.dp)) {
                BryqoBackButton(onClick = onBack, contentDescription = stringResource(R.string.feature_auth_back))
            }
        }
    }
}

/** O Brix e o nome do app, lidos como uma coisa só. */
@Composable
private fun Wordmark() {
    val name = stringResource(R.string.feature_auth_app_name)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm),
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = name
            heading()
        },
    ) {
        BrixAvatar(mood = BrixMood.HAPPY, size = 32.dp)
        Text(
            stringResource(R.string.feature_auth_wordmark),
            style = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold),
            color = EntryColors.Text,
        )
    }
}

@Preview(widthDp = 390, heightDp = 884)
@Composable
private fun EntryPreview() {
    BryqoTheme {
        EntryContent(AuthFormState(), SignInMethod.GOOGLE, onBack = {}, onGoogleClick = {}, onEmailClick = {})
    }
}
