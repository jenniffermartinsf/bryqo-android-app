package com.jenniffermartinsf.bryqo.feature.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.LocalDate

private object AchievementColors {
    val Segment = Color(0xFF262B27)
    val SegmentSelected = Color(0xFF313631)
    val SegmentText = Color(0xFFB4B9B2)
    val LevelBadge = Color(0xFF2D3B3F)
    val LevelBadgeBorder = Color(0xFF34454B)
    val Track = Color(0xFF313631)
    val DayOff = Color(0xFF313631)
    val LockedCard = Color(0xFF191E1A)
    val UnlockedBorder = Color(0xFF4F7157)
}

private val MonoSmall = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 1.sp,
    fontWeight = FontWeight.Medium,
)

private val CardShape = RoundedCornerShape(20.dp)

@Composable
internal fun AchievementsScreen(viewModel: AchievementsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    uiState?.let { AchievementsContent(it) }
}

@Composable
internal fun AchievementsContent(uiState: AchievementsUiState) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .widthIn(max = BryqoLayout.readableWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                stringResource(R.string.feature_achievements_title),
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = BryqoTheme.colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            SegmentedTabs(
                labels = listOf(
                    stringResource(R.string.feature_achievements_tab_achievements),
                    stringResource(R.string.feature_achievements_tab_ranking),
                ),
                selected = tab,
                onSelect = { tab = it },
            )
            if (tab == 0) {
                LevelCard(uiState)
                StatsRow(uiState)
                ActivityCard(uiState.activity)
                Milestones(uiState.achievements)
            } else {
                RankingPlaceholder()
            }
        }
    }
}

@Composable
private fun SegmentedTabs(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AchievementColors.Segment, shape)
            .border(1.dp, BryqoTheme.colors.border, shape)
            .padding(5.dp)
            .selectableGroup(),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) AchievementColors.SegmentSelected else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) }),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                    color = if (isSelected) BryqoTheme.colors.textPrimary else AchievementColors.SegmentText,
                )
            }
        }
    }
}

@Composable
private fun LevelCard(uiState: AchievementsUiState) {
    val colors = BryqoTheme.colors
    val level = uiState.level
    val maxed = level.xpForNextLevel <= level.xpForLevel
    Card {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.feature_achievements_level, level.number),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (maxed) {
                        stringResource(R.string.feature_achievements_level_max, uiState.xp)
                    } else {
                        stringResource(R.string.feature_achievements_level_xp, uiState.xp, level.xpForNextLevel)
                    },
                    style = MonoSmall,
                    color = colors.textSecondary,
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(AchievementColors.LevelBadge, RoundedCornerShape(14.dp))
                    .border(1.dp, AchievementColors.LevelBadgeBorder, RoundedCornerShape(14.dp)),
            ) {
                Icon(
                    Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = colors.river,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        BryqoProgressBar(
            if (maxed) 1f else level.progress.toFloat(),
            color = colors.primary,
            trackColor = AchievementColors.Track,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            stringResource(levelDescription(level.number)),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
}

private fun levelDescription(level: Int): Int = when (level) {
    1 -> R.string.feature_achievements_level_1
    2 -> R.string.feature_achievements_level_2
    3 -> R.string.feature_achievements_level_3
    4 -> R.string.feature_achievements_level_4
    else -> R.string.feature_achievements_level_5
}

@Composable
private fun StatsRow(uiState: AchievementsUiState) {
    val colors = BryqoTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
        StatCard(
            Icons.Rounded.LocalFireDepartment,
            colors.coral,
            uiState.streakDays,
            stringResource(R.string.feature_achievements_streak),
        )
        StatCard(Icons.Rounded.Bolt, colors.sun, uiState.xp, stringResource(R.string.feature_achievements_total_xp))
        StatCard(
            Icons.Rounded.Verified,
            colors.primary,
            uiState.completedLessons,
            stringResource(R.string.feature_achievements_lessons),
        )
    }
}

@Composable
private fun RowScope.StatCard(icon: ImageVector, tint: Color, value: Int, label: String) {
    val colors = BryqoTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(colors.surface, CardShape)
            .border(1.dp, colors.border, CardShape)
            .padding(vertical = 14.dp, horizontal = 8.dp)
            .clearAndSetSemantics { contentDescription = "$label: $value" },
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(6.dp))
        Text(
            value.toString(),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp),
            color = colors.textPrimary,
        )
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

/** Grade de 5 semanas: cada quadrado é um dia, do mais antigo (topo) até hoje (último). */
@Composable
private fun ActivityCard(days: List<ActivityDay>) {
    val colors = BryqoTheme.colors
    val activeCount = days.count { it.active }
    val description =
        pluralStringResource(R.plurals.feature_achievements_activity_a11y, activeCount, activeCount, days.size)
    Card {
        Text(
            stringResource(R.string.feature_achievements_last_days, days.size),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(16.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        ) {
            days.chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    week.forEach { day ->
                        val shape = RoundedCornerShape(8.dp)
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1.55f)
                                .background(if (day.active) colors.primary else AchievementColors.DayOff, shape)
                                .then(
                                    if (day.isToday && !day.active) {
                                        Modifier.border(1.5.dp, colors.primary.copy(alpha = 0.6f), shape)
                                    } else {
                                        Modifier
                                    },
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Milestones(achievements: List<AchievementUi>) {
    Text(
        stringResource(R.string.feature_achievements_milestones),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        color = BryqoTheme.colors.textPrimary,
        modifier = Modifier
            .padding(top = 8.dp)
            .semantics { heading() },
    )
    achievements.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
            pair.forEach { MilestoneCard(it, Modifier.weight(1f)) }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun MilestoneCard(item: AchievementUi, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val title = item.achievement.title
    val description = if (item.earned) {
        stringResource(R.string.feature_achievements_unlocked_a11y, title, item.achievement.description)
    } else {
        stringResource(
            R.string.feature_achievements_in_progress_a11y,
            title,
            item.current,
            item.target,
            item.achievement.description,
        )
    }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(if (item.earned) colors.surface else AchievementColors.LockedCard, CardShape)
            .border(1.dp, if (item.earned) AchievementColors.UnlockedBorder else colors.border, CardShape)
            .padding(16.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Icon(
            if (item.earned) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (item.earned) colors.primary else colors.textSecondary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
            color = if (item.earned) colors.textPrimary else colors.textSecondary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            item.achievement.description,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (item.earned) {
                stringResource(R.string.feature_achievements_unlocked)
            } else {
                stringResource(R.string.feature_achievements_in_progress, item.current, item.target)
            },
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (item.earned) colors.primary else colors.textSecondary,
        )
    }
}

@Composable
private fun RankingPlaceholder() {
    val colors = BryqoTheme.colors
    Card {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .background(AchievementColors.LevelBadge, CircleShape),
        ) {
            Icon(
                Icons.Rounded.Leaderboard,
                contentDescription = null,
                tint = colors.river,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            stringResource(R.string.feature_achievements_ranking_title),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp),
            color = colors.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.feature_achievements_ranking_description),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BryqoTheme.colors.surface, CardShape)
            .border(1.dp, BryqoTheme.colors.border, CardShape)
            .padding(20.dp),
    ) { content() }
}

@Preview(widthDp = 390, heightDp = 1100)
@Composable
private fun AchievementsPreview() {
    val today = LocalDate.of(2026, 11, 2)
    BryqoTheme {
        AchievementsContent(
            achievementsUiState(
                UserProgress(
                    completedLessonIds = setOf("a", "b"),
                    xp = 30,
                    streakDays = 1,
                    lastActivityDate = today,
                    earnedAchievementIds = setOf("first_lesson"),
                ),
                today,
            ),
        )
    }
}
