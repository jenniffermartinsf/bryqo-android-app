package com.jenniffermartinsf.bryqo.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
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
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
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
import com.jenniffermartinsf.bryqo.domain.repository.ProgressRepository
import com.jenniffermartinsf.bryqo.domain.repository.ReviewRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Uma janela para o vale na tela inicial: a sequência é um número gigante atrás das colinas, o Brix
 * sobe na barragem conforme o XP do dia e o céu segue a hora. Uma frase diz o que fazer; tocar abre.
 */
class BryqoWidget : GlanceAppWidget() {
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun progressRepository(): ProgressRepository

        fun reviewRepository(): ReviewRepository

        fun clock(): Clock
    }

    /** A cena é pintada no tamanho exato em que aparece. */
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dependencies = EntryPointAccessors.fromApplication(context, Dependencies::class.java)
        val states = states(dependencies)
        provideContent {
            val state by states.collectAsState(initial = null)
            state?.let { WidgetContent(it, valleyMoment(it, LocalTime.now(dependencies.clock()))) }
        }
    }

    companion object {
        internal fun states(dependencies: Dependencies): Flow<WidgetState> {
            val clock = dependencies.clock()
            return combine(
                dependencies.progressRepository().userState,
                dependencies.reviewRepository().observeDueCount(clock.instant()),
            ) { user, due -> widgetState(user, due, LocalDate.now(clock)) }
        }
    }
}

private val Ink = Color(0xFFF3F7F2)
private val InkSoft = Color(0xFFB9D3CC)

/** Abaixo desta altura só cabe uma linha sobre o rio. */
private val SHORT = 150.dp

@Composable
private fun WidgetContent(state: WidgetState, moment: ValleyMoment) {
    val context = LocalContext.current
    val size = LocalSize.current
    val density = context.resources.displayMetrics.density
    val scene = ValleyPainter(context)
        .paint(moment, (size.width.value * density).roundToInt(), (size.height.value * density).roundToInt())
    val open = Intent(Intent.ACTION_VIEW, moment.deepLink.toUri()).setPackage(context.packageName)
    val days = daysLabel(context, state, moment)
    val phrase = phrase(context, state, moment)
    val short = size.height < SHORT
    Box(
        contentAlignment = Alignment.BottomStart,
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(24.dp)
            .clickable(actionStartActivity(open))
            .semantics { contentDescription = describe(context, state, days, phrase) },
    ) {
        Image(
            provider = ImageProvider(scene),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = GlanceModifier.fillMaxSize(),
        )
        // A coluna para antes da barragem, que fica na direita do rio.
        Column(
            modifier = GlanceModifier
                .width(size.width * TEXT_WIDTH)
                .padding(start = 16.dp, bottom = if (short) 8.dp else 12.dp),
        ) {
            if (!short || moment.line != BrixLine.LAST_CALL) Text(days, style = text(InkSoft, 12), maxLines = 1)
            if (!short || moment.line == BrixLine.LAST_CALL) {
                Text(phrase, style = text(Ink, if (short) 12 else 14, FontWeight.Bold), maxLines = 2)
            }
        }
    }
}

private const val TEXT_WIDTH = 0.54f

private fun daysLabel(context: Context, state: WidgetState, moment: ValleyMoment): String =
    if (state is WidgetState.Progress && state.streakDays > 0) {
        context.resources.getQuantityString(R.plurals.widget_days_in_a_row, moment.number)
    } else {
        context.getString(R.string.widget_first_day)
    }

private fun phrase(context: Context, state: WidgetState, moment: ValleyMoment): String {
    val progress = state as? WidgetState.Progress
    return when (moment.line) {
        BrixLine.START -> context.getString(R.string.widget_start)
        BrixLine.DONE -> context.getString(R.string.widget_done)
        BrixLine.LAST_CALL -> context.getString(R.string.widget_last_call)
        BrixLine.FIRST_LOG -> context.getString(R.string.widget_first_log)
        BrixLine.KEEP_BUILDING ->
            context.getString(R.string.widget_keep_building, progress?.let { it.goalXp - it.dailyXp } ?: 0)
        BrixLine.REVIEWS -> {
            val due = progress?.dueReviews ?: 0
            context.resources.getQuantityString(R.plurals.widget_reviews, due, due)
        }
    }
}

/** O que o leitor de tela fala: o que a cena mostra só em desenho vai em números. */
private fun describe(context: Context, state: WidgetState, days: String, phrase: String): String =
    if (state is WidgetState.Progress) {
        context.getString(R.string.widget_description_progress, state.streakDays, state.dailyXp, state.goalXp, phrase)
    } else {
        "$days. $phrase"
    }

private fun text(color: Color, size: Int, weight: FontWeight = FontWeight.Medium) =
    TextStyle(color = ColorProvider(color), fontSize = size.sp, fontWeight = weight)
