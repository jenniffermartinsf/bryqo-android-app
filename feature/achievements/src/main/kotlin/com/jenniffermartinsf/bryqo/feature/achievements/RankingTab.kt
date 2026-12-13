package com.jenniffermartinsf.bryqo.feature.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.UserProgress
import java.time.LocalDate

private object RankingColors {
    val GoldBorder = Color(0xFF735D2A)
    val TrophyBox = Color(0xFF3D3822)
    val Chip = Color(0xFF262B27)
    val PodiumBadge = Color(0xFF313631)
    val LeaderBorder = Color(0xFF9E7C30)
    val YouRow = Color(0xFF28332A)
    val AvatarPlain = Color(0xFF262B27)
    val AvatarPlainBorder = Color(0xFF393F3A)
}

/** Cores do avatar de cada degrau do pódio: fundo, aro e inicial. */
private data class AvatarTint(val background: Color, val ring: Color, val letter: Color)

private val GoldTint = AvatarTint(Color(0xFF473F23), Color(0xFFF5B83D), Color(0xFFF5B83D))
private val BlueTint = AvatarTint(Color(0xFF33434A), Color(0xFF5E86A3), Color(0xFFA8CBEA))
private val GreenTint = AvatarTint(Color(0xFF334537), Color(0xFF55795D), Color(0xFF85C393))

private val MonoXp = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)

private val RankingCardShape = RoundedCornerShape(20.dp)

@Composable
internal fun RankingTab(ranking: RankingUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        LeagueHeader(ranking.position)
        Podium(ranking.podium)
        if (ranking.others.isNotEmpty()) RankingList(ranking.others)
    }
}

@Composable
private fun LeagueHeader(position: Int) {
    val colors = BryqoTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RankingCardShape)
            .border(1.dp, RankingColors.GoldBorder, RankingCardShape)
            .padding(16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .background(RankingColors.TrophyBox, RoundedCornerShape(12.dp)),
        ) {
            Icon(
                Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = colors.sun,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.feature_achievements_ranking_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.feature_achievements_ranking_league),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textSecondary,
            )
        }
        val positionLabel = stringResource(R.string.feature_achievements_ranking_position_a11y, position)
        Text(
            stringResource(R.string.feature_achievements_ranking_position, position),
            style = MonoXp.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = colors.sun,
            modifier = Modifier
                .background(RankingColors.Chip, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .clearAndSetSemantics { contentDescription = positionLabel },
        )
    }
}

/** Segundo, primeiro e terceiro lado a lado, com o primeiro mais alto no meio. */
@Composable
private fun Podium(podium: List<RankingEntry>) {
    val order = listOfNotNull(podium.getOrNull(1), podium.getOrNull(0), podium.getOrNull(2))
    Row(
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.fillMaxWidth(),
    ) {
        order.forEach { entry -> PodiumCard(entry) }
    }
}

@Composable
private fun RowScope.PodiumCard(entry: RankingEntry) {
    val colors = BryqoTheme.colors
    val leader = entry.position == 1
    val tint = when (entry.position) {
        1 -> GoldTint
        2 -> BlueTint
        else -> GreenTint
    }
    val shape = RoundedCornerShape(18.dp)
    val name = displayName(entry, short = true)
    val description = rowDescription(entry)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .heightIn(min = if (leader) 152.dp else 140.dp)
            .background(colors.surface, shape)
            .border(if (leader) 2.dp else 1.dp, if (leader) RankingColors.LeaderBorder else colors.border, shape)
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        if (leader) {
            Icon(
                Icons.Rounded.MilitaryTech,
                contentDescription = null,
                tint = colors.sun,
                modifier = Modifier.size(22.dp),
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .background(RankingColors.PodiumBadge, CircleShape),
            ) {
                Text(
                    entry.position.toString(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textSecondary,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Avatar(entry, size = if (leader) 48.dp else 44.dp, tint = tint)
        Spacer(Modifier.height(8.dp))
        Text(
            name,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (leader) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = if (leader) 18.sp else 15.sp,
            ),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            stringResource(R.string.feature_achievements_ranking_xp, entry.weeklyXp),
            style = MonoXp.copy(fontSize = 12.sp),
            color = if (leader) colors.sun else colors.textSecondary,
        )
    }
}

@Composable
private fun RankingList(entries: List<RankingEntry>) {
    val colors = BryqoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RankingCardShape)
            .background(colors.surface)
            .border(1.dp, colors.border, RankingCardShape),
    ) {
        entries.forEachIndexed { index, entry ->
            if (index > 0) HorizontalDivider(color = colors.border)
            RankingRow(entry)
        }
    }
}

@Composable
private fun RankingRow(entry: RankingEntry) {
    val colors = BryqoTheme.colors
    val description = rowDescription(entry)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (entry.isYou) RankingColors.YouRow else Color.Transparent)
            .then(
                if (entry.isYou) {
                    // Faixa verde à esquerda da linha da pessoa.
                    Modifier.drawBehind { drawRect(colors.primary, size = Size(4.dp.toPx(), size.height)) }
                } else {
                    Modifier
                },
            )
            .clearAndSetSemantics { contentDescription = description },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        ) {
            Text(
                entry.position.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                color = if (entry.isYou) colors.primary else colors.textSecondary,
                modifier = Modifier.widthIn(min = 22.dp),
            )
            Spacer(Modifier.width(10.dp))
            Avatar(entry, size = 40.dp, tint = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    displayName(entry, short = false),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitle(entry),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (entry.isYou) colors.primary else colors.textSecondary,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.feature_achievements_ranking_xp, entry.weeklyXp),
                style = MonoXp.copy(fontSize = 15.sp),
                color = if (entry.isYou) colors.river else colors.textPrimary,
            )
        }
    }
}

/** A pessoa aparece com o Brix; os amigos, com a inicial do nome. */
@Composable
private fun Avatar(entry: RankingEntry, size: Dp, tint: AvatarTint?) {
    val colors = BryqoTheme.colors
    val background = when {
        entry.isYou -> colors.selectedSurface
        tint != null -> tint.background
        else -> RankingColors.AvatarPlain
    }
    val ring = when {
        entry.isYou -> colors.primary
        tint != null -> tint.ring
        else -> RankingColors.AvatarPlainBorder
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .border(if (tint != null || entry.isYou) 1.5.dp else 1.dp, ring, CircleShape),
    ) {
        if (entry.isYou) {
            BrixAvatar(mood = BrixMood.HAPPY, size = size * 0.86f)
        } else {
            Text(
                entry.name.first().uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = initialSize(size)),
                color = tint?.letter ?: colors.textSecondary,
            )
        }
    }
}

private fun initialSize(size: Dp): TextUnit = (size.value * 0.42f).sp

@Composable
private fun displayName(entry: RankingEntry, short: Boolean): String = when {
    !entry.isYou -> entry.name
    entry.name.isBlank() || short -> stringResource(R.string.feature_achievements_ranking_you)
    else -> stringResource(R.string.feature_achievements_ranking_you_named, entry.name)
}

@Composable
private fun subtitle(entry: RankingEntry): String {
    val streak = entry.streakDays
    return if (streak != null) {
        if (streak == 0) {
            stringResource(R.string.feature_achievements_ranking_no_streak)
        } else {
            pluralStringResource(R.plurals.feature_achievements_ranking_streak, streak, streak)
        }
    } else {
        stringResource(R.string.feature_achievements_ranking_level, entry.levelName.orEmpty())
    }
}

@Composable
private fun rowDescription(entry: RankingEntry): String = stringResource(
    R.string.feature_achievements_ranking_row_a11y,
    entry.position,
    displayName(entry, short = false),
    entry.weeklyXp,
)

@Preview(widthDp = 390, heightDp = 760)
@Composable
private fun RankingPreview() {
    val today = LocalDate.of(2026, 12, 13)
    BryqoTheme {
        Box(
            Modifier
                .background(BryqoTheme.colors.background)
                .padding(20.dp),
        ) {
            RankingTab(
                rankingUiState(
                    "Jenni",
                    UserProgress(streakDays = 1, xpByDate = mapOf(today to 30)),
                    today,
                ),
            )
        }
    }
}
