package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChatVibeDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.model.AppLanguage
import com.example.data.model.ChatCustomizationPrefs
import com.example.data.model.ConversationEntity
import com.example.data.model.ConversationListItem
import com.example.data.model.ConversationMemberEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.MessageUiItem
import com.example.data.model.NotificationSettings
import com.example.data.model.PostUiItem
import com.example.data.model.PrivacySettings
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelCommentUiItem
import com.example.data.model.ReelUiItem
import com.example.data.model.StoryUiItem
import com.example.data.model.UserReportEntity
import com.example.data.reels.AutoReelsCatalog
import com.example.data.repository.ChatRepository
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ChatVibeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ChatVibeDatabase.getInstance(application)
    private val prefsRepo = PreferencesRepository(application)
    val chatRepo = ChatRepository(database.chatVibeDao(), application)

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    val appLanguage: StateFlow<AppLanguage> = prefsRepo.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.EN)

    val customization: StateFlow<ChatCustomizationPrefs> = prefsRepo.customization
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ChatCustomizationPrefs())

    val privacySettings: StateFlow<PrivacySettings> = prefsRepo.privacySettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PrivacySettings())

    val notificationSettings: StateFlow<NotificationSettings> = prefsRepo.notificationSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), NotificationSettings())

    val currentUserId: StateFlow<String?> = prefsRepo.currentUserId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val currentUser: StateFlow<PublicUserProfile?> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(null) else chatRepo.observeCurrentUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allAccounts: StateFlow<List<PublicUserProfile>> = chatRepo.observeAccountsForSwitcher()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val conversations: StateFlow<List<ConversationListItem>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeConversationsForUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val blockedUsers: StateFlow<List<PublicUserProfile>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeBlockedProfiles(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val submittedReports: StateFlow<List<UserReportEntity>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeReports(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _autoReelBatches = MutableStateFlow(1)

    val reels: StateFlow<List<ReelUiItem>> = combine(currentUserId, _autoReelBatches, appLanguage) { uid, batches, lang ->
        Triple(uid, batches, lang == AppLanguage.HI)
    }.flatMapLatest { (uid, batches, isHindi) ->
        chatRepo.observeReels(uid.orEmpty(), autoBatchCount = batches, isHindi = isHindi)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun loadMoreReels() {
        _autoReelBatches.value = (_autoReelBatches.value + 1).coerceAtMost(50)
    }

    val savedReelIds: StateFlow<Set<String>> = prefsRepo.savedReelIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val followedCreators: StateFlow<Set<String>> = prefsRepo.followedCreators
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val reelPlaybackSpeed: StateFlow<Float> = prefsRepo.reelPlaybackSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 1.0f)

    val reelAutoScroll: StateFlow<Boolean> = prefsRepo.reelAutoScroll
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    fun toggleSaveReel(reelId: String, savedToast: String, unsavedToast: String) {
        viewModelScope.launch {
            val saved = prefsRepo.toggleSavedReel(reelId)
            _toastMessage.tryEmit(if (saved) savedToast else unsavedToast)
        }
    }

    fun toggleFollowCreator(username: String, followedToast: String, unfollowedToast: String) {
        viewModelScope.launch {
            val following = prefsRepo.toggleFollowCreator(username)
            _toastMessage.tryEmit(if (following) followedToast else unfollowedToast)
        }
    }

    fun setReelPlaybackSpeed(speed: Float) {
        viewModelScope.launch { prefsRepo.setReelPlaybackSpeed(speed) }
    }

    fun setReelAutoScroll(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setReelAutoScroll(enabled) }
    }

    val posts: StateFlow<List<PostUiItem>> = combine(currentUserId, appLanguage) { uid, lang ->
        uid to (lang == AppLanguage.HI)
    }.flatMapLatest { (uid, isHindi) ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observePosts(uid, isHindi)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val stories: StateFlow<List<StoryUiItem>> = combine(currentUserId, appLanguage) { uid, lang ->
        uid to (lang == AppLanguage.HI)
    }.flatMapLatest { (uid, isHindi) ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeStories(uid, isHindi)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val savedPostIds: StateFlow<Set<String>> = prefsRepo.savedPostIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val seenStoryIds: StateFlow<Set<String>> = prefsRepo.seenStoryIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val savedSongIds: StateFlow<Set<String>> = prefsRepo.savedSongIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val profileSongId: StateFlow<String?> = prefsRepo.profileSongId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val profileWebsite: StateFlow<String> = prefsRepo.profileWebsite
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    fun toggleSavePost(postId: String) {
        viewModelScope.launch {
            val saved = prefsRepo.toggleSavedPost(postId)
            _toastMessage.tryEmit(if (saved) "Post saved" else "Removed from saved posts")
        }
    }

    fun markStorySeen(storyId: String) {
        viewModelScope.launch { prefsRepo.markStorySeen(storyId) }
    }

    fun createStory(imageUri: Uri, caption: String, songId: String?, onDone: () -> Unit = {}) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = chatRepo.createStory(uid, imageUri, caption, songId)
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.tryEmit("Story shared for 24h!")
                onDone()
            }.onFailure { err ->
                _toastMessage.tryEmit(err.message ?: "Failed to post story")
            }
        }
    }

    fun deleteStory(storyId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.deleteOwnStory(storyId, uid)
                .onSuccess { _toastMessage.tryEmit("Story deleted") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to delete story") }
        }
    }

    fun toggleSaveSong(songId: String, songTitle: String) {
        viewModelScope.launch {
            val saved = prefsRepo.toggleSavedSong(songId)
            _toastMessage.tryEmit(if (saved) "Saved \"$songTitle\" to Songs" else "Removed \"$songTitle\"")
        }
    }

    fun setProfileSong(songId: String?, songTitle: String? = null) {
        viewModelScope.launch {
            prefsRepo.setProfileSongId(songId)
            _toastMessage.tryEmit(
                if (songId.isNullOrBlank()) "Profile song removed"
                else "Profile song set: ${songTitle.orEmpty()}"
            )
        }
    }

    fun setProfileWebsite(website: String) {
        viewModelScope.launch { prefsRepo.setProfileWebsite(website) }
    }

    fun createPost(
        imageUri: Uri,
        caption: String,
        songId: String?,
        onDone: () -> Unit = {}
    ) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = chatRepo.createPost(uid, imageUri, caption, songId)
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.tryEmit("Post shared to your profile!")
                onDone()
            }.onFailure { err ->
                _toastMessage.tryEmit(err.message ?: "Failed to create post")
            }
        }
    }

    fun deletePost(postId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.deleteOwnPost(postId, uid)
                .onSuccess { _toastMessage.tryEmit("Post deleted") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to delete post") }
        }
    }

    fun togglePostLike(postId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { chatRepo.togglePostLike(postId, uid) }
    }

    fun unlockWithPin(pin: String): Boolean {
        val hash = privacySettings.value.appLockPinHash ?: return true
        val ok = PasswordHasher.hashPin(pin) == hash
        if (ok) _isUnlocked.value = true
        return ok
    }

    fun setAppLockPin(enabled: Boolean, pin: String?) {
        viewModelScope.launch {
            val current = privacySettings.value
            val updated = if (!enabled) {
                _isUnlocked.value = true
                current.copy(appLockEnabled = false, appLockPinHash = null)
            } else if (!pin.isNullOrBlank() && pin.length == 4) {
                _isUnlocked.value = true
                current.copy(appLockEnabled = true, appLockPinHash = PasswordHasher.hashPin(pin))
            } else {
                current
            }
            prefsRepo.updatePrivacy(updated)
            _toastMessage.tryEmit(if (enabled) "App Lock PIN enabled" else "App Lock disabled")
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun saveCustomization(prefs: ChatCustomizationPrefs, toast: String? = null) {
        viewModelScope.launch {
            prefsRepo.saveCustomization(prefs)
            if (toast != null) _toastMessage.tryEmit(toast)
        }
    }

    fun resetThemeToDefault(toast: String) {
        viewModelScope.launch {
            prefsRepo.resetThemeToDefault()
            _toastMessage.tryEmit(toast)
        }
    }

    fun setKeyboardFontStyle(styleId: String, toast: String? = null) {
        viewModelScope.launch {
            val updated = customization.value.copy(keyboardFontStyleId = styleId)
            prefsRepo.saveCustomization(updated)
            if (toast != null) _toastMessage.tryEmit(toast)
        }
    }

    fun updatePrivacy(settings: PrivacySettings) {
        viewModelScope.launch { prefsRepo.updatePrivacy(settings) }
    }

    fun updateNotifications(settings: NotificationSettings) {
        viewModelScope.launch { prefsRepo.updateNotifications(settings) }
    }

    fun emitToast(message: String) {
        _toastMessage.tryEmit(message)
    }

    suspend fun checkUsernameAvailable(username: String): Boolean =
        chatRepo.isUsernameAvailable(username)

    fun register(
        email: String,
        username: String,
        displayName: String,
        bio: String,
        password: String,
        photoUri: Uri?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = chatRepo.registerUser(email, username, displayName, bio, password, photoUri)
            _isBusy.value = false
            result.onSuccess { profile ->
                prefsRepo.setCurrentUserId(profile.id)
                prefsRepo.setOnboardingSeen(true)
                _isUnlocked.value = true
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "Registration failed.")
            }
        }
    }

    fun login(
        emailOrUsername: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = chatRepo.loginUser(emailOrUsername, password)
            _isBusy.value = false
            result.onSuccess { profile ->
                prefsRepo.setCurrentUserId(profile.id)
                prefsRepo.setOnboardingSeen(true)
                _isUnlocked.value = true
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "Login failed.")
            }
        }
    }

    fun resetPassword(email: String, newPassword: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = chatRepo.resetPasswordLocal(email, newPassword)
            _isBusy.value = false
            result.onSuccess {
                _toastMessage.tryEmit("Password updated successfully!")
                onSuccess()
            }.onFailure { err ->
                onError(err.message ?: "Unable to reset password.")
            }
        }
    }

    fun switchAccount(userId: String) {
        viewModelScope.launch {
            val prev = currentUserId.value
            if (prev != null) chatRepo.setUserPresence(prev, false)
            chatRepo.setUserPresence(userId, true)
            prefsRepo.setCurrentUserId(userId)
            _toastMessage.tryEmit("Switched local account")
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            val uid = currentUserId.value
            if (uid != null) chatRepo.setUserPresence(uid, false)
            prefsRepo.setCurrentUserId(null)
            _isUnlocked.value = false
            onDone()
        }
    }

    fun updateProfile(displayName: String, bio: String, newPhotoUri: Uri?, onDone: () -> Unit = {}) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val res = chatRepo.updateProfile(user.id, displayName, bio, newPhotoUri, user.photoUri)
            res.onSuccess {
                _toastMessage.tryEmit("Profile updated")
                onDone()
            }.onFailure {
                _toastMessage.tryEmit(it.message ?: "Could not update profile")
            }
        }
    }

    fun openDirectChat(targetUserId: String?, onReady: (String) -> Unit) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.openOrCreateDirectChat(uid, targetUserId)
            res.onSuccess(onReady)
                .onFailure { _toastMessage.tryEmit(it.message ?: "Unable to open chat") }
        }
    }

    fun createGroup(
        name: String,
        description: String,
        memberIds: List<String>,
        photoUri: Uri?,
        onReady: (String) -> Unit
    ) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.createGroupChat(uid, name, description, memberIds, photoUri)
            res.onSuccess(onReady)
                .onFailure { _toastMessage.tryEmit(it.message ?: "Unable to create group") }
        }
    }

    fun updateGroup(conversationId: String, name: String, description: String, newPhotoUri: Uri?, currentPhoto: String?) {
        viewModelScope.launch {
            val res = chatRepo.updateGroupDetails(conversationId, name, description, newPhotoUri, currentPhoto)
            res.onSuccess { _toastMessage.tryEmit("Group updated") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to update group") }
        }
    }

    fun addGroupMember(conversationId: String, userId: String) {
        viewModelScope.launch {
            chatRepo.addGroupMember(conversationId, userId)
            _toastMessage.tryEmit("Member added")
        }
    }

    fun removeGroupMember(conversationId: String, userId: String) {
        viewModelScope.launch {
            chatRepo.removeGroupMember(conversationId, userId)
            _toastMessage.tryEmit("Member removed")
        }
    }

    fun observeConversation(conversationId: String): Flow<ConversationEntity?> =
        chatRepo.observeConversation(conversationId)

    fun observeConversationMembers(conversationId: String): Flow<List<Pair<ConversationMemberEntity, PublicUserProfile>>> =
        chatRepo.observeConversationMembers(conversationId)

    fun observeMessages(conversationId: String): Flow<List<MessageUiItem>> {
        val uid = currentUserId.value ?: return flowOf(emptyList())
        return chatRepo.observeMessagesForConversation(conversationId, uid)
    }

    fun observeIsConversationBlocked(conversationId: String): Flow<Boolean> =
        combine(
            chatRepo.observeConversationMembers(conversationId),
            blockedUsers,
            currentUserId
        ) { members, blocked, uid ->
            if (uid == null) return@combine false
            val other = members.firstOrNull { it.second.id != uid }?.second ?: return@combine false
            blocked.any { it.id == other.id }
        }

    fun sendMessage(
        conversationId: String,
        type: MessageType,
        text: String = "",
        mediaUri: Uri? = null,
        localMediaPath: String? = null,
        audioDurationMs: Long = 0L,
        stickerLabel: String? = null,
        replyTo: MessageUiItem? = null
    ) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.sendMessage(
                conversationId = conversationId,
                senderId = uid,
                type = type,
                text = text,
                sourceMediaUri = mediaUri,
                localMediaPath = localMediaPath,
                audioDurationMs = audioDurationMs,
                stickerLabel = stickerLabel,
                replyTo = replyTo
            )
            res.onFailure { _toastMessage.tryEmit(it.message ?: "Failed to send message") }
        }
    }

    fun editMessage(messageId: String, newText: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.editMessage(messageId, uid, newText)
            res.onFailure { _toastMessage.tryEmit(it.message ?: "Failed to edit message") }
        }
    }

    fun deleteMessage(messageId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.deleteMessage(messageId, uid)
            res.onFailure { _toastMessage.tryEmit(it.message ?: "Failed to delete message") }
        }
    }

    fun toggleReaction(messageId: String, emoji: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { chatRepo.toggleReaction(messageId, uid, emoji) }
    }

    fun markConversationRead(conversationId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.markConversationRead(conversationId, uid, privacySettings.value.readReceipts)
        }
    }

    fun setTyping(conversationId: String, isTyping: Boolean) {
        val uid = currentUserId.value ?: return
        if (!privacySettings.value.typingIndicatorEnabled) return
        viewModelScope.launch { chatRepo.setTyping(conversationId, uid, isTyping) }
    }

    suspend fun searchMessages(conversationId: String, query: String): List<MessageEntity> =
        chatRepo.searchMessages(conversationId, query)

    fun blockUser(targetUserId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.blockUser(uid, targetUserId)
            _toastMessage.tryEmit("User blocked")
        }
    }

    fun unblockUser(targetUserId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.unblockUser(uid, targetUserId)
            _toastMessage.tryEmit("User unblocked")
        }
    }

    fun reportUser(targetUserId: String, conversationId: String?, reason: String, details: String, toast: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.reportUser(uid, targetUserId, conversationId, reason, details)
            res.onSuccess { _toastMessage.tryEmit(toast) }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Report failed") }
        }
    }

    fun deleteConversation(conversationId: String, onDone: () -> Unit) {
        viewModelScope.launch {
            chatRepo.deleteConversation(conversationId)
            onDone()
        }
    }

    // Reels
    fun createReel(
        videoUri: Uri,
        caption: String,
        musicLabel: String,
        fontStyleId: String,
        successToast: String,
        onDone: () -> Unit = {}
    ) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = chatRepo.createReel(uid, videoUri, caption, musicLabel, fontStyleId)
            _isBusy.value = false
            res.onSuccess {
                _toastMessage.tryEmit(successToast)
                onDone()
            }.onFailure { err ->
                _toastMessage.tryEmit(err.message ?: "Failed to post reel")
            }
        }
    }

    fun deleteReel(reelId: String, successToast: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val res = chatRepo.deleteOwnReel(reelId, uid)
            res.onSuccess { _toastMessage.tryEmit(successToast) }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to delete reel") }
        }
    }

    fun toggleReelLike(reelId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { chatRepo.toggleReelLike(reelId, uid) }
    }

    fun observeReelComments(reelId: String): Flow<List<ReelCommentUiItem>> {
        val uid = currentUserId.value ?: return flowOf(emptyList())
        return chatRepo.observeReelComments(reelId, uid)
    }

    fun addReelComment(reelId: String, text: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.addReelComment(reelId, uid, text)
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to post comment") }
        }
    }

    fun deleteReelComment(commentId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.deleteOwnReelComment(commentId, uid)
        }
    }

    fun shareReelToChat(conversationId: String, reelItem: ReelUiItem, successToast: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val captionPart = reelItem.reel.caption.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            val isRemote = AutoReelsCatalog.isRemoteVideo(reelItem.reel.videoPath)
            val res = if (isRemote) {
                chatRepo.sendMessage(
                    conversationId = conversationId,
                    senderId = uid,
                    type = MessageType.TEXT,
                    text = "🎬 Reel by @${reelItem.authorUsername}$captionPart\n${reelItem.reel.videoPath}"
                )
            } else {
                chatRepo.sendMessage(
                    conversationId = conversationId,
                    senderId = uid,
                    type = MessageType.VIDEO,
                    text = "Reel by @${reelItem.authorUsername}$captionPart",
                    localMediaPath = reelItem.reel.videoPath
                )
            }
            res.onSuccess { _toastMessage.tryEmit(successToast) }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to share reel") }
        }
    }

    val githubUpdateRepo: StateFlow<String> = prefsRepo.githubUpdateRepo
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO)

    val autoCheckUpdates: StateFlow<Boolean> = prefsRepo.autoCheckUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val lastSkippedUpdateTag: StateFlow<String?> = prefsRepo.lastSkippedUpdateTag
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    fun setGithubUpdateRepo(repo: String) {
        viewModelScope.launch {
            prefsRepo.setGithubUpdateRepo(repo)
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoCheckUpdates(enabled)
        }
    }

    fun setLastSkippedUpdateTag(tag: String?) {
        viewModelScope.launch {
            prefsRepo.setLastSkippedUpdateTag(tag)
        }
    }

    fun showToast(message: String) {
        _toastMessage.tryEmit(message)
    }
}
