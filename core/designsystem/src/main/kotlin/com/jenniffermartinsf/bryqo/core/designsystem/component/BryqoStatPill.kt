package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/**
 * Pílula de estatística (XP, sequência, corações). O leitor de tela ouve só [accessibilityLabel],
 * por exemplo "Sequência: 5 dias", em vez do ícone e do número soltos.
 */
@Composable
fun BryqoStatPill(
    icon: ImageVector,
    value: String,
    tint: Color,
    textColor: Color,
    accessibilityLabel: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(tint.copy(alpha = 0.14f), CircleShape)
            .padding(horizontal = BryqoTheme.spacing.md, vertical = BryqoTheme.spacing.sm)
            .clearAndSetSemantics { contentDescription = accessibilityLabel },
        horizontalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(value, color = textColor, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview
@Composable
private fun BryqoStatPillPreview() {
    BryqoTheme {
        BryqoStatPill(
            icon = Icons.Rounded.LocalFireDepartment,
            value = "5",
            tint = BryqoTheme.colors.coral,
            textColor = BryqoTheme.colors.ink.coral,
            accessibilityLabel = "Sequência: 5 dias",
        )
    }
}
