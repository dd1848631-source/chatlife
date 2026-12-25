package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.PostUiItem
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelUiItem
import com.example.data.reels.AutoReelsCatalog
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.ui.components.ReelVideoPlayer
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalStrings
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostSheet(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (imageUri: Uri, caption: String, songId: String?) -> Unit
) {
    val strings = LocalStrings.current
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
                text = "Create New Post",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (selectedImageUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                ) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected post photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                    ) {
                        Text(
                            "Change",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("pick_post_image_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pick Photo from Gallery")
                }
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 400) caption = it },
                label = { Text("Write a caption...") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Attach Song (optional)", style = MaterialTheme.typography.labelLarge)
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
                        leadingIcon = {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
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
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_post_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Share Post", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
fun EditInstagramProfileDialog(
    user: PublicUserProfile,
    currentWebsite: String,
    currentProfileSongId: String?,
    onDismiss: () -> Unit,
    onSave: (displayName: String, bio: String, website: String, profileSongId: String?) -> Unit
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf(user.displayName) }
    var bio by remember { mutableStateOf(user.bio) }
    var website by remember { mutableStateOf(currentWebsite) }
    var songId by remember { mutableStateOf(currentProfileSongId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.editProfile, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.displayName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 160) bio = it },
                    label = { Text(strings.bioOptional) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = website,
                    onValueChange = { if (it.length <= 120) website = it },
                    label = { Text("Website / Link (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Profile Song (Instagram Anthem)", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = songId == null,
                            onClick = { songId = null },
                            label = { Text("None") },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                    items(SongCatalog.songs, key = { it.id }) { song ->
                        FilterChip(
                            selected = songId == song.id,
                            onClick = { songId = song.id },
                            leadingIcon = {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(song.title, maxLines = 1) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, bio, website, songId)
                    onDismiss()
                }
            ) {
                Text(strings.saveChanges)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
fun PostViewerDialog(
    postItem: PostUiItem,
    onDismiss: () -> Unit,
    onToggleLike: () -> Unit,
    onDelete: () -> Unit,
    onOpenSong: (ReelSong) -> Unit
) {
    val song = remember(postItem.post.songId) { SongCatalog.byId(postItem.post.songId) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UserAvatar(postItem.authorName, postItem.authorPhotoUri, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(postItem.authorName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("@${postItem.authorUsername}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (postItem.isMine) {
                        IconButton(onClick = { onDelete(); onDismiss() }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete post", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                AsyncImage(
                    model = File(postItem.post.imagePath),
                    contentDescription = postItem.post.caption,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    contentScale = ContentScale.Crop
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleLike, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (postItem.isLikedByMe) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like post",
                            tint = if (postItem.isLikedByMe) Color(0xFFFF2F68) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text("${postItem.likeCount} likes", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    if (song != null) {
                        Surface(
                            onClick = { onOpenSong(song) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    song.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (postItem.post.caption.isNotBlank()) {
                    Text(
                        text = postItem.post.caption,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun SingleReelViewerDialog(
    reelItem: ReelUiItem,
    onDismiss: () -> Unit,
    onOpenSong: (ReelSong) -> Unit
) {
    val isRemote = remember(reelItem.reel.videoPath) { AutoReelsCatalog.isRemoteVideo(reelItem.reel.videoPath) }
    val uri = remember(reelItem.reel.videoPath, isRemote) {
        if (isRemote) Uri.parse(reelItem.reel.videoPath) else Uri.fromFile(File(reelItem.reel.videoPath))
    }
    val song = remember(reelItem.reel.id, reelItem.reel.musicLabel) {
        AutoReelsCatalog.findTemplateByReelIdOrUrl(reelItem.reel.id, reelItem.reel.videoPath)
            ?.let { SongCatalog.byId(it.songId) }
            ?: SongCatalog.findByMusicLabel(reelItem.reel.musicLabel)
    }

    var isBuffering by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var retryToken by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable {
                    if (hasError) {
                        hasError = false
                        isBuffering = true
                        retryToken += 1
                    } else {
                        isPaused = !isPaused
                    }
                }
        ) {
            if (!hasError) {
                ReelVideoPlayer(
                    videoUri = uri,
                    isRemote = isRemote,
                    isActive = true,
                    shouldPlay = !isPaused,
                    isMuted = false,
                    playbackSpeed = 1.0f,
                    looping = true,
                    retryToken = retryToken,
                    onBufferingChange = { isBuffering = it },
                    onError = { hasError = true },
                    onCompleted = {},
                    onProgress = { progress = it },
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (isBuffering && !hasError) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (isPaused && !hasError) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Resume", tint = Color.White, modifier = Modifier.size(38.dp))
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 12.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Close reel", tint = Color.White)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("@${reelItem.authorUsername}", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (reelItem.reel.caption.isNotBlank()) {
                    Text(reelItem.reel.caption, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    onClick = { onOpenSong(song) },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(reelItem.reel.musicLabel.ifBlank { song.label }, color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color.White.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(3.dp)
                        .background(Color.White)
                )
            }
        }
    }
}
