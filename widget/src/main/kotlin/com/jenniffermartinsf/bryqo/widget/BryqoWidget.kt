package com.jenniffermartinsf.bryqo.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Sequência, meta do dia e revisões na tela inicial. Pequeno, mostra a sequência e a meta; largo,
 * ganha o Brix e o convite para revisar ou continuar a trilha. Tocar abre o app no lugar certo.
 */
class BryqoWidget : GlanceAppWidget() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun progressRepository(): ProgressRepository

        fun reviewRepository(): ReviewRepository

        fun clock(): Clock
    }

    override val sizeMode = SizeMode.Responsive(setOf(SMALL, WIDE))

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dependencies = EntryPointAccessors.fromApplication(context, Dependencies::class.java)
        val states = states(dependencies)
        provideContent {
            val state by states.collectAsState(initial = null)
            state?.let { WidgetContent(it) }
        }
    }

    companion object {
        private val SMALL = DpSize(110.dp, 110.dp)
        private val WIDE = DpSize(250.dp, 110.dp)

        internal fun states(dependencies: Dependencies): Flow<WidgetState> {
            val clock = dependencies.clock()
            return combine(
                dependencies.progressRepository().userState,
                dependencies.reviewRepository().observeDueCount(clock.instant()),
            ) { user, due -> widgetState(user, due, LocalDate.now(clock)) }
        }
    }
}

private object WidgetColors {
    val Background = Color(0xFF181D19)
    val Primary = Color(0xFF90D6A1)
    val Track = Color(0xFF2E352F)
    val Sun = Color(0xFFF5B83D)
    val Warning = Color(0xFFFFB545)
    val TextPrimary = Color(0xFFE6EAE7)
    val TextSecondary = Color(0xFF9BA39D)
}

@Composable
private fun WidgetContent(state: WidgetState) {
    val context = LocalContext.current
    val link = (state as? WidgetState.Progress)?.deepLink ?: "bryqo://learn"
    val open = Intent(Intent.ACTION_VIEW, link.toUri()).setPackage(context.packageName)
    val wide = LocalSize.current.width >= 250.dp
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .background(WidgetColors.Background)
            .clickable(actionStartActivity(open))
            .padding(14.dp),
    ) {
        if (wide) {
            Image(
                provider = ImageProvider(brixFor(state)),
                contentDescription = context.getString(R.string.widget_brix),
                modifier = GlanceModifier.size(72.dp),
            )
            Spacer(GlanceModifier.width(12.dp))
        }
        when (state) {
            WidgetState.NotStarted -> NotStarted()
            is WidgetState.Progress -> Progress(state, wide)
        }
    }
}

private fun brixFor(state: WidgetState): Int = when {
    state !is WidgetState.Progress -> DesignR.drawable.brix_neutral
    state.goalReached -> DesignR.drawable.brix_happy
    state.streakAtRisk -> DesignR.drawable.brix_thinking
    else -> DesignR.drawable.brix_neutral
}

@Composable
private fun NotStarted() {
    val context = LocalContext.current
    Column {
        Text(context.getString(R.string.widget_start_title), style = title(16))
        Spacer(GlanceModifier.height(4.dp))
        Text(context.getString(R.string.widget_start_message), style = caption(WidgetColors.TextSecondary))
    }
}

@Composable
private fun Progress(state: WidgetState.Progress, wide: Boolean) {
    val context = LocalContext.current
    val resources = context.resources
    val streak = resources.getQuantityString(R.plurals.widget_streak, state.streakDays, state.streakDays)
    Column(modifier = GlanceModifier.fillMaxWidth()) {
        Text(
            "🔥 $streak",
            style = title(if (wide) 20 else 18),
            modifier = GlanceModifier.semantics {
                contentDescription =
                    "$streak ${context.getString(R.string.widget_streak_label)}"
            },
        )
        Text(
            context.getString(if (state.streakAtRisk) R.string.widget_streak_at_risk else R.string.widget_streak_label),
            style = caption(if (state.streakAtRisk) WidgetColors.Warning else WidgetColors.TextSecondary),
        )
        Spacer(GlanceModifier.height(10.dp))
        LinearProgressIndicator(
            progress = state.goalFraction,
            color = ColorProvider(if (state.goalReached) WidgetColors.Primary else WidgetColors.Sun),
            backgroundColor = ColorProvider(WidgetColors.Track),
            modifier = GlanceModifier.fillMaxWidth().height(8.dp).cornerRadius(4.dp),
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            if (state.goalReached) {
                context.getString(R.string.widget_goal_reached)
            } else {
                context.getString(R.string.widget_goal, state.dailyXp, state.goalXp)
            },
            style = caption(WidgetColors.TextPrimary),
        )
        if (wide) {
            Spacer(GlanceModifier.height(6.dp))
            Text(
                if (state.dueReviews > 0) {
                    resources.getQuantityString(R.plurals.widget_reviews, state.dueReviews, state.dueReviews) + " ›"
                } else {
                    context.getString(R.string.widget_continue) + " ›"
                },
                style = TextStyle(
                    color = ColorProvider(WidgetColors.Primary),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
    }
}

private fun title(size: Int) =
    TextStyle(color = ColorProvider(WidgetColors.TextPrimary), fontSize = size.sp, fontWeight = FontWeight.Bold)

private fun caption(color: Color) = TextStyle(color = ColorProvider(color), fontSize = 12.sp)
