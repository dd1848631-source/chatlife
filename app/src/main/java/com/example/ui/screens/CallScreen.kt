package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.calling.CallStatus
import com.example.calling.CallUiState
import com.example.calling.RemoteCallParticipant
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalStrings

@Composable
fun CallScreen(
    peerName: String,
    peerPhotoUri: String?,
    isGroup: Boolean,
    isVideo: Boolean,
    callState: CallUiState,
    onStartCall: () -> Unit,
    onEndCall: (durationSec: Int, wasVideo: Boolean) -> Unit,
    onToggleMute: () -> Unit,
    onToggleCamera: () -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onAttachLocalView: (TextureView?) -> Unit,
    onAttachRemoteView: (String, TextureView?) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current

    val requiredPermissions = remember(isVideo) {
        if (isVideo) arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
        else arrayOf(Manifest.permission.RECORD_AUDIO)
    }

    var permissionsGranted by remember {
        mutableStateOf(
            requiredPermissions.all {
                ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allOk = requiredPermissions.all { results[it] == true }
        permissionsGranted = allOk
        permissionDenied = !allOk
    }

    LaunchedEffect(permissionsGranted) {
        if (permissionsGranted) {
            onStartCall()
        } else {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    val finishCall: () -> Unit = {
        onEndCall(callState.callDurationSec, isVideo)
    }

    BackHandler(onBack = finishCall)

    DisposableEffect(Unit) {
        onDispose {
            onAttachLocalView(null)
        }
    }

    val primaryRemote = callState.remoteParticipants.firstOrNull()
    val secondaryRemotes = remember(callState.remoteParticipants) {
        if (callState.remoteParticipants.size > 1) callState.remoteParticipants.drop(1) else emptyList()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E1028), Color(0xFF191336), Color(0xFF090A14))
                )
            )
    ) {
        // Full-bleed remote video feed when in a video call with a connected remote peer
        if (isVideo && primaryRemote != null && callState.status != CallStatus.MISSING_KEYS) {
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).also { tv ->
                        onAttachRemoteView(primaryRemote.streamId, tv)
                    }
                },
                update = { tv ->
                    onAttachRemoteView(primaryRemote.streamId, tv)
                },
                modifier = Modifier.fillMaxSize()
            )
            // Top & bottom contrast scrims for readability over live video
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
            )
        }

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = finishCall,
                modifier = Modifier.testTag("call_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = peerName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val statusLabel = when {
                    permissionDenied -> strings.callPermissionNeeded
                    callState.status == CallStatus.MISSING_KEYS -> strings.callMissingKeysTitle
                    callState.status == CallStatus.ERROR -> callState.errorMessage ?: "Error"
                    callState.status == CallStatus.CONNECTING -> strings.callConnecting
                    callState.status == CallStatus.CONNECTED && primaryRemote == null -> strings.callWaitingPeer
                    callState.status == CallStatus.CONNECTED -> formatCallTimer(callState.callDurationSec)
                    else -> if (isVideo) strings.videoCall else strings.voiceCall
                }
                Text(
                    text = statusLabel,
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (callState.roomId.isNotBlank() && callState.status != CallStatus.MISSING_KEYS) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (isVideo) strings.videoCall else strings.voiceCall,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Local Camera PiP preview (for active video calls)
        if (isVideo && callState.isCameraEnabled && permissionsGranted &&
            (callState.status == CallStatus.CONNECTING || callState.status == CallStatus.CONNECTED)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 68.dp, end = 16.dp)
                    .size(width = 108.dp, height = 152.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                    .clip(RoundedCornerShape(18.dp))
            ) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).also { tv -> onAttachLocalView(tv) }
                    },
                    update = { tv -> onAttachLocalView(tv) },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Center Content (Voice call, waiting, permission denied, missing secrets, or error)
        when {
            permissionDenied -> {
                CallNoticeCard(
                    icon = if (isVideo) Icons.Rounded.VideocamOff else Icons.Rounded.MicOff,
                    title = if (isVideo) strings.videoCall else strings.voiceCall,
                    body = strings.callPermissionNeeded,
                    buttonLabel = strings.grantPermissions,
                    onButtonClick = { permissionLauncher.launch(requiredPermissions) },
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            callState.status == CallStatus.MISSING_KEYS -> {
                CallNoticeCard(
                    icon = Icons.Rounded.Key,
                    title = strings.callMissingKeysTitle,
                    body = strings.callMissingKeysBody,
                    buttonLabel = strings.close,
                    onButtonClick = finishCall,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            callState.status == CallStatus.ERROR -> {
                CallNoticeCard(
                    icon = Icons.Rounded.CallEnd,
                    title = if (isVideo) strings.videoCall else strings.voiceCall,
                    body = callState.errorMessage ?: "Unable to connect call.",
                    buttonLabel = strings.callRetry,
                    onButtonClick = onStartCall,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            !isVideo || primaryRemote == null -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val pulseTransition = rememberInfiniteTransition(label = "call_pulse")
                    val pulseScale by pulseTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.18f,
                        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
                        label = "pulse_scale"
                    )
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(144.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                        )
                        UserAvatar(
                            name = peerName,
                            photoUri = peerPhotoUri,
                            size = 112.dp,
                            isGroup = isGroup
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = peerName,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    if (callState.status == CallStatus.CONNECTING) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                            Text(strings.callConnecting, color = Color.White.copy(alpha = 0.78f))
                        }
                    } else if (callState.status == CallStatus.CONNECTED) {
                        Text(
                            text = if (primaryRemote == null) {
                                strings.callWaitingPeer
                            } else {
                                formatCallTimer(callState.callDurationSec)
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 16.sp
                        )
                        if (callState.roomId.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = "${strings.callRoomLabel}: ${callState.roomId}",
                                    color = Color.White.copy(alpha = 0.7f),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        if (callState.remoteParticipants.isNotEmpty() && !isVideo) {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "${strings.callParticipants} (${callState.remoteParticipants.size + 1})",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(callState.remoteParticipants, key = { it.streamId }) { peer ->
                                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = 0.14f)) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(peer.userName, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Secondary Group Video Participants Strip
        if (isVideo && secondaryRemotes.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 126.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(secondaryRemotes, key = { it.streamId }) { peer ->
                    GroupMiniVideoTile(peer = peer, onAttach = onAttachRemoteView)
                }
            }
        }

        // Bottom Controls Bar
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF15162A).copy(alpha = 0.88f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallControlCircle(
                    icon = if (callState.isMicMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = if (callState.isMicMuted) strings.callUnmute else strings.callMute,
                    containerColor = if (callState.isMicMuted) Color.White else Color.White.copy(alpha = 0.16f),
                    iconTint = if (callState.isMicMuted) Color(0xFF11121F) else Color.White,
                    onClick = onToggleMute,
                    tag = "call_mute_button"
                )
                if (isVideo) {
                    CallControlCircle(
                        icon = if (callState.isCameraEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        contentDescription = if (callState.isCameraEnabled) strings.callCameraOff else strings.callCameraOn,
                        containerColor = if (!callState.isCameraEnabled) Color.White else Color.White.copy(alpha = 0.16f),
                        iconTint = if (!callState.isCameraEnabled) Color(0xFF11121F) else Color.White,
                        onClick = onToggleCamera,
                        tag = "call_camera_button"
                    )
                    CallControlCircle(
                        icon = Icons.Rounded.Cameraswitch,
                        contentDescription = strings.callFlipCamera,
                        containerColor = Color.White.copy(alpha = 0.16f),
                        iconTint = Color.White,
                        onClick = onSwitchCamera,
                        tag = "call_flip_camera_button"
                    )
                }
                CallControlCircle(
                    icon = if (callState.isSpeakerOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (callState.isSpeakerOn) strings.callSpeakerOff else strings.callSpeakerOn,
                    containerColor = if (callState.isSpeakerOn) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.16f),
                    iconTint = Color.White,
                    onClick = onToggleSpeaker,
                    tag = "call_speaker_button"
                )
                CallControlCircle(
                    icon = Icons.Rounded.CallEnd,
                    contentDescription = strings.callEnd,
                    containerColor = Color(0xFFEF4444),
                    iconTint = Color.White,
                    onClick = finishCall,
                    tag = "call_end_button"
                )
            }
        }
    }
}

@Composable
private fun GroupMiniVideoTile(
    peer: RemoteCallParticipant,
    onAttach: (String, TextureView?) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Black,
        modifier = Modifier
            .size(width = 96.dp, height = 128.dp)
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).also { tv -> onAttach(peer.streamId, tv) }
                },
                modifier = Modifier.fillMaxSize()
            )
            Text(
                text = peer.userName,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    iconTint: Color,
    onClick: () -> Unit,
    tag: String
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(containerColor)
            .testTag(tag)
    ) {
        Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun CallNoticeCard(
    icon: ImageVector,
    title: String,
    body: String,
    buttonLabel: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF1A1C34).copy(alpha = 0.94f),
        modifier = modifier
            .padding(horizontal = 24.dp)
            .widthIn(max = 360.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
            }
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(body, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onButtonClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(buttonLabel)
            }
        }
    }
}

private fun formatCallTimer(seconds: Int): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) "%d:%02d:%02d".format(hrs, mins, secs) else "%02d:%02d".format(mins, secs)
}
