package com.jenniffermartinsf.bryqo.feature.review

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixAvatar
import com.jenniffermartinsf.bryqo.core.designsystem.component.BrixMood
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoBackButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoPrimaryButton
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoScreenTitle
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import java.time.LocalDateTime

@Composable
internal fun ReviewScreen(
    onLessonClick: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background)
            .statusBarsPadding(),
    ) {
        uiState?.let { ReviewContent(it, onLessonClick, onBack) }
    }
}

/**
 * O topo em Compose e a agenda em Views rolam juntos: os dois são itens do mesmo `RecyclerView`,
 * unidos pelo `ConcatAdapter`. Com fonte grande, o topo não prende a agenda num pedaço da tela.
 */
@Composable
internal fun ReviewContent(uiState: ReviewUiState, onLessonClick: (String) -> Unit, onBack: () -> Unit) {
    val colors = BryqoTheme.colors
    val summary by rememberUpdatedState(uiState.summary)
    val lessonClick by rememberUpdatedState(onLessonClick)
    val back by rememberUpdatedState(onBack)
    AndroidView(
        factory = { context ->
            val top = ComposeItemAdapter {
                BryqoTheme { ReviewTop(summary, onStart = { lessonClick(it) }, onBack = { back() }) }
            }
            RecyclerView(context).apply {
                layoutManager = LinearLayoutManager(context)
                adapter = ConcatAdapter(top, ReviewAgendaAdapter(colors) { lessonClick(it) })
                clipToPadding = false
                val side = (20 * resources.displayMetrics.density).toInt()
                setPadding(side, 0, side, side)
            }
        },
        update = { list ->
            val agenda = (list.adapter as ConcatAdapter).adapters.filterIsInstance<ReviewAgendaAdapter>().single()
            agenda.submitList(uiState.agenda)
        },
        modifier = Modifier
            .widthIn(max = BryqoLayout.readableWidth)
            .fillMaxSize()
            // Uma View não é recortada pelo Compose: sem isto a lista passa sob a barra de status.
            .clipToBounds(),
    )
}

/** Um único item da lista, desenhado em Compose. */
private class ComposeItemAdapter(private val content: @Composable () -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun getItemCount(): Int = 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val view = ComposeView(parent.context).apply {
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            setContent(content)
        }
        return object : RecyclerView.ViewHolder(view) {}
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) = Unit
}

@Composable
private fun ReviewTop(summary: ReviewSummary, onStart: (String) -> Unit, onBack: () -> Unit) {
    Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        BryqoBackButton(
            onClick = onBack,
            contentDescription = stringResource(R.string.feature_review_back),
            modifier = Modifier.offset(x = (-4).dp),
        )
        BryqoScreenTitle(stringResource(R.string.feature_review_title))
        if (isHugeFont) {
            Brix(summary)
            SummaryText(summary)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Brix(summary)
                SummaryText(summary, Modifier.weight(1f))
            }
        }
        if (summary is ReviewSummary.Due) {
            BryqoPrimaryButton(
                text = stringResource(R.string.feature_review_start),
                onClick = { onStart(summary.firstLessonId) },
            )
        }
    }
}

@Composable
private fun Brix(summary: ReviewSummary) {
    BrixAvatar(
        size = 84.dp,
        mood = when (summary) {
            is ReviewSummary.Due -> BrixMood.THINKING
            is ReviewSummary.UpToDate -> BrixMood.HAPPY
            ReviewSummary.Empty -> BrixMood.NEUTRAL
        },
    )
}

@Composable
private fun SummaryText(summary: ReviewSummary, modifier: Modifier = Modifier) {
    val colors = BryqoTheme.colors
    val title: String
    val detail: String
    when (summary) {
        is ReviewSummary.Due -> {
            title = pluralStringResource(R.plurals.feature_review_due, summary.count, summary.count)
            detail = stringResource(R.string.feature_review_due_detail, summary.minutes, summary.maxXp)
        }
        is ReviewSummary.UpToDate -> {
            title = stringResource(R.string.feature_review_up_to_date_title)
            detail = stringResource(
                R.string.feature_review_up_to_date_detail,
                summary.next.lessonTitle,
                summary.next.whenText(LocalContext.current),
            )
        }
        ReviewSummary.Empty -> {
            title = stringResource(R.string.feature_review_empty_title)
            detail = stringResource(R.string.feature_review_empty_detail)
        }
    }
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.semantics(mergeDescendants = true) {},
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, color = colors.textPrimary)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
    }
}

@Preview(widthDp = 390, heightDp = 860)
@Composable
private fun ReviewPreview() {
    fun review(id: String, title: String, section: AgendaSection, days: Int) =
        AgendaItem.Review(id, title, "Algoritmos", section, LocalDateTime.of(2026, 12, 15, 20, 0), days, 84)
    BryqoTheme {
        ReviewContent(
            ReviewUiState(
                ReviewSummary.Due(count = 2, minutes = 8, maxXp = 10, firstLessonId = "l1"),
                listOf(
                    AgendaItem.Header(AgendaSection.NOW, 2),
                    review("l1", "Busca Linear", AgendaSection.NOW, -2),
                    review("l2", "Busca Binária", AgendaSection.NOW, 0),
                    AgendaItem.Header(AgendaSection.TOMORROW, 1),
                    review("l3", "O que é um Algoritmo?", AgendaSection.TOMORROW, 1),
                ),
            ),
            onLessonClick = {},
            onBack = {},
        )
    }
}
