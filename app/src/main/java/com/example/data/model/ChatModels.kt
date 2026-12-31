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

enum class LanguageRegion(val label: String) {
    ALL("All"),
    SOUTH_ASIA("India & South Asia"),
    ASIA_PACIFIC("Asia & Pacific"),
    EUROPE("Europe"),
    MIDDLE_EAST("Middle East"),
    AFRICA("Africa"),
    AMERICAS("Americas")
}

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val englishName: String,
    val countryHint: String,
    val flag: String,
    val region: LanguageRegion,
    val isRtl: Boolean = false
) {
    // Global & Americas
    EN("en", "English", "English", "Global / USA / UK / India", "🌐", LanguageRegion.AMERICAS),
    ES("es", "Español", "Spanish", "Spain, Mexico, Latin America", "🇪🇸", LanguageRegion.AMERICAS),
    PT("pt", "Português", "Portuguese", "Brazil, Portugal", "🇧🇷", LanguageRegion.AMERICAS),
    FR("fr", "Français", "French", "France, Canada, Africa", "🇫🇷", LanguageRegion.EUROPE),
    DE("de", "Deutsch", "German", "Germany, Austria, Switzerland", "🇩🇪", LanguageRegion.EUROPE),

    // India & South Asia
    HI("hi", "हिन्दी", "Hindi", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    BN("bn", "বাংলা", "Bengali", "India, Bangladesh", "🇧🇩", LanguageRegion.SOUTH_ASIA),
    MR("mr", "मराठी", "Marathi", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    TE("te", "తెలుగు", "Telugu", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    TA("ta", "தமிழ்", "Tamil", "India, Sri Lanka, Singapore", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    GU("gu", "ગુજરાતી", "Gujarati", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    KN("kn", "ಕನ್ನಡ", "Kannada", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    ML("ml", "മലയാളം", "Malayalam", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi", "India, Pakistan", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    OR("or", "ଓଡ଼ିଆ", "Odia", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    AS("as", "অসমীয়া", "Assamese", "India", "🇮🇳", LanguageRegion.SOUTH_ASIA),
    UR("ur", "اردو", "Urdu", "Pakistan, India", "🇵🇰", LanguageRegion.SOUTH_ASIA, isRtl = true),
    NE("ne", "नेपाली", "Nepali", "Nepal, India", "🇳🇵", LanguageRegion.SOUTH_ASIA),
    SI("si", "සිංහල", "Sinhala", "Sri Lanka", "🇱🇰", LanguageRegion.SOUTH_ASIA),

    // Asia & Pacific
    ZH("zh", "中文 (简体)", "Chinese (Simplified)", "China, Singapore", "🇨🇳", LanguageRegion.ASIA_PACIFIC),
    ZH_TW("zh-TW", "中文 (繁體)", "Chinese (Traditional)", "Taiwan, Hong Kong", "🇹🇼", LanguageRegion.ASIA_PACIFIC),
    JA("ja", "日本語", "Japanese", "Japan", "🇯🇵", LanguageRegion.ASIA_PACIFIC),
    KO("ko", "한국어", "Korean", "South Korea", "🇰🇷", LanguageRegion.ASIA_PACIFIC),
    ID("id", "Bahasa Indonesia", "Indonesian", "Indonesia", "🇮🇩", LanguageRegion.ASIA_PACIFIC),
    MS("ms", "Bahasa Melayu", "Malay", "Malaysia, Brunei", "🇲🇾", LanguageRegion.ASIA_PACIFIC),
    FIL("fil", "Filipino", "Filipino / Tagalog", "Philippines", "🇵🇭", LanguageRegion.ASIA_PACIFIC),
    VI("vi", "Tiếng Việt", "Vietnamese", "Vietnam", "🇻🇳", LanguageRegion.ASIA_PACIFIC),
    TH("th", "ไทย", "Thai", "Thailand", "🇹🇭", LanguageRegion.ASIA_PACIFIC),
    MY("my", "မြန်မာ", "Burmese", "Myanmar", "🇲🇲", LanguageRegion.ASIA_PACIFIC),
    KM("km", "ខ្មែរ", "Khmer", "Cambodia", "🇰🇭", LanguageRegion.ASIA_PACIFIC),
    KK("kk", "Қазақша", "Kazakh", "Kazakhstan", "🇰🇿", LanguageRegion.ASIA_PACIFIC),
    UZ("uz", "Oʻzbekcha", "Uzbek", "Uzbekistan", "🇺🇿", LanguageRegion.ASIA_PACIFIC),
    AZ("az", "Azərbaycan", "Azerbaijani", "Azerbaijan", "🇦🇿", LanguageRegion.ASIA_PACIFIC),

    // Middle East & North Africa
    AR("ar", "العربية", "Arabic", "Saudi Arabia, UAE, Egypt, MENA", "🇸🇦", LanguageRegion.MIDDLE_EAST, isRtl = true),
    FA("fa", "فارسی", "Persian (Farsi)", "Iran, Afghanistan", "🇮🇷", LanguageRegion.MIDDLE_EAST, isRtl = true),
    PS("ps", "پښتو", "Pashto", "Afghanistan, Pakistan", "🇦🇫", LanguageRegion.MIDDLE_EAST, isRtl = true),
    TR("tr", "Türkçe", "Turkish", "Turkey, Cyprus", "🇹🇷", LanguageRegion.MIDDLE_EAST),
    HE("he", "עברית", "Hebrew", "Israel", "🇮🇱", LanguageRegion.MIDDLE_EAST, isRtl = true),

    // Europe
    IT("it", "Italiano", "Italian", "Italy, Switzerland", "🇮🇹", LanguageRegion.EUROPE),
    NL("nl", "Nederlands", "Dutch", "Netherlands, Belgium", "🇳🇱", LanguageRegion.EUROPE),
    RU("ru", "Русский", "Russian", "Russia, Belarus, Central Asia", "🇷🇺", LanguageRegion.EUROPE),
    UK("uk", "Українська", "Ukrainian", "Ukraine", "🇺🇦", LanguageRegion.EUROPE),
    PL("pl", "Polski", "Polish", "Poland", "🇵🇱", LanguageRegion.EUROPE),
    CS("cs", "Čeština", "Czech", "Czechia", "🇨🇿", LanguageRegion.EUROPE),
    SK("sk", "Slovenčina", "Slovak", "Slovakia", "🇸🇰", LanguageRegion.EUROPE),
    HU("hu", "Magyar", "Hungarian", "Hungary", "🇭🇺", LanguageRegion.EUROPE),
    RO("ro", "Română", "Romanian", "Romania, Moldova", "🇷🇴", LanguageRegion.EUROPE),
    BG("bg", "Български", "Bulgarian", "Bulgaria", "🇧🇬", LanguageRegion.EUROPE),
    EL("el", "Ελληνικά", "Greek", "Greece, Cyprus", "🇬🇷", LanguageRegion.EUROPE),
    SV("sv", "Svenska", "Swedish", "Sweden", "🇸🇪", LanguageRegion.EUROPE),
    NB("nb", "Norsk", "Norwegian", "Norway", "🇳🇴", LanguageRegion.EUROPE),
    DA("da", "Dansk", "Danish", "Denmark", "🇩🇰", LanguageRegion.EUROPE),
    FI("fi", "Suomi", "Finnish", "Finland", "🇫🇮", LanguageRegion.EUROPE),
    HR("hr", "Hrvatski", "Croatian", "Croatia", "🇭🇷", LanguageRegion.EUROPE),
    SR("sr", "Српски", "Serbian", "Serbia", "🇷🇸", LanguageRegion.EUROPE),
    CA("ca", "Català", "Catalan", "Spain (Catalonia), Andorra", "🇪🇸", LanguageRegion.EUROPE),

    // Africa
    SW("sw", "Kiswahili", "Swahili", "Kenya, Tanzania, East Africa", "🇰🇪", LanguageRegion.AFRICA),
    AF("af", "Afrikaans", "Afrikaans", "South Africa, Namibia", "🇿🇦", LanguageRegion.AFRICA),
    HA("ha", "Hausa", "Hausa", "Nigeria, Niger, West Africa", "🇳🇬", LanguageRegion.AFRICA),
    YO("yo", "Yorùbá", "Yoruba", "Nigeria, Benin", "🇳🇬", LanguageRegion.AFRICA),
    AM("am", "አማርኛ", "Amharic", "Ethiopia", "🇪🇹", LanguageRegion.AFRICA)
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
    val fontSizeScale: Float = 1.0f,
    val keyboardFontStyleId: String = "normal"
)

@Entity(
    tableName = "reels",
    indices = [Index(value = ["createdAtMs"])]
)
data class ReelEntity(
    @PrimaryKey val id: String,
    val authorUserId: String,
    val videoPath: String,
    val caption: String = "",
    val musicLabel: String = "",
    val fontStyleId: String = "plus_jakarta_sans",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reel_likes",
    primaryKeys = ["reelId", "userId"],
    indices = [Index(value = ["reelId"])]
)
data class ReelLikeEntity(
    val reelId: String,
    val userId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reel_comments",
    indices = [Index(value = ["reelId", "createdAtMs"])]
)
data class ReelCommentEntity(
    @PrimaryKey val id: String,
    val reelId: String,
    val authorUserId: String,
    val text: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class ReelUiItem(
    val reel: ReelEntity,
    val authorName: String,
    val authorUsername: String,
    val authorPhotoUri: String?,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val isMine: Boolean = false
)

data class ReelCommentUiItem(
    val comment: ReelCommentEntity,
    val authorName: String,
    val authorUsername: String,
    val authorPhotoUri: String?,
    val isMine: Boolean = false
)

@Entity(
    tableName = "posts",
    indices = [Index(value = ["createdAtMs"])]
)
data class PostEntity(
    @PrimaryKey val id: String,
    val authorUserId: String,
    val imagePath: String,
    val caption: String = "",
    val songId: String? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "post_likes",
    primaryKeys = ["postId", "userId"],
    indices = [Index(value = ["postId"])]
)
data class PostLikeEntity(
    val postId: String,
    val userId: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "post_comments",
    indices = [Index(value = ["postId", "createdAtMs"])]
)
data class PostCommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorUserId: String,
    val text: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class PostCommentUiItem(
    val comment: PostCommentEntity,
    val authorName: String,
    val authorUsername: String,
    val authorPhotoUri: String?,
    val isMine: Boolean = false
)

data class PostUiItem(
    val post: PostEntity,
    val authorName: String,
    val authorUsername: String,
    val authorPhotoUri: String?,
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val isMine: Boolean = false,
    val location: String = "",
    val isAuto: Boolean = false
)

@Entity(
    tableName = "stories",
    indices = [Index(value = ["createdAtMs"])]
)
data class StoryEntity(
    @PrimaryKey val id: String,
    val authorUserId: String,
    val imagePath: String,
    val caption: String = "",
    val songId: String? = null,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class StoryUiItem(
    val story: StoryEntity,
    val authorName: String,
    val authorUsername: String,
    val authorPhotoUri: String?,
    val isMine: Boolean = false,
    val isAuto: Boolean = false
)

enum class WatchHistoryType {
    REEL,
    POST,
    STORY,
    SONG
}

@Entity(
    tableName = "watch_history",
    indices = [
        Index(value = ["userId", "watchedAtMs"]),
        Index(value = ["itemType", "itemId"])
    ]
)
data class WatchHistoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val itemType: String,
    val itemId: String,
    val title: String,
    val subtitle: String = "",
    val mediaPath: String? = null,
    val songId: String? = null,
    val watchedAtMs: Long = System.currentTimeMillis()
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
