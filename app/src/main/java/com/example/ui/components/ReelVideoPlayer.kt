package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.reels.ReelVideoCacheManager
import kotlinx.coroutines.delay

/**
 * High-compatibility TextureView + MediaPlayer video surface built specifically
 * for Compose VerticalPager Reels feeds. Unlike VideoView (SurfaceView), TextureView
 * composes cleanly inside pagers with zero z-order glitches, supports async preparation
 * without IllegalStateException (-38, 0), applies smooth center-crop scaling, and
 * releases native resources deterministically on dispose.
 */
@Composable
fun ReelVideoPlayer(
    videoUri: Uri,
    isRemote: Boolean,
    isActive: Boolean,
    shouldPlay: Boolean,
    isMuted: Boolean,
    playbackSpeed: Float,
    looping: Boolean,
    retryToken: Int,
    onBufferingChange: (Boolean) -> Unit,
    onError: () -> Unit,
    onCompleted: () -> Unit,
    onProgress: (Float) -> Unit,
    onCachedStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val remoteUrlString = remember(videoUri, isRemote) {
        if (isRemote) videoUri.toString() else ""
    }
    val cachedLocalFile = remember(remoteUrlString, isRemote, retryToken) {
        if (isRemote) ReelVideoCacheManager.getCachedFile(remoteUrlString) else null
    }
    val effectiveUri = remember(videoUri, cachedLocalFile) {
        if (cachedLocalFile != null) Uri.fromFile(cachedLocalFile) else videoUri
    }
    val effectiveIsRemote = isRemote && cachedLocalFile == null

    LaunchedEffect(cachedLocalFile, isRemote, remoteUrlString) {
        onCachedStateChange(!isRemote || cachedLocalFile != null)
        if (isRemote && cachedLocalFile == null && remoteUrlString.isNotBlank()) {
            ReelVideoCacheManager.ensureCached(remoteUrlString)
        }
    }

    val latestShouldPlay by rememberUpdatedState(shouldPlay)
    val latestIsMuted by rememberUpdatedState(isMuted)
    val latestSpeed by rememberUpdatedState(playbackSpeed)
    val latestLooping by rememberUpdatedState(looping)
    val latestOnBuffering by rememberUpdatedState(onBufferingChange)
    val latestOnError by rememberUpdatedState(onError)
    val latestOnCompleted by rememberUpdatedState(onCompleted)
    val latestOnProgress by rememberUpdatedState(onProgress)

    var mediaPlayer by remember(effectiveUri, retryToken) { mutableStateOf<MediaPlayer?>(null) }
    var isPrepared by remember(effectiveUri, retryToken) { mutableStateOf(false) }
    var isBufferingState by remember(effectiveUri, retryToken) { mutableStateOf(true) }
    var textureViewRef by remember(effectiveUri, retryToken) { mutableStateOf<TextureView?>(null) }
    var videoWidth by remember(effectiveUri, retryToken) { mutableStateOf(0) }
    var videoHeight by remember(effectiveUri, retryToken) { mutableStateOf(0) }

    fun applyCenterCrop(view: TextureView, vw: Int, vh: Int) {
        val viewW = view.width.toFloat()
        val viewH = view.height.toFloat()
        if (viewW <= 0f || viewH <= 0f || vw <= 0 || vh <= 0) return
        val videoRatio = vw.toFloat() / vh.toFloat()
        val viewRatio = viewW / viewH
        val scaleX: Float
        val scaleY: Float
        if (videoRatio > viewRatio) {
            // Video is wider than portrait viewport: gently zoom to fill without harsh cropping
            val targetScale = (videoRatio / viewRatio).coerceAtMost(1.85f)
            scaleX = targetScale
            scaleY = targetScale * (viewRatio / videoRatio)
        } else {
            scaleX = 1f
            scaleY = (viewRatio / videoRatio).coerceAtMost(1.85f)
        }
        val matrix = Matrix()
        matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
        view.setTransform(matrix)
    }

    fun applyVolume(mp: MediaPlayer, muted: Boolean) {
        val vol = if (muted) 0f else 1f
        runCatching { mp.setVolume(vol, vol) }
    }

    fun applySpeed(mp: MediaPlayer, speed: Float, playingNow: Boolean) {
        if (!playingNow) return
        runCatching {
            val safeSpeed = speed.coerceIn(0.5f, 2.0f)
            val params = mp.playbackParams
            if (params.speed != safeSpeed) {
                params.speed = safeSpeed
                mp.playbackParams = params
            }
        }
    }

    // Apply mute changes safely
    LaunchedEffect(isMuted, isPrepared, mediaPlayer) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (isPrepared) applyVolume(mp, isMuted)
    }

    // Apply looping changes safely
    LaunchedEffect(looping, isPrepared, mediaPlayer) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (isPrepared) runCatching { mp.isLooping = looping }
    }

    // Start / pause strictly after preparation completes
    LaunchedEffect(shouldPlay, isActive, isPrepared, mediaPlayer, playbackSpeed) {
        val mp = mediaPlayer ?: return@LaunchedEffect
        if (!isPrepared) return@LaunchedEffect
        runCatching {
            if (shouldPlay && isActive) {
                applyVolume(mp, latestIsMuted)
                if (!mp.isPlaying) {
                    mp.start()
                }
                if (latestSpeed != 1.0f) {
                    applySpeed(mp, latestSpeed, true)
                }
            } else {
                if (mp.isPlaying) {
                    mp.pause()
                }
            }
        }
    }

    // Buffering watchdog: never let a slow/stalled network spin indefinitely
    LaunchedEffect(shouldPlay, isActive, isBufferingState, effectiveUri, retryToken) {
        if (shouldPlay && isActive && isBufferingState) {
            delay(if (effectiveIsRemote) 12_000L else 6_000L)
            if (isBufferingState && latestShouldPlay) {
                isBufferingState = false
                latestOnBuffering(false)
                latestOnError()
            }
        }
    }

    // Smooth progress bar update
    LaunchedEffect(shouldPlay, isActive, isPrepared, mediaPlayer) {
        while (shouldPlay && isActive && isPrepared) {
            val mp = mediaPlayer
            if (mp != null) {
                val dur = runCatching { mp.duration }.getOrDefault(0)
                val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                if (dur > 0) latestOnProgress((pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f))
            }
            delay(100L)
        }
    }

    // Release native MediaPlayer deterministically
    DisposableEffect(effectiveUri, retryToken) {
        onDispose {
            isPrepared = false
            val mp = mediaPlayer
            mediaPlayer = null
            textureViewRef = null
            runCatching {
                if (mp != null) {
                    if (mp.isPlaying) mp.stop()
                    mp.reset()
                    mp.release()
                }
            }
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextureView(ctx).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    private var localSurface: Surface? = null
                    private var localPlayer: MediaPlayer? = null

                    override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                        isBufferingState = true
                        latestOnBuffering(true)
                        val surface = Surface(st)
                        localSurface = surface
                        val player = MediaPlayer()
                        localPlayer = player
                        mediaPlayer = player

                        runCatching {
                            player.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                    .build()
                            )
                            player.setSurface(surface)
                            if (effectiveIsRemote) {
                                player.setDataSource(
                                    context,
                                    effectiveUri,
                                    mapOf("User-Agent" to "ChatVibe/1.0")
                                )
                            } else {
                                player.setDataSource(context, effectiveUri)
                            }
                            player.setOnVideoSizeChangedListener { _, w, h ->
                                videoWidth = w
                                videoHeight = h
                                post { applyCenterCrop(this@apply, w, h) }
                            }
                            player.setOnPreparedListener { mp ->
                                if (mediaPlayer !== mp) return@setOnPreparedListener
                                isPrepared = true
                                mp.isLooping = latestLooping
                                applyVolume(mp, latestIsMuted)
                                if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                                    videoWidth = mp.videoWidth
                                    videoHeight = mp.videoHeight
                                    post { applyCenterCrop(this@apply, mp.videoWidth, mp.videoHeight) }
                                }
                                isBufferingState = false
                                latestOnBuffering(false)
                                if (latestShouldPlay) {
                                    runCatching {
                                        mp.start()
                                        if (latestSpeed != 1.0f) {
                                            applySpeed(mp, latestSpeed, true)
                                        }
                                    }
                                }
                            }
                            player.setOnInfoListener { _, what, _ ->
                                when (what) {
                                    MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                                        isBufferingState = true
                                        latestOnBuffering(true)
                                    }
                                    MediaPlayer.MEDIA_INFO_BUFFERING_END,
                                    MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> {
                                        isBufferingState = false
                                        latestOnBuffering(false)
                                    }
                                }
                                false
                            }
                            player.setOnCompletionListener {
                                latestOnProgress(1f)
                                if (!latestLooping) latestOnCompleted()
                            }
                            player.setOnErrorListener { _, _, _ ->
                                isPrepared = false
                                isBufferingState = false
                                latestOnBuffering(false)
                                latestOnError()
                                true
                            }
                            player.prepareAsync()
                        }.onFailure {
                            isPrepared = false
                            isBufferingState = false
                            latestOnBuffering(false)
                            latestOnError()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                        if (videoWidth > 0 && videoHeight > 0) {
                            applyCenterCrop(this@apply, videoWidth, videoHeight)
                        }
                    }

                    override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                        isPrepared = false
                        val mp = localPlayer
                        localPlayer = null
                        if (mediaPlayer === mp) mediaPlayer = null
                        runCatching {
                            mp?.setSurface(null)
                            mp?.release()
                        }
                        runCatching { localSurface?.release() }
                        localSurface = null
                        return true
                    }

                    override fun onSurfaceTextureUpdated(st: SurfaceTexture) = Unit
                }
                textureViewRef = this
            }
        },
        update = { view ->
            textureViewRef = view
            if (videoWidth > 0 && videoHeight > 0) {
                applyCenterCrop(view, videoWidth, videoHeight)
            }
        }
    )
}
