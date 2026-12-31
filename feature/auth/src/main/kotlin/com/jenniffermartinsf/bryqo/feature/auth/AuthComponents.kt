package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoButtonState
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlinx.coroutines.delay

/** As cores da entrada. É sempre noite no vale, e o texto fica sobre a imagem. */
internal object EntryColors {
    val Night = Color(0xFF0E1412)
    val Scrim = Color(0xFF101411)
    val Leaf = Color(0xFF90D6A1)
    val Text = Color(0xFFE1E4DE)
    val TextSecondary = Color(0xFFB9C2BA)
    val Error = Color(0xFFFFB4A6)
}

/** O tempo de ver o "deu certo" no botão antes de a tela trocar. */
private const val SUCCESS_MILLIS = 700L

/** Avisa quem chamou assim que a conta entra, uma vez só. */
@Composable
internal fun OnAuthenticated(isAuthenticated: Boolean, onAuthenticated: () -> Unit) {
    val current by rememberUpdatedState(onAuthenticated)
    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            delay(SUCCESS_MILLIS)
            current()
        }
    }
}

/** O estado do botão que fala com a nuvem. */
internal val AuthFormState.buttonState: BryqoButtonState
    get() = when {
        isAuthenticated -> BryqoButtonState.Success
        isLoading -> BryqoButtonState.Loading
        message?.isError == true -> BryqoButtonState.Error
        else -> BryqoButtonState.Normal
    }

/** Resposta da nuvem, acima do botão. Lida pelo TalkBack assim que aparece. */
@Composable
internal fun AuthMessageLabel(message: AuthMessage?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        if (message == null) return@AnimatedVisibility
        val tint = when {
            message.isError -> EntryColors.Error
            message == AuthMessage.RESET_SENT -> EntryColors.Leaf
            else -> EntryColors.Text
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.sm),
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Icon(
                when {
                    message.isError -> Icons.Rounded.ErrorOutline
                    message == AuthMessage.RESET_SENT -> Icons.Rounded.CheckCircle
                    else -> Icons.Rounded.Info
                },
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Text(stringResource(message.text), style = MaterialTheme.typography.bodyMedium, color = tint)
        }
    }
}

internal val AuthMessage.text: Int
    get() = when (this) {
        AuthMessage.UNAVAILABLE -> R.string.feature_auth_message_unavailable
        AuthMessage.RESET_SENT -> R.string.feature_auth_message_reset_sent
        AuthMessage.INVALID_CREDENTIALS -> R.string.feature_auth_message_invalid_credentials
        AuthMessage.EMAIL_IN_USE -> R.string.feature_auth_message_email_in_use
        AuthMessage.WEAK_PASSWORD -> R.string.feature_auth_message_weak_password
        AuthMessage.NETWORK -> R.string.feature_auth_message_network
        AuthMessage.TOO_MANY_REQUESTS -> R.string.feature_auth_message_too_many
        AuthMessage.UNKNOWN -> R.string.feature_auth_message_unknown
    }

/** Lembra por onde a pessoa entrou da última vez, para ela não criar outra conta sem querer. */
@Composable
internal fun LastUsedBadge(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.feature_auth_last_used),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = EntryColors.Leaf,
        modifier = modifier
            .background(EntryColors.Night, CircleShape)
            .border(1.dp, EntryColors.Leaf.copy(alpha = 0.5f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

/** Entrar pelo Google também cria a conta, então o aviso aparece antes de qualquer escolha. */
@Composable
internal fun LegalNotice(modifier: Modifier = Modifier) {
    val linkStyle = TextLinkStyles(SpanStyle(color = EntryColors.Text, fontWeight = FontWeight.Bold))
    val terms = stringResource(R.string.feature_auth_legal_terms)
    val termsUrl = stringResource(R.string.feature_auth_legal_terms_url)
    val privacy = stringResource(R.string.feature_auth_legal_privacy)
    val privacyUrl = stringResource(R.string.feature_auth_legal_privacy_url)
    Text(
        buildAnnotatedString {
            append(stringResource(R.string.feature_auth_legal_start))
            append(' ')
            withLink(LinkAnnotation.Url(termsUrl, linkStyle)) { append(terms) }
            append(stringResource(R.string.feature_auth_legal_middle))
            append(' ')
            withLink(LinkAnnotation.Url(privacyUrl, linkStyle)) { append(privacy) }
            append('.')
        },
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Normal),
        color = EntryColors.TextSecondary,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}
