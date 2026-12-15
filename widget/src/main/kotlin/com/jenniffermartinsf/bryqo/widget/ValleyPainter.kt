package com.jenniffermartinsf.bryqo.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pinta a cena do widget: céu da hora, a sequência gigante atrás das colinas, o rio e o Brix em
 * cima da barragem. O Glance não desenha formas livres, então a cena vai pronta, como imagem.
 * As frases ficam fora dela, como texto de verdade.
 */
internal class ValleyPainter(private val context: Context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    fun paint(moment: ValleyMoment, widthPx: Int, heightPx: Int): Bitmap {
        // O Android recusa widgets com imagens grandes demais; acima disto a cena é ampliada.
        val scale = min(1f, sqrt(MAX_PIXELS / (widthPx.toFloat() * heightPx)))
        val bitmap =
            createBitmap((widthPx * scale).toInt().coerceAtLeast(1), (heightPx * scale).toInt().coerceAtLeast(1))
        Scene(Canvas(bitmap), bitmap.width.toFloat(), bitmap.height.toFloat(), moment).draw()
        return bitmap
    }

    private inner class Scene(val canvas: Canvas, val w: Float, val h: Float, val moment: ValleyMoment) {
        /** 0 à noite, 1 de dia: escurece a paisagem junto com o céu. */
        val light = daylight(moment.hour)
        val surface = h * WATER_LINE
        val unit = min(w, h)

        fun draw() {
            sky()
            number()
            hill(ColorUtils.blendARGB(HILL_BACK_NIGHT, HILL_BACK_DAY, light), 0.52f, 0.44f, 0.46f)
            hill(ColorUtils.blendARGB(HILL_FRONT_NIGHT, HILL_FRONT_DAY, light), 0.61f, 0.55f, 0.51f)
            brix()
            water()
            dam()
            if (moment.logs == ValleyMoment.LOGS) sparks()
        }

        private fun sky() {
            val (top, bottom) = skyAt(moment.hour)
            fill(top)
            paint.shader = LinearGradient(0f, 0f, 0f, surface, top, bottom, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null

            STARS.forEach { (x, y, r) ->
                fill(ColorUtils.setAlphaComponent(Color.WHITE, ((1 - light) * 190).toInt()))
                canvas.drawCircle(x * w, y * h, r * unit, paint)
            }
            // O sol cruza o céu das 6h às 18h; a lua, das 18h às 6h.
            val sunUp = moment.hour in 6f..18f
            val travel = if (sunUp) (moment.hour - 6f) / 12f else ((moment.hour + 6f) % 24f) / 12f
            val x = w * (0.08f + 0.84f * travel)
            val y = h * (0.46f - 0.32f * sin(travel * PI.toFloat()))
            val disc = unit * 0.085f
            fill(ColorUtils.setAlphaComponent(if (sunUp) SPARK else MOON, 46))
            canvas.drawCircle(x, y, disc * 1.7f, paint)
            fill(if (sunUp) SUN else MOON)
            canvas.drawCircle(x, y, disc, paint)
        }

        /** A sequência é um monumento do vale: as colinas cobrem a base dela. */
        private fun number() {
            val text = moment.number.toString()
            paint.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            paint.textSize = h * 0.64f
            val room = w * NUMBER_WIDTH
            val measured = paint.measureText(text)
            if (measured > room) paint.textSize *= room / measured
            val glyphs = Path()
            paint.getTextPath(text, 0, text.length, 0f, 0f, glyphs)
            // A união tira as emendas internas dos algarismos, que apareceriam no contorno.
            glyphs.op(glyphs, Path.Op.UNION)
            val bounds = RectF()
            @Suppress("DEPRECATION")
            glyphs.computeBounds(bounds, true)
            // Só o pé do número some atrás da colina, seja ele "3" ou "365".
            glyphs.offset(w * 0.06f - bounds.left, h * 0.50f + bounds.height() * 0.10f - bounds.bottom)
            fill(if (moment.numberSolid) NUMBER else ColorUtils.setAlphaComponent(NUMBER, 70))
            canvas.drawPath(glyphs, paint)
            if (!moment.numberSolid) {
                stroke(NUMBER, unit * 0.014f)
                canvas.drawPath(glyphs, paint)
            }
        }

        private fun hill(color: Int, left: Float, middle: Float, right: Float) {
            fill(color)
            canvas.drawPath(
                Path().apply {
                    moveTo(0f, h * left)
                    cubicTo(w * 0.3f, h * middle, w * 0.6f, h * (middle + 0.10f), w, h * right)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                },
                paint,
            )
        }

        private fun brix() {
            val drawable = when (moment.pose) {
                BrixPose.HAPPY -> DesignR.drawable.brix_happy
                BrixPose.NEUTRAL -> DesignR.drawable.brix_neutral
                BrixPose.WORRIED -> DesignR.drawable.brix_sad
            }
            val options = BitmapFactory.Options().apply { inScaled = false }
            val image = BitmapFactory.decodeResource(context.resources, drawable, options) ?: return
            val size = min(h * 0.62f, w * 0.52f)
            val progress = moment.logs / ValleyMoment.LOGS.toFloat()
            // Sem troncos, só a cabeça sai da água; com a barragem pronta, ele está de pé em cima dela.
            val sunk = surface + size * 0.52f
            val standing = damTop(ValleyMoment.LOGS) + size * 0.10f
            val feet = sunk + (standing - sunk) * progress
            val center = w * DAM_CENTER
            fill(Color.WHITE)
            canvas.withClip(0f, 0f, w, h) {
                drawBitmap(image, null, RectF(center - size / 2, feet - size, center + size / 2, feet), paint)
            }
            image.recycle()
        }

        private fun water() {
            fill(ColorUtils.blendARGB(WATER_NIGHT, WATER_DAY, light))
            canvas.drawPath(wave(surface), paint)
            fill(ColorUtils.blendARGB(DEEP_NIGHT, DEEP_DAY, light))
            canvas.drawPath(wave(surface + h * 0.045f), paint)
        }

        private fun wave(y: Float) = Path().apply {
            val step = w / 6f
            val lift = h * 0.012f
            moveTo(0f, y)
            repeat(6) { i -> quadTo(step * (i + 0.5f), y + if (i % 2 == 0) -lift else lift, step * (i + 1), y) }
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }

        private val logHeight = h * 0.085f

        private fun damTop(count: Int) = h * 0.985f - count * logHeight

        private fun dam() {
            val width = min(w * 0.40f, h * 0.62f)
            repeat(moment.logs) { i ->
                // Um para cada lado, como quem empilhou na mão.
                val shift = if (i % 2 == 0) -0.02f else 0.02f
                val left = w * DAM_CENTER - width / 2 + w * shift
                val top = damTop(i + 1)
                val log = RectF(left, top, left + width, top + logHeight * 0.92f)
                val round = logHeight * 0.46f
                fill(ColorUtils.blendARGB(WOOD_NIGHT, WOOD_DAY, light))
                canvas.drawRoundRect(log, round, round, paint)
                fill(ColorUtils.blendARGB(WOOD_LIGHT_NIGHT, WOOD_LIGHT_DAY, light))
                canvas.drawRoundRect(
                    RectF(
                        log.left + round,
                        log.top + round * 0.35f,
                        log.right - round * 2.4f,
                        log.top + round * 0.62f,
                    ),
                    round,
                    round,
                    paint,
                )
                canvas.drawCircle(log.right - round, log.centerY(), round * 0.78f, paint)
                stroke(ColorUtils.blendARGB(WOOD_NIGHT, WOOD_DAY, light), round * 0.16f)
                canvas.drawCircle(log.right - round, log.centerY(), round * 0.38f, paint)
            }
        }

        /** Vaga-lumes em volta do Brix quando a meta do dia está batida. */
        private fun sparks() {
            SPARKS.forEach { (x, y, r) ->
                fill(ColorUtils.setAlphaComponent(SUN, 70))
                canvas.drawCircle(x * w, y * h, r * unit * 2.2f, paint)
                fill(SPARK)
                canvas.drawCircle(x * w, y * h, r * unit, paint)
            }
        }

        private fun fill(color: Int) {
            paint.style = Paint.Style.FILL
            paint.color = color
        }

        private fun stroke(color: Int, width: Float) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = width
            paint.strokeJoin = Paint.Join.ROUND
            paint.color = color
        }
    }

    companion object {
        private const val MAX_PIXELS = 500_000f
        private const val WATER_LINE = 0.64f
        private const val DAM_CENTER = 0.76f
        private const val NUMBER_WIDTH = 0.50f

        private val HILL_BACK_DAY = 0xFF2C7A4B.toInt()
        private val HILL_BACK_NIGHT = 0xFF123021.toInt()
        private val HILL_FRONT_DAY = 0xFF4FA36F.toInt()
        private val HILL_FRONT_NIGHT = 0xFF1E4A33.toInt()
        private val WATER_DAY = 0xFF3F8B90.toInt()
        private val WATER_NIGHT = 0xFF1F5158.toInt()

        /** O fundo do rio é escuro a qualquer hora: é onde a frase fica. */
        private val DEEP_DAY = 0xFF14494F.toInt()
        private val DEEP_NIGHT = 0xFF0B2A30.toInt()
        private val WOOD_DAY = 0xFF8C6445.toInt()
        private val WOOD_NIGHT = 0xFF6B4B33.toInt()
        private val WOOD_LIGHT_DAY = 0xFFC79A70.toInt()
        private val WOOD_LIGHT_NIGHT = 0xFF9A7350.toInt()
        private val SUN = 0xFFF5B83D.toInt()
        private val SPARK = 0xFFFFE6A3.toInt()
        private val MOON = 0xFFE9EDE3.toInt()
        private val NUMBER = 0xFFFFF6E0.toInt()

        private val STARS = listOf(
            Triple(0.10f, 0.12f, 0.007f),
            Triple(0.46f, 0.08f, 0.009f),
            Triple(0.58f, 0.24f, 0.006f),
            Triple(0.70f, 0.10f, 0.007f),
            Triple(0.90f, 0.20f, 0.009f),
            Triple(0.95f, 0.07f, 0.006f),
            Triple(0.50f, 0.34f, 0.006f),
            Triple(0.30f, 0.06f, 0.006f),
        )
        private val SPARKS = listOf(
            Triple(0.56f, 0.40f, 0.012f),
            Triple(0.62f, 0.18f, 0.009f),
            Triple(0.93f, 0.12f, 0.011f),
            Triple(0.96f, 0.44f, 0.009f),
            Triple(0.80f, 0.07f, 0.008f),
        )

        /** O céu em horas-chave; entre uma e outra as cores se misturam. */
        private val SKY = listOf(
            SkyStop(0f, 0xFF0B1020, 0xFF1B2A4A),
            SkyStop(4.5f, 0xFF101A38, 0xFF3A3A6B),
            SkyStop(6.5f, 0xFF3D4F8F, 0xFFF2A07B),
            SkyStop(9f, 0xFF2A78B5, 0xFF8CCBE3),
            SkyStop(15.5f, 0xFF2871AE, 0xFF93CDE0),
            SkyStop(17.8f, 0xFF4B3F86, 0xFFF58B5B),
            SkyStop(19.5f, 0xFF1B1F48, 0xFF5B4382),
            SkyStop(21.5f, 0xFF0B1020, 0xFF1B2A4A),
            SkyStop(24f, 0xFF0B1020, 0xFF1B2A4A),
        )

        private data class SkyStop(val hour: Float, val top: Long, val bottom: Long)

        internal fun skyAt(hour: Float): Pair<Int, Int> {
            val next = SKY.indexOfFirst { it.hour >= hour }.coerceAtLeast(1)
            val from = SKY[next - 1]
            val to = SKY[next]
            val mix = ((hour - from.hour) / (to.hour - from.hour)).coerceIn(0f, 1f)
            return ColorUtils.blendARGB(from.top.toInt(), to.top.toInt(), mix) to
                ColorUtils.blendARGB(from.bottom.toInt(), to.bottom.toInt(), mix)
        }

        internal fun daylight(hour: Float): Float =
            ((cos(abs(hour - 12.5f) / 12f * PI.toFloat()) + 0.35f) / 0.85f).coerceIn(0f, 1f)
    }
}
