package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.model.PostUiItem
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelUiItem
import com.example.data.reels.IndianMusicApi
import com.example.data.reels.MusicSourceFilter
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.data.reels.SongClipSelection
import com.example.data.search.LocationCatalog
import com.example.data.search.PlaceLocation
import com.example.ui.components.InviteContactsSheet
import com.example.ui.components.MusicClipTrimmerSheet
import com.example.ui.components.UserAvatar
import com.example.ui.components.rememberSongPlayerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class SearchScope(val label: String) {
    ALL("All"),
    REELS("Reels"),
    SONGS("Songs"),
    IDS("IDs"),
    LOCATIONS("Locations")
}

private data class SearchPersonItem(
    val key: String,
    val displayName: String,
    val username: String,
    val bio: String,
    val photoUri: String?,
    val isLocalAccount: Boolean,
    val userId: String? = null,
    val isVerified: Boolean = false,
    val email: String = ""
)

/**
 * Dedicated Universal Search screen (accessed via the bottom Search tab).
 * Searches Reels, Full/Clip Songs (with inline 15s–45s trimmer), @IDs/People, and Locations.
 */
@Composable
fun UniversalSearchScreen(
    allUsers: List<PublicUserProfile>,
    reels: List<ReelUiItem>,
    posts: List<PostUiItem>,
    savedSongIds: Set<String>,
    profileSongId: String?,
    songClips: Map<String, SongClipSelection>,
    followedCreators: Set<String>,
    onToggleSaveSong: (songId: String, songTitle: String) -> Unit,
    onSetProfileSong: (songId: String, songTitle: String) -> Unit,
    onSaveSongClip: (SongClipSelection, String) -> Unit,
    onToggleFollowCreator: (String) -> Unit,
    onOpenDirectChat: (String) -> Unit,
    onJumpToReels: () -> Unit,
    onShowMessage: (String) -> Unit,
    currentUsername: String = "chatvibe",
    currentDisplayName: String = ""
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val songPlayer = rememberSongPlayerState()

    var query by remember { mutableStateOf("") }
    var activeScope by remember { mutableStateOf(SearchScope.ALL) }
    var remoteSongs by remember { mutableStateOf<List<ReelSong>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    val recentSearches = remember { mutableStateListOf("Arijit Singh", "Mumbai", "Punjabi", "Varanasi", "Lo-Fi") }
    var trimTargetSong by remember { mutableStateOf<ReelSong?>(null) }
    var activeSongDetail by remember { mutableStateOf<ReelSong?>(null) }
    var selectedPlace by remember { mutableStateOf<PlaceLocation?>(null) }
    var showInviteSheet by remember { mutableStateOf(false) }

    // Debounced live song search (full tracks prioritized!)
    LaunchedEffect(query, activeScope) {
        val trimmed = query.trim()
        if (trimmed.length >= 2 && (activeScope == SearchScope.ALL || activeScope == SearchScope.SONGS)) {
            delay(380L)
            isSearchingOnline = true
            val found = runCatching {
                IndianMusicApi.searchIndianSongs(
                    query = trimmed,
                    source = MusicSourceFilter.ALL,
                    limit = 22
                )
            }.getOrDefault(emptyList())
            remoteSongs = found
            isSearchingOnline = false
        } else if (trimmed.isEmpty()) {
            remoteSongs = emptyList()
            isSearchingOnline = false
        }
    }

    // Build unified People / ID index from local accounts + reel & post creators
    val allPeople = remember(allUsers, reels, posts) {
        val map = LinkedHashMap<String, SearchPersonItem>()
        allUsers.forEach { u ->
            val key = u.username.trim().lowercase()
            map[key] = SearchPersonItem(
                key = "user_${u.id}",
                displayName = u.displayName,
                username = u.username,
                bio = u.bio.ifBlank { "ChatVibe member on this device" },
                photoUri = u.photoUri,
                isLocalAccount = true,
                userId = u.id,
                isVerified = false,
                email = u.email
            )
        }
        reels.forEach { r ->
            val uname = r.authorUsername.lowercase()
            if (!map.containsKey(uname)) {
                map[uname] = SearchPersonItem(
                    key = "creator_$uname",
                    displayName = r.authorName,
                    username = r.authorUsername,
                    bio = r.reel.caption.take(56).ifBlank { "Reels Creator" },
                    photoUri = r.authorPhotoUri,
                    isLocalAccount = false,
                    isVerified = !r.isMine
                )
            }
        }
        posts.forEach { p ->
            val uname = p.authorUsername.lowercase()
            if (!map.containsKey(uname)) {
                map[uname] = SearchPersonItem(
                    key = "post_creator_$uname",
                    displayName = p.authorName,
                    username = p.authorUsername,
                    bio = p.post.caption.take(56).ifBlank { "Creator" },
                    photoUri = p.authorPhotoUri,
                    isLocalAccount = false,
                    isVerified = p.isAuto
                )
            }
        }
        map.values.toList()
    }

    val cleanQ = remember(query) { query.trim().lowercase().removePrefix("@") }

    val matchedPeople = remember(allPeople, cleanQ) {
        val list = if (cleanQ.isEmpty()) {
            allPeople
        } else {
            allPeople.filter {
                it.username.lowercase().contains(cleanQ) ||
                    it.displayName.lowercase().contains(cleanQ) ||
                    it.bio.lowercase().contains(cleanQ) ||
                    it.email.lowercase().contains(cleanQ)
            }
        }
        list.sortedByDescending { it.isLocalAccount }
    }

    val matchedReels = remember(reels, cleanQ, selectedPlace) {
        val locKeywords = selectedPlace?.let { listOf(it.name.lowercase(), it.state.lowercase()) + it.keywords }.orEmpty()
        reels.filter { r ->
            when {
                selectedPlace != null -> {
                    val hay = "${r.reel.caption} ${r.reel.musicLabel} ${r.authorName} ${r.authorUsername}".lowercase()
                    locKeywords.any { hay.contains(it) }
                }
                cleanQ.isEmpty() -> true
                else -> r.reel.caption.lowercase().contains(cleanQ) ||
                    r.reel.musicLabel.lowercase().contains(cleanQ) ||
                    r.authorUsername.lowercase().contains(cleanQ) ||
                    r.authorName.lowercase().contains(cleanQ)
            }
        }.take(24)
    }

    val matchedSongs = remember(remoteSongs, cleanQ) {
        val local = SongCatalog.allSongs.filter { s ->
            cleanQ.isEmpty() ||
                s.title.lowercase().contains(cleanQ) ||
                s.artist.lowercase().contains(cleanQ) ||
                s.mood.lowercase().contains(cleanQ)
        }
        val combined = (remoteSongs + local).distinctBy { it.id }
        // Keep full-length tracks on top so users can trim from anywhere inside the song
        combined.sortedByDescending { it.isFullTrack }.take(28)
    }

    val matchedLocations = remember(cleanQ) { LocationCatalog.search(cleanQ) }

    fun submitQuery(raw: String) {
        val t = raw.trim()
        query = t
        selectedPlace = null
        if (t.length >= 2) {
            recentSearches.remove(t)
            recentSearches.add(0, t)
            if (recentSearches.size > 8) recentSearches.removeAt(recentSearches.lastIndex)
        }
        keyboard?.hide()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 14.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Find reels, full songs, @IDs & locations",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))

            // Universal Search Box
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    if (selectedPlace != null) selectedPlace = null
                },
                placeholder = { Text("Search reels, songs, @ID, city...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    when {
                        isSearchingOnline -> CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        query.isNotEmpty() || selectedPlace != null -> IconButton(
                            onClick = {
                                query = ""
                                selectedPlace = null
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { submitQuery(query) }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("universal_search_input")
            )

            // Scope Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(SearchScope.entries, key = { it.name }) { s ->
                    FilterChip(
                        selected = activeScope == s,
                        onClick = { activeScope = s },
                        label = { Text(s.label) },
                        modifier = Modifier.height(48.dp).testTag("search_scope_${s.name.lowercase()}")
                    )
                }
            }

            // Selected Location Filter Banner
            selectedPlace?.let { place ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${place.emoji} ${place.name}, ${place.state}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = place.vibeTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        IconButton(onClick = { selectedPlace = null }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear location")
                        }
                    }
                }
            }

            // Results List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Recent Searches when idle
                if (cleanQ.isEmpty() && selectedPlace == null && activeScope == SearchScope.ALL && recentSearches.isNotEmpty()) {
                    item(key = "recent_header") {
                        Text(
                            text = "Trending & Recent",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(recentSearches, key = { it }) { term ->
                                FilterChip(
                                    selected = false,
                                    onClick = { submitQuery(term) },
                                    label = { Text(term) }
                                )
                            }
                        }
                    }
                }

                // Locations Section
                if ((activeScope == SearchScope.ALL || activeScope == SearchScope.LOCATIONS) && selectedPlace == null && matchedLocations.isNotEmpty()) {
                    item(key = "loc_header") {
                        SearchSectionTitle("Locations", Icons.Rounded.LocationOn, matchedLocations.size)
                    }
                    if (activeScope == SearchScope.ALL && cleanQ.isEmpty()) {
                        item(key = "loc_row") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(matchedLocations.take(10), key = { it.id }) { place ->
                                    LocationChipCard(place = place, onClick = {
                                        selectedPlace = place
                                        query = place.name
                                        scope.launch {
                                            isSearchingOnline = true
                                            remoteSongs = runCatching {
                                                IndianMusicApi.searchIndianSongs(place.name, MusicSourceFilter.ALL, 12)
                                            }.getOrDefault(emptyList())
                                            isSearchingOnline = false
                                        }
                                    })
                                }
                            }
                        }
                    } else {
                        items(matchedLocations.take(if (activeScope == SearchScope.LOCATIONS) 25 else 5), key = { "loc_${it.id}" }) { place ->
                            Surface(
                                onClick = {
                                    selectedPlace = place
                                    query = place.name
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(place.emoji, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${place.name}, ${place.state}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = place.vibeTag,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // IDs / People Section (ALL created accounts shown first, never truncated when searching!)
                if ((activeScope == SearchScope.ALL || activeScope == SearchScope.IDS) && selectedPlace == null) {
                    item(key = "people_header") {
                        SearchSectionTitle("IDs & Members", Icons.Rounded.Person, matchedPeople.size)
                    }
                    if (activeScope == SearchScope.IDS) {
                        item(key = "invite_contacts_banner") {
                            Surface(
                                onClick = { showInviteSheet = true },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                modifier = Modifier.fillMaxWidth().testTag("search_invite_contacts_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.PersonAdd,
                                            contentDescription = "Invite Contacts",
                                            tint = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Invite Contacts to ChatVibe",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Is phone ke sabhi accounts neeche dikhenge. Doosre phone ke doston ko invite bhejein!",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.84f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val visiblePeople = when {
                        activeScope == SearchScope.IDS -> matchedPeople
                        cleanQ.isNotEmpty() -> matchedPeople
                        else -> {
                            val locals = matchedPeople.filter { it.isLocalAccount }
                            val creators = matchedPeople.filterNot { it.isLocalAccount }.take(4)
                            (locals + creators)
                        }
                    }
                    items(visiblePeople, key = { it.key }) { person ->
                        val isFollowing = person.username in followedCreators
                        Surface(
                            onClick = {
                                if (person.isLocalAccount && !person.userId.isNullOrBlank()) {
                                    onOpenDirectChat(person.userId)
                                } else {
                                    onToggleFollowCreator(person.username)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(person.displayName, person.photoUri, size = 46.dp)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = person.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (person.isVerified) {
                                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color(0xFF3897F0), modifier = Modifier.size(15.dp))
                                        }
                                    }
                                    Text(
                                        text = "@${person.username}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = person.bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    onClick = {
                                        if (person.isLocalAccount && !person.userId.isNullOrBlank()) {
                                            onOpenDirectChat(person.userId)
                                        } else {
                                            onToggleFollowCreator(person.username)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (!person.isLocalAccount && isFollowing) MaterialTheme.colorScheme.surfaceVariant
                                    else MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = when {
                                            person.isLocalAccount -> "Message"
                                            isFollowing -> "Following"
                                            else -> "Follow"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (!person.isLocalAccount && isFollowing) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Songs Section (Full Tracks first + Cut 15–45s!)
                if ((activeScope == SearchScope.ALL || activeScope == SearchScope.SONGS) && matchedSongs.isNotEmpty()) {
                    item(key = "songs_header") {
                        SearchSectionTitle("Full Songs & Audio", Icons.Rounded.MusicNote, matchedSongs.size)
                    }
                    items(matchedSongs.take(if (activeScope == SearchScope.SONGS) 28 else 6), key = { "song_${it.id}" }) { song ->
                        val isActive = songPlayer.activeSongId == song.id
                        val isPlaying = isActive && songPlayer.isPlaying
                        val isBuffering = isActive && songPlayer.isBuffering
                        val isSaved = song.id in savedSongIds
                        val isProfile = song.id == profileSongId
                        val clip = songClips[song.id]

                        Surface(
                            onClick = { activeSongDetail = song },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.linearGradient(listOf(Color(song.startColorHex), Color(song.endColorHex))))
                                        .clickable {
                                            if (clip != null) songPlayer.playClip(song, clip.safeStartMs, clip.safeDurationSec, loopClip = true)
                                            else songPlayer.playOrToggle(song)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!song.artworkUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = song.artworkUrl,
                                            contentDescription = song.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(48.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier.size(48.dp).background(Color.Black.copy(alpha = 0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when {
                                            isBuffering -> CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                            isPlaying -> Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = Color.White)
                                            else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color.White)
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = clip?.let { "${song.artist} • ✂ ${it.formatRange()}" }
                                            ?: "${song.artist} • ${song.durationLabel} • ${if (song.isFullTrack) "FULL" else "CLIP"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (clip != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        songPlayer.stop()
                                        trimTargetSong = song
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ContentCut,
                                        contentDescription = "Trim 15-45s",
                                        tint = if (clip != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onSetProfileSong(song.id, song.title) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = "Set profile song",
                                        tint = if (isProfile) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleSaveSong(song.id, song.title) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Save song",
                                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Reels Section
                if ((activeScope == SearchScope.ALL || activeScope == SearchScope.REELS) && matchedReels.isNotEmpty()) {
                    item(key = "reels_header") {
                        SearchSectionTitle("Reels", Icons.Rounded.VideoLibrary, matchedReels.size)
                    }
                    items(matchedReels.take(if (activeScope == SearchScope.REELS) 24 else 6), key = { "reel_${it.reel.id}" }) { reel ->
                        Surface(
                            onClick = {
                                songPlayer.stop()
                                onJumpToReels()
                                onShowMessage("Opening Reels • @${reel.authorUsername}")
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 52.dp, height = 68.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFF1E1B4B)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Watch reel", tint = Color.White)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = reel.reel.caption.ifBlank { "Reel by @${reel.authorUsername}" },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "@${reel.authorUsername} • ${reel.likeCount} likes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "🎵 ${reel.reel.musicLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Friendly Empty State
                if (matchedPeople.isEmpty() && matchedReels.isEmpty() && matchedSongs.isEmpty() && matchedLocations.isEmpty()) {
                    item(key = "empty_search") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("No matches for \"$query\"", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Try searching a song name, @username, email, reel topic, or Indian city.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            androidx.compose.material3.Button(
                                onClick = { showInviteSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Invite Contacts")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInviteSheet) {
        InviteContactsSheet(
            myUsername = currentUsername,
            myDisplayName = currentDisplayName,
            onDismiss = { showInviteSheet = false },
            onShowMessage = onShowMessage
        )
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

    activeSongDetail?.let { song ->
        val matchingReels = remember(reels, song.title) {
            reels.filter { it.reel.musicLabel.contains(song.title, ignoreCase = true) }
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
                trimTargetSong = song
            },
            onSelectReel = {
                activeSongDetail = null
                onJumpToReels()
            },
            initialClip = songClips[song.id],
            onSaveClip = { clip -> onSaveSongClip(clip, song.title) }
        )
    }
}

@Composable
private fun SearchSectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LocationChipCard(place: PlaceLocation, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.width(142.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(place.emoji, style = MaterialTheme.typography.titleLarge)
            Text(
                text = place.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = place.state,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
