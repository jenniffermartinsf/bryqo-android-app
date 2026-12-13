package com.jenniffermartinsf.bryqo.core.data.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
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
    private val repository = FileProfilePhotoRepository(context, Dispatchers.IO, Dispatchers.Default)

    @After
    fun cleanUp() = runBlocking { repository.remove() }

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
        assertEquals(512, maxOf(bounds.outWidth, bounds.outHeight))
        assertEquals(256, minOf(bounds.outWidth, bounds.outHeight))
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
}
