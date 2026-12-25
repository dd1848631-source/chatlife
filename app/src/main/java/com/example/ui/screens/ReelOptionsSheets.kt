package com.example.ui.screens

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ConversationListItem
import com.example.data.model.ReelCommentUiItem
import com.example.data.model.ReelUiItem
import com.example.data.reels.AutoReelsCatalog
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.ui.components.KeyboardFontRegistry
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatConversationTime
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.ChatVibeFontRegistry

val REEL_SPEED_OPTIONS = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

fun formatCompactCount(count: Int): String = when {
    count >= 1_000_000 -> "%.1fM".format(count / 1_000_000f).removeSuffix(".0")
    count >= 1_000 -> "%.1fK".format(count / 1_000f).replace(".0K", "K")
    else -> count.toString()
}

fun formatSpeedLabel(speed: Float): String =
    if (speed == 1.0f) "1x" else "${speed}x".replace(".0x", "x")

fun downloadReel(
    context: Context,
    reelItem: ReelUiItem,
    downloadingMsg: String,
    localMsg: String,
    onMessage: (String) -> Unit
) {
    val path = reelItem.reel.videoPath
    if (!AutoReelsCatalog.isRemoteVideo(path)) {
        onMessage(localMsg)
        return
    }
    runCatching {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val fileName = "ChatVibe_Reel_${reelItem.reel.id.take(18)}_${System.currentTimeMillis() % 10000}.mp4"
        val request = DownloadManager.Request(Uri.parse(path))
            .setTitle(reelItem.authorName.ifBlank { "ChatVibe Reel" })
            .setDescription(reelItem.reel.caption.take(60))
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "ChatVibe/$fileName")
        dm.enqueue(request)
        onMessage(downloadingMsg)
    }.onFailure {
        onMessage("Download failed. Please check your connection.")
    }
}

fun copyReelLink(
    context: Context,
    reelItem: ReelUiItem,
    copiedMsg: String,
    onMessage: (String) -> Unit
) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val payload = if (AutoReelsCatalog.isRemoteVideo(reelItem.reel.videoPath)) {
        reelItem.reel.videoPath
    } else {
        "ChatVibe Reel by @${reelItem.authorUsername}: ${reelItem.reel.caption}"
    }
    cm.setPrimaryClip(ClipData.newPlainText("ChatVibe Reel", payload))
    onMessage(copiedMsg)
}

fun shareReelExternal(context: Context, reelItem: ReelUiItem) {
    val text = buildString {
        append("Check out this reel by @${reelItem.authorUsername}")
        if (reelItem.reel.caption.isNotBlank()) append(": ${reelItem.reel.caption}")
        if (AutoReelsCatalog.isRemoteVideo(reelItem.reel.videoPath)) {
            append("\n${reelItem.reel.videoPath}")
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share Reel"))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelShareSheet(
    isSaved: Boolean,
    conversations: List<ConversationListItem>,
    onDismiss: () -> Unit,
    onSendToChat: (String) -> Unit,
    onToggleSave: () -> Unit,
    onDownload: () -> Unit,
    onCopyLink: () -> Unit,
    onShareExternal: () -> Unit
) {
    val strings = LocalStrings.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = strings.shareReel,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(10.dp))

            // Quick Instagram-style horizontal action tiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickReelActionTile(
                    icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    label = if (isSaved) strings.reelSaved.take(8) else strings.reelSave,
                    onClick = { onToggleSave(); onDismiss() }
                )
                QuickReelActionTile(
                    icon = Icons.Rounded.Download,
                    label = strings.reelDownload,
                    onClick = { onDownload(); onDismiss() }
                )
                QuickReelActionTile(
                    icon = Icons.Rounded.Link,
                    label = strings.reelCopyLink.substringBefore(" "),
                    onClick = { onCopyLink(); onDismiss() }
                )
                QuickReelActionTile(
                    icon = Icons.Rounded.Share,
                    label = strings.reelShareExternal,
                    onClick = { onShareExternal(); onDismiss() }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

            if (conversations.isEmpty()) {
                Text(
                    text = strings.noConversationsToShare,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(conversations, key = { it.conversation.id }) { conv ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSendToChat(conv.conversation.id) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                name = conv.title,
                                photoUri = conv.avatarUri,
                                size = 42.dp,
                                isGroup = conv.conversation.isGroup
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = conv.title,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = strings.send,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelMoreOptionsSheet(
    item: ReelUiItem,
    isSaved: Boolean,
    playbackSpeed: Float,
    autoScrollEnabled: Boolean,
    cleanViewEnabled: Boolean,
    onDismiss: () -> Unit,
    onToggleSave: () -> Unit,
    onDownload: () -> Unit,
    onCopyLink: () -> Unit,
    onShareExternal: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleAutoScroll: (Boolean) -> Unit,
    onToggleCleanView: (Boolean) -> Unit,
    onNotInterested: () -> Unit,
    onDelete: () -> Unit,
    isSongSaved: Boolean = false,
    onToggleSaveSong: (() -> Unit)? = null,
    onOpenSong: (() -> Unit)? = null
) {
    val strings = LocalStrings.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Instagram-style quick pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickReelActionTile(
                    icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    label = strings.reelSave,
                    onClick = { onToggleSave(); onDismiss() }
                )
                QuickReelActionTile(
                    icon = Icons.Rounded.Download,
                    label = strings.reelDownload,
                    onClick = { onDownload(); onDismiss() }
                )
                QuickReelActionTile(
                    icon = Icons.Rounded.Link,
                    label = strings.reelCopyLink.substringBefore(" "),
                    onClick = { onCopyLink(); onDismiss() }
                )
                QuickReelActionTile(
                    icon = Icons.Rounded.Share,
                    label = strings.reelShareExternal,
                    onClick = { onShareExternal(); onDismiss() }
                )
            }

            HorizontalDivider()

            // Playback Speed Picker
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Text(strings.reelSpeed, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(REEL_SPEED_OPTIONS) { speed ->
                    FilterChip(
                        selected = playbackSpeed == speed,
                        onClick = { onSpeedChange(speed) },
                        label = { Text(formatSpeedLabel(speed)) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("reel_speed_${formatSpeedLabel(speed)}")
                    )
                }
            }

            HorizontalDivider()

            // Auto-scroll next reel switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleAutoScroll(!autoScrollEnabled) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(strings.reelAutoScroll, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(checked = autoScrollEnabled, onCheckedChange = onToggleAutoScroll)
            }

            // Clean View (hide overlay text) switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleCleanView(!cleanViewEnabled) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (cleanViewEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = null
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = if (cleanViewEnabled) strings.reelShowUi else strings.reelClearView,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = cleanViewEnabled, onCheckedChange = onToggleCleanView)
            }

            if (onOpenSong != null) {
                SheetMenuRow(
                    icon = Icons.Rounded.MusicNote,
                    label = "Listen & view song",
                    onClick = { onOpenSong(); onDismiss() }
                )
            }
            if (onToggleSaveSong != null) {
                SheetMenuRow(
                    icon = if (isSongSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    label = if (isSongSaved) "Song saved (tap to remove)" else "Save song",
                    onClick = { onToggleSaveSong(); onDismiss() }
                )
            }

            if (!item.isMine) {
                SheetMenuRow(
                    icon = Icons.Rounded.ThumbDown,
                    label = strings.reelNotInterested,
                    onClick = { onNotInterested(); onDismiss() }
                )
            } else {
                SheetMenuRow(
                    icon = Icons.Rounded.Delete,
                    label = strings.deleteReel,
                    tint = MaterialTheme.colorScheme.error,
                    onClick = { onDelete(); onDismiss() }
                )
            }
        }
    }
}

@Composable
private fun QuickReelActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SheetMenuRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = tint)
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, color = tint)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReelSheet(
    isBusy: Boolean,
    defaultFontId: String,
    preselectedSong: ReelSong? = null,
    onDismiss: () -> Unit,
    onSubmit: (videoUri: Uri, caption: String, musicLabel: String, fontStyleId: String) -> Unit
) {
    val strings = LocalStrings.current
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var caption by remember { mutableStateOf("") }
    var musicLabel by remember(preselectedSong) { mutableStateOf(preselectedSong?.label ?: "") }
    var selectedFontId by remember { mutableStateOf(defaultFontId) }

    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) selectedVideoUri = uri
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
                text = strings.postReel,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = {
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pick_reel_video_button")
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (selectedVideoUri != null) strings.reelVideoSelected else strings.pickReelVideo)
            }

            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text(strings.reelCaptionHint) },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = musicLabel,
                onValueChange = { musicLabel = it },
                label = { Text(strings.reelMusicHint) },
                leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Free Trending Songs", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SongCatalog.songs, key = { it.id }) { song ->
                    val selected = musicLabel == song.label
                    FilterChip(
                        selected = selected,
                        onClick = { musicLabel = song.label },
                        leadingIcon = {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(song.title, maxLines = 1) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Text(strings.selectCaptionFont, style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ChatVibeFontRegistry.fonts, key = { it.id }) { font ->
                    FilterChip(
                        selected = font.id == selectedFontId,
                        onClick = { selectedFontId = font.id },
                        label = {
                            Text(text = font.displayName, fontFamily = font.fontFamily, maxLines = 1)
                        },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val uri = selectedVideoUri ?: return@Button
                    onSubmit(uri, caption, musicLabel, selectedFontId)
                },
                enabled = selectedVideoUri != null && !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_reel_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(strings.postReel, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelCommentsSheet(
    comments: List<ReelCommentUiItem>,
    keyboardFontStyleId: String,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit
) {
    val strings = LocalStrings.current
    var draft by remember { mutableStateOf("") }
    val activeStyle = remember(keyboardFontStyleId) { KeyboardFontRegistry.byId(keyboardFontStyleId) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "${strings.comments} (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.noCommentsYet,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                    contentPadding = PaddingValues(vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(comments, key = { it.comment.id }) { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            UserAvatar(item.authorName, item.authorPhotoUri, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.authorName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        formatConversationTime(item.comment.createdAtMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(item.comment.text, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (item.isMine) {
                                IconButton(onClick = { onDeleteComment(item.comment.id) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = strings.deleteMessage,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (keyboardFontStyleId != "normal") {
                Text(
                    text = "${strings.keyboardFontActive}: ${activeStyle.name} (${activeStyle.sample})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(strings.addCommentHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).testTag("reel_comment_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val trimmed = draft.trim()
                        if (trimmed.isNotEmpty()) {
                            onAddComment(trimmed)
                            draft = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .testTag("reel_comment_send")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = strings.send,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
