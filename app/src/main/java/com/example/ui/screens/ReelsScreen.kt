package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ConversationListItem
import com.example.data.model.ReelCommentUiItem
import com.example.data.model.ReelUiItem
import com.example.data.reels.AutoReelsCatalog
import com.example.ui.components.KeyboardFontRegistry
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
    onToggleFollowCreator: (String) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onSetAutoScroll: (Boolean) -> Unit,
    onObserveComments: (String) -> Flow<List<ReelCommentUiItem>>,
    onAddComment: (reelId: String, text: String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onShareReelToChat: (conversationId: String, reel: ReelUiItem) -> Unit,
    onLoadMoreReels: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedFilter by remember { mutableStateOf(ReelFeedFilter.FOR_YOU) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var activeCommentsReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeShareReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeMoreReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var pendingDeleteReel by remember { mutableStateOf<ReelUiItem?>(null) }
    var isMuted by remember { mutableStateOf(false) }
    var cleanViewEnabled by remember { mutableStateOf(false) }
    val hiddenReelIds = remember { mutableStateListOf<String>() }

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

            LaunchedEffect(pagerState.currentPage, displayedReels.size, selectedFilter) {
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
                InstagramReelPage(
                    item = item,
                    isActive = isCurrentPage,
                    isMuted = isMuted,
                    isSaved = item.reel.id in savedReelIds,
                    isFollowing = item.authorUsername in followedCreators,
                    playbackSpeed = playbackSpeed,
                    autoScrollEnabled = autoScrollEnabled,
                    cleanViewEnabled = cleanViewEnabled,
                    onToggleMute = { isMuted = !isMuted },
                    onLike = { onToggleLike(item.reel.id) },
                    onToggleSave = { onToggleSaveReel(item.reel.id) },
                    onToggleFollow = { onToggleFollowCreator(item.authorUsername) },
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

        // Clean Instagram-style Top Bar ("Reels ▾" left, Camera right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.58f), Color.Transparent))
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    onClick = { showCreateSheet = true },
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
    }

    if (showCreateSheet) {
        CreateReelSheet(
            isBusy = isBusy,
            defaultFontId = defaultFontId,
            onDismiss = { showCreateSheet = false },
            onSubmit = { videoUri, caption, musicLabel, fontStyleId ->
                onCreateReel(videoUri, caption, musicLabel, fontStyleId)
                showCreateSheet = false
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
            onDelete = { pendingDeleteReel = reelItem }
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
    isActive: Boolean,
    isMuted: Boolean,
    isSaved: Boolean,
    isFollowing: Boolean,
    playbackSpeed: Float,
    autoScrollEnabled: Boolean,
    cleanViewEnabled: Boolean,
    onToggleMute: () -> Unit,
    onLike: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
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
    var showHeartBurst by remember { mutableStateOf(false) }
    var showMuteIndicator by remember { mutableStateOf(false) }
    var captionExpanded by remember { mutableStateOf(false) }
    var progress by remember(item.reel.id) { mutableFloatStateOf(0f) }

    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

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

    LaunchedEffect(isMuted, mediaPlayerRef) {
        val vol = if (isMuted) 0f else 1f
        runCatching { mediaPlayerRef?.setVolume(vol, vol) }
    }

    LaunchedEffect(autoScrollEnabled, mediaPlayerRef) {
        runCatching { mediaPlayerRef?.isLooping = !autoScrollEnabled }
    }

    LaunchedEffect(playbackSpeed, shouldPlay, mediaPlayerRef) {
        if (shouldPlay) {
            runCatching {
                mediaPlayerRef?.let { mp ->
                    val params = mp.playbackParams
                    params.speed = playbackSpeed.coerceIn(0.5f, 2.0f)
                    mp.playbackParams = params
                }
            }
        }
    }

    LaunchedEffect(shouldPlay, videoViewRef) {
        val vv = videoViewRef ?: return@LaunchedEffect
        runCatching {
            if (shouldPlay) vv.start() else vv.pause()
        }
    }

    // Smooth Instagram-style bottom progress bar polling
    LaunchedEffect(shouldPlay, videoViewRef, isBuffering) {
        while (shouldPlay && !isBuffering) {
            val vv = videoViewRef
            if (vv != null) {
                val dur = runCatching { vv.duration }.getOrDefault(0)
                val pos = runCatching { vv.currentPosition }.getOrDefault(0)
                if (dur > 0) progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            }
            delay(120L)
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

    DisposableEffect(item.reel.id) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
            mediaPlayerRef = null
            videoViewRef = null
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
            androidx.compose.runtime.key(item.reel.id, retryToken) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoURI(videoUri)
                            setOnPreparedListener { mp ->
                                mp.isLooping = !autoScrollEnabled
                                val vol = if (isMuted) 0f else 1f
                                mp.setVolume(vol, vol)
                                runCatching {
                                    mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                                }
                                mediaPlayerRef = mp
                                isBuffering = false
                                if (shouldPlay) {
                                    start()
                                    if (playbackSpeed != 1.0f) {
                                        runCatching {
                                            val params = mp.playbackParams
                                            params.speed = playbackSpeed.coerceIn(0.5f, 2.0f)
                                            mp.playbackParams = params
                                        }
                                    }
                                }
                            }
                            setOnCompletionListener {
                                if (autoScrollEnabled) onAutoScrollNext()
                            }
                            setOnInfoListener { _, what, _ ->
                                when (what) {
                                    MediaPlayer.MEDIA_INFO_BUFFERING_START -> isBuffering = true
                                    MediaPlayer.MEDIA_INFO_BUFFERING_END,
                                    MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> isBuffering = false
                                }
                                false
                            }
                            setOnErrorListener { _, _, _ ->
                                isBuffering = false
                                hasPlaybackError = true
                                true
                            }
                            videoViewRef = this
                        }
                    },
                    update = { view -> videoViewRef = view },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Bottom readability scrim
        if (!cleanViewEnabled && !isHoldPaused) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
            )
        }

        // Buffering / Retry UI
        if (isBuffering && canPlay && !hasPlaybackError) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
                Text(strings.reelBuffering, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
            }
        } else if (hasPlaybackError || !canPlay) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = strings.reelTapRetry, tint = Color.White, modifier = Modifier.size(44.dp))
                Text(strings.reelTapRetry, color = Color.White, style = MaterialTheme.typography.bodyMedium)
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                // Spinning audio disc
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(34.dp)
                        .rotate(discRotation.value)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF833AB4), Color(0xFFFD1D1D), Color(0xFFFCAF45))))
                        .border(2.dp, Color.White, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            // Bottom-left creator info, Follow button, expandable caption & audio pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, end = 78.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserAvatar(name = item.authorName, photoUri = item.authorPhotoUri, size = 36.dp)
                    Text(
                        text = item.authorUsername,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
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

                if (item.reel.musicLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.36f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = item.reel.musicLabel,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
