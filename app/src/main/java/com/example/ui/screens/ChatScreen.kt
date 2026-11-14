package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import coil.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MessageProtocol
import com.example.model.MessageType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversationId: String,
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(Screen.Dashboard)
    }

    val conversations by viewModel.conversations.collectAsState()
    val messages by viewModel.getMessagesForConversation(conversationId).collectAsState(initial = emptyList())
    val playingAudioId by viewModel.playingAudioMessageId.collectAsState()
    val audioProgress by viewModel.audioProgress.collectAsState()
    val audioSpeed by viewModel.audioSpeed.collectAsState()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsState()
    val recordingDurationSec by viewModel.recordingDurationSec.collectAsState()

    val bubbleFontSizeSp by viewModel.bubbleFontSizeSp.collectAsState()
    val isGlassmorphism by viewModel.isGlassmorphism.collectAsState()
    val chatWallpaper by viewModel.chatWallpaper.collectAsState()
    val fontColorOption by viewModel.fontColorOption.collectAsState()
    val textTransparency by viewModel.textTransparency.collectAsState()
    val borderStyle by viewModel.borderStyle.collectAsState()

    val customImageUri by viewModel.customImageUri.collectAsState()
    var isChatSearchActive by remember { mutableStateOf(false) }
    var chatSearchQuery by remember { mutableStateOf("") }
    var showScheduleDialog by remember { mutableStateOf(false) }

    val conversation = remember(conversations, conversationId) {
        conversations.find { it.id == conversationId }
    }

    val lastIncomingMessage = remember(messages) {
        messages.lastOrNull { !it.isOutgoing }?.content ?: messages.lastOrNull()?.content
    }
    val smartReplies = remember(lastIncomingMessage) {
        viewModel.getSmartReplies(lastIncomingMessage)
    }

    var showNlpToolsDialog by remember { mutableStateOf(false) }
    var nlpResultTitle by remember { mutableStateOf("Texto Inteligente") }
    var nlpResultText by remember { mutableStateOf<String?>(null) }

    val filteredMessages = remember(messages, chatSearchQuery) {
        if (chatSearchQuery.isBlank()) messages
        else messages.filter { it.content.contains(chatSearchQuery, ignoreCase = true) }
    }

    var showMediaSheet by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.sendMediaAttachment(conversationId, MessageType.IMAGE, "Foto adjunta: ${uri.lastPathSegment ?: "imagen"}")
        }
    }

    val listState = rememberLazyListState()

    // Scroll to bottom on new messages or when keyboard opens
    LaunchedEffect(filteredMessages.size) {
        if (filteredMessages.isNotEmpty()) {
            listState.animateScrollToItem(filteredMessages.size - 1)
        }
    }

    val currentTheme = LocalMetallicTheme.current
    val isDarkMode = LocalIsDarkMode.current
    val outerRingBrush = rememberOuterRingBrush()
    val innerRingBrush = rememberInnerRingBrush()
    val hasCustomBackground = chatWallpaper != com.example.ui.theme.ChatWallpaper.NONE || customImageUri != null
    val bgColor = if (hasCustomBackground) Color.Transparent else MaterialTheme.colorScheme.background

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = bgColor,
        topBar = {
            Column {
                Surface(
                    color = if (isDarkMode) KdfObsidianPurpleSurface else KdfCeramicWhite,
                    tonalElevation = 3.dp,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDarkMode) {
                                    Brush.horizontalGradient(
                                        listOf(
                                            KdfObsidianPurpleBg,
                                            KdfDarkVioletObsidian,
                                            Color(0xFF1A0F30),
                                            KdfObsidianPurpleSurface
                                        )
                                    )
                                } else {
                                    Brush.horizontalGradient(listOf(KdfCeramicWhite, KdfIvoryPearl))
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(Screen.Dashboard) },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("chat_back_button")
                        ) {
                            BimetallicIcon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Regresar",
                                size = 36.dp,
                                iconSize = 18.dp,
                                iconTint = if (currentTheme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Contact Avatar with Double Metallic Ring (Gold+Silver / Silver+Gold)
                        val avatarColor = Color(conversation?.avatarColorHex ?: 0xFFD4AF37)
                        val initials = conversation?.contactName?.take(2)?.uppercase() ?: "KD"

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(3.dp, CircleShape, ambientColor = KdfRoyalPurple, spotColor = KdfGoldPrimary)
                                .background(outerRingBrush, CircleShape)
                                .padding(1.3.dp)
                                .background(innerRingBrush, CircleShape)
                                .padding(1.1.dp)
                                .clip(CircleShape)
                                .background(avatarColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = KdfPearlWhiteTouch,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Contact Name & Protocol status chip
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = conversation?.contactName ?: "Conversación KDF",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDarkMode) KdfPearlWhiteTouch else KdfGraphiteText,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val protocol = conversation?.protocol ?: MessageProtocol.RCS
                                val badgeColor = when (protocol) {
                                    MessageProtocol.RCS -> KdfRcsBlue
                                    MessageProtocol.SMS -> KdfSmsGreen
                                    MessageProtocol.MMS -> Color(0xFFF2994A)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (protocol == MessageProtocol.RCS) "RCS Cifrado Signal" else "SMS Móvil",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = KdfLeadGrey
                                )
                            }
                        }

                        // Search in Chat Button with 3D bimetallic icon
                        IconButton(
                            onClick = {
                                isChatSearchActive = !isChatSearchActive
                                if (!isChatSearchActive) chatSearchQuery = ""
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("button_chat_search")
                        ) {
                            BimetallicIcon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar mensajes en el chat",
                                size = 36.dp,
                                iconSize = 18.dp,
                                iconTint = if (isChatSearchActive) KdfGoldHighlight else KdfGoldShadow,
                                glowEffect = isChatSearchActive
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Offline Local NLP Tools Button (AIDE / Termux Compatible)
                        IconButton(
                            onClick = {
                                nlpResultText = null
                                showNlpToolsDialog = true
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("button_chat_nlp_tools")
                        ) {
                            BimetallicIcon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Texto Inteligente Local",
                                size = 36.dp,
                                iconSize = 18.dp,
                                iconTint = KdfGoldShadow
                            )
                        }
                    }
                }
                BimetallicDivider(thickness = 0.8.dp)

                // In-Chat Search Bar
                AnimatedVisibility(visible = isChatSearchActive) {
                    Surface(
                        color = KdfCeramicWhite,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = chatSearchQuery,
                            onValueChange = { chatSearchQuery = it },
                            placeholder = { Text("Buscar en esta conversación…", fontSize = 12.sp, color = KdfLeadGrey) },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = KdfGoldShadow, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                if (chatSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { chatSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Borrar", modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFBFBFC),
                                unfocusedContainerColor = Color(0xFFFBFBFC),
                                focusedTextColor = KdfGraphiteText,
                                unfocusedTextColor = KdfGraphiteText,
                                focusedBorderColor = KdfGoldPrimary,
                                unfocusedBorderColor = KdfChromeBorder
                            )
                        )
                    }
                }
            }
        },
        bottomBar = {
            ChatInputBar(
                protocol = conversation?.protocol ?: MessageProtocol.RCS,
                isRecording = isRecordingVoice,
                recordingSeconds = recordingDurationSec,
                smartReplies = smartReplies,
                onSelectSmartReply = { reply ->
                    viewModel.sendTextMessage(conversationId, reply)
                },
                onSendMessage = { text ->
                    viewModel.sendTextMessage(conversationId, text)
                },
                onOpenMediaPicker = { showMediaSheet = true },
                onScheduleMessage = { showScheduleDialog = true },
                onStartRecording = { viewModel.startRecordingVoice() },
                onCancelRecording = { viewModel.cancelRecordingVoice() },
                onSendRecording = { viewModel.sendVoiceRecording(conversationId) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Wallpaper Background Art
            if (chatWallpaper == ChatWallpaper.LAUNCH_KDF_AURORA || chatWallpaper == ChatWallpaper.OBSIDIAN_PURPLE_VELVET) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    KdfObsidianPurpleBg,
                                    KdfDarkVioletObsidian,
                                    Color(0xFF160B2E),
                                    KdfObsidianPurpleBg
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.kdf_lux_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(270.dp)
                            .alpha(0.09f)
                    )
                }
            } else if (chatWallpaper == ChatWallpaper.CREST_WATERMARK) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.kdf_lux_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(260.dp)
                            .alpha(0.08f)
                    )
                }
            } else if (chatWallpaper == ChatWallpaper.CARBON_MESH) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.background,
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )
            } else if (chatWallpaper == ChatWallpaper.CUSTOM_IMAGE && customImageUri != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = customImageUri,
                        contentDescription = "Fondo de chat personalizado",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.20f)
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("chat_messages_lazy_column"),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                // E2EE Protocol Header Banner (clean without lock icon)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.outline, Color.Transparent)))
                        ) {
                            Text(
                                text = "Comunicaciones protegidas mediante Signal E2EE y base de datos SQLCipher.",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                items(filteredMessages, key = { it.id }) { msg ->
                    MessageBubbleItem(
                        message = msg,
                        isPlaying = playingAudioId == msg.id,
                        playbackProgress = audioProgress,
                        audioSpeed = audioSpeed,
                        fontSizeSp = bubbleFontSizeSp,
                        isTranslucent = isGlassmorphism,
                        fontColor = fontColorOption.color,
                        textAlpha = textTransparency.alpha,
                        borderWidthDp = borderStyle.widthDp,
                        borderAlpha = borderStyle.colorAlpha,
                        onTogglePlayAudio = { viewModel.togglePlayAudio(msg.id, msg.audioDurationSec) },
                        onCycleAudioSpeed = { viewModel.cycleAudioSpeed() },
                        onBlockSpamSender = { viewModel.blockConversation(conversationId) }
                    )
                }
            }
        }
    }

    if (showMediaSheet) {
        MediaPickerModalSheet(
            onDismiss = { showMediaSheet = false },
            onSelectOption = { type, desc ->
                showMediaSheet = false
                if (type == MessageType.IMAGE) {
                    // Launch real Photo Picker
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } else {
                    viewModel.sendMediaAttachment(conversationId, type, desc)
                }
            }
        )
    }

    if (showScheduleDialog) {
        var scheduleText by remember { mutableStateOf("") }
        var selectedDelayMinutes by remember { mutableStateOf(10) }

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            containerColor = KdfObsidianPurpleSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.border(1.6.dp, outerRingBrush, RoundedCornerShape(18.dp)),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        size = 32.dp,
                        iconSize = 16.dp,
                        iconTint = KdfGoldHighlight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Programar Envío KDF", color = KdfPearlWhiteTouch, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                }
            },
            text = {
                Column {
                    Text(
                        text = "El mensaje será programado para enviarse automáticamente a través del enrutador de mensajería.",
                        fontSize = 12.sp,
                        color = KdfLiquidSilverMid
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = scheduleText,
                        onValueChange = { scheduleText = it },
                        placeholder = { Text("Contenido del mensaje programado…", color = KdfLiquidSilverMid) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = KdfPearlWhiteTouch,
                            unfocusedTextColor = KdfPearlWhiteTouch,
                            focusedBorderColor = KdfGoldHighlight,
                            unfocusedBorderColor = KdfRoyalPurple,
                            focusedContainerColor = KdfObsidianPurpleCard,
                            unfocusedContainerColor = KdfObsidianPurpleCard
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tiempo de espera para el envío:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = KdfGoldHighlight)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(5 to "5 min", 15 to "15 min", 60 to "1 hora", 1440 to "1 día").forEach { (mins, label) ->
                            val isSelected = selectedDelayMinutes == mins
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) KdfGoldPrimary else KdfObsidianPurpleCard,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) KdfPearlWhiteTouch else KdfRoyalPurple),
                                modifier = Modifier
                                    .clickable { selectedDelayMinutes = mins }
                                    .padding(2.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSelected) Color.Black else KdfPearlWhiteTouch,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (scheduleText.isNotBlank()) {
                            val timestamp = System.currentTimeMillis() + (selectedDelayMinutes * 60 * 1000L)
                            viewModel.scheduleMessage(conversationId, scheduleText, timestamp)
                            showScheduleDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KdfGoldPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Programar", color = Color.Black, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancelar", color = KdfLiquidSilverBright)
                }
            }
        )
    }

    if (showNlpToolsDialog) {
        AlertDialog(
            onDismissRequest = { showNlpToolsDialog = false },
            containerColor = KdfObsidianPurpleSurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.border(1.6.dp, outerRingBrush, RoundedCornerShape(18.dp)),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        size = 32.dp,
                        iconSize = 16.dp,
                        iconTint = KdfGoldHighlight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Texto Inteligente Local",
                        color = KdfPearlWhiteTouch,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Motor NLP 100% autónomo y offline (Java AIDE/Termux). Sin consumo de datos móviles ni costos de nube.",
                        fontSize = 11.sp,
                        color = KdfLiquidSilverMid
                    )

                    BimetallicDivider(thickness = 0.8.dp)

                    // Action 1: Resumen Offline
                    BimetallicJewelButton(
                        onClick = {
                            val texts = messages.map { it.content }
                            nlpResultTitle = "Resumen Rápido Offline"
                            nlpResultText = viewModel.summarizeConversation(texts)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Summarize, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Resumen Rápido del Chat", color = KdfPearlWhiteTouch, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Action 2: Traductor Offline
                    BimetallicJewelButton(
                        onClick = {
                            val target = messages.lastOrNull { !it.isOutgoing }?.content
                                ?: messages.lastOrNull()?.content
                                ?: "Hola, ¿cómo estás?"
                            nlpResultTitle = "Traductor Offline (ES <-> EN)"
                            nlpResultText = "Original: \"$target\"\n\n" + viewModel.translateOffline(target)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = KdfLiquidSilverBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Traducir Último Mensaje", color = KdfPearlWhiteTouch, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Action 3: Auditoría Antifraude Local
                    BimetallicJewelButton(
                        onClick = {
                            val target = messages.lastOrNull { !it.isOutgoing }?.content
                                ?: messages.lastOrNull()?.content
                                ?: ""
                            val sender = conversation?.phoneNumber ?: "Desconocido"
                            val result = viewModel.checkLocalSpam(sender, target)
                            nlpResultTitle = "Auditoría Regex Antifraude"
                            val rules = if (result.detectedRules.isEmpty()) "Ninguna" else result.detectedRules.joinToString("\n• ", prefix = "• ")
                            nlpResultText = "Veredicto: ${result.verdict.name}\nPuntuación de Riesgo: ${result.threatScore}%\n\n${result.explanation}\n\nReglas Disparadas:\n$rules"
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = KdfSmsGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Escanear Spam / Smishing", color = KdfPearlWhiteTouch, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Display Output if available
                    if (nlpResultText != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KdfObsidianPurpleCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGoldPrimary.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = nlpResultTitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KdfGoldHighlight
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = nlpResultText ?: "",
                                    fontSize = 11.sp,
                                    color = KdfPearlWhiteTouch
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNlpToolsDialog = false }) {
                    Text("Cerrar", color = KdfGoldHighlight, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}
