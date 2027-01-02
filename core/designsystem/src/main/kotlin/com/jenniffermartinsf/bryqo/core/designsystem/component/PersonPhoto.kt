package com.jenniffermartinsf.bryqo.core.designsystem.component

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * A foto da pessoa, lida do arquivo em [path], ou [placeholder] quando ela não tem uma. [version] muda a cada
 * troca de foto. Decorativa: o leitor de tela ignora a imagem.
 */
@Composable
fun PersonPhoto(path: String?, version: Long, modifier: Modifier = Modifier, placeholder: @Composable () -> Unit) {
    // Enquanto a foto é lida, o lugar fica vazio: o desenho do Brix piscaria antes dela.
    var isReading by remember(path, version) { mutableStateOf(path != null) }
    val photo by produceState<ImageBitmap?>(null, path, version) {
        value = path?.let { withContext(Dispatchers.IO) { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
        isReading = false
    }
    val image = photo
    when {
        path == null -> placeholder()
        image != null -> Image(image, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
        !isReading -> placeholder()
    }
}
