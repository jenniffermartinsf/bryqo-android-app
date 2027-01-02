package com.jenniffermartinsf.bryqo.core.data.profile

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.jenniffermartinsf.bryqo.core.data.di.BryqoDispatchers
import com.jenniffermartinsf.bryqo.core.data.di.Dispatcher
import com.jenniffermartinsf.bryqo.domain.profile.PhotoSync
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhoto
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoCopy
import com.jenniffermartinsf.bryqo.domain.profile.ProfilePhotoRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * A foto fica em `files/profile_photo.jpg`, reduzida para [MAX_SIDE] px. O [Mutex] faz deste
 * repositório o único dono do arquivo: duas trocas seguidas nunca se misturam.
 *
 * Ao lado dela fica anotada a conta que tem a mesma foto, ou que a mudança daqui ainda não foi enviada.
 */
@Singleton
class FileProfilePhotoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataStore: DataStore<Preferences>,
    @Dispatcher(BryqoDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    @Dispatcher(BryqoDispatchers.DEFAULT) private val defaultDispatcher: CoroutineDispatcher,
) : ProfilePhotoRepository {
    private val file = File(context.filesDir, FILE_NAME)
    private val mutex = Mutex()
    private var revision = 0
    private val state = MutableStateFlow(file.takeIf(File::exists)?.let { ProfilePhoto(it.path, it.lastModified()) })

    private var lastVersion = state.value?.version ?: 0

    override val photo: Flow<ProfilePhoto?> = state.asStateFlow()

    override suspend fun save(uri: String): Boolean = mutex.withLock {
        val bitmap = try {
            withContext(defaultDispatcher) { decodeScaled(uri) }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        } ?: return false
        val image = withContext(defaultDispatcher) { bitmap.toJpeg() }
        // Antes do arquivo: se o app for fechado no meio, a mudança não se perde.
        setSync(PhotoSync.ChangedHere)
        revision++
        replaceWith(image)
        true
    }

    override suspend fun remove() = mutex.withLock {
        setSync(PhotoSync.ChangedHere)
        revision++
        replaceWith(null)
    }

    override suspend fun erase() = mutex.withLock {
        revision++
        replaceWith(null)
        setSync(PhotoSync.Unknown)
    }

    override suspend fun copy(): ProfilePhotoCopy = mutex.withLock {
        val sync = sync()
        val image = read()
        // As fotos de antes do envio para a conta eram maiores do que ela aceita.
        val fitting = if (image != null && sync == PhotoSync.Unknown) shrink(image) else image
        ProfilePhotoCopy(fitting, sync, revision)
    }

    override suspend fun adopt(image: ByteArray?, uid: String, revision: Int): Unit = mutex.withLock {
        if (revision != this.revision) return
        if (image != null && !withContext(defaultDispatcher) { image.isPhoto() }) return
        if (!image.contentEquals(read())) replaceWith(image)
        setSync(PhotoSync.InAccount(uid))
    }

    override suspend fun markSynced(uid: String, revision: Int) = mutex.withLock {
        if (revision == this.revision) setSync(PhotoSync.InAccount(uid))
    }

    private suspend fun read(): ByteArray? = withContext(ioDispatcher) {
        try {
            file.takeIf(File::exists)?.readBytes()
        } catch (_: IOException) {
            null
        }
    }

    private suspend fun replaceWith(image: ByteArray?) {
        withContext(ioDispatcher) {
            if (image == null) {
                file.delete()
            } else {
                val temp = File(context.filesDir, "$FILE_NAME.tmp")
                temp.writeBytes(image)
                temp.renameTo(file)
            }
        }
        // O relógio, e não um contador: depois de remover e escolher outra, a versão não se repete.
        state.value = image?.let { ProfilePhoto(file.path, maxOf(System.currentTimeMillis(), lastVersion + 1)) }
        state.value?.let { lastVersion = it.version }
    }

    private suspend fun shrink(image: ByteArray): ByteArray = withContext(defaultDispatcher) {
        val (width, height) = image.dimensions()
        if (maxOf(width, height) <= MAX_SIDE && image.size <= MAX_BYTES) return@withContext image
        BitmapFactory.decodeByteArray(image, 0, image.size)?.toJpeg() ?: image
    }

    private suspend fun sync(): PhotoSync = when (val saved = dataStore.data.first()[SYNC]) {
        null -> PhotoSync.Unknown
        CHANGED_HERE -> PhotoSync.ChangedHere
        else -> PhotoSync.InAccount(saved)
    }

    private suspend fun setSync(sync: PhotoSync) {
        dataStore.edit {
            when (sync) {
                PhotoSync.Unknown -> it.remove(SYNC)
                PhotoSync.ChangedHere -> it[SYNC] = CHANGED_HERE
                is PhotoSync.InAccount -> it[SYNC] = sync.uid
            }
        }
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
                if (scale < 1f) {
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1),
                    )
                }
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
        val SYNC = stringPreferencesKey("photo_account_id")
        const val CHANGED_HERE = ""
    }
}

/** Os limites do campo `photo`, iguais no app iOS e no `firestore.rules`. */
private const val MAX_SIDE = 384
private const val MAX_BYTES = 300_000

/** Nenhum app grava maior que isto: uma imagem enorme vinda da nuvem não chega a ser aberta. */
private const val MAX_ACCEPTED_SIDE = 2_048

private val JPEG_QUALITIES = listOf(85, 70, 50)

/** Reduz para caber nos limites da conta; só uma imagem muito detalhada precisa de menos qualidade. */
private fun Bitmap.toJpeg(): ByteArray {
    val ratio = MAX_SIDE.toFloat() / maxOf(width, height)
    val small = if (ratio < 1f) {
        scale((width * ratio).toInt().coerceAtLeast(1), (height * ratio).toInt().coerceAtLeast(1))
    } else {
        this
    }
    return JPEG_QUALITIES.asSequence().map { quality ->
        ByteArrayOutputStream().also { small.compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
    }.run { firstOrNull { it.size <= MAX_BYTES } ?: last() }
}

private fun ByteArray.dimensions(): Pair<Int, Int> {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(this, 0, size, bounds)
    return bounds.outWidth to bounds.outHeight
}

private fun ByteArray.isPhoto(): Boolean {
    val (width, height) = dimensions()
    return minOf(width, height) > 0 &&
        maxOf(width, height) <= MAX_ACCEPTED_SIDE &&
        BitmapFactory.decodeByteArray(this, 0, size) != null
}
