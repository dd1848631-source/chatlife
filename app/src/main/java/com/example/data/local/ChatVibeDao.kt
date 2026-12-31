package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BlockedUserEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.ConversationMemberEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageReactionEntity
import com.example.data.model.PostCommentEntity
import com.example.data.model.PostEntity
import com.example.data.model.PostLikeEntity
import com.example.data.model.ReelCommentEntity
import com.example.data.model.ReelEntity
import com.example.data.model.ReelLikeEntity
import com.example.data.model.StoryEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserReportEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatVibeDao {

    // Users
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY displayName ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Query("UPDATE users SET isOnline = :online, lastSeenMs = :timestampMs WHERE id = :userId")
    suspend fun updatePresence(userId: String, online: Boolean, timestampMs: Long)

    @Query("UPDATE users SET passwordHash = :hash, passwordSalt = :salt WHERE id = :userId")
    suspend fun updatePassword(userId: String, hash: String, salt: String)

    @Query("UPDATE users SET displayName = :displayName, bio = :bio, photoUri = :photoUri WHERE id = :userId")
    suspend fun updateProfile(userId: String, displayName: String, bio: String, photoUri: String?)

    // Conversations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    fun observeConversation(conversationId: String): Flow<ConversationEntity?>

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    suspend fun getConversationById(conversationId: String): ConversationEntity?

    @Query(
        """
        SELECT c.* FROM conversations c
        INNER JOIN conversation_members cm ON c.id = cm.conversationId
        WHERE cm.userId = :userId
        ORDER BY c.lastMessageTimestampMs DESC
        """
    )
    fun observeConversationsForUser(userId: String): Flow<List<ConversationEntity>>

    @Query(
        """
        UPDATE conversations
        SET lastMessagePreview = :preview, lastMessageTimestampMs = :timestampMs, updatedAtMs = :timestampMs
        WHERE id = :conversationId
        """
    )
    suspend fun updateConversationPreview(conversationId: String, preview: String, timestampMs: Long)

    @Query("UPDATE conversations SET groupName = :name, groupDescription = :description, groupPhotoUri = :photoUri, updatedAtMs = :updatedAtMs WHERE id = :conversationId")
    suspend fun updateGroupInfo(conversationId: String, name: String, description: String, photoUri: String?, updatedAtMs: Long)

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: String)

    // Members
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: ConversationMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<ConversationMemberEntity>)

    @Query("DELETE FROM conversation_members WHERE conversationId = :conversationId AND userId = :userId")
    suspend fun removeMember(conversationId: String, userId: String)

    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId")
    fun observeMembersForConversation(conversationId: String): Flow<List<ConversationMemberEntity>>

    @Query("SELECT * FROM conversation_members")
    fun observeAllMembers(): Flow<List<ConversationMemberEntity>>

    @Query("SELECT * FROM conversation_members WHERE conversationId = :conversationId")
    suspend fun getMembersForConversation(conversationId: String): List<ConversationMemberEntity>

    @Query("UPDATE conversation_members SET typingUntilMs = :typingUntilMs WHERE conversationId = :conversationId AND userId = :userId")
    suspend fun updateTypingStatus(conversationId: String, userId: String, typingUntilMs: Long)

    // Messages
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestampMs ASC")
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :messageId LIMIT 1")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Query("UPDATE messages SET textContent = :newText, isEdited = 1, editedAtMs = :editedAtMs WHERE id = :messageId AND senderId = :senderId")
    suspend fun editOwnMessage(messageId: String, senderId: String, newText: String, editedAtMs: Long): Int

    @Query("UPDATE messages SET textContent = '', mediaUri = NULL, stickerLabel = NULL, isDeleted = 1, editedAtMs = :deletedAtMs WHERE id = :messageId AND senderId = :senderId")
    suspend fun softDeleteOwnMessage(messageId: String, senderId: String, deletedAtMs: Long): Int

    @Query("UPDATE messages SET status = :status WHERE conversationId = :conversationId AND senderId != :readerUserId AND status != 'READ'")
    suspend fun markMessagesRead(conversationId: String, readerUserId: String, status: String)

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId AND isDeleted = 0 AND LOWER(textContent) LIKE '%' || LOWER(:query) || '%' ORDER BY timestampMs DESC")
    suspend fun searchMessagesInConversation(conversationId: String, query: String): List<MessageEntity>

    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)

    // Reactions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReaction(reaction: MessageReactionEntity)

    @Query("DELETE FROM message_reactions WHERE messageId = :messageId AND userId = :userId")
    suspend fun deleteReaction(messageId: String, userId: String)

    @Query("SELECT * FROM message_reactions WHERE messageId = :messageId AND userId = :userId LIMIT 1")
    suspend fun getReaction(messageId: String, userId: String): MessageReactionEntity?

    @Query(
        """
        SELECT r.* FROM message_reactions r
        INNER JOIN messages m ON r.messageId = m.id
        WHERE m.conversationId = :conversationId
        """
    )
    fun observeReactionsForConversation(conversationId: String): Flow<List<MessageReactionEntity>>

    // Blocking & Reporting
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun blockUser(block: BlockedUserEntity)

    @Query("DELETE FROM blocked_users WHERE blockerUserId = :blockerId AND blockedUserId = :blockedId")
    suspend fun unblockUser(blockerId: String, blockedId: String)

    @Query("SELECT * FROM blocked_users WHERE blockerUserId = :blockerId ORDER BY createdAtMs DESC")
    fun observeBlockedUsers(blockerId: String): Flow<List<BlockedUserEntity>>

    @Query("SELECT COUNT(*) FROM blocked_users WHERE (blockerUserId = :userA AND blockedUserId = :userB) OR (blockerUserId = :userB AND blockedUserId = :userA)")
    suspend fun isBlockBetween(userA: String, userB: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: UserReportEntity)

    @Query("SELECT * FROM user_reports WHERE reporterUserId = :reporterId ORDER BY createdAtMs DESC")
    fun observeReportsByUser(reporterId: String): Flow<List<UserReportEntity>>

    // Reels
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: ReelEntity)

    @Query("SELECT * FROM reels ORDER BY createdAtMs DESC")
    fun observeReels(): Flow<List<ReelEntity>>

    @Query("SELECT * FROM reels WHERE id = :reelId LIMIT 1")
    suspend fun getReelById(reelId: String): ReelEntity?

    @Query("DELETE FROM reels WHERE id = :reelId AND authorUserId = :authorUserId")
    suspend fun deleteOwnReel(reelId: String, authorUserId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReelLike(like: ReelLikeEntity)

    @Query("DELETE FROM reel_likes WHERE reelId = :reelId AND userId = :userId")
    suspend fun deleteReelLike(reelId: String, userId: String)

    @Query("SELECT * FROM reel_likes WHERE reelId = :reelId AND userId = :userId LIMIT 1")
    suspend fun getReelLike(reelId: String, userId: String): ReelLikeEntity?

    @Query("SELECT * FROM reel_likes")
    fun observeAllReelLikes(): Flow<List<ReelLikeEntity>>

    @Query("DELETE FROM reel_likes WHERE reelId = :reelId")
    suspend fun deleteLikesForReel(reelId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReelComment(comment: ReelCommentEntity)

    @Query("SELECT * FROM reel_comments WHERE reelId = :reelId ORDER BY createdAtMs ASC")
    fun observeReelComments(reelId: String): Flow<List<ReelCommentEntity>>

    @Query("SELECT * FROM reel_comments")
    fun observeAllReelComments(): Flow<List<ReelCommentEntity>>

    @Query("DELETE FROM reel_comments WHERE id = :commentId AND authorUserId = :authorUserId")
    suspend fun deleteOwnReelComment(commentId: String, authorUserId: String): Int

    @Query("DELETE FROM reel_comments WHERE reelId = :reelId")
    suspend fun deleteCommentsForReel(reelId: String)

    // Posts (Instagram-style photo posts)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Query("SELECT * FROM posts ORDER BY createdAtMs DESC")
    fun observeAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :postId LIMIT 1")
    suspend fun getPostById(postId: String): PostEntity?

    @Query("DELETE FROM posts WHERE id = :postId AND authorUserId = :authorUserId")
    suspend fun deleteOwnPost(postId: String, authorUserId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostLike(like: PostLikeEntity)

    @Query("DELETE FROM post_likes WHERE postId = :postId AND userId = :userId")
    suspend fun deletePostLike(postId: String, userId: String)

    @Query("SELECT * FROM post_likes WHERE postId = :postId AND userId = :userId LIMIT 1")
    suspend fun getPostLike(postId: String, userId: String): PostLikeEntity?

    @Query("SELECT * FROM post_likes")
    fun observeAllPostLikes(): Flow<List<PostLikeEntity>>

    @Query("DELETE FROM post_likes WHERE postId = :postId")
    suspend fun deleteLikesForPost(postId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPostComment(comment: PostCommentEntity)

    @Query("SELECT * FROM post_comments WHERE postId = :postId ORDER BY createdAtMs ASC")
    fun observePostComments(postId: String): Flow<List<PostCommentEntity>>

    @Query("SELECT * FROM post_comments")
    fun observeAllPostComments(): Flow<List<PostCommentEntity>>

    @Query("DELETE FROM post_comments WHERE id = :commentId AND authorUserId = :authorUserId")
    suspend fun deleteOwnPostComment(commentId: String, authorUserId: String): Int

    @Query("DELETE FROM post_comments WHERE postId = :postId")
    suspend fun deleteCommentsForPost(postId: String)

    // Stories (Instagram-style 24h stories)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity)

    @Query("SELECT * FROM stories WHERE createdAtMs >= :sinceMs ORDER BY createdAtMs DESC")
    fun observeStoriesSince(sinceMs: Long): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE id = :storyId LIMIT 1")
    suspend fun getStoryById(storyId: String): StoryEntity?

    @Query("SELECT * FROM stories WHERE authorUserId = :authorUserId ORDER BY createdAtMs DESC")
    fun observeAllStoriesByAuthor(authorUserId: String): Flow<List<StoryEntity>>

    @Query("DELETE FROM stories WHERE id = :storyId AND authorUserId = :authorUserId")
    suspend fun deleteOwnStory(storyId: String, authorUserId: String): Int

    // Watch History (permanent log of Reels, Posts, Stories & Songs watched since start)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchHistory(entry: com.example.data.model.WatchHistoryEntity)

    @Query("SELECT * FROM watch_history WHERE userId = :userId ORDER BY watchedAtMs DESC")
    fun observeWatchHistory(userId: String): Flow<List<com.example.data.model.WatchHistoryEntity>>

    @Query("DELETE FROM watch_history WHERE id = :entryId AND userId = :userId")
    suspend fun deleteWatchHistoryItem(entryId: String, userId: String)

    @Query("DELETE FROM watch_history WHERE userId = :userId")
    suspend fun clearWatchHistory(userId: String)
}
