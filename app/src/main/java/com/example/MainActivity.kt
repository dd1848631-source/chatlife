package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calling.ZegoCallManager
import com.example.data.model.MessageType
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AppLockOverlay
import com.example.ui.screens.CallScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.FontStoreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeTab
import com.example.ui.screens.IndividualChatScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.PrivacySecurityScreen
import com.example.ui.screens.ProfileScreenContent
import com.example.ui.screens.ReelsScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ThemeStoreScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.ChatVibeTheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.WatchHistoryType
import com.example.ui.components.NewUpdateAvailableDialog
import com.example.ui.media.MediaFilterCatalog
import com.example.ui.media.MediaFilterPreset
import com.example.ui.screens.EffectsCameraScreen
import com.example.ui.screens.IndianMusicExplorerSheet
import com.example.ui.screens.MediaStudioEditorScreen
import com.example.ui.screens.StoryArchiveScreen
import com.example.ui.screens.StudioMediaTarget
import com.example.ui.screens.UniversalSearchScreen
import com.example.ui.screens.WatchHistoryScreen
import com.example.update.AppUpdateManager
import com.example.update.AppUpdateUiState
import com.example.viewmodel.ChatVibeViewModel
import java.net.URLDecoder
import java.net.URLEncoder

object ChatVibeRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CHAT = "chat/{conversationId}"
    const val CALL = "call/{conversationId}/{isVideo}"
    const val THEME_STORE = "theme_store"
    const val FONT_STORE = "font_store"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val STORY_ARCHIVE = "story_archive"
    const val WATCH_HISTORY = "watch_history"
    const val EFFECTS_CAMERA = "effects_camera"
    const val PREMIUM = "premium"

    fun chatRoute(conversationId: String): String =
        "chat/${URLEncoder.encode(conversationId, "UTF-8")}"

    fun callRoute(conversationId: String, isVideo: Boolean): String =
        "call/${URLEncoder.encode(conversationId, "UTF-8")}/$isVideo"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChatVibeRootApp()
        }
    }
}

@Composable
fun ChatVibeRootApp(viewModel: ChatVibeViewModel = viewModel()) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val customization by viewModel.customization.collectAsStateWithLifecycle()
    val privacy by viewModel.privacySettings.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationSettings.collectAsStateWithLifecycle()
    val currentUserId by viewModel.currentUserId.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allAccounts by viewModel.allAccounts.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val blockedUsers by viewModel.blockedUsers.collectAsStateWithLifecycle()
    val reports by viewModel.submittedReports.collectAsStateWithLifecycle()
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    val savedReelIds by viewModel.savedReelIds.collectAsStateWithLifecycle()
    val followedCreators by viewModel.followedCreators.collectAsStateWithLifecycle()
    val reelPlaybackSpeed by viewModel.reelPlaybackSpeed.collectAsStateWithLifecycle()
    val reelAutoScroll by viewModel.reelAutoScroll.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val savedPostIds by viewModel.savedPostIds.collectAsStateWithLifecycle()
    val seenStoryIds by viewModel.seenStoryIds.collectAsStateWithLifecycle()
    val savedSongIds by viewModel.savedSongIds.collectAsStateWithLifecycle()
    val profileSongId by viewModel.profileSongId.collectAsStateWithLifecycle()
    val profileWebsite by viewModel.profileWebsite.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    val githubUpdateRepo by viewModel.githubUpdateRepo.collectAsStateWithLifecycle()
    val autoCheckUpdates by viewModel.autoCheckUpdates.collectAsStateWithLifecycle()
    val lastSkippedUpdateTag by viewModel.lastSkippedUpdateTag.collectAsStateWithLifecycle()
    val selectedReelCategory by viewModel.selectedReelCategory.collectAsStateWithLifecycle()
    val isLoadingIndianReels by viewModel.isLoadingIndianReels.collectAsStateWithLifecycle()
    val indianSongs by viewModel.indianSongs.collectAsStateWithLifecycle()
    val isLoadingIndianSongs by viewModel.isLoadingIndianSongs.collectAsStateWithLifecycle()
    val selectedSongCategory by viewModel.selectedSongCategory.collectAsStateWithLifecycle()
    val selectedSongSource by viewModel.selectedSongSource.collectAsStateWithLifecycle()
    val songSearchQuery by viewModel.songSearchQuery.collectAsStateWithLifecycle()
    val songClips by viewModel.songClips.collectAsStateWithLifecycle()
    val archivedStories by viewModel.archivedStories.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val premiumSettings by viewModel.premiumSettings.collectAsStateWithLifecycle()
    val dataSaverEnabled by viewModel.dataSaverEnabled.collectAsStateWithLifecycle()
    val userNoteText by viewModel.userNoteText.collectAsStateWithLifecycle()
    var showIndianMusicExplorer by remember { mutableStateOf(false) }
    var cameraTarget by remember { mutableStateOf(StudioMediaTarget.STORY) }
    var editorRequest by remember {
        mutableStateOf<Triple<android.net.Uri, StudioMediaTarget, Pair<MediaFilterPreset, Float>>?>(null)
    }

    val context = LocalContext.current
    val callManager = remember(context.applicationContext) {
        ZegoCallManager(context.applicationContext as android.app.Application)
    }
    val callState by callManager.state.collectAsStateWithLifecycle()

    val updateManager = remember(context.applicationContext) {
        AppUpdateManager(context.applicationContext)
    }
    val updateState by updateManager.uiState.collectAsStateWithLifecycle()
    val showUpdateDialog by updateManager.showDialog.collectAsStateWithLifecycle()

    DisposableEffect(callManager) {
        onDispose { callManager.endCall() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, updateManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                updateManager.resumeInstallIfPermissionGranted()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val strings = remember(language) { stringsFor(language) }
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedHomeTab by remember { mutableStateOf(HomeTab.FEED) }
    var showSetupInfoDialog by remember { mutableStateOf(false) }
    var hasAutoCheckedUpdate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!hasAutoCheckedUpdate) {
            hasAutoCheckedUpdate = true
            val (repo, autoCheckEnabled, skippedTag) = viewModel.getUpdateLaunchConfig()
            if (autoCheckEnabled && repo.isNotBlank()) {
                updateManager.checkForUpdate(
                    repoInput = repo,
                    lastKnownTag = skippedTag,
                    showDialogIfUpToDateOrError = false
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        ChatVibeTheme(customization = customization) {
            val navController = rememberNavController()

            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = ChatVibeRoutes.SPLASH,
                    enterTransition = {
                        slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(240)) + fadeIn(tween(200))
                    },
                    exitTransition = { fadeOut(tween(180)) },
                    popEnterTransition = { fadeIn(tween(200)) },
                    popExitTransition = {
                        slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(240)) + fadeOut(tween(180))
                    }
                ) {
                    composable(ChatVibeRoutes.SPLASH) {
                        SplashScreen(
                            customBrandIconPath = if (premiumSettings.isActive) premiumSettings.customBrandIconPath else null,
                            onFinished = {
                                val target = if (!currentUserId.isNullOrBlank()) ChatVibeRoutes.HOME else ChatVibeRoutes.WELCOME
                                navController.navigate(target) {
                                    popUpTo(ChatVibeRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(ChatVibeRoutes.WELCOME) {
                        WelcomeScreen(
                            language = language,
                            onSelectLanguage = viewModel::setLanguage,
                            onGetStarted = { navController.navigate(ChatVibeRoutes.REGISTER) },
                            onSignIn = { navController.navigate(ChatVibeRoutes.LOGIN) }
                        )
                    }

                    composable(ChatVibeRoutes.LOGIN) {
                        LoginScreen(
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onNavigateRegister = {
                                navController.navigate(ChatVibeRoutes.REGISTER) {
                                    popUpTo(ChatVibeRoutes.LOGIN) { inclusive = true }
                                }
                            },
                            onLogin = { identifier, password, onError ->
                                viewModel.login(
                                    emailOrUsername = identifier,
                                    password = password,
                                    onSuccess = {
                                        selectedHomeTab = HomeTab.FEED
                                        navController.navigate(ChatVibeRoutes.HOME) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    onError = onError
                                )
                            },
                            onResetPassword = { email, newPass, onOk, onErr ->
                                viewModel.resetPassword(email, newPass, onOk, onErr)
                            }
                        )
                    }

                    composable(ChatVibeRoutes.REGISTER) {
                        RegisterScreen(
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onNavigateLogin = {
                                navController.navigate(ChatVibeRoutes.LOGIN) {
                                    popUpTo(ChatVibeRoutes.REGISTER) { inclusive = true }
                                }
                            },
                            onCheckUsername = viewModel::checkUsernameAvailable,
                            onRegister = { email, username, name, bio, password, photoUri, onError ->
                                viewModel.register(
                                    email = email,
                                    username = username,
                                    displayName = name,
                                    bio = bio,
                                    password = password,
                                    photoUri = photoUri,
                                    onSuccess = {
                                        selectedHomeTab = HomeTab.FEED
                                        navController.navigate(ChatVibeRoutes.HOME) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    onError = onError
                                )
                            }
                        )
                    }

                    composable(ChatVibeRoutes.HOME) {
                        HomeScreen(
                            currentUser = currentUser,
                            conversations = conversations,
                            allUsers = allAccounts,
                            privacySettings = privacy,
                            selectedTab = selectedHomeTab,
                            onSelectTab = { selectedHomeTab = it },
                            onOpenChat = { convId ->
                                navController.navigate(ChatVibeRoutes.chatRoute(convId))
                            },
                            onOpenDirectChat = { targetId ->
                                viewModel.openDirectChat(targetId) { convId ->
                                    navController.navigate(ChatVibeRoutes.chatRoute(convId))
                                }
                            },
                            onCreateGroup = { name, desc, memberIds, photoUri ->
                                viewModel.createGroup(name, desc, memberIds, photoUri) { convId ->
                                    navController.navigate(ChatVibeRoutes.chatRoute(convId))
                                }
                            },
                            onOpenThemeStore = { navController.navigate(ChatVibeRoutes.THEME_STORE) },
                            onOpenFontStore = { navController.navigate(ChatVibeRoutes.FONT_STORE) },
                            onOpenSettings = { navController.navigate(ChatVibeRoutes.SETTINGS) },
                            onOpenPrivacy = { navController.navigate(ChatVibeRoutes.PRIVACY) },
                            onOpenSetupInfo = { showSetupInfoDialog = true },
                            premium = premiumSettings,
                            onOpenPremium = { navController.navigate(ChatVibeRoutes.PREMIUM) },
                            userNoteText = userNoteText,
                            onUpdateUserNote = viewModel::setUserNoteText,
                            onShowMessage = viewModel::emitToast,
                            feedTabContent = {
                                FeedScreen(
                                    currentUser = currentUser,
                                    posts = posts,
                                    stories = stories,
                                    allReels = reels,
                                    savedPostIds = savedPostIds,
                                    savedSongIds = savedSongIds,
                                    seenStoryIds = seenStoryIds,
                                    followedCreators = followedCreators,
                                    profileSongId = profileSongId,
                                    isBusy = isBusy,
                                    defaultFontId = customization.selectedFontId,
                                    onCreatePost = { imageUri, caption, songId ->
                                        viewModel.createPost(imageUri, caption, songId)
                                    },
                                    onCreateStory = { imageUri, caption, songId ->
                                        viewModel.createStory(imageUri, caption, songId)
                                    },
                                    onCreateReel = { videoUri, caption, musicLabel, fontStyleId ->
                                        viewModel.createReel(videoUri, caption, musicLabel, fontStyleId, strings.reelPosted)
                                    },
                                    onTogglePostLike = viewModel::togglePostLike,
                                    onToggleSavePost = viewModel::toggleSavePost,
                                    onDeletePost = viewModel::deletePost,
                                    onDeleteStory = viewModel::deleteStory,
                                    onMarkStorySeen = { storyId ->
                                        viewModel.markStorySeen(storyId)
                                        stories.firstOrNull { it.story.id == storyId }?.let { st ->
                                            viewModel.logWatchHistory(
                                                type = WatchHistoryType.STORY,
                                                itemId = st.story.id,
                                                title = st.authorName,
                                                subtitle = st.story.caption,
                                                mediaPath = st.story.imagePath,
                                                songId = st.story.songId
                                            )
                                        }
                                    },
                                    onToggleFollowCreator = { username ->
                                        viewModel.toggleFollowCreator(username, "${strings.reelFollowing} @$username", "Unfollowed @$username")
                                    },
                                    onToggleSaveSong = viewModel::toggleSaveSong,
                                    onSetProfileSong = { songId, songTitle ->
                                        viewModel.setProfileSong(songId, songTitle)
                                    },
                                    onShowMessage = viewModel::emitToast,
                                    onOpenMusicExplorer = { showIndianMusicExplorer = true },
                                    onOpenCamera = { target ->
                                        cameraTarget = target
                                        navController.navigate(ChatVibeRoutes.EFFECTS_CAMERA)
                                    },
                                    premium = premiumSettings,
                                    onOpenPremium = { navController.navigate(ChatVibeRoutes.PREMIUM) },
                                    conversations = conversations,
                                    onObservePostComments = viewModel::observePostComments,
                                    onAddPostComment = viewModel::addPostComment,
                                    onDeletePostComment = viewModel::deletePostComment,
                                    onSharePostToChat = viewModel::sharePostToChat
                                )
                            },
                            reelsTabContent = {
                                ReelsScreen(
                                    reels = reels,
                                    conversations = conversations,
                                    savedReelIds = savedReelIds,
                                    savedSongIds = savedSongIds,
                                    profileSongId = profileSongId,
                                    followedCreators = followedCreators,
                                    playbackSpeed = reelPlaybackSpeed,
                                    autoScrollEnabled = reelAutoScroll,
                                    isBusy = isBusy,
                                    keyboardFontStyleId = customization.keyboardFontStyleId,
                                    defaultFontId = customization.selectedFontId,
                                    onCreateReel = { videoUri, caption, musicLabel, fontStyleId ->
                                        viewModel.createReel(videoUri, caption, musicLabel, fontStyleId, strings.reelPosted)
                                    },
                                    onDeleteReel = { reelId ->
                                        viewModel.deleteReel(reelId, strings.reelDeleted)
                                    },
                                    onToggleLike = viewModel::toggleReelLike,
                                    onToggleSaveReel = { reelId ->
                                        viewModel.toggleSaveReel(reelId, strings.reelSaved, strings.reelUnsaved)
                                    },
                                    onToggleSaveSong = viewModel::toggleSaveSong,
                                    onSetProfileSong = { songId, songTitle ->
                                        viewModel.setProfileSong(songId, songTitle)
                                    },
                                    onToggleFollowCreator = { username ->
                                        viewModel.toggleFollowCreator(username, "${strings.reelFollowing} @$username", "Unfollowed @$username")
                                    },
                                    onSetPlaybackSpeed = viewModel::setReelPlaybackSpeed,
                                    onSetAutoScroll = viewModel::setReelAutoScroll,
                                    onObserveComments = viewModel::observeReelComments,
                                    onAddComment = viewModel::addReelComment,
                                    onDeleteComment = viewModel::deleteReelComment,
                                    onShareReelToChat = { convId, reel ->
                                        viewModel.shareReelToChat(convId, reel, strings.reelShared)
                                    },
                                    onLoadMoreReels = viewModel::loadMoreReels,
                                    onShowMessage = viewModel::emitToast,
                                    selectedReelCategory = selectedReelCategory,
                                    isLoadingIndianReels = isLoadingIndianReels,
                                    onSelectReelCategory = viewModel::selectReelCategory,
                                    onOpenMusicExplorer = { showIndianMusicExplorer = true },
                                    onOpenCamera = { target ->
                                        cameraTarget = target
                                        navController.navigate(ChatVibeRoutes.EFFECTS_CAMERA)
                                    },
                                    onLogReelWatched = { reelItem ->
                                        viewModel.logWatchHistory(
                                            type = WatchHistoryType.REEL,
                                            itemId = reelItem.reel.id,
                                            title = reelItem.reel.caption.ifBlank { "@${reelItem.authorUsername}" },
                                            subtitle = "@${reelItem.authorUsername} • ${reelItem.reel.musicLabel}",
                                            mediaPath = reelItem.reel.videoPath
                                        )
                                    },
                                    onRefreshReels = viewModel::refreshReels,
                                    dataSaverEnabled = dataSaverEnabled
                                )
                            },
                            searchTabContent = {
                                UniversalSearchScreen(
                                    allUsers = allAccounts,
                                    reels = reels,
                                    posts = posts,
                                    savedSongIds = savedSongIds,
                                    profileSongId = profileSongId,
                                    songClips = songClips,
                                    followedCreators = followedCreators,
                                    onToggleSaveSong = viewModel::toggleSaveSong,
                                    onSetProfileSong = viewModel::setProfileSong,
                                    onSaveSongClip = viewModel::saveSongClip,
                                    onToggleFollowCreator = { username ->
                                        viewModel.toggleFollowCreator(username, "${strings.reelFollowing} @$username", "Unfollowed @$username")
                                    },
                                    onOpenDirectChat = { targetId ->
                                        viewModel.openDirectChat(targetId) { convId ->
                                            navController.navigate(ChatVibeRoutes.chatRoute(convId))
                                        }
                                    },
                                    onJumpToReels = { selectedHomeTab = HomeTab.REELS },
                                    onShowMessage = viewModel::emitToast,
                                    currentUsername = currentUser?.username.orEmpty().ifBlank { "chatvibe" },
                                    currentDisplayName = currentUser?.displayName.orEmpty()
                                )
                            },
                            profileTabContent = {
                                ProfileScreenContent(
                                    user = currentUser,
                                    accounts = allAccounts,
                                    posts = posts,
                                    allReels = reels,
                                    savedReelIds = savedReelIds,
                                    savedSongIds = savedSongIds,
                                    followedCreators = followedCreators,
                                    profileSongId = profileSongId,
                                    profileWebsite = profileWebsite,
                                    isBusy = isBusy,
                                    defaultFontId = customization.selectedFontId,
                                    onUpdateProfile = { name, bio, uri ->
                                        viewModel.updateProfile(name, bio, uri)
                                    },
                                    onUpdateWebsite = viewModel::setProfileWebsite,
                                    onCreatePost = { imageUri, caption, songId ->
                                        viewModel.createPost(imageUri, caption, songId)
                                    },
                                    onTogglePostLike = viewModel::togglePostLike,
                                    onDeletePost = viewModel::deletePost,
                                    onCreateReel = { videoUri, caption, musicLabel, fontStyleId ->
                                        viewModel.createReel(videoUri, caption, musicLabel, fontStyleId, strings.reelPosted)
                                    },
                                    onToggleSaveSong = viewModel::toggleSaveSong,
                                    onSetProfileSong = viewModel::setProfileSong,
                                    songClips = songClips,
                                    onSaveSongClip = viewModel::saveSongClip,
                                    onSwitchAccount = { uid ->
                                        viewModel.switchAccount(uid)
                                        selectedHomeTab = HomeTab.CHATS
                                    },
                                    onRegisterAnother = {
                                        navController.navigate(ChatVibeRoutes.REGISTER)
                                    },
                                    onOpenThemeStore = { navController.navigate(ChatVibeRoutes.THEME_STORE) },
                                    onOpenFontStore = { navController.navigate(ChatVibeRoutes.FONT_STORE) },
                                    onOpenSettings = { navController.navigate(ChatVibeRoutes.SETTINGS) },
                                    onOpenPrivacy = { navController.navigate(ChatVibeRoutes.PRIVACY) },
                                    onLogout = {
                                        viewModel.logout {
                                            navController.navigate(ChatVibeRoutes.WELCOME) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                    },
                                    premium = premiumSettings,
                                    onOpenPremium = { navController.navigate(ChatVibeRoutes.PREMIUM) },
                                    archivedStories = archivedStories,
                                    onOpenStoryArchive = { navController.navigate(ChatVibeRoutes.STORY_ARCHIVE) },
                                    onShowMessage = viewModel::emitToast
                                )
                            }
                        )
                    }

                    composable(
                        route = ChatVibeRoutes.CHAT,
                        arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
                    ) { entry ->
                        val rawId = entry.arguments?.getString("conversationId").orEmpty()
                        val conversationId = remember(rawId) {
                            runCatching { URLDecoder.decode(rawId, "UTF-8") }.getOrDefault(rawId)
                        }
                        val conversation by remember(conversationId) {
                            viewModel.observeConversation(conversationId)
                        }.collectAsStateWithLifecycle(initialValue = null)
                        val members by remember(conversationId) {
                            viewModel.observeConversationMembers(conversationId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())
                        val messages by remember(conversationId, currentUserId) {
                            viewModel.observeMessages(conversationId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())
                        val isBlocked by remember(conversationId) {
                            viewModel.observeIsConversationBlocked(conversationId)
                        }.collectAsStateWithLifecycle(initialValue = false)

                        IndividualChatScreen(
                            conversationId = conversationId,
                            currentUserId = currentUserId.orEmpty(),
                            conversation = conversation,
                            members = members,
                            allUsers = allAccounts,
                            messages = messages,
                            isBlocked = isBlocked,
                            privacySettings = privacy,
                            keyboardFontStyleId = customization.keyboardFontStyleId,
                            onSelectKeyboardFont = { styleId ->
                                viewModel.setKeyboardFontStyle(styleId)
                            },
                            onStartVoiceCall = {
                                navController.navigate(ChatVibeRoutes.callRoute(conversationId, false))
                            },
                            onStartVideoCall = {
                                navController.navigate(ChatVibeRoutes.callRoute(conversationId, true))
                            },
                            onBack = { navController.popBackStack() },
                            onMarkRead = { viewModel.markConversationRead(conversationId) },
                            onTypingChange = { typing -> viewModel.setTyping(conversationId, typing) },
                            onSendMessage = { type, text, uri, localPath, audioMs, sticker, replyTo ->
                                viewModel.sendMessage(conversationId, type, text, uri, localPath, audioMs, sticker, replyTo)
                            },
                            onEditMessage = viewModel::editMessage,
                            onDeleteMessage = viewModel::deleteMessage,
                            onToggleReaction = viewModel::toggleReaction,
                            onBlockUser = viewModel::blockUser,
                            onUnblockUser = viewModel::unblockUser,
                            onReportUser = { targetId, reason, details ->
                                viewModel.reportUser(targetId, conversationId, reason, details, strings.reportSubmitted)
                            },
                            onAddGroupMember = { uid -> viewModel.addGroupMember(conversationId, uid) },
                            onRemoveGroupMember = { uid -> viewModel.removeGroupMember(conversationId, uid) },
                            onDeleteConversation = {
                                viewModel.deleteConversation(conversationId) {
                                    navController.popBackStack()
                                }
                            },
                            onShowMessage = viewModel::emitToast
                        )
                    }

                    composable(
                        route = ChatVibeRoutes.CALL,
                        arguments = listOf(
                            navArgument("conversationId") { type = NavType.StringType },
                            navArgument("isVideo") { type = NavType.BoolType }
                        )
                    ) { entry ->
                        val rawId = entry.arguments?.getString("conversationId").orEmpty()
                        val conversationId = remember(rawId) {
                            runCatching { URLDecoder.decode(rawId, "UTF-8") }.getOrDefault(rawId)
                        }
                        val isVideo = entry.arguments?.getBoolean("isVideo") ?: false
                        val conversation by remember(conversationId) {
                            viewModel.observeConversation(conversationId)
                        }.collectAsStateWithLifecycle(initialValue = null)
                        val members by remember(conversationId) {
                            viewModel.observeConversationMembers(conversationId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        val isGroup = conversation?.isGroup == true
                        val otherMember = remember(members, currentUserId, isGroup) {
                            if (isGroup) null else members.firstOrNull { it.second.id != currentUserId }
                        }
                        val peerName = when {
                            isGroup -> conversation?.groupName?.takeIf { it.isNotBlank() } ?: "Group Call"
                            otherMember != null -> otherMember.second.displayName
                            else -> strings.savedNotes
                        }
                        val peerPhotoUri = if (isGroup) conversation?.groupPhotoUri else otherMember?.second?.photoUri

                        CallScreen(
                            peerName = peerName,
                            peerPhotoUri = peerPhotoUri,
                            isGroup = isGroup,
                            isVideo = isVideo,
                            callState = callState,
                            onStartCall = {
                                callManager.startCall(
                                    conversationId = conversationId,
                                    userId = currentUserId.orEmpty(),
                                    userName = currentUser?.displayName.orEmpty().ifBlank { "ChatVibe User" },
                                    isVideo = isVideo
                                )
                            },
                            onEndCall = { _, video ->
                                val durationSec = callManager.endCall()
                                if (durationSec > 0) {
                                    val mins = durationSec / 60
                                    val secs = durationSec % 60
                                    val label = if (video) "📹 ${strings.callLogVideo}" else "📞 ${strings.callLogVoice}"
                                    viewModel.sendMessage(
                                        conversationId = conversationId,
                                        type = MessageType.TEXT,
                                        text = "$label • %02d:%02d".format(mins, secs)
                                    )
                                }
                                navController.popBackStack()
                            },
                            onToggleMute = callManager::toggleMute,
                            onToggleCamera = callManager::toggleCamera,
                            onSwitchCamera = callManager::switchCamera,
                            onToggleSpeaker = callManager::toggleSpeaker,
                            onAttachLocalView = callManager::attachLocalView,
                            onAttachRemoteView = callManager::attachRemoteView
                        )
                    }

                    composable(ChatVibeRoutes.THEME_STORE) {
                        ThemeStoreScreen(
                            language = language,
                            currentPrefs = customization,
                            onBack = { navController.popBackStack() },
                            onSave = { updated ->
                                viewModel.saveCustomization(updated, strings.themeSaved)
                            },
                            onReset = {
                                viewModel.resetThemeToDefault(strings.themeSaved)
                            }
                        )
                    }

                    composable(ChatVibeRoutes.FONT_STORE) {
                        FontStoreScreen(
                            language = language,
                            currentPrefs = customization,
                            onBack = { navController.popBackStack() },
                            onSave = { updated ->
                                viewModel.saveCustomization(updated, strings.fontSaved)
                            }
                        )
                    }

                    composable(ChatVibeRoutes.SETTINGS) {
                        SettingsScreen(
                            language = language,
                            notifications = notifications,
                            onBack = { navController.popBackStack() },
                            onLanguageChange = viewModel::setLanguage,
                            onNotificationsChange = viewModel::updateNotifications,
                            onOpenThemeStore = { navController.navigate(ChatVibeRoutes.THEME_STORE) },
                            onOpenFontStore = { navController.navigate(ChatVibeRoutes.FONT_STORE) },
                            onOpenPrivacy = { navController.navigate(ChatVibeRoutes.PRIVACY) },
                            onOpenSetupInfo = { showSetupInfoDialog = true },
                            githubUpdateRepo = githubUpdateRepo,
                            autoCheckUpdates = autoCheckUpdates,
                            updateState = updateState,
                            onSaveGithubUpdateRepo = { repo ->
                                viewModel.setGithubUpdateRepo(repo)
                                viewModel.showToast(
                                    if (repo.isBlank()) {
                                        "Reset to default repo: ${com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO}"
                                    } else {
                                        "Saved repo: $repo"
                                    }
                                )
                            },
                            onToggleAutoCheckUpdates = viewModel::setAutoCheckUpdates,
                            onCheckForUpdateNow = { repo ->
                                updateManager.checkForUpdate(
                                    repoInput = repo,
                                    lastKnownTag = null,
                                    showDialogIfUpToDateOrError = true
                                )
                            },
                            onOpenStoryArchive = { navController.navigate(ChatVibeRoutes.STORY_ARCHIVE) },
                            onOpenWatchHistory = { navController.navigate(ChatVibeRoutes.WATCH_HISTORY) },
                            archivedStoriesCount = archivedStories.size,
                            watchHistoryCount = watchHistory.size,
                            premium = premiumSettings,
                            onOpenPremium = { navController.navigate(ChatVibeRoutes.PREMIUM) },
                            dataSaverEnabled = dataSaverEnabled,
                            onToggleDataSaver = viewModel::setDataSaverEnabled,
                            currentUsername = currentUser?.username.orEmpty().ifBlank { "chatvibe" },
                            currentDisplayName = currentUser?.displayName.orEmpty(),
                            onShowMessage = viewModel::emitToast
                        )
                    }

                    composable(ChatVibeRoutes.PREMIUM) {
                        PremiumScreen(
                            premium = premiumSettings,
                            appName = strings.appName,
                            userName = currentUser?.displayName.orEmpty().ifBlank { "Creator" },
                            onBack = { navController.popBackStack() },
                            onActivatePlan = viewModel::activatePremiumPlan,
                            onCancelPremium = viewModel::cancelPremiumPreview,
                            onPickCustomBrandIcon = viewModel::setCustomBrandIcon,
                            onResetCustomBrandIcon = viewModel::resetCustomBrandIcon,
                            onToggleGoldBadge = viewModel::setPremiumGoldBadge,
                            onToggleGoldRing = viewModel::setPremiumGoldRing,
                            onToggleHdAudioBoost = viewModel::setPremiumHdAudio,
                            onToggleStealthPrivacy = viewModel::setPremiumStealthPrivacy,
                            onOpenThemeStore = { navController.navigate(ChatVibeRoutes.THEME_STORE) },
                            onShowMessage = viewModel::emitToast
                        )
                    }

                    composable(ChatVibeRoutes.STORY_ARCHIVE) {
                        StoryArchiveScreen(
                            archivedStories = archivedStories,
                            onBack = { navController.popBackStack() },
                            onReShareStory = viewModel::reShareArchivedStory,
                            onDeleteStory = viewModel::deleteStory
                        )
                    }

                    composable(ChatVibeRoutes.WATCH_HISTORY) {
                        WatchHistoryScreen(
                            history = watchHistory,
                            onBack = { navController.popBackStack() },
                            onDeleteItem = viewModel::deleteWatchHistoryItem,
                            onClearAll = viewModel::clearWatchHistory
                        )
                    }

                    composable(ChatVibeRoutes.EFFECTS_CAMERA) {
                        EffectsCameraScreen(
                            initialTarget = cameraTarget,
                            onClose = { navController.popBackStack() },
                            onMediaReadyForEditor = { uri, target, filter, glow ->
                                navController.popBackStack()
                                editorRequest = Triple(uri, target, filter to glow)
                            }
                        )
                    }

                    composable(ChatVibeRoutes.PRIVACY) {
                        PrivacySecurityScreen(
                            privacy = privacy,
                            blockedUsers = blockedUsers,
                            reports = reports,
                            onBack = { navController.popBackStack() },
                            onUpdatePrivacy = viewModel::updatePrivacy,
                            onSetAppLockPin = viewModel::setAppLockPin,
                            onUnblockUser = viewModel::unblockUser
                        )
                    }
                }

                // App Lock Gate (when PIN enabled and signed in)
                if (privacy.appLockEnabled && !currentUserId.isNullOrBlank() && !isUnlocked) {
                    AppLockOverlay(onUnlockAttempt = viewModel::unlockWithPin)
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                )
            }

            if (showSetupInfoDialog) {
                AlertDialog(
                    onDismissRequest = { showSetupInfoDialog = false },
                    title = { Text(strings.setupInfoTitle) },
                    text = { Text(strings.setupInfoBody) },
                    confirmButton = {
                        TextButton(onClick = { showSetupInfoDialog = false }) {
                            Text(strings.ok)
                        }
                    }
                )
            }

            if (showUpdateDialog) {
                NewUpdateAvailableDialog(
                    state = updateState,
                    onUpdateNow = { release ->
                        updateManager.startDownloadAndInstall(release)
                    },
                    onRetry = { release, cachedPath ->
                        if (release != null) {
                            updateManager.retryInstallCachedOrDownload(release, cachedPath)
                        } else {
                            updateManager.checkForUpdate(
                                repoInput = githubUpdateRepo,
                                lastKnownTag = null,
                                showDialogIfUpToDateOrError = true
                            )
                        }
                    },
                    onCancelDownload = updateManager::cancelDownload,
                    onOpenPermissionSettings = updateManager::openInstallPermissionSettings,
                    onDismiss = {
                        val current = updateState
                        if (current is AppUpdateUiState.UpdateAvailable) {
                            viewModel.setLastSkippedUpdateTag(current.release.tagName)
                        }
                        updateManager.dismissDialog()
                    }
                )
            }

            if (showIndianMusicExplorer) {
                IndianMusicExplorerSheet(
                    songs = indianSongs,
                    isLoading = isLoadingIndianSongs,
                    selectedCategory = selectedSongCategory,
                    selectedSource = selectedSongSource,
                    searchQuery = songSearchQuery,
                    savedSongIds = savedSongIds,
                    profileSongId = profileSongId,
                    songClips = songClips,
                    onSaveSongClip = viewModel::saveSongClip,
                    onSelectCategory = viewModel::selectSongCategory,
                    onSelectSource = viewModel::selectSongSource,
                    onSearch = viewModel::searchIndianSongs,
                    onToggleSaveSong = { song ->
                        viewModel.toggleSaveSong(song.id, song.title)
                    },
                    onSetProfileSong = { song ->
                        viewModel.setProfileSong(song.id, song.title)
                    },
                    onDismiss = { showIndianMusicExplorer = false }
                )
            }

            editorRequest?.let { (uri, target, fx) ->
                MediaStudioEditorScreen(
                    mediaUri = uri,
                    target = target,
                    initialFilter = fx.first,
                    initialBeautyGlow = fx.second,
                    onClose = { editorRequest = null },
                    onPublishPhoto = { exportedUri, mediaTarget, caption, songId ->
                        editorRequest = null
                        if (mediaTarget == StudioMediaTarget.STORY) {
                            viewModel.createStory(exportedUri, caption, songId)
                        } else {
                            viewModel.createPost(exportedUri, caption, songId)
                        }
                    },
                    onPublishReel = { videoUri, caption, musicLabel, fontStyleId ->
                        editorRequest = null
                        viewModel.createReel(videoUri, caption, musicLabel, fontStyleId, strings.reelPosted)
                    }
                )
            }
        }
    }
}
