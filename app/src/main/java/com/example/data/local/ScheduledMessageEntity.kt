package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scheduled_messages")
data class ScheduledMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String,
    val content: String,
    val scheduledTimestamp: Long,
    val status: String = "PENDING" // PENDING, SENT, FAILED
)
