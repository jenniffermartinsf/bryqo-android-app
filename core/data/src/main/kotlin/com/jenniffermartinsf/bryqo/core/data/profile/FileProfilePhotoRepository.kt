package com.jenniffermartinsf.bryqo.core.data.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import androidx.core.net.toUri
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhoto
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * A foto fica em `files/profile_photo.jpg`, reduzida para [MAX_SIDE] px. O [Mutex] faz deste
 * repositório o único dono do arquivo: duas trocas seguidas nunca se misturam.
 */
@Singleton
class FileProfilePhotoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @Dispatcher(BryqoDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    @Dispatcher(BryqoDispatchers.DEFAULT) private val defaultDispatcher: CoroutineDispatcher,
) : ProfilePhotoRepository {
    private val file = File(context.filesDir, FILE_NAME)
    private val mutex = Mutex()
    private val state = MutableStateFlow(file.takeIf(File::exists)?.let { ProfilePhoto(it.path, it.lastModified()) })

    override val photo: Flow<ProfilePhoto?> = state.asStateFlow()

    override suspend fun save(uri: String): Boolean = mutex.withLock {
        val bitmap = try {
            withContext(defaultDispatcher) { decodeScaled(uri) }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } ?: return false
        withContext(ioDispatcher) {
            val temp = File(context.filesDir, "$FILE_NAME.tmp")
            temp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
            temp.renameTo(file)
        }
        state.value = ProfilePhoto(file.path, (state.value?.version ?: 0) + 1)
        true
    }

    override suspend fun remove() = mutex.withLock {
        withContext(ioDispatcher) { file.delete() }
        state.value = null
    }

    /** O `ImageDecoder` já aplica a rotação da câmera; antes do Android 9 a foto vem como está. */
    private fun decodeScaled(uri: String): Bitmap? {
        val source = uri.toUri()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, source)) {
                    decoder,
                    info,
                    _,
                ->
                val (width, height) = info.size.width to info.size.height
                val scale = MAX_SIDE.toFloat() / maxOf(width, height)
                if (scale < 1f) decoder.setTargetSize((width * scale).toInt(), (height * scale).toInt())
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        return context.contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, options) }
    }

    private companion object {
        const val FILE_NAME = "profile_photo.jpg"
        const val MAX_SIDE = 512
        const val JPEG_QUALITY = 88
    }
}
