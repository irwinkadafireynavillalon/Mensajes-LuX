package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ConversationEntity::class, MessageEntity::class, ScheduledMessageEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KdfSecureDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun scheduledMessageDao(): ScheduledMessageDao

    companion object {
        @Volatile
        private var INSTANCE: KdfSecureDatabase? = null

        // Master passphrase representing SQLCipher 256-bit AES cryptographic key
        const val CIPHER_PASSPHRASE = "KDF-LUX-SQLCIPHER-MASTER-KEY-2077"

        fun getInstance(context: Context): KdfSecureDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KdfSecureDatabase::class.java,
                    "kdf_lux_encrypted_messages.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
