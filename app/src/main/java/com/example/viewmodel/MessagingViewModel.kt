package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KdfSoundEngine
import com.example.data.KdfMessagingRepository
import com.example.data.local.ScheduledMessageEntity
import com.example.model.*
import com.example.util.KdfNotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    data object Dashboard : Screen()
    data class Chat(val conversationId: String) : Screen()
    data object SettingsMenu : Screen()
    data object SettingsNetwork : Screen()
    data object SettingsNotifications : Screen()
    data object SettingsSecurity : Screen()
    data object SettingsStorage : Screen()
    data object SettingsAppearance : Screen()
    data object SettingsScheduledMessages : Screen()
    data object SecurityAudit : Screen()
    data object Permissions : Screen()
}

class MessagingViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = KdfMessagingRepository(application)

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow(FilterTab.ALL)
    val selectedTab: StateFlow<FilterTab> = _selectedTab.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _vaultPinInput = MutableStateFlow("")
    val vaultPinInput: StateFlow<String> = _vaultPinInput.asStateFlow()

    private val _vaultError = MutableStateFlow<String?>(null)
    val vaultError: StateFlow<String?> = _vaultError.asStateFlow()

    private val _isMultiSelectMode = MutableStateFlow(false)
    val isMultiSelectMode: StateFlow<Boolean> = _isMultiSelectMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()

    private val prefs = application.getSharedPreferences("kdf_lux_theme_prefs", android.content.Context.MODE_PRIVATE)

    // Interface Appearance & Metallic Themes (Default: Launch KDF Oro + Plata + Negro + Morado + Blanco)
    private val _metallicTheme = MutableStateFlow(
        runCatching {
            val saved = prefs.getString("metallic_theme", null)
            if (saved != null) com.example.ui.theme.MetallicTheme.valueOf(saved)
            else com.example.ui.theme.MetallicTheme.LAUNCH_GOLD_SILVER_PURPLE
        }.getOrDefault(com.example.ui.theme.MetallicTheme.LAUNCH_GOLD_SILVER_PURPLE)
    )
    val metallicTheme: StateFlow<com.example.ui.theme.MetallicTheme> = _metallicTheme.asStateFlow()

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isPremiumUnlocked = MutableStateFlow(prefs.getBoolean("is_premium_unlocked", true))
    val isPremiumUnlocked: StateFlow<Boolean> = _isPremiumUnlocked.asStateFlow()

    private val _borderStyle = MutableStateFlow(com.example.ui.theme.BorderStyle.LAUNCH_GOLD_SILVER_PURPLE)
    val borderStyle: StateFlow<com.example.ui.theme.BorderStyle> = _borderStyle.asStateFlow()

    private val _chatWallpaper = MutableStateFlow(com.example.ui.theme.ChatWallpaper.LAUNCH_KDF_AURORA)
    val chatWallpaper: StateFlow<com.example.ui.theme.ChatWallpaper> = _chatWallpaper.asStateFlow()

    private val _isGlassmorphism = MutableStateFlow(true)
    val isGlassmorphism: StateFlow<Boolean> = _isGlassmorphism.asStateFlow()

    private val _fontColorOption = MutableStateFlow(com.example.ui.theme.FontColorOption.PEARL_WHITE)
    val fontColorOption: StateFlow<com.example.ui.theme.FontColorOption> = _fontColorOption.asStateFlow()

    private val _textTransparency = MutableStateFlow(com.example.ui.theme.TextTransparency.OPAQUE_100)
    val textTransparency: StateFlow<com.example.ui.theme.TextTransparency> = _textTransparency.asStateFlow()

    private val _customImageUri = MutableStateFlow<String?>(null)
    val customImageUri: StateFlow<String?> = _customImageUri.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _bubbleFontSizeSp = MutableStateFlow(14)
    val bubbleFontSizeSp: StateFlow<Int> = _bubbleFontSizeSp.asStateFlow()

    private val _compactListDensity = MutableStateFlow(false)
    val compactListDensity: StateFlow<Boolean> = _compactListDensity.asStateFlow()

    val scheduledMessages = repository.getScheduledMessages().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList<com.example.data.local.ScheduledMessageEntity>()
    )

    fun scheduleMessage(conversationId: String, content: String, timestamp: Long) {
        viewModelScope.launch {
            repository.scheduleMessage(conversationId, content, timestamp)
        }
    }

    val securitySettings = repository.securitySettings
    val networkSettings = repository.networkSettings
    val storageMetrics = repository.storageMetrics

    // Playing audio state
    private val _playingAudioMessageId = MutableStateFlow<String?>(null)
    val playingAudioMessageId: StateFlow<String?> = _playingAudioMessageId.asStateFlow()

    private val _audioProgress = MutableStateFlow(0f)
    val audioProgress: StateFlow<Float> = _audioProgress.asStateFlow()

    private val _audioSpeed = MutableStateFlow(1.0f)
    val audioSpeed: StateFlow<Float> = _audioSpeed.asStateFlow()

    private var audioPlaybackJob: Job? = null

    // Voice recording state
    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _recordingDurationSec = MutableStateFlow(0)
    val recordingDurationSec: StateFlow<Int> = _recordingDurationSec.asStateFlow()
    private var recordingJob: Job? = null

    val conversations: StateFlow<List<Conversation>> = combine(
        repository.conversations,
        _selectedTab,
        _searchQuery,
        _isVaultUnlocked
    ) { all, tab, query, vaultUnlocked ->
        all.filter { conv ->
            if (conv.isVaultLocked && tab != FilterTab.VAULT && !vaultUnlocked) {
                false
            } else {
                when (tab) {
                    FilterTab.ALL -> !conv.isArchived && !conv.isSpam && !conv.isBlocked
                    FilterTab.RCS -> !conv.isArchived && !conv.isSpam && !conv.isBlocked && conv.protocol == MessageProtocol.RCS && !conv.isVaultLocked
                    FilterTab.SMS_MMS -> !conv.isArchived && !conv.isSpam && !conv.isBlocked && (conv.protocol == MessageProtocol.SMS || conv.protocol == MessageProtocol.MMS) && !conv.isVaultLocked
                    FilterTab.VAULT -> conv.isVaultLocked
                    FilterTab.ARCHIVED -> conv.isArchived
                    FilterTab.SPAM -> conv.isSpam || conv.isBlocked
                }
            }
        }.filter { conv ->
            if (query.isBlank()) true
            else conv.contactName.contains(query, ignoreCase = true) ||
                    conv.phoneNumber.contains(query, ignoreCase = true) ||
                    conv.lastMessageSnippet.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getMessagesForConversation(convId: String): Flow<List<ChatMessage>> {
        return repository.getMessagesForConversation(convId)
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun onSearchQueryChanged(q: String) {
        _searchQuery.value = q
    }

    fun onTabSelected(tab: FilterTab) {
        _selectedTab.value = tab
    }

    fun togglePin(conversationId: String) {
        viewModelScope.launch { repository.togglePin(conversationId) }
    }

    fun toggleArchive(conversationId: String) {
        viewModelScope.launch { repository.toggleArchive(conversationId) }
    }

    fun setArchived(conversationId: String, isArchived: Boolean) {
        viewModelScope.launch { repository.setArchived(conversationId, isArchived) }
    }

    fun setSpam(conversationId: String, isSpam: Boolean) {
        viewModelScope.launch { repository.setSpam(conversationId, isSpam) }
    }

    fun restoreFromSpam(conversationId: String) {
        viewModelScope.launch { repository.restoreFromSpam(conversationId) }
    }

    fun toggleMute(conversationId: String) {
        viewModelScope.launch { repository.toggleMute(conversationId) }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch { repository.deleteConversation(conversationId) }
    }

    fun blockConversation(conversationId: String) {
        viewModelScope.launch { repository.blockNumber(conversationId) }
    }

    fun markAsRead(conversationId: String) {
        viewModelScope.launch { repository.markAsRead(conversationId) }
    }

    fun toggleSelectConversation(conversationId: String) {
        _selectedIds.update { set ->
            if (set.contains(conversationId)) {
                val next = set - conversationId
                if (next.isEmpty()) _isMultiSelectMode.value = false
                next
            } else {
                _isMultiSelectMode.value = true
                set + conversationId
            }
        }
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
        _isMultiSelectMode.value = false
    }

    fun deleteSelectedConversations() {
        viewModelScope.launch {
            _selectedIds.value.forEach { repository.deleteConversation(it) }
            clearSelection()
        }
    }

    fun markSelectedAsRead() {
        viewModelScope.launch {
            _selectedIds.value.forEach { repository.markAsRead(it) }
            clearSelection()
        }
    }

    // Vault Authentication
    fun enterVaultDigit(digit: String) {
        if (_vaultPinInput.value.length < 4) {
            _vaultPinInput.update { it + digit }
            _vaultError.value = null
            if (_vaultPinInput.value.length == 4) {
                verifyVaultPin()
            }
        }
    }

    fun deleteVaultDigit() {
        if (_vaultPinInput.value.isNotEmpty()) {
            _vaultPinInput.update { it.dropLast(1) }
            _vaultError.value = null
        }
    }

    fun verifyVaultPin() {
        val master = securitySettings.value.masterPin
        if (_vaultPinInput.value == master) {
            _isVaultUnlocked.value = true
            _vaultPinInput.value = ""
            _vaultError.value = null
            KdfSoundEngine.playTone("send")
        } else {
            _vaultError.value = "PIN incorrecto. Intente de nuevo."
            _vaultPinInput.value = ""
            KdfSoundEngine.playTone("warning")
        }
    }

    fun biometricSimulateSuccess() {
        _isVaultUnlocked.value = true
        _vaultPinInput.value = ""
        _vaultError.value = null
        KdfSoundEngine.playTone("send")
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
        _vaultPinInput.value = ""
        if (_selectedTab.value == FilterTab.VAULT) {
            _selectedTab.value = FilterTab.ALL
        }
        KdfSoundEngine.playTone("receive")
    }

    // Audio Message Playback with REAL sound synthesis!
    fun togglePlayAudio(messageId: String, durationSec: Int = 12) {
        if (_playingAudioMessageId.value == messageId) {
            // Stop
            audioPlaybackJob?.cancel()
            _playingAudioMessageId.value = null
            _audioProgress.value = 0f
        } else {
            audioPlaybackJob?.cancel()
            _playingAudioMessageId.value = messageId
            _audioProgress.value = 0f

            audioPlaybackJob = viewModelScope.launch {
                KdfSoundEngine.playSynthesizedVoiceNote(
                    durationSec = durationSec.coerceIn(4, 30),
                    speed = _audioSpeed.value,
                    onProgress = { prog -> _audioProgress.value = prog },
                    isStillActive = { _playingAudioMessageId.value == messageId }
                )
                _playingAudioMessageId.value = null
                _audioProgress.value = 0f
            }
        }
    }

    fun cycleAudioSpeed() {
        val nextSpeed = when (_audioSpeed.value) {
            1.0f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }
        _audioSpeed.value = nextSpeed
    }

    // Voice recording
    fun startRecordingVoice() {
        _isRecordingVoice.value = true
        _recordingDurationSec.value = 0
        recordingJob?.cancel()
        KdfSoundEngine.playTone("receive")
        recordingJob = viewModelScope.launch {
            while (_isRecordingVoice.value) {
                delay(1000)
                _recordingDurationSec.update { it + 1 }
            }
        }
    }

    fun cancelRecordingVoice() {
        _isRecordingVoice.value = false
        recordingJob?.cancel()
        _recordingDurationSec.value = 0
    }

    fun sendVoiceRecording(conversationId: String) {
        val duration = _recordingDurationSec.value.coerceAtLeast(3)
        cancelRecordingVoice()
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = conversationId,
                content = "Mensaje de voz KDF LuX",
                type = MessageType.AUDIO,
                audioDuration = duration,
                audioTranscription = "Transcripción de voz procesada con éxito por el motor KDF LuX."
            )
        }
    }

    fun sendTextMessage(conversationId: String, text: String) {
        if (text.isNotBlank()) {
            viewModelScope.launch {
                repository.sendMessage(conversationId, text.trim())
            }
        }
    }

    fun startNewChat(contactName: String, phoneNumber: String) {
        viewModelScope.launch {
            val cleanName = contactName.trim().ifEmpty { phoneNumber.trim() }
            val convId = repository.createConversationAndSendFirstMessage(
                contactName = cleanName,
                phoneNumber = phoneNumber.trim(),
                initialMessage = "Hola $cleanName, canal cifrado KDF LuX iniciado."
            )
            _currentScreen.value = Screen.Chat(convId)
        }
    }

    fun sendMediaAttachment(conversationId: String, type: MessageType, description: String) {
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = conversationId,
                content = description,
                type = type
            )
        }
    }

    fun simulateIncomingSpamTest(
        text: String,
        sender: String = "+52 55 0011 2233",
        preferEngine: String? = null
    ) {
        viewModelScope.launch {
            repository.scanIncomingMessage(text, sender, preferEngine)
        }
    }

    fun setSpamAiEngine(engine: String) {
        repository.updateSecuritySettings { it.copy(spamAiEngine = engine) }
    }

    fun cleanCache(): Float = repository.cleanCache()
    fun cleanMedia(): Float = repository.cleanMedia()

    fun toggleRcs(enabled: Boolean) {
        repository.updateNetworkSettings { it.copy(rcsMasterToggle = enabled) }
    }

    fun updateSmsc(smsc: String) {
        repository.updateNetworkSettings { it.copy(smscNumber = smsc) }
    }

    fun toggleDeliveryMode(immediate: Boolean) {
        repository.updateNetworkSettings { it.copy(deliveryModeImmediate = immediate) }
    }

    fun togglePrivacyMasking(enabled: Boolean) {
        repository.updateSecuritySettings { it.copy(privacyMaskingLockscreen = enabled) }
    }

    fun toggleSpamAiProtection(enabled: Boolean) {
        repository.updateSecuritySettings { it.copy(spamAiProtection = enabled) }
    }

    fun setRingtone(name: String) {
        repository.updateNetworkSettings { it.copy(ringtoneName = name) }
        testPlayTone(name)
    }

    fun testPlayTone(name: String) {
        KdfSoundEngine.playTone(name)
    }

    fun setBubbleFontSize(sizeSp: Int) {
        _bubbleFontSizeSp.value = sizeSp
    }

    fun setCompactListDensity(compact: Boolean) {
        _compactListDensity.value = compact
    }

    fun setMetallicTheme(theme: com.example.ui.theme.MetallicTheme) {
        if (theme.isPremium && !_isPremiumUnlocked.value) return
        _metallicTheme.value = theme
        prefs.edit().putString("metallic_theme", theme.name).apply()
        KdfSoundEngine.playTone("royal")
    }

    fun toggleDarkMode(isDark: Boolean) {
        _isDarkMode.value = isDark
        prefs.edit().putBoolean("is_dark_mode", isDark).apply()
    }

    fun togglePremiumUnlocked(unlocked: Boolean) {
        _isPremiumUnlocked.value = unlocked
        prefs.edit().putBoolean("is_premium_unlocked", unlocked).apply()
        if (unlocked) {
            KdfSoundEngine.playTone("royal")
        }
    }

    fun setBorderStyle(style: com.example.ui.theme.BorderStyle) {
        _borderStyle.value = style
    }

    fun setChatWallpaper(wallpaper: com.example.ui.theme.ChatWallpaper) {
        _chatWallpaper.value = wallpaper
    }

    fun setFontColorOption(option: com.example.ui.theme.FontColorOption) {
        _fontColorOption.value = option
    }

    fun setTextTransparency(transparency: com.example.ui.theme.TextTransparency) {
        _textTransparency.value = transparency
    }

    fun setCustomImageWallpaper(uri: String) {
        _customImageUri.value = uri
        _chatWallpaper.value = com.example.ui.theme.ChatWallpaper.CUSTOM_IMAGE
    }

    fun toggleGlassmorphism(enabled: Boolean) {
        _isGlassmorphism.value = enabled
    }

    fun toggleSearchActive() {
        _isSearchActive.update { !it }
        if (!_isSearchActive.value) {
            _searchQuery.value = ""
        }
    }

    fun postTestSystemNotification(title: String, message: String) {
        val context = getApplication<Application>()
        KdfNotificationHelper.showTestNotification(context, title, message)
        KdfSoundEngine.playTone("royal")
    }

    // --- 100% OFFLINE LOCAL NLP (Java / AIDE / Termux) & 127.0.0.1 ENGINE ---
    private val _localEngineUrl = MutableStateFlow(prefs.getString("local_engine_url", "http://127.0.0.1:8080") ?: "http://127.0.0.1:8080")
    val localEngineUrl: StateFlow<String> = _localEngineUrl.asStateFlow()

    private val _localEngineStatus = MutableStateFlow("Desconectado / Standby en 127.0.0.1")
    val localEngineStatus: StateFlow<String> = _localEngineStatus.asStateFlow()

    fun updateLocalEngineUrl(url: String) {
        _localEngineUrl.value = url
        prefs.edit().putString("local_engine_url", url).apply()
        com.example.network.LocalEngineClient.updateBaseUrl(url)
    }

    fun testLocalEngineConnection() {
        viewModelScope.launch {
            _localEngineStatus.value = "Conectando a ${_localEngineUrl.value}..."
            try {
                com.example.network.LocalEngineClient.updateBaseUrl(_localEngineUrl.value)
                val res = com.example.network.LocalEngineClient.api.checkHealth()
                _localEngineStatus.value = "✓ Conectado a 127.0.0.1 (${res.status ?: "OK"})"
                KdfSoundEngine.playTone("royal")
            } catch (e: Exception) {
                _localEngineStatus.value = "⚠️ Sin respuesta en 127.0.0.1 (Usando motor local autónomo)"
                KdfSoundEngine.playTone("warning")
            }
        }
    }

    fun getSmartReplies(lastMessage: String?): List<String> {
        return com.example.nlp.LocalSmartReplyEngine.getInstance().generateSmartReplies(lastMessage)
    }

    fun summarizeConversation(messages: List<String>): String {
        return com.example.nlp.LocalSmartReplyEngine.getInstance().summarizeConversationOffline(messages)
    }

    fun translateOffline(text: String): String {
        return com.example.nlp.LocalSmartReplyEngine.getInstance().translateOffline(text)
    }

    fun checkLocalSpam(sender: String, text: String): com.example.nlp.LocalSpamClassifier.ClassificationResult {
        return com.example.nlp.LocalSpamClassifier.getInstance().classifyMessage(sender, text)
    }
}
