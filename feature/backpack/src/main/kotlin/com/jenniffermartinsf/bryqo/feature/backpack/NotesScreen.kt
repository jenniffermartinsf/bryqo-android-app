package com.jenniffermartinsf.bryqo.feature.backpack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoTopicTitle
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

@Composable
internal fun NotesScreen(onBack: () -> Unit, viewModel: NotesViewModel = hiltViewModel()) {
    val notes by viewModel.uiState.collectAsStateWithLifecycle()
    NotesContent(notes, onBack)
}

/** Os resumos de cada lição concluída da unidade, na ordem da trilha. */
@Composable
internal fun NotesContent(unit: UnitNotes?, onBack: () -> Unit) {
    BryqoScreen {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                BryqoBackButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.feature_backpack_back),
                    modifier = Modifier.offset(x = (-4).dp),
                )
                if (unit != null) {
                    BryqoTopicTitle(
                        stringResource(R.string.feature_backpack_notes_title, unit.unitTitle),
                        Modifier.padding(top = 12.dp),
                    )
                }
            }
            items(unit?.notes.orEmpty()) { note -> NoteItem(note) }
        }
    }
}

@Composable
private fun NoteItem(note: Note) {
    val colors = BryqoTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        BryqoDivider()
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
            Text(
                note.lessonTitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.river,
            )
            Text(
                note.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
            )
            Text(note.body, style = MaterialTheme.typography.bodyLarge, color = colors.textSecondary)
        }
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
