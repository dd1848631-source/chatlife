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
import com.example.data.model.PremiumPlan
import com.example.data.model.PremiumSettings
import com.example.data.model.PrivacySettings
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelCommentUiItem
import com.example.data.model.ReelUiItem
import com.example.data.model.StoryUiItem
import com.example.data.model.UserReportEntity
import com.example.data.reels.AutoReelsCatalog
import com.example.data.reels.IndianCategory
import com.example.data.reels.IndianMusicApi
import com.example.data.reels.MusicSourceFilter
import com.example.data.reels.ReelSong
import com.example.data.reels.SongCatalog
import com.example.data.reels.SongClipSelection
import com.example.data.repository.ChatRepository
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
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

    private val _selectedReelCategory = MutableStateFlow(IndianMusicApi.reelCategories.first())
    val selectedReelCategory: StateFlow<IndianCategory> = _selectedReelCategory.asStateFlow()

    private val _indianReelTemplates = MutableStateFlow<List<AutoReelsCatalog.AutoReelTemplate>>(emptyList())

    private val _isLoadingIndianReels = MutableStateFlow(false)
    val isLoadingIndianReels: StateFlow<Boolean> = _isLoadingIndianReels.asStateFlow()

    private val _indianSongs = MutableStateFlow<List<ReelSong>>(SongCatalog.songs)
    val indianSongs: StateFlow<List<ReelSong>> = _indianSongs.asStateFlow()

    private val _isLoadingIndianSongs = MutableStateFlow(false)
    val isLoadingIndianSongs: StateFlow<Boolean> = _isLoadingIndianSongs.asStateFlow()

    private val _selectedSongCategory = MutableStateFlow(IndianMusicApi.songCategories.first())
    val selectedSongCategory: StateFlow<IndianCategory> = _selectedSongCategory.asStateFlow()

    private val _selectedSongSource = MutableStateFlow(MusicSourceFilter.FULL_TRACKS)
    val selectedSongSource: StateFlow<MusicSourceFilter> = _selectedSongSource.asStateFlow()

    private val _songSearchQuery = MutableStateFlow("")
    val songSearchQuery: StateFlow<String> = _songSearchQuery.asStateFlow()

    private val _songClips = MutableStateFlow<Map<String, SongClipSelection>>(emptyMap())
    val songClips: StateFlow<Map<String, SongClipSelection>> = _songClips.asStateFlow()

    private val _reelSessionSeed = MutableStateFlow(System.currentTimeMillis() xor kotlin.random.Random.nextLong())
    private val _feedSessionSeed = MutableStateFlow(System.currentTimeMillis() xor kotlin.random.Random.nextLong())
    private val _reelRefreshToken = MutableStateFlow(0)
    private val _watchedReelIdsSnapshot = MutableStateFlow<Set<String>>(emptySet())

    val premiumSettings: StateFlow<PremiumSettings> = prefsRepo.premiumSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PremiumSettings())

    private var nextCategoryIdx = 1
    private var indianReelsJob: Job? = null
    private var indianSongsJob: Job? = null

    init {
        viewModelScope.launch {
            val savedJson = prefsRepo.savedDynamicSongsJson.firstOrNull()
            SongCatalog.restoreFromJson(savedJson)
            val savedClips = prefsRepo.songClipsJson.firstOrNull()
            _songClips.value = SongCatalog.deserializeClipsMap(savedClips)
        }
        viewModelScope.launch {
            val uid = prefsRepo.currentUserId.firstOrNull().orEmpty()
            if (uid.isNotBlank()) {
                val history = runCatching { chatRepo.observeWatchHistory(uid).firstOrNull().orEmpty() }
                    .getOrDefault(emptyList())
                _watchedReelIdsSnapshot.value = history
                    .filter { it.itemType == com.example.data.model.WatchHistoryType.REEL.name }
                    .mapTo(mutableSetOf()) { it.itemId }
            }
        }
        // Auto-load fresh, varied Indian reels & full-length free Indian songs on startup
        fetchIndianReelsForCategory(
            category = IndianMusicApi.reelCategories.first(),
            replace = true,
            bypassFreshCache = true
        )
        loadIndianSongs(
            query = IndianMusicApi.songCategories.first().query,
            source = MusicSourceFilter.FULL_TRACKS
        )
    }

    val reels: StateFlow<List<ReelUiItem>> = combine(
        currentUserId,
        _autoReelBatches,
        appLanguage,
        _indianReelTemplates,
        combine(_reelSessionSeed, _watchedReelIdsSnapshot) { s, w -> s to w }
    ) { uid, batches, lang, remote, seedPair ->
        Quad(uid, batches, lang == AppLanguage.HI, Triple(remote, seedPair.first, seedPair.second))
    }.flatMapLatest { (uid, batches, isHindi, reelPack) ->
        chatRepo.observeReels(
            currentUserId = uid.orEmpty(),
            autoBatchCount = batches,
            isHindi = isHindi,
            remoteTemplates = reelPack.first,
            sessionSeed = reelPack.second,
            watchedReelIds = reelPack.third
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun selectReelCategory(category: IndianCategory) {
        if (_selectedReelCategory.value.id == category.id && _indianReelTemplates.value.isNotEmpty()) return
        _selectedReelCategory.value = category
        _autoReelBatches.value = 1
        _reelSessionSeed.value = System.currentTimeMillis() xor kotlin.random.Random.nextLong()
        fetchIndianReelsForCategory(category, replace = true, bypassFreshCache = false)
    }

    fun refreshReels() {
        _reelSessionSeed.value = System.currentTimeMillis() xor kotlin.random.Random.nextLong()
        _reelRefreshToken.value += 1
        _autoReelBatches.value = 1
        nextCategoryIdx = 1
        viewModelScope.launch {
            val uid = currentUserId.value.orEmpty()
            if (uid.isNotBlank()) {
                val history = runCatching { chatRepo.observeWatchHistory(uid).firstOrNull().orEmpty() }
                    .getOrDefault(emptyList())
                val ids = history
                    .filter { it.itemType == com.example.data.model.WatchHistoryType.REEL.name }
                    .mapTo(mutableSetOf()) { it.itemId }
                // Rotate cleanly once user has watched almost everything
                _watchedReelIdsSnapshot.value = if (ids.size >= _indianReelTemplates.value.size && ids.isNotEmpty()) {
                    emptySet()
                } else {
                    ids
                }
            }
        }
        fetchIndianReelsForCategory(_selectedReelCategory.value, replace = true, bypassFreshCache = true)
        _toastMessage.tryEmit("Naye Indian reels load ho rahe hain...")
    }

    fun loadMoreReels() {
        val categories = IndianMusicApi.reelCategories
        if (nextCategoryIdx < categories.size && _selectedReelCategory.value.id == "trending") {
            val nextCat = categories[nextCategoryIdx++]
            fetchIndianReelsForCategory(nextCat, replace = false, bypassFreshCache = false)
        } else {
            _autoReelBatches.value = (_autoReelBatches.value + 1).coerceAtMost(50)
        }
    }

    private fun fetchIndianReelsForCategory(
        category: IndianCategory,
        replace: Boolean,
        bypassFreshCache: Boolean = false
    ) {
        if (replace) {
            indianReelsJob?.cancel()
        }
        val seed = _reelSessionSeed.value
        val refreshTok = _reelRefreshToken.value
        val launched = viewModelScope.launch {
            _isLoadingIndianReels.value = true
            val fetched = try {
                IndianMusicApi.fetchIndianVideoReels(
                    category = category,
                    limit = 20,
                    sessionSeed = seed,
                    refreshToken = refreshTok,
                    bypassFreshCache = bypassFreshCache
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
            if (fetched.isNotEmpty()) {
                AutoReelsCatalog.registerIndianTemplates(fetched)
                if (replace) {
                    _indianReelTemplates.value = fetched
                } else {
                    val existingKeys = _indianReelTemplates.value.mapTo(mutableSetOf()) { it.key }
                    _indianReelTemplates.value = _indianReelTemplates.value + fetched.filter { it.key !in existingKeys }
                }
            }
            _isLoadingIndianReels.value = false
        }
        if (replace) {
            indianReelsJob = launched
        }
    }

    fun selectSongCategory(category: IndianCategory) {
        _selectedSongCategory.value = category
        _songSearchQuery.value = ""
        val effectiveSource = if (category.sourceFilter == MusicSourceFilter.FULL_TRACKS) {
            MusicSourceFilter.FULL_TRACKS
        } else {
            _selectedSongSource.value
        }
        loadIndianSongs(query = category.query, source = effectiveSource)
    }

    fun selectSongSource(source: MusicSourceFilter) {
        _selectedSongSource.value = source
        val q = _songSearchQuery.value.ifBlank { _selectedSongCategory.value.query }
        loadIndianSongs(query = q, source = source)
    }

    fun searchIndianSongs(query: String) {
        _songSearchQuery.value = query.trim()
        val effectiveQuery = query.trim().ifBlank { _selectedSongCategory.value.query }
        loadIndianSongs(query = effectiveQuery, source = _selectedSongSource.value)
    }

    private fun loadIndianSongs(query: String, source: MusicSourceFilter) {
        indianSongsJob?.cancel()
        indianSongsJob = viewModelScope.launch {
            _isLoadingIndianSongs.value = true
            val results = try {
                IndianMusicApi.searchIndianSongs(query = query, source = source, limit = 26)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }
            if (results.isNotEmpty()) {
                _indianSongs.value = results
            } else if (_indianSongs.value.isEmpty()) {
                _indianSongs.value = SongCatalog.songs
            }
            _isLoadingIndianSongs.value = false
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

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

    val posts: StateFlow<List<PostUiItem>> = combine(
        currentUserId,
        appLanguage,
        _feedSessionSeed
    ) { uid, lang, seed ->
        Triple(uid, lang == AppLanguage.HI, seed)
    }.flatMapLatest { (uid, isHindi, seed) ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observePosts(uid, isHindi, seed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val stories: StateFlow<List<StoryUiItem>> = combine(
        currentUserId,
        appLanguage,
        _feedSessionSeed
    ) { uid, lang, seed ->
        Triple(uid, lang == AppLanguage.HI, seed)
    }.flatMapLatest { (uid, isHindi, seed) ->
        if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeStories(uid, isHindi, seed)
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
            persistSavedDynamicSongs()
            _toastMessage.tryEmit(if (saved) "Saved \"$songTitle\" to Songs" else "Removed \"$songTitle\"")
        }
    }

    fun saveSongClip(clip: SongClipSelection, songTitle: String? = null) {
        val baseId = SongCatalog.baseSongId(clip.songId) ?: return
        val normalized = clip.copy(songId = baseId)
        val updated = _songClips.value.toMutableMap().apply { put(baseId, normalized) }
        _songClips.value = updated
        viewModelScope.launch {
            prefsRepo.setSongClipsJson(SongCatalog.serializeClipsMap(updated))
            persistSavedDynamicSongs(extraId = baseId)
            val msg = if (!songTitle.isNullOrBlank()) {
                "Clip saved: $songTitle (${normalized.formatRange()})"
            } else {
                "Clip saved: ${normalized.formatRange()}"
            }
            _toastMessage.tryEmit(msg)
        }
    }

    fun setProfileSong(songId: String?, songTitle: String? = null) {
        val cleanId = SongCatalog.baseSongId(songId)
        viewModelScope.launch {
            prefsRepo.setProfileSongId(cleanId)
            persistSavedDynamicSongs(extraId = cleanId)
            _toastMessage.tryEmit(
                if (cleanId.isNullOrBlank()) "Profile song removed"
                else "Profile song set: ${songTitle.orEmpty()}"
            )
        }
    }

    private suspend fun persistSavedDynamicSongs(extraId: String? = null) {
        val ids = savedSongIds.value.toMutableSet().apply {
            profileSongId.value?.let { add(it) }
            addAll(_songClips.value.keys)
            if (!extraId.isNullOrBlank()) add(extraId)
        }
        val toSave = ids.mapNotNull { id -> SongCatalog.byId(id) }.filterNot { idSong ->
            SongCatalog.songs.any { it.id == idSong.id }
        }
        prefsRepo.setSavedDynamicSongsJson(SongCatalog.serializeList(toSave))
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

    suspend fun getUpdateLaunchConfig(): Triple<String, Boolean, String?> {
        val repo = prefsRepo.githubUpdateRepo.first()
            .ifBlank { com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO }
        val enabled = prefsRepo.autoCheckUpdates.first()
        val lastSkipped = prefsRepo.lastSkippedUpdateTag.first()
        return Triple(repo, enabled, lastSkipped)
    }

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

    fun activatePremiumPlan(plan: PremiumPlan) {
        viewModelScope.launch {
            val expires = System.currentTimeMillis() + (plan.durationDays * 24L * 60L * 60L * 1000L)
            prefsRepo.activatePremium(plan.id, expires)
            prefsRepo.setPremiumGoldBadge(true)
            prefsRepo.setPremiumGoldRing(plan.includesGoldRing)
            prefsRepo.setPremiumHdAudio(plan.includesHdAudio)
            if (plan.includesStealthPrivacy) {
                prefsRepo.setPremiumStealthPrivacy(true)
            }
            _toastMessage.tryEmit("🎉 ${plan.title} Premium (₹${plan.priceRupees}${plan.periodLabel}) preview activated!")
        }
    }

    fun cancelPremiumPreview() {
        viewModelScope.launch {
            prefsRepo.disablePremium()
            _toastMessage.tryEmit("Premium preview disabled.")
        }
    }

    fun setCustomBrandIcon(uri: Uri) {
        viewModelScope.launch {
            val copiedPath = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val dir = java.io.File(getApplication<Application>().filesDir, "brand_icon").apply { mkdirs() }
                    val target = java.io.File(dir, "chatvibe_custom_icon_${System.currentTimeMillis()}.jpg")
                    dir.listFiles()?.forEach { old -> if (old.isFile) runCatching { old.delete() } }
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        target.outputStream().use { output -> input.copyTo(output) }
                    }
                    target.takeIf { it.exists() && it.length() > 0L }?.absolutePath
                }.getOrNull()
            }
            if (copiedPath != null) {
                prefsRepo.setCustomBrandIconPath(copiedPath)
                _toastMessage.tryEmit("✨ ChatVibe ke samne aapka custom photo lag gaya!")
            } else {
                _toastMessage.tryEmit("Photo load nahi ho paya, doosra photo try karein.")
            }
        }
    }

    fun resetCustomBrandIcon() {
        viewModelScope.launch {
            prefsRepo.setCustomBrandIconPath(null)
            _toastMessage.tryEmit("Default ChatVibe icon restore ho gaya.")
        }
    }

    fun setPremiumGoldBadge(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPremiumGoldBadge(enabled) }
    }

    fun setPremiumGoldRing(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPremiumGoldRing(enabled) }
    }

    fun setPremiumHdAudio(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPremiumHdAudio(enabled) }
    }

    fun setPremiumStealthPrivacy(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPremiumStealthPrivacy(enabled)
            _toastMessage.tryEmit(
                if (enabled) "Stealth Privacy ON: Online, Last Seen & Blue Tick hidden"
                else "Stealth Privacy OFF"
            )
        }
    }

    val archivedStories: StateFlow<List<StoryUiItem>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeArchivedStories(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val watchHistory: StateFlow<List<com.example.data.model.WatchHistoryEntity>> = currentUserId
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else chatRepo.observeWatchHistory(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun reShareArchivedStory(storyItem: StoryUiItem) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.reShareArchivedStory(storyItem.story, uid)
                .onSuccess { _toastMessage.tryEmit("Story re-shared for 24h!") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Failed to re-share story") }
        }
    }

    fun logWatchHistory(
        type: com.example.data.model.WatchHistoryType,
        itemId: String,
        title: String,
        subtitle: String = "",
        mediaPath: String? = null,
        songId: String? = null
    ) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.logWatchHistory(
                userId = uid,
                type = type,
                itemId = itemId,
                title = title,
                subtitle = subtitle,
                mediaPath = mediaPath,
                songId = songId
            )
        }
    }

    fun deleteWatchHistoryItem(entryId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { chatRepo.deleteWatchHistoryItem(entryId, uid) }
    }

    fun clearWatchHistory() {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.clearWatchHistory(uid)
            _toastMessage.tryEmit("Watch history cleared")
        }
    }

    val dataSaverEnabled: StateFlow<Boolean> = prefsRepo.dataSaverEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val userNoteText: StateFlow<String> = prefsRepo.userNoteText
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "")

    init {
        viewModelScope.launch {
            prefsRepo.dataSaverEnabled.collect { enabled ->
                com.example.data.reels.ReelVideoCacheManager.isDataSaverEnabled = enabled
            }
        }
    }

    fun setDataSaverEnabled(enabled: Boolean) {
        viewModelScope.launch {
            com.example.data.reels.ReelVideoCacheManager.isDataSaverEnabled = enabled
            prefsRepo.setDataSaverEnabled(enabled)
            _toastMessage.tryEmit(
                if (enabled) "Data Saver ON: Low data + smart offline reel cache"
                else "Data Saver OFF: Standard streaming + 3-reel offline pre-cache"
            )
        }
    }

    fun setUserNoteText(note: String) {
        viewModelScope.launch {
            prefsRepo.setUserNoteText(note)
            if (note.isNotBlank()) {
                _toastMessage.tryEmit("Note updated!")
            } else {
                _toastMessage.tryEmit("Note cleared.")
            }
        }
    }

    fun observePostComments(postId: String): Flow<List<com.example.data.model.PostCommentUiItem>> {
        val uid = currentUserId.value ?: return flowOf(emptyList())
        return chatRepo.observePostComments(postId, uid)
    }

    fun addPostComment(postId: String, text: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.addPostComment(postId, uid, text)
                .onFailure { _toastMessage.tryEmit(it.message ?: "Could not add comment") }
        }
    }

    fun deletePostComment(commentId: String) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            chatRepo.deleteOwnPostComment(commentId, uid)
        }
    }

    fun sharePostToChat(conversationId: String, postItem: PostUiItem) {
        val uid = currentUserId.value ?: return
        viewModelScope.launch {
            val preview = buildString {
                append("📸 Post by @${postItem.authorUsername}")
                if (postItem.post.caption.isNotBlank()) {
                    append("\n${postItem.post.caption.take(140)}")
                }
            }
            val mediaRef = postItem.post.imagePath.takeIf { it.isNotBlank() }
            val isRemote = mediaRef?.startsWith("http") == true
            val res = if (!isRemote && mediaRef != null) {
                chatRepo.sendMessage(
                    conversationId = conversationId,
                    senderId = uid,
                    type = MessageType.IMAGE,
                    text = preview,
                    localMediaPath = mediaRef
                )
            } else {
                chatRepo.sendMessage(
                    conversationId = conversationId,
                    senderId = uid,
                    type = MessageType.TEXT,
                    text = if (mediaRef != null) "$preview\n$mediaRef" else preview
                )
            }
            res.onSuccess { _toastMessage.tryEmit("Post sent to chat!") }
                .onFailure { _toastMessage.tryEmit(it.message ?: "Could not send post") }
        }
    }
}

