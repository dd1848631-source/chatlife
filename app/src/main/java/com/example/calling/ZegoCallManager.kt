package com.example.calling

import android.app.Application
import android.view.TextureView
import com.example.BuildConfig
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.callback.IZegoEventHandler
import im.zego.zegoexpress.constants.ZegoRoomState
import im.zego.zegoexpress.constants.ZegoScenario
import im.zego.zegoexpress.constants.ZegoUpdateType
import im.zego.zegoexpress.constants.ZegoViewMode
import im.zego.zegoexpress.entity.ZegoCanvas
import im.zego.zegoexpress.entity.ZegoEngineProfile
import im.zego.zegoexpress.entity.ZegoStream
import im.zego.zegoexpress.entity.ZegoUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject

enum class CallStatus {
    IDLE,
    MISSING_KEYS,
    CONNECTING,
    CONNECTED,
    ERROR
}

data class RemoteCallParticipant(
    val userId: String,
    val userName: String,
    val streamId: String
)

data class CallUiState(
    val status: CallStatus = CallStatus.IDLE,
    val roomId: String = "",
    val isVideo: Boolean = false,
    val isMicMuted: Boolean = false,
    val isCameraEnabled: Boolean = false,
    val isSpeakerOn: Boolean = true,
    val useFrontCamera: Boolean = true,
    val remoteParticipants: List<RemoteCallParticipant> = emptyList(),
    val callDurationSec: Int = 0,
    val errorMessage: String? = null
)

/**
 * Manages real-time 1-to-1 and group voice/video calls using ZegoCloud Express SDK.
 * Credentials are read strictly from BuildConfig (configured via AI Studio Secrets panel).
 */
class ZegoCallManager(private val application: Application) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var engine: ZegoExpressEngine? = null
    private var timerJob: Job? = null
    private var localStreamId: String = ""
    private var activeRoomId: String = ""
    private var localPreviewView: TextureView? = null
    private val remoteViews = mutableMapOf<String, TextureView>()

    private val _state = MutableStateFlow(CallUiState())
    val state: StateFlow<CallUiState> = _state.asStateFlow()

    private val rawAppId: String
        get() = runCatching { BuildConfig.ZEGOCLOUD_APP_ID }
            .getOrDefault("")
            .trim()
            .trim('"', '\'')

    private val rawAppSign: String
        get() = runCatching { BuildConfig.ZEGOCLOUD_APP_SIGN }
            .getOrDefault("")
            .trim()
            .trim('"', '\'')

    val isConfigured: Boolean
        get() {
            val id = rawAppId.toLongOrNull() ?: 0L
            return id > 0L &&
                rawAppSign.isNotBlank() &&
                !rawAppSign.startsWith("YOUR_", ignoreCase = true) &&
                !rawAppSign.equals("Free", ignoreCase = true) &&
                rawAppSign.length >= 16
        }

    fun sanitizeRoomId(conversationId: String): String {
        val cleaned = conversationId.replace(Regex("[^a-zA-Z0-9_]"), "_").take(56)
        return "cv_$cleaned"
    }

    fun startCall(
        conversationId: String,
        userId: String,
        userName: String,
        isVideo: Boolean
    ) {
        val roomId = sanitizeRoomId(conversationId)
        if (!isConfigured) {
            _state.value = CallUiState(
                status = CallStatus.MISSING_KEYS,
                roomId = roomId,
                isVideo = isVideo,
                isCameraEnabled = isVideo,
                isSpeakerOn = isVideo
            )
            return
        }

        val appId = rawAppId.toLongOrNull() ?: 0L
        val appSign = rawAppSign

        stopCallInternal(resetToIdle = false)
        activeRoomId = roomId
        val safeUserId = userId.replace(Regex("[^a-zA-Z0-9_]"), "_").take(32).ifBlank { "user_${System.currentTimeMillis() % 10000}" }
        localStreamId = "${roomId}_${safeUserId}"

        _state.value = CallUiState(
            status = CallStatus.CONNECTING,
            roomId = roomId,
            isVideo = isVideo,
            isMicMuted = false,
            isCameraEnabled = isVideo,
            isSpeakerOn = isVideo,
            useFrontCamera = true,
            remoteParticipants = emptyList(),
            callDurationSec = 0,
            errorMessage = null
        )

        try {
            val profile = ZegoEngineProfile().apply {
                this.appID = appId
                this.appSign = appSign
                this.scenario = ZegoScenario.DEFAULT
                this.application = this@ZegoCallManager.application
            }

            val created = ZegoExpressEngine.createEngine(profile, object : IZegoEventHandler() {
                override fun onRoomStateUpdate(
                    roomID: String?,
                    state: ZegoRoomState?,
                    errorCode: Int,
                    extendedData: JSONObject?
                ) {
                    scope.launch {
                        when {
                            errorCode != 0 -> {
                                _state.update {
                                    it.copy(
                                        status = CallStatus.ERROR,
                                        errorMessage = "Room connection error ($errorCode). Please verify your ZegoCloud AppID & AppSign."
                                    )
                                }
                            }
                            state == ZegoRoomState.CONNECTED -> {
                                _state.update { it.copy(status = CallStatus.CONNECTED, errorMessage = null) }
                                startDurationTimer()
                            }
                            state == ZegoRoomState.CONNECTING -> {
                                _state.update { it.copy(status = CallStatus.CONNECTING) }
                            }
                            state == ZegoRoomState.DISCONNECTED -> {
                                stopDurationTimer()
                            }
                        }
                    }
                }

                override fun onRoomStreamUpdate(
                    roomID: String?,
                    updateType: ZegoUpdateType?,
                    streamList: ArrayList<ZegoStream>?,
                    extendedData: JSONObject?
                ) {
                    val streams = streamList ?: return
                    scope.launch {
                        if (updateType == ZegoUpdateType.ADD) {
                            val newPeers = streams.mapNotNull { stream ->
                                val sId = stream.streamID ?: return@mapNotNull null
                                if (sId == localStreamId) return@mapNotNull null
                                val uid = stream.user?.userID ?: sId
                                val name = stream.user?.userName?.takeIf { it.isNotBlank() } ?: "Member"
                                RemoteCallParticipant(userId = uid, userName = name, streamId = sId)
                            }
                            if (newPeers.isNotEmpty()) {
                                _state.update { current ->
                                    val merged = (current.remoteParticipants + newPeers)
                                        .distinctBy { it.streamId }
                                    current.copy(remoteParticipants = merged)
                                }
                                newPeers.forEach { peer ->
                                    remoteViews[peer.streamId]?.let { view ->
                                        playRemoteStream(peer.streamId, view)
                                    } ?: engine?.startPlayingStream(peer.streamId)
                                }
                            }
                        } else if (updateType == ZegoUpdateType.DELETE) {
                            val removedIds = streams.mapNotNull { it.streamID }.toSet()
                            removedIds.forEach { sId ->
                                runCatching { engine?.stopPlayingStream(sId) }
                                remoteViews.remove(sId)
                            }
                            _state.update { current ->
                                current.copy(
                                    remoteParticipants = current.remoteParticipants.filterNot { it.streamId in removedIds }
                                )
                            }
                        }
                    }
                }
            })

            engine = created
            created.enableCamera(isVideo)
            created.useFrontCamera(true)
            created.muteMicrophone(false)
            created.setAudioRouteToSpeaker(isVideo)

            localPreviewView?.let { view ->
                if (isVideo) {
                    val canvas = ZegoCanvas(view).apply { viewMode = ZegoViewMode.ASPECT_FILL }
                    created.startPreview(canvas)
                }
            }

            val zegoUser = ZegoUser(safeUserId, userName.ifBlank { "ChatVibe User" })
            created.loginRoom(roomId, zegoUser)
            created.startPublishingStream(localStreamId)
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    status = CallStatus.ERROR,
                    errorMessage = e.message ?: "Unable to initialize ZegoCloud engine."
                )
            }
        }
    }

    fun attachLocalView(view: TextureView?) {
        localPreviewView = view
        val eng = engine ?: return
        if (view != null && _state.value.isCameraEnabled) {
            val canvas = ZegoCanvas(view).apply { viewMode = ZegoViewMode.ASPECT_FILL }
            runCatching { eng.startPreview(canvas) }
        }
    }

    fun attachRemoteView(streamId: String, view: TextureView?) {
        if (view == null) {
            remoteViews.remove(streamId)
            return
        }
        remoteViews[streamId] = view
        playRemoteStream(streamId, view)
    }

    private fun playRemoteStream(streamId: String, view: TextureView) {
        val eng = engine ?: return
        val canvas = ZegoCanvas(view).apply { viewMode = ZegoViewMode.ASPECT_FILL }
        runCatching { eng.startPlayingStream(streamId, canvas) }
    }

    fun toggleMute() {
        val next = !_state.value.isMicMuted
        runCatching { engine?.muteMicrophone(next) }
        _state.update { it.copy(isMicMuted = next) }
    }

    fun toggleCamera() {
        if (!_state.value.isVideo) return
        val next = !_state.value.isCameraEnabled
        runCatching {
            engine?.enableCamera(next)
            if (next) {
                localPreviewView?.let { view ->
                    val canvas = ZegoCanvas(view).apply { viewMode = ZegoViewMode.ASPECT_FILL }
                    engine?.startPreview(canvas)
                }
            } else {
                engine?.stopPreview()
            }
        }
        _state.update { it.copy(isCameraEnabled = next) }
    }

    fun switchCamera() {
        if (!_state.value.isVideo) return
        val next = !_state.value.useFrontCamera
        runCatching { engine?.useFrontCamera(next) }
        _state.update { it.copy(useFrontCamera = next) }
    }

    fun toggleSpeaker() {
        val next = !_state.value.isSpeakerOn
        runCatching { engine?.setAudioRouteToSpeaker(next) }
        _state.update { it.copy(isSpeakerOn = next) }
    }

    fun endCall(): Int {
        val duration = _state.value.callDurationSec
        stopCallInternal(resetToIdle = true)
        return duration
    }

    private fun startDurationTimer() {
        if (timerJob?.isActive == true) return
        timerJob = scope.launch {
            while (true) {
                delay(1000L)
                _state.update { it.copy(callDurationSec = it.callDurationSec + 1) }
            }
        }
    }

    private fun stopDurationTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun stopCallInternal(resetToIdle: Boolean) {
        stopDurationTimer()
        val eng = engine
        if (eng != null) {
            remoteViews.keys.toList().forEach { sId ->
                runCatching { eng.stopPlayingStream(sId) }
            }
            runCatching { eng.stopPreview() }
            runCatching { eng.stopPublishingStream() }
            if (activeRoomId.isNotBlank()) {
                runCatching { eng.logoutRoom(activeRoomId) }
            }
            runCatching { ZegoExpressEngine.destroyEngine(null) }
        }
        engine = null
        localPreviewView = null
        remoteViews.clear()
        activeRoomId = ""
        localStreamId = ""
        if (resetToIdle) {
            _state.value = CallUiState(status = CallStatus.IDLE)
        }
    }
}
