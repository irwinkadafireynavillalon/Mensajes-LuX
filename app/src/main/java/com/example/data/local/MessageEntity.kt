package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ChatMessage
import com.example.model.MessageDeliveryStatus
import com.example.model.MessageProtocol
import com.example.model.MessageType

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val conversationId: String,
    val senderName: String,
    val isOutgoing: Boolean,
    val content: String,
    val timestamp: Long,
    val timestampFormatted: String,
    val protocol: String = "RCS",
    val status: String = "READ",
    val type: String = "TEXT",
    val audioDurationSec: Int = 0,
    val audioWaveformCsv: String = "",
    val audioTranscription: String? = null,
    val mediaUri: String? = null,
    val locationName: String? = null,
    val isSpam: Boolean = false,
    val spamReason: String? = null,
    val spamConfidence: Float = 0f
) {
    fun toDomain(): ChatMessage {
        val proto = try {
            MessageProtocol.valueOf(protocol)
        } catch (_: Exception) {
            MessageProtocol.RCS
        }
        val stat = try {
            MessageDeliveryStatus.valueOf(status)
        } catch (_: Exception) {
            MessageDeliveryStatus.READ
        }
        val typ = try {
            MessageType.valueOf(type)
        } catch (_: Exception) {
            MessageType.TEXT
        }

        val waveformList = if (audioWaveformCsv.isNotBlank()) {
            audioWaveformCsv.split(",").mapNotNull { it.trim().toFloatOrNull() }
        } else emptyList()

        return ChatMessage(
            id = id,
            conversationId = conversationId,
            senderName = senderName,
            isOutgoing = isOutgoing,
            content = content,
            timestamp = timestamp,
            timestampFormatted = timestampFormatted,
            protocol = proto,
            status = stat,
            type = typ,
            audioDurationSec = audioDurationSec,
            audioWaveform = waveformList,
            audioTranscription = audioTranscription,
            mediaUri = mediaUri,
            locationName = locationName,
            isSpam = isSpam,
            spamReason = spamReason,
            spamConfidence = spamConfidence
        )
    }

    companion object {
        fun fromDomain(msg: ChatMessage): MessageEntity {
            return MessageEntity(
                id = msg.id,
                conversationId = msg.conversationId,
                senderName = msg.senderName,
                isOutgoing = msg.isOutgoing,
                content = msg.content,
                timestamp = msg.timestamp,
                timestampFormatted = msg.timestampFormatted,
                protocol = msg.protocol.name,
                status = msg.status.name,
                type = msg.type.name,
                audioDurationSec = msg.audioDurationSec,
                audioWaveformCsv = msg.audioWaveform.joinToString(","),
                audioTranscription = msg.audioTranscription,
                mediaUri = msg.mediaUri,
                locationName = msg.locationName,
                isSpam = msg.isSpam,
                spamReason = msg.spamReason,
                spamConfidence = msg.spamConfidence
            )
        }
    }
}
