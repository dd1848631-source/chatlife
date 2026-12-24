package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.BubbleShapeType
import com.example.data.model.ChatCustomizationPrefs
import com.example.data.model.NotificationSettings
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
            fontSizeScale = (prefs[Keys.FONT_SIZE_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f)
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
}
