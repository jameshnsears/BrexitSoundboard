package com.github.jameshnsears.brexitsoundboard.sound

import android.content.Context
import android.media.MediaPlayer
import androidx.test.core.app.ApplicationProvider
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MediaPlayerHelperTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var helper: MediaPlayerHelper

    @Before
    fun setUp() {
        helper = MediaPlayerHelper()
        mockkStatic(MediaPlayer::class)
    }

    @After
    fun tearDown() {
        unmockkStatic(MediaPlayer::class)
    }

    @Test
    fun playStopsAndReleasesPreviousPlayerBeforeStartingNextPlayer() {
        val events = mutableListOf<String>()
        val firstPlayer = mockk<MediaPlayer>()
        val secondPlayer = mockk<MediaPlayer>()
        every { MediaPlayer.create(context, 1) } returns firstPlayer
        every { MediaPlayer.create(context, 2) } answers {
            events += "second.create"
            secondPlayer
        }
        every { firstPlayer.isPlaying } returns true
        every { firstPlayer.stop() } answers { events += "first.stop" }
        every { firstPlayer.release() } answers { events += "first.release" }
        every { firstPlayer.start() } just Runs
        every { firstPlayer.setOnCompletionListener(any()) } just Runs
        every { firstPlayer.setOnErrorListener(any()) } just Runs
        every { secondPlayer.setOnCompletionListener(any()) } just Runs
        every { secondPlayer.setOnErrorListener(any()) } just Runs
        every { secondPlayer.isPlaying } returns false
        every { secondPlayer.start() } answers { events += "second.start" }
        every { secondPlayer.release() } answers { events += "second.release" }

        helper.play(context, 1)
        helper.play(context, 2)

        assertEquals(
            listOf("first.stop", "first.release", "second.create", "second.start"),
            events,
        )
        helper.reset()
        assertNull(currentPlayer())
    }

    @Test
    fun completionCallbackReleasesPlayerAndClearsReference() {
        val player = mockk<MediaPlayer>()
        val completionListener = slot<MediaPlayer.OnCompletionListener>()
        every { MediaPlayer.create(context, 1) } returns player
        every { player.setOnCompletionListener(capture(completionListener)) } just Runs
        every { player.setOnErrorListener(any()) } just Runs
        every { player.isPlaying } returns false
        every { player.start() } just Runs
        every { player.release() } just Runs

        var ended = 0
        helper.play(context, 1) { ended += 1 }
        completionListener.captured.onCompletion(player)
        helper.reset()

        verify(exactly = 1) { player.release() }
        assertEquals(1, ended)
        assertNull(currentPlayer())
    }

    @Test
    fun errorCallbackReleasesPlayerAndClearsReference() {
        val player = mockk<MediaPlayer>()
        val errorListener = slot<MediaPlayer.OnErrorListener>()
        every { MediaPlayer.create(context, 1) } returns player
        every { player.setOnCompletionListener(any()) } just Runs
        every { player.setOnErrorListener(capture(errorListener)) } just Runs
        every { player.isPlaying } returns false
        every { player.start() } just Runs
        every { player.release() } just Runs

        var ended = 0
        helper.play(context, 1) { ended += 1 }
        assertTrue(errorListener.captured.onError(player, 1, 2))
        helper.reset()

        verify(exactly = 1) { player.release() }
        assertEquals(1, ended)
        assertNull(currentPlayer())
    }

    @Test
    fun durationReturnsCurrentPlayerDurationOrZeroWhenUnavailable() {
        val player = mockk<MediaPlayer>()
        every { MediaPlayer.create(context, 1) } returns player
        every { player.setOnCompletionListener(any()) } just Runs
        every { player.setOnErrorListener(any()) } just Runs
        every { player.isPlaying } returns false
        every { player.start() } just Runs
        every { player.release() } just Runs
        every { player.duration } returns 12_345

        assertEquals(0L, helper.durationMillis())
        helper.play(context, 1)
        assertEquals(12_345L, helper.durationMillis())
        helper.reset()
        assertEquals(0L, helper.durationMillis())
    }

    @Test
    fun failedPlayerCreationLogsSafelyAndLeavesNoPlayerReference() {
        val messages = mutableListOf<String>()
        val recordingTree =
            object : Timber.Tree() {
                override fun log(
                    priority: Int,
                    tag: String?,
                    message: String,
                    t: Throwable?,
                ) {
                    messages += message
                }
            }
        every { MediaPlayer.create(context, 42) } returns null
        Timber.plant(recordingTree)

        try {
            helper.play(context, 42)
        } finally {
            Timber.uproot(recordingTree)
        }

        assertEquals(listOf("Failed to create MediaPlayer for resource ID: 42"), messages)
        assertNull(currentPlayer())
    }

    @Test
    fun playReleasesPlayerWhenStartThrowsAndClearsReference() {
        val player = mockk<MediaPlayer>()
        every { MediaPlayer.create(context, 7) } returns player
        every { player.setOnCompletionListener(any()) } just Runs
        every { player.setOnErrorListener(any()) } just Runs
        every { player.isPlaying } returns false
        every { player.start() } throws IllegalStateException("start failed")
        every { player.release() } just Runs

        helper.play(context, 7)

        verify(exactly = 1) { player.release() }
        assertNull(currentPlayer())
    }

    private fun currentPlayer(): MediaPlayer? {
        val mediaPlayerField = MediaPlayerHelper::class.java.getDeclaredField("mediaPlayer")
        mediaPlayerField.isAccessible = true
        return mediaPlayerField.get(helper) as MediaPlayer?
    }
}
