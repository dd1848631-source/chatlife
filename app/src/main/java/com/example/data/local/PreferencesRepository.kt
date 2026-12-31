package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.BubbleShapeType
import com.example.data.model.ChatCustomizationPrefs
import com.example.data.model.NotificationSettings
import com.example.data.model.PremiumSettings
import com.example.data.model.PrivacySettings
import com.example.data.model.WallpaperType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chatVibeDataStore: DataStore<Preferences> by preferencesDataStore(name = "chatvibe_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val CURRENT_USER_ID = stringPreferencesKey("current_user_id")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")

        val THEME_ID = stringPreferencesKey("theme_id")
        val USE_CUSTOM_COLORS = booleanPreferencesKey("use_custom_colors")
        val CUSTOM_BG_HEX = stringPreferencesKey("custom_bg_hex")
        val USE_CUSTOM_GRADIENT = booleanPreferencesKey("use_custom_gradient")
        val CUSTOM_GRADIENT_START = stringPreferencesKey("custom_gradient_start")
        val CUSTOM_GRADIENT_END = stringPreferencesKey("custom_gradient_end")
        val CUSTOM_SENT_BUBBLE = stringPreferencesKey("custom_sent_bubble")
        val CUSTOM_RECEIVED_BUBBLE = stringPreferencesKey("custom_received_bubble")
        val BUBBLE_SHAPE = stringPreferencesKey("bubble_shape")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val FONT_ID = stringPreferencesKey("font_id")
        val FONT_SIZE_SCALE = floatPreferencesKey("font_size_scale")
        val KEYBOARD_FONT_ID = stringPreferencesKey("keyboard_font_id")

        val SHOW_ONLINE_STATUS = booleanPreferencesKey("show_online_status")
        val SHOW_LAST_SEEN = booleanPreferencesKey("show_last_seen")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
        val TYPING_INDICATOR = booleanPreferencesKey("typing_indicator")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")

        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val MESSAGE_SOUND = booleanPreferencesKey("message_sound")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val PREVIEW_IN_NOTIFICATIONS = booleanPreferencesKey("preview_in_notifications")
        val MEDIA_AUTO_DOWNLOAD = booleanPreferencesKey("media_auto_download")

        val SAVED_REEL_IDS = stringSetPreferencesKey("saved_reel_ids")
        val FOLLOWED_CREATORS = stringSetPreferencesKey("followed_creators")
        val REEL_PLAYBACK_SPEED = floatPreferencesKey("reel_playback_speed")
        val REEL_AUTO_SCROLL = booleanPreferencesKey("reel_auto_scroll")

        val SAVED_SONG_IDS = stringSetPreferencesKey("saved_song_ids")
        val PROFILE_SONG_ID = stringPreferencesKey("profile_song_id")
        val PROFILE_WEBSITE = stringPreferencesKey("profile_website")

        val SAVED_POST_IDS = stringSetPreferencesKey("saved_post_ids")
        val SEEN_STORY_IDS = stringSetPreferencesKey("seen_story_ids")

        val GITHUB_UPDATE_REPO = stringPreferencesKey("github_update_repo")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val LAST_SKIPPED_UPDATE_TAG = stringPreferencesKey("last_skipped_update_tag")
        val SAVED_DYNAMIC_SONGS_JSON = stringPreferencesKey("saved_dynamic_songs_json")
        val SONG_CLIPS_JSON = stringPreferencesKey("song_clips_json")

        val PREMIUM_ACTIVE = booleanPreferencesKey("premium_active")
        val PREMIUM_PLAN_ID = stringPreferencesKey("premium_plan_id")
        val PREMIUM_EXPIRES_AT_MS = longPreferencesKey("premium_expires_at_ms")
        val PREMIUM_CUSTOM_BRAND_ICON = stringPreferencesKey("premium_custom_brand_icon")
        val PREMIUM_GOLD_BADGE = booleanPreferencesKey("premium_gold_badge")
        val PREMIUM_GOLD_RING = booleanPreferencesKey("premium_gold_ring")
        val PREMIUM_HD_AUDIO = booleanPreferencesKey("premium_hd_audio")
        val PREMIUM_STEALTH_PRIVACY = booleanPreferencesKey("premium_stealth_privacy")

        val DATA_SAVER_ENABLED = booleanPreferencesKey("data_saver_enabled")
        val USER_NOTE_TEXT = stringPreferencesKey("user_note_text")
    }

    val currentUserId: Flow<String?> = context.chatVibeDataStore.data.map { it[Keys.CURRENT_USER_ID] }

    val appLanguage: Flow<AppLanguage> = context.chatVibeDataStore.data.map { prefs ->
        val code = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.EN.code
        AppLanguage.entries.firstOrNull { it.code == code } ?: AppLanguage.EN
    }

    val customization: Flow<ChatCustomizationPrefs> = context.chatVibeDataStore.data.map { prefs ->
        ChatCustomizationPrefs(
            selectedThemeId = prefs[Keys.THEME_ID] ?: "midnight_vibe",
            useCustomColors = prefs[Keys.USE_CUSTOM_COLORS] ?: false,
            customBgColorHex = prefs[Keys.CUSTOM_BG_HEX] ?: "#0E1020",
            useCustomGradient = prefs[Keys.USE_CUSTOM_GRADIENT] ?: true,
            customGradientStartHex = prefs[Keys.CUSTOM_GRADIENT_START] ?: "#141838",
            customGradientEndHex = prefs[Keys.CUSTOM_GRADIENT_END] ?: "#27143D",
            customSentBubbleHex = prefs[Keys.CUSTOM_SENT_BUBBLE] ?: "#7C5CFF",
            customReceivedBubbleHex = prefs[Keys.CUSTOM_RECEIVED_BUBBLE] ?: "#1E223D",
            bubbleShape = BubbleShapeType.entries.firstOrNull { it.name == prefs[Keys.BUBBLE_SHAPE] }
                ?: BubbleShapeType.TAIL,
            wallpaper = WallpaperType.entries.firstOrNull { it.name == prefs[Keys.WALLPAPER] }
                ?: WallpaperType.NONE,
            selectedFontId = prefs[Keys.FONT_ID] ?: "plus_jakarta_sans",
            fontSizeScale = (prefs[Keys.FONT_SIZE_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            keyboardFontStyleId = prefs[Keys.KEYBOARD_FONT_ID] ?: "normal"
        )
    }

    val privacySettings: Flow<PrivacySettings> = context.chatVibeDataStore.data.map { prefs ->
        PrivacySettings(
            showOnlineStatus = prefs[Keys.SHOW_ONLINE_STATUS] ?: true,
            showLastSeen = prefs[Keys.SHOW_LAST_SEEN] ?: true,
            readReceipts = prefs[Keys.READ_RECEIPTS] ?: true,
            typingIndicatorEnabled = prefs[Keys.TYPING_INDICATOR] ?: true,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: false,
            appLockPinHash = prefs[Keys.APP_LOCK_PIN_HASH]
        )
    }

    val notificationSettings: Flow<NotificationSettings> = context.chatVibeDataStore.data.map { prefs ->
        NotificationSettings(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            messageSound = prefs[Keys.MESSAGE_SOUND] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            previewInNotifications = prefs[Keys.PREVIEW_IN_NOTIFICATIONS] ?: true,
            mediaAutoDownload = prefs[Keys.MEDIA_AUTO_DOWNLOAD] ?: true
        )
    }

    val savedReelIds: Flow<Set<String>> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.SAVED_REEL_IDS] ?: emptySet()
    }

    val followedCreators: Flow<Set<String>> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.FOLLOWED_CREATORS] ?: emptySet()
    }

    val reelPlaybackSpeed: Flow<Float> = context.chatVibeDataStore.data.map { prefs ->
        (prefs[Keys.REEL_PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f)
    }

    val reelAutoScroll: Flow<Boolean> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.REEL_AUTO_SCROLL] ?: false
    }

    val savedSongIds: Flow<Set<String>> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.SAVED_SONG_IDS] ?: emptySet()
    }

    val profileSongId: Flow<String?> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.PROFILE_SONG_ID]
    }

    val profileWebsite: Flow<String> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.PROFILE_WEBSITE] ?: ""
    }

    val savedPostIds: Flow<Set<String>> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.SAVED_POST_IDS] ?: emptySet()
    }

    val seenStoryIds: Flow<Set<String>> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.SEEN_STORY_IDS] ?: emptySet()
    }

    val githubUpdateRepo: Flow<String> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.GITHUB_UPDATE_REPO]?.takeIf { it.isNotBlank() }
            ?: com.example.update.AppUpdateConfig.DEFAULT_GITHUB_REPO
    }

    val autoCheckUpdates: Flow<Boolean> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.AUTO_CHECK_UPDATES] ?: true
    }

    val lastSkippedUpdateTag: Flow<String?> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.LAST_SKIPPED_UPDATE_TAG]
    }

    val savedDynamicSongsJson: Flow<String?> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.SAVED_DYNAMIC_SONGS_JSON]
    }

    val songClipsJson: Flow<String?> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.SONG_CLIPS_JSON]
    }

    val premiumSettings: Flow<PremiumSettings> = context.chatVibeDataStore.data.map { prefs ->
        PremiumSettings(
            isActive = prefs[Keys.PREMIUM_ACTIVE] ?: false,
            planId = prefs[Keys.PREMIUM_PLAN_ID] ?: "popular_79",
            expiresAtMs = prefs[Keys.PREMIUM_EXPIRES_AT_MS] ?: 0L,
            customBrandIconPath = prefs[Keys.PREMIUM_CUSTOM_BRAND_ICON],
            showGoldBadge = prefs[Keys.PREMIUM_GOLD_BADGE] ?: true,
            showGoldRing = prefs[Keys.PREMIUM_GOLD_RING] ?: true,
            hdAudioBoost = prefs[Keys.PREMIUM_HD_AUDIO] ?: true,
            stealthPrivacy = prefs[Keys.PREMIUM_STEALTH_PRIVACY] ?: false
        )
    }

    val dataSaverEnabled: Flow<Boolean> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.DATA_SAVER_ENABLED] ?: false
    }

    val userNoteText: Flow<String> = context.chatVibeDataStore.data.map { prefs ->
        prefs[Keys.USER_NOTE_TEXT] ?: ""
    }

    suspend fun setSongClipsJson(json: String) {
        context.chatVibeDataStore.edit { it[Keys.SONG_CLIPS_JSON] = json }
    }

    suspend fun setCurrentUserId(userId: String?) {
        context.chatVibeDataStore.edit { prefs ->
            if (userId == null) prefs.remove(Keys.CURRENT_USER_ID)
            else prefs[Keys.CURRENT_USER_ID] = userId
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.chatVibeDataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.chatVibeDataStore.edit { it[Keys.ONBOARDING_SEEN] = seen }
    }

    suspend fun saveCustomization(prefsValue: ChatCustomizationPrefs) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = prefsValue.selectedThemeId
            prefs[Keys.USE_CUSTOM_COLORS] = prefsValue.useCustomColors
            prefs[Keys.CUSTOM_BG_HEX] = prefsValue.customBgColorHex
            prefs[Keys.USE_CUSTOM_GRADIENT] = prefsValue.useCustomGradient
            prefs[Keys.CUSTOM_GRADIENT_START] = prefsValue.customGradientStartHex
            prefs[Keys.CUSTOM_GRADIENT_END] = prefsValue.customGradientEndHex
            prefs[Keys.CUSTOM_SENT_BUBBLE] = prefsValue.customSentBubbleHex
            prefs[Keys.CUSTOM_RECEIVED_BUBBLE] = prefsValue.customReceivedBubbleHex
            prefs[Keys.BUBBLE_SHAPE] = prefsValue.bubbleShape.name
            prefs[Keys.WALLPAPER] = prefsValue.wallpaper.name
            prefs[Keys.FONT_ID] = prefsValue.selectedFontId
            prefs[Keys.FONT_SIZE_SCALE] = prefsValue.fontSizeScale.coerceIn(0.85f, 1.35f)
            prefs[Keys.KEYBOARD_FONT_ID] = prefsValue.keyboardFontStyleId
        }
    }

    suspend fun resetThemeToDefault() {
        saveCustomization(ChatCustomizationPrefs())
    }

    suspend fun updatePrivacy(settings: PrivacySettings) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.SHOW_ONLINE_STATUS] = settings.showOnlineStatus
            prefs[Keys.SHOW_LAST_SEEN] = settings.showLastSeen
            prefs[Keys.READ_RECEIPTS] = settings.readReceipts
            prefs[Keys.TYPING_INDICATOR] = settings.typingIndicatorEnabled
            prefs[Keys.APP_LOCK_ENABLED] = settings.appLockEnabled
            if (settings.appLockPinHash == null) prefs.remove(Keys.APP_LOCK_PIN_HASH)
            else prefs[Keys.APP_LOCK_PIN_HASH] = settings.appLockPinHash
        }
    }

    suspend fun updateNotifications(settings: NotificationSettings) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.MESSAGE_SOUND] = settings.messageSound
            prefs[Keys.VIBRATION_ENABLED] = settings.vibrationEnabled
            prefs[Keys.PREVIEW_IN_NOTIFICATIONS] = settings.previewInNotifications
            prefs[Keys.MEDIA_AUTO_DOWNLOAD] = settings.mediaAutoDownload
        }
    }

    suspend fun toggleSavedReel(reelId: String): Boolean {
        var nowSaved = false
        context.chatVibeDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_REEL_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(reelId)) {
                current.remove(reelId)
                nowSaved = false
            } else {
                current.add(reelId)
                nowSaved = true
            }
            prefs[Keys.SAVED_REEL_IDS] = current
        }
        return nowSaved
    }

    suspend fun toggleFollowCreator(username: String): Boolean {
        var nowFollowing = false
        context.chatVibeDataStore.edit { prefs ->
            val current = prefs[Keys.FOLLOWED_CREATORS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(username)) {
                current.remove(username)
                nowFollowing = false
            } else {
                current.add(username)
                nowFollowing = true
            }
            prefs[Keys.FOLLOWED_CREATORS] = current
        }
        return nowFollowing
    }

    suspend fun setReelPlaybackSpeed(speed: Float) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.REEL_PLAYBACK_SPEED] = speed.coerceIn(0.5f, 2.0f)
        }
    }

    suspend fun setReelAutoScroll(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.REEL_AUTO_SCROLL] = enabled
        }
    }

    suspend fun toggleSavedSong(songId: String): Boolean {
        var nowSaved = false
        context.chatVibeDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_SONG_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(songId)) {
                current.remove(songId)
                nowSaved = false
            } else {
                current.add(songId)
                nowSaved = true
            }
            prefs[Keys.SAVED_SONG_IDS] = current
        }
        return nowSaved
    }

    suspend fun setProfileSongId(songId: String?) {
        context.chatVibeDataStore.edit { prefs ->
            if (songId.isNullOrBlank()) prefs.remove(Keys.PROFILE_SONG_ID)
            else prefs[Keys.PROFILE_SONG_ID] = songId
        }
    }

    suspend fun setProfileWebsite(website: String) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.PROFILE_WEBSITE] = website.trim().take(120)
        }
    }

    suspend fun toggleSavedPost(postId: String): Boolean {
        var nowSaved = false
        context.chatVibeDataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_POST_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(postId)) {
                current.remove(postId)
                nowSaved = false
            } else {
                current.add(postId)
                nowSaved = true
            }
            prefs[Keys.SAVED_POST_IDS] = current
        }
        return nowSaved
    }

    suspend fun markStorySeen(storyId: String) {
        context.chatVibeDataStore.edit { prefs ->
            val current = prefs[Keys.SEEN_STORY_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.add(storyId)) {
                prefs[Keys.SEEN_STORY_IDS] = current
            }
        }
    }

    suspend fun setGithubUpdateRepo(repo: String) {
        val trimmed = repo.trim()
        context.chatVibeDataStore.edit { prefs ->
            if (trimmed.isEmpty()) {
                prefs.remove(Keys.GITHUB_UPDATE_REPO)
            } else {
                prefs[Keys.GITHUB_UPDATE_REPO] = trimmed
            }
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.AUTO_CHECK_UPDATES] = enabled
        }
    }

    suspend fun setLastSkippedUpdateTag(tag: String?) {
        context.chatVibeDataStore.edit { prefs ->
            if (tag.isNullOrBlank()) prefs.remove(Keys.LAST_SKIPPED_UPDATE_TAG)
            else prefs[Keys.LAST_SKIPPED_UPDATE_TAG] = tag.trim()
        }
    }

    suspend fun setSavedDynamicSongsJson(rawJson: String) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.SAVED_DYNAMIC_SONGS_JSON] = rawJson
        }
    }

    suspend fun activatePremium(planId: String, expiresAtMs: Long) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.PREMIUM_ACTIVE] = true
            prefs[Keys.PREMIUM_PLAN_ID] = planId
            prefs[Keys.PREMIUM_EXPIRES_AT_MS] = expiresAtMs
        }
    }

    suspend fun disablePremium() {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.PREMIUM_ACTIVE] = false
            prefs[Keys.PREMIUM_STEALTH_PRIVACY] = false
        }
    }

    suspend fun setCustomBrandIconPath(path: String?) {
        context.chatVibeDataStore.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(Keys.PREMIUM_CUSTOM_BRAND_ICON)
            else prefs[Keys.PREMIUM_CUSTOM_BRAND_ICON] = path
        }
    }

    suspend fun setPremiumGoldBadge(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs -> prefs[Keys.PREMIUM_GOLD_BADGE] = enabled }
    }

    suspend fun setPremiumGoldRing(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs -> prefs[Keys.PREMIUM_GOLD_RING] = enabled }
    }

    suspend fun setPremiumHdAudio(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs -> prefs[Keys.PREMIUM_HD_AUDIO] = enabled }
    }

    suspend fun setPremiumStealthPrivacy(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.PREMIUM_STEALTH_PRIVACY] = enabled
            if (enabled) {
                prefs[Keys.SHOW_ONLINE_STATUS] = false
                prefs[Keys.SHOW_LAST_SEEN] = false
                prefs[Keys.READ_RECEIPTS] = false
            } else {
                prefs[Keys.SHOW_ONLINE_STATUS] = true
                prefs[Keys.SHOW_LAST_SEEN] = true
                prefs[Keys.READ_RECEIPTS] = true
            }
        }
    }

    suspend fun setDataSaverEnabled(enabled: Boolean) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.DATA_SAVER_ENABLED] = enabled
        }
    }

    suspend fun setUserNoteText(note: String) {
        context.chatVibeDataStore.edit { prefs ->
            prefs[Keys.USER_NOTE_TEXT] = note.trim().take(60)
        }
    }
}
