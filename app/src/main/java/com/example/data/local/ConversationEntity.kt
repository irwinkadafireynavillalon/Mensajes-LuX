package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.Conversation
import com.example.model.MessageProtocol

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey
    val id: String,
    val contactName: String,
    val phoneNumber: String,
    val avatarColorHex: Long = 0xFFD4AF37,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val isMuted: Boolean = false,
    val isVaultLocked: Boolean = false,
    val unreadCount: Int = 0,
    val lastMessageSnippet: String,
    val lastMessageTimestamp: String,
    val lastMessageEpoch: Long,
    val protocol: String = "RCS",
    val encryptionKeyFingerprint: String = "KDF-7F9A-41C2-88E0-9BD3",
    val isBlocked: Boolean = false,
    val isSpam: Boolean = false
) {
    fun toDomain(): Conversation {
        val proto = try {
            MessageProtocol.valueOf(protocol)
        } catch (_: Exception) {
            MessageProtocol.RCS
        }
        return Conversation(
            id = id,
            contactName = contactName,
            phoneNumber = phoneNumber,
            avatarColorHex = avatarColorHex,
            isPinned = isPinned,
            isArchived = isArchived,
            isMuted = isMuted,
            isVaultLocked = isVaultLocked,
            unreadCount = unreadCount,
            lastMessageSnippet = lastMessageSnippet,
            lastMessageTimestamp = lastMessageTimestamp,
            lastMessageEpoch = lastMessageEpoch,
            protocol = proto,
            encryptionKeyFingerprint = encryptionKeyFingerprint,
            isBlocked = isBlocked,
            isSpam = isSpam
        )
    }

    companion object {
        fun fromDomain(conv: Conversation): ConversationEntity {
            return ConversationEntity(
                id = conv.id,
                contactName = conv.contactName,
                phoneNumber = conv.phoneNumber,
                avatarColorHex = conv.avatarColorHex,
                isPinned = conv.isPinned,
                isArchived = conv.isArchived,
                isMuted = conv.isMuted,
                isVaultLocked = conv.isVaultLocked,
                unreadCount = conv.unreadCount,
                lastMessageSnippet = conv.lastMessageSnippet,
                lastMessageTimestamp = conv.lastMessageTimestamp,
                lastMessageEpoch = conv.lastMessageEpoch,
                protocol = conv.protocol.name,
                encryptionKeyFingerprint = conv.encryptionKeyFingerprint,
                isBlocked = conv.isBlocked,
                isSpam = conv.isSpam
            )
        }
    }
}
