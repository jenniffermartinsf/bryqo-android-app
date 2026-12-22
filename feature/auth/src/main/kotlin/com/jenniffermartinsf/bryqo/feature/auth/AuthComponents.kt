package com.jenniffermartinsf.bryqo.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

private val Body = Color(0xFFB5BDB7)
private val Divider = Color(0xFF2A302B)
private val InfoBackground = Color(0xFF1D2A33)
private val InfoBorder = Color(0xFF384E5C)
private val ErrorBackground = Color(0xFF2E1D1C)

/**
 * Esqueleto das telas de conta: voltar e o "comando" no topo, conteúdo centralizado que rola
 * quando não cabe (teclado aberto, fonte grande) e o link para a outra tela no rodapé.
 */
@Composable
internal fun AuthScaffold(
    command: String,
    onBack: () -> Unit,
    footer: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(Modifier.widthIn(max = BryqoLayout.readableWidth).weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 20.dp, top = 4.dp),
            ) {
                BryqoBackButton(onClick = onBack, contentDescription = stringResource(R.string.feature_auth_back))
                Spacer(Modifier.weight(1f))
                Text(
                    command,
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
                    color = BryqoTheme.colors.primary,
                    modifier = Modifier.clearAndSetSemantics { },
                )
            }
            BoxWithConstraints(Modifier.weight(1f)) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    content = content,
                )
            }
            Box(Modifier.fillMaxWidth().padding(bottom = 16.dp), contentAlignment = Alignment.Center) { footer() }
        }
    }
}

/** Logo, título e subtítulo. */
@Composable
internal fun AuthHeader(title: String, description: String) {
    val logoDescription = stringResource(R.string.feature_auth_logo_description)
    Image(
        painter = painterResource(DesignR.drawable.bryqo_logo),
        contentDescription = logoDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .border(1.5.dp, Color(0xFF618E6C), CircleShape),
    )
    Spacer(Modifier.height(14.dp))
    Text(
        title,
        style = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold),
        color = BryqoTheme.colors.textPrimary,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
    Spacer(Modifier.height(8.dp))
    Text(
        description,
        style = MaterialTheme.typography.bodyMedium,
        color = Body,
        textAlign = TextAlign.Center,
    )
}

/** Linha com "ou" no meio, entre o Google e o formulário. */
@Composable
internal fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(Modifier.weight(1f), color = Divider)
        Text(
            stringResource(R.string.feature_auth_or),
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = BryqoTheme.colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        HorizontalDivider(Modifier.weight(1f), color = Divider)
    }
}

/** Aviso acima do botão principal: azul para informação, vermelho para erro. Lido pelo TalkBack. */
@Composable
internal fun AuthMessageBanner(message: AuthMessage?) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        if (message == null) return@AnimatedVisibility
        val colors = BryqoTheme.colors
        val shape = RoundedCornerShape(14.dp)
        val accent = when {
            message.isError -> colors.error
            message == AuthMessage.RESET_SENT -> colors.primary
            else -> colors.river
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .background(if (message.isError) ErrorBackground else InfoBackground, shape)
                .border(1.dp, if (message.isError) accent.copy(alpha = 0.5f) else InfoBorder, shape)
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Icon(
                when {
                    message.isError -> Icons.Rounded.ErrorOutline
                    message == AuthMessage.RESET_SENT -> Icons.Rounded.CheckCircle
                    else -> Icons.Rounded.Info
                },
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(stringResource(message.text), style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}

/** "Ainda não tem conta? Cadastre-se": a frase inteira é um botão só, com área de toque de 48 dp. */
@Composable
internal fun AuthFooter(question: String, action: String, onClick: () -> Unit) {
    val description = "$question $action"
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Text(question, style = MaterialTheme.typography.bodyMedium, color = BryqoTheme.colors.textSecondary)
        Spacer(Modifier.width(4.dp))
        Text(action, style = MaterialTheme.typography.bodyMedium, color = BryqoTheme.colors.primary)
    }
}

/** Link pequeno ao lado do rótulo de um campo ("Esqueci a senha"). */
@Composable
internal fun FieldLink(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = BryqoTheme.colors.river,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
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

@Composable
internal fun emailErrorText(error: FieldError?): String? = when (error) {
    FieldError.REQUIRED -> stringResource(R.string.feature_auth_error_email_required)
    FieldError.INVALID_EMAIL -> stringResource(R.string.feature_auth_error_email_invalid)
    else -> null
}

/** Entrar pelo Google também cria a conta, então o aviso aparece nas duas telas. */
@Composable
internal fun LegalNotice() {
    val linkStyle = TextLinkStyles(SpanStyle(color = BryqoTheme.colors.river, fontWeight = FontWeight.SemiBold))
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
        style = MaterialTheme.typography.bodySmall,
        color = BryqoTheme.colors.textSecondary,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
    )
}
