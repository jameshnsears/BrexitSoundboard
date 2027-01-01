package com.github.jameshnsears.brexitsoundboard.sound

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.MatrixCursor
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.IntentCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import na.brexitsoundboard.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SoundLibraryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val resolver = mockk<ContentResolver>(relaxed = true)
    private val library = SoundLibrary(context, resolver)

    @Test
    fun soundKindMapsToExpectedPathAndFlag() {
        assertEquals("Ringtones", SoundKind.RINGTONE.relativePath)
        assertEquals(MediaStore.Audio.Media.IS_RINGTONE, SoundKind.RINGTONE.mediaFlagColumn)
        assertEquals("Notifications", SoundKind.NOTIFICATION.relativePath)
        assertEquals(
            MediaStore.Audio.Media.IS_NOTIFICATION,
            SoundKind.NOTIFICATION.mediaFlagColumn,
        )
        assertEquals("Alarms", SoundKind.ALARM.relativePath)
        assertEquals(MediaStore.Audio.Media.IS_ALARM, SoundKind.ALARM.mediaFlagColumn)
    }

    @Test
    fun saveToSystemWritesRingtoneAndClearsPending() {
        val collectionSlot = slot<Uri>()
        val insertValues = slot<ContentValues>()
        val updateValues = mutableListOf<ContentValues>()
        val insertedUri = Uri.parse("content://media/external/audio/media/1")
        val output = ByteArrayOutputStream()
        every {
            resolver.query(any(), any(), any(), any(), any())
        } returns null
        every {
            resolver.insert(capture(collectionSlot), capture(insertValues))
        } returns insertedUri
        every { resolver.openOutputStream(insertedUri) } returns output
        every {
            resolver.update(insertedUri, capture(updateValues), null, null)
        } returns 1

        val savedUri =
            library.saveToSystem(
                R.raw.mogg_sound_cheaper_food,
                "Cheap: Food?",
                SoundKind.RINGTONE,
            )

        assertEquals(insertedUri, savedUri)
        assertEquals(
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            collectionSlot.captured,
        )
        assertEquals(
            "Brexit Soundboard - Cheap_ Food_.pending.mp3",
            insertValues.captured.getAsString(MediaStore.MediaColumns.DISPLAY_NAME),
        )
        assertEquals(
            "audio/mpeg",
            insertValues.captured.getAsString(MediaStore.MediaColumns.MIME_TYPE),
        )
        assertEquals(
            "Ringtones",
            insertValues.captured.getAsString(MediaStore.MediaColumns.RELATIVE_PATH),
        )
        assertEquals(
            1,
            insertValues.captured.getAsInteger(MediaStore.MediaColumns.IS_PENDING),
        )
        assertEquals(
            0,
            insertValues.captured.getAsInteger(MediaStore.Audio.Media.IS_MUSIC),
        )
        assertEquals(
            1,
            insertValues.captured.getAsInteger(MediaStore.Audio.Media.IS_RINGTONE),
        )
        assertTrue(updateValues.any { it.getAsInteger(MediaStore.MediaColumns.IS_PENDING) == 0 })
        val displayNames =
            updateValues.mapNotNull { it.getAsString(MediaStore.MediaColumns.DISPLAY_NAME) }
        assertEquals(listOf("Brexit Soundboard - Cheap_ Food_.mp3"), displayNames)
        assertTrue(output.toByteArray().isNotEmpty())
    }

    @Test
    fun saveToSystemReplacesOnlyCopyInMatchingCollection() {
        val collection =
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val insertedUri = ContentUris.withAppendedId(collection, 3)
        val existingRingtoneUri = ContentUris.withAppendedId(collection, 1)
        val existingNotificationUri = ContentUris.withAppendedId(collection, 2)
        val cursor =
            MatrixCursor(
                arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.RELATIVE_PATH),
            ).apply {
                addRow(arrayOf<Any?>(1L, "Ringtones/"))
                addRow(arrayOf<Any?>(2L, "Notifications/"))
            }
        every {
            resolver.query(any(), any(), any(), any(), any())
        } returns cursor
        every {
            resolver.insert(any(), any())
        } returns insertedUri
        every {
            resolver.openOutputStream(insertedUri)
        } returns ByteArrayOutputStream()
        every {
            resolver.update(insertedUri, any(), null, null)
        } returns 1

        library.saveToSystem(
            R.raw.mogg_sound_cheaper_food,
            "Cheap Food",
            SoundKind.RINGTONE,
        )

        verify(exactly = 1) { resolver.delete(existingRingtoneUri, null, null) }
        verify(exactly = 0) { resolver.delete(existingNotificationUri, null, null) }
    }

    @Test
    fun saveToSystemDeletesPendingRowAndKeepsExistingWhenWriteFails() {
        val collection =
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val existingUri = ContentUris.withAppendedId(collection, 1)
        val pendingUri = ContentUris.withAppendedId(collection, 3)
        val cursor =
            MatrixCursor(
                arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.RELATIVE_PATH),
            ).apply {
                addRow(arrayOf<Any?>(1L, "Ringtones/"))
            }
        every {
            resolver.query(any(), any(), any(), any(), any())
        } returns cursor
        every { resolver.insert(any(), any()) } returns pendingUri
        every { resolver.openOutputStream(pendingUri) } throws IOException("disk full")

        val savedUri =
            library.saveToSystem(
                R.raw.mogg_sound_cheaper_food,
                "Cheap Food",
                SoundKind.RINGTONE,
            )

        assertNull(savedUri)
        verify(exactly = 0) { resolver.delete(existingUri, null, null) }
        verify(exactly = 1) { resolver.delete(pendingUri, null, null) }
    }

    @Test
    fun saveToSystemKeepsExistingWhenInsertReturnsNull() {
        val collection =
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val existingUri = ContentUris.withAppendedId(collection, 1)
        every { resolver.insert(any(), any()) } returns null

        val savedUri =
            library.saveToSystem(
                R.raw.mogg_sound_cheaper_food,
                "Cheap Food",
                SoundKind.RINGTONE,
            )

        assertNull(savedUri)
        verify(exactly = 0) { resolver.delete(existingUri, null, null) }
        verify(exactly = 0) { resolver.delete(any(), any(), any()) }
    }

    @Test
    fun saveToSystemReturnsNullWhenInsertThrowsRuntimeException() {
        val collection =
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val existingUri = ContentUris.withAppendedId(collection, 1)
        every { resolver.insert(any(), any()) } throws IllegalStateException("insert failed")

        val savedUri =
            library.saveToSystem(
                R.raw.mogg_sound_cheaper_food,
                "Cheap Food",
                SoundKind.RINGTONE,
            )

        assertNull(savedUri)
        verify(exactly = 0) { resolver.delete(existingUri, null, null) }
        verify(exactly = 0) { resolver.delete(any(), any(), any()) }
    }

    @Test
    fun shareIntentCopiesSoundToCacheAndGrantsRead() {
        val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
        val target = File(shareDir, "Brexit Soundboard - Cheap_ Food_.mp3")
        target.writeText("stale")
        val oldShare =
            File(shareDir, "old-share.mp3").apply {
                writeText("old")
                setLastModified(System.currentTimeMillis() - 25 * 60 * 60 * 1000L)
            }

        val intent = library.shareIntent(R.raw.mogg_sound_cheaper_food, "Cheap: Food?")

        assertNotNull(intent)
        assertEquals(Intent.ACTION_SEND, intent!!.action)
        assertEquals("audio/mpeg", intent.type)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        val uri = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        assertNotNull(uri)
        assertTrue(uri.toString().contains(".fileprovider/"))
        assertTrue(target.exists())
        assertTrue(target.length() > "stale".length)
        assertFalse(oldShare.exists())
        assertTrue(shareDir.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
    }

    @Test
    fun pruneStaleShareFilesKeepsCurrentAndRecentFiles() {
        val shareDir =
            File(context.cacheDir, "share-prune-test").apply {
                deleteRecursively()
                mkdirs()
            }
        try {
            val now = System.currentTimeMillis()
            val maxAge = 24 * 60 * 60 * 1000L
            val oldFile =
                File(shareDir, "old.mp3").apply {
                    writeText("old")
                    setLastModified(now - maxAge - 1000L)
                }
            val currentFile =
                File(shareDir, "current.mp3").apply {
                    writeText("current")
                    setLastModified(now - maxAge - 1000L)
                }
            val recentFile =
                File(shareDir, "recent.mp3").apply {
                    writeText("recent")
                    setLastModified(now - 1000L)
                }

            val removed = pruneStaleShareFiles(shareDir, currentFile, maxAge, now)

            assertEquals(listOf(oldFile.name), removed.map { it.name })
            assertFalse(oldFile.exists())
            assertTrue(currentFile.exists())
            assertTrue(recentFile.exists())
        } finally {
            shareDir.deleteRecursively()
        }
    }
}
