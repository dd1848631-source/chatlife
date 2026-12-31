package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.feed.FeedCatalog
import com.example.data.model.PostUiItem
import com.example.data.model.PremiumSettings
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelUiItem
import com.example.data.model.StoryUiItem
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ConversationListItem
import com.example.data.model.PostCommentUiItem
import com.example.ui.components.ChatVibeBrandLogo
import com.example.ui.components.PostCommentsSheet
import com.example.ui.components.PostShareSheet
import com.example.ui.components.PremiumGoldBadge
import com.example.ui.components.PremiumGoldBrush
import com.example.ui.components.UserAvatar
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.io.File

@Composable
fun FeedScreen(
    currentUser: PublicUserProfile?,
    posts: List<PostUiItem>,
    stories: List<StoryUiItem>,
    allReels: List<ReelUiItem>,
    savedPostIds: Set<String>,
    savedSongIds: Set<String>,
    seenStoryIds: Set<String>,
    followedCreators: Set<String>,
    profileSongId: String?,
    isBusy: Boolean,
    defaultFontId: String,
    onCreatePost: (imageUri: Uri, caption: String, songId: String?) -> Unit,
    onCreateStory: (imageUri: Uri, caption: String, songId: String?) -> Unit,
    onCreateReel: (videoUri: Uri, caption: String, musicLabel: String, fontStyleId: String) -> Unit,
    onTogglePostLike: (String) -> Unit,
    onToggleSavePost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onDeleteStory: (String) -> Unit,
    onMarkStorySeen: (String) -> Unit,
    onToggleFollowCreator: (String) -> Unit,
    onToggleSaveSong: (songId: String, songTitle: String) -> Unit,
    onSetProfileSong: (songId: String, songTitle: String) -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenMusicExplorer: () -> Unit = {},
    onOpenCamera: (StudioMediaTarget) -> Unit = {},
    onLogStoryViewed: (com.example.data.model.StoryUiItem) -> Unit = {},
    premium: PremiumSettings = PremiumSettings(),
    onOpenPremium: () -> Unit = {},
    conversations: List<ConversationListItem> = emptyList(),
    onObservePostComments: (String) -> Flow<List<PostCommentUiItem>> = { flowOf(emptyList()) },
    onAddPostComment: (postId: String, text: String) -> Unit = { _, _ -> },
    onDeletePostComment: (String) -> Unit = {},
    onSharePostToChat: (conversationId: String, postItem: PostUiItem) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val strings = LocalStrings.current

    var showSavedOnly by remember { mutableStateOf(false) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var showCreatePostSheet by remember { mutableStateOf(false) }
    var showCreateStorySheet by remember { mutableStateOf(false) }
    var showCreateReelSheet by remember { mutableStateOf(false) }
    var preselectedSong by remember { mutableStateOf<ReelSong?>(null) }

    var viewerStories by remember { mutableStateOf<List<StoryUiItem>?>(null) }
    var viewerStartIndex by remember { mutableStateOf(0) }
    var activeCreator by remember { mutableStateOf<Pair<String, String>?>(null) } // name to username
    var activeSong by remember { mutableStateOf<ReelSong?>(null) }
    var activeReelViewer by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeCommentsPost by remember { mutableStateOf<PostUiItem?>(null) }
    var activeSharePost by remember { mutableStateOf<PostUiItem?>(null) }

    // Group stories per creator while preserving order (your stories first)
    val myStories = remember(stories) { stories.filter { it.isMine } }
    val creatorStoryGroups = remember(stories) {
        stories.filterNot { it.isMine }.groupBy { it.authorUsername }.entries.toList()
    }
    val displayedPosts = remember(posts, showSavedOnly, savedPostIds) {
        if (showSavedOnly) posts.filter { it.post.id in savedPostIds } else posts
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Instagram-style Top Feed Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ChatVibeBrandLogo(
                title = strings.appName,
                premium = premium,
                iconSize = 32.dp,
                onClick = onOpenPremium,
                modifier = Modifier.weight(1f).testTag("feed_brand_logo")
            )
            IconButton(
                onClick = onOpenPremium,
                modifier = Modifier.size(48.dp).testTag("feed_premium_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "ChatVibe Premium",
                    tint = Color(0xFFFFB300)
                )
            }
            IconButton(
                onClick = onOpenMusicExplorer,
                modifier = Modifier.size(48.dp).testTag("feed_indian_music_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = "Indian Songs",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = { showSavedOnly = !showSavedOnly },
                modifier = Modifier.size(48.dp).testTag("feed_saved_filter_button")
            ) {
                Icon(
                    imageVector = if (showSavedOnly) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Saved posts",
                    tint = if (showSavedOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
            }
            Box {
                IconButton(
                    onClick = { showCreateMenu = true },
                    modifier = Modifier.size(48.dp).testTag("feed_create_button")
                ) {
                    Icon(Icons.Rounded.AddBox, contentDescription = "Create", modifier = Modifier.size(26.dp))
                }
                DropdownMenu(
                    expanded = showCreateMenu,
                    onDismissRequest = { showCreateMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Effects Camera & Editor") },
                        leadingIcon = { Icon(Icons.Rounded.CameraAlt, contentDescription = null) },
                        onClick = { showCreateMenu = false; onOpenCamera(StudioMediaTarget.STORY) }
                    )
                    DropdownMenuItem(
                        text = { Text("New Post") },
                        leadingIcon = { Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null) },
                        onClick = { showCreateMenu = false; onOpenCamera(StudioMediaTarget.POST) }
                    )
                    DropdownMenuItem(
                        text = { Text("New Story") },
                        leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                        onClick = { showCreateMenu = false; onOpenCamera(StudioMediaTarget.STORY) }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.postReel) },
                        leadingIcon = { Icon(Icons.Rounded.VideoLibrary, contentDescription = null) },
                        onClick = {
                            showCreateMenu = false
                            onOpenCamera(StudioMediaTarget.REEL)
                        }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 86.dp)
        ) {
            // Stories Horizontal Tray
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Your Story tile
                    item(key = "your_story") {
                        StoryAvatarItem(
                            label = if (myStories.isNotEmpty()) "Your story" else "Add story",
                            name = currentUser?.displayName ?: "You",
                            photoUri = currentUser?.photoUri,
                            hasUnseen = myStories.any { it.story.id !in seenStoryIds },
                            hasStories = myStories.isNotEmpty(),
                            isAddTile = true,
                            useGoldRing = premium.isActive && premium.showGoldRing,
                            onClick = {
                                if (myStories.isNotEmpty()) {
                                    viewerStories = myStories
                                    viewerStartIndex = 0
                                } else {
                                    showCreateStorySheet = true
                                }
                            },
                            onAddClick = { showCreateStorySheet = true }
                        )
                    }

                    // Other Creators' Stories
                    items(creatorStoryGroups, key = { it.key }) { (username, itemsForUser) ->
                        val first = itemsForUser.first()
                        val hasUnseen = itemsForUser.any { it.story.id !in seenStoryIds }
                        StoryAvatarItem(
                            label = username.substringBefore("."),
                            name = first.authorName,
                            photoUri = first.authorPhotoUri,
                            hasUnseen = hasUnseen,
                            hasStories = true,
                            isAddTile = false,
                            onClick = {
                                val allOrdered = creatorStoryGroups.flatMap { it.value }
                                val startIdx = allOrdered.indexOfFirst { it.story.id == first.story.id }.coerceAtLeast(0)
                                viewerStories = allOrdered
                                viewerStartIndex = startIdx
                            },
                            onAddClick = {}
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(top = 6.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }

            if (showSavedOnly) {
                item {
                    Text(
                        text = "Saved Posts (${displayedPosts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            if (displayedPosts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = if (showSavedOnly) "No saved posts yet" else "No posts yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (showSavedOnly) "Tap the bookmark icon on any post to save it here." else "Share a photo post to start your feed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(displayedPosts, key = { it.post.id }) { postItem ->
                    InstagramFeedPostCard(
                        item = postItem,
                        isSaved = postItem.post.id in savedPostIds,
                        isFollowing = postItem.authorUsername in followedCreators,
                        showMyGoldBadge = postItem.isMine && premium.isActive && premium.showGoldBadge,
                        onOpenCreator = { activeCreator = postItem.authorName to postItem.authorUsername },
                        onToggleFollow = { onToggleFollowCreator(postItem.authorUsername) },
                        onToggleLike = { onTogglePostLike(postItem.post.id) },
                        onToggleSave = { onToggleSavePost(postItem.post.id) },
                        onOpenSong = { song -> activeSong = song },
                        onDelete = { onDeletePost(postItem.post.id) },
                        onOpenComments = { activeCommentsPost = postItem },
                        onShare = { activeSharePost = postItem }
                    )
                }
            }
        }
    }

    viewerStories?.let { list ->
        StoryViewerDialog(
            stories = list,
            initialIndex = viewerStartIndex,
            onDismiss = { viewerStories = null },
            onMarkSeen = onMarkStorySeen,
            onDeleteStory = onDeleteStory,
            onOpenSong = { song ->
                viewerStories = null
                activeSong = song
            },
            onOpenCreator = { story ->
                viewerStories = null
                activeCreator = story.authorName to story.authorUsername
            },
            onSendReply = { story, msg ->
                onShowMessage("Replied to @${story.authorUsername}: \"$msg\"")
            }
        )
    }

    if (showCreateStorySheet) {
        CreateStorySheet(
            isBusy = isBusy,
            onDismiss = { showCreateStorySheet = false },
            onSubmit = { uri, caption, songId ->
                onCreateStory(uri, caption, songId)
                showCreateStorySheet = false
            }
        )
    }

    if (showCreatePostSheet) {
        CreatePostSheet(
            isBusy = isBusy,
            onDismiss = { showCreatePostSheet = false },
            onSubmit = { uri, caption, songId ->
                onCreatePost(uri, caption, songId)
                showCreatePostSheet = false
            }
        )
    }

    if (showCreateReelSheet) {
        CreateReelSheet(
            isBusy = isBusy,
            defaultFontId = defaultFontId,
            preselectedSong = preselectedSong,
            onDismiss = { showCreateReelSheet = false; preselectedSong = null },
            onSubmit = { videoUri, caption, musicLabel, fontStyleId ->
                onCreateReel(videoUri, caption, musicLabel, fontStyleId)
                showCreateReelSheet = false
                preselectedSong = null
            }
        )
    }

    activeCreator?.let { (name, username) ->
        val creatorReels = remember(allReels, username) {
            allReels.filter { it.authorUsername == username }
        }
        CreatorProfileSheet(
            creatorName = name,
            creatorUsername = username,
            creatorPhotoUri = if (username == currentUser?.username) currentUser.photoUri else null,
            creatorReels = creatorReels,
            isMine = username == currentUser?.username,
            isFollowing = username in followedCreators,
            onDismiss = { activeCreator = null },
            onToggleFollow = { onToggleFollowCreator(username) },
            onOpenSong = { song ->
                activeCreator = null
                activeSong = song
            },
            onSelectReel = { selected ->
                activeCreator = null
                activeReelViewer = selected
            }
        )
    }

    activeSong?.let { song ->
        val matchingReels = remember(allReels, song.id, song.title) {
            allReels.filter { it.reel.musicLabel.contains(song.title, ignoreCase = true) }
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
                preselectedSong = song
                showCreateReelSheet = true
            },
            onSelectReel = { selected ->
                activeSong = null
                activeReelViewer = selected
            }
        )
    }

    activeReelViewer?.let { reelItem ->
        SingleReelViewerDialog(
            reelItem = reelItem,
            onDismiss = { activeReelViewer = null },
            onOpenSong = { song ->
                activeReelViewer = null
                activeSong = song
            }
        )
    }

    activeCommentsPost?.let { postItem ->
        val comments by remember(postItem.post.id) {
            onObservePostComments(postItem.post.id)
        }.collectAsStateWithLifecycle(initialValue = emptyList())
        PostCommentsSheet(
            comments = comments,
            onDismiss = { activeCommentsPost = null },
            onAddComment = { text -> onAddPostComment(postItem.post.id, text) },
            onDeleteComment = onDeletePostComment
        )
    }

    activeSharePost?.let { postItem ->
        PostShareSheet(
            conversations = conversations,
            onDismiss = { activeSharePost = null },
            onSendToChat = { convId ->
                onSharePostToChat(convId, postItem)
                activeSharePost = null
            },
            onShareExternal = {
                val shareText = buildString {
                    append("Check out @${postItem.authorUsername}'s post on ChatVibe")
                    if (postItem.post.caption.isNotBlank()) append(": ${postItem.post.caption}")
                    if (FeedCatalog.isRemoteMedia(postItem.post.imagePath)) append("\n${postItem.post.imagePath}")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                runCatching { context.startActivity(Intent.createChooser(intent, "Share Post")) }
            }
        )
    }
}

@Composable
private fun StoryAvatarItem(
    label: String,
    name: String,
    photoUri: String?,
    hasUnseen: Boolean,
    hasStories: Boolean,
    isAddTile: Boolean,
    useGoldRing: Boolean = false,
    onClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val ringModifier = when {
        useGoldRing -> Modifier.border(
            width = 3.dp,
            brush = PremiumGoldBrush,
            shape = CircleShape
        )
        hasUnseen -> Modifier.border(
            width = 2.8.dp,
            brush = Brush.linearGradient(
                listOf(Color(0xFF833AB4), Color(0xFFFD1D1D), Color(0xFFFCAF45))
            ),
            shape = CircleShape
        )
        hasStories -> Modifier.border(
            width = 1.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
            shape = CircleShape
        )
        else -> Modifier
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable(onClick = onClick)
            .testTag("story_item_$label")
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .then(ringModifier)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                UserAvatar(name = name, photoUri = photoUri, size = 58.dp, showOnlineBadge = false)
            }
            if (isAddTile) {
                Surface(
                    onClick = onAddClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(24.dp)
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                        .testTag("add_story_badge")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add story",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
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
private fun InstagramFeedPostCard(
    item: PostUiItem,
    isSaved: Boolean,
    isFollowing: Boolean,
    showMyGoldBadge: Boolean = false,
    onOpenCreator: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleSave: () -> Unit,
    onOpenSong: (ReelSong) -> Unit,
    onDelete: () -> Unit,
    onOpenComments: () -> Unit = {},
    onShare: () -> Unit
) {
    val song = remember(item.post.songId) { SongCatalog.byId(item.post.songId) }
    val imageModel = remember(item.post.imagePath) {
        if (FeedCatalog.isRemoteMedia(item.post.imagePath)) item.post.imagePath
        else File(item.post.imagePath)
    }

    var showMenu by remember { mutableStateOf(false) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var captionExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(650L)
            showHeartBurst = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
    ) {
        // Post Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenCreator),
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(item.authorName, item.authorPhotoUri, size = 38.dp, showOnlineBadge = false)
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.authorUsername, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (showMyGoldBadge) {
                            PremiumGoldBadge(size = 15.dp)
                        } else if (item.isAuto) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF3897F0), modifier = Modifier.size(14.dp))
                        }
                    }
                    if (item.location.isNotBlank()) {
                        Text(item.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else if (song != null) {
                        Text("♫ ${song.title} • ${song.artist}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (!item.isMine && !isFollowing) {
                Surface(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Follow",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (isSaved) "Unsave" else "Save post") },
                        leadingIcon = { Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = null) },
                        onClick = { showMenu = false; onToggleSave() }
                    )
                    DropdownMenuItem(
                        text = { Text("Share") },
                        leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                        onClick = { showMenu = false; onShare() }
                    )
                    if (item.isMine) {
                        DropdownMenuItem(
                            text = { Text("Delete post", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = { showMenu = false; onDelete() }
                        )
                    }
                }
            }
        }

        // Post Photo (Double-tap to Like with heart burst!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.92f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .pointerInput(item.post.id, item.isLikedByMe) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (!item.isLikedByMe) onToggleLike()
                            showHeartBurst = true
                        }
                    )
                }
        ) {
            AsyncImage(
                model = imageModel,
                contentDescription = item.post.caption,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = showHeartBurst,
                enter = scaleIn(tween(180)) + fadeIn(tween(120)),
                exit = scaleOut(tween(240)) + fadeOut(tween(220)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFF2F68), modifier = Modifier.size(104.dp))
            }
            if (song != null) {
                Surface(
                    onClick = { onOpenSong(song) },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.56f),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = "Listen", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(song.title, color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }

        // Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier.size(48.dp).testTag("post_like_${item.post.id}")
            ) {
                Icon(
                    imageVector = if (item.isLikedByMe) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (item.isLikedByMe) Color(0xFFFF2F68) else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(
                onClick = onOpenComments,
                modifier = Modifier.size(48.dp).testTag("post_comment_${item.post.id}")
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", modifier = Modifier.size(24.dp))
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Share", modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.size(48.dp).testTag("post_save_${item.post.id}")
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Save post",
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        // Likes count + Caption + Time ago
        Column(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "${formatCompactCount(item.likeCount)} likes",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            if (item.post.caption.isNotBlank()) {
                val annotated = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(item.authorUsername)
                        append("  ")
                    }
                    append(item.post.caption)
                }
                Text(
                    text = annotated,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (captionExpanded) 8 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { captionExpanded = !captionExpanded }
                )
            }
            if (item.commentCount > 0) {
                Text(
                    text = "View all ${item.commentCount} comments",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onOpenComments).padding(vertical = 2.dp)
                )
            }
            Text(
                text = formatRelativeTime(item.post.createdAtMs),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
