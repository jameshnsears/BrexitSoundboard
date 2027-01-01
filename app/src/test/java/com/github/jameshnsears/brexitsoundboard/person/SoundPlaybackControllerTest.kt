package com.github.jameshnsears.brexitsoundboard.person

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.github.jameshnsears.brexitsoundboard.sound.MediaPlayerHelper
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundButtonUiState
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundPlaybackUiState
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SoundPlaybackControllerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val helper = mockk<MediaPlayerHelper>()
    private val soundA =
        SoundButtonUiState(
            labelResId = android.R.string.ok,
            soundResId = 1,
            testTag = "sound_a",
        )
    private val soundB =
        SoundButtonUiState(
            labelResId = android.R.string.cancel,
            soundResId = 2,
            testTag = "sound_b",
        )
    private lateinit var controller: SoundPlaybackController

    @Before
    fun setUp() {
        every { helper.reset() } just Runs
        every { helper.durationMillis() } returns 1_500L
        every { helper.play(any(), any(), any()) } returns true
        controller = SoundPlaybackController(context, helper)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun toggleStopsActiveSoundAndNextPlayStartsAgain() {
        controller.toggle(soundA)
        val firstPlayback = controller.playbackState.value
        assertEquals("sound_a", firstPlayback.soundTag)
        assertEquals(1_500L, firstPlayback.durationMillis)

        controller.toggle(soundA)
        assertEquals(SoundPlaybackUiState(), controller.playbackState.value)
        verify { helper.reset() }

        controller.toggle(soundA)
        val restarted = controller.playbackState.value
        assertEquals("sound_a", restarted.soundTag)
        assertNotEquals(firstPlayback.playbackId, restarted.playbackId)
    }

    @Test
    fun switchingSoundsIgnoresStaleCompletionCallback() {
        val callbacks = mutableListOf<() -> Unit>()
        every { helper.play(any(), any(), any()) } answers {
            callbacks += thirdArg<() -> Unit>()
            true
        }

        controller.toggle(soundA)
        controller.toggle(soundB)
        assertEquals("sound_b", controller.playbackState.value.soundTag)

        callbacks[0]()
        assertEquals("sound_b", controller.playbackState.value.soundTag)

        callbacks[1]()
        assertEquals(SoundPlaybackUiState(), controller.playbackState.value)
    }

    @Test
    fun failedPlaybackDoesNotMarkSoundAsPlaying() {
        every { helper.play(any(), any(), any()) } returns false

        controller.play(soundA)

        assertEquals(SoundPlaybackUiState(), controller.playbackState.value)
    }
}
