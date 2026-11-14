package com.example.model

enum class MessageProtocol(val label: String, val badgeColor: Long) {
    RCS("RCS E2EE", 0xFF2F80ED),
    SMS("SMS", 0xFF27AE60),
    MMS("MMS", 0xFFF2994A)
}

enum class MessageDeliveryStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ
}

enum class MessageType {
    TEXT,
    AUDIO,
    IMAGE,
    LOCATION,
    CONTACT,
    FILE
}

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val senderName: String,
    val isOutgoing: Boolean,
    val content: String,
    val timestamp: Long,
    val timestampFormatted: String,
    val protocol: MessageProtocol = MessageProtocol.RCS,
    val status: MessageDeliveryStatus = MessageDeliveryStatus.READ,
    val type: MessageType = MessageType.TEXT,
    val audioDurationSec: Int = 0,
    val audioWaveform: List<Float> = emptyList(),
    val audioPlaybackProgress: Float = 0f,
    val isAudioPlaying: Boolean = false,
    val audioSpeed: Float = 1.0f,
    val audioTranscription: String? = null,
    val mediaUri: String? = null,
    val locationName: String? = null,
    val isSpam: Boolean = false,
    val spamReason: String? = null,
    val spamConfidence: Float = 0f
)

data class Conversation(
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
    val protocol: MessageProtocol = MessageProtocol.RCS,
    val encryptionKeyFingerprint: String = "KDF-7F9A-41C2-88E0-9BD3",
    val isBlocked: Boolean = false,
    val isSpam: Boolean = false
)

enum class FilterTab(val title: String) {
    ALL("Buzón"),
    RCS("RCS Cifrado"),
    SMS_MMS("SMS / MMS"),
    VAULT("Bóveda KDF"),
    ARCHIVED("Archivados"),
    SPAM("Spam / Bloqueados")
}

data class SecuritySettings(
    val e2eeSignalActive: Boolean = true,
    val sqlCipherAtRest: Boolean = true,
    val spamAiProtection: Boolean = true,
    val spamAiEngine: String = "AUTO",
    val privacyMaskingLockscreen: Boolean = true,
    val biometricVaultLocked: Boolean = true,
    val masterPin: String = "2077"
)

data class NetworkSettings(
    val rcsMasterToggle: Boolean = true,
    val smscNumber: String = "+52 9410 000 888",
    val deliveryModeImmediate: Boolean = true,
    val scheduledHour: String = "08:00 AM",
    val dataSaverActive: Boolean = false,
    val separateSmsRcsChannels: Boolean = true,
    val ringtoneName: String = "KDF Royal Gold Chime"
)

data class StorageMetrics(
    val totalAppSizeMb: Float = 142.5f,
    val cacheSizeMb: Float = 38.2f,
    val mediaSizeMb: Float = 94.6f,
    val databaseSizeMb: Float = 9.7f,
    val cloudBackupSynced: Boolean = true,
    val lastBackupDate: String = "Hoy, 18:30"
)
