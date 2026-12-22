package com.jenniffermartinsf.bryqo.feature.practice.workshop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeLevel
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeTopic
import com.jenniffermartinsf.bryqo.domain.challenge.Workshop
import com.jenniffermartinsf.bryqo.domain.challenge.WorkshopItem
import com.jenniffermartinsf.bryqo.feature.practice.R
import com.jenniffermartinsf.bryqo.feature.practice.challenge.label
import com.jenniffermartinsf.bryqo.feature.practice.challenge.previewChallenge

private val MonoLabel = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, letterSpacing = 1.sp)

@Composable
internal fun WorkshopScreen(
    onBack: () -> Unit,
    onChallengeClick: (String) -> Unit,
    viewModel: WorkshopViewModel = hiltViewModel(),
) {
    val workshop by viewModel.workshop.collectAsStateWithLifecycle()
    BryqoScreen { workshop?.let { WorkshopContent(it, onBack, onChallengeClick) } }
}

@Composable
internal fun WorkshopContent(workshop: Workshop, onBack: () -> Unit, onChallengeClick: (String) -> Unit) {
    val colors = BryqoTheme.colors
    var level by rememberSaveable { mutableStateOf<ChallengeLevel?>(null) }
    var topic by rememberSaveable { mutableStateOf<ChallengeTopic?>(null) }
    val shown = workshop.items.filter {
        (level == null || it.challenge.level == level) && (topic == null || it.challenge.topic == topic)
    }
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "top") {
            Column {
                BryqoBackButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.feature_practice_close),
                    modifier = Modifier.offset(x = (-4).dp),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    pluralStringResource(
                        R.plurals.feature_practice_workshop_count,
                        workshop.items.size,
                        workshop.solvedCount,
                        workshop.items.size,
                    ).uppercase(),
                    style = MonoLabel,
                    color = colors.sun,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.feature_practice_workshop_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.feature_practice_workshop_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(12.dp))
                // Só o que existe no conteúdo: um filtro que nunca acha nada não ajuda.
                Filters(ChallengeLevel.entries.filter { l -> workshop.items.any { it.challenge.level == l } }, level, {
                    it.label
                }) { level = it }
                Filters(ChallengeTopic.entries.filter { t -> workshop.items.any { it.challenge.topic == t } }, topic, {
                    it.label
                }) { topic = it }
            }
        }
        if (shown.isEmpty()) {
            item(key = "empty") {
                Text(
                    stringResource(R.string.feature_practice_workshop_no_match),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(vertical = 16.dp),
                )
            }
        }
        items(shown, key = { it.challenge.id }) { item ->
            ChallengeRow(item, onClick = { onChallengeClick(item.challenge.id) })
        }
    }
}

/** Uma escolha por fileira; tocar na escolhida volta a mostrar tudo. */
@Composable
private fun <T> Filters(options: List<T>, selected: T?, label: (T) -> Int, onSelect: (T?) -> Unit) {
    val colors = BryqoTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option.takeIf { it != selected }) },
                label = { Text(stringResource(label(option))) },
                colors = FilterChipDefaults.filterChipColors(
                    labelColor = colors.textSecondary,
                    selectedContainerColor = colors.primary,
                    selectedLabelColor = colors.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun ChallengeRow(item: WorkshopItem, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val isLocked = item.status == ChallengeStatus.LOCKED
    val solved = stringResource(R.string.feature_practice_workshop_solved)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.border, shape)
            .then(
                if (isLocked) {
                    Modifier.semantics(mergeDescendants = true) {}
                } else {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                },
            )
            .padding(16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(
                    R.string.feature_practice_question_label,
                    stringResource(item.challenge.level.label),
                    stringResource(item.challenge.topic.label),
                ).uppercase(),
                style = MonoLabel,
                color = if (isLocked) colors.textSecondary else colors.river,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.challenge.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isLocked) colors.textSecondary else colors.textPrimary,
            )
            val detail = when {
                isLocked -> stringResource(
                    R.string.feature_practice_workshop_locked,
                    item.missingLessonTitles.joinToString(),
                )
                item.isResting -> stringResource(R.string.feature_practice_workshop_resting)
                else -> null
            }
            if (detail != null) {
                Spacer(Modifier.height(4.dp))
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }
        Spacer(Modifier.width(12.dp))
        when (item.status) {
            ChallengeStatus.LOCKED -> Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.stone)
            ChallengeStatus.SOLVED ->
                Icon(Icons.Rounded.CheckCircle, contentDescription = solved, tint = colors.primary)
            ChallengeStatus.OPEN -> Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 700)
@Composable
private fun WorkshopPreview() {
    BryqoTheme {
        BryqoScreen {
            WorkshopContent(
                Workshop(
                    listOf(
                        WorkshopItem(previewChallenge, ChallengeStatus.SOLVED),
                        WorkshopItem(previewChallenge.copy(id = "b", title = "Caixa do dia"), ChallengeStatus.OPEN),
                        WorkshopItem(
                            previewChallenge.copy(id = "c", title = "Onde está?", level = ChallengeLevel.BASE),
                            ChallengeStatus.LOCKED,
                            listOf("Busca Linear"),
                        ),
                    ),
                ),
                onBack = {},
                onChallengeClick = {},
            )
        }
    }
}
