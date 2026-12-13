package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

@Composable
internal fun NotesScreen(onBack: () -> Unit, viewModel: NotesViewModel = hiltViewModel()) {
    val notes by viewModel.uiState.collectAsStateWithLifecycle()
    NotesContent(notes, onBack)
}

/** Os resumos de cada lição concluída da unidade, na ordem da trilha. */
@Composable
internal fun NotesContent(unit: UnitNotes?, onBack: () -> Unit) {
    val colors = BryqoTheme.colors
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth(),
        ) {
            item {
                BryqoBackButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.feature_backpack_back),
                    modifier = Modifier.offset(x = (-4).dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.feature_backpack_notes_eyebrow).uppercase(),
                    style = MonoSmall,
                    color = colors.sun,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    unit?.unitTitle.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(8.dp))
            }
            items(unit?.notes.orEmpty()) { note -> NoteCard(note) }
        }
    }
}

@Composable
private fun NoteCard(note: Note) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, shape)
            .border(1.dp, colors.border, shape)
            .padding(20.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Text(note.lessonTitle.uppercase(), style = MonoSmall, color = BackpackColors.Eyebrow)
        Spacer(Modifier.height(8.dp))
        Text(
            note.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(note.body, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
    }
}

@Preview(widthDp = 390, heightDp = 700)
@Composable
private fun NotesPreview() {
    BryqoTheme {
        NotesContent(
            UnitNotes(
                "u1",
                "Lógica de Programação",
                listOf(
                    Note(
                        "Instruções Precisas",
                        "Precisão é tudo",
                        "Programar é comunicar instruções sem ambiguidade. Toda ambiguidade vira bug.",
                    ),
                ),
            ),
            onBack = {},
        )
    }
}
