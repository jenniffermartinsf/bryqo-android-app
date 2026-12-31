package com.jenniffermartinsf.bryqo.feature.practice.workshop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreenTitle
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeLevel
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeStatus
import com.jenniffermartinsf.bryqo.domain.challenge.ChallengeTopic
import com.jenniffermartinsf.bryqo.domain.challenge.Workshop
import com.jenniffermartinsf.bryqo.domain.challenge.WorkshopItem
import com.jenniffermartinsf.bryqo.feature.practice.R
import com.jenniffermartinsf.bryqo.feature.practice.challenge.label
import com.jenniffermartinsf.bryqo.feature.practice.challenge.previewChallenge

@Composable
internal fun WorkshopScreen(
    onBack: () -> Unit,
    onChallengeClick: (String) -> Unit,
    viewModel: WorkshopViewModel = hiltViewModel(),
) {
    val workshop by viewModel.workshop.collectAsStateWithLifecycle()
    BryqoScreen { workshop?.let { WorkshopContent(it, onBack, onChallengeClick) } }
}

/** Todos os desafios, com o que abre os que ainda estão fechados. */
@Composable
internal fun WorkshopContent(workshop: Workshop, onBack: () -> Unit, onChallengeClick: (String) -> Unit) {
    var level by rememberSaveable { mutableStateOf<ChallengeLevel?>(null) }
    var topic by rememberSaveable { mutableStateOf<ChallengeTopic?>(null) }
    val shown = workshop.items.filter {
        (level == null || it.challenge.level == level) && (topic == null || it.challenge.topic == topic)
    }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp)) {
        item(key = "top") {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 20.dp),
            ) {
                BryqoBackButton(
                    onClick = onBack,
                    contentDescription = stringResource(R.string.feature_practice_close),
                    modifier = Modifier.offset(x = (-12).dp),
                )
                Header(workshop)
                Filters(workshop, level, topic, onLevel = { level = it }, onTopic = { topic = it })
            }
        }
        if (shown.isEmpty()) {
            item(key = "empty") {
                Text(
                    stringResource(R.string.feature_practice_workshop_no_match),
                    style = MaterialTheme.typography.bodyLarge,
                    color = BryqoTheme.colors.textSecondary,
                )
            }
        }
        items(shown, key = { it.challenge.id }) { item ->
            BryqoDivider()
            ChallengeRow(item, onClick = { onChallengeClick(item.challenge.id) })
        }
    }
}

@Composable
private fun Header(workshop: Workshop) {
    BryqoScreenTitle(stringResource(R.string.feature_practice_workshop_title))
    Text(
        stringResource(R.string.feature_practice_workshop_description),
        style = MaterialTheme.typography.bodyLarge,
        color = BryqoTheme.colors.textSecondary,
    )
    if (workshop.items.isNotEmpty()) {
        Text(
            pluralStringResource(
                R.plurals.feature_practice_workshop_count,
                workshop.items.size,
                workshop.solvedCount,
                workshop.items.size,
            ),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = BryqoTheme.colors.sun,
        )
    }
}

/** Só o que existe no conteúdo: um filtro que nunca acha nada não ajuda. */
@Composable
private fun Filters(
    workshop: Workshop,
    level: ChallengeLevel?,
    topic: ChallengeTopic?,
    onLevel: (ChallengeLevel?) -> Unit,
    onTopic: (ChallengeTopic?) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 12.dp),
    ) {
        FilterMenu(
            everything = stringResource(R.string.feature_practice_workshop_all_levels),
            selection = level,
            options = ChallengeLevel.entries.filter { l -> workshop.items.any { it.challenge.level == l } },
            label = { it.label },
            onSelect = onLevel,
        )
        FilterMenu(
            everything = stringResource(R.string.feature_practice_workshop_all_topics),
            selection = topic,
            options = ChallengeTopic.entries.filter { t -> workshop.items.any { it.challenge.topic == t } },
            label = { it.label },
            onSelect = onTopic,
        )
    }
}

@Composable
private fun <T : Any> FilterMenu(
    everything: String,
    selection: T?,
    options: List<T>,
    label: (T) -> Int,
    onSelect: (T?) -> Unit,
) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(24.dp)
    val tint = if (selection == null) colors.textPrimary else colors.primary
    val current = selection?.let { stringResource(label(it)) } ?: everything
    val description = stringResource(R.string.feature_practice_workshop_filter_a11y, current)
    var isOpen by remember { mutableStateOf(false) }
    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(shape)
                .background(if (selection == null) colors.surface else colors.selectedSurface)
                .border(1.dp, if (selection == null) colors.border else colors.primary, shape)
                .clickable(role = Role.DropdownList) { isOpen = true }
                .semantics { contentDescription = description }
                .heightIn(min = BryqoLayout.minTouchTarget)
                .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Text(
                current,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
        DropdownMenu(isOpen, onDismissRequest = { isOpen = false }, containerColor = colors.elevatedSurface) {
            (listOf(null) + options).forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option?.let { stringResource(label(it)) } ?: everything, color = colors.textPrimary)
                    },
                    trailingIcon = if (option == selection) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.primary) }
                    } else {
                        null
                    },
                    onClick = {
                        isOpen = false
                        onSelect(option)
                    },
                    modifier = Modifier.semantics { selected = option == selection },
                )
            }
        }
    }
}

@Composable
private fun ChallengeRow(item: WorkshopItem, onClick: () -> Unit) {
    val colors = BryqoTheme.colors
    val isLocked = item.status == ChallengeStatus.LOCKED
    val kind = stringResource(
        R.string.feature_practice_kicker,
        stringResource(item.challenge.level.label),
        stringResource(item.challenge.topic.label),
    )
    val note = when {
        isLocked -> stringResource(R.string.feature_practice_workshop_locked, item.missingLessonTitles.joinToString())
        item.isResting -> stringResource(R.string.feature_practice_workshop_resting)
        else -> null
    }
    val state = when (item.status) {
        ChallengeStatus.LOCKED -> stringResource(R.string.feature_practice_workshop_blocked)
        ChallengeStatus.SOLVED -> stringResource(R.string.feature_practice_workshop_solved)
        ChallengeStatus.OPEN -> null
    }
    BryqoRow(
        title = item.challenge.title,
        detail = listOfNotNull(kind, note).joinToString("\n"),
        tint = if (isLocked) LockedText else colors.textPrimary,
        onClick = if (isLocked) null else onClick,
        modifier = Modifier.semantics(mergeDescendants = true) { if (state != null) stateDescription = state },
        leading = {
            Icon(
                when (item.status) {
                    ChallengeStatus.LOCKED -> Icons.Rounded.Lock
                    ChallengeStatus.OPEN -> Icons.Rounded.PlayCircle
                    ChallengeStatus.SOLVED -> Icons.Rounded.CheckCircle
                },
                contentDescription = null,
                tint = when (item.status) {
                    ChallengeStatus.LOCKED -> colors.stone
                    ChallengeStatus.OPEN -> colors.sun
                    ChallengeStatus.SOLVED -> colors.success
                },
                modifier = Modifier.size(26.dp),
            )
        },
    )
}

private val LockedText = Color(0xFFB4BBB4)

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
