package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.BlockedUserEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.ConversationMemberEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageReactionEntity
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
        UserReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChatVibeDatabase : RoomDatabase() {
    abstract fun chatVibeDao(): ChatVibeDao

    companion object {
        @Volatile
        private var INSTANCE: ChatVibeDatabase? = null

        fun getInstance(context: Context): ChatVibeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChatVibeDatabase::class.java,
                    "chatvibe_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
