package com.jenniffermartinsf.bryqo.feature.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoDivider
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetric
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoMetricStrip
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoProgressBar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoRow
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreen
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreenTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoSectionTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.formatted
import com.jenniffermartinsf.bryqo.core.designsystem.component.isLargeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.LocalDate

private const val WEEK = 7

/** O nome de um marco ainda não ganho: mais apagado, mas legível. */
private val PendingTitle = Color(0xFFB4BBB4)

private val MonoBold = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontSize = 13.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.Bold,
)

@Composable
internal fun AchievementsScreen(viewModel: AchievementsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BryqoScreen { uiState?.let { AchievementsContent(it) } }
}

@Composable
internal fun AchievementsContent(uiState: AchievementsUiState) {
    val colors = BryqoTheme.colors
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
    ) {
        BryqoScreenTitle(stringResource(R.string.feature_achievements_title))
        LevelHeader(uiState)
        BryqoDivider()
        BryqoMetricStrip(
            listOf(
                BryqoMetric(
                    uiState.streakDays.formatted(),
                    pluralStringResource(R.plurals.feature_achievements_streak, uiState.streakDays),
                    colors.coral,
                ),
                BryqoMetric(uiState.xp.formatted(), stringResource(R.string.feature_achievements_total_xp), colors.sun),
                BryqoMetric(
                    uiState.completedLessons.formatted(),
                    pluralStringResource(R.plurals.feature_achievements_lessons, uiState.completedLessons),
                    colors.success,
                ),
            ),
        )
        BryqoDivider()
        StudyDays(uiState.activity)
        BryqoDivider()
        Column {
            BryqoSectionTitle(stringResource(R.string.feature_achievements_milestones))
            uiState.achievements.forEachIndexed { index, item ->
                if (index > 0) BryqoDivider()
                MilestoneRow(item)
            }
        }
    }
}

@Composable
private fun LevelHeader(uiState: AchievementsUiState) {
    val colors = BryqoTheme.colors
    val level = uiState.level
    val isLast = level.xpForNextLevel <= level.xpForLevel
    val texts: @Composable (Modifier) -> Unit = {
        Column(it, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.feature_achievements_level, level.number, level.name),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
            )
            Text(
                stringResource(levelCaption(level.number)),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
    val xp: @Composable () -> Unit = {
        Text(
            if (isLast) {
                stringResource(R.string.feature_achievements_level_max, uiState.xp.formatted())
            } else {
                stringResource(
                    R.string.feature_achievements_level_xp,
                    uiState.xp.formatted(),
                    level.xpForNextLevel.formatted(),
                )
            },
            style = MonoBold,
            color = colors.success,
        )
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        if (isLargeFont) {
            texts(Modifier)
            xp()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                texts(Modifier.weight(1f))
                xp()
            }
        }
        BryqoProgressBar(
            if (isLast) 1f else level.progress.toFloat(),
            Modifier.clearAndSetSemantics {},
            color = colors.success,
            height = 6.dp,
        )
    }
}

private fun levelCaption(level: Int): Int = when (level) {
    1 -> R.string.feature_achievements_level_1
    2 -> R.string.feature_achievements_level_2
    3 -> R.string.feature_achievements_level_3
    4 -> R.string.feature_achievements_level_4
    else -> R.string.feature_achievements_level_5
}

/** As últimas cinco semanas, do dia mais antigo até hoje, que tem um contorno. */
@Composable
private fun StudyDays(days: List<ActivityDay>) {
    val colors = BryqoTheme.colors
    val activeCount = days.count { it.active }
    val title = stringResource(R.string.feature_achievements_last_days, days.size)
    val count: @Composable () -> Unit = {
        Text(
            pluralStringResource(R.plurals.feature_achievements_active_days, activeCount, activeCount),
            style = MonoBold,
            color = colors.success,
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (isLargeFont) {
            BryqoSectionTitle(title)
            count()
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BryqoSectionTitle(title, Modifier.weight(1f))
                count()
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.clearAndSetSemantics {}) {
            days.chunked(WEEK).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    week.forEach { day ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(26.dp)
                                .background(if (day.active) colors.primary else colors.surface, CircleShape)
                                .then(
                                    if (day.isToday) {
                                        Modifier.border(1.5.dp, colors.primary.copy(alpha = 0.7f), CircleShape)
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
private fun MilestoneRow(item: AchievementUi) {
    val colors = BryqoTheme.colors
    val status = if (item.earned) {
        stringResource(R.string.feature_achievements_unlocked)
    } else {
        stringResource(R.string.feature_achievements_in_progress, item.current, item.target)
    }
    val spokenStatus = if (item.earned) {
        status
    } else {
        stringResource(R.string.feature_achievements_in_progress_a11y, item.current, item.target)
    }
    BryqoRow(
        title = item.achievement.title,
        detail = item.achievement.description,
        tint = if (item.earned) colors.textPrimary else PendingTitle,
        leading = {
            Icon(
                if (item.earned) milestoneIcon(item.achievement.id) else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (item.earned) colors.success else colors.stone,
                modifier = Modifier.size(24.dp),
            )
        },
        trailing = {
            Text(
                status,
                style = MonoBold.copy(fontWeight = FontWeight.SemiBold),
                color = if (item.earned) colors.success else colors.textSecondary,
                modifier = Modifier.semantics { contentDescription = spokenStatus },
            )
        },
        modifier = Modifier.semantics(mergeDescendants = true) {},
    )
}

private fun milestoneIcon(id: String): ImageVector = when (id) {
    "first_lesson" -> Icons.Rounded.Verified
    "streak_3" -> Icons.Rounded.Bolt
    "streak_7" -> Icons.Rounded.LocalFireDepartment
    "lessons_5" -> Icons.Rounded.Construction
    "lessons_10" -> Icons.AutoMirrored.Rounded.DirectionsRun
    "xp_100" -> Icons.Rounded.Star
    "xp_500" -> Icons.Rounded.Stars
    "materials_5" -> Icons.Rounded.Backpack
    else -> Icons.Rounded.WorkspacePremium
}

@Preview(widthDp = 390, heightDp = 1300)
@Preview(widthDp = 360, heightDp = 2600, fontScale = 2f)
@Composable
private fun AchievementsPreview() {
    val today = LocalDate.of(2026, 11, 2)
    BryqoTheme {
        BryqoScreen {
            AchievementsContent(
                achievementsUiState(
                    UserProgress(
                        completedLessonIds = setOf("a", "b"),
                        xp = 30,
                        streakDays = 1,
                        activityDates = setOf(today, today.minusDays(3)),
                        earnedAchievementIds = setOf("first_lesson"),
                    ),
                    today,
                ),
            )
        }
    }
}
