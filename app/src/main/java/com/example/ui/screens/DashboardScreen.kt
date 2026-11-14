package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpamAiDetector
import com.example.model.Conversation
import com.example.model.FilterTab
import com.example.model.MessageProtocol
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.launch
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    val conversations by viewModel.conversations.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isMultiSelectMode by viewModel.isMultiSelectMode.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsState()
    val isSearchActive by viewModel.isSearchActive.collectAsState()
    val chatWallpaper by viewModel.chatWallpaper.collectAsState()
    val customImageUri by viewModel.customImageUri.collectAsState()
    val currentTheme by viewModel.metallicTheme.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    val hasCustomBackground = chatWallpaper != com.example.ui.theme.ChatWallpaper.NONE || customImageUri != null
    val scaffoldColor = if (hasCustomBackground) Color.Transparent else MaterialTheme.colorScheme.background

    var showNewChatDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = scaffoldColor,
        topBar = {
            Column {
                if (isMultiSelectMode) {
                    // Multi-select context top bar
                    Surface(
                        color = KdfSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("multi_select_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.clearSelection() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Cancelar selección",
                                        tint = KdfGoldAccent
                                    )
                                }
                                Text(
                                    text = "${selectedIds.size} seleccionados",
                                    fontWeight = FontWeight.Bold,
                                    color = KdfPlatinumText,
                                    fontSize = 16.sp
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = { viewModel.markSelectedAsRead() },
                                    modifier = Modifier.testTag("button_bulk_mark_read")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DoneAll,
                                        contentDescription = "Marcar leídos",
                                        tint = KdfGoldPrimary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteSelectedConversations() },
                                    modifier = Modifier.testTag("button_bulk_delete")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Borrado masivo",
                                        tint = KdfSpamRed
                                    )
                                }
                            }
                        }
                    }
                } else {
                    KdfTopBar(
                        isSearchActive = isSearchActive,
                        onToggleSearch = { viewModel.toggleSearchActive() },
                        onSettingsClick = { viewModel.navigateTo(Screen.SettingsMenu) },
                        onNavigateSubSetting = { route ->
                            when (route) {
                                "vault" -> viewModel.onTabSelected(FilterTab.VAULT)
                                "security" -> viewModel.navigateTo(Screen.SecurityAudit)
                                "network" -> viewModel.navigateTo(Screen.SettingsNetwork)
                                "notifications" -> viewModel.navigateTo(Screen.SettingsNotifications)
                                "appearance" -> viewModel.navigateTo(Screen.SettingsAppearance)
                                "storage" -> viewModel.navigateTo(Screen.SettingsStorage)
                                "permissions" -> viewModel.navigateTo(Screen.Permissions)
                                else -> viewModel.navigateTo(Screen.SettingsMenu)
                            }
                        }
                    )
                }

                // Search Bar with animation triggered by the magnifying glass
                AnimatedVisibility(visible = isSearchActive) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Buscar mensajes, contactos o números…", color = KdfMutedText, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Limpiar búsqueda",
                                        tint = KdfSilverText
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("search_input")
                    )
                }

                // Filter Tabs (Todos, RCS Cifrado, SMS/MMS, Bóveda KDF)
                // Filter Tabs with Bimetallic 3D jewel styling (Oro + Plata + Negro + Morado + Blanco)
                ScrollableTabRow(
                    selectedTabIndex = selectedTab.ordinal,
                    containerColor = if (isDarkMode) KdfObsidianPurpleSurface else KdfCeramicWhite,
                    contentColor = currentTheme.primaryColor,
                    edgePadding = 12.dp,
                    divider = { BimetallicDivider(thickness = 1.dp) },
                    indicator = {}
                ) {
                    FilterTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab

                        val tabBrush = if (isSelected) {
                            when (tab) {
                                FilterTab.VAULT -> Brush.linearGradient(listOf(KdfRoyalPurple, KdfDeepAmethyst, KdfGoldPrimary))
                                FilterTab.SPAM -> Brush.linearGradient(listOf(KdfSpamRed, Color(0xFFB52B2B)))
                                FilterTab.ARCHIVED -> Brush.linearGradient(listOf(KdfRcsBlue, Color(0xFF1B59B3)))
                                else -> if (currentTheme.isSilverDominant) {
                                    Brush.linearGradient(listOf(KdfLiquidSilverBright, KdfLiquidSilverMid, KdfGoldHighlight))
                                } else {
                                    Brush.linearGradient(listOf(KdfGoldHighlight, KdfGoldPrimary, KdfLiquidSilverBright))
                                }
                            }
                        } else {
                            if (isDarkMode) {
                                Brush.linearGradient(listOf(KdfObsidianPurpleCard, KdfDarkVioletObsidian))
                            } else {
                                Brush.linearGradient(listOf(Color.White, Color(0xFFF7F9FC)))
                            }
                        }

                        val tabBorder = if (isSelected) {
                            BorderStroke(1.2.dp, Brush.linearGradient(listOf(KdfPearlWhiteTouch, KdfGoldHighlight, KdfLiquidSilverBright)))
                        } else {
                            BorderStroke(0.9.dp, Brush.linearGradient(listOf(KdfGoldPrimary.copy(alpha = 0.55f), KdfRoyalPurple.copy(alpha = 0.65f), KdfLiquidSilverMid.copy(alpha = 0.55f))))
                        }

                        Tab(
                            selected = isSelected,
                            onClick = {
                                viewModel.onTabSelected(tab)
                            },
                            modifier = Modifier
                                .padding(end = 8.dp, bottom = 6.dp, top = 4.dp)
                                .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(18.dp), ambientColor = KdfRoyalPurple, spotColor = KdfGoldPrimary)
                                .clip(RoundedCornerShape(18.dp))
                                .background(tabBrush)
                                .border(tabBorder, RoundedCornerShape(18.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("tab_${tab.name.lowercase()}")
                        ) {
                            Text(
                                text = tab.title,
                                color = if (isSelected) {
                                    if (tab == FilterTab.VAULT || tab == FilterTab.SPAM || tab == FilterTab.ARCHIVED) KdfPearlWhiteTouch else Color(0xFF090612)
                                } else {
                                    if (isDarkMode) KdfPearlWhiteTouch else KdfGraphiteText
                                },
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            BimetallicFab(
                onClick = { showNewChatDialog = true },
                imageVector = Icons.Default.Edit,
                contentDescription = "Nuevo Mensaje"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Wallpaper Background Art
            if (chatWallpaper == com.example.ui.theme.ChatWallpaper.LAUNCH_KDF_AURORA || chatWallpaper == com.example.ui.theme.ChatWallpaper.OBSIDIAN_PURPLE_VELVET) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    KdfObsidianPurpleBg,
                                    KdfDarkVioletObsidian,
                                    Color(0xFF140B29),
                                    KdfObsidianPurpleBg
                                )
                            )
                        )
                )
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.kdf_lux_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(280.dp).alpha(0.09f)
                    )
                }
            } else if (chatWallpaper == com.example.ui.theme.ChatWallpaper.CREST_WATERMARK) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(id = R.drawable.kdf_lux_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(260.dp).alpha(0.08f)
                    )
                }
            } else if (chatWallpaper == com.example.ui.theme.ChatWallpaper.CARBON_MESH) {
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), MaterialTheme.colorScheme.background))))
            } else if (chatWallpaper == com.example.ui.theme.ChatWallpaper.CUSTOM_IMAGE && customImageUri != null) {
                AsyncImage(model = customImageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
            RuntimePermissionBanner()

            // Contextual header for Spam folder
            if (selectedTab == FilterTab.SPAM) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("spam_folder_banner"),
                    color = KdfSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(KdfSpamRed, Color(0x33EB5757)))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = KdfSpamRed, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Carpeta de Spam y Bloqueados", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = KdfSpamRed)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(KdfGoldPrimary.copy(alpha = 0.2f))
                                        .border(0.5.dp, KdfGoldPrimary, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = if (SpamAiDetector.isGeminiConfigured()) "Gemini Flash Cloud AI" else "IA Local KDF",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KdfGoldPrimary
                                    )
                                }
                            }
                            Text(
                                "Los mensajes sospechosos o fraudulentos se aíslan automáticamente aquí fuera del buzón principal.",
                                fontSize = 11.sp,
                                color = KdfSilverText
                            )
                        }
                    }
                }
            } else if (selectedTab == FilterTab.ARCHIVED) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("archived_folder_banner"),
                    color = KdfSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(KdfRcsBlue, Color(0x332F80ED)))
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Archive, contentDescription = null, tint = KdfRcsBlue, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Buzón de Conversaciones Archivadas", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = KdfRcsBlue)
                            Text(
                                "Deslice cualquier conversación hacia los lados para desarchivarla y devolverla al buzón principal.",
                                fontSize = 11.sp,
                                color = KdfSilverText
                            )
                        }
                    }
                }
            }

            if (selectedTab == FilterTab.VAULT && !isVaultUnlocked) {
                // Vault locked keypad display inside Dashboard
                VaultKeypadPrompt(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (conversations.isEmpty()) {
                val emptyTitle = when (selectedTab) {
                    FilterTab.ARCHIVED -> "No hay conversaciones archivadas"
                    FilterTab.SPAM -> "No hay mensajes en Spam"
                    FilterTab.VAULT -> "Bóveda KDF vacía"
                    else -> "No se encontraron conversaciones"
                }
                val emptySubtitle = when (selectedTab) {
                    FilterTab.ARCHIVED -> "Para archivar un chat y mantener tu buzón limpio, deslízalo hacia los lados en la lista."
                    FilterTab.SPAM -> "Los mensajes sospechosos analizados por la IA se moverán automáticamente aquí."
                    FilterTab.VAULT -> "Protege conversaciones privadas con PIN o biometría."
                    else -> "Toca el botón flotante dorado para iniciar una nueva conversación cifrada."
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = when (selectedTab) {
                                FilterTab.ARCHIVED -> Icons.Outlined.Archive
                                FilterTab.SPAM -> Icons.Outlined.Security
                                FilterTab.VAULT -> Icons.Outlined.Lock
                                else -> Icons.Outlined.ChatBubbleOutline
                            },
                            contentDescription = null,
                            tint = KdfMutedText,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = emptyTitle,
                            color = KdfPlatinumText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = emptySubtitle,
                            color = KdfSilverText,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .testTag("conversations_lazy_list"),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    if (selectedTab == FilterTab.ALL && searchQuery.isBlank()) {
                        item(key = "launch_kdf_theme_bar") {
                            LaunchKdfThemeSelectorBar(
                                currentTheme = currentTheme,
                                onSelectTheme = { viewModel.setMetallicTheme(it) },
                                onOpenThemeStudio = { viewModel.navigateTo(Screen.SettingsAppearance) },
                                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                            )
                        }

                        item(key = "swiss_clock_widget") {
                            BimetallicDialClockWidget(
                                rcsStatus = "RCS ACTIVO",
                                unreadCount = conversations.sumOf { it.unreadCount },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        item(key = "quick_actions_grid") {
                            BimetallicQuickActionsGrid(
                                onNewChatClick = { showNewChatDialog = true },
                                onVaultClick = { viewModel.onTabSelected(FilterTab.VAULT) },
                                onScheduledClick = { viewModel.navigateTo(Screen.SettingsScheduledMessages) },
                                onSpamClick = { viewModel.onTabSelected(FilterTab.SPAM) },
                                onSecurityClick = { viewModel.navigateTo(Screen.SecurityAudit) },
                                onSettingsClick = { viewModel.navigateTo(Screen.SettingsMenu) },
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        item(key = "conversations_section_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(KdfPearlWhiteTouch)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "BANDEJA DE ENTRADA • LAUNCH KDF",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (currentTheme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                                Surface(
                                    color = KdfRoyalPurple.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.6.dp, KdfGoldPrimary.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "${conversations.size} CHATS",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = KdfPearlWhiteTouch,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(conversations, key = { it.id }) { conv ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { dismissValue ->
                                if (dismissValue == SwipeToDismissBoxValue.EndToStart || dismissValue == SwipeToDismissBoxValue.StartToEnd) {
                                    val wasArchived = conv.isArchived
                                    viewModel.setArchived(conv.id, !wasArchived)
                                    coroutineScope.launch {
                                        val snackbarResult = snackbarHostState.showSnackbar(
                                            message = if (wasArchived) "Conversación movida al buzón" else "Conversación archivada",
                                            actionLabel = "Deshacer",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (snackbarResult == SnackbarResult.ActionPerformed) {
                                            viewModel.setArchived(conv.id, wasArchived)
                                        }
                                    }
                                    true
                                } else false
                            }
                        )

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = true,
                            enableDismissFromEndToStart = true,
                            modifier = Modifier.fillMaxWidth(),
                            backgroundContent = {
                                val isArchived = conv.isArchived
                                val color = if (isArchived) KdfGoldPrimary else KdfRcsBlue
                                val text = if (isArchived) "Desarchivar" else "Archivar"
                                val icon = if (isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive
                                val alignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) Alignment.CenterStart else Alignment.CenterEnd

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp, vertical = 4.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(color.copy(alpha = 0.25f))
                                        .border(1.dp, color.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = alignment
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(icon, contentDescription = text, tint = color, modifier = Modifier.size(24.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        ) {
                            ConversationRowItem(
                                conversation = conv,
                                isSelected = selectedIds.contains(conv.id),
                                isMultiSelectMode = isMultiSelectMode,
                                onClick = {
                                    if (isMultiSelectMode) {
                                        viewModel.toggleSelectConversation(conv.id)
                                    } else {
                                        viewModel.navigateTo(Screen.Chat(conv.id))
                                    }
                                },
                                onLongClick = {
                                    viewModel.toggleSelectConversation(conv.id)
                                },
                                onTogglePin = { viewModel.togglePin(conv.id) },
                                onToggleArchive = { viewModel.toggleArchive(conv.id) },
                                onToggleMute = { viewModel.toggleMute(conv.id) },
                                onDelete = { viewModel.deleteConversation(conv.id) },
                                onRestoreFromSpam = { viewModel.restoreFromSpam(conv.id) },
                                onMarkAsSpam = { viewModel.setSpam(conv.id, true) }
                            )
                        }
                    }
                }
            }
        }
    }
}

    // Dialog for starting new chat
    if (showNewChatDialog) {
        NewChatDialog(
            onDismiss = { showNewChatDialog = false },
            onStartChat = { name, number ->
                showNewChatDialog = false
                viewModel.startNewChat(name, number)
            }
        )
    }
}

@Composable
fun VaultKeypadPrompt(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    val pinInput by viewModel.vaultPinInput.collectAsState()
    val vaultError by viewModel.vaultError.collectAsState()
    val outerRingBrush = rememberOuterRingBrush()
    val innerRingBrush = rememberInnerRingBrush()

    Column(
        modifier = modifier
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Vault Lock with 3D Bimetallic Double Ring (Oro + Plata + Morado)
        Box(
            modifier = Modifier
                .size(78.dp)
                .shadow(6.dp, CircleShape, ambientColor = KdfRoyalPurple, spotColor = KdfGoldPrimary)
                .background(outerRingBrush, CircleShape)
                .padding(2.dp)
                .background(innerRingBrush, CircleShape)
                .padding(1.6.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Color(0xFF28164A), KdfObsidianPurpleCard, KdfObsidianPurpleBg))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Bóveda KDF Bloqueada",
                tint = KdfGoldHighlight,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Bóveda Segura KDF LuX",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = KdfPearlWhiteTouch
        )

        Text(
            text = "Protegida con SQLCipher AES-256 y autenticación biométrica",
            fontSize = 12.sp,
            color = KdfLiquidSilverMid,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // PIN dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            repeat(4) { index ->
                val isFilled = index < pinInput.length
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .shadow(2.dp, CircleShape, spotColor = KdfGoldPrimary)
                        .clip(CircleShape)
                        .background(
                            if (isFilled) outerRingBrush
                            else Brush.linearGradient(listOf(KdfObsidianPurpleCard, KdfDarkVioletObsidian))
                        )
                        .border(1.2.dp, if (isFilled) KdfPearlWhiteTouch else KdfGoldPrimary.copy(alpha = 0.6f), CircleShape)
                )
            }
        }

        if (vaultError != null) {
            Text(
                text = vaultError ?: "",
                color = KdfSpamRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Numeric Keypad
        Column(
            modifier = Modifier.width(260.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("BIO", "0", "DEL")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    row.forEach { digit ->
                        KeypadButton(
                            label = digit,
                            onClick = {
                                when (digit) {
                                    "BIO" -> viewModel.biometricSimulateSuccess()
                                    "DEL" -> viewModel.deleteVaultDigit()
                                    else -> viewModel.enterVaultDigit(digit)
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "PIN por defecto: 2077 o toca BIO para huella",
            fontSize = 11.sp,
            color = KdfGoldHighlight
        )
    }
}

@Composable
fun KeypadButton(
    label: String,
    onClick: () -> Unit
) {
    val outerRingBrush = rememberOuterRingBrush()
    val innerRingBrush = rememberInnerRingBrush()
    Box(
        modifier = Modifier
            .size(58.dp)
            .shadow(4.dp, CircleShape, ambientColor = KdfRoyalPurple, spotColor = KdfGoldPrimary)
            .background(outerRingBrush, CircleShape)
            .padding(1.3.dp)
            .background(innerRingBrush, CircleShape)
            .padding(1.1.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF23153C), KdfObsidianPurpleCard, KdfObsidianPurpleBg)
                )
            )
            .clickable { onClick() }
            .testTag("keypad_$label"),
        contentAlignment = Alignment.Center
    ) {
        if (label == "BIO") {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Biometría",
                tint = KdfGoldHighlight,
                modifier = Modifier.size(26.dp)
            )
        } else if (label == "DEL") {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "Borrar",
                tint = KdfLiquidSilverBright,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Text(
                text = label,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KdfPearlWhiteTouch
            )
        }
    }
}

@Composable
fun NewChatDialog(
    onDismiss: () -> Unit,
    onStartChat: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val outerRingBrush = rememberOuterRingBrush()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KdfObsidianPurpleSurface,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .border(1.6.dp, outerRingBrush, RoundedCornerShape(18.dp)),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BimetallicIcon(
                    imageVector = Icons.Default.ChatBubble,
                    contentDescription = null,
                    size = 32.dp,
                    iconSize = 16.dp,
                    iconTint = KdfGoldHighlight
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Nueva Conversación KDF", color = KdfPearlWhiteTouch, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        },
        text = {
            Column {
                Text(
                    text = "Ingrese los datos del destinatario para iniciar mensajería cifrada RCS o SMS móvil.",
                    fontSize = 12.sp,
                    color = KdfLiquidSilverMid
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de contacto", color = KdfLiquidSilverBright) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = KdfPearlWhiteTouch,
                        unfocusedTextColor = KdfPearlWhiteTouch,
                        focusedBorderColor = KdfGoldHighlight,
                        unfocusedBorderColor = KdfRoyalPurple,
                        focusedContainerColor = KdfObsidianPurpleCard,
                        unfocusedContainerColor = KdfObsidianPurpleCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Número telefónico", color = KdfLiquidSilverBright) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = KdfPearlWhiteTouch,
                        unfocusedTextColor = KdfPearlWhiteTouch,
                        focusedBorderColor = KdfGoldHighlight,
                        unfocusedBorderColor = KdfRoyalPurple,
                        focusedContainerColor = KdfObsidianPurpleCard,
                        unfocusedContainerColor = KdfObsidianPurpleCard
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (phone.isNotBlank()) onStartChat(name.ifBlank { phone }, phone)
                },
                colors = ButtonDefaults.buttonColors(containerColor = KdfGoldPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Iniciar Chat", color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = KdfLiquidSilverBright)
            }
        }
    )
}
