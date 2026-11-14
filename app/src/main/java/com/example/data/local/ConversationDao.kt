package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations ORDER BY isPinned DESC, lastMessageEpoch DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(conversation: ConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(conversations: List<ConversationEntity>)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE conversations SET isPinned = NOT isPinned WHERE id = :id")
    suspend fun togglePin(id: String)

    @Query("UPDATE conversations SET isArchived = NOT isArchived WHERE id = :id")
    suspend fun toggleArchive(id: String)

    @Query("UPDATE conversations SET isMuted = NOT isMuted WHERE id = :id")
    suspend fun toggleMute(id: String)

    @Query("UPDATE conversations SET unreadCount = 0 WHERE id = :id")
    suspend fun markAsRead(id: String)

    @Query("UPDATE conversations SET isBlocked = 1, unreadCount = 0 WHERE id = :id")
    suspend fun blockConversation(id: String)

    @Query("UPDATE conversations SET isBlocked = 0, isSpam = 0 WHERE id = :id")
    suspend fun unblockConversation(id: String)

    @Query("UPDATE conversations SET isArchived = :isArchived WHERE id = :id")
    suspend fun setArchived(id: String, isArchived: Boolean)

    @Query("UPDATE conversations SET isSpam = :isSpam, isBlocked = :isSpam WHERE id = :id")
    suspend fun setSpam(id: String, isSpam: Boolean)
}
