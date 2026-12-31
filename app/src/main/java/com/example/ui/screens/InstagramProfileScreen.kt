package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.PostUiItem
import com.example.data.model.PremiumSettings
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelUiItem
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.data.reels.SongClipSelection
import com.example.data.model.StoryUiItem
import com.example.ui.components.InviteContactsSheet
import com.example.ui.components.PremiumGoldBadge
import com.example.ui.components.PremiumGoldBrush
import com.example.ui.components.SongPlayerState
import com.example.ui.components.UserAvatar
import com.example.ui.components.rememberSongPlayerState
import com.example.ui.i18n.LocalStrings
import java.io.File

private enum class ProfileGridTab {
    POSTS,
    REELS,
    SONGS,
    SAVED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    user: PublicUserProfile?,
    accounts: List<PublicUserProfile>,
    posts: List<PostUiItem>,
    allReels: List<ReelUiItem>,
    savedReelIds: Set<String>,
    savedSongIds: Set<String>,
    followedCreators: Set<String>,
    profileSongId: String?,
    profileWebsite: String,
    isBusy: Boolean,
    defaultFontId: String,
    onUpdateProfile: (displayName: String, bio: String, newPhotoUri: Uri?) -> Unit,
    onUpdateWebsite: (String) -> Unit,
    onCreatePost: (imageUri: Uri, caption: String, songId: String?) -> Unit,
    onTogglePostLike: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onCreateReel: (videoUri: Uri, caption: String, musicLabel: String, fontStyleId: String) -> Unit,
    onToggleSaveSong: (songId: String, songTitle: String) -> Unit,
    onSetProfileSong: (songId: String?, songTitle: String?) -> Unit,
    songClips: Map<String, SongClipSelection> = emptyMap(),
    onSaveSongClip: (SongClipSelection, String) -> Unit = { _, _ -> },
    onSwitchAccount: (String) -> Unit,
    onRegisterAnother: () -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenFontStore: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onLogout: () -> Unit,
    premium: PremiumSettings = PremiumSettings(),
    onOpenPremium: () -> Unit = {},
    archivedStories: List<StoryUiItem> = emptyList(),
    onOpenStoryArchive: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val songPlayer: SongPlayerState = rememberSongPlayerState()

    var activeTab by remember { mutableStateOf(ProfileGridTab.POSTS) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showSwitcherDialog by remember { mutableStateOf(false) }
    var showCreateMenu by remember { mutableStateOf(false) }
    var showCreatePostSheet by remember { mutableStateOf(false) }
    var showCreateReelSheet by remember { mutableStateOf(false) }
    var preselectedSongForReel by remember { mutableStateOf<ReelSong?>(null) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var activePostViewer by remember { mutableStateOf<PostUiItem?>(null) }
    var activeReelViewer by remember { mutableStateOf<ReelUiItem?>(null) }
    var activeSongDetail by remember { mutableStateOf<ReelSong?>(null) }
    var showInviteSheet by remember { mutableStateOf(false) }

    val myPosts = remember(posts) { posts.filter { it.isMine } }
    val myReels = remember(allReels) { allReels.filter { it.isMine } }
    val savedReels = remember(allReels, savedReelIds) { allReels.filter { it.reel.id in savedReelIds } }
    val savedSongs = remember(savedSongIds) { SongCatalog.allSongs.filter { it.id in savedSongIds } }
    val profileSong = remember(profileSongId) { SongCatalog.byId(profileSongId) }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && user != null) {
            onUpdateProfile(user.displayName, user.bio, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Instagram-style Top Bar: @username ▾   |   +   ≡
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showSwitcherDialog = true }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag("profile_account_switcher"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = user?.username?.ifBlank { "user" } ?: "user",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = strings.switchAccount)
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onOpenPremium,
                    modifier = Modifier.size(48.dp).testTag("profile_premium_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "ChatVibe Premium",
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(26.dp)
                    )
                }
                Box {
                    IconButton(
                        onClick = { showCreateMenu = true },
                        modifier = Modifier.size(48.dp).testTag("profile_create_button")
                    ) {
                        Icon(Icons.Rounded.AddBox, contentDescription = "Create", modifier = Modifier.size(26.dp))
                    }
                    DropdownMenu(
                        expanded = showCreateMenu,
                        onDismissRequest = { showCreateMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("New Post") },
                            leadingIcon = { Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null) },
                            onClick = { showCreateMenu = false; showCreatePostSheet = true }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.postReel) },
                            leadingIcon = { Icon(Icons.Rounded.VideoLibrary, contentDescription = null) },
                            onClick = {
                                showCreateMenu = false
                                preselectedSongForReel = null
                                showCreateReelSheet = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Profile Song") },
                            leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null) },
                            onClick = { showCreateMenu = false; activeTab = ProfileGridTab.SONGS }
                        )
                    }
                }
                IconButton(
                    onClick = { showSettingsSheet = true },
                    modifier = Modifier.size(48.dp).testTag("profile_menu_button")
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Menu", modifier = Modifier.size(26.dp))
                }
            }
        }

        // Profile Header: Gradient Avatar Ring + Stats
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (premium.isActive && premium.showGoldRing) 3.5.dp else 3.dp,
                                    brush = if (premium.isActive && premium.showGoldRing) {
                                        PremiumGoldBrush
                                    } else {
                                        Brush.linearGradient(
                                            listOf(Color(0xFF833AB4), Color(0xFFFD1D1D), Color(0xFFFCAF45))
                                        )
                                    },
                                    shape = CircleShape
                                )
                                .padding(4.dp)
                                .clickable {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            UserAvatar(
                                name = user?.displayName ?: "ChatVibe",
                                photoUri = user?.photoUri,
                                size = 82.dp,
                                showOnlineBadge = false
                            )
                        }
                        Surface(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp).border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = strings.pickPhoto, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Spacer(Modifier.width(18.dp))
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileMiniStat("${myPosts.size}", "Posts")
                        ProfileMiniStat("${myReels.size}", "Reels")
                        ProfileMiniStat("${followedCreators.size}", "Following")
                        ProfileMiniStat("${savedSongs.size}", "Songs")
                    }
                }

                // Name, bio & website
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = user?.displayName ?: "Guest",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (premium.isActive && premium.showGoldBadge) {
                            PremiumGoldBadge(size = 18.dp)
                        }
                    }
                    if (!user?.bio.isNullOrBlank()) {
                        Text(
                            text = user!!.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    if (profileWebsite.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = profileWebsite,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Instagram-style Pinned Profile Song / Anthem Bar (real playable MP3!)
                if (profileSong != null) {
                    val anthemClip = songClips[profileSong.id]
                    val isPlayingAnthem = songPlayer.activeSongId == profileSong.id && songPlayer.isPlaying
                    val isBufferingAnthem = songPlayer.activeSongId == profileSong.id && songPlayer.isBuffering
                    Surface(
                        onClick = { activeSongDetail = profileSong },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth().testTag("profile_anthem_bar")
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(listOf(Color(profileSong.startColorHex), Color(profileSong.endColorHex)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(profileSong.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = anthemClip?.let { "${profileSong.artist} • ✂ ${it.formatRange()}" }
                                            ?: "${profileSong.artist} • Profile Song",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (anthemClip != null) {
                                            songPlayer.playOrToggle(
                                                profileSong,
                                                defaultStartMs = anthemClip.safeStartMs,
                                                defaultDurationSec = anthemClip.safeDurationSec
                                            )
                                        } else {
                                            songPlayer.playOrToggle(profileSong)
                                        }
                                    },
                                    modifier = Modifier.size(48.dp).testTag("profile_anthem_play")
                                ) {
                                    when {
                                        isBufferingAnthem -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        isPlayingAnthem -> Icon(Icons.Rounded.Pause, contentDescription = "Pause profile song", tint = MaterialTheme.colorScheme.primary)
                                        else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "Play profile song", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            if (songPlayer.activeSongId == profileSong.id && songPlayer.progress > 0f) {
                                LinearProgressIndicator(
                                    progress = { songPlayer.progress },
                                    modifier = Modifier.fillMaxWidth().height(2.5.dp)
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        onClick = { activeTab = ProfileGridTab.SONGS },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Add a song to your profile • Free trending music",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Instagram-style Edit Profile | Share Profile | + Post
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("edit_profile_button")
                    ) {
                        Text(strings.editProfile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = {
                            val handle = user?.username ?: "chatvibe"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Connect with ${user?.displayName ?: "me"} (@$handle) on ChatVibe!")
                            }
                            runCatching { context.startActivity(Intent.createChooser(intent, "Share Profile")) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("share_profile_button")
                    ) {
                        Text("Share profile", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { showInviteSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.width(48.dp).height(48.dp).testTag("profile_invite_button")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Invite friends")
                    }
                    OutlinedButton(
                        onClick = { showCreateMenu = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.width(48.dp).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create post or reel")
                    }
                }
            }
        }

        // Instagram-style Story Highlights / Archive circle row
        item {
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "highlight_add") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(64.dp).clickable { onOpenStoryArchive() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Highlights archive", tint = MaterialTheme.colorScheme.onBackground)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Archive", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                items(archivedStories.take(8), key = { "hl_${it.story.id}" }) { storyItem ->
                    val model = remember(storyItem.story.imagePath) {
                        if (storyItem.story.imagePath.startsWith("http")) storyItem.story.imagePath
                        else File(storyItem.story.imagePath)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(64.dp).clickable { onOpenStoryArchive() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), CircleShape)
                                .padding(3.dp)
                        ) {
                            AsyncImage(
                                model = model,
                                contentDescription = storyItem.story.caption.ifBlank { "Highlight" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = storyItem.story.caption.ifBlank { "Story" },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Instagram-style 4-Tab Bar (Posts, Reels, Songs, Saved)
        item {
            Spacer(Modifier.height(12.dp))
            TabRow(selectedTabIndex = activeTab.ordinal) {
                ProfileGridTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Tab(
                        selected = selected,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    ProfileGridTab.POSTS -> if (selected) Icons.Rounded.GridOn else Icons.Outlined.GridOn
                                    ProfileGridTab.REELS -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
                                    ProfileGridTab.SONGS -> if (selected) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote
                                    ProfileGridTab.SAVED -> if (selected) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder
                                },
                                contentDescription = tab.name
                            )
                        },
                        modifier = Modifier.height(48.dp).testTag("profile_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        // Active Tab Body
        when (activeTab) {
            ProfileGridTab.POSTS -> {
                if (myPosts.isEmpty()) {
                    item {
                        ProfileEmptyState(
                            icon = Icons.Rounded.AddPhotoAlternate,
                            title = "Share your first photo",
                            subtitle = "Posts you share will appear on your profile grid.",
                            buttonLabel = "New Post",
                            onClick = { showCreatePostSheet = true }
                        )
                    }
                } else {
                    items(myPosts.chunked(3)) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            rowItems.forEach { postItem ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clickable { activePostViewer = postItem }
                                ) {
                                    AsyncImage(
                                        model = File(postItem.post.imagePath),
                                        contentDescription = postItem.post.caption,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    if (postItem.post.songId != null) {
                                        Icon(
                                            Icons.Rounded.MusicNote,
                                            contentDescription = "Has song",
                                            tint = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.55f))
                                                .padding(2.dp)
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            ProfileGridTab.REELS -> {
                if (myReels.isEmpty()) {
                    item {
                        ProfileEmptyState(
                            icon = Icons.Rounded.VideoLibrary,
                            title = "No reels yet",
                            subtitle = "Post a short video reel with trending songs and custom fonts.",
                            buttonLabel = strings.postReel,
                            onClick = {
                                preselectedSongForReel = null
                                showCreateReelSheet = true
                            }
                        )
                    }
                } else {
                    items(myReels.chunked(3)) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            rowItems.forEach { reelItem ->
                                val song = SongCatalog.findByMusicLabel(reelItem.reel.musicLabel)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.76f)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(song.startColorHex).copy(alpha = 0.85f), Color(0xFF101222))
                                            )
                                        )
                                        .clickable { activeReelViewer = reelItem }
                                        .padding(6.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play reel", tint = Color.White, modifier = Modifier.align(Alignment.Center).size(28.dp))
                                    Text(
                                        text = "♥ ${formatCompactCount(reelItem.likeCount)}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                            }
                            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            ProfileGridTab.SONGS -> {
                if (savedSongs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Songs (${savedSongs.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                    items(savedSongs, key = { "saved_${it.id}" }) { song ->
                        ProfileSongRow(
                            song = song,
                            playerState = songPlayer,
                            isSaved = true,
                            isProfileSong = profileSongId == song.id,
                            onOpenDetail = { activeSongDetail = song },
                            onToggleSave = { onToggleSaveSong(song.id, song.title) },
                            onSetProfileSong = { onSetProfileSong(song.id, song.title) }
                        )
                    }
                    item { HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp)) }
                }
                item {
                    Text(
                        text = "Free Indian & Trending Songs (${SongCatalog.allSongs.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
                items(SongCatalog.allSongs, key = { "all_${it.id}" }) { song ->
                    ProfileSongRow(
                        song = song,
                        playerState = songPlayer,
                        isSaved = song.id in savedSongIds,
                        isProfileSong = profileSongId == song.id,
                        onOpenDetail = { activeSongDetail = song },
                        onToggleSave = { onToggleSaveSong(song.id, song.title) },
                        onSetProfileSong = { onSetProfileSong(song.id, song.title) }
                    )
                }
            }

            ProfileGridTab.SAVED -> {
                if (savedReels.isEmpty() && savedSongs.isEmpty()) {
                    item {
                        ProfileEmptyState(
                            icon = Icons.Rounded.Bookmark,
                            title = "Nothing saved yet",
                            subtitle = "Save reels and songs you love to quickly access them anytime.",
                            buttonLabel = "Browse Songs",
                            onClick = { activeTab = ProfileGridTab.SONGS }
                        )
                    }
                } else {
                    if (savedReels.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved Reels (${savedReels.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                        items(savedReels.chunked(3)) { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                rowItems.forEach { reelItem ->
                                    val song = SongCatalog.findByMusicLabel(reelItem.reel.musicLabel)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.76f)
                                            .background(Brush.verticalGradient(listOf(Color(song.startColorHex), Color(0xFF101222))))
                                            .clickable { activeReelViewer = reelItem }
                                            .padding(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play saved reel", tint = Color.White, modifier = Modifier.align(Alignment.Center).size(26.dp))
                                        Text(
                                            text = "@${reelItem.authorUsername}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.align(Alignment.BottomStart)
                                        )
                                    }
                                }
                                repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    if (savedSongs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved Songs (${savedSongs.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                        items(savedSongs, key = { "tab_saved_${it.id}" }) { song ->
                            ProfileSongRow(
                                song = song,
                                playerState = songPlayer,
                                isSaved = true,
                                isProfileSong = profileSongId == song.id,
                                onOpenDetail = { activeSongDetail = song },
                                onToggleSave = { onToggleSaveSong(song.id, song.title) },
                                onSetProfileSong = { onSetProfileSong(song.id, song.title) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreatePostSheet) {
        CreatePostSheet(
            isBusy = isBusy,
            onDismiss = { showCreatePostSheet = false },
            onSubmit = { imageUri, caption, songId ->
                onCreatePost(imageUri, caption, songId)
                showCreatePostSheet = false
                activeTab = ProfileGridTab.POSTS
            }
        )
    }

    if (showCreateReelSheet) {
        CreateReelSheet(
            isBusy = isBusy,
            defaultFontId = defaultFontId,
            preselectedSong = preselectedSongForReel,
            onDismiss = { showCreateReelSheet = false; preselectedSongForReel = null },
            onSubmit = { videoUri, caption, musicLabel, fontStyleId ->
                onCreateReel(videoUri, caption, musicLabel, fontStyleId)
                showCreateReelSheet = false
                preselectedSongForReel = null
                activeTab = ProfileGridTab.REELS
            }
        )
    }

    if (showInviteSheet) {
        InviteContactsSheet(
            myUsername = user?.username.orEmpty().ifBlank { "chatvibe" },
            myDisplayName = user?.displayName.orEmpty(),
            onDismiss = { showInviteSheet = false },
            onShowMessage = onShowMessage
        )
    }

    if (showEditDialog && user != null) {
        EditInstagramProfileDialog(
            user = user,
            currentWebsite = profileWebsite,
            currentProfileSongId = profileSongId,
            onDismiss = { showEditDialog = false },
            onSave = { name, bio, website, newSongId ->
                onUpdateProfile(name, bio, null)
                onUpdateWebsite(website)
                val newSong = SongCatalog.byId(newSongId)
                if (newSongId != profileSongId) {
                    onSetProfileSong(newSongId, newSong?.title)
                }
            }
        )
    }

    activePostViewer?.let { postItem ->
        PostViewerDialog(
            postItem = postItem,
            onDismiss = { activePostViewer = null },
            onToggleLike = { onTogglePostLike(postItem.post.id) },
            onDelete = { onDeletePost(postItem.post.id) },
            onOpenSong = { song ->
                activePostViewer = null
                activeSongDetail = song
            }
        )
    }

    activeReelViewer?.let { reelItem ->
        SingleReelViewerDialog(
            reelItem = reelItem,
            onDismiss = { activeReelViewer = null },
            onOpenSong = { song ->
                activeReelViewer = null
                activeSongDetail = song
            }
        )
    }

    activeSongDetail?.let { song ->
        LaunchedEffect(song.id) { songPlayer.stop() }
        val matchingReels = remember(allReels, song.id, song.title) {
            allReels.filter { it.reel.musicLabel.contains(song.title, ignoreCase = true) }
        }
        SongDetailSheet(
            song = song,
            isSaved = song.id in savedSongIds,
            isProfileSong = profileSongId == song.id,
            reelsUsingSong = matchingReels,
            onDismiss = { activeSongDetail = null },
            onToggleSaveSong = { onToggleSaveSong(song.id, song.title) },
            onSetProfileSong = { onSetProfileSong(song.id, song.title) },
            onUseAudio = {
                activeSongDetail = null
                preselectedSongForReel = song
                showCreateReelSheet = true
            },
            onSelectReel = { selected ->
                activeSongDetail = null
                activeReelViewer = selected
            },
            initialClip = songClips[song.id],
            onSaveClip = { clip -> onSaveSongClip(clip, song.title) }
        )
    }

    if (showSettingsSheet) {
        ModalBottomSheet(onDismissRequest = { showSettingsSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 26.dp)
            ) {
                MenuRowItem(Icons.Rounded.Palette, strings.themeStore) { showSettingsSheet = false; onOpenThemeStore() }
                MenuRowItem(Icons.Rounded.TextFields, strings.fontStore) { showSettingsSheet = false; onOpenFontStore() }
                MenuRowItem(Icons.Rounded.Settings, strings.settings) { showSettingsSheet = false; onOpenSettings() }
                MenuRowItem(Icons.Rounded.Shield, strings.privacySecurity) { showSettingsSheet = false; onOpenPrivacy() }
                MenuRowItem(Icons.Rounded.PersonAdd, strings.addAnotherAccount) { showSettingsSheet = false; onRegisterAnother() }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                OutlinedButton(
                    onClick = { showSettingsSheet = false; onLogout() },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(50.dp).testTag("logout_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.logout, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showSwitcherDialog) {
        AlertDialog(
            onDismissRequest = { showSwitcherDialog = false },
            title = { Text(strings.switchAccount) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    accounts.forEach { acc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSwitchAccount(acc.id)
                                    showSwitcherDialog = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(acc.displayName, acc.photoUri, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(acc.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("@${acc.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (acc.id == user?.id) {
                                Text("Active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    TextButton(onClick = { showSwitcherDialog = false; onRegisterAnother() }) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addAnotherAccount)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSwitcherDialog = false }) { Text(strings.close) }
            }
        )
    }
}

@Composable
private fun ProfileSongRow(
    song: ReelSong,
    playerState: SongPlayerState,
    isSaved: Boolean,
    isProfileSong: Boolean,
    onOpenDetail: () -> Unit,
    onToggleSave: () -> Unit,
    onSetProfileSong: () -> Unit
) {
    val isActive = playerState.activeSongId == song.id
    val isPlaying = isActive && playerState.isPlaying
    val isBuffering = isActive && playerState.isBuffering

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Color(song.startColorHex), Color(song.endColorHex)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${song.artist} • ${song.durationLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            IconButton(onClick = { playerState.playOrToggle(song) }, modifier = Modifier.size(48.dp)) {
                when {
                    isBuffering -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    isPlaying -> Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = MaterialTheme.colorScheme.primary)
                    else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onSetProfileSong, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (isProfileSong) Icons.Rounded.CheckCircle else Icons.Rounded.Star,
                    contentDescription = "Set profile song",
                    tint = if (isProfileSong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleSave, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove saved song" else "Save song",
                    tint = if (isSaved) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (isActive && playerState.progress > 0f) {
            LinearProgressIndicator(
                progress = { playerState.progress },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(2.dp)
            )
        }
    }
}

@Composable
private fun ProfileEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Button(onClick = onClick, shape = RoundedCornerShape(14.dp), modifier = Modifier.height(48.dp)) {
            Text(buttonLabel)
        }
    }
}
