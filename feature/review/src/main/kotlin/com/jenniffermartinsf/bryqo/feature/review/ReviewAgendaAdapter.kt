package com.jenniffermartinsf.bryqo.feature.review

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoColors
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/**
 * A agenda em Views, com o layout em código. O `DiffUtil` compara as listas: ao voltar de uma
 * revisão, só a linha que mudou de dia se move.
 */
internal class ReviewAgendaAdapter(private val palette: BryqoColors, private val onLessonClick: (String) -> Unit) :
    ListAdapter<AgendaItem, RecyclerView.ViewHolder>(AgendaDiff) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is AgendaItem.Header -> HEADER
        is AgendaItem.Review -> REVIEW
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder = if (viewType ==
        HEADER
    ) {
        HeaderHolder(parent.context, palette)
    } else {
        ReviewHolder(parent.context, palette, onLessonClick)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is AgendaItem.Header -> (holder as HeaderHolder).bind(item)
            is AgendaItem.Review -> (holder as ReviewHolder).bind(item)
        }
    }

    private companion object {
        const val HEADER = 1
        const val REVIEW = 2
    }
}

private object AgendaDiff : DiffUtil.ItemCallback<AgendaItem>() {
    override fun areItemsTheSame(oldItem: AgendaItem, newItem: AgendaItem): Boolean = when (oldItem) {
        is AgendaItem.Header -> newItem is AgendaItem.Header && oldItem.section == newItem.section
        is AgendaItem.Review -> newItem is AgendaItem.Review && oldItem.lessonId == newItem.lessonId
    }

    override fun areContentsTheSame(oldItem: AgendaItem, newItem: AgendaItem): Boolean = oldItem == newItem
}

private class HeaderHolder(context: Context, private val palette: BryqoColors) :
    RecyclerView.ViewHolder(LinearLayout(context)) {
    private val title = text(context, 18f, palette.textPrimary, bold = true)
    private val count = text(context, 13f, palette.textSecondary).apply { typeface = Typeface.MONOSPACE }

    init {
        (itemView as LinearLayout).apply {
            layoutParams = rowParams(top = dp(24), bottom = dp(12))
            gravity = Gravity.CENTER_VERTICAL
            addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(count)
        }
        ViewCompat.setAccessibilityHeading(itemView, true)
    }

    fun bind(item: AgendaItem.Header) {
        title.setText(item.section.title)
        title.setTextColor((if (item.section == AgendaSection.NOW) palette.sun else palette.textPrimary).toArgb())
        count.text = String.format(PtBr, "%d", item.count)
        itemView.contentDescription =
            itemView.context.getString(R.string.feature_review_header_a11y, title.text, item.count)
    }
}

/** Só uma revisão vencida abre: refazer antes da hora estragaria o intervalo do SM-2. */
private class ReviewHolder(context: Context, private val palette: BryqoColors, onLessonClick: (String) -> Unit) :
    RecyclerView.ViewHolder(LinearLayout(context)) {
    private val mark = View(context)
    private val title = text(context, 17f, palette.textPrimary, bold = true).apply {
        maxLines = 2
        ellipsize = TextUtils.TruncateAt.END
    }
    private val detail = text(context, 14f, palette.textSecondary)
    private val strength = text(context, 12f, palette.primary).apply { typeface = Typeface.MONOSPACE }
    private var item: AgendaItem.Review? = null

    init {
        val shape = GradientDrawable().apply {
            cornerRadius = itemView.dp(16).toFloat()
            setColor(palette.surface.toArgb())
            setStroke(itemView.dp(1), palette.border.toArgb())
        }
        val texts = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(title)
            addView(detail, matchWidth().apply { topMargin = dp(2) })
        }
        (itemView as LinearLayout).apply {
            layoutParams = rowParams(bottom = dp(8))
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(64)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = RippleDrawable(
                ColorStateList.valueOf(palette.textPrimary.copy(alpha = 0.12f).toArgb()),
                shape,
                null,
            )
            // Um tronquinho em pé: cheio na cor do sol quando é a hora de revisar.
            addView(mark, LinearLayout.LayoutParams(dp(5), dp(36)).apply { marginEnd = dp(14) })
            addView(texts, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(strength, LinearLayout.LayoutParams(WRAP, WRAP).apply { marginStart = dp(12) })
            setOnClickListener { item?.let { onLessonClick(it.lessonId) } }
        }
    }

    fun bind(review: AgendaItem.Review) {
        item = review
        val context = itemView.context
        val due = review.section == AgendaSection.NOW
        title.text = review.lessonTitle
        detail.text = context.getString(R.string.feature_review_row_detail, review.unitTitle, review.whenText(context))
        detail.setTextColor((if (due) palette.sun else palette.textSecondary).toArgb())
        strength.text = context.getString(R.string.feature_review_strength, review.strength)
        strength.setTextColor(
            when {
                review.strength >= 80 -> palette.primary
                review.strength >= 50 -> palette.sun
                else -> palette.coral
            }.toArgb(),
        )
        mark.background = GradientDrawable().apply {
            cornerRadius = itemView.dp(3).toFloat()
            setColor((if (due) palette.sun else palette.wood).toArgb())
        }
        itemView.isClickable = due
        itemView.isFocusable = due
        itemView.contentDescription =
            context.getString(R.string.feature_review_row_a11y, title.text, detail.text, review.strength)
    }
}

private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
private val PtBr = Locale.forLanguageTag("pt-BR")
private val Hour = DateTimeFormatter.ofPattern("HH:mm", PtBr)
private val Weekday = DateTimeFormatter.ofPattern("EEEE", PtBr)
private val DayAndMonth = DateTimeFormatter.ofPattern("d 'de' MMMM", PtBr)

private val AgendaSection.title: Int
    get() = when (this) {
        AgendaSection.NOW -> R.string.feature_review_section_now
        AgendaSection.LATER_TODAY -> R.string.feature_review_section_later_today
        AgendaSection.TOMORROW -> R.string.feature_review_section_tomorrow
        AgendaSection.THIS_WEEK -> R.string.feature_review_section_this_week
        AgendaSection.LATER -> R.string.feature_review_section_later
    }

/** Quando a revisão vence, na precisão que interessa: hora hoje, dia da semana logo, data depois. */
internal fun AgendaItem.Review.whenText(context: Context): String = when (section) {
    AgendaSection.NOW -> if (daysUntil < 0) {
        context.resources.getQuantityString(R.plurals.feature_review_when_late, -daysUntil, -daysUntil)
    } else {
        context.getString(R.string.feature_review_when_today)
    }
    AgendaSection.LATER_TODAY -> context.getString(R.string.feature_review_when_time, dueAt.format(Hour))
    AgendaSection.TOMORROW -> context.getString(R.string.feature_review_when_tomorrow)
    AgendaSection.THIS_WEEK -> dueAt.format(Weekday)
    AgendaSection.LATER -> dueAt.format(DayAndMonth)
}

private fun View.dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

private fun matchWidth() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, WRAP)

private fun rowParams(top: Int = 0, bottom: Int = 0) =
    RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, WRAP).apply {
        topMargin = top
        bottomMargin = bottom
    }

/** Tamanhos em `sp`, como no resto do app: a agenda também cresce com a fonte do sistema. */
private fun text(context: Context, size: Float, color: Color, bold: Boolean = false) = TextView(context).apply {
    textSize = size
    setTextColor(color.toArgb())
    if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
}
