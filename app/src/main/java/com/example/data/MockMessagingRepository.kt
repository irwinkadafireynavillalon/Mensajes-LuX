package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MockMessagingRepository {

    private val initialConversations = listOf(
        Conversation(
            id = "conv_1",
            contactName = "Director General KDF",
            phoneNumber = "+1 415 889 0011",
            avatarColorHex = 0xFFD4AF37,
            isPinned = true,
            isArchived = false,
            isMuted = false,
            isVaultLocked = false,
            unreadCount = 2,
            lastMessageSnippet = "🎤 Mensaje de voz (0:28) - Protocolos de cifrado aprobados.",
            lastMessageTimestamp = "hace 4 min",
            lastMessageEpoch = System.currentTimeMillis() - 240000,
            protocol = MessageProtocol.RCS,
            encryptionKeyFingerprint = "KDF-A81F-72D9-04BC-9812-E2EE"
        ),
        Conversation(
            id = "conv_vault_1",
            contactName = "Bóveda Alpha & Omega (Secreto)",
            phoneNumber = "+41 22 710 9900",
            avatarColorHex = 0xFF9B51E0,
            isPinned = true,
            isArchived = false,
            isMuted = false,
            isVaultLocked = true,
            unreadCount = 1,
            lastMessageSnippet = "🔒 Claves maestras SQLCipher rotadas con éxito.",
            lastMessageTimestamp = "14:15",
            lastMessageEpoch = System.currentTimeMillis() - 14400000,
            protocol = MessageProtocol.RCS,
            encryptionKeyFingerprint = "KDF-VAULT-QUANTUM-256-HEX"
        ),
        Conversation(
            id = "conv_2",
            contactName = "Elena Rostova (Ciberseguridad)",
            phoneNumber = "+52 55 4120 7788",
            avatarColorHex = 0xFF2F80ED,
            isPinned = false,
            isArchived = false,
            isMuted = false,
            isVaultLocked = false,
            unreadCount = 0,
            lastMessageSnippet = "El protocolo Double Ratchet de Signal está validado en los nodos.",
            lastMessageTimestamp = "hace 35 min",
            lastMessageEpoch = System.currentTimeMillis() - 2100000,
            protocol = MessageProtocol.RCS,
            encryptionKeyFingerprint = "SIG-98BC-21DF-6632-11A0-RCS"
        ),
        Conversation(
            id = "conv_spam_1",
            contactName = "+52 55 9182 3044",
            phoneNumber = "+52 55 9182 3044",
            avatarColorHex = 0xFFEB5757,
            isPinned = false,
            isArchived = false,
            isMuted = false,
            isVaultLocked = false,
            unreadCount = 1,
            lastMessageSnippet = "⚠️ [POSIBLE SPAM] URGENTE: Su cuenta ha sido bloqueada. Ingrese...",
            lastMessageTimestamp = "Ayer",
            lastMessageEpoch = System.currentTimeMillis() - 86400000,
            protocol = MessageProtocol.SMS,
            isBlocked = false
        ),
        Conversation(
            id = "conv_3",
            contactName = "Comandante Rodrigo",
            phoneNumber = "+52 81 1234 5678",
            avatarColorHex = 0xFF27AE60,
            isPinned = false,
            isArchived = false,
            isMuted = true,
            isVaultLocked = false,
            unreadCount = 0,
            lastMessageSnippet = "Confirmada la entrega por SMS estándar del enlace de radio.",
            lastMessageTimestamp = "Ayer",
            lastMessageEpoch = System.currentTimeMillis() - 90000000,
            protocol = MessageProtocol.SMS
        ),
        Conversation(
            id = "conv_4",
            contactName = "Ingeniería Satelital KDF",
            phoneNumber = "+1 800 555 0199",
            avatarColorHex = 0xFFF2994A,
            isPinned = false,
            isArchived = false,
            isMuted = false,
            isVaultLocked = false,
            unreadCount = 0,
            lastMessageSnippet = "📷 Adjunto: Diagrama espectral de frecuencias MMS.",
            lastMessageTimestamp = "12 Oct",
            lastMessageEpoch = System.currentTimeMillis() - 172800000,
            protocol = MessageProtocol.MMS
        )
    )

    private val initialMessages: Map<String, List<ChatMessage>> = mapOf(
        "conv_1" to listOf(
            ChatMessage(
                id = "m1_1",
                conversationId = "conv_1",
                senderName = "Director General KDF",
                isOutgoing = false,
                content = "Saludos ingeniero. La junta directiva solicita el reporte del sistema multiprotocolo KDF LuX.",
                timestamp = System.currentTimeMillis() - 600000,
                timestampFormatted = "18:39",
                protocol = MessageProtocol.RCS,
                status = MessageDeliveryStatus.READ
            ),
            ChatMessage(
                id = "m1_2",
                conversationId = "conv_1",
                senderName = "Yo",
                isOutgoing = true,
                content = "Todo el motor E2EE bajo Signal Protocol y la bóveda biométrica SQLCipher están operando al 100%.",
                timestamp = System.currentTimeMillis() - 480000,
                timestampFormatted = "18:41",
                protocol = MessageProtocol.RCS,
                status = MessageDeliveryStatus.READ
            ),
            ChatMessage(
                id = "m1_3",
                conversationId = "conv_1",
                senderName = "Director General KDF",
                isOutgoing = false,
                content = "Excelente. Le envío la confirmación por nota de voz.",
                timestamp = System.currentTimeMillis() - 360000,
                timestampFormatted = "18:43",
                protocol = MessageProtocol.RCS,
                status = MessageDeliveryStatus.READ,
                type = MessageType.AUDIO,
                audioDurationSec = 28,
                audioWaveform = listOf(0.2f, 0.4f, 0.8f, 0.9f, 0.6f, 0.3f, 0.5f, 0.85f, 0.7f, 0.4f, 0.9f, 0.65f, 0.3f, 0.7f, 0.8f, 0.5f, 0.2f, 0.6f),
                audioTranscription = "Revisión completada de los protocolos de seguridad cuántica KDF LuX. Proceder con el despliegue oficial para todos los terminales autorizados."
            )
        ),
        "conv_vault_1" to listOf(
            ChatMessage(
                id = "mv_1",
                conversationId = "conv_vault_1",
                senderName = "Bóveda Alpha & Omega",
                isOutgoing = false,
                content = "Bienvenido a la Bóveda Segura KDF. Este canal está protegido por biometría y clave AES-256.",
                timestamp = System.currentTimeMillis() - 20000000,
                timestampFormatted = "13:30",
                protocol = MessageProtocol.RCS,
                status = MessageDeliveryStatus.READ
            ),
            ChatMessage(
                id = "mv_2",
                conversationId = "conv_vault_1",
                senderName = "Bóveda Alpha & Omega",
                isOutgoing = false,
                content = "🔒 Claves maestras SQLCipher rotadas con éxito. Hash de integridad SHA-256 confirmado.",
                timestamp = System.currentTimeMillis() - 14400000,
                timestampFormatted = "14:15",
                protocol = MessageProtocol.RCS,
                status = MessageDeliveryStatus.READ
            )
        ),
        "conv_spam_1" to listOf(
            ChatMessage(
                id = "ms_1",
                conversationId = "conv_spam_1",
                senderName = "+52 55 9182 3044",
                isOutgoing = false,
                content = "URGENTE BANCO: Su tarjeta KDF ha sido bloqueada por movimientos sospechosos. Ingrese a http://bit.ly/banco-seguro-kdf para validar su código de verificación de inmediato o su cuenta será cancelada.",
                timestamp = System.currentTimeMillis() - 86400000,
                timestampFormatted = "Ayer 15:40",
                protocol = MessageProtocol.SMS,
                status = MessageDeliveryStatus.READ,
                isSpam = true,
                spamReason = "Motor IA KDF: Detectada alta probabilidad de Smishing (94%). Enlace sospechoso bit.ly y suplantación bancaria con ingeniería social de urgencia.",
                spamConfidence = 0.94f
            )
        ),
        "conv_2" to listOf(
            ChatMessage(
                id = "m2_1",
                conversationId = "conv_2",
                senderName = "Elena Rostova",
                isOutgoing = false,
                content = "El protocolo Double Ratchet de Signal está validado en los nodos.",
                timestamp = System.currentTimeMillis() - 2100000,
                timestampFormatted = "hace 35 min",
                protocol = MessageProtocol.RCS,
                status = MessageDeliveryStatus.READ
            )
        )
    )

    private val _conversations = MutableStateFlow(initialConversations)
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _messages = MutableStateFlow(initialMessages)
    val messages: StateFlow<Map<String, List<ChatMessage>>> = _messages.asStateFlow()

    private val _securitySettings = MutableStateFlow(SecuritySettings())
    val securitySettings: StateFlow<SecuritySettings> = _securitySettings.asStateFlow()

    private val _networkSettings = MutableStateFlow(NetworkSettings())
    val networkSettings: StateFlow<NetworkSettings> = _networkSettings.asStateFlow()

    private val _storageMetrics = MutableStateFlow(StorageMetrics())
    val storageMetrics: StateFlow<StorageMetrics> = _storageMetrics.asStateFlow()

    fun togglePin(conversationId: String) {
        _conversations.update { list ->
            list.map {
                if (it.id == conversationId) it.copy(isPinned = !it.isPinned) else it
            }.sortedWith(compareByDescending<Conversation> { it.isPinned }.thenByDescending { it.lastMessageEpoch })
        }
    }

    fun toggleArchive(conversationId: String) {
        _conversations.update { list ->
            list.map {
                if (it.id == conversationId) it.copy(isArchived = !it.isArchived) else it
            }
        }
    }

    fun toggleMute(conversationId: String) {
        _conversations.update { list ->
            list.map {
                if (it.id == conversationId) it.copy(isMuted = !it.isMuted) else it
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        _conversations.update { list -> list.filterNot { it.id == conversationId } }
        _messages.update { map -> map.filterKeys { it != conversationId } }
    }

    fun markAsRead(conversationId: String) {
        _conversations.update { list ->
            list.map { if (it.id == conversationId) it.copy(unreadCount = 0) else it }
        }
    }

    fun blockNumber(conversationId: String) {
        _conversations.update { list ->
            list.map { if (it.id == conversationId) it.copy(isBlocked = true, unreadCount = 0) else it }
        }
    }

    fun sendMessage(
        conversationId: String,
        content: String,
        type: MessageType = MessageType.TEXT,
        mediaUri: String? = null,
        audioDuration: Int = 0,
        audioTranscription: String? = null
    ) {
        val currentProtocol = if (_networkSettings.value.rcsMasterToggle) MessageProtocol.RCS else MessageProtocol.SMS
        val now = System.currentTimeMillis()
        val newMessage = ChatMessage(
            id = "msg_${now}",
            conversationId = conversationId,
            senderName = "Yo",
            isOutgoing = true,
            content = content,
            timestamp = now,
            timestampFormatted = "Ahora",
            protocol = currentProtocol,
            status = MessageDeliveryStatus.SENT,
            type = type,
            mediaUri = mediaUri,
            audioDurationSec = audioDuration,
            audioWaveform = if (type == MessageType.AUDIO) listOf(0.3f, 0.7f, 0.9f, 0.5f, 0.8f, 0.4f, 0.7f, 0.3f, 0.6f, 0.9f, 0.5f) else emptyList(),
            audioTranscription = audioTranscription
        )

        _messages.update { currentMap ->
            val updatedList = (currentMap[conversationId] ?: emptyList()).toMutableList().apply {
                add(newMessage)
            }
            currentMap + (conversationId to updatedList)
        }

        val snippet = when (type) {
            MessageType.AUDIO -> "🎤 Mensaje de voz (${audioDuration}s)"
            MessageType.IMAGE -> "📷 Foto adjunta"
            MessageType.LOCATION -> "📍 Ubicación compartida"
            MessageType.CONTACT -> "👤 Contacto compartido"
            MessageType.FILE -> "📎 Documento adjunto"
            else -> content
        }

        _conversations.update { list ->
            list.map {
                if (it.id == conversationId) {
                    it.copy(
                        lastMessageSnippet = snippet,
                        lastMessageTimestamp = "Ahora",
                        lastMessageEpoch = now,
                        protocol = currentProtocol
                    )
                } else it
            }.sortedWith(compareByDescending<Conversation> { it.isPinned }.thenByDescending { it.lastMessageEpoch })
        }
    }

    fun scanIncomingMessage(text: String, sender: String = "+52 55 0011 2233") {
        val scan = SpamAiDetector.analyzeMessage(text)
        val now = System.currentTimeMillis()
        val convId = "conv_scan_${now}"
        val newConv = Conversation(
            id = convId,
            contactName = sender,
            phoneNumber = sender,
            avatarColorHex = if (scan.isSpam) 0xFFEB5757 else 0xFF2F80ED,
            isPinned = false,
            isArchived = false,
            isMuted = false,
            isVaultLocked = false,
            unreadCount = 1,
            lastMessageSnippet = if (scan.isSpam) "⚠️ [POSIBLE SPAM] ${text.take(40)}..." else text,
            lastMessageTimestamp = "Ahora",
            lastMessageEpoch = now,
            protocol = MessageProtocol.SMS
        )

        val newMsg = ChatMessage(
            id = "msg_${now}",
            conversationId = convId,
            senderName = sender,
            isOutgoing = false,
            content = text,
            timestamp = now,
            timestampFormatted = "Ahora",
            protocol = MessageProtocol.SMS,
            status = MessageDeliveryStatus.READ,
            isSpam = scan.isSpam,
            spamReason = scan.reason,
            spamConfidence = scan.confidence
        )

        _conversations.update { listOf(newConv) + it }
        _messages.update { it + (convId to listOf(newMsg)) }
    }

    fun cleanCache(): Float {
        val freed = _storageMetrics.value.cacheSizeMb
        _storageMetrics.update {
            it.copy(
                cacheSizeMb = 0.8f,
                totalAppSizeMb = (it.totalAppSizeMb - freed + 0.8f).coerceAtLeast(10f)
            )
        }
        return freed
    }

    fun cleanMedia(): Float {
        val freed = _storageMetrics.value.mediaSizeMb * 0.7f
        _storageMetrics.update {
            it.copy(
                mediaSizeMb = (it.mediaSizeMb - freed).coerceAtLeast(2f),
                totalAppSizeMb = (it.totalAppSizeMb - freed).coerceAtLeast(10f)
            )
        }
        return freed
    }

    fun updateSecuritySettings(transform: (SecuritySettings) -> SecuritySettings) {
        _securitySettings.update(transform)
    }

    fun updateNetworkSettings(transform: (NetworkSettings) -> NetworkSettings) {
        _networkSettings.update(transform)
    }
}
