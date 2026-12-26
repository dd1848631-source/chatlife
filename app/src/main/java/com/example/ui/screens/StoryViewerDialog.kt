package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.feed.FeedCatalog
import com.example.data.model.StoryUiItem
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.ui.components.UserAvatar
import com.example.ui.components.rememberSongPlayerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun StoryViewerDialog(
    stories: List<StoryUiItem>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onMarkSeen: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onOpenSong: (ReelSong) -> Unit,
    onOpenCreator: (StoryUiItem) -> Unit,
    onSendReply: (StoryUiItem, String) -> Unit
) {
    if (stories.isEmpty()) {
        onDismiss()
        return
    }

    val scope = rememberCoroutineScope()
    val songPlayer = rememberSongPlayerState()

    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, stories.lastIndex)) }
    var progress by remember(currentIndex) { mutableFloatStateOf(0f) }
    var isHoldPaused by remember { mutableStateOf(false) }
    var liked by remember(currentIndex) { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    val currentStory = stories.getOrNull(currentIndex) ?: return
    val linkedSong = remember(currentStory.story.songId) { SongCatalog.byId(currentStory.story.songId) }
    val linkedClip = remember(currentStory.story.songId) { SongCatalog.parseClipTag(currentStory.story.songId) }
    val imageModel = remember(currentStory.story.imagePath) {
        if (FeedCatalog.isRemoteMedia(currentStory.story.imagePath)) currentStory.story.imagePath
        else File(currentStory.story.imagePath)
    }

    LaunchedEffect(currentStory.story.id) {
        onMarkSeen(currentStory.story.id)
    }

    LaunchedEffect(currentIndex, isHoldPaused, isTyping) {
        if (isHoldPaused || isTyping) return@LaunchedEffect
        val totalMs = 5500L
        val stepMs = 50L
        var elapsed = (progress * totalMs).toLong()
        while (elapsed < totalMs) {
            delay(stepMs)
            elapsed += stepMs
            progress = (elapsed.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
        }
        if (currentIndex < stories.lastIndex) {
            currentIndex += 1
        } else {
            songPlayer.stop()
            onDismiss()
        }
    }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650L)
            showHeartBurst = false
        }
    }

    Dialog(
        onDismissRequest = {
            songPlayer.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(currentIndex, stories.size) {
                    detectTapGestures(
                        onPress = {
                            val job = scope.launch {
                                delay(260L)
                                isHoldPaused = true
                            }
                            tryAwaitRelease()
                            job.cancel()
                            isHoldPaused = false
                        },
                        onTap = { offset ->
                            if (offset.x < size.width * 0.35f) {
                                if (currentIndex > 0) currentIndex -= 1
                                else progress = 0f
                            } else {
                                if (currentIndex < stories.lastIndex) currentIndex += 1
                                else {
                                    songPlayer.stop()
                                    onDismiss()
                                }
                            }
                        },
                        onDoubleTap = {
                            liked = true
                            showHeartBurst = true
                        }
                    )
                }
        ) {
            AsyncImage(
                model = imageModel,
                contentDescription = currentStory.story.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Top & bottom scrims for crisp readability
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.TopCenter)
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))))
            )

            // Heart burst
            AnimatedVisibility(
                visible = showHeartBurst,
                enter = scaleIn(tween(180)) + fadeIn(tween(120)),
                exit = scaleOut(tween(220)) + fadeOut(tween(200)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFF2F68), modifier = Modifier.size(100.dp))
            }

            // Segmented progress bars + Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.indices.forEach { idx ->
                        val frac = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> progress
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.35f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .fillMaxHeight()
                                    .background(Color.White)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                songPlayer.stop()
                                onOpenCreator(currentStory)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(currentStory.authorName, currentStory.authorPhotoUri, size = 36.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = currentStory.authorUsername,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (currentStory.isAuto) {
                                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF3897F0), modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(
                                text = formatRelativeTime(currentStory.story.createdAtMs),
                                color = Color.White.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    if (currentStory.isMine) {
                        IconButton(
                            onClick = {
                                songPlayer.stop()
                                onDeleteStory(currentStory.story.id)
                                if (stories.size <= 1) onDismiss()
                                else currentIndex = (currentIndex - 1).coerceAtLeast(0)
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete story", tint = Color.White)
                        }
                    }
                    IconButton(
                        onClick = {
                            songPlayer.stop()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp).testTag("story_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = Color.White)
                    }
                }
            }

            // Bottom Caption + Song + Reply bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (currentStory.story.caption.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = currentStory.story.caption,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                if (linkedSong != null) {
                    val isPlayingSong = songPlayer.activeSongId == linkedSong.id && songPlayer.isPlaying
                    Surface(
                        onClick = {
                            songPlayer.stop()
                            onOpenSong(linkedSong)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Black.copy(alpha = 0.52f)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = linkedClip?.let { "${linkedSong.title} • ${it.formatRange()}" }
                                    ?: "${linkedSong.title} • ${linkedSong.artist}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = {
                                    if (linkedClip != null) {
                                        songPlayer.playOrToggle(
                                            linkedSong,
                                            defaultStartMs = linkedClip.safeStartMs,
                                            defaultDurationSec = linkedClip.safeDurationSec
                                        )
                                    } else {
                                        songPlayer.playOrToggle(linkedSong)
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlayingSong) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlayingSong) "Pause song" else "Play song",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = {
                            replyText = it
                            isTyping = it.isNotEmpty()
                        },
                        placeholder = { Text("Send message...", color = Color.White.copy(alpha = 0.72f)) },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color.White.copy(alpha = 0.85f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            liked = !liked
                            if (liked) showHeartBurst = true
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like story",
                            tint = if (liked) Color(0xFFFF2F68) else Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    if (replyText.isNotBlank()) {
                        IconButton(
                            onClick = {
                                val msg = replyText.trim()
                                replyText = ""
                                isTyping = false
                                onSendReply(currentStory, msg)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send reply", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStorySheet(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (imageUri: Uri, caption: String, songId: String?) -> Unit
) {
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var selectedSongId by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedImageUri = uri
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Add to Your Story",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (selectedImageUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                ) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected story photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                    ) {
                        Text("Change", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("pick_story_image_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pick Story Photo")
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 180) caption = it },
                label = { Text("Story caption (optional)") },
                maxLines = 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Add Music (optional)", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSongId == null,
                        onClick = { selectedSongId = null },
                        label = { Text("None") },
                        modifier = Modifier.height(48.dp)
                    )
                }
                items(SongCatalog.songs, key = { it.id }) { song ->
                    FilterChip(
                        selected = selectedSongId == song.id,
                        onClick = { selectedSongId = song.id },
                        leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(song.title, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val uri = selectedImageUri ?: return@Button
                    onSubmit(uri, caption, selectedSongId)
                },
                enabled = selectedImageUri != null && !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_story_button")
            ) {
                if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Share Story (24h)", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

fun formatRelativeTime(createdAtMs: Long): String {
    val diffMs = (System.currentTimeMillis() - createdAtMs).coerceAtLeast(0L)
    val mins = diffMs / 60_000L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        mins < 1440 -> "${mins / 60}h ago"
        else -> "${mins / 1440}d ago"
    }
}
