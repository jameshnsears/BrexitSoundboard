package com.github.jameshnsears.brexitsoundboard.sound

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private const val AUDIO_MIME_TYPE = "audio/mpeg"
private const val AUDIO_FILE_EXTENSION = ".mp3"
private const val PENDING_DISPLAY_NAME_SUFFIX = ".pending"
private const val DISPLAY_NAME_PREFIX = "Brexit Soundboard - "
private const val SHARE_DIRECTORY = "share"
private const val SHARE_MAX_AGE_MILLIS = 24 * 60 * 60 * 1000L
private const val PENDING = 1
private const val NOT_PENDING = 0
private const val FLAG_SET = 1
private const val NOT_MUSIC = 0
private val invalidFilenameChars = Regex("""[\\/:*?"<>|]""")

enum class SoundKind(
    val relativePath: String,
    val mediaFlagColumn: String,
) {
    RINGTONE(Environment.DIRECTORY_RINGTONES, MediaStore.Audio.Media.IS_RINGTONE),
    NOTIFICATION(Environment.DIRECTORY_NOTIFICATIONS, MediaStore.Audio.Media.IS_NOTIFICATION),
    ALARM(Environment.DIRECTORY_ALARMS, MediaStore.Audio.Media.IS_ALARM),
}

internal fun soundDisplayName(label: String): String {
    val safeLabel = label.replace(invalidFilenameChars, "_").trim()
    return "$DISPLAY_NAME_PREFIX$safeLabel$AUDIO_FILE_EXTENSION"
}

internal fun pruneStaleShareFiles(
    directory: File,
    currentFile: File? = null,
    maxAgeMillis: Long = SHARE_MAX_AGE_MILLIS,
    now: Long = System.currentTimeMillis(),
): List<File> {
    val removed = mutableListOf<File>()
    val cutoff = now - maxAgeMillis
    val current = currentFile?.absoluteFile
    val candidates =
        try {
            directory.listFiles()
        } catch (expected: SecurityException) {
            Timber.w(expected, "Unable to list shared sounds")
            null
        }
    for (candidate in candidates.orEmpty()) {
        val isStale =
            candidate.isFile &&
                candidate.absoluteFile != current &&
                candidate.lastModified() < cutoff
        if (!isStale) {
            continue
        }
        try {
            if (candidate.delete()) {
                removed += candidate
            }
        } catch (expected: SecurityException) {
            Timber.w(expected, "Unable to prune shared sound ${candidate.name}")
        }
    }
    return removed
}

class SoundLibrary(
    private val context: Context,
    private val resolver: ContentResolver = context.contentResolver,
) {
    fun saveToSystem(
        rawSoundId: Int,
        label: String,
        kind: SoundKind,
    ): Uri? =
        try {
            val displayName = soundDisplayName(label)
            val collection =
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            saveReplacement(collection, rawSoundId, displayName, kind)
        } catch (expected: IOException) {
            Timber.w(expected, "Unable to save sound")
            null
        } catch (expected: SecurityException) {
            Timber.w(expected, "Unable to save sound")
            null
        } catch (expected: Resources.NotFoundException) {
            Timber.w(expected, "Unable to save sound")
            null
        } catch (expected: RuntimeException) {
            Timber.w(expected, "Unable to save sound")
            null
        }

    fun shareIntent(
        rawSoundId: Int,
        label: String,
    ): Intent? =
        try {
            val directory = File(context.cacheDir, SHARE_DIRECTORY)
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val file = File(directory, soundDisplayName(label))
            pruneStaleShareFiles(directory, file)
            val tempFile = File.createTempFile("${file.name}.", ".tmp", directory)
            try {
                writeRawSoundToFile(rawSoundId, tempFile)
                Files.move(
                    tempFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } finally {
                tempFile.delete()
            }
            sendIntent(file, label)
        } catch (expected: IOException) {
            Timber.w(expected, "Unable to share sound")
            null
        } catch (expected: Resources.NotFoundException) {
            Timber.w(expected, "Unable to share sound")
            null
        }

    private fun saveReplacement(
        collection: Uri,
        rawSoundId: Int,
        displayName: String,
        kind: SoundKind,
    ): Uri? {
        val pendingDisplayName =
            displayName.removeSuffix(AUDIO_FILE_EXTENSION) +
                PENDING_DISPLAY_NAME_SUFFIX +
                AUDIO_FILE_EXTENSION
        val stagedUri =
            insertSound(collection, rawSoundId, pendingDisplayName, kind)
                ?: return null
        return try {
            deleteExisting(collection, displayName, kind)
            val values =
                ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                }
            resolver.update(stagedUri, values, null, null)
            stagedUri
        } catch (expected: RuntimeException) {
            cleanupAndThrow(stagedUri, expected)
        }
    }

    private fun insertSound(
        collection: Uri,
        rawSoundId: Int,
        displayName: String,
        kind: SoundKind,
    ): Uri? {
        val values =
            ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, AUDIO_MIME_TYPE)
                put(MediaStore.MediaColumns.RELATIVE_PATH, kind.relativePath)
                put(MediaStore.MediaColumns.IS_PENDING, PENDING)
                put(MediaStore.Audio.Media.IS_MUSIC, NOT_MUSIC)
                put(kind.mediaFlagColumn, FLAG_SET)
            }
        val uri = resolver.insert(collection, values) ?: return null
        return try {
            writeResource(rawSoundId, uri)
            val clearValues =
                ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, NOT_PENDING)
                }
            resolver.update(uri, clearValues, null, null)
            uri
        } catch (expected: IOException) {
            cleanupAndThrow(uri, expected)
        } catch (expected: SecurityException) {
            cleanupAndThrow(uri, expected)
        } catch (expected: Resources.NotFoundException) {
            cleanupAndThrow(uri, expected)
        } catch (expected: RuntimeException) {
            cleanupAndThrow(uri, expected)
        }
    }

    private fun cleanupAndThrow(
        uri: Uri,
        error: Exception,
    ): Nothing {
        deleteQuietly(uri)
        throw error
    }

    private fun writeResource(
        rawSoundId: Int,
        uri: Uri,
    ) {
        context.resources.openRawResource(rawSoundId).use { input ->
            val output =
                resolver.openOutputStream(uri)
                    ?: throw IOException("Missing output stream for $uri")
            output.use { input.copyTo(it) }
        }
    }

    private fun deleteExisting(
        collection: Uri,
        displayName: String,
        kind: SoundKind,
    ) {
        val projection =
            arrayOf(
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.RELATIVE_PATH,
            )
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
        resolver
            .query(collection, projection, selection, arrayOf(displayName), null)
            ?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val pathColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.RELATIVE_PATH)
                while (cursor.moveToNext()) {
                    val path = cursor.getString(pathColumn).orEmpty().trimEnd('/')
                    if (path == kind.relativePath) {
                        val existingUri =
                            ContentUris.withAppendedId(collection, cursor.getLong(idColumn))
                        deleteQuietly(existingUri)
                    }
                }
            }
    }

    private fun deleteQuietly(uri: Uri) {
        try {
            resolver.delete(uri, null, null)
        } catch (expected: RuntimeException) {
            Timber.w(expected, "Unable to delete sound at $uri")
        }
    }

    private fun writeRawSoundToFile(
        rawSoundId: Int,
        file: File,
    ) {
        context.resources.openRawResource(rawSoundId).use { input ->
            file.outputStream().use { input.copyTo(it) }
        }
    }

    private fun sendIntent(
        file: File,
        label: String,
    ): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = AUDIO_MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, label)
            putExtra(Intent.EXTRA_TITLE, label)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
