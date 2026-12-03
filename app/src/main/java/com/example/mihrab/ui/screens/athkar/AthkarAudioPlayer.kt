package com.example.mihrab.ui.screens.athkar

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import java.io.IOException

internal enum class PlaybackStatus { Paused, Playing, ProximityPaused, Interrupted, Completed }

internal enum class AthkarAudioIssue { Missing, Playback, Focus }

internal data class AthkarPlayback(
    val status: PlaybackStatus = PlaybackStatus.Paused,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val isPreparing: Boolean = true,
    val issue: AthkarAudioIssue? = null
) {
    val canSeek: Boolean
        get() = !isPreparing && durationMs > 0 && issue != AthkarAudioIssue.Playback &&
            issue != AthkarAudioIssue.Missing
}

internal class AthkarAudioPlayer(
    private val context: Context,
    private val onPlaybackChanged: (AthkarPlayback) -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private var hasFocus = false
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change < 0 && hasFocus) pause(PlaybackStatus.Interrupted)
    }
    private val focusRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes)
            .setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener(focusListener, handler)
            .build()
    } else {
        null
    }
    private var player: MediaPlayer? = null
    private var playback = AthkarPlayback()
    private var playWhenReady = false
    private var isSeeking = false
    private var queuedSeek: Int? = null

    private val progressUpdate = object : Runnable {
        override fun run() {
            val media = player ?: return
            if (playback.status != PlaybackStatus.Playing) return
            if (!isSeeking) withMedia { updatePosition(media) }
            if (playback.status == PlaybackStatus.Playing) handler.postDelayed(this, 250L)
        }
    }

    fun prepare(mode: AthkarMode) {
        if (player != null) return
        // Resolve by name so a missing optional packaged recording can be reported in the UI.
        val resource = context.resources.getIdentifier(mode.assetName, "raw", context.packageName)
        if (resource == 0) {
            publish(AthkarPlayback(isPreparing = false, issue = AthkarAudioIssue.Missing))
            return
        }
        publish(playback.copy(isPreparing = true, issue = null))
        withMedia {
            val media = MediaPlayer()
            player = media
            media.setAudioAttributes(attributes)
            media.setOnPreparedListener { onPrepared(it) }
            media.setOnSeekCompleteListener { onSeekComplete(it) }
            media.setOnCompletionListener { completed ->
                if (player === completed && playback.status == PlaybackStatus.Playing) {
                    playWhenReady = false
                    handler.removeCallbacks(progressUpdate)
                    abandonFocus()
                    if (isSeeking && playback.positionMs < playback.durationMs) {
                        publish(playback.copy(status = PlaybackStatus.Paused))
                    } else {
                        publish(playback.copy(
                            status = PlaybackStatus.Completed,
                            positionMs = playback.durationMs
                        ))
                    }
                }
            }
            media.setOnErrorListener { failed, _, _ ->
                if (player === failed) failPlayback()
                true
            }
            val recording = context.resources.openRawResourceFd(resource) ?: throw IOException()
            recording.use { media.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            media.prepareAsync()
        }
    }

    fun play() {
        if (player == null || playback.status == PlaybackStatus.Playing) return
        playWhenReady = true
        if (playback.canSeek && playback.positionMs >= playback.durationMs) {
            seekTo(0)
        }
        startIfReady()
    }

    fun pauseForProximity() {
        if (playback.status == PlaybackStatus.Playing) pause(PlaybackStatus.ProximityPaused)
        else if (playWhenReady) pause()
    }

    fun pause(status: PlaybackStatus = PlaybackStatus.Paused) {
        playWhenReady = false
        handler.removeCallbacks(progressUpdate)
        val media = player
        if (media != null && playback.status == PlaybackStatus.Playing) {
            withMedia {
                media.pause()
                if (!isSeeking) updatePosition(media)
            }
        }
        abandonFocus()
        if (playback.issue == null || playback.issue == AthkarAudioIssue.Focus) {
            publish(playback.copy(status = status, issue = null))
        }
    }

    fun seekTo(positionMs: Int) {
        val media = player ?: return
        if (!playback.canSeek) return
        val target = positionMs.coerceIn(0, playback.durationMs)
        val status = if (playback.status == PlaybackStatus.Completed) PlaybackStatus.Paused else playback.status
        publish(playback.copy(status = status, positionMs = target))
        if (isSeeking) queuedSeek = target else withMedia { seek(media, target) }
    }

    fun release() {
        if (playback.status == PlaybackStatus.Playing) pause()
        clearPlayer()
    }

    private fun onPrepared(media: MediaPlayer) {
        if (player !== media) return
        withMedia {
            val duration = media.duration.coerceAtLeast(0)
            val position = playback.positionMs.coerceIn(0, duration)
            publish(playback.copy(isPreparing = false, positionMs = position, durationMs = duration))
            if (position in 1 until duration) seek(media, position)
            startIfReady()
        }
    }

    @Suppress("DEPRECATION")
    private fun seek(media: MediaPlayer, positionMs: Int) {
        isSeeking = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            media.seekTo(positionMs.toLong(), MediaPlayer.SEEK_CLOSEST)
        } else {
            media.seekTo(positionMs)
        }
    }

    private fun onSeekComplete(media: MediaPlayer) {
        if (player !== media) return
        val next = queuedSeek
        queuedSeek = null
        isSeeking = false
        withMedia {
            if (next != null) {
                seek(media, next)
            } else {
                updatePosition(media)
                startIfReady()
            }
        }
    }

    private fun startIfReady() {
        val media = player ?: return
        if (!playWhenReady || playback.isPreparing || isSeeking) return
        playWhenReady = false
        withMedia {
            if (requestFocus()) {
                media.start()
                publish(playback.copy(status = PlaybackStatus.Playing, issue = null))
                handler.post(progressUpdate)
            } else {
                publish(playback.copy(issue = AthkarAudioIssue.Focus))
            }
        }
    }

    private fun updatePosition(media: MediaPlayer) {
        val position = media.currentPosition.coerceIn(0, playback.durationMs)
        publish(playback.copy(positionMs = position))
    }

    @Suppress("DEPRECATION")
    private fun requestFocus(): Boolean {
        val manager = audioManager ?: return false
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            manager.requestAudioFocus(focusRequest)
        } else {
            manager.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
        }
        hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    @Suppress("DEPRECATION")
    private fun abandonFocus() {
        if (!hasFocus) return
        hasFocus = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            audioManager?.abandonAudioFocusRequest(focusRequest)
        } else {
            audioManager?.abandonAudioFocus(focusListener)
        }
    }

    private fun clearPlayer() {
        playWhenReady = false
        isSeeking = false
        queuedSeek = null
        handler.removeCallbacks(progressUpdate)
        abandonFocus()
        val media = player
        player = null
        media?.release()
    }

    private fun failPlayback() {
        clearPlayer()
        publish(playback.copy(
            status = PlaybackStatus.Paused,
            isPreparing = false,
            issue = AthkarAudioIssue.Playback
        ))
    }

    private inline fun withMedia(action: () -> Unit) {
        try {
            action()
        } catch (_: IOException) {
            failPlayback()
        } catch (_: RuntimeException) {
            failPlayback()
        }
    }

    private fun publish(value: AthkarPlayback) {
        playback = value
        onPlaybackChanged(value)
    }
}
