package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
import com.example.data.model.WatchHistoryEntity

@Database(
    entities = [
        UserEntity::class,
        ConversationEntity::class,
        ConversationMemberEntity::class,
        MessageEntity::class,
        MessageReactionEntity::class,
        BlockedUserEntity::class,
        UserReportEntity::class,
        ReelEntity::class,
        ReelLikeEntity::class,
        ReelCommentEntity::class,
        PostEntity::class,
        PostLikeEntity::class,
        PostCommentEntity::class,
        StoryEntity::class,
        WatchHistoryEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class ChatVibeDatabase : RoomDatabase() {
    abstract fun chatVibeDao(): ChatVibeDao

    companion object {
        @Volatile
        private var INSTANCE: ChatVibeDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reels` (
                        `id` TEXT NOT NULL,
                        `authorUserId` TEXT NOT NULL,
                        `videoPath` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `musicLabel` TEXT NOT NULL,
                        `fontStyleId` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reels_createdAtMs` ON `reels` (`createdAtMs`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reel_likes` (
                        `reelId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`reelId`, `userId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reel_likes_reelId` ON `reel_likes` (`reelId`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reel_comments` (
                        `id` TEXT NOT NULL,
                        `reelId` TEXT NOT NULL,
                        `authorUserId` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reel_comments_reelId_createdAtMs` ON `reel_comments` (`reelId`, `createdAtMs`)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `posts` (
                        `id` TEXT NOT NULL,
                        `authorUserId` TEXT NOT NULL,
                        `imagePath` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `songId` TEXT,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_posts_createdAtMs` ON `posts` (`createdAtMs`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `post_likes` (
                        `postId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`postId`, `userId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_post_likes_postId` ON `post_likes` (`postId`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `stories` (
                        `id` TEXT NOT NULL,
                        `authorUserId` TEXT NOT NULL,
                        `imagePath` TEXT NOT NULL,
                        `caption` TEXT NOT NULL,
                        `songId` TEXT,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_stories_createdAtMs` ON `stories` (`createdAtMs`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `watch_history` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `itemType` TEXT NOT NULL,
                        `itemId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `subtitle` TEXT NOT NULL,
                        `mediaPath` TEXT,
                        `songId` TEXT,
                        `watchedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_watch_history_userId_watchedAtMs` ON `watch_history` (`userId`, `watchedAtMs`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_watch_history_itemType_itemId` ON `watch_history` (`itemType`, `itemId`)"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `post_comments` (
                        `id` TEXT NOT NULL,
                        `postId` TEXT NOT NULL,
                        `authorUserId` TEXT NOT NULL,
                        `text` TEXT NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_post_comments_postId_createdAtMs` ON `post_comments` (`postId`, `createdAtMs`)"
                )
            }
        }

        fun getInstance(context: Context): ChatVibeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChatVibeDatabase::class.java,
                    "chatvibe_local.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6).build().also { INSTANCE = it }
            }
        }
    }
}
