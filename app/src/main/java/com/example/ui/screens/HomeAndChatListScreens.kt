package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.ConversationListItem
import com.example.data.model.PremiumSettings
import com.example.data.model.PrivacySettings
import com.example.data.model.PublicUserProfile
import com.example.ui.components.ChatVibeBrandLogo
import com.example.ui.components.InviteContactsSheet
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.components.UserAvatar
import com.example.ui.components.VibeWallpaperBackground
import com.example.ui.components.formatConversationTime
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.ChatVibeFontRegistry
import com.example.ui.theme.LocalChatVibeStyle

enum class HomeTab {
    FEED,
    REELS,
    CHATS,
    SEARCH,
    PROFILE
}

@Composable
fun HomeScreen(
    currentUser: PublicUserProfile?,
    conversations: List<ConversationListItem>,
    allUsers: List<PublicUserProfile>,
    privacySettings: PrivacySettings,
    selectedTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenDirectChat: (String?) -> Unit,
    onCreateGroup: (name: String, desc: String, members: List<String>, photoUri: Uri?) -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenFontStore: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenSetupInfo: () -> Unit,
    premium: PremiumSettings = PremiumSettings(),
    onOpenPremium: () -> Unit = {},
    userNoteText: String = "",
    onUpdateUserNote: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    feedTabContent: @Composable () -> Unit,
    reelsTabContent: @Composable () -> Unit,
    searchTabContent: @Composable () -> Unit,
    profileTabContent: @Composable () -> Unit
) {
    val strings = LocalStrings.current
    var showNewChatDialog by remember { mutableStateOf(false) }
    var showNewGroupDialog by remember { mutableStateOf(false) }
    var showGroupsOnly by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.navigationBars,
            floatingActionButton = {
                if (selectedTab == HomeTab.CHATS) {
                    FloatingActionButton(
                        onClick = {
                            if (showGroupsOnly) showNewGroupDialog = true
                            else showNewChatDialog = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("home_fab")
                    ) {
                        Icon(
                            imageVector = if (showGroupsOnly) Icons.Rounded.GroupAdd else Icons.Rounded.Add,
                            contentDescription = if (showGroupsOnly) strings.newGroup else strings.newChat
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        HomeTab.entries.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            VibeWallpaperBackground(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
                Row(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Spacer(Modifier.height(12.dp))
                            HomeTab.entries.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { onSelectTab(tab) },
                                    icon = { Icon(tabIcon(tab, selected), contentDescription = tabLabel(tab)) },
                                    label = { Text(tabLabel(tab)) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (selectedTab) {
                            HomeTab.CHATS -> ChatListTab(
                                items = conversations.filter { if (showGroupsOnly) it.conversation.isGroup else !it.conversation.isGroup },
                                isGroupTab = showGroupsOnly,
                                onToggleGroupFilter = { showGroupsOnly = it },
                                privacySettings = privacySettings,
                                onOpenChat = onOpenChat,
                                onNewAction = {
                                    if (showGroupsOnly) showNewGroupDialog = true else showNewChatDialog = true
                                },
                                onOpenThemeStore = onOpenThemeStore,
                                onOpenSettings = onOpenSettings,
                                onOpenSetupInfo = onOpenSetupInfo,
                                premium = premium,
                                onOpenPremium = onOpenPremium,
                                currentUser = currentUser,
                                allUsers = allUsers,
                                userNoteText = userNoteText,
                                onUpdateUserNote = onUpdateUserNote,
                                onOpenDirectChat = { uid -> onOpenDirectChat(uid) },
                                onShowMessage = onShowMessage
                            )
                            HomeTab.FEED -> feedTabContent()
                            HomeTab.REELS -> reelsTabContent()
                            HomeTab.SEARCH -> searchTabContent()
                            HomeTab.PROFILE -> profileTabContent()
                        }
                    }
                }
            }
        }
    }

    if (showNewChatDialog) {
        NewChatDialog(
            currentUserId = currentUser?.id,
            users = allUsers.filter { it.id != currentUser?.id },
            onDismiss = { showNewChatDialog = false },
            onOpenSavedNotes = {
                showNewChatDialog = false
                onOpenDirectChat(null)
            },
            onSelectUser = { uid ->
                showNewChatDialog = false
                onOpenDirectChat(uid)
            },
            onCreateGroup = {
                showNewChatDialog = false
                showNewGroupDialog = true
            }
        )
    }

    if (showNewGroupDialog) {
        NewGroupDialog(
            users = allUsers.filter { it.id != currentUser?.id },
            onDismiss = { showNewGroupDialog = false },
            onCreate = { name, desc, memberIds, photoUri ->
                showNewGroupDialog = false
                onCreateGroup(name, desc, memberIds, photoUri)
            }
        )
    }
}

@Composable
private fun ChatListTab(
    items: List<ConversationListItem>,
    isGroupTab: Boolean,
    onToggleGroupFilter: (Boolean) -> Unit,
    privacySettings: PrivacySettings,
    onOpenChat: (String) -> Unit,
    onNewAction: () -> Unit,
    onOpenThemeStore: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSetupInfo: () -> Unit,
    premium: PremiumSettings = PremiumSettings(),
    onOpenPremium: () -> Unit = {},
    currentUser: PublicUserProfile? = null,
    allUsers: List<PublicUserProfile> = emptyList(),
    userNoteText: String = "",
    onUpdateUserNote: (String) -> Unit = {},
    onOpenDirectChat: (String) -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val strings = LocalStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var showInviteSheet by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteDraft by remember(userNoteText) { mutableStateOf(userNoteText) }

    val filtered = remember(items, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) items
        else items.filter {
            it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (isGroupTab) {
                    Text(
                        text = strings.tabGroups,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    ChatVibeBrandLogo(
                        title = strings.appName,
                        premium = premium,
                        iconSize = 32.dp,
                        onClick = onOpenPremium
                    )
                }
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { showInviteSheet = true }, modifier = Modifier.testTag("home_invite_button")) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = "Invite friends", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onOpenPremium, modifier = Modifier.testTag("home_premium_button")) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = "ChatVibe Premium", tint = Color(0xFFFFB300))
                }
                IconButton(onClick = onOpenThemeStore, modifier = Modifier.testTag("home_theme_button")) {
                    Icon(Icons.Rounded.Palette, contentDescription = strings.themeStore, tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("home_settings_button")) {
                    Icon(Icons.Rounded.Settings, contentDescription = strings.settings, tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        // Instagram-style Notes & Active Members tray
        if (!isGroupTab) {
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 6.dp)
            ) {
                item(key = "my_note_tile") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clickable {
                                noteDraft = userNoteText
                                showNoteDialog = true
                            }
                            .testTag("chat_my_note_tile")
                    ) {
                        Box(contentAlignment = Alignment.TopCenter) {
                            Box(modifier = Modifier.padding(top = 14.dp)) {
                                UserAvatar(
                                    name = currentUser?.displayName ?: "You",
                                    photoUri = currentUser?.photoUri,
                                    size = 54.dp,
                                    showOnlineBadge = false
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shadowElevation = 2.dp
                            ) {
                                Text(
                                    text = userNoteText.ifBlank { "Note..." },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Your note",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
                items(allUsers.filter { it.id != currentUser?.id }.take(12), key = { "active_${it.id}" }) { u ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(68.dp).clickable { onOpenDirectChat(u.id) }
                    ) {
                        Box(modifier = Modifier.padding(top = 14.dp)) {
                            UserAvatar(u.displayName, u.photoUri, size = 54.dp, showOnlineBadge = true)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = u.displayName.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        LocalModeNoticeBanner(onClick = onOpenSetupInfo)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.searchChats) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().testTag("chat_search_input")
        )

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !isGroupTab,
                onClick = { onToggleGroupFilter(false) },
                leadingIcon = { Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.tabChats) },
                modifier = Modifier.height(48.dp).testTag("filter_direct_chats")
            )
            FilterChip(
                selected = isGroupTab,
                onClick = { onToggleGroupFilter(true) },
                leadingIcon = { Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.tabGroups) },
                modifier = Modifier.height(48.dp).testTag("filter_group_chats")
            )
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).widthIn(max = 320.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isGroupTab) Icons.Rounded.Groups else Icons.Rounded.ChatBubbleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (isGroupTab) strings.emptyGroupsTitle else strings.emptyChatsTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isGroupTab) strings.emptyGroupsDesc else strings.emptyChatsDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(onClick = onNewAction, shape = RoundedCornerShape(16.dp)) {
                            Icon(
                                if (isGroupTab) Icons.Rounded.GroupAdd else Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (isGroupTab) strings.newGroup else strings.newChat)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.conversation.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(item.conversation.id) }
                            .testTag("chat_item_${item.conversation.id}"),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                name = item.title,
                                photoUri = item.avatarUri,
                                size = 50.dp,
                                isGroup = item.conversation.isGroup,
                                isOnline = item.otherUser?.isOnline == true,
                                showOnlineBadge = privacySettings.showOnlineStatus && item.otherUser != null && !item.isBlocked
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.isBlocked) {
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.Rounded.Block, contentDescription = "Blocked", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    Text(
                                        text = formatConversationTime(item.conversation.lastMessageTimestampMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = item.subtitle.ifBlank {
                                        if (item.conversation.isGroup) "${item.memberCount} ${strings.groupMembers}"
                                        else strings.emptyMessagesTitle
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInviteSheet) {
        InviteContactsSheet(
            myUsername = currentUser?.username.orEmpty().ifBlank { "chatvibe" },
            myDisplayName = currentUser?.displayName.orEmpty(),
            onDismiss = { showInviteSheet = false },
            onShowMessage = onShowMessage
        )
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a Note") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it.take(60) },
                    placeholder = { Text("Abhi kya mood hai? (max 60 chars)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("chat_note_input")
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateUserNote(noteDraft)
                    showNoteDialog = false
                }) {
                    Text("Save Note")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onUpdateUserNote("")
                    showNoteDialog = false
                }) {
                    Text("Clear")
                }
            }
        )
    }
}

@Composable
private fun CustomizeHubTab(
    onOpenThemeStore: () -> Unit,
    onOpenFontStore: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    val strings = LocalStrings.current
    val style = LocalChatVibeStyle.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.tabCustomize,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${style.themeSpec.nameEn} • ${style.bubbleShape.labelEn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenThemeStore).testTag("open_theme_store_card"),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(style.themeSpec.primary, style.themeSpec.secondary)
                            )
                        )
                        .padding(22.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = strings.themeStore, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.themeStore, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(strings.themeStoreSubtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenFontStore).testTag("open_font_store_card"),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                tonalElevation = 2.dp
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.TextFields, contentDescription = strings.fontStore, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.fontStore, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(strings.fontStoreSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${ChatVibeFontRegistry.fonts.size} Fonts • ${(style.fontSizeScale * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenPrivacy).testTag("hub_privacy_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Rounded.Shield, contentDescription = strings.privacySecurity, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(10.dp))
                        Text(strings.privacySecurity, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f).clickable(onClick = onOpenSettings).testTag("hub_settings_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Rounded.Settings, contentDescription = strings.settings, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(10.dp))
                        Text(strings.settings, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
private fun NewChatDialog(
    currentUserId: String?,
    users: List<PublicUserProfile>,
    onDismiss: () -> Unit,
    onOpenSavedNotes: () -> Unit,
    onSelectUser: (String) -> Unit,
    onCreateGroup: () -> Unit
) {
    val strings = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.newChat) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSavedNotes),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(strings.savedNotes, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(strings.savedNotesDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onCreateGroup),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text(strings.newGroup, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                if (users.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    users.filter { it.id != currentUserId }.forEach { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectUser(user.id) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(user.displayName, user.photoUri, size = 38.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(user.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("@${user.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun NewGroupDialog(
    users: List<PublicUserProfile>,
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, memberIds: List<String>, photoUri: Uri?) -> Unit
) {
    val strings = LocalStrings.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.newGroup) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .clickable {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(model = photoUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.groupName) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text(strings.groupDescription) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (users.isNotEmpty()) {
                    Text(strings.groupMembers, style = MaterialTheme.typography.labelLarge)
                    users.forEach { user ->
                        val checked = user.id in selectedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedIds.remove(user.id) else selectedIds.add(user.id)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedIds.add(user.id) else selectedIds.remove(user.id)
                                }
                            )
                            Text("${user.displayName} (@${user.username})", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, desc, selectedIds.toList(), photoUri) },
                enabled = name.trim().length >= 2
            ) {
                Text(strings.createGroupBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

private fun tabIcon(tab: HomeTab, selected: Boolean) = when (tab) {
    HomeTab.CHATS -> if (selected) Icons.Rounded.ChatBubble else Icons.Rounded.ChatBubbleOutline
    HomeTab.FEED -> if (selected) Icons.Rounded.DynamicFeed else Icons.Outlined.DynamicFeed
    HomeTab.REELS -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
    HomeTab.SEARCH -> Icons.Rounded.Search
    HomeTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Rounded.PersonOutline
}

@Composable
private fun tabLabel(tab: HomeTab): String {
    val s = LocalStrings.current
    return when (tab) {
        HomeTab.CHATS -> s.tabChats
        HomeTab.FEED -> "Feed"
        HomeTab.REELS -> s.tabReels
        HomeTab.SEARCH -> "Search"
        HomeTab.PROFILE -> s.tabProfile
    }
}
