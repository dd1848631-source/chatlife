package com.example.ui.components

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.BubbleShapeType
import com.example.data.model.DeliveryStatus
import com.example.data.model.MessageType
import com.example.data.model.MessageUiItem
import com.example.data.model.WallpaperType
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalChatVibeStyle
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun bubbleShapeFor(type: BubbleShapeType, isMine: Boolean): Shape = when (type) {
    BubbleShapeType.ROUNDED -> RoundedCornerShape(20.dp)
    BubbleShapeType.TAIL -> if (isMine) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 4.dp, bottomEnd = 20.dp)
    }
    BubbleShapeType.PILL -> RoundedCornerShape(28.dp)
    BubbleShapeType.SOFT_CLOUD -> if (isMine) {
        RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomStart = 26.dp, bottomEnd = 18.dp)
    } else {
        RoundedCornerShape(topStart = 10.dp, topEnd = 26.dp, bottomStart = 18.dp, bottomEnd = 26.dp)
    }
    BubbleShapeType.SHARP -> if (isMine) {
        RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 2.dp, bottomEnd = 12.dp)
    }
}

@Composable
fun VibeWallpaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val style = LocalChatVibeStyle.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (style.useGradient) {
                    Modifier.background(
                        Brush.verticalGradient(listOf(style.gradientStart, style.gradientEnd, style.background))
                    )
                } else {
                    Modifier.background(style.background)
                }
            )
    ) {
        when (style.wallpaper) {
            WallpaperType.AURORA -> Image(
                painter = painterResource(id = R.drawable.img_wallpaper_aurora_1797772211268),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.55f),
                contentScale = ContentScale.Crop
            )
            WallpaperType.PASTEL -> Image(
                painter = painterResource(id = R.drawable.img_wallpaper_pastel_1797772211671),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.75f),
                contentScale = ContentScale.Crop
            )
            WallpaperType.LUXURY -> Image(
                painter = painterResource(id = R.drawable.img_wallpaper_luxury_1797772212662),
                contentDescription = null,
                modifier = Modifier.fillMaxSize().alpha(0.60f),
                contentScale = ContentScale.Crop
            )
            WallpaperType.SUBTLE_DOTS -> Canvas(modifier = Modifier.fillMaxSize().alpha(0.14f)) {
                val step = 28.dp.toPx()
                var x = step / 2
                while (x < size.width) {
                    var y = step / 2
                    while (y < size.height) {
                        drawCircle(color = style.themeSpec.primary, radius = 2.dp.toPx(), center = Offset(x, y))
                        y += step
                    }
                    x += step
                }
            }
            WallpaperType.GRID_LINES -> Canvas(modifier = Modifier.fillMaxSize().alpha(0.09f)) {
                val step = 36.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(style.themeSpec.primary, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(style.themeSpec.primary, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    y += step
                }
            }
            WallpaperType.NONE -> Unit
        }
        content()
    }
}

@Composable
fun UserAvatar(
    name: String,
    photoUri: String?,
    size: Dp = 46.dp,
    isOnline: Boolean = false,
    showOnlineBadge: Boolean = false,
    isGroup: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = listOf(
        Color(0xFF725CFE), Color(0xFFEC4899), Color(0xFF0284C7),
        Color(0xFF059669), Color(0xFFC8A048), Color(0xFFE55D3C)
    )
    val bg = palette[(name.hashCode().let { if (it < 0) -it else it }) % palette.size]
    val initials = name.trim().split(" ").filter { it.isNotBlank() }
        .take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "CV" }

    Box(modifier = modifier.size(size)) {
        val file = photoUri?.let { File(it) }
        if (file != null && file.exists()) {
            AsyncImage(
                model = file,
                contentDescription = name,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(bg, bg.copy(alpha = 0.72f)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isGroup) {
                    Icon(
                        Icons.Rounded.Groups,
                        contentDescription = name,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.52f)
                    )
                } else {
                    Text(
                        text = initials,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        if (showOnlineBadge && isOnline) {
            Box(
                modifier = Modifier
                    .size((size.value * 0.28f).coerceIn(10f, 14f).dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E))
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
            )
        }
    }
}

@Composable
fun LocalModeNoticeBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalStrings.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Info,
                contentDescription = strings.localModeTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    strings.localModeTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    strings.localModeSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChatMessageBubble(
    item: MessageUiItem,
    isGroup: Boolean,
    showReadReceipts: Boolean,
    onLongOrTap: () -> Unit,
    onReactQuick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalChatVibeStyle.current
    val strings = LocalStrings.current
    val msg = item.message
    val bubbleColor = if (item.isMine) style.sentBubble else style.receivedBubble
    val contentColor = if (item.isMine) style.onSentBubble else style.onReceivedBubble
    val shape = bubbleShapeFor(style.bubbleShape, item.isMine)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp),
        horizontalAlignment = if (item.isMine) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (item.isMine) Arrangement.End else Arrangement.Start
        ) {
            if (!item.isMine && isGroup) {
                UserAvatar(
                    name = item.senderName,
                    photoUri = item.senderPhotoUri,
                    size = 28.dp,
                    modifier = Modifier.padding(end = 6.dp, bottom = 4.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .widthIn(max = 286.dp)
                    .clickable(onClick = onLongOrTap),
                shape = shape,
                color = if (msg.type == MessageType.STICKER.name && !msg.isDeleted) Color.Transparent else bubbleColor,
                tonalElevation = if (msg.type == MessageType.STICKER.name) 0.dp else 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (!item.isMine && isGroup && !msg.isDeleted) {
                        Text(
                            text = item.senderName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    if (msg.isDeleted) {
                        Text(
                            text = strings.deletedMessageText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = contentColor.copy(alpha = 0.65f)
                        )
                    } else {
                        if (!msg.replyToPreview.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(contentColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Column {
                                    Text(
                                        text = msg.replyToSenderName ?: "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = contentColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = msg.replyToPreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = contentColor.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        when (msg.type) {
                            MessageType.STICKER.name -> {
                                Text(
                                    text = msg.stickerLabel ?: "✨",
                                    fontSize = 54.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            MessageType.IMAGE.name -> {
                                val file = msg.mediaUri?.let { File(it) }
                                if (file != null && file.exists()) {
                                    AsyncImage(
                                        model = file,
                                        contentDescription = strings.photos,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(190.dp)
                                            .clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    if (msg.textContent.isNotBlank()) Spacer(Modifier.height(6.dp))
                                }
                                if (msg.textContent.isNotBlank()) {
                                    Text(msg.textContent, style = MaterialTheme.typography.bodyLarge, color = contentColor)
                                }
                            }
                            MessageType.VIDEO.name -> {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.Black.copy(alpha = 0.25f))
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = strings.videos, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        msg.textContent.ifBlank { strings.videos },
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            MessageType.VOICE.name -> {
                                VoiceNotePlayerRow(
                                    filePath = msg.mediaUri,
                                    durationMs = msg.audioDurationMs,
                                    contentColor = contentColor
                                )
                            }
                            else -> {
                                Text(
                                    text = msg.textContent,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = contentColor
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (msg.isEdited && !msg.isDeleted) {
                            Text(
                                text = strings.editedLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.type == MessageType.STICKER.name) MaterialTheme.colorScheme.onSurfaceVariant else contentColor.copy(alpha = 0.72f)
                            )
                        }
                        Text(
                            text = formatMessageTime(msg.timestampMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (msg.type == MessageType.STICKER.name) MaterialTheme.colorScheme.onSurfaceVariant else contentColor.copy(alpha = 0.72f)
                        )
                        if (item.isMine && !msg.isDeleted) {
                            val isRead = showReadReceipts && msg.status == DeliveryStatus.READ.name
                            Icon(
                                imageVector = if (msg.status == DeliveryStatus.SENT.name) Icons.Rounded.Done else Icons.Rounded.DoneAll,
                                contentDescription = msg.status,
                                modifier = Modifier.size(14.dp),
                                tint = if (isRead) Color(0xFF4ADE80) else contentColor.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }

        if (item.reactions.isNotEmpty() && !msg.isDeleted) {
            Row(
                modifier = Modifier.padding(top = 2.dp, start = if (item.isMine) 0.dp else 8.dp, end = if (item.isMine) 8.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item.reactions.forEach { (emoji, count) ->
                    val isMineReaction = emoji == item.myReaction
                    Surface(
                        modifier = Modifier.clickable { onReactQuick(emoji) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isMineReaction) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (count > 1) "$emoji $count" else emoji,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceNotePlayerRow(
    filePath: String?,
    durationMs: Long,
    contentColor: Color
) {
    var isPlaying by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(filePath) {
        onDispose {
            runCatching { player?.release() }
            player = null
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable {
                    if (isPlaying) {
                        runCatching { player?.stop(); player?.release() }
                        player = null
                        isPlaying = false
                    } else if (!filePath.isNullOrBlank() && File(filePath).exists()) {
                        runCatching {
                            val mp = MediaPlayer().apply {
                                setDataSource(filePath)
                                prepare()
                                setOnCompletionListener {
                                    isPlaying = false
                                    release()
                                    player = null
                                }
                                start()
                            }
                            player = mp
                            isPlaying = true
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                val heights = listOf(8, 16, 22, 12, 24, 18, 10, 20, 14, 22, 10, 16, 8)
                heights.forEachIndexed { idx, h ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(h.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(contentColor.copy(alpha = if (isPlaying && idx % 2 == 0) 1f else 0.65f))
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Mic, contentDescription = null, tint = contentColor.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatAudioDuration(durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): Result<File> = runCatching {
        val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
        val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        mr.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(64000)
            setAudioSamplingRate(22050)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        recorder = mr
        outputFile = file
        startedAtMs = System.currentTimeMillis()
        file
    }

    fun stopRecording(): Pair<File, Long>? {
        val file = outputFile ?: return null
        val duration = (System.currentTimeMillis() - startedAtMs).coerceAtLeast(1000L)
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            outputFile = null
            if (file.exists() && file.length() > 0) file to duration else null
        } catch (_: Exception) {
            runCatching { recorder?.release() }
            recorder = null
            outputFile = null
            null
        }
    }

    fun cancelRecording() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        outputFile?.delete()
        outputFile = null
    }
}

fun formatMessageTime(ms: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ms))

fun formatConversationTime(ms: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - ms
    return when {
        diff < 60_000L -> "Now"
        diff < 86_400_000L -> SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(ms))
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(ms))
    }
}

fun formatAudioDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(1L)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

object ChatVibeMediaAssets {
    val quickEmojis = listOf("❤️", "😂", "👍", "🔥", "🎉", "😮", "🙏", "✨")
    val emojiGrid = listOf(
        "😀", "😁", "😂", "🤣", "😊", "😍", "🥰", "😘",
        "😎", "🤩", "🥳", "🤔", "🤗", "😴", "😅", "😇",
        "🔥", "✨", "💖", "💯", "🎉", "👏", "🙌", "🙏",
        "👍", "👎", "🤝", "✌️", "🌸", "🌟", "☕", "🎶"
    )
    val stickers = listOf(
        "👋✨", "❤️‍🔥", "🎉🥳", "🚀💫", "😎☕", "🙏🌸", "💯👑", "😂🤣",
        "🎵🎧", "🌙⭐", "🌈💖", "🤝✨"
    )
}
