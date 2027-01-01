package com.github.jameshnsears.brexitsoundboard.sound

import android.content.Context
import android.media.MediaPlayer
import timber.log.Timber

/**
 * Helper class to manage MediaPlayer lifecycle and simplify playing sounds from raw resources.
 */
class MediaPlayerHelper {
    private var mediaPlayer: MediaPlayer? = null

    /**
     * Stops and releases the current MediaPlayer instance.
     */
    fun reset() {
        mediaPlayer?.let { player ->
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (e: IllegalStateException) {
                // MediaPlayer was not in a state where stop() could be called.
            } catch (e: Exception) {
                Timber.e(e, "Error resetting MediaPlayer")
            } finally {
                player.release()
                mediaPlayer = null
            }
        }
    }

    /**
     * Plays a sound from a raw resource. Resets any currently playing sound first.
     *
     * @return true when playback started successfully.
     */
    fun play(
        context: Context,
        rawSoundId: Int,
        onPlaybackEnded: () -> Unit = {},
    ): Boolean {
        reset()
        var player: MediaPlayer? = null
        var started = false
        try {
            player = MediaPlayer.create(context, rawSoundId)
            if (player == null) {
                Timber.e("Failed to create MediaPlayer for resource ID: %d", rawSoundId)
            } else {
                mediaPlayer = player
                player.setOnCompletionListener {
                    this@MediaPlayerHelper.reset()
                    onPlaybackEnded()
                }
                player.setOnErrorListener { _, what, extra ->
                    Timber.e("MediaPlayer error: what=$what, extra=$extra")
                    this@MediaPlayerHelper.reset()
                    onPlaybackEnded()
                    true
                }
                player.start()
                started = true
            }
        } catch (e: Exception) {
            Timber.e(e, "Exception while playing sound")
            reset()
        }
        return started
    }

    /**
     * Returns the duration of the current sound in milliseconds, or 0 when unavailable.
     */
    fun durationMillis(): Long =
        mediaPlayer?.let { player ->
            try {
                player.duration.toLong()
            } catch (e: IllegalStateException) {
                // MediaPlayer was not in a state where duration could be read.
                0L
            } catch (e: Exception) {
                Timber.e(e, "Error reading MediaPlayer duration")
                0L
            }
        } ?: 0L
}
