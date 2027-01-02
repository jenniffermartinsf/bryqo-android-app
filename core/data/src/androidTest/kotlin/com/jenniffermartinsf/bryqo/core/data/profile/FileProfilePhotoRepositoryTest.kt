package com.jenniffermartinsf.bryqo.core.data.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.jenniffermartinsf.bryqo.domain.profile.PhotoSync
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FileProfilePhotoRepositoryTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val dataStore = PreferenceDataStoreFactory.create {
        File(context.cacheDir, "foto-${System.nanoTime()}.preferences_pb")
    }
    private val repository = FileProfilePhotoRepository(context, dataStore, Dispatchers.IO, Dispatchers.Default)

    @After
    fun cleanUp() = runBlocking { repository.erase() }

    @Test
    fun aLargePhotoIsSavedReducedToTheMaximumSide() = runBlocking {
        val source = File(context.cacheDir, "big.png")
        source.outputStream().use {
            Bitmap.createBitmap(2000, 1000, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.GREEN) }
                .compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        assertTrue(repository.save(Uri.fromFile(source).toString()))

        val photo = repository.photo.first()
        assertNotNull(photo)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(photo!!.path, bounds)
        assertEquals(384, maxOf(bounds.outWidth, bounds.outHeight))
        assertEquals(192, minOf(bounds.outWidth, bounds.outHeight))
    }

    @Test
    fun aFileThatIsNotAnImageIsRefusedAndRemovingBringsTheBrixBack() = runBlocking {
        val notImage = File(context.cacheDir, "notes.txt").apply { writeText("não é uma imagem") }
        assertFalse(repository.save(Uri.fromFile(notImage).toString()))

        val source = File(context.cacheDir, "small.png")
        source.outputStream().use {
            Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        assertTrue(repository.save(Uri.fromFile(source).toString()))
        repository.remove()
        assertNull(repository.photo.first())
    }

    private fun jpeg(side: Int, quality: Int = 90): ByteArray {
        val random = Random(1)
        val noise = IntArray(side * side) { random.nextInt() or (0xFF shl 24) }
        return ByteArrayOutputStream().also {
            Bitmap.createBitmap(
                noise,
                side,
                side,
                Bitmap.Config.ARGB_8888,
            ).compress(Bitmap.CompressFormat.JPEG, quality, it)
        }.toByteArray()
    }

    @Test
    fun aPhotoFromBeforeTheAccountKeptThemIsReducedToWhatItAccepts() = runBlocking {
        File(context.filesDir, "profile_photo.jpg").writeBytes(jpeg(512, 100))

        val copy = repository.copy()

        assertEquals(PhotoSync.Unknown, copy.sync)
        assertTrue(copy.image!!.size <= 300_000)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(copy.image, 0, copy.image!!.size, bounds)
        assertEquals(384, bounds.outWidth)
    }

    @Test
    fun theAccountPhotoIsKeptByteForByteAndABrokenOneIsRefused() = runBlocking {
        val cloud = jpeg(100)
        repository.adopt(cloud, "a", repository.copy().revision)
        assertArrayEquals(cloud, repository.copy().image)
        assertEquals(PhotoSync.InAccount("a"), repository.copy().sync)

        repository.adopt("não é uma imagem".toByteArray(), "a", repository.copy().revision)
        assertArrayEquals(cloud, repository.copy().image)
    }

    @Test
    fun aDownloadFromBeforeAChangeIsIgnored() = runBlocking {
        val before = repository.copy().revision
        repository.remove()
        repository.adopt(jpeg(100), "a", before)
        repository.markSynced("a", before)
        assertNull(repository.photo.first())
        assertEquals(PhotoSync.ChangedHere, repository.copy().sync)
    }
}
