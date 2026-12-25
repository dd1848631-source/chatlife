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
import com.example.data.model.ReelCommentEntity
import com.example.data.model.ReelEntity
import com.example.data.model.ReelLikeEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserReportEntity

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
        ReelCommentEntity::class
    ],
    version = 2,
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

        fun getInstance(context: Context): ChatVibeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChatVibeDatabase::class.java,
                    "chatvibe_local.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
