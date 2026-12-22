package com.jenniffermartinsf.bryqo.feature.valley

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalResources
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * As camadas do diorama, renderizadas em 3D uma a uma: o que fica atrás de cada peça existe, então elas
 * podem deslizar entre si. Cada uma cobre um pedaço da cena, em fração do tamanho dela.
 */
internal class DioramaArt(
    val landscape: Bitmap,
    val mill: ImageBitmap,
    /** Os quadros da roda girando, em [WHEEL_COLUMNS] colunas e linhas. */
    val wheel: ImageBitmap,
    /** Uma imagem por parte construída, cada uma com as anteriores. */
    val dam: List<ImageBitmap>,
    val brix: ImageBitmap,
    /** Só a faixa dos olhos, fechados. */
    val brixBlink: ImageBitmap,
) {
    companion object {
        const val WHEEL_COLUMNS = 4
        val Landscape = area(left = -0.03f, top = -0.03f, width = 1.06f, height = 1.06f)
        val Mill = area(left = 0.70f, top = 0.27f, width = 0.33f, height = 0.54f)
        val Wheel = area(left = 0.70f, top = 0.35f, width = 0.33f, height = 0.46f)
        val Dam = area(left = 0.33f, top = 0.55f, width = 0.62f, height = 0.33f)
        val Brix = area(left = -0.03f, top = 0.22f, width = 0.41f, height = 0.60f)

        /** A faixa dos olhos dentro da imagem do Brix. */
        val BlinkInBrix = area(left = 0.25f, top = 0.10f, width = 0.75f, height = 0.20f)

        private fun area(left: Float, top: Float, width: Float, height: Float) =
            Rect(left, top, left + width, top + height)
    }
}

/** Lê as imagens fora da thread da tela; `null` até ficarem prontas. */
@Composable
internal fun rememberDioramaArt(): State<DioramaArt?> {
    val resources = LocalResources.current
    return produceState<DioramaArt?>(initialValue = null, resources) {
        value = withContext(Dispatchers.IO) { resources.loadDiorama() }
    }
}

private fun Resources.loadDiorama() = DioramaArt(
    landscape = bitmap(R.drawable.feature_valley_landscape),
    mill = bitmap(R.drawable.feature_valley_mill).asImageBitmap(),
    wheel = bitmap(R.drawable.feature_valley_wheel).asImageBitmap(),
    dam = listOf(
        R.drawable.feature_valley_dam_1,
        R.drawable.feature_valley_dam_2,
        R.drawable.feature_valley_dam_3,
        R.drawable.feature_valley_dam_4,
        R.drawable.feature_valley_dam_5,
    ).map { bitmap(it).asImageBitmap() },
    brix = bitmap(R.drawable.feature_valley_brix).asImageBitmap(),
    brixBlink = bitmap(R.drawable.feature_valley_brix_blink).asImageBitmap(),
)

private fun Resources.bitmap(@DrawableRes id: Int): Bitmap = BitmapFactory.decodeResource(this, id)
