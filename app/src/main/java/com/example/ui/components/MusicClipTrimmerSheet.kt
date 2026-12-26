package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.data.reels.SongClipSelection
import kotlin.math.abs
import kotlin.math.sin

/**
 * Instagram-style Full-Song Clip Trimmer.
 * Lets users pick 15s, 20s, 30s, or 45s from ANY position (start, verse, chorus, middle, end)
 * of a full track with a draggable waveform scrubber and live looping preview.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicClipTrimmerSheet(
    song: ReelSong,
    initialClip: SongClipSelection? = null,
    confirmLabel: String = "Use This Line",
    onApplyClip: (SongClipSelection) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val playerState = rememberSongPlayerState()

    val fallbackDurationMs = remember(song.id, song.durationLabel) {
        song.approxDurationMs.coerceAtLeast(30_000)
    }
    val totalDurationMs = if (playerState.activeSongId == song.id && playerState.durationMs > 5_000) {
        playerState.durationMs
    } else {
        fallbackDurationMs
    }

    var selectedDurationSec by remember(song.id) {
        val init = initialClip?.safeDurationSec ?: 30
        mutableIntStateOf(
            when {
                totalDurationMs < 20_000 -> 15
                init in SongCatalog.allowedClipDurationsSec -> init
                else -> 30
            }
        )
    }
    val effectiveDurationMs = (selectedDurationSec * 1000).coerceAtMost(totalDurationMs)
    val maxStartMs = (totalDurationMs - effectiveDurationMs).coerceAtLeast(0)

    var startMs by remember(song.id) {
        mutableIntStateOf((initialClip?.safeStartMs ?: 0).coerceIn(0, maxStartMs))
    }

    // Re-clamp startMs when real track duration resolves or duration chip changes
    LaunchedEffect(totalDurationMs, selectedDurationSec) {
        val maxAllowed = (totalDurationMs - (selectedDurationSec * 1000).coerceAtMost(totalDurationMs)).coerceAtLeast(0)
        if (startMs > maxAllowed) {
            startMs = maxAllowed
        }
        if (playerState.activeSongId == song.id) {
            playerState.setClipWindow(startMs, selectedDurationSec, loopClip = true, seekNow = false)
        }
    }

    // Auto-start preview of the chosen window when opened
    LaunchedEffect(song.id) {
        playerState.playClip(song, startMs, selectedDurationSec, loopClip = true)
    }

    val waveformBars = remember(song.id) {
        val seed = abs(song.id.hashCode()).coerceAtLeast(1)
        List(60) { i ->
            val wave1 = abs(sin((i * 0.37 + seed % 13).toDouble())).toFloat()
            val wave2 = abs(sin((i * 0.91 + seed % 7).toDouble())).toFloat()
            val env = if (i < 4 || i > 55) 0.45f else 1f
            ((0.24f + 0.52f * wave1 + 0.24f * wave2) * env).coerceIn(0.18f, 1.0f)
        }
    }

    val quickJumpSections = remember(totalDurationMs, maxStartMs) {
        if (maxStartMs < 8_000) emptyList()
        else listOf(
            "Start" to 0,
            "Verse" to (maxStartMs * 0.25f).toInt(),
            "Chorus" to (maxStartMs * 0.50f).toInt(),
            "Drop" to (maxStartMs * 0.72f).toInt(),
            "End" to maxStartMs
        )
    }

    val isPlayingThis = playerState.activeSongId == song.id && playerState.isPlaying
    val isBufferingThis = playerState.activeSongId == song.id && playerState.isBuffering
    val windowEndMs = (startMs + effectiveDurationMs).coerceAtMost(totalDurationMs)

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = Color(song.endColorHex)
    val inactiveBarColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)

    ModalBottomSheet(
        onDismissRequest = {
            playerState.stop()
            onDismiss()
        },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(Color(song.startColorHex), Color(song.endColorHex)))),
                    contentAlignment = Alignment.Center
                ) {
                    if (!song.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = song.artworkUrl,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Rounded.ContentCut,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Select Song Part",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${song.title} • ${song.artist}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = {
                        playerState.stop()
                        onDismiss()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close trimmer")
                }
            }

            // Duration Selector Chips: 15s / 20s / 30s / 45s
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Clip Length",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (song.isFullTrack) Color(0xFF10B981).copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = if (song.isFullTrack) "FULL • ${formatSongTime(totalDurationMs)}" else "30s Preview Clip",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (song.isFullTrack) Color(0xFF059669) else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SongCatalog.allowedClipDurationsSec.forEach { sec ->
                        val enabled = totalDurationMs >= sec * 1000 - 1500 || sec == 15
                        FilterChip(
                            selected = selectedDurationSec == sec,
                            enabled = enabled,
                            onClick = {
                                selectedDurationSec = sec
                                val newMax = (totalDurationMs - sec * 1000).coerceAtLeast(0)
                                val clamped = startMs.coerceIn(0, newMax)
                                startMs = clamped
                                playerState.playClip(song, clamped, sec, loopClip = true)
                            },
                            label = {
                                Text(
                                    text = "${sec}s",
                                    fontWeight = if (selectedDurationSec == sec) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("trim_dur_$sec")
                        )
                    }
                }
            }

            // Interactive Waveform Scrubber Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Range Readout
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatSongTime(startMs),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Selected: ${formatSongTime(startMs)} – ${formatSongTime(windowEndMs)} (${selectedDurationSec}s)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = formatSongTime(windowEndMs),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Drag / Tap Waveform Canvas
                    val dragHint = if (maxStartMs > 0) "Drag wave to pick any line from middle or end" else "Preview fits full clip"
                    var localWidthPx by remember { mutableStateOf(1f) }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.14f))
                            .pointerInput(totalDurationMs, effectiveDurationMs, maxStartMs) {
                                detectTapGestures { offset ->
                                    if (size.width <= 0 || maxStartMs <= 0) return@detectTapGestures
                                    val tapFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    val windowCenterOffset = effectiveDurationMs / 2
                                    val desiredStart = (tapFraction * totalDurationMs).toInt() - windowCenterOffset
                                    val newStart = desiredStart.coerceIn(0, maxStartMs)
                                    startMs = newStart
                                    playerState.playClip(song, newStart, selectedDurationSec, loopClip = true)
                                }
                            }
                            .pointerInput(totalDurationMs, effectiveDurationMs, maxStartMs) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        playerState.playClip(song, startMs, selectedDurationSec, loopClip = true)
                                    }
                                ) { change, dragAmount ->
                                    if (size.width <= 0 || maxStartMs <= 0) return@detectHorizontalDragGestures
                                    change.consume()
                                    val deltaMs = ((dragAmount / size.width.toFloat()) * totalDurationMs).toInt()
                                    val newStart = (startMs + deltaMs).coerceIn(0, maxStartMs)
                                    startMs = newStart
                                    playerState.setClipWindow(newStart, selectedDurationSec, loopClip = true, seekNow = false)
                                }
                            }
                            .testTag("music_clip_waveform")
                    ) {
                        localWidthPx = size.width.coerceAtLeast(1f)
                        val w = size.width
                        val h = size.height
                        val totalF = totalDurationMs.toFloat().coerceAtLeast(1f)

                        val selStartX = (startMs / totalF) * w
                        val selEndX = (windowEndMs / totalF) * w
                        val selWidth = (selEndX - selStartX).coerceAtLeast(10f)

                        // Highlighted selected window background
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(primaryColor.copy(alpha = 0.24f), accentColor.copy(alpha = 0.24f))
                            ),
                            topLeft = Offset(selStartX, 2f),
                            size = Size(selWidth, h - 4f),
                            cornerRadius = CornerRadius(12f, 12f)
                        )

                        // Amplitude bars
                        val count = waveformBars.size
                        val step = w / count
                        val barW = (step * 0.56f).coerceAtLeast(3f)
                        waveformBars.forEachIndexed { idx, amp ->
                            val x = idx * step + (step - barW) / 2f
                            val barH = (h * 0.72f) * amp
                            val y = (h - barH) / 2f
                            val inSelection = x + barW >= selStartX && x <= selEndX
                            drawRoundRect(
                                brush = if (inSelection) {
                                    Brush.verticalGradient(listOf(primaryColor, accentColor))
                                } else {
                                    Brush.verticalGradient(listOf(inactiveBarColor, inactiveBarColor))
                                },
                                topLeft = Offset(x, y),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                            )
                        }

                        // Window side handles
                        val handleW = 7f
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(selStartX, 4f),
                            size = Size(handleW, h - 8f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset((selEndX - handleW).coerceAtLeast(selStartX), 4f),
                            size = Size(handleW, h - 8f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )

                        // Live playhead cursor
                        if (playerState.activeSongId == song.id && playerState.currentMs > 0) {
                            val playX = (playerState.currentMs / totalF).coerceIn(0f, 1f) * w
                            drawLine(
                                color = Color.White,
                                start = Offset(playX, 0f),
                                end = Offset(playX, h),
                                strokeWidth = 3.5f
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dragHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Total ${formatSongTime(totalDurationMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Jump Chips (Start / Verse / Chorus / Drop / End)
            if (quickJumpSections.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickJumpSections, key = { it.first }) { (label, targetMs) ->
                        val near = abs(startMs - targetMs) < 3_000
                        FilterChip(
                            selected = near,
                            onClick = {
                                startMs = targetMs.coerceIn(0, maxStartMs)
                                playerState.playClip(song, startMs, selectedDurationSec, loopClip = true)
                            },
                            label = { Text("$label • ${formatSongTime(targetMs)}") },
                            modifier = Modifier.height(44.dp)
                        )
                    }
                }
            }

            playerState.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Bottom Actions: Play/Pause Preview + Confirm Clip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (playerState.activeSongId == song.id) {
                            playerState.playOrToggle(song, startMs, selectedDurationSec)
                        } else {
                            playerState.playClip(song, startMs, selectedDurationSec, loopClip = true)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(50.dp).testTag("trim_preview_play_button")
                ) {
                    when {
                        isBufferingThis -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        isPlayingThis -> Icon(Icons.Rounded.Pause, contentDescription = "Pause")
                        else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "Play")
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlayingThis) "Pause" else "Preview")
                }

                Button(
                    onClick = {
                        playerState.stop()
                        onApplyClip(
                            SongClipSelection(
                                songId = song.id,
                                startMs = startMs,
                                durationSec = selectedDurationSec
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("trim_apply_clip_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(confirmLabel, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
