package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class MessageType {
    TEXT,
    IMAGE,
    VIDEO,
    VOICE,
    STICKER
}

enum class DeliveryStatus {
    SENT,
    DELIVERED,
    READ
}

enum class BubbleShapeType(val labelEn: String, val labelHi: String) {
    ROUNDED("Rounded", "गोल"),
    TAIL("Classic Tail", "टेल बबल"),
    PILL("Pill", "पिल"),
    SOFT_CLOUD("Soft Cloud", "सॉफ्ट क्लाउड"),
    SHARP("Sharp Modern", "शार्प मॉडर्न")
}

enum class WallpaperType(val labelEn: String, val labelHi: String) {
    NONE("Theme Default", "थीम डिफ़ॉल्ट"),
    AURORA("Aurora Glow", "ऑरोरा ग्लो"),
    PASTEL("Pastel Clouds", "पेस्टल क्लाउड्स"),
    LUXURY("Gold Deco", "गोल्ड डेको"),
    SUBTLE_DOTS("Subtle Dots", "सूक्ष्म डॉट्स"),
    GRID_LINES("Soft Grid", "सॉफ्ट ग्रिड")
}

enum class ThemeCategory(val labelEn: String, val labelHi: String) {
    ALL("All", "सभी"),
    DARK("Dark", "डार्क"),
    LIGHT("Light", "लाइट"),
    NEON("Neon", "नियॉन"),
    PINK("Pink", "पिंक"),
    PURPLE("Purple", "पर्पल"),
    BLUE("Blue", "ब्लू"),
    GREEN("Green", "ग्रीन"),
    LUXURY("Luxury", "लक्ज़री")
}

enum class AppLanguage(val code: String, val displayName: String) {
    EN("en", "English"),
    HI("hi", "हिन्दी")
}

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["email"], unique = true),
        Index(value = ["username"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val username: String,
    val displayName: String,
    val bio: String = "",
    val photoUri: String? = null,
    val passwordHash: String,
    val passwordSalt: String,
    val isOnline: Boolean = true,
    val lastSeenMs: Long = System.currentTimeMillis(),
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val isGroup: Boolean = false,
    val groupName: String? = null,
    val groupPhotoUri: String? = null,
    val groupDescription: String = "",
    val createdByUserId: String,
    val lastMessagePreview: String = "",
    val lastMessageTimestampMs: Long = System.currentTimeMillis(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "conversation_members",
    primaryKeys = ["conversationId", "userId"],
    indices = [Index(value = ["userId"])]
)
data class ConversationMemberEntity(
    val conversationId: String,
    val userId: String,
    val role: String = "MEMBER", // ADMIN or MEMBER
    val joinedAtMs: Long = System.currentTimeMillis(),
    val typingUntilMs: Long = 0L
)

@Entity(
    tableName = "messages",
    indices = [Index(value = ["conversationId", "timestampMs"])]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val type: String = MessageType.TEXT.name,
    val textContent: String = "",
    val mediaUri: String? = null,
    val audioDurationMs: Long = 0L,
    val stickerLabel: String? = null,
    val replyToMessageId: String? = null,
    val replyToPreview: String? = null,
    val replyToSenderName: String? = null,
    val status: String = DeliveryStatus.READ.name,
    val isEdited: Boolean = false,
    val isDeleted: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
    val editedAtMs: Long? = null
)

@Entity(
    tableName = "message_reactions",
    primaryKeys = ["messageId", "userId"],
    indices = [Index(value = ["messageId"])]
)
data class MessageReactionEntity(
    val messageId: String,
    val userId: String,
    val emoji: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "blocked_users",
    primaryKeys = ["blockerUserId", "blockedUserId"],
    indices = [Index(value = ["blockerUserId"])]
)
data class BlockedUserEntity(
    val blockerUserId: String,
    val blockedUserId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "user_reports",
    indices = [Index(value = ["reporterUserId"])]
)
data class UserReportEntity(
    @PrimaryKey val id: String,
    val reporterUserId: String,
    val reportedUserId: String,
    val conversationId: String? = null,
    val reason: String,
    val details: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
)

data class PublicUserProfile(
    val id: String,
    val username: String,
    val displayName: String,
    val bio: String,
    val photoUri: String?,
    val isOnline: Boolean,
    val lastSeenMs: Long,
    val email: String = ""
)

fun UserEntity.toPublicProfile(includeEmail: Boolean = false): PublicUserProfile =
    PublicUserProfile(
        id = id,
        username = username,
        displayName = displayName,
        bio = bio,
        photoUri = photoUri,
        isOnline = isOnline,
        lastSeenMs = lastSeenMs,
        email = if (includeEmail) email else ""
    )

data class ConversationListItem(
    val conversation: ConversationEntity,
    val title: String,
    val subtitle: String,
    val avatarUri: String?,
    val otherUser: PublicUserProfile? = null,
    val memberCount: Int = 1,
    val isBlocked: Boolean = false
)

data class MessageUiItem(
    val message: MessageEntity,
    val senderName: String,
    val senderPhotoUri: String?,
    val isMine: Boolean,
    val reactions: Map<String, Int> = emptyMap(),
    val myReaction: String? = null
)

data class ChatCustomizationPrefs(
    val selectedThemeId: String = "midnight_vibe",
    val useCustomColors: Boolean = false,
    val customBgColorHex: String = "#0E1020",
    val useCustomGradient: Boolean = true,
    val customGradientStartHex: String = "#141838",
    val customGradientEndHex: String = "#27143D",
    val customSentBubbleHex: String = "#7C5CFF",
    val customReceivedBubbleHex: String = "#1E223D",
    val bubbleShape: BubbleShapeType = BubbleShapeType.TAIL,
    val wallpaper: WallpaperType = WallpaperType.NONE,
    val selectedFontId: String = "plus_jakarta_sans",
    val fontSizeScale: Float = 1.0f
)

data class PrivacySettings(
    val showOnlineStatus: Boolean = true,
    val showLastSeen: Boolean = true,
    val readReceipts: Boolean = true,
    val typingIndicatorEnabled: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPinHash: String? = null
)

data class NotificationSettings(
    val notificationsEnabled: Boolean = true,
    val messageSound: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val previewInNotifications: Boolean = true,
    val mediaAutoDownload: Boolean = true
)
