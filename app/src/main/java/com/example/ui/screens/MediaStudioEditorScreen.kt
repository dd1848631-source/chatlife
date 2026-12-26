package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.data.reels.SongClipSelection
import com.example.ui.components.KeyboardFontRegistry
import com.example.ui.components.MusicClipTrimmerSheet
import com.example.ui.components.ReelVideoPlayer
import com.example.ui.media.DrawStroke
import com.example.ui.media.EditorStickerOverlay
import com.example.ui.media.EditorTextOverlay
import com.example.ui.media.MediaAdjustments
import com.example.ui.media.MediaFilterCatalog
import com.example.ui.media.MediaFilterPreset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class EditorTool(val label: String) {
    FILTERS("Filters"),
    ADJUST("Adjust"),
    TEXT("Text"),
    STICKERS("Stickers"),
    DRAW("Draw"),
    MUSIC("Music")
}

/**
 * Full-featured FREE Story / Post / Reel Studio Editor.
 * - 18 ColorMatrix filters
 * - Adjustments: Brightness, Contrast, Saturation, Warmth, Fade, Vignette, Beauty Glow, Rotate, Flip
 * - Draggable Text overlays with colors, background pill, and font style
 * - 24 Draggable Emoji stickers
 * - Freehand Doodle brush with colors, size & undo
 * - Indian / Free Song picker
 * - For Photos (Story/Post): bakes all edits cleanly into a JPEG file before posting!
 */
@Composable
fun MediaStudioEditorScreen(
    mediaUri: Uri,
    target: StudioMediaTarget,
    initialFilter: MediaFilterPreset = MediaFilterCatalog.filters.first(),
    initialBeautyGlow: Float = 0f,
    onClose: () -> Unit,
    onPublishPhoto: (exportedUri: Uri, target: StudioMediaTarget, caption: String, songId: String?) -> Unit,
    onPublishReel: (videoUri: Uri, caption: String, musicLabel: String, fontStyleId: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    var activeTool by remember { mutableStateOf(EditorTool.FILTERS) }
    var selectedFilter by remember { mutableStateOf(initialFilter) }
    var adjustments by remember { mutableStateOf(MediaAdjustments(beautyGlow = initialBeautyGlow)) }
    var caption by remember { mutableStateOf("") }
    var selectedSong by remember { mutableStateOf<ReelSong?>(null) }
    var selectedSongClip by remember { mutableStateOf<SongClipSelection?>(null) }
    var showMusicTrimmer by remember { mutableStateOf(false) }
    var selectedFontStyleId by remember { mutableStateOf("poppins") }
    var isExporting by remember { mutableStateOf(false) }

    val textOverlays = remember { mutableStateListOf<EditorTextOverlay>() }
    val stickerOverlays = remember { mutableStateListOf<EditorStickerOverlay>() }
    val drawStrokes = remember { mutableStateListOf<DrawStroke>() }
    var currentStrokePoints by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var activeBrushColor by remember { mutableStateOf(MediaFilterCatalog.brushColors.first()) }
    var activeBrushSize by remember { mutableFloatStateOf(0.014f) }

    var showAddTextDialog by remember { mutableStateOf(false) }
    var textDraft by remember { mutableStateOf("") }
    var textColor by remember { mutableStateOf(Color.White) }
    var textBgPill by remember { mutableStateOf(true) }

    var reelPreviewSpeed by remember { mutableFloatStateOf(1.0f) }

    BackHandler(onBack = onClose)

    val composeMatrix = remember(selectedFilter, adjustments) {
        MediaFilterCatalog.buildComposeColorMatrix(selectedFilter, adjustments)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
            Text(
                text = "Edit ${target.label}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f)
            )
            if (target != StudioMediaTarget.REEL) {
                IconButton(
                    onClick = { adjustments = adjustments.copy(rotationDeg = (adjustments.rotationDeg + 90) % 360) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.RotateRight, contentDescription = "Rotate", tint = Color.White)
                }
                IconButton(
                    onClick = { adjustments = adjustments.copy(flipHorizontal = !adjustments.flipHorizontal) },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.Flip, contentDescription = "Flip", tint = Color.White)
                }
            }
            Button(
                enabled = !isExporting,
                onClick = {
                    val song = selectedSong
                    val clip = selectedSongClip
                    val encodedSongId = if (song != null && clip != null) {
                        SongCatalog.encodeClipTag(song.id, clip.safeStartMs, clip.safeDurationSec)
                    } else song?.id
                    if (target == StudioMediaTarget.REEL) {
                        val musicLabel = when {
                            song != null && clip != null -> "${song.title} (${clip.formatRange()}) • ${song.artist}"
                            song != null -> song.label
                            else -> "Original Audio"
                        }
                        onPublishReel(mediaUri, caption.trim(), musicLabel, selectedFontStyleId)
                    } else {
                        isExporting = true
                        scope.launch {
                            val exported = MediaFilterCatalog.exportEditedImage(
                                context = context,
                                sourceUri = mediaUri,
                                filter = selectedFilter,
                                adjustments = adjustments,
                                strokes = drawStrokes.toList(),
                                texts = textOverlays.toList(),
                                stickers = stickerOverlays.toList(),
                                prefix = target.name.lowercase()
                            )
                            isExporting = false
                            onPublishPhoto(exported ?: mediaUri, target, caption.trim(), encodedSongId)
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.padding(end = 6.dp).testTag("studio_publish_button")
            ) {
                if (isExporting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Post ${target.label}")
                }
            }
        }

        // Interactive Canvas Area
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF111111))
        ) {
            val canvasW = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val canvasH = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

            if (target == StudioMediaTarget.REEL) {
                ReelVideoPlayer(
                    videoUri = mediaUri,
                    isRemote = false,
                    isActive = true,
                    shouldPlay = true,
                    isMuted = false,
                    playbackSpeed = reelPreviewSpeed,
                    looping = true,
                    retryToken = 0,
                    onBufferingChange = {},
                    onError = {},
                    onCompleted = {},
                    onProgress = {},
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            colorFilter = ColorFilter.colorMatrix(composeMatrix)
                        }
                )
            } else {
                AsyncImage(
                    model = mediaUri,
                    contentDescription = "Editable media",
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.colorMatrix(composeMatrix),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = adjustments.rotationDeg.toFloat()
                            scaleX = if (adjustments.flipHorizontal) -1f else 1f
                        }
                )
            }

            // Filter tint, beauty glow, vignette overlays
            if (selectedFilter.tintHex != null && selectedFilter.tintAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(selectedFilter.tintHex!!).copy(alpha = selectedFilter.tintAlpha))
                )
            }
            if (adjustments.beautyGlow > 0.02f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = (adjustments.beautyGlow * 0.22f).coerceIn(0f, 0.16f)))
                )
            }
            val totalVig = (selectedFilter.vignette + adjustments.vignette).coerceIn(0f, 0.85f)
            if (totalVig > 0.02f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = totalVig)),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
            }

            // Freehand Draw Layer
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (activeTool == EditorTool.DRAW) {
                            Modifier.pointerInput(activeBrushColor, activeBrushSize) {
                                detectDragGestures(
                                    onDragStart = { offset ->
                                        currentStrokePoints = listOf(
                                            (offset.x / canvasW).coerceIn(0f, 1f) to
                                                (offset.y / canvasH).coerceIn(0f, 1f)
                                        )
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val pt = (change.position.x / canvasW).coerceIn(0f, 1f) to
                                            (change.position.y / canvasH).coerceIn(0f, 1f)
                                        currentStrokePoints = currentStrokePoints + pt
                                    },
                                    onDragEnd = {
                                        if (currentStrokePoints.size >= 2) {
                                            drawStrokes.add(
                                                DrawStroke(
                                                    points = currentStrokePoints,
                                                    colorArgb = activeBrushColor.toArgb(),
                                                    strokeWidthNorm = activeBrushSize
                                                )
                                            )
                                        }
                                        currentStrokePoints = emptyList()
                                    }
                                )
                            }
                        } else Modifier
                    )
            ) {
                val allStrokes = if (currentStrokePoints.size >= 2) {
                    drawStrokes + DrawStroke(currentStrokePoints, activeBrushColor.toArgb(), activeBrushSize)
                } else drawStrokes
                allStrokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        val path = Path().apply {
                            moveTo(stroke.points.first().first * size.width, stroke.points.first().second * size.height)
                            stroke.points.drop(1).forEach { (nx, ny) ->
                                lineTo(nx * size.width, ny * size.height)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color(stroke.colorArgb),
                            style = Stroke(
                                width = stroke.strokeWidthNorm * minOf(size.width, size.height),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }

            // Draggable Emoji Stickers
            stickerOverlays.forEachIndexed { idx, sticker ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                ((sticker.normX - 0.08f) * canvasW).roundToInt(),
                                ((sticker.normY - 0.05f) * canvasH).roundToInt()
                            )
                        }
                        .pointerInput(sticker.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val updated = sticker.copy(
                                    normX = (sticker.normX + dragAmount.x / canvasW).coerceIn(0.08f, 0.92f),
                                    normY = (sticker.normY + dragAmount.y / canvasH).coerceIn(0.08f, 0.92f)
                                )
                                stickerOverlays[idx] = updated
                            }
                        }
                        .clickable { stickerOverlays.removeAt(idx) }
                ) {
                    Text(sticker.emoji, fontSize = sticker.sizeSp.sp)
                }
            }

            // Draggable Text Overlays
            textOverlays.forEachIndexed { idx, txt ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                ((txt.normX - 0.25f) * canvasW).roundToInt(),
                                ((txt.normY - 0.05f) * canvasH).roundToInt()
                            )
                        }
                        .pointerInput(txt.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val updated = txt.copy(
                                    normX = (txt.normX + dragAmount.x / canvasW).coerceIn(0.1f, 0.9f),
                                    normY = (txt.normY + dragAmount.y / canvasH).coerceIn(0.1f, 0.9f)
                                )
                                textOverlays[idx] = updated
                            }
                        }
                        .clickable { textOverlays.removeAt(idx) }
                ) {
                    val fg = Color(txt.colorArgb)
                    val bg = if (txt.hasBackgroundPill) {
                        if (txt.colorArgb == android.graphics.Color.BLACK) Color.White.copy(0.85f) else Color.Black.copy(0.68f)
                    } else Color.Transparent
                    Surface(shape = RoundedCornerShape(12.dp), color = bg) {
                        Text(
                            text = KeyboardFontRegistry.apply(txt.text, txt.fontStyleId),
                            color = fg,
                            fontSize = txt.sizeSp.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Active Song Badge
            selectedSong?.let { song ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(0.65f),
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFFFFD600), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(song.title, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Caption Input
        OutlinedTextField(
            value = caption,
            onValueChange = { caption = it },
            placeholder = { Text("Write a caption for your ${target.label.lowercase()}...", color = Color.White.copy(0.6f)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )

        // Active Tool Panel
        Surface(
            color = Color(0xFF161622),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 10.dp)) {
                when (activeTool) {
                    EditorTool.FILTERS -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(MediaFilterCatalog.filters, key = { it.id }) { filter ->
                                val selected = filter.id == selectedFilter.id
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { selectedFilter = filter }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        filter.tintHex?.let { Color(it) } ?: Color(0xFF7C3AED),
                                                        if (filter.isSepia) Color(0xFFB45309) else Color(0xFFEC4899)
                                                    )
                                                )
                                            )
                                            .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else Color.Transparent, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(filter.name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(filter.name, color = if (selected) Color.White else Color.White.copy(0.65f), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    EditorTool.ADJUST -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (target == StudioMediaTarget.REEL) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { sp ->
                                        FilterChip(
                                            selected = reelPreviewSpeed == sp,
                                            onClick = { reelPreviewSpeed = sp },
                                            label = { Text("${sp}x") }
                                        )
                                    }
                                }
                            }
                            AdjustSliderRow("Brightness", adjustments.brightness, -0.4f..0.4f) {
                                adjustments = adjustments.copy(brightness = it)
                            }
                            AdjustSliderRow("Contrast", adjustments.contrast, 0.6f..1.6f) {
                                adjustments = adjustments.copy(contrast = it)
                            }
                            AdjustSliderRow("Saturation", adjustments.saturation, 0f..2f) {
                                adjustments = adjustments.copy(saturation = it)
                            }
                            AdjustSliderRow("Warmth", adjustments.warmth, -0.4f..0.4f) {
                                adjustments = adjustments.copy(warmth = it)
                            }
                            AdjustSliderRow("Vignette", adjustments.vignette, 0f..0.7f) {
                                adjustments = adjustments.copy(vignette = it)
                            }
                        }
                    }

                    EditorTool.TEXT -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Button(onClick = { textDraft = ""; showAddTextDialog = true }) {
                                    Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add Text")
                                }
                                if (textOverlays.isNotEmpty()) {
                                    Text("Tap text on canvas to remove", color = Color.White.copy(0.65f), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(KeyboardFontRegistry.allStyles.take(10), key = { it.id }) { style ->
                                    FilterChip(
                                        selected = selectedFontStyleId == style.id,
                                        onClick = { selectedFontStyleId = style.id },
                                        label = { Text(style.name) }
                                    )
                                }
                            }
                        }
                    }

                    EditorTool.STICKERS -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(MediaFilterCatalog.trendyStickers, key = { it }) { emoji ->
                                Surface(
                                    onClick = {
                                        stickerOverlays.add(
                                            EditorStickerOverlay(
                                                emoji = emoji,
                                                normX = 0.5f,
                                                normY = 0.35f + (stickerOverlays.size % 4) * 0.08f
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(0.12f)
                                ) {
                                    Text(emoji, fontSize = 28.sp, modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }

                    EditorTool.DRAW -> {
                        Column(modifier = Modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LazyRow(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(MediaFilterCatalog.brushColors) { color ->
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(if (color == activeBrushColor) 3.dp else 1.dp, Color.White, CircleShape)
                                                .clickable { activeBrushColor = color }
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { if (drawStrokes.isNotEmpty()) drawStrokes.removeAt(drawStrokes.lastIndex) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", tint = Color.White)
                                }
                                IconButton(
                                    onClick = { drawStrokes.clear() },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Clear", tint = Color(0xFFFF6B81))
                                }
                            }
                        }
                    }

                    EditorTool.MUSIC -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedSong == null,
                                        onClick = {
                                            selectedSong = null
                                            selectedSongClip = null
                                        },
                                        label = { Text("No Music") }
                                    )
                                }
                                items(SongCatalog.allSongs.take(40), key = { it.id }) { song ->
                                    val prefix = if (song.isFullTrack) "FULL • " else ""
                                    FilterChip(
                                        selected = selectedSong?.id == song.id,
                                        onClick = {
                                            selectedSong = song
                                            selectedSongClip = null
                                            showMusicTrimmer = true
                                        },
                                        label = { Text("$prefix${song.title}", maxLines = 1) }
                                    )
                                }
                            }
                            if (selectedSong != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = selectedSongClip?.let { "✂ ${selectedSong!!.title}: ${it.formatRange()}" }
                                            ?: "🎵 ${selectedSong!!.title} (tap Trim for 15s–45s)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFD600),
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = true,
                                        onClick = { showMusicTrimmer = true },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = { Text("Trim 15–45s") }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Bottom Tool Switcher Bar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    EditorTool.entries.forEach { tool ->
                        val selected = tool == activeTool
                        val icon = when (tool) {
                            EditorTool.FILTERS -> Icons.Rounded.AutoAwesome
                            EditorTool.ADJUST -> Icons.Rounded.Tune
                            EditorTool.TEXT -> Icons.Rounded.TextFields
                            EditorTool.STICKERS -> Icons.Rounded.EmojiEmotions
                            EditorTool.DRAW -> Icons.Rounded.Brush
                            EditorTool.MUSIC -> Icons.Rounded.MusicNote
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeTool = tool }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("studio_tool_${tool.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tool.label,
                                tint = if (selected) Color(0xFFFFD600) else Color.White.copy(0.75f),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tool.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color(0xFFFFD600) else Color.White.copy(0.7f),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddTextDialog) {
        AlertDialog(
            onDismissRequest = { showAddTextDialog = false },
            title = { Text("Add Text Sticker") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = textDraft,
                        onValueChange = { textDraft = it },
                        label = { Text("Your text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MediaFilterCatalog.brushColors) { c ->
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (c == textColor) 3.dp else 1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                    .clickable { textColor = c }
                            )
                        }
                    }
                    FilterChip(
                        selected = textBgPill,
                        onClick = { textBgPill = !textBgPill },
                        label = { Text(if (textBgPill) "Background Pill: ON" else "Background Pill: OFF") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (textDraft.isNotBlank()) {
                        textOverlays.add(
                            EditorTextOverlay(
                                text = textDraft.trim(),
                                colorArgb = textColor.toArgb(),
                                hasBackgroundPill = textBgPill,
                                fontStyleId = selectedFontStyleId
                            )
                        )
                    }
                    showAddTextDialog = false
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddTextDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showMusicTrimmer && selectedSong != null) {
        MusicClipTrimmerSheet(
            song = selectedSong!!,
            initialClip = selectedSongClip,
            confirmLabel = "Use Line on ${target.label}",
            onApplyClip = { clip ->
                selectedSongClip = clip
                showMusicTrimmer = false
            },
            onDismiss = { showMusicTrimmer = false }
        )
    }
}

@Composable
private fun AdjustSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = Color.White.copy(0.85f),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(74.dp)
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.weight(1f).height(28.dp)
        )
    }
}
