package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.reels.ReelSong
import kotlinx.coroutines.delay

/**
 * Reusable HTTPS MP3 streaming player for Song previews, Audio Detail Pages,
 * and the Instagram-style Profile Song anthem bar.
 */
@Stable
class SongPlayerState(private val appContext: Context? = null) {
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private val watchdogHandler = Handler(Looper.getMainLooper())
    private val bufferingWatchdog = Runnable {
        if (isBuffering && activeSongId != null) {
            releaseInternal()
            isBuffering = false
            isPlaying = false
            errorMessage = "Slow connection — tap play to retry"
        }
    }

    private fun scheduleBufferingWatchdog() {
        watchdogHandler.removeCallbacks(bufferingWatchdog)
        watchdogHandler.postDelayed(bufferingWatchdog, 10_000L)
    }

    private fun cancelBufferingWatchdog() {
        watchdogHandler.removeCallbacks(bufferingWatchdog)
    }

    var activeSongId by mutableStateOf<String?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isBuffering by mutableStateOf(false)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var currentMs by mutableIntStateOf(0)
        private set
    var durationMs by mutableIntStateOf(0)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var clipStartMs by mutableIntStateOf(0)
        private set
    var clipDurationSec by mutableIntStateOf(0)
        private set
    private var loopClipWindow: Boolean = false

    val hasClipWindow: Boolean get() = clipDurationSec > 0
    val clipEndMs: Int
        get() = if (hasClipWindow) {
            val rawEnd = clipStartMs + clipDurationSec * 1000
            if (durationMs > 0) rawEnd.coerceAtMost(durationMs) else rawEnd
        } else durationMs

    fun setClipWindow(startMs: Int, durationSec: Int, loopClip: Boolean = true, seekNow: Boolean = false) {
        clipStartMs = startMs.coerceAtLeast(0)
        clipDurationSec = durationSec.coerceAtLeast(0)
        loopClipWindow = loopClip && durationSec > 0
        if (seekNow && isPrepared && mediaPlayer != null) {
            seekToMs(clipStartMs)
        }
    }

    fun clearClipWindow() {
        clipStartMs = 0
        clipDurationSec = 0
        loopClipWindow = false
    }

    fun playClip(song: ReelSong, startMs: Int, durationSec: Int, loopClip: Boolean = true) {
        val safeStart = startMs.coerceAtLeast(0)
        val safeDur = durationSec.coerceIn(5, 60)
        if (activeSongId == song.id && mediaPlayer != null && isPrepared) {
            clipStartMs = safeStart
            clipDurationSec = safeDur
            loopClipWindow = loopClip
            seekToMs(safeStart)
            runCatching {
                if (!isPlaying) {
                    mediaPlayer?.start()
                    isPlaying = true
                }
            }
            return
        }
        startStream(song = song, startMs = safeStart, durationSec = safeDur, loopClip = loopClip)
    }

    fun playOrToggle(song: ReelSong, defaultStartMs: Int = 0, defaultDurationSec: Int = 0) {
        if (activeSongId == song.id && mediaPlayer != null && isPrepared) {
            runCatching {
                if (isPlaying) {
                    mediaPlayer?.pause()
                    isPlaying = false
                } else {
                    if (hasClipWindow && currentMs >= clipEndMs - 250) {
                        seekToMs(clipStartMs)
                    }
                    mediaPlayer?.start()
                    isPlaying = true
                }
            }
            return
        }
        startStream(
            song = song,
            startMs = defaultStartMs.coerceAtLeast(0),
            durationSec = defaultDurationSec.coerceAtLeast(0),
            loopClip = defaultDurationSec > 0
        )
    }

    private fun startStream(song: ReelSong, startMs: Int, durationSec: Int, loopClip: Boolean) {
        releaseInternal()
        activeSongId = song.id
        clipStartMs = startMs
        clipDurationSec = durationSec
        loopClipWindow = loopClip && durationSec > 0
        isBuffering = true
        isPlaying = false
        errorMessage = null
        progress = 0f
        currentMs = startMs
        durationMs = 0
        scheduleBufferingWatchdog()

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (appContext != null) {
                    setDataSource(
                        appContext,
                        Uri.parse(song.audioUrl),
                        mapOf("User-Agent" to "ChatVibe/1.0")
                    )
                } else {
                    setDataSource(song.audioUrl)
                }
                setOnPreparedListener { prepared ->
                    if (mediaPlayer !== prepared) return@setOnPreparedListener
                    cancelBufferingWatchdog()
                    this@SongPlayerState.isPrepared = true
                    this@SongPlayerState.isBuffering = false
                    val dur = prepared.duration.coerceAtLeast(0)
                    this@SongPlayerState.durationMs = dur
                    val safeStart = if (dur > 0) this@SongPlayerState.clipStartMs.coerceIn(0, (dur - 1000).coerceAtLeast(0)) else 0
                    this@SongPlayerState.clipStartMs = safeStart
                    runCatching {
                        if (safeStart > 0) prepared.seekTo(safeStart)
                        prepared.start()
                        this@SongPlayerState.isPlaying = true
                    }
                }
                setOnCompletionListener {
                    cancelBufferingWatchdog()
                    if (this@SongPlayerState.loopClipWindow && this@SongPlayerState.hasClipWindow) {
                        runCatching {
                            seekTo(this@SongPlayerState.clipStartMs)
                            start()
                            this@SongPlayerState.isPlaying = true
                            this@SongPlayerState.currentMs = this@SongPlayerState.clipStartMs
                        }
                    } else {
                        this@SongPlayerState.isPlaying = false
                        this@SongPlayerState.progress = 0f
                        this@SongPlayerState.currentMs = 0
                        runCatching { seekTo(0) }
                    }
                }
                setOnInfoListener { _, what, _ ->
                    when (what) {
                        MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                            this@SongPlayerState.isBuffering = true
                            scheduleBufferingWatchdog()
                        }
                        MediaPlayer.MEDIA_INFO_BUFFERING_END -> {
                            this@SongPlayerState.isBuffering = false
                            cancelBufferingWatchdog()
                        }
                    }
                    false
                }
                setOnErrorListener { _, _, _ ->
                    cancelBufferingWatchdog()
                    this@SongPlayerState.isPrepared = false
                    this@SongPlayerState.isBuffering = false
                    this@SongPlayerState.isPlaying = false
                    this@SongPlayerState.errorMessage = "Slow connection — tap play to retry"
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            cancelBufferingWatchdog()
            this@SongPlayerState.isPrepared = false
            this@SongPlayerState.isBuffering = false
            this@SongPlayerState.isPlaying = false
            this@SongPlayerState.errorMessage = "Slow connection — tap play to retry"
        }
    }

    fun seekTo(fraction: Float) {
        val mp = mediaPlayer ?: return
        if (!isPrepared || durationMs <= 0) return
        val target = (fraction.coerceIn(0f, 1f) * durationMs).toInt()
        runCatching {
            mp.seekTo(target)
            currentMs = target
            progress = fraction.coerceIn(0f, 1f)
        }
    }

    fun seekToMs(targetMs: Int) {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        val clamped = if (durationMs > 0) targetMs.coerceIn(0, durationMs) else targetMs.coerceAtLeast(0)
        runCatching {
            mp.seekTo(clamped)
            currentMs = clamped
            if (durationMs > 0) {
                progress = (clamped.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            }
        }
    }

    fun syncProgress() {
        val mp = mediaPlayer ?: return
        if (!isPrepared) return
        val dur = runCatching { mp.duration }.getOrDefault(0)
        val pos = runCatching { mp.currentPosition }.getOrDefault(0)
        if (dur > 0) {
            durationMs = dur
            currentMs = pos
            progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            // Enforce trimmed clip loop window smoothly
            if (loopClipWindow && hasClipWindow && pos >= clipEndMs) {
                runCatching {
                    mp.seekTo(clipStartMs)
                    currentMs = clipStartMs
                    progress = (clipStartMs.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                }
            }
        }
    }

    fun stop() {
        releaseInternal()
        activeSongId = null
        isPlaying = false
        isBuffering = false
        progress = 0f
        currentMs = 0
        durationMs = 0
        errorMessage = null
        clearClipWindow()
    }

    private fun releaseInternal() {
        cancelBufferingWatchdog()
        isPrepared = false
        val mp = mediaPlayer
        mediaPlayer = null
        runCatching {
            if (mp != null) {
                if (mp.isPlaying) mp.stop()
                mp.reset()
                mp.release()
            }
        }
    }
}

@Composable
fun rememberSongPlayerState(): SongPlayerState {
    val context = LocalContext.current.applicationContext
    val state = remember(context) { SongPlayerState(context) }

    LaunchedEffect(state.isPlaying, state.activeSongId) {
        while (state.isPlaying && state.activeSongId != null) {
            state.syncProgress()
            delay(200L)
        }
    }

    DisposableEffect(Unit) {
        onDispose { state.stop() }
    }

    return state
}

fun formatSongTime(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}
