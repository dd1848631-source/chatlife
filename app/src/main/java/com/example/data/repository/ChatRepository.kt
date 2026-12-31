package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.util.Patterns
import com.example.data.local.ChatVibeDao
import com.example.data.model.BlockedUserEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.ConversationListItem
import com.example.data.model.ConversationMemberEntity
import com.example.data.model.DeliveryStatus
import com.example.data.model.MessageEntity
import com.example.data.model.MessageReactionEntity
import com.example.data.model.MessageType
import com.example.data.model.MessageUiItem
import com.example.data.model.PostCommentEntity
import com.example.data.model.PostCommentUiItem
import com.example.data.model.PostEntity
import com.example.data.model.PostLikeEntity
import com.example.data.model.PostUiItem
import com.example.data.model.PublicUserProfile
import com.example.data.model.ReelCommentEntity
import com.example.data.model.ReelCommentUiItem
import com.example.data.model.ReelEntity
import com.example.data.model.ReelLikeEntity
import com.example.data.feed.FeedCatalog
import com.example.data.model.ReelUiItem
import com.example.data.model.StoryEntity
import com.example.data.model.StoryUiItem
import com.example.data.model.UserEntity
import com.example.data.model.UserReportEntity
import com.example.data.model.toPublicProfile
import com.example.data.reels.AutoReelsCatalog
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ChatRepository(
    private val dao: ChatVibeDao,
    private val appContext: Context
) {
    private val usernameRegex = Regex("^[a-zA-Z0-9._]{3,24}$")

    fun observeCurrentUser(userId: String): Flow<PublicUserProfile?> =
        dao.observeUserById(userId).map { it?.toPublicProfile(includeEmail = true) }

    fun observeAllUsers(): Flow<List<PublicUserProfile>> =
        dao.observeAllUsers().map { users -> users.map { it.toPublicProfile(includeEmail = false) } }

    fun observeAccountsForSwitcher(): Flow<List<PublicUserProfile>> =
        dao.observeAllUsers().map { users -> users.map { it.toPublicProfile(includeEmail = true) } }

    suspend fun isUsernameAvailable(username: String): Boolean {
        val clean = username.trim().lowercase()
        if (!usernameRegex.matches(clean)) return false
        return dao.getUserByUsername(clean) == null
    }

    suspend fun registerUser(
        email: String,
        username: String,
        displayName: String,
        bio: String,
        password: String,
        photoSourceUri: Uri?
    ): Result<PublicUserProfile> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase()
            val cleanUsername = username.trim().lowercase().removePrefix("@")
            val cleanName = displayName.trim()
            val cleanBio = bio.trim().take(160)

            require(Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) { "Please enter a valid email address." }
            require(usernameRegex.matches(cleanUsername)) { "Username must be 3-24 characters (letters, numbers, . or _)." }
            require(cleanName.length in 2..40) { "Display name must be between 2 and 40 characters." }
            require(password.length >= 6) { "Password must be at least 6 characters long." }

            if (dao.getUserByEmail(cleanEmail) != null) {
                return@withContext Result.failure(IllegalArgumentException("An account with this email already exists."))
            }
            if (dao.getUserByUsername(cleanUsername) != null) {
                return@withContext Result.failure(IllegalArgumentException("This username is already taken."))
            }

            val userId = "usr_${UUID.randomUUID()}"
            val savedPhotoPath = photoSourceUri?.let { copyMediaToInternal(it, "avatar_$userId") }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashSecret(password, salt)
            val now = System.currentTimeMillis()

            val entity = UserEntity(
                id = userId,
                email = cleanEmail,
                username = cleanUsername,
                displayName = cleanName,
                bio = cleanBio,
                photoUri = savedPhotoPath,
                passwordHash = hash,
                passwordSalt = salt,
                isOnline = true,
                lastSeenMs = now,
                createdAtMs = now
            )
            dao.insertUser(entity)
            Result.success(entity.toPublicProfile(includeEmail = true))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(emailOrUsername: String, password: String): Result<PublicUserProfile> =
        withContext(Dispatchers.IO) {
            try {
                val identifier = emailOrUsername.trim().lowercase().removePrefix("@")
                require(identifier.isNotBlank()) { "Please enter your email or username." }
                require(password.isNotEmpty()) { "Please enter your password." }

                val user = if (identifier.contains("@")) {
                    dao.getUserByEmail(identifier)
                } else {
                    dao.getUserByUsername(identifier)
                } ?: return@withContext Result.failure(IllegalArgumentException("Account not found on this device."))

                val valid = PasswordHasher.verifySecret(password, user.passwordSalt, user.passwordHash)
                if (!valid) {
                    return@withContext Result.failure(IllegalArgumentException("Incorrect password."))
                }

                dao.updatePresence(user.id, true, System.currentTimeMillis())
                Result.success(user.toPublicProfile(includeEmail = true))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun resetPasswordLocal(email: String, newPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val cleanEmail = email.trim().lowercase()
                require(Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) { "Please enter a valid email." }
                require(newPassword.length >= 6) { "New password must be at least 6 characters." }
                val user = dao.getUserByEmail(cleanEmail)
                    ?: return@withContext Result.failure(IllegalArgumentException("No local account found for that email."))
                val salt = PasswordHasher.generateSalt()
                val hash = PasswordHasher.hashSecret(newPassword, salt)
                dao.updatePassword(user.id, hash, salt)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun setUserPresence(userId: String, isOnline: Boolean) {
        dao.updatePresence(userId, isOnline, System.currentTimeMillis())
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        bio: String,
        newPhotoUri: Uri?,
        currentPhotoPath: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanName = displayName.trim()
            require(cleanName.length in 2..40) { "Display name must be between 2 and 40 characters." }
            val photoPath = if (newPhotoUri != null) {
                copyMediaToInternal(newPhotoUri, "avatar_${userId}_${System.currentTimeMillis()}")
            } else {
                currentPhotoPath
            }
            dao.updateProfile(userId, cleanName, bio.trim().take(160), photoPath)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeConversationsForUser(currentUserId: String): Flow<List<ConversationListItem>> {
        return combine(
            dao.observeConversationsForUser(currentUserId),
            dao.observeAllMembers(),
            dao.observeAllUsers(),
            dao.observeBlockedUsers(currentUserId)
        ) { conversations, allMembers, allUsers, blocked ->
            val usersById = allUsers.associateBy { it.id }
            val blockedSet = blocked.map { it.blockedUserId }.toSet()
            val membersByConv = allMembers.groupBy { it.conversationId }

            conversations.map { conv ->
                val members = membersByConv[conv.id].orEmpty()
                if (conv.isGroup) {
                    ConversationListItem(
                        conversation = conv,
                        title = conv.groupName?.takeIf { it.isNotBlank() } ?: "Group Chat",
                        subtitle = conv.lastMessagePreview,
                        avatarUri = conv.groupPhotoUri,
                        otherUser = null,
                        memberCount = members.size,
                        isBlocked = false
                    )
                } else {
                    val otherMember = members.firstOrNull { it.userId != currentUserId }
                    val otherUser = otherMember?.let { usersById[it.userId]?.toPublicProfile() }
                    val isSelfNote = otherMember == null
                    ConversationListItem(
                        conversation = conv,
                        title = when {
                            isSelfNote -> "Saved Notes"
                            otherUser != null -> otherUser.displayName
                            else -> "Direct Chat"
                        },
                        subtitle = conv.lastMessagePreview,
                        avatarUri = otherUser?.photoUri,
                        otherUser = otherUser,
                        memberCount = members.size,
                        isBlocked = otherUser?.id in blockedSet
                    )
                }
            }
        }
    }

    suspend fun openOrCreateDirectChat(currentUserId: String, targetUserId: String?): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val isSelfChat = targetUserId == null || targetUserId == currentUserId
                val conversationId = if (isSelfChat) {
                    "dm_self_$currentUserId"
                } else {
                    val sorted = listOf(currentUserId, targetUserId!!).sorted()
                    "dm_${sorted[0]}_${sorted[1]}"
                }

                val existing = dao.getConversationById(conversationId)
                if (existing != null) {
                    return@withContext Result.success(existing.id)
                }

                val now = System.currentTimeMillis()
                dao.insertConversation(
                    ConversationEntity(
                        id = conversationId,
                        isGroup = false,
                        groupName = if (isSelfChat) "Saved Notes" else null,
                        createdByUserId = currentUserId,
                        lastMessagePreview = "",
                        lastMessageTimestampMs = now,
                        updatedAtMs = now
                    )
                )

                val members = mutableListOf(
                    ConversationMemberEntity(
                        conversationId = conversationId,
                        userId = currentUserId,
                        role = "ADMIN",
                        joinedAtMs = now
                    )
                )
                if (!isSelfChat && targetUserId != null) {
                    members.add(
                        ConversationMemberEntity(
                            conversationId = conversationId,
                            userId = targetUserId,
                            role = "MEMBER",
                            joinedAtMs = now
                        )
                    )
                }
                dao.insertMembers(members)
                Result.success(conversationId)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun createGroupChat(
        creatorId: String,
        groupName: String,
        description: String,
        memberIds: List<String>,
        photoSourceUri: Uri?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanName = groupName.trim()
            require(cleanName.length in 2..50) { "Group name must be between 2 and 50 characters." }

            val convId = "grp_${UUID.randomUUID()}"
            val savedPhoto = photoSourceUri?.let { copyMediaToInternal(it, "group_$convId") }
            val now = System.currentTimeMillis()

            dao.insertConversation(
                ConversationEntity(
                    id = convId,
                    isGroup = true,
                    groupName = cleanName,
                    groupDescription = description.trim().take(160),
                    groupPhotoUri = savedPhoto,
                    createdByUserId = creatorId,
                    lastMessagePreview = "",
                    lastMessageTimestampMs = now,
                    updatedAtMs = now
                )
            )

            val uniqueMembers = (memberIds + creatorId).distinct()
            dao.insertMembers(
                uniqueMembers.map { uid ->
                    ConversationMemberEntity(
                        conversationId = convId,
                        userId = uid,
                        role = if (uid == creatorId) "ADMIN" else "MEMBER",
                        joinedAtMs = now
                    )
                }
            )
            Result.success(convId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGroupDetails(
        conversationId: String,
        groupName: String,
        description: String,
        newPhotoUri: Uri?,
        currentPhotoPath: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanName = groupName.trim()
            require(cleanName.length in 2..50) { "Group name must be 2-50 characters." }
            val photoPath = newPhotoUri?.let {
                copyMediaToInternal(it, "group_${conversationId}_${System.currentTimeMillis()}")
            } ?: currentPhotoPath
            dao.updateGroupInfo(conversationId, cleanName, description.trim().take(160), photoPath, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addGroupMember(conversationId: String, userId: String) {
        dao.insertMember(
            ConversationMemberEntity(
                conversationId = conversationId,
                userId = userId,
                role = "MEMBER",
                joinedAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeGroupMember(conversationId: String, userId: String) {
        dao.removeMember(conversationId, userId)
    }

    fun observeConversation(conversationId: String): Flow<ConversationEntity?> =
        dao.observeConversation(conversationId)

    fun observeConversationMembers(conversationId: String): Flow<List<Pair<ConversationMemberEntity, PublicUserProfile>>> =
        combine(
            dao.observeMembersForConversation(conversationId),
            dao.observeAllUsers()
        ) { members, users ->
            val usersById = users.associateBy { it.id }
            members.mapNotNull { member ->
                usersById[member.userId]?.toPublicProfile()?.let { member to it }
            }
        }

    fun observeMessagesForConversation(conversationId: String, currentUserId: String): Flow<List<MessageUiItem>> =
        combine(
            dao.observeMessages(conversationId),
            dao.observeReactionsForConversation(conversationId),
            dao.observeAllUsers()
        ) { messages, reactions, users ->
            val usersById = users.associateBy { it.id }
            val reactionsByMsg = reactions.groupBy { it.messageId }

            messages.map { msg ->
                val sender = usersById[msg.senderId]
                val msgReactions = reactionsByMsg[msg.id].orEmpty()
                val grouped = msgReactions.groupingBy { it.emoji }.eachCount()
                val mine = msgReactions.firstOrNull { it.userId == currentUserId }?.emoji
                MessageUiItem(
                    message = msg,
                    senderName = sender?.displayName ?: "Member",
                    senderPhotoUri = sender?.photoUri,
                    isMine = msg.senderId == currentUserId,
                    reactions = grouped,
                    myReaction = mine
                )
            }
        }

    suspend fun isBlockedConversation(conversationId: String, currentUserId: String): Boolean {
        val conv = dao.getConversationById(conversationId) ?: return false
        if (conv.isGroup) return false
        val members = dao.getMembersForConversation(conversationId)
        val other = members.firstOrNull { it.userId != currentUserId } ?: return false
        return dao.isBlockBetween(currentUserId, other.userId) > 0
    }

    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        type: MessageType,
        text: String = "",
        sourceMediaUri: Uri? = null,
        localMediaPath: String? = null,
        audioDurationMs: Long = 0L,
        stickerLabel: String? = null,
        replyTo: MessageUiItem? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (isBlockedConversation(conversationId, senderId)) {
                return@withContext Result.failure(IllegalStateException("Messaging is restricted because this user is blocked."))
            }
            val cleanText = text.trim()
            if (type == MessageType.TEXT && cleanText.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Message cannot be empty."))
            }

            val msgId = "msg_${UUID.randomUUID()}"
            val persistedMedia = localMediaPath ?: sourceMediaUri?.let {
                copyMediaToInternal(it, "media_$msgId")
            }

            val now = System.currentTimeMillis()
            val preview = when (type) {
                MessageType.TEXT -> cleanText.take(80)
                MessageType.IMAGE -> if (cleanText.isNotEmpty()) "📷 $cleanText" else "📷 Photo"
                MessageType.VIDEO -> if (cleanText.isNotEmpty()) "🎥 $cleanText" else "🎥 Video"
                MessageType.VOICE -> "🎤 Voice message (${formatDuration(audioDurationMs)})"
                MessageType.STICKER -> stickerLabel ?: "Sticker"
            }

            val replyPreview = replyTo?.let {
                when (it.message.type) {
                    MessageType.TEXT.name -> it.message.textContent.take(60)
                    MessageType.IMAGE.name -> "📷 Photo"
                    MessageType.VIDEO.name -> "🎥 Video"
                    MessageType.VOICE.name -> "🎤 Voice message"
                    MessageType.STICKER.name -> it.message.stickerLabel ?: "Sticker"
                    else -> ""
                }
            }

            dao.insertMessage(
                MessageEntity(
                    id = msgId,
                    conversationId = conversationId,
                    senderId = senderId,
                    type = type.name,
                    textContent = cleanText,
                    mediaUri = persistedMedia,
                    audioDurationMs = audioDurationMs,
                    stickerLabel = stickerLabel,
                    replyToMessageId = replyTo?.message?.id,
                    replyToPreview = replyPreview,
                    replyToSenderName = replyTo?.senderName,
                    status = DeliveryStatus.DELIVERED.name,
                    timestampMs = now
                )
            )
            dao.updateConversationPreview(conversationId, preview, now)
            dao.updateTypingStatus(conversationId, senderId, 0L)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun editMessage(messageId: String, senderId: String, newText: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val clean = newText.trim()
                require(clean.isNotEmpty()) { "Message cannot be empty." }
                val existing = dao.getMessageById(messageId)
                    ?: return@withContext Result.failure(IllegalArgumentException("Message not found."))
                if (existing.senderId != senderId) {
                    return@withContext Result.failure(SecurityException("You can only edit your own messages."))
                }
                val now = System.currentTimeMillis()
                val updated = dao.editOwnMessage(messageId, senderId, clean, now)
                if (updated > 0) {
                    dao.updateConversationPreview(existing.conversationId, clean.take(80), now)
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteMessage(messageId: String, senderId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val existing = dao.getMessageById(messageId)
                    ?: return@withContext Result.failure(IllegalArgumentException("Message not found."))
                if (existing.senderId != senderId) {
                    return@withContext Result.failure(SecurityException("You can only delete your own messages."))
                }
                dao.softDeleteOwnMessage(messageId, senderId, System.currentTimeMillis())
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun toggleReaction(messageId: String, userId: String, emoji: String) {
        val existing = dao.getReaction(messageId, userId)
        if (existing?.emoji == emoji) {
            dao.deleteReaction(messageId, userId)
        } else {
            dao.upsertReaction(
                MessageReactionEntity(
                    messageId = messageId,
                    userId = userId,
                    emoji = emoji,
                    createdAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun markConversationRead(conversationId: String, readerUserId: String, sendReadReceipts: Boolean) {
        if (sendReadReceipts) {
            dao.markMessagesRead(conversationId, readerUserId, DeliveryStatus.READ.name)
        }
    }

    suspend fun setTyping(conversationId: String, userId: String, isTyping: Boolean) {
        val until = if (isTyping) System.currentTimeMillis() + 3500L else 0L
        dao.updateTypingStatus(conversationId, userId, until)
    }

    suspend fun searchMessages(conversationId: String, query: String): List<MessageEntity> =
        dao.searchMessagesInConversation(conversationId, query.trim())

    suspend fun deleteConversation(conversationId: String) {
        dao.deleteMessagesForConversation(conversationId)
        dao.deleteConversation(conversationId)
    }

    // Blocking & Reporting
    fun observeBlockedProfiles(blockerUserId: String): Flow<List<PublicUserProfile>> =
        combine(
            dao.observeBlockedUsers(blockerUserId),
            dao.observeAllUsers()
        ) { blocked, users ->
            val usersById = users.associateBy { it.id }
            blocked.mapNotNull { b -> usersById[b.blockedUserId]?.toPublicProfile() }
        }

    suspend fun blockUser(blockerId: String, blockedId: String) {
        if (blockerId == blockedId) return
        dao.blockUser(
            BlockedUserEntity(
                blockerUserId = blockerId,
                blockedUserId = blockedId,
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun unblockUser(blockerId: String, blockedId: String) {
        dao.unblockUser(blockerId, blockedId)
    }

    suspend fun reportUser(
        reporterId: String,
        reportedId: String,
        conversationId: String?,
        reason: String,
        details: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(reason.isNotBlank()) { "Please select a reason." }
            dao.insertReport(
                UserReportEntity(
                    id = "rpt_${UUID.randomUUID()}",
                    reporterUserId = reporterId,
                    reportedUserId = reportedId,
                    conversationId = conversationId,
                    reason = reason.trim(),
                    details = details.trim().take(300),
                    createdAtMs = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeReports(reporterId: String): Flow<List<UserReportEntity>> =
        dao.observeReportsByUser(reporterId)

    // Reels (user-posted Room reels first, followed by auto-loaded unlimited stream reels)
    fun observeReels(
        currentUserId: String,
        autoBatchCount: Int = 1,
        isHindi: Boolean = false,
        remoteTemplates: List<AutoReelsCatalog.AutoReelTemplate> = emptyList(),
        sessionSeed: Long = 0L,
        watchedReelIds: Set<String> = emptySet()
    ): Flow<List<ReelUiItem>> =
        combine(
            dao.observeReels(),
            dao.observeAllReelLikes(),
            dao.observeAllReelComments(),
            dao.observeAllUsers()
        ) { reels, likes, comments, users ->
            val usersById = users.associateBy { it.id }
            val likesByReel = likes.groupBy { it.reelId }
            val commentsByReel = comments.groupBy { it.reelId }

            val userItems = reels.map { reel ->
                val author = usersById[reel.authorUserId]
                val reelLikes = likesByReel[reel.id].orEmpty()
                val reelComments = commentsByReel[reel.id].orEmpty()
                ReelUiItem(
                    reel = reel,
                    authorName = author?.displayName ?: "Creator",
                    authorUsername = author?.username ?: "chatvibe",
                    authorPhotoUri = author?.photoUri,
                    likeCount = reelLikes.size,
                    commentCount = reelComments.size,
                    isLikedByMe = reelLikes.any { it.userId == currentUserId },
                    isMine = reel.authorUserId == currentUserId
                )
            }

            val autoItems = AutoReelsCatalog.buildBatch(
                batchCount = autoBatchCount,
                isHindi = isHindi,
                remoteTemplates = remoteTemplates,
                sessionSeed = sessionSeed,
                watchedReelIds = watchedReelIds
            ).map { (entity, template) ->
                val reelLikes = likesByReel[entity.id].orEmpty()
                val reelComments = commentsByReel[entity.id].orEmpty()
                ReelUiItem(
                    reel = entity,
                    authorName = template.creatorName,
                    authorUsername = template.creatorUsername,
                    authorPhotoUri = null,
                    likeCount = template.baseLikes + reelLikes.size,
                    commentCount = reelComments.size,
                    isLikedByMe = reelLikes.any { it.userId == currentUserId },
                    isMine = false
                )
            }

            userItems + autoItems
        }

    suspend fun createReel(
        authorUserId: String,
        videoSourceUri: Uri,
        caption: String,
        musicLabel: String,
        fontStyleId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val reelId = "reel_${UUID.randomUUID()}"
            val savedVideoPath = copyMediaToInternal(videoSourceUri, reelId, "reels_media", defaultExt = "mp4")
                ?: return@withContext Result.failure(IllegalStateException("Unable to read selected video."))
            val entity = ReelEntity(
                id = reelId,
                authorUserId = authorUserId,
                videoPath = savedVideoPath,
                caption = caption.trim().take(280),
                musicLabel = musicLabel.trim().take(60),
                fontStyleId = fontStyleId.ifBlank { "plus_jakarta_sans" },
                createdAtMs = System.currentTimeMillis()
            )
            dao.insertReel(entity)
            Result.success(reelId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOwnReel(reelId: String, authorUserId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val existing = dao.getReelById(reelId)
                    ?: return@withContext Result.failure(IllegalArgumentException("Reel not found."))
                if (existing.authorUserId != authorUserId) {
                    return@withContext Result.failure(SecurityException("You can only delete your own reels."))
                }
                val deleted = dao.deleteOwnReel(reelId, authorUserId)
                if (deleted > 0) {
                    dao.deleteLikesForReel(reelId)
                    dao.deleteCommentsForReel(reelId)
                    runCatching { File(existing.videoPath).takeIf { it.exists() }?.delete() }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun toggleReelLike(reelId: String, userId: String) {
        val existing = dao.getReelLike(reelId, userId)
        if (existing != null) {
            dao.deleteReelLike(reelId, userId)
        } else {
            dao.insertReelLike(
                ReelLikeEntity(
                    reelId = reelId,
                    userId = userId,
                    createdAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    fun observeReelComments(reelId: String, currentUserId: String): Flow<List<ReelCommentUiItem>> =
        combine(
            dao.observeReelComments(reelId),
            dao.observeAllUsers()
        ) { comments, users ->
            val usersById = users.associateBy { it.id }
            comments.map { comment ->
                val author = usersById[comment.authorUserId]
                ReelCommentUiItem(
                    comment = comment,
                    authorName = author?.displayName ?: "Member",
                    authorUsername = author?.username ?: "user",
                    authorPhotoUri = author?.photoUri,
                    isMine = comment.authorUserId == currentUserId
                )
            }
        }

    suspend fun addReelComment(reelId: String, authorUserId: String, text: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val clean = text.trim()
                require(clean.isNotEmpty()) { "Comment cannot be empty." }
                dao.insertReelComment(
                    ReelCommentEntity(
                        id = "cmt_${UUID.randomUUID()}",
                        reelId = reelId,
                        authorUserId = authorUserId,
                        text = clean.take(300),
                        createdAtMs = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteOwnReelComment(commentId: String, authorUserId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                dao.deleteOwnReelComment(commentId, authorUserId)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // Photo Posts (user Room posts first, followed by curated Instagram-style creator posts)
    fun observePosts(
        currentUserId: String,
        isHindi: Boolean = false,
        sessionSeed: Long = 0L
    ): Flow<List<PostUiItem>> =
        combine(
            dao.observeAllPosts(),
            dao.observeAllPostLikes(),
            dao.observeAllPostComments(),
            dao.observeAllUsers()
        ) { posts, likes, comments, users ->
            val usersById = users.associateBy { it.id }
            val likesByPost = likes.groupBy { it.postId }
            val commentsByPost = comments.groupBy { it.postId }
            val userPosts = posts.map { post ->
                val author = usersById[post.authorUserId]
                val postLikes = likesByPost[post.id].orEmpty()
                val postComments = commentsByPost[post.id].orEmpty()
                PostUiItem(
                    post = post,
                    authorName = author?.displayName ?: "Creator",
                    authorUsername = author?.username ?: "chatvibe",
                    authorPhotoUri = author?.photoUri,
                    likeCount = postLikes.size,
                    commentCount = postComments.size,
                    isLikedByMe = postLikes.any { it.userId == currentUserId },
                    isMine = post.authorUserId == currentUserId,
                    isAuto = false
                )
            }
            val autoPosts = FeedCatalog.buildPostEntities(isHindi, sessionSeed).map { (entity, tpl) ->
                val postLikes = likesByPost[entity.id].orEmpty()
                val postComments = commentsByPost[entity.id].orEmpty()
                PostUiItem(
                    post = entity,
                    authorName = tpl.creatorName,
                    authorUsername = tpl.creatorUsername,
                    authorPhotoUri = null,
                    likeCount = tpl.baseLikes + postLikes.size,
                    commentCount = postComments.size,
                    isLikedByMe = postLikes.any { it.userId == currentUserId },
                    isMine = false,
                    location = tpl.location,
                    isAuto = true
                )
            }
            userPosts + autoPosts
        }

    fun observePostComments(postId: String, currentUserId: String): Flow<List<PostCommentUiItem>> =
        combine(
            dao.observePostComments(postId),
            dao.observeAllUsers()
        ) { comments, users ->
            val usersById = users.associateBy { it.id }
            comments.map { comment ->
                val author = usersById[comment.authorUserId]
                PostCommentUiItem(
                    comment = comment,
                    authorName = author?.displayName ?: "Member",
                    authorUsername = author?.username ?: "user",
                    authorPhotoUri = author?.photoUri,
                    isMine = comment.authorUserId == currentUserId
                )
            }
        }

    suspend fun addPostComment(postId: String, authorUserId: String, text: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val clean = text.trim()
                require(clean.isNotEmpty()) { "Comment cannot be empty." }
                dao.insertPostComment(
                    PostCommentEntity(
                        id = "pcmt_${UUID.randomUUID()}",
                        postId = postId,
                        authorUserId = authorUserId,
                        text = clean.take(300),
                        createdAtMs = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteOwnPostComment(commentId: String, authorUserId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                dao.deleteOwnPostComment(commentId, authorUserId)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // Stories (user 24h Room stories first, followed by curated creator stories)
    fun observeStories(
        currentUserId: String,
        isHindi: Boolean = false,
        sessionSeed: Long = 0L
    ): Flow<List<StoryUiItem>> {
        val twentyFourHoursAgo = System.currentTimeMillis() - (24L * 60L * 60L * 1000L)
        return combine(
            dao.observeStoriesSince(twentyFourHoursAgo),
            dao.observeAllUsers()
        ) { localStories, users ->
            val usersById = users.associateBy { it.id }
            val userStories = localStories.map { story ->
                val author = usersById[story.authorUserId]
                StoryUiItem(
                    story = story,
                    authorName = author?.displayName ?: "You",
                    authorUsername = author?.username ?: "chatvibe",
                    authorPhotoUri = author?.photoUri,
                    isMine = story.authorUserId == currentUserId,
                    isAuto = false
                )
            }
            val autoStories = FeedCatalog.buildStoryEntities(isHindi, sessionSeed).map { (entity, tpl) ->
                StoryUiItem(
                    story = entity,
                    authorName = tpl.creatorName,
                    authorUsername = tpl.creatorUsername,
                    authorPhotoUri = null,
                    isMine = false,
                    isAuto = true
                )
            }
            userStories + autoStories
        }
    }

    suspend fun createStory(
        authorUserId: String,
        imageSourceUri: Uri,
        caption: String,
        songId: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val storyId = "story_${UUID.randomUUID()}"
            val savedPath = copyMediaToInternal(imageSourceUri, storyId, "stories_media", defaultExt = "jpg")
                ?: return@withContext Result.failure(IllegalStateException("Unable to read selected photo."))
            val entity = StoryEntity(
                id = storyId,
                authorUserId = authorUserId,
                imagePath = savedPath,
                caption = caption.trim().take(180),
                songId = songId?.takeIf { it.isNotBlank() },
                createdAtMs = System.currentTimeMillis()
            )
            dao.insertStory(entity)
            Result.success(storyId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOwnStory(storyId: String, authorUserId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val existing = dao.getStoryById(storyId)
                    ?: return@withContext Result.failure(IllegalArgumentException("Story not found."))
                if (existing.authorUserId != authorUserId) {
                    return@withContext Result.failure(SecurityException("You can only delete your own stories."))
                }
                val deleted = dao.deleteOwnStory(storyId, authorUserId)
                if (deleted > 0) {
                    runCatching { File(existing.imagePath).takeIf { it.exists() }?.delete() }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun createPost(
        authorUserId: String,
        imageSourceUri: Uri,
        caption: String,
        songId: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val postId = "post_${UUID.randomUUID()}"
            val savedPath = copyMediaToInternal(imageSourceUri, postId, "posts_media", defaultExt = "jpg")
                ?: return@withContext Result.failure(IllegalStateException("Unable to read selected photo."))
            val entity = PostEntity(
                id = postId,
                authorUserId = authorUserId,
                imagePath = savedPath,
                caption = caption.trim().take(400),
                songId = songId?.takeIf { it.isNotBlank() },
                createdAtMs = System.currentTimeMillis()
            )
            dao.insertPost(entity)
            Result.success(postId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOwnPost(postId: String, authorUserId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val existing = dao.getPostById(postId)
                    ?: return@withContext Result.failure(IllegalArgumentException("Post not found."))
                if (existing.authorUserId != authorUserId) {
                    return@withContext Result.failure(SecurityException("You can only delete your own posts."))
                }
                val deleted = dao.deleteOwnPost(postId, authorUserId)
                if (deleted > 0) {
                    dao.deleteLikesForPost(postId)
                    runCatching { File(existing.imagePath).takeIf { it.exists() }?.delete() }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun togglePostLike(postId: String, userId: String) {
        val existing = dao.getPostLike(postId, userId)
        if (existing != null) {
            dao.deletePostLike(postId, userId)
        } else {
            dao.insertPostLike(
                PostLikeEntity(
                    postId = postId,
                    userId = userId,
                    createdAtMs = System.currentTimeMillis()
                )
            )
        }
    }

    // Permanent Story Archive (every story ever posted by user, even after 24h expiry)
    fun observeArchivedStories(userId: String): Flow<List<StoryUiItem>> =
        combine(
            dao.observeAllStoriesByAuthor(userId),
            dao.observeUserById(userId)
        ) { stories, author ->
            stories.map { story ->
                StoryUiItem(
                    story = story,
                    authorName = author?.displayName ?: "You",
                    authorUsername = author?.username ?: "me",
                    authorPhotoUri = author?.photoUri,
                    isMine = true,
                    isAuto = false
                )
            }
        }

    suspend fun reShareArchivedStory(story: StoryEntity, userId: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                if (story.authorUserId != userId) {
                    return@withContext Result.failure(SecurityException("You can only re-share your own stories."))
                }
                val newId = "story_${UUID.randomUUID()}"
                val copy = story.copy(
                    id = newId,
                    createdAtMs = System.currentTimeMillis()
                )
                dao.insertStory(copy)
                Result.success(newId)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // Watch History (complete permanent timeline from first app use)
    fun observeWatchHistory(userId: String): Flow<List<com.example.data.model.WatchHistoryEntity>> =
        dao.observeWatchHistory(userId)

    suspend fun logWatchHistory(
        userId: String,
        type: com.example.data.model.WatchHistoryType,
        itemId: String,
        title: String,
        subtitle: String = "",
        mediaPath: String? = null,
        songId: String? = null
    ) {
        if (userId.isBlank() || itemId.isBlank()) return
        // Deduplicate rapid repeated logs using stable per-type-per-item key so watchedAt updates cleanly
        val id = "wh_${type.name.lowercase()}_${itemId.hashCode()}_${userId.take(8)}"
        val entry = com.example.data.model.WatchHistoryEntity(
            id = id,
            userId = userId,
            itemType = type.name,
            itemId = itemId,
            title = title.trim().ifBlank { type.name },
            subtitle = subtitle.trim(),
            mediaPath = mediaPath,
            songId = songId,
            watchedAtMs = System.currentTimeMillis()
        )
        runCatching { dao.insertWatchHistory(entry) }
    }

    suspend fun deleteWatchHistoryItem(entryId: String, userId: String) {
        dao.deleteWatchHistoryItem(entryId, userId)
    }

    suspend fun clearWatchHistory(userId: String) {
        dao.clearWatchHistory(userId)
    }

    private fun copyMediaToInternal(
        uri: Uri,
        prefix: String,
        subDir: String = "chat_media",
        defaultExt: String = "jpg"
    ): String? {
        return try {
            val resolver = appContext.contentResolver
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                mime.contains("mp4") -> "mp4"
                mime.contains("webm") -> "webm"
                mime.contains("video") -> "mp4"
                mime.contains("audio") || mime.contains("m4a") -> "m4a"
                else -> defaultExt
            }
            val dir = File(appContext.filesDir, subDir).apply { mkdirs() }
            val dest = File(dir, "$prefix.$ext")
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            dest.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    private fun formatDuration(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(1L)
        val min = totalSec / 60
        val sec = totalSec % 60
        return "%d:%02d".format(min, sec)
    }
}
