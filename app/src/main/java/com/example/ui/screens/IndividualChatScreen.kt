package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.ConversationEntity
import com.example.data.model.ConversationMemberEntity
import com.example.data.model.MessageType
import com.example.data.model.MessageUiItem
import com.example.data.model.PrivacySettings
import com.example.data.model.PublicUserProfile
import com.example.ui.components.ChatMessageBubble
import com.example.ui.components.ChatVibeMediaAssets
import com.example.ui.components.KeyboardFontRegistry
import com.example.ui.components.UserAvatar
import com.example.ui.components.VibeWallpaperBackground
import com.example.ui.components.VoiceNoteRecorder
import com.example.ui.components.formatAudioDuration
import com.example.ui.components.formatConversationTime
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.LocalChatVibeStyle
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndividualChatScreen(
    conversationId: String,
    currentUserId: String,
    conversation: ConversationEntity?,
    members: List<Pair<ConversationMemberEntity, PublicUserProfile>>,
    allUsers: List<PublicUserProfile>,
    messages: List<MessageUiItem>,
    isBlocked: Boolean,
    privacySettings: PrivacySettings,
    keyboardFontStyleId: String,
    onSelectKeyboardFont: (String) -> Unit,
    onStartVoiceCall: () -> Unit,
    onStartVideoCall: () -> Unit,
    onBack: () -> Unit,
    onMarkRead: () -> Unit,
    onTypingChange: (Boolean) -> Unit,
    onSendMessage: (
        type: MessageType,
        text: String,
        mediaUri: Uri?,
        localPath: String?,
        audioDurationMs: Long,
        stickerLabel: String?,
        replyTo: MessageUiItem?
    ) -> Unit,
    onEditMessage: (messageId: String, newText: String) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit,
    onToggleReaction: (messageId: String, emoji: String) -> Unit,
    onBlockUser: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onReportUser: (targetId: String, reason: String, details: String) -> Unit,
    onAddGroupMember: (String) -> Unit,
    onRemoveGroupMember: (String) -> Unit,
    onDeleteConversation: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val isGroup = conversation?.isGroup == true
    val otherMember = remember(members, currentUserId, isGroup) {
        if (isGroup) null else members.firstOrNull { it.second.id != currentUserId }
    }
    val title = when {
        isGroup -> conversation?.groupName?.takeIf { it.isNotBlank() } ?: "Group Chat"
        otherMember != null -> otherMember.second.displayName
        else -> strings.savedNotes
    }

    val isOtherTyping = remember(members, currentUserId, privacySettings.typingIndicatorEnabled) {
        if (!privacySettings.typingIndicatorEnabled) false
        else members.any { it.first.userId != currentUserId && it.first.typingUntilMs > System.currentTimeMillis() }
    }

    var inputText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<MessageUiItem?>(null) }
    var editingTarget by remember { mutableStateOf<MessageUiItem?>(null) }
    var selectedMessage by remember { mutableStateOf<MessageUiItem?>(null) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showMenu by remember { mutableStateOf(false) }
    var showEmojiDrawer by remember { mutableStateOf(false) }
    var showKeyboardFontStrip by remember { mutableStateOf(false) }
    var emojiTabIndex by remember { mutableIntStateOf(0) }
    var showGroupSheet by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    val activeKeyboardFont = remember(keyboardFontStyleId) { KeyboardFontRegistry.byId(keyboardFontStyleId) }
    val chatFontFamily = LocalChatVibeStyle.current.fontFamily

    val recorder = remember { VoiceNoteRecorder(context.applicationContext) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingElapsedMs by remember { mutableLongStateOf(0L) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onSendMessage(MessageType.IMAGE, "", uri, null, 0L, null, replyTarget)
            replyTarget = null
        }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onSendMessage(MessageType.VIDEO, "Video clip", uri, null, 0L, null, replyTarget)
            replyTarget = null
        }
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            recorder.startRecording().onSuccess {
                isRecording = true
                recordingElapsedMs = 0L
            }.onFailure {
                onShowMessage("Unable to start audio recording.")
            }
        } else {
            onShowMessage(strings.micPermissionNeeded)
        }
    }

    DisposableEffect(Unit) {
        onDispose { if (isRecording) recorder.cancelRecording() }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(250)
            recordingElapsedMs += 250
        }
    }

    LaunchedEffect(messages.size) {
        onMarkRead()
        if (messages.isNotEmpty() && searchQuery.isBlank()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LaunchedEffect(inputText) {
        if (inputText.isNotEmpty()) {
            onTypingChange(true)
            delay(2200)
            onTypingChange(false)
        } else {
            onTypingChange(false)
        }
    }

    val visibleMessages = remember(messages, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) messages
        else messages.filter { !it.message.isDeleted && it.message.textContent.lowercase().contains(q) }
    }

    BackHandler(onBack = onBack)

    VibeWallpaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        ) {
            // Top bar
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 2.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        UserAvatar(
                            name = title,
                            photoUri = if (isGroup) conversation?.groupPhotoUri else otherMember?.second?.photoUri,
                            size = 40.dp,
                            isGroup = isGroup,
                            isOnline = otherMember?.second?.isOnline == true,
                            showOnlineBadge = privacySettings.showOnlineStatus && otherMember != null && !isBlocked
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { if (isGroup) showGroupSheet = true }
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = when {
                                isOtherTyping -> strings.typing
                                isGroup -> "${members.size} ${strings.groupMembers}"
                                otherMember == null -> strings.savedNotesDesc
                                isBlocked -> strings.blockUser
                                privacySettings.showOnlineStatus && otherMember.second.isOnline -> strings.online
                                privacySettings.showLastSeen -> formatConversationTime(otherMember.second.lastSeenMs)
                                else -> strings.appName
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOtherTyping) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onStartVoiceCall,
                            enabled = !isBlocked,
                            modifier = Modifier.testTag("chat_voice_call_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = strings.voiceCall)
                        }
                        IconButton(
                            onClick = onStartVideoCall,
                            enabled = !isBlocked,
                            modifier = Modifier.testTag("chat_video_call_button")
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = strings.videoCall)
                        }
                        IconButton(onClick = { showSearchBar = !showSearchBar; if (!showSearchBar) searchQuery = "" }) {
                            Icon(Icons.Rounded.Search, contentDescription = strings.searchMessages)
                        }
                        if (isGroup) {
                            IconButton(onClick = { showGroupSheet = true }) {
                                Icon(Icons.Rounded.Group, contentDescription = strings.groupMembers)
                            }
                        }
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Menu")
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                if (otherMember != null) {
                                    DropdownMenuItem(
                                        text = { Text(if (isBlocked) strings.unblock else strings.blockUser) },
                                        leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            if (isBlocked) onUnblockUser(otherMember.second.id)
                                            else onBlockUser(otherMember.second.id)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(strings.reportUser) },
                                        leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            showReportDialog = true
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(strings.deleteMessage) },
                                    leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        onDeleteConversation()
                                    }
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(strings.searchMessages) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { searchQuery = ""; showSearchBar = false }) {
                                    Icon(Icons.Rounded.Close, contentDescription = strings.close)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Messages list
            if (visibleMessages.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("👋", fontSize = 36.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(strings.emptyMessagesTitle, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                strings.emptyMessagesDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(visibleMessages, key = { it.message.id }) { item ->
                        ChatMessageBubble(
                            item = item,
                            isGroup = isGroup,
                            showReadReceipts = privacySettings.readReceipts,
                            onLongOrTap = { if (!item.message.isDeleted) selectedMessage = item },
                            onReactQuick = { emoji -> onToggleReaction(item.message.id, emoji) }
                        )
                    }
                }
            }

            // Blocked banner
            if (isBlocked && otherMember != null) {
                Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.blockedBanner, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onUnblockUser(otherMember.second.id) }) {
                            Text(strings.unblock)
                        }
                    }
                }
            }

            // Reply / Edit Banner
            AnimatedVisibility(visible = replyTarget != null || editingTarget != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (editingTarget != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (editingTarget != null) strings.editMessage else "${strings.reply}: ${replyTarget?.senderName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = editingTarget?.message?.textContent ?: replyTarget?.message?.textContent.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = {
                            replyTarget = null
                            editingTarget = null
                            inputText = ""
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                        }
                    }
                }
            }

            // Emoji & Sticker Drawer
            AnimatedVisibility(visible = showEmojiDrawer) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    modifier = Modifier.fillMaxWidth().height(230.dp)
                ) {
                    Column {
                        TabRow(selectedTabIndex = emojiTabIndex) {
                            Tab(selected = emojiTabIndex == 0, onClick = { emojiTabIndex = 0 }, text = { Text(strings.emojis) })
                            Tab(selected = emojiTabIndex == 1, onClick = { emojiTabIndex = 1 }, text = { Text(strings.stickers) })
                        }
                        if (emojiTabIndex == 0) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(8),
                                contentPadding = PaddingValues(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(ChatVibeMediaAssets.emojiGrid) { emoji ->
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable { inputText += emoji },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(emoji, fontSize = 24.sp)
                                    }
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                contentPadding = PaddingValues(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(ChatVibeMediaAssets.stickers) { sticker ->
                                    Box(
                                        modifier = Modifier
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable {
                                                onSendMessage(MessageType.STICKER, "", null, null, 0L, sticker, replyTarget)
                                                replyTarget = null
                                                showEmojiDrawer = false
                                            }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(sticker, fontSize = 28.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Keyboard Font Strip
            AnimatedVisibility(visible = showKeyboardFontStrip && !isBlocked) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        val previewSample = inputText.trim().take(12).ifEmpty { "ChatVibe" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.keyboardFont,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${activeKeyboardFont.name} • ${KeyboardFontRegistry.apply(previewSample, keyboardFontStyleId)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(KeyboardFontRegistry.allStyles, key = { it.id }) { styleOption ->
                                val isSelected = styleOption.id == keyboardFontStyleId
                                val chipPreview = remember(previewSample, styleOption.id) {
                                    styleOption.transform(previewSample.take(10))
                                }
                                Surface(
                                    onClick = { onSelectKeyboardFont(styleOption.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("kb_font_${styleOption.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = chipPreview,
                                            fontSize = 13.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = styleOption.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 4.dp
            ) {
                if (isRecording) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            recorder.cancelRecording()
                            isRecording = false
                        }) {
                            Icon(Icons.Rounded.Delete, contentDescription = strings.cancel, tint = MaterialTheme.colorScheme.error)
                        }
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${strings.recording} ${formatAudioDuration(recordingElapsedMs)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val res = recorder.stopRecording()
                                isRecording = false
                                if (res != null) {
                                    onSendMessage(MessageType.VOICE, "", null, res.first.absolutePath, res.second, null, replyTarget)
                                    replyTarget = null
                                }
                            },
                            shape = CircleShape
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = strings.send)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.send)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            showEmojiDrawer = !showEmojiDrawer
                            if (showEmojiDrawer) showKeyboardFontStrip = false
                        }) {
                            Icon(Icons.Rounded.SentimentSatisfied, contentDescription = strings.emojis)
                        }
                        IconButton(
                            enabled = !isBlocked,
                            onClick = {
                                showKeyboardFontStrip = !showKeyboardFontStrip
                                if (showKeyboardFontStrip) showEmojiDrawer = false
                            },
                            modifier = Modifier.testTag("toggle_keyboard_font_button")
                        ) {
                            Icon(
                                Icons.Rounded.TextFormat,
                                contentDescription = strings.keyboardFont,
                                tint = if (showKeyboardFontStrip || keyboardFontStyleId != "normal") {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = chatFontFamily),
                            placeholder = {
                                Text(
                                    if (keyboardFontStyleId != "normal") {
                                        "${activeKeyboardFont.name} • ${strings.typeMessage}"
                                    } else {
                                        strings.typeMessage
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            maxLines = 4,
                            enabled = !isBlocked,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        if (inputText.isBlank()) {
                            IconButton(
                                enabled = !isBlocked,
                                onClick = {
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = strings.photos)
                            }
                            IconButton(
                                enabled = !isBlocked,
                                onClick = {
                                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                }
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = strings.videos)
                            }
                            IconButton(
                                enabled = !isBlocked,
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        recorder.startRecording().onSuccess {
                                            isRecording = true
                                            recordingElapsedMs = 0L
                                        }.onFailure { onShowMessage("Could not access microphone.") }
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = strings.voiceHoldTip, tint = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                enabled = !isBlocked,
                                onClick = {
                                    val text = inputText.trim()
                                    if (text.isNotEmpty()) {
                                        val styledText = KeyboardFontRegistry.apply(text, keyboardFontStyleId)
                                        if (editingTarget != null) {
                                            onEditMessage(editingTarget!!.message.id, styledText)
                                            editingTarget = null
                                        } else {
                                            onSendMessage(MessageType.TEXT, styledText, null, null, 0L, null, replyTarget)
                                            replyTarget = null
                                        }
                                        inputText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("chat_send_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = strings.send,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Message Action & Reaction Sheet
    selectedMessage?.let { item ->
        ModalBottomSheet(onDismissRequest = { selectedMessage = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ChatVibeMediaAssets.quickEmojis.take(6).forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    onToggleReaction(item.message.id, emoji)
                                    selectedMessage = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 24.sp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                MessageActionRow(Icons.AutoMirrored.Rounded.Reply, strings.reply) {
                    replyTarget = item
                    editingTarget = null
                    selectedMessage = null
                }
                if (item.message.type == MessageType.TEXT.name) {
                    MessageActionRow(Icons.Rounded.ContentCopy, strings.copyText) {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("ChatVibe", item.message.textContent))
                        onShowMessage("Copied")
                        selectedMessage = null
                    }
                }
                if (item.isMine && item.message.type == MessageType.TEXT.name) {
                    MessageActionRow(Icons.Rounded.Edit, strings.editMessage) {
                        editingTarget = item
                        replyTarget = null
                        inputText = item.message.textContent
                        selectedMessage = null
                    }
                }
                if (item.isMine) {
                    MessageActionRow(Icons.Rounded.Delete, strings.deleteMessage, MaterialTheme.colorScheme.error) {
                        onDeleteMessage(item.message.id)
                        selectedMessage = null
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // Group Member Management Sheet
    if (showGroupSheet && isGroup) {
        val currentMemberIds = members.map { it.second.id }.toSet()
        val addableUsers = allUsers.filter { it.id !in currentMemberIds }
        ModalBottomSheet(onDismissRequest = { showGroupSheet = false }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (!conversation?.groupDescription.isNullOrBlank()) {
                    Text(conversation!!.groupDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(14.dp))
                Text("${strings.groupMembers} (${members.size})", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                members.forEach { (meta, profile) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(profile.displayName, profile.photoUri, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${profile.displayName} ${if (meta.role == "ADMIN") "• Admin" else ""}", style = MaterialTheme.typography.titleSmall)
                            Text("@${profile.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (profile.id != currentUserId) {
                            IconButton(onClick = { onRemoveGroupMember(profile.id) }) {
                                Icon(Icons.Rounded.PersonRemove, contentDescription = strings.removeMember, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                if (addableUsers.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(strings.addMember, style = MaterialTheme.typography.labelLarge)
                    addableUsers.forEach { user ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(user.displayName, user.photoUri, size = 34.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(user.displayName, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                            IconButton(onClick = { onAddGroupMember(user.id) }) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = strings.addMember, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // Report User Dialog
    if (showReportDialog && otherMember != null) {
        val reasons = listOf("Spam or scam", "Harassment", "Impersonation", "Inappropriate content")
        var selectedReason by remember { mutableStateOf(reasons.first()) }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text(strings.reportUser) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    reasons.forEach { reason ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedReason = reason },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedReason == reason, onClick = { selectedReason = reason })
                            Text(reason, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Details (optional)") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReportUser(otherMember.second.id, selectedReason, details)
                    showReportDialog = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun MessageActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = tint)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.titleSmall, color = tint)
    }
}
