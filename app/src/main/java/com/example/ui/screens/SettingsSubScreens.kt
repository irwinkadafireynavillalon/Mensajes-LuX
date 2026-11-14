package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.example.R
import com.example.data.local.ScheduledMessageEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen

// --- 1. SETTINGS MAIN MENU HUB ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMenuScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.navigateTo(Screen.Dashboard) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ajustes KDF LuX", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Dashboard) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isPremiumUnlocked by viewModel.isPremiumUnlocked.collectAsState()
            val currentTheme by viewModel.metallicTheme.collectAsState()

            // KDF LuX VIP / Premium Status & Quick Launch KDF Switcher Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(KdfGoldHighlight, KdfLiquidSilverBright, KdfRoyalPurple))
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = KdfGoldHighlight,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Edición VIP • Launch KDF",
                                        fontWeight = FontWeight.ExtraBold,
                                        color = KdfPearlWhiteTouch,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = if (isPremiumUnlocked) KdfGoldPrimary else KdfRoyalPurple,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isPremiumUnlocked) "VIP ACTIVO" else "BLOQUEADO",
                                            color = if (isPremiumUnlocked) Color.Black else Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Temas exclusivos Oro+Plata+Negro+Morado y Plata+Oro con toque Blanco Perla",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Switch(
                            checked = isPremiumUnlocked,
                            onCheckedChange = { viewModel.togglePremiumUnlocked(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = KdfGoldPrimary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LaunchKdfThemeSelectorBar(
                        currentTheme = currentTheme,
                        onSelectTheme = { viewModel.setMetallicTheme(it) }
                    )
                }
            }

            Text("Categorías de Configuración KDF", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            SettingsNavCard(
                title = "Ajuste de Interfaz y Temas Launch KDF",
                subtitle = "Oro con Plata, Plata con Oro, Negro, Morado Imperial y Blanco Perla",
                icon = Icons.Outlined.Palette,
                iconColor = MaterialTheme.colorScheme.primary,
                testTag = "nav_settings_appearance"
            ) { viewModel.navigateTo(Screen.SettingsAppearance) }

            SettingsNavCard(
                title = "Sonidos de Alerta y Notificaciones",
                subtitle = "Tonos reales KDF, prueba sonora y notificaciones del sistema",
                icon = Icons.Outlined.NotificationsActive,
                iconColor = MaterialTheme.colorScheme.secondary,
                testTag = "nav_settings_notifications"
            ) { viewModel.navigateTo(Screen.SettingsNotifications) }

            SettingsNavCard(
                title = "Bóveda Segura KDF (Biometría y PIN)",
                subtitle = "Acceso a la bóveda privada protegida con SQLCipher AES-256",
                icon = Icons.Outlined.Lock,
                iconColor = KdfVaultPurple,
                testTag = "nav_settings_vault"
            ) { viewModel.navigateTo(Screen.SecurityAudit) }

            SettingsNavCard(
                title = "Seguridad y Cifrado E2EE",
                subtitle = "Signal Double Ratchet, verificación de claves y escudo IA",
                icon = Icons.Outlined.Security,
                iconColor = KdfRcsBlue,
                testTag = "nav_settings_security"
            ) { viewModel.navigateTo(Screen.SettingsSecurity) }

            SettingsNavCard(
                title = "Red y Protocolos (RCS y SMS)",
                subtitle = "Gestión RCS, SMSC técnico y modo de entrega",
                icon = Icons.Outlined.CellTower,
                iconColor = KdfRcsBlue,
                testTag = "nav_settings_network"
            ) { viewModel.navigateTo(Screen.SettingsNetwork) }

            SettingsNavCard(
                title = "Almacenamiento y Caché",
                subtitle = "Limpiador de memoria, depuración de medios y copia en la nube",
                icon = Icons.Outlined.Storage,
                iconColor = Color(0xFFF2994A),
                testTag = "nav_settings_storage"
            ) { viewModel.navigateTo(Screen.SettingsStorage) }

            SettingsNavCard(
                title = "Mensajes Programados",
                subtitle = "Gestiona tus SMS/RCS programados para el futuro",
                icon = Icons.Default.Schedule,
                iconColor = KdfGoldPrimary,
                testTag = "nav_settings_scheduled"
            ) { viewModel.navigateTo(Screen.SettingsScheduledMessages) }

            SettingsNavCard(
                title = "Matriz de Permisos del Sistema",
                subtitle = "Diagnóstico y concesión de permisos de SMS, micrófono y contactos",
                icon = Icons.Default.VerifiedUser,
                iconColor = KdfSmsGreen,
                testTag = "nav_settings_permissions"
            ) { viewModel.navigateTo(Screen.Permissions) }
        }
    }
}

// --- 2. SETTINGS APPEARANCE & METALLIC THEMES SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppearanceScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.navigateTo(Screen.SettingsMenu) }

    val currentTheme by viewModel.metallicTheme.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val borderStyle by viewModel.borderStyle.collectAsState()
    val chatWallpaper by viewModel.chatWallpaper.collectAsState()
    val isGlassmorphism by viewModel.isGlassmorphism.collectAsState()
    val fontColorOption by viewModel.fontColorOption.collectAsState()
    val textTransparency by viewModel.textTransparency.collectAsState()
    val customImageUri by viewModel.customImageUri.collectAsState()
    val fontSizeSp by viewModel.bubbleFontSizeSp.collectAsState()
    val compactDensity by viewModel.compactListDensity.collectAsState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setCustomImageWallpaper(uri.toString())
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Ajuste de Interfaz y Estilo", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.SettingsMenu) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Theme Mode: Dark vs Light
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Modo de Iluminación (Oscuro / Claro)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                            Text(if (isDarkMode) "Modo Oscuro Metálico (Negro Obsidiana)" else "Modo Claro Metálico (Platino Luminoso)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.toggleDarkMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            thumbContent = {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        )
                    }
                }
            }

            val isPremiumUnlocked by viewModel.isPremiumUnlocked.collectAsState()

            // KDF LuX VIP / Premium Unlock & Quick Dual-Tone Switcher
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(KdfGoldHighlight, KdfLiquidSilverBright, KdfRoyalPurple))
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Desbloqueo Modo Premium / VIP KDF", fontWeight = FontWeight.ExtraBold, color = KdfPearlWhiteTouch, fontSize = 14.sp)
                            }
                            Text(
                                text = if (isPremiumUnlocked) "Modo VIP Activo: Todos los temas Launch KDF y Bimetálico Real Perla desbloqueados." else "Activa el modo Premium para desbloquear temas exclusivos bajo llave.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = isPremiumUnlocked,
                            onCheckedChange = { viewModel.togglePremiumUnlocked(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = KdfGoldPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Selector Rápido Bimetálico (Oro+Plata vs Plata+Oro con Negro, Morado y Blanco):",
                        color = KdfGoldHighlight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LaunchKdfThemeSelectorBar(
                        currentTheme = currentTheme,
                        onSelectTheme = { viewModel.setMetallicTheme(it) }
                    )
                }
            }

            // Metallic Palettes Selector (Launch KDF + Luxury Themes)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, KdfRoyalPurple, Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Estudio de Temas Launch KDF y Metales Nobles", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("Combinaciones profesionales Oro con Plata, Plata con Oro, Negro Obsidiana, Morado Imperial y Blanco Perla:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    MetallicTheme.entries.forEach { theme ->
                        val isSelected = currentTheme == theme
                        val isLocked = theme.isPremium && !isPremiumUnlocked
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.surfaceVariant
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (isSelected) 1.6.dp else 0.7.dp,
                                    color = if (isSelected) theme.primaryColor else Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (isLocked) {
                                        viewModel.togglePremiumUnlocked(true)
                                    }
                                    viewModel.setMetallicTheme(theme)
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(theme.previewGradient))
                                        .border(1.2.dp, KdfPearlWhiteTouch.copy(alpha = 0.75f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isLocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Tema Premium Bloqueado",
                                            tint = Color.Black,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = theme.title,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) theme.primaryColor else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 13.sp
                                        )
                                        if (theme.isLaunchKdf) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                color = KdfRoyalPurple.copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(4.dp),
                                                border = androidx.compose.foundation.BorderStroke(0.6.dp, KdfGoldHighlight)
                                            ) {
                                                Text(
                                                    text = "LAUNCH KDF",
                                                    color = KdfPearlWhiteTouch,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        if (theme.isPremium) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Surface(
                                                color = KdfGoldPrimary.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(4.dp),
                                                border = androidx.compose.foundation.BorderStroke(0.6.dp, KdfGoldPrimary)
                                            ) {
                                                Text(
                                                    text = if (isLocked) "🔒 VIP" else "VIP",
                                                    color = KdfGoldHighlight,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(theme.subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                }
                            }

                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Activo", tint = theme.primaryColor, modifier = Modifier.size(20.dp))
                            } else if (isLocked) {
                                Icon(Icons.Default.Lock, contentDescription = "Bloqueado", tint = KdfGoldPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Font Color Options (Color de Letras)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Color de Letras (Tipografía)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("Elige el tono de color para el texto de los mensajes:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    FontColorOption.entries.forEach { option ->
                        val isSelected = fontColorOption == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(0.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { viewModel.setFontColorOption(option) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(option.color ?: MaterialTheme.colorScheme.primary)
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = option.title,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Text Transparency (Trasparente / Opacidad)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Transparencia de Texto (Efecto Vidrio)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("Ajusta el nivel de transparencia o solidez en la lectura de mensajes:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextTransparency.entries.forEach { t ->
                            val isSelected = textTransparency == t
                            Button(
                                onClick = { viewModel.setTextTransparency(t) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = t.title.split(" ").first(),
                                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Border & Glassmorphism Options (Transparencia y Bordes)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Estilo de Bordes y Contornos", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Border style selector
                    Text("Elige el tipo de borde para burbujas y tarjetas:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    BorderStyle.entries.forEach { bStyle ->
                        val isSelected = borderStyle == bStyle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(0.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { viewModel.setBorderStyle(bStyle) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bStyle.title,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Translucent bubble toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Burbujas Translúcidas (Vidrio Ahumado)", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Transparencia sutil para visualizar el fondo metálico del chat", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Switch(
                            checked = isGlassmorphism,
                            onCheckedChange = { viewModel.toggleGlassmorphism(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }

            // Chat Wallpaper & Custom Image Option (Opción de agregar imagen)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fondo de Conversación e Imágenes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("Elige el fondo del hilo de chat o carga una imagen personalizada de la galería:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    ChatWallpaper.entries.forEach { wp ->
                        val isSelected = chatWallpaper == wp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(0.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.setChatWallpaper(wp)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(wp.title, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                                Text(wp.description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Button to add custom image via Photo Picker
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = ButtonDefaults.outlinedButtonBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, Color.Transparent))),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("button_pick_custom_image")
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (customImageUri != null) "Cambiar Imagen de Fondo (Activa) ✓" else "Elegir Imagen de Fondo desde Galería",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Font Size & Density
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tamaño de Fuente de Mensajes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(12 to "Pequeño", 14 to "Normal", 16 to "Grande", 18 to "Extra").forEach { (sz, label) ->
                            val isSelected = fontSizeSp == sz
                            Button(
                                onClick = { viewModel.setBubbleFontSize(sz) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface, fontSize = 11.sp)
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0x1FFFFFFF), modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Densidad Compacta de Lista", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                            Text("Muestra más conversaciones simultáneas", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        }
                        Switch(
                            checked = compactDensity,
                            onCheckedChange = { viewModel.setCompactListDensity(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

// --- 3. SETTINGS NOTIFICATIONS SCREEN (WITH REAL SYSTEM NOTIFICATION TRIGGER) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsNotificationsScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.navigateTo(Screen.SettingsMenu) }
    val networkSettings by viewModel.networkSettings.collectAsState()
    val availableTones = listOf("KDF Royal Chime", "Crystal Gold", "Imperial Chime", "SMS Clásico")
    var notificationSentMsg by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Sonidos y Notificaciones", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.SettingsMenu) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Real System Notification Launcher Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Notificaciones del Sistema Android", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    }
                    Text("Comprueba la integración con el centro de notificaciones y la barra de estado de Android:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))

                    Button(
                        onClick = {
                            viewModel.postTestSystemNotification(
                                title = "MENSAJES KDF LuX",
                                message = "Director General KDF: Protocolos de cifrado y audio validados con éxito."
                            )
                            notificationSentMsg = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().testTag("button_test_system_notification")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviar Notificación de Prueba al Sistema", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (notificationSentMsg) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("✓ Notificación emitida con éxito. Revisa la barra superior.", color = KdfSmsGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tones Preview
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tonos de Mensaje KDF LuX", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("Toca el icono de reproducción para escuchar cada tono por el altavoz:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))

                    availableTones.forEach { toneName ->
                        val isSelected = networkSettings.ringtoneName == toneName
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .border(0.5.dp, if (isSelected) MaterialTheme.colorScheme.primary else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                                .clickable { viewModel.setRingtone(toneName) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.setRingtone(toneName) },
                                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(toneName, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            }

                            IconButton(
                                onClick = { viewModel.testPlayTone(toneName) },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Probar sonido", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 4. SETTINGS NETWORK SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsNetworkScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.navigateTo(Screen.SettingsMenu) }
    val networkSettings by viewModel.networkSettings.collectAsState()
    val localEngineUrl by viewModel.localEngineUrl.collectAsState()
    val localEngineStatus by viewModel.localEngineStatus.collectAsState()
    var smscInput by remember { mutableStateOf(networkSettings.smscNumber) }
    var urlInput by remember { mutableStateOf(localEngineUrl) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Red, Protocolos y Motor 127.0.0.1", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.SettingsMenu) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Local 127.0.0.1 Engine Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(KdfGoldPrimary, KdfRoyalPurple, Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dns, contentDescription = null, tint = KdfGoldHighlight)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Motor Local y Servidor en 127.0.0.1", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                    }
                    Text("Conecta la app a tu servidor local de IA, Ollama u Ollama-proxy (sin Firebase ni nube externa):", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("URL del Motor Local (ej. http://127.0.0.1:8080)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = KdfGoldPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { viewModel.updateLocalEngineUrl(urlInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = KdfObsidianPurpleCard)
                        ) {
                            Text("Guardar URL", color = KdfPearlWhiteTouch, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.testLocalEngineConnection() },
                            colors = ButtonDefaults.buttonColors(containerColor = KdfGoldPrimary)
                        ) {
                            Text("Probar Conexión", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Estado: $localEngineStatus", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (localEngineStatus.startsWith("✓")) KdfSmsGreen else KdfGoldHighlight)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(KdfRcsBlue, Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Servicio de Chat RCS", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                            Text("Habilita mensajería enriquecida por Wi-Fi o datos móviles con cifrado E2EE", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Switch(
                            checked = networkSettings.rcsMasterToggle,
                            onCheckedChange = { viewModel.toggleRcs(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = MaterialTheme.colorScheme.primary)
                        )
                    }

                    HorizontalDivider(color = Color(0x1FFFFFFF), modifier = Modifier.padding(vertical = 12.dp))

                    Text("Número del Centro SMS (SMSC)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                    Text("Parámetro técnico para el envío de mensajes cortos vía operadora", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = smscInput,
                            onValueChange = { smscInput = it },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.updateSmsc(smscInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Guardar", color = Color.Black, fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = Color(0x1FFFFFFF), modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Modo de Entrega", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
                            Text(if (networkSettings.deliveryModeImmediate) "Envío Inmediato de alta prioridad" else "Envío Programado en lotes (Ahorro de batería)", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { viewModel.toggleDeliveryMode(!networkSettings.deliveryModeImmediate) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text(if (networkSettings.deliveryModeImmediate) "Inmediato" else "Programado", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- 5. SETTINGS SECURITY SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSecurityScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.navigateTo(Screen.SettingsMenu) }
    val securitySettings by viewModel.securitySettings.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Seguridad y Bóveda Cifrada", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.SettingsMenu) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(KdfVaultPurple, Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cifrado en Reposo (SQLCipher AES-256)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("La base de datos local SQLite/Room está cifrada mediante claves criptográficas AES de 256 bits.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Ocultamiento de Contenido (Privacy Masking)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                    Text("Oculta el texto en la pantalla de bloqueo mostrando solo 'Nuevo mensaje KDF'.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Switch(
                        checked = securitySettings.privacyMaskingLockscreen,
                        onCheckedChange = { viewModel.togglePrivacyMasking(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )

                    HorizontalDivider(color = Color(0x1FFFFFFF), modifier = Modifier.padding(vertical = 10.dp))

                    Text("Escudo Antifraude e IA Smishing", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
                    Text("Escaneo heurístico y NLP de lenguaje sospechoso y enlaces bancarios no reconocidos.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Switch(
                        checked = securitySettings.spamAiProtection,
                        onCheckedChange = { viewModel.toggleSpamAiProtection(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = KdfSpamRed)
                    )
                }
            }
        }
    }
}

// --- 6. SETTINGS STORAGE SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsStorageScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler { viewModel.navigateTo(Screen.SettingsMenu) }
    val storageMetrics by viewModel.storageMetrics.collectAsState()
    var freedNotice by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Almacenamiento y Caché", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.SettingsMenu) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(Color(0xFFF2994A), Color.Transparent)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Métricas de Almacenamiento", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Caché Temporal:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Text("${String.format("%.1f", storageMetrics.cacheSizeMb)} MB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Multimedia (Imágenes / Audio):", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Text("${String.format("%.1f", storageMetrics.mediaSizeMb)} MB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Base de Datos Room Cifrada:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        Text("${String.format("%.1f", storageMetrics.databaseSizeMb)} MB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val freed = viewModel.cleanCache()
                                freedNotice = "${String.format("%.1f", freed)} MB de caché liberados exitosamente."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Limpiar Caché", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                val freed = viewModel.cleanMedia()
                                freedNotice = "${String.format("%.1f", freed)} MB de archivos multimedia antiguos depurados."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Depurar Medios", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                        }
                    }

                    if (freedNotice != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(freedNotice!!, color = KdfSmsGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    BimetallicCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BimetallicIcon(
                imageVector = icon,
                contentDescription = null,
                size = 38.dp,
                iconSize = 20.dp,
                iconTint = iconColor
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = KdfGraphiteText, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, color = KdfLeadGrey, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = KdfGoldShadow, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledMessagesScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.scheduledMessages.collectAsState()
    BackHandler { viewModel.navigateTo(Screen.SettingsMenu) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Mensajes Programados", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.SettingsMenu) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            items(messages) { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = msg.content, fontWeight = FontWeight.Bold)
                        Text(text = "Para: ${msg.conversationId}", fontSize = 12.sp)
                        Text(
                            text = "Programado para: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(msg.scheduledTimestamp))}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
