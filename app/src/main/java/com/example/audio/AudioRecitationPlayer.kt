package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AudioPlaybackState {
    data object Idle : AudioPlaybackState
    data class Loading(val verseId: String) : AudioPlaybackState
    data class Playing(val verseId: String) : AudioPlaybackState
    data class Error(val verseId: String, val message: String) : AudioPlaybackState
}

class AudioRecitationPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private val _state = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun togglePlay(verseId: String, audioUrl: String) {
        val current = _state.value
        if (current is AudioPlaybackState.Playing && current.verseId == verseId) {
            stop()
            return
        }
        if (current is AudioPlaybackState.Loading && current.verseId == verseId) {
            stop()
            return
        }

        stop()
        _state.value = AudioPlaybackState.Loading(verseId)
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    if (_state.value is AudioPlaybackState.Loading) {
                        mp.start()
                        _state.value = AudioPlaybackState.Playing(verseId)
                    } else {
                        mp.release()
                    }
                }
                setOnCompletionListener {
                    _state.value = AudioPlaybackState.Idle
                    releasePlayer()
                }
                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra for $audioUrl")
                    _state.value = AudioPlaybackState.Error(
                        verseId,
                        "Unable to stream audio recitation. Please check internet connection."
                    )
                    releasePlayer()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio recitation", e)
            _state.value = AudioPlaybackState.Error(
                verseId,
                e.localizedMessage ?: "Audio playback unavailable."
            )
            releasePlayer()
        }
    }

    fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState.Idle
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    private companion object {
        const val TAG = "AudioRecitationPlayer"
    }
}
