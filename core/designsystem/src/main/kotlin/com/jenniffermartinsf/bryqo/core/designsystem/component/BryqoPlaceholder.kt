package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

/**
 * Esqueleto de tela: título, descrição e o que a tela já recebe do ViewModel. Cada feature troca
 * este conteúdo pelo layout de verdade na sua fase do planejamento.
 */
@Composable
fun BryqoPlaceholder(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    mood: BrixMood = BrixMood.NEUTRAL,
    extra: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BryqoTheme.spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(BryqoTheme.spacing.lg),
    ) {
        BrixAvatar(mood = mood)
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = BryqoTheme.colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = BryqoTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        extra()
    }
}
