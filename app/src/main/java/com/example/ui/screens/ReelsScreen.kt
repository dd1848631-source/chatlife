package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ConversationListItem
import com.example.data.model.ReelCommentUiItem
import com.example.data.model.ReelUiItem
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.reels.AutoReelsCatalog
import com.example.data.reels.IndianCategory
import com.example.data.reels.IndianMusicApi
import com.example.data.reels.NetworkMonitor
import com.example.data.reels.ReelSong
import com.example.data.reels.ReelVideoCacheManager
import com.example.data.reels.SongCatalog
import com.example.ui.components.KeyboardFontRegistry
import com.example.ui.components.ReelVideoPlayer
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.ChatVibeFontRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.io.File

private enum class ReelFeedFilter {
    FOR_YOU,
    FOLLOWING,
    SAVED,
    MINE
}

@Composable
fun ReelsScreen(
    reels: List<ReelUiItem>,
    conversations: List<ConversationListItem>,
    savedReelIds: Set<String>,
    savedSongIds: Set<String>,
    profileSongId: String?,
    followedCreators: Set<String>,
    playbackSpeed: Float,
    autoScrollEnabled: Boolean,
    isBusy: Boolean,
    keyboardFontStyleId: String,
    defaultFontId: String,
    onCreateReel: (videoUri: Uri, caption: String, musicLabel: String, fontStyleId: String) -> Unit,
    onDeleteReel: (String) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleSaveReel: (String) -> Unit,
    onToggleSaveSong: (songId: String, songTitle: String) -> Unit,
    onSetProfileSong: (songId: String, songTitle: String) -> Unit,
    onToggleFollowCreator: (String) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onSetAutoScroll: (Boolean) -> Unit,
    onObserveComments: (String) -> Flow<List<ReelCommentUiItem>>,
    onAddComment: (reelId: String, text: String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onShareReelToChat: (conversationId: String, reel: ReelUiItem) -> Unit,
    onLoadMoreReels: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    selectedReelCategory: IndianCategory = IndianMusicApi.reelCategories.first(),
    isLoadingIndianReels: Boolean = false,
    onSelectReelCategory: (IndianCategory) -> Unit = {},
    onOpenMusicExplorer: () -> Unit = {},
    onOpenCamera: (StudioMediaTarget) -> Unit = {},
    onLogReelWatched: (ReelUiItem) -> Unit = {},
    onRefreshReels: () -> Unit = {},
    dataSaverEnabled: Boolean = false
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedFilter by remember { mutableStateOf(ReelFeedFilter.FOR_YOU) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var preselectedSongForCreate by remember { mutableStateOf<ReelSong?>(null) }
    var activeCommentsReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeShareReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeMoreReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeCreatorReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeSong by remember { mutableStateOf<ReelSong?>(null) }
    var pendingDeleteReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var pendingJumpReelId by remember { mutableStateOf<String?>(null) }
    var isMuted by remember { mutableStateOf(false) }
    var cleanViewEnabled by remember { mutableStateOf(false) }
    val hiddenReelIds = remember { mutableStateListOf<String>() }

    val modalOpen = activeCommentsReel != null || activeShareReel != null ||
        activeMoreReel != null || activeCreatorReel != null ||
        activeSong != null || showCreateSheet || pendingDeleteReel != null

    val displayedReels = remember(reels, selectedFilter, savedReelIds, followedCreators, hiddenReelIds.size) {
        val visible = reels.filterNot { it.reel.id in hiddenReelIds }
        when (selectedFilter) {
            ReelFeedFilter.FOR_YOU -> visible
            ReelFeedFilter.FOLLOWING -> visible.filter { it.authorUsername in followedCreators }
            ReelFeedFilter.SAVED -> visible.filter { it.reel.id in savedReelIds }
            ReelFeedFilter.MINE -> visible.filter { it.isMine }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (displayedReels.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF17182B).copy(alpha = 0.94f)
                ) {
                    Column(
                        modifier = Modifier.padding(26.dp).widthIn(max = 320.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = when (selectedFilter) {
                                ReelFeedFilter.SAVED -> Icons.Rounded.Bookmark
                                else -> Icons.Rounded.VideoLibrary
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = when (selectedFilter) {
                                ReelFeedFilter.SAVED -> strings.reelFeedSaved
                                ReelFeedFilter.FOLLOWING -> strings.reelFeedFollowing
                                ReelFeedFilter.MINE -> strings.reelFeedMine
                                ReelFeedFilter.FOR_YOU -> strings.emptyReelsTitle
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (selectedFilter) {
                                ReelFeedFilter.SAVED -> strings.reelEmptySaved
                                ReelFeedFilter.FOLLOWING -> strings.reelEmptyFollowing
                                ReelFeedFilter.MINE -> strings.reelEmptyMine
                                ReelFeedFilter.FOR_YOU -> strings.emptyReelsDesc
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (selectedFilter == ReelFeedFilter.MINE || selectedFilter == ReelFeedFilter.FOR_YOU) {
                                    preselectedSongForCreate = null
                                    showCreateSheet = true
                                } else {
                                    selectedFilter = ReelFeedFilter.FOR_YOU
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                if (selectedFilter == ReelFeedFilter.MINE || selectedFilter == ReelFeedFilter.FOR_YOU) {
                                    strings.postReel
                                } else {
                                    strings.reelFeedForYou
                                }
                            )
                        }
                    }
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { displayedReels.size })

            LaunchedEffect(pendingJumpReelId, displayedReels) {
                val targetId = pendingJumpReelId ?: return@LaunchedEffect
                val index = displayedReels.indexOfFirst { it.reel.id == targetId }
                if (index >= 0) {
                    pagerState.scrollToPage(index)
                }
                pendingJumpReelId = null
            }

            LaunchedEffect(pagerState.currentPage, displayedReels.size, selectedFilter, dataSaverEnabled) {
                displayedReels.getOrNull(pagerState.currentPage)?.let { currentItem ->
                    onLogReelWatched(currentItem)
                }
                // Pre-cache current + next 2–3 reels on disk so videos play even when network turns OFF
                val upcomingUrls = (pagerState.currentPage..(pagerState.currentPage + 3))
                    .mapNotNull { idx -> displayedReels.getOrNull(idx)?.reel?.videoPath }
                if (upcomingUrls.isNotEmpty()) {
                    ReelVideoCacheManager.prefetch(
                        urls = upcomingUrls,
                        maxCount = if (dataSaverEnabled) 2 else 4
                    )
                }
                if (selectedFilter == ReelFeedFilter.FOR_YOU &&
                    displayedReels.isNotEmpty() &&
                    pagerState.currentPage >= displayedReels.size - 3
                ) {
                    onLoadMoreReels()
                }
            }

            VerticalPager(
                state = pagerState,
                key = { idx -> displayedReels.getOrNull(idx)?.reel?.id ?: "reel_idx_$idx" },
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val item = displayedReels.getOrNull(page) ?: return@VerticalPager
                val isCurrentPage = pagerState.currentPage == page
                val linkedSong = remember(item.reel.id, item.reel.musicLabel) {
                    AutoReelsCatalog.findTemplateByReelIdOrUrl(item.reel.id, item.reel.videoPath)
                        ?.let { SongCatalog.byId(it.songId) }
                        ?: SongCatalog.findByMusicLabel(item.reel.musicLabel)
                }
                InstagramReelPage(
                    item = item,
                    linkedSong = linkedSong,
                    isActive = isCurrentPage && !modalOpen,
                    isMuted = isMuted,
                    isSaved = item.reel.id in savedReelIds,
                    isSongSaved = linkedSong.id in savedSongIds,
                    isFollowing = item.authorUsername in followedCreators,
                    playbackSpeed = playbackSpeed,
                    autoScrollEnabled = autoScrollEnabled,
                    cleanViewEnabled = cleanViewEnabled,
                    onToggleMute = { isMuted = !isMuted },
                    onLike = { onToggleLike(item.reel.id) },
                    onToggleSave = { onToggleSaveReel(item.reel.id) },
                    onToggleFollow = { onToggleFollowCreator(item.authorUsername) },
                    onOpenCreator = { activeCreatorReel = item },
                    onOpenSong = { activeSong = linkedSong },
                    onOpenComments = { activeCommentsReel = item },
                    onOpenShare = { activeShareReel = item },
                    onOpenMore = { activeMoreReel = item },
                    onAutoScrollNext = {
                        if (page < displayedReels.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(page + 1) }
                        } else if (selectedFilter == ReelFeedFilter.FOR_YOU) {
                            onLoadMoreReels()
                        }
                    }
                )
            }
        }

        // Clean Instagram-style Top Bar ("Reels ▾" left, Music & Camera right) + Indian Category Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent))
                )
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showFilterMenu = true }
                        .padding(vertical = 8.dp, horizontal = 4.dp)
                        .testTag("reel_filter_dropdown"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (selectedFilter) {
                            ReelFeedFilter.FOR_YOU -> strings.reelsTitle
                            ReelFeedFilter.FOLLOWING -> strings.reelFeedFollowing
                            ReelFeedFilter.SAVED -> strings.reelFeedSaved
                            ReelFeedFilter.MINE -> strings.reelFeedMine
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Filter Reels",
                        tint = Color.White
                    )
                    if (playbackSpeed != 1.0f) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = formatSpeedLabel(playbackSpeed),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    val isSlowNet = remember(isLoadingIndianReels) { NetworkMonitor.isSlowNetwork() }
                    if (isSlowNet) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFD97706).copy(alpha = 0.88f)
                        ) {
                            Text(
                                text = "Slow net",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                DropdownMenu(
                    expanded = showFilterMenu,
                    onDismissRequest = { showFilterMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(strings.reelFeedForYou) },
                        onClick = { selectedFilter = ReelFeedFilter.FOR_YOU; showFilterMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.reelFeedFollowing) },
                        onClick = { selectedFilter = ReelFeedFilter.FOLLOWING; showFilterMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text("${strings.reelFeedSaved} (${savedReelIds.size})") },
                        onClick = { selectedFilter = ReelFeedFilter.SAVED; showFilterMenu = false }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.reelFeedMine) },
                        onClick = { selectedFilter = ReelFeedFilter.MINE; showFilterMenu = false }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (cleanViewEnabled) {
                    IconButton(
                        onClick = { cleanViewEnabled = false },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = strings.reelShowUi, tint = Color.White)
                    }
                }
                IconButton(
                    onClick = onRefreshReels,
                    modifier = Modifier.size(48.dp).testTag("reels_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "New Reels",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
                IconButton(
                    onClick = onOpenMusicExplorer,
                    modifier = Modifier.size(48.dp).testTag("reels_indian_music_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = "Indian Songs",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
                IconButton(
                    onClick = { onOpenCamera(StudioMediaTarget.REEL) },
                    modifier = Modifier.size(48.dp).testTag("post_reel_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = strings.postReel,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Indian Reels Category Chips (like YouTube / Instagram / Facebook Reels)
        if (!cleanViewEnabled && selectedFilter == ReelFeedFilter.FOR_YOU) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp)
            ) {
                items(IndianMusicApi.reelCategories, key = { it.id }) { cat ->
                    val selected = cat.id == selectedReelCategory.id
                    Surface(
                        onClick = { onSelectReelCategory(cat) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) Color.White else Color.Black.copy(alpha = 0.48f),
                        modifier = Modifier.testTag("reel_cat_${cat.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.Black else Color.White
                            )
                            if (selected && isLoadingIndianReels) {
                                Spacer(Modifier.width(6.dp))
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.6.dp,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }

    if (showCreateSheet) {
        CreateReelSheet(
            isBusy = isBusy,
            defaultFontId = defaultFontId,
            preselectedSong = preselectedSongForCreate,
            onDismiss = {
                showCreateSheet = false
                preselectedSongForCreate = null
            },
            onSubmit = { videoUri, caption, musicLabel, fontStyleId ->
                onCreateReel(videoUri, caption, musicLabel, fontStyleId)
                showCreateSheet = false
                preselectedSongForCreate = null
            }
        )
    }

    activeCreatorReel?.let { reelItem ->
        val creatorReels = remember(reels, reelItem.authorUsername) {
            reels.filter { it.authorUsername == reelItem.authorUsername }
        }
        CreatorProfileSheet(
            creatorName = reelItem.authorName,
            creatorUsername = reelItem.authorUsername,
            creatorPhotoUri = reelItem.authorPhotoUri,
            creatorReels = creatorReels,
            isMine = reelItem.isMine,
            isFollowing = reelItem.authorUsername in followedCreators,
            onDismiss = { activeCreatorReel = null },
            onToggleFollow = { onToggleFollowCreator(reelItem.authorUsername) },
            onOpenSong = { song ->
                activeCreatorReel = null
                activeSong = song
            },
            onSelectReel = { selected ->
                activeCreatorReel = null
                selectedFilter = ReelFeedFilter.FOR_YOU
                pendingJumpReelId = selected.reel.id
            }
        )
    }

    activeSong?.let { song ->
        val matchingReels = remember(reels, song.id, song.title) {
            reels.filter { item ->
                val tpl = AutoReelsCatalog.findTemplateByReelIdOrUrl(item.reel.id, item.reel.videoPath)
                tpl?.songId == song.id || item.reel.musicLabel.contains(song.title, ignoreCase = true)
            }
        }
        SongDetailSheet(
            song = song,
            isSaved = song.id in savedSongIds,
            isProfileSong = profileSongId == song.id,
            reelsUsingSong = matchingReels,
            onDismiss = { activeSong = null },
            onToggleSaveSong = { onToggleSaveSong(song.id, song.title) },
            onSetProfileSong = { onSetProfileSong(song.id, song.title) },
            onUseAudio = {
                activeSong = null
                preselectedSongForCreate = song
                showCreateSheet = true
            },
            onSelectReel = { selected ->
                activeSong = null
                selectedFilter = ReelFeedFilter.FOR_YOU
                pendingJumpReelId = selected.reel.id
            }
        )
    }

    activeCommentsReel?.let { reelItem ->
        val comments by remember(reelItem.reel.id) {
            onObserveComments(reelItem.reel.id)
        }.collectAsStateWithLifecycle(initialValue = emptyList())

        ReelCommentsSheet(
            comments = comments,
            keyboardFontStyleId = keyboardFontStyleId,
            onDismiss = { activeCommentsReel = null },
            onAddComment = { text ->
                onAddComment(reelItem.reel.id, KeyboardFontRegistry.apply(text, keyboardFontStyleId))
            },
            onDeleteComment = onDeleteComment
        )
    }

    activeShareReel?.let { reelItem ->
        ReelShareSheet(
            isSaved = reelItem.reel.id in savedReelIds,
            conversations = conversations,
            onDismiss = { activeShareReel = null },
            onSendToChat = { convId ->
                onShareReelToChat(convId, reelItem)
                activeShareReel = null
            },
            onToggleSave = { onToggleSaveReel(reelItem.reel.id) },
            onDownload = {
                downloadReel(context, reelItem, strings.reelDownloading, strings.reelDownloadedLocal, onShowMessage)
            },
            onCopyLink = {
                copyReelLink(context, reelItem, strings.reelLinkCopied, onShowMessage)
            },
            onShareExternal = { shareReelExternal(context, reelItem) }
        )
    }

    activeMoreReel?.let { reelItem ->
        val song = remember(reelItem.reel.id, reelItem.reel.musicLabel) {
            AutoReelsCatalog.findTemplateByReelIdOrUrl(reelItem.reel.id, reelItem.reel.videoPath)
                ?.let { SongCatalog.byId(it.songId) }
                ?: SongCatalog.findByMusicLabel(reelItem.reel.musicLabel)
        }
        ReelMoreOptionsSheet(
            item = reelItem,
            isSaved = reelItem.reel.id in savedReelIds,
            playbackSpeed = playbackSpeed,
            autoScrollEnabled = autoScrollEnabled,
            cleanViewEnabled = cleanViewEnabled,
            onDismiss = { activeMoreReel = null },
            onToggleSave = { onToggleSaveReel(reelItem.reel.id) },
            onDownload = {
                downloadReel(context, reelItem, strings.reelDownloading, strings.reelDownloadedLocal, onShowMessage)
            },
            onCopyLink = {
                copyReelLink(context, reelItem, strings.reelLinkCopied, onShowMessage)
            },
            onShareExternal = { shareReelExternal(context, reelItem) },
            onSpeedChange = onSetPlaybackSpeed,
            onToggleAutoScroll = onSetAutoScroll,
            onToggleCleanView = { cleanViewEnabled = it },
            onNotInterested = {
                hiddenReelIds.add(reelItem.reel.id)
                onShowMessage(strings.reelHiddenToast)
            },
            onDelete = { pendingDeleteReel = reelItem },
            isSongSaved = song.id in savedSongIds,
            onToggleSaveSong = { onToggleSaveSong(song.id, song.title) },
            onOpenSong = { activeSong = song }
        )
    }

    pendingDeleteReel?.let { reelItem ->
        AlertDialog(
            onDismissRequest = { pendingDeleteReel = null },
            title = { Text(strings.deleteReel) },
            text = { Text(strings.deleteReelConfirm) },
            confirmButton = {
                Button(onClick = {
                    onDeleteReel(reelItem.reel.id)
                    pendingDeleteReel = null
                }) { Text(strings.deleteMessage) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteReel = null }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun InstagramReelPage(
    item: ReelUiItem,
    linkedSong: ReelSong,
    isActive: Boolean,
    isMuted: Boolean,
    isSaved: Boolean,
    isSongSaved: Boolean,
    isFollowing: Boolean,
    playbackSpeed: Float,
    autoScrollEnabled: Boolean,
    cleanViewEnabled: Boolean,
    onToggleMute: () -> Unit,
    onLike: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenCreator: () -> Unit,
    onOpenSong: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenMore: () -> Unit,
    onAutoScrollNext: () -> Unit
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    val captionFont = remember(item.reel.fontStyleId) {
        ChatVibeFontRegistry.byId(item.reel.fontStyleId).fontFamily
    }

    var isPausedByUser by remember { mutableStateOf(false) }
    var isHoldPaused by remember { mutableStateOf(false) }
    var isBuffering by remember(item.reel.id) { mutableStateOf(true) }
    var hasPlaybackError by remember(item.reel.id) { mutableStateOf(false) }
    var retryToken by remember(item.reel.id) { mutableIntStateOf(0) }
    var hasRenderedOnce by remember(item.reel.id, retryToken) { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var showMuteIndicator by remember { mutableStateOf(false) }
    var captionExpanded by remember { mutableStateOf(false) }
    var progress by remember(item.reel.id) { mutableFloatStateOf(0f) }
    val cacheVersion by ReelVideoCacheManager.cacheVersion.collectAsStateWithLifecycle()
    var isOfflineReady by remember(item.reel.id, item.reel.videoPath, cacheVersion) {
        mutableStateOf(ReelVideoCacheManager.isCached(item.reel.videoPath))
    }

    val isRemote = remember(item.reel.videoPath) { AutoReelsCatalog.isRemoteVideo(item.reel.videoPath) }
    val videoFile = remember(item.reel.videoPath, isRemote) {
        if (isRemote) null else File(item.reel.videoPath)
    }
    val videoUri = remember(item.reel.videoPath, isRemote) {
        if (isRemote) Uri.parse(item.reel.videoPath) else Uri.fromFile(File(item.reel.videoPath))
    }
    val canPlay = isRemote || (videoFile?.exists() == true)
    val shouldPlay = isActive && !isPausedByUser && !isHoldPaused && !hasPlaybackError

    val discRotation = remember { Animatable(0f) }
    LaunchedEffect(shouldPlay, isBuffering) {
        if (shouldPlay && !isBuffering) {
            while (true) {
                discRotation.animateTo(
                    targetValue = discRotation.value + 360f,
                    animationSpec = tween(durationMillis = 4800, easing = LinearEasing)
                )
            }
        }
    }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(750L)
            showHeartBurst = false
        }
    }

    LaunchedEffect(showMuteIndicator) {
        if (showMuteIndicator) {
            delay(850L)
            showMuteIndicator = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0E1022), Color.Black, Color(0xFF140D22))))
            .pointerInput(item.reel.id, hasPlaybackError, item.isLikedByMe) {
                detectTapGestures(
                    onPress = {
                        val holdJob = scope.launch {
                            delay(320L)
                            isHoldPaused = true
                        }
                        tryAwaitRelease()
                        holdJob.cancel()
                        isHoldPaused = false
                    },
                    onTap = {
                        if (hasPlaybackError) {
                            hasPlaybackError = false
                            isBuffering = true
                            retryToken += 1
                        } else {
                            onToggleMute()
                            showMuteIndicator = true
                        }
                    },
                    onDoubleTap = {
                        if (!item.isLikedByMe) onLike()
                        showHeartBurst = true
                    }
                )
            }
    ) {
        if (canPlay && !hasPlaybackError) {
            ReelVideoPlayer(
                videoUri = videoUri,
                isRemote = isRemote,
                isActive = isActive,
                shouldPlay = shouldPlay,
                isMuted = isMuted,
                playbackSpeed = playbackSpeed,
                looping = !autoScrollEnabled,
                retryToken = retryToken,
                onBufferingChange = { buffering ->
                    isBuffering = buffering
                    if (!buffering && !hasPlaybackError) hasRenderedOnce = true
                },
                onError = {
                    isBuffering = false
                    hasPlaybackError = true
                },
                onCompleted = { if (autoScrollEnabled) onAutoScrollNext() },
                onProgress = { progress = it },
                onCachedStateChange = { isOfflineReady = it },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Artwork poster overlay while preparing or errored so slow networks never flash black
        if ((!hasRenderedOnce || hasPlaybackError || !canPlay) && !linkedSong.artworkUrl.isNullOrBlank()) {
            AsyncImage(
                model = linkedSong.artworkUrl,
                contentDescription = linkedSong.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        }

        // Bottom readability scrim
        if (!cleanViewEnabled && !isHoldPaused) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))))
            )
        }

        // Buffering / Retry UI
        if (isBuffering && canPlay && !hasPlaybackError) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Black.copy(alpha = 0.56f),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.reelBuffering,
                        color = Color.White.copy(alpha = 0.92f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        } else if (hasPlaybackError || !canPlay) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.68f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable {
                        hasPlaybackError = false
                        hasRenderedOnce = false
                        isBuffering = true
                        retryToken += 1
                    }
                    .testTag("reel_retry_button_${item.reel.id}")
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.reelTapRetry,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Slow network • Tap Retry",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Double-tap Heart Burst Animation
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn(tween(180)) + fadeIn(tween(140)),
            exit = scaleOut(tween(240)) + fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = Color(0xFFFF2F68),
                modifier = Modifier.size(110.dp)
            )
        }

        // Transient Mute/Unmute Speaker Pill
        AnimatedVisibility(
            visible = showMuteIndicator && !showHeartBurst,
            enter = fadeIn(tween(120)) + scaleIn(tween(120)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier.size(66.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.56f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = if (isMuted) "Muted" else "Sound on",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // Main Instagram-style overlays (hidden during clean view or long-press hold)
        if (!cleanViewEnabled && !isHoldPaused) {
            // Right vertical action rail
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 8.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InstaReelIconAction(
                    icon = if (item.isLikedByMe) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    tint = if (item.isLikedByMe) Color(0xFFFF2F68) else Color.White,
                    label = formatCompactCount(item.likeCount),
                    contentDescription = "Like",
                    onClick = onLike,
                    tag = "reel_like_${item.reel.id}"
                )
                InstaReelIconAction(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    tint = Color.White,
                    label = formatCompactCount(item.commentCount),
                    contentDescription = strings.comments,
                    onClick = onOpenComments,
                    tag = "reel_comment_${item.reel.id}"
                )
                InstaReelIconAction(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    tint = Color.White,
                    label = null,
                    contentDescription = strings.shareReel,
                    onClick = onOpenShare,
                    tag = "reel_share_${item.reel.id}"
                )
                InstaReelIconAction(
                    icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    tint = if (isSaved) Color(0xFFFFD54F) else Color.White,
                    label = null,
                    contentDescription = strings.reelSave,
                    onClick = onToggleSave,
                    tag = "reel_save_${item.reel.id}"
                )
                InstaReelIconAction(
                    icon = if (isPausedByUser) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    tint = Color.White,
                    label = null,
                    contentDescription = if (isPausedByUser) "Play" else strings.reelPaused,
                    onClick = { isPausedByUser = !isPausedByUser },
                    tag = "reel_playpause_${item.reel.id}"
                )
                InstaReelIconAction(
                    icon = Icons.Rounded.MoreVert,
                    tint = Color.White,
                    label = null,
                    contentDescription = strings.reelMoreOptions,
                    onClick = onOpenMore,
                    tag = "reel_more_${item.reel.id}"
                )
                // Tappable spinning audio disc → opens Song Detail Sheet (listen & save)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onOpenSong)
                        .testTag("reel_audio_disc_${item.reel.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .rotate(discRotation.value)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(linkedSong.startColorHex), Color(linkedSong.endColorHex))
                                )
                            )
                            .border(
                                2.dp,
                                if (isSongSaved) Color(0xFFFFD54F) else Color.White,
                                RoundedCornerShape(9.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = "Open Song", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Bottom-left creator info (tappable to view Profile), Follow button, caption & tappable audio pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, end = 78.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenCreator)
                            .padding(end = 4.dp)
                            .testTag("reel_creator_profile_${item.authorUsername}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserAvatar(name = item.authorName, photoUri = item.authorPhotoUri, size = 38.dp)
                        Text(
                            text = item.authorUsername,
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!item.isMine) {
                        Surface(
                            onClick = onToggleFollow,
                            shape = RoundedCornerShape(10.dp),
                            color = if (isFollowing) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                            modifier = Modifier
                                .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                                .testTag("reel_follow_${item.authorUsername}")
                        ) {
                            Text(
                                text = if (isFollowing) strings.reelFollowing else strings.reelFollow,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (isOfflineReady) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF10B981).copy(alpha = 0.28f),
                            modifier = Modifier.border(0.8.dp, Color(0xFF34D399).copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = "Offline Ready",
                                color = Color(0xFFD1FAE5),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                if (item.reel.caption.isNotBlank()) {
                    Column(modifier = Modifier.clickable { captionExpanded = !captionExpanded }) {
                        Text(
                            text = item.reel.caption,
                            fontFamily = captionFont,
                            color = Color.White,
                            fontSize = 14.sp,
                            maxLines = if (captionExpanded) 8 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.reel.caption.length > 52) {
                            Text(
                                text = if (captionExpanded) strings.reelLessCaption else strings.reelMoreCaption,
                                color = Color.White.copy(alpha = 0.68f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }

                // Tappable Song Pill → opens Song Detail Sheet (play MP3, save song, use audio, set profile song)
                Surface(
                    onClick = onOpenSong,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.testTag("reel_song_pill_${item.reel.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.MusicNote,
                            contentDescription = "Song",
                            tint = if (isSongSaved) Color(0xFFFFD54F) else Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = item.reel.musicLabel.ifBlank { linkedSong.label },
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Thin Instagram-style live video progress bar at the very bottom edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(Color.White)
            )
        }
    }
}

@Composable
private fun InstaReelIconAction(
    icon: ImageVector,
    tint: Color,
    label: String?,
    contentDescription: String,
    onClick: () -> Unit,
    tag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp).testTag(tag)
        ) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(28.dp))
        }
        if (label != null) {
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
