package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import java.text.NumberFormat

// As telas abertas não têm caixas: letra grande primeiro, e uma linha fina entre um assunto e outro.

/** Três coisas lado a lado já não cabem com a letra deste tamanho. */
val isLargeFont: Boolean
    @Composable @ReadOnlyComposable
    get() = LocalDensity.current.fontScale >= 1.3f

/** Nem duas colunas cabem: cada uma ficaria com uma palavra por linha. */
val isHugeFont: Boolean
    @Composable @ReadOnlyComposable
    get() = LocalDensity.current.fontScale >= 1.6f

/**
 * Um celular deitado, um dobrável aberto, um tablet na horizontal: a cena em cima empurraria o texto para
 * fora da tela.
 */
fun isWideScreen(width: Dp, height: Dp): Boolean = width > height * 1.1f

/** Tão baixa que um desenho acima do texto não deixa espaço para ler. */
fun isShortScreen(height: Dp): Boolean = height < 480.dp

/** "1.250", com o separador do idioma do aparelho. */
fun Int.formatted(): String = NumberFormat.getIntegerInstance().format(this)

@Composable
fun BryqoDivider(modifier: Modifier = Modifier) = HorizontalDivider(modifier, 1.dp, BryqoTheme.colors.border)

@Composable
fun BryqoScreenTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        style = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.ExtraBold),
        color = BryqoTheme.colors.textPrimary,
        modifier = modifier.semantics { heading() },
    )
}

/**
 * O nome de uma lição ou unidade. Com a letra do sistema muito grande ele parte de um tamanho menor, para a
 * palavra mais longa ("Monitoramento") caber na linha sem quebrar.
 */
@Composable
fun BryqoTopicTitle(title: String, modifier: Modifier = Modifier, size: TextUnit = 32.sp) {
    val fitting = if (isHugeFont && size.value > 26f) 26.sp else size
    Text(
        title,
        style = TextStyle(fontSize = fitting, lineHeight = fitting * 1.18f, fontWeight = FontWeight.ExtraBold),
        color = BryqoTheme.colors.textPrimary,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
fun BryqoSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = BryqoTheme.colors.textPrimary,
        modifier = modifier.fillMaxWidth().semantics { heading() },
    )
}

/**
 * Uma linha de lista: o que é à esquerda e, à direita, o valor ou o controle. Com a letra muito grande, o
 * que estava à direita desce para baixo do texto.
 */
@Composable
fun BryqoRow(
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    tint: Color = BryqoTheme.colors.textPrimary,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val container = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
        .heightIn(min = BryqoLayout.minTouchTarget)
        .padding(vertical = 14.dp)
    val texts: @Composable (Modifier) -> Unit = { textModifier ->
        Column(textModifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = tint)
            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BryqoTheme.colors.textSecondary,
                )
            }
        }
    }
    if (isHugeFont) {
        Column(container, verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md)) {
            leading?.invoke()
            texts(Modifier.fillMaxWidth())
            trailing?.invoke()
        }
    } else {
        Row(
            container,
            horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading?.invoke()
            texts(Modifier.weight(1f))
            trailing?.invoke()
        }
    }
}

data class BryqoMetric(val text: String, val label: String, val tint: Color)

/** Números lado a lado, com uma linha entre eles; com letra grande, um por linha. */
@Composable
fun BryqoMetricStrip(metrics: List<BryqoMetric>, modifier: Modifier = Modifier) {
    if (isLargeFont) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.md)) {
            metrics.forEach { MetricCell(it, Alignment.Start) }
        }
    } else {
        Row(modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            metrics.forEachIndexed { index, metric ->
                if (index > 0) {
                    VerticalDivider(Modifier.fillMaxHeight().width(1.dp), color = BryqoTheme.colors.border)
                }
                MetricCell(metric, Alignment.CenterHorizontally, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MetricCell(metric: BryqoMetric, alignment: Alignment.Horizontal, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = alignment,
        modifier = modifier
            .padding(vertical = BryqoTheme.spacing.xs)
            .semantics(mergeDescendants = true) {},
    ) {
        Text(
            metric.text,
            style = TextStyle(
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = metric.tint,
        )
        Text(
            metric.label,
            style = MaterialTheme.typography.labelMedium,
            color = BryqoTheme.colors.textSecondary,
        )
    }
}

@Preview
@Composable
private fun BryqoOpenLayoutPreview() {
    BryqoTheme {
        Column(Modifier.background(BryqoTheme.colors.background).padding(20.dp)) {
            BryqoScreenTitle("Perfil")
            BryqoDivider()
            BryqoMetricStrip(
                listOf(
                    BryqoMetric("1", "dia", BryqoTheme.colors.coral),
                    BryqoMetric("30", "XP", BryqoTheme.colors.sun),
                    BryqoMetric("2", "lições", BryqoTheme.colors.success),
                ),
            )
            BryqoDivider()
            BryqoRow("Nome", detail = "Jenni") { BrixAvatar(size = 40.dp) }
        }
    }
}
