package com.example.data

import android.content.Context
import com.example.audio.KdfSoundEngine
import com.example.data.local.ConversationEntity
import com.example.data.local.KdfSecureDatabase
import com.example.data.local.MessageEntity
import com.example.data.local.ScheduledMessageDao
import com.example.data.local.ScheduledMessageEntity
import com.example.model.*
import com.example.util.KdfNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KdfMessagingRepository(
    private val context: Context,
    private val database: KdfSecureDatabase = KdfSecureDatabase.getInstance(context)
) {
    private val conversationDao = database.conversationDao()
    private val messageDao = database.messageDao()
    private val scheduledMessageDao = database.scheduledMessageDao()
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _securitySettings = MutableStateFlow(SecuritySettings())
    val securitySettings: StateFlow<SecuritySettings> = _securitySettings.asStateFlow()

    private val _networkSettings = MutableStateFlow(NetworkSettings())
    val networkSettings: StateFlow<NetworkSettings> = _networkSettings.asStateFlow()

    private val _storageMetrics = MutableStateFlow(StorageMetrics())
    val storageMetrics: StateFlow<StorageMetrics> = _storageMetrics.asStateFlow()

    val conversations: Flow<List<Conversation>> = conversationDao.getAllConversations()
        .map { list -> list.map { it.toDomain() } }

    init {
        scope.launch {
            checkAndPrepopulateDatabase()
        }
    }

    private suspend fun checkAndPrepopulateDatabase() {
        val existing = conversationDao.getAllConversations().first()
        if (existing.isEmpty()) {
            val initialConvs = listOf(
                ConversationEntity(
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
                    protocol = "RCS",
                    encryptionKeyFingerprint = "KDF-A81F-72D9-04BC-9812-E2EE"
                ),
                ConversationEntity(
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
                    protocol = "RCS",
                    encryptionKeyFingerprint = "KDF-VAULT-QUANTUM-256-HEX"
                ),
                ConversationEntity(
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
                    protocol = "RCS",
                    encryptionKeyFingerprint = "SIG-98BC-21DF-6632-11A0-RCS"
                ),
                ConversationEntity(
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
                    protocol = "SMS",
                    isBlocked = true,
                    isSpam = true
                ),
                ConversationEntity(
                    id = "conv_archived_1",
                    contactName = "Soporte Antiguo KDF (2025)",
                    phoneNumber = "+1 800 555 9900",
                    avatarColorHex = 0xFF7F8C8D,
                    isPinned = false,
                    isArchived = true,
                    isMuted = true,
                    isVaultLocked = false,
                    unreadCount = 0,
                    lastMessageSnippet = "Ticket #9024 cerrado satisfactoriamente.",
                    lastMessageTimestamp = "20 Ene",
                    lastMessageEpoch = System.currentTimeMillis() - 2592000000,
                    protocol = "SMS",
                    isBlocked = false,
                    isSpam = false
                ),
                ConversationEntity(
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
                    protocol = "SMS"
                ),
                ConversationEntity(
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
                    protocol = "MMS"
                )
            )
            conversationDao.insertAll(initialConvs)

            val initialMsgs = listOf(
                MessageEntity(
                    id = "m1_1",
                    conversationId = "conv_1",
                    senderName = "Director General KDF",
                    isOutgoing = false,
                    content = "Saludos ingeniero. La junta directiva solicita el reporte del sistema multiprotocolo KDF LuX.",
                    timestamp = System.currentTimeMillis() - 600000,
                    timestampFormatted = "18:39",
                    protocol = "RCS",
                    status = "READ"
                ),
                MessageEntity(
                    id = "m1_2",
                    conversationId = "conv_1",
                    senderName = "Yo",
                    isOutgoing = true,
                    content = "Todo el motor E2EE bajo Signal Protocol y la base segura SQLCipher están operando al 100%.",
                    timestamp = System.currentTimeMillis() - 480000,
                    timestampFormatted = "18:41",
                    protocol = "RCS",
                    status = "READ"
                ),
                MessageEntity(
                    id = "m1_3",
                    conversationId = "conv_1",
                    senderName = "Director General KDF",
                    isOutgoing = false,
                    content = "Excelente. Le envío la confirmación por nota de voz.",
                    timestamp = System.currentTimeMillis() - 360000,
                    timestampFormatted = "18:43",
                    protocol = "RCS",
                    status = "READ",
                    type = "AUDIO",
                    audioDurationSec = 28,
                    audioWaveformCsv = "0.2,0.4,0.8,0.9,0.6,0.3,0.5,0.85,0.7,0.4,0.9,0.65,0.3,0.7,0.8,0.5,0.2,0.6",
                    audioTranscription = "Revisión completada de los protocolos de seguridad cuántica KDF LuX. Proceder con el despliegue oficial para todos los terminales autorizados."
                ),
                MessageEntity(
                    id = "mv_1",
                    conversationId = "conv_vault_1",
                    senderName = "Bóveda Alpha & Omega",
                    isOutgoing = false,
                    content = "Bienvenido a la Bóveda Segura KDF. Este canal está protegido por biometría y clave AES-256.",
                    timestamp = System.currentTimeMillis() - 20000000,
                    timestampFormatted = "13:30",
                    protocol = "RCS",
                    status = "READ"
                ),
                MessageEntity(
                    id = "mv_2",
                    conversationId = "conv_vault_1",
                    senderName = "Bóveda Alpha & Omega",
                    isOutgoing = false,
                    content = "🔒 Claves maestras SQLCipher rotadas con éxito. Hash de integridad SHA-256 confirmado.",
                    timestamp = System.currentTimeMillis() - 14400000,
                    timestampFormatted = "14:15",
                    protocol = "RCS",
                    status = "READ"
                ),
                MessageEntity(
                    id = "ms_1",
                    conversationId = "conv_spam_1",
                    senderName = "+52 55 9182 3044",
                    isOutgoing = false,
                    content = "URGENTE BANCO: Su tarjeta KDF ha sido bloqueada por movimientos sospechosos. Ingrese a http://bit.ly/banco-seguro-kdf para validar su código de verificación de inmediato o su cuenta será cancelada.",
                    timestamp = System.currentTimeMillis() - 86400000,
                    timestampFormatted = "Ayer 15:40",
                    protocol = "SMS",
                    status = "READ",
                    isSpam = true,
                    spamReason = "Motor IA KDF: Detectada alta probabilidad de Smishing (94%). Enlace sospechoso bit.ly y suplantación bancaria con urgencia.",
                    spamConfidence = 0.94f
                ),
                MessageEntity(
                    id = "m2_1",
                    conversationId = "conv_2",
                    senderName = "Elena Rostova",
                    isOutgoing = false,
                    content = "El protocolo Double Ratchet de Signal está validado en los nodos.",
                    timestamp = System.currentTimeMillis() - 2100000,
                    timestampFormatted = "hace 35 min",
                    protocol = "RCS",
                    status = "READ"
                )
            )
            messageDao.insertMessages(initialMsgs)
        }
    }

    fun getMessagesForConversation(conversationId: String): Flow<List<ChatMessage>> {
        return messageDao.getMessagesForConversation(conversationId)
            .map { list -> list.map { it.toDomain() } }
    }

    suspend fun togglePin(conversationId: String) {
        conversationDao.togglePin(conversationId)
    }

    suspend fun toggleArchive(conversationId: String) {
        conversationDao.toggleArchive(conversationId)
    }

    suspend fun toggleMute(conversationId: String) {
        conversationDao.toggleMute(conversationId)
    }

    suspend fun deleteConversation(conversationId: String) {
        conversationDao.deleteById(conversationId)
        messageDao.deleteMessagesForConversation(conversationId)
    }

    suspend fun markAsRead(conversationId: String) {
        conversationDao.markAsRead(conversationId)
    }

    suspend fun blockNumber(conversationId: String) {
        conversationDao.blockConversation(conversationId)
    }

    suspend fun setArchived(conversationId: String, isArchived: Boolean) {
        conversationDao.setArchived(conversationId, isArchived)
    }

    suspend fun setSpam(conversationId: String, isSpam: Boolean) {
        conversationDao.setSpam(conversationId, isSpam)
    }

    suspend fun restoreFromSpam(conversationId: String) {
        conversationDao.unblockConversation(conversationId)
    }

    fun getScheduledMessages(): Flow<List<ScheduledMessageEntity>> {
        return scheduledMessageDao.getPendingMessages()
    }

    suspend fun scheduleMessage(conversationId: String, content: String, timestamp: Long) {
        val message = ScheduledMessageEntity(
            conversationId = conversationId,
            content = content,
            scheduledTimestamp = timestamp
        )
        scheduledMessageDao.insert(message)
    }

    suspend fun createConversationAndSendFirstMessage(
        contactName: String,
        phoneNumber: String,
        initialMessage: String
    ): String {
        val currentProtocol = if (_networkSettings.value.rcsMasterToggle) MessageProtocol.RCS else MessageProtocol.SMS
        val now = System.currentTimeMillis()
        val convId = "conv_new_$now"
        val cleanName = contactName.trim().ifEmpty { phoneNumber.trim() }
        val cleanPhone = phoneNumber.trim().ifEmpty { "+52 55 0000 0000" }

        val newConv = ConversationEntity(
            id = convId,
            contactName = cleanName,
            phoneNumber = cleanPhone,
            avatarColorHex = 0xFFD4AF37,
            lastMessageSnippet = initialMessage,
            lastMessageTimestamp = "Ahora",
            lastMessageEpoch = now,
            protocol = currentProtocol.name
        )
        conversationDao.insertOrUpdate(newConv)

        val newMsg = MessageEntity(
            id = "msg_$now",
            conversationId = convId,
            senderName = "Yo",
            isOutgoing = true,
            content = initialMessage,
            timestamp = now,
            timestampFormatted = "Ahora",
            protocol = currentProtocol.name,
            status = "SENT",
            type = MessageType.TEXT.name
        )
        messageDao.insertMessage(newMsg)
        KdfSoundEngine.playTone("send")
        return convId
    }

    suspend fun sendMessage(
        conversationId: String,
        content: String,
        type: MessageType = MessageType.TEXT,
        mediaUri: String? = null,
        audioDuration: Int = 0,
        audioTranscription: String? = null
    ) {
        val currentProtocol = if (_networkSettings.value.rcsMasterToggle) MessageProtocol.RCS else MessageProtocol.SMS
        val now = System.currentTimeMillis()

        val snippet = when (type) {
            MessageType.AUDIO -> "🎤 Mensaje de voz (${audioDuration}s)"
            MessageType.IMAGE -> "📷 Foto adjunta"
            MessageType.LOCATION -> "📍 Ubicación compartida"
            MessageType.CONTACT -> "👤 Contacto compartido"
            MessageType.FILE -> "📎 Documento adjunto"
            else -> content
        }

        val existing = conversationDao.getAllConversations().first().find { it.id == conversationId }
        val updatedConv = if (existing != null) {
            existing.copy(
                lastMessageSnippet = snippet,
                lastMessageTimestamp = "Ahora",
                lastMessageEpoch = now,
                protocol = currentProtocol.name
            )
        } else {
            ConversationEntity(
                id = conversationId,
                contactName = conversationId.replace("conv_new_", "Contacto "),
                phoneNumber = "+52 55 1234 5678",
                lastMessageSnippet = snippet,
                lastMessageTimestamp = "Ahora",
                lastMessageEpoch = now,
                protocol = currentProtocol.name
            )
        }
        // Must insert/update parent ConversationEntity BEFORE child MessageEntity to satisfy Room ForeignKey constraint
        conversationDao.insertOrUpdate(updatedConv)

        val newMsg = MessageEntity(
            id = "msg_${now}",
            conversationId = conversationId,
            senderName = "Yo",
            isOutgoing = true,
            content = content,
            timestamp = now,
            timestampFormatted = "Ahora",
            protocol = currentProtocol.name,
            status = "SENT",
            type = type.name,
            audioDurationSec = audioDuration,
            audioWaveformCsv = if (type == MessageType.AUDIO) "0.3,0.7,0.9,0.5,0.8,0.4,0.7,0.3,0.6,0.9,0.5" else "",
            audioTranscription = audioTranscription,
            mediaUri = mediaUri
        )

        messageDao.insertMessage(newMsg)

        // Play real audible send chime!
        KdfSoundEngine.playTone("send")
    }

    suspend fun scanIncomingMessage(
        text: String,
        sender: String = "+52 55 0011 2233",
        preferEngine: String? = null
    ) {
        val engine = preferEngine ?: _securitySettings.value.spamAiEngine
        val scan = SpamAiDetector.classifyMessage(text, engine)
        val now = System.currentTimeMillis()

        val normalizedSender = sender.trim()
        val existing = conversationDao.getAllConversations().first().find {
            it.phoneNumber.trim() == normalizedSender || it.contactName.trim() == normalizedSender
        }

        val targetConvId = existing?.id ?: "conv_sender_${normalizedSender.replace("+", "").replace(" ", "").replace("-", "")}"
        val snippet = if (scan.isSpam) "⚠️ [${scan.category}] ${text.take(45)}..." else text

        val targetConv = if (existing != null) {
            existing.copy(
                lastMessageSnippet = snippet,
                lastMessageTimestamp = "Ahora",
                lastMessageEpoch = now,
                unreadCount = existing.unreadCount + 1,
                isSpam = scan.isSpam || existing.isSpam,
                isBlocked = scan.isSpam || existing.isBlocked
            )
        } else {
            ConversationEntity(
                id = targetConvId,
                contactName = sender,
                phoneNumber = sender,
                avatarColorHex = if (scan.isSpam) 0xFFEB5757 else 0xFF2F80ED,
                isPinned = false,
                isArchived = false,
                isMuted = false,
                isVaultLocked = false,
                unreadCount = 1,
                lastMessageSnippet = snippet,
                lastMessageTimestamp = "Ahora",
                lastMessageEpoch = now,
                protocol = "SMS",
                isBlocked = scan.isSpam,
                isSpam = scan.isSpam
            )
        }
        conversationDao.insertOrUpdate(targetConv)

        val newMsg = MessageEntity(
            id = "msg_${now}_${(100..999).random()}",
            conversationId = targetConvId,
            senderName = sender,
            isOutgoing = false,
            content = text,
            timestamp = now,
            timestampFormatted = "Ahora",
            protocol = "SMS",
            status = "READ",
            isSpam = scan.isSpam,
            spamReason = scan.reason,
            spamConfidence = scan.confidence
        )
        messageDao.insertMessage(newMsg)

        // Play real audible alert & emit system notification
        if (scan.isSpam) {
            KdfSoundEngine.playTone("warning")
            KdfNotificationHelper.showTestNotification(
                context = context,
                title = "⚠️ ALERTA SPAM (${scan.engineUsed})",
                message = "Mensaje aislado en Carpeta Spam: ${text.take(70)}"
            )
        } else {
            KdfSoundEngine.playTone(_networkSettings.value.ringtoneName)
            KdfNotificationHelper.showTestNotification(
                context = context,
                title = "Mensaje de $sender",
                message = text
            )
        }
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
