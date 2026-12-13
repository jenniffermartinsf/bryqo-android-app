package com.jenniffermartinsf.bryqo.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.model.DailyGoal

@Composable
internal fun ReadyStep(displayName: String, dailyGoal: DailyGoal) {
    val colors = BryqoTheme.colors
    StepBody(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(180.dp)
                .border(1.5.dp, OnboardingColors.OuterRing, CircleShape),
        ) {
            // O Brix comemora com a pessoa: o vale está pronto.
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(156.dp)
                    .background(colors.selectedSurface, CircleShape)
                    .border(2.dp, OnboardingColors.GoldRing, CircleShape),
            ) {
                BrixAvatar(mood = BrixMood.HAPPY, size = 128.dp)
            }
        }
        Spacer(Modifier.height(18.dp))
        StepTag(stringResource(R.string.feature_onboarding_ready_tag), color = OnboardingColors.Amber)
        Spacer(Modifier.height(8.dp))
        StepTitle(
            stringResource(R.string.feature_onboarding_ready_title, displayName),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.feature_onboarding_ready_description),
            style = MaterialTheme.typography.bodyMedium,
            color = OnboardingColors.Body,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        val shape = RoundedCornerShape(18.dp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, shape)
                .border(1.dp, colors.border, shape)
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.feature_onboarding_ready_goal_label).uppercase(),
                    style = MonoLabel.copy(fontSize = 11.sp),
                    color = colors.textSecondary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.feature_onboarding_ready_goal_value, dailyGoal.title, dailyGoal.minutes),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.feature_onboarding_ready_xp, dailyGoal.xp),
                style = MonoLabel.copy(letterSpacing = 0.sp),
                color = colors.primary,
                modifier = Modifier
                    .background(OnboardingColors.GreenTile, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
    }
}
