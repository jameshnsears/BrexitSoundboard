package com.github.jameshnsears.brexitsoundboard.person

import android.content.Context
import com.github.jameshnsears.brexitsoundboard.sound.MediaPlayerHelper
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundButtonUiState
import com.github.jameshnsears.brexitsoundboard.ui.person.SoundPlaybackUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SoundPlaybackController(
    private val context: Context,
    private val mediaPlayerHelper: MediaPlayerHelper = MediaPlayerHelper(),
) {
    private val mutablePlaybackState = MutableStateFlow(SoundPlaybackUiState())
    val playbackState: StateFlow<SoundPlaybackUiState> = mutablePlaybackState.asStateFlow()
    private var playbackGeneration = 0L

    fun isPlaying(sound: SoundButtonUiState): Boolean = mutablePlaybackState.value.soundTag == sound.testTag

    fun toggle(sound: SoundButtonUiState) {
        if (isPlaying(sound)) {
            stop()
        } else {
            play(sound)
        }
    }

    fun play(sound: SoundButtonUiState) {
        stop()
        val playbackId = playbackGeneration
        val started =
            mediaPlayerHelper.play(
                context = context,
                rawSoundId = sound.soundResId,
                onPlaybackEnded = {
                    if (playbackId == playbackGeneration) {
                        playbackGeneration += 1
                        mutablePlaybackState.value = SoundPlaybackUiState()
                    }
                },
            )
        if (started) {
            mutablePlaybackState.value =
                SoundPlaybackUiState(
                    soundTag = sound.testTag,
                    playbackId = playbackId,
                    durationMillis = mediaPlayerHelper.durationMillis(),
                )
        }
    }

    fun stop() {
        playbackGeneration += 1
        mediaPlayerHelper.reset()
        mutablePlaybackState.value = SoundPlaybackUiState()
    }
}
