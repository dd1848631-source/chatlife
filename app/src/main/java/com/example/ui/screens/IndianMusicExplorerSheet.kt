package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.reels.IndianCategory
import com.example.data.reels.IndianMusicApi
import com.example.data.reels.MusicSourceFilter
import com.example.data.reels.ReelSong
import com.example.data.reels.SongClipSelection
import com.example.ui.components.MusicClipTrimmerSheet
import com.example.ui.components.formatSongTime
import com.example.ui.components.rememberSongPlayerState

/**
 * YouTube Music / Instagram Audio style free & unlimited Indian Songs Explorer.
 * Streams real Bollywood, Punjabi, Romantic, South, Bhojpuri, 90s, Lo-Fi, Party & Bhakti
 * tracks live from Audius (full-length free tracks) and Apple iTunes India (official clips).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndianMusicExplorerSheet(
    songs: List<ReelSong>,
    isLoading: Boolean,
    selectedCategory: IndianCategory,
    selectedSource: MusicSourceFilter,
    searchQuery: String,
    savedSongIds: Set<String>,
    profileSongId: String?,
    songClips: Map<String, SongClipSelection> = emptyMap(),
    onSaveSongClip: (SongClipSelection, String) -> Unit = { _, _ -> },
    onSelectCategory: (IndianCategory) -> Unit,
    onSelectSource: (MusicSourceFilter) -> Unit,
    onSearch: (String) -> Unit,
    onToggleSaveSong: (ReelSong) -> Unit,
    onSetProfileSong: (ReelSong) -> Unit,
    onUseOnReel: ((ReelSong) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val playerState = rememberSongPlayerState()
    val keyboard = LocalSoftwareKeyboardController.current
    var queryDraft by remember(searchQuery) { mutableStateOf(searchQuery) }
    var trimTargetSong by remember { mutableStateOf<ReelSong?>(null) }

    val activeSong = remember(playerState.activeSongId, songs) {
        songs.firstOrNull { it.id == playerState.activeSongId }
    }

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
                .fillMaxHeight(0.9f)
                .padding(horizontal = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Indian Songs • Free & Unlimited",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bollywood • Punjabi • South • Bhojpuri • Bhakti • Full Tracks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {
                    playerState.stop()
                    onDismiss()
                }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            Spacer(Modifier.height(10.dp))

            // Search bar
            OutlinedTextField(
                value = queryDraft,
                onValueChange = { queryDraft = it },
                placeholder = { Text("Search Arijit, Diljit, Khesari, Bhajan...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (queryDraft.isNotEmpty()) {
                        IconButton(onClick = {
                            queryDraft = ""
                            onSearch("")
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboard?.hide()
                    onSearch(queryDraft.trim())
                }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("indian_music_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Source Filter Row (All Free / Full Tracks / Official Clips)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MusicSourceFilter.entries, key = { it.name }) { source ->
                    FilterChip(
                        selected = source == selectedSource,
                        onClick = { onSelectSource(source) },
                        label = { Text(source.label) }
                    )
                }
            }

            // Indian Genre / Language Category Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(IndianMusicApi.songCategories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = searchQuery.isBlank() && cat.id == selectedCategory.id,
                        onClick = {
                            queryDraft = ""
                            onSelectCategory(cat)
                        },
                        label = { Text(cat.label) }
                    )
                }
            }

            // Songs List
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (isLoading && songs.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            "Loading Indian songs...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(songs, key = { it.id }) { song ->
                            val isActive = playerState.activeSongId == song.id
                            val isPlaying = isActive && playerState.isPlaying
                            val isBuffering = isActive && playerState.isBuffering
                            val isSaved = song.id in savedSongIds
                            val isAnthem = song.id == profileSongId
                            val savedClip = songClips[song.id]

                            IndianSongRowCard(
                                song = song,
                                isPlaying = isPlaying,
                                isBuffering = isBuffering,
                                isActive = isActive,
                                isSaved = isSaved,
                                isProfileSong = isAnthem,
                                clipSelection = savedClip,
                                onPlayToggle = {
                                    if (savedClip != null) {
                                        playerState.playClip(song, savedClip.safeStartMs, savedClip.safeDurationSec, loopClip = true)
                                    } else {
                                        playerState.playOrToggle(song)
                                    }
                                },
                                onOpenTrimmer = {
                                    playerState.stop()
                                    trimTargetSong = song
                                },
                                onToggleSave = { onToggleSaveSong(song) },
                                onSetProfileSong = { onSetProfileSong(song) },
                                onUseOnReel = onUseOnReel?.let { cb -> { playerState.stop(); cb(song) } }
                            )
                        }
                    }
                }
            }

            // Sticky Mini-Player
            if (activeSong != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp, top = 6.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SongArtworkThumbnail(song = activeSong, sizeDp = 44)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeSong.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${activeSong.artist} • ${formatSongTime(playerState.currentMs)} / ${
                                        if (playerState.durationMs > 0) formatSongTime(playerState.durationMs) else activeSong.durationLabel
                                    }",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(
                                onClick = {
                                    playerState.stop()
                                    trimTargetSong = activeSong
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ContentCut,
                                    contentDescription = "Cut 15-45s clip",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(
                                onClick = { playerState.playOrToggle(activeSong) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                when {
                                    playerState.isBuffering -> CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.dp
                                    )
                                    playerState.isPlaying -> Icon(
                                        Icons.Rounded.Pause,
                                        contentDescription = "Pause",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    else -> Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Play",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            IconButton(
                                onClick = { playerState.stop() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Stop",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { playerState.progress },
                            modifier = Modifier.fillMaxWidth().height(3.dp)
                        )
                    }
                }
            }
        }
    }

    trimTargetSong?.let { target ->
        MusicClipTrimmerSheet(
            song = target,
            initialClip = songClips[target.id],
            confirmLabel = "Save Selected Line",
            onApplyClip = { clip ->
                onSaveSongClip(clip, target.title)
                trimTargetSong = null
            },
            onDismiss = { trimTargetSong = null }
        )
    }
}

@Composable
private fun IndianSongRowCard(
    song: ReelSong,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isActive: Boolean,
    isSaved: Boolean,
    isProfileSong: Boolean,
    clipSelection: SongClipSelection? = null,
    onPlayToggle: () -> Unit,
    onOpenTrimmer: () -> Unit,
    onToggleSave: () -> Unit,
    onSetProfileSong: () -> Unit,
    onUseOnReel: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayToggle)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(contentAlignment = Alignment.Center) {
                    SongArtworkThumbnail(song = song, sizeDp = 52)
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = if (isActive) 0.45f else 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isBuffering -> CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            isPlaying -> Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = Color.White)
                            else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${song.artist} • ${song.durationLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (song.isFullTrack) {
                                Color(0xFF10B981).copy(alpha = 0.2f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            }
                        ) {
                            Text(
                                text = if (song.isFullTrack) "FULL FREE" else "CLIP • IN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (song.isFullTrack) Color(0xFF059669) else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = clipSelection?.let { "✂ ${it.formatRange()}" } ?: song.mood,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (clipSelection != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (clipSelection != null) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(onClick = onOpenTrimmer, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCut,
                        contentDescription = "Cut 15-45s line",
                        tint = if (clipSelection != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSetProfileSong, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Set as Profile Song",
                        tint = if (isProfileSong) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleSave, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Unsave song" else "Save song",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (onUseOnReel != null && isActive) {
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Surface(
                        onClick = onUseOnReel,
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "Use in Reel",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SongArtworkThumbnail(song: ReelSong, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(song.startColorHex), Color(song.endColorHex))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!song.artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = song.artworkUrl,
                contentDescription = song.title,
                modifier = Modifier.size(sizeDp.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size((sizeDp / 2).dp)
            )
        }
    }
}
