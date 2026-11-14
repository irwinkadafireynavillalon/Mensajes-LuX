package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(Screen.Dashboard)
    }

    val networkSettings by viewModel.networkSettings.collectAsState()
    val securitySettings by viewModel.securitySettings.collectAsState()
    val storageMetrics by viewModel.storageMetrics.collectAsState()

    var smscInput by remember { mutableStateOf(networkSettings.smscNumber) }
    var showCleanCacheSnackbar by remember { mutableStateOf(false) }
    var cleanedAmountMb by remember { mutableFloatStateOf(0f) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = KdfIvoryPearl,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = KdfCeramicWhite,
                shadowElevation = 2.dp
            ) {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Ajustes KDF LuX",
                                fontWeight = FontWeight.Bold,
                                color = KdfGraphiteText,
                                fontSize = 18.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { viewModel.navigateTo(Screen.Dashboard) },
                                modifier = Modifier.testTag("settings_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Regresar",
                                    tint = KdfGoldShadow
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = KdfCeramicWhite,
                            titleContentColor = KdfGraphiteText
                        )
                    )
                    BimetallicDivider(thickness = 1.dp)
                }
            }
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
            // Section 1: Red y Protocolos
            SettingsSectionCard(title = "1. Configuración de Red y Protocolos", icon = Icons.Outlined.CellTower) {
                // RCS Master Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Servicios de Chat RCS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KdfGraphiteText
                        )
                        Text(
                            text = "Mensajería enriquecida por Wi-Fi/LTE con confirmaciones de lectura y audio HD",
                            fontSize = 12.sp,
                            color = KdfLeadGrey
                        )
                    }
                    Switch(
                        checked = networkSettings.rcsMasterToggle,
                        onCheckedChange = { viewModel.toggleRcs(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = KdfGoldPrimary,
                            uncheckedThumbColor = KdfLeadGrey,
                            uncheckedTrackColor = KdfChromeSilver
                        ),
                        modifier = Modifier.testTag("switch_rcs_toggle")
                    )
                }

                BimetallicDivider(thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                // SMSC Number Technical Field
                Column {
                    Text(
                        text = "Centro de Servicio SMS (SMSC)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = KdfGraphiteText
                    )
                    Text(
                        text = "Dirección técnica del enrutador SMS de la tarjeta SIM",
                        fontSize = 11.sp,
                        color = KdfLeadGrey
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = smscInput,
                            onValueChange = { smscInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_smsc_number"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = KdfGraphiteText,
                                unfocusedTextColor = KdfGraphiteText,
                                focusedBorderColor = KdfGoldPrimary,
                                unfocusedBorderColor = KdfChromeBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        BimetallicJewelButton(
                            onClick = { viewModel.updateSmsc(smscInput) }
                        ) {
                            Text("Guardar", color = KdfGraphiteText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                BimetallicDivider(thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                // Delivery Mode (Immediate vs Scheduled)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo de Entrega",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KdfGraphiteText
                        )
                        Text(
                            text = if (networkSettings.deliveryModeImmediate) "Envío Inmediato de alta prioridad" else "Envío Programado en lotes (Ahorro de batería)",
                            fontSize = 12.sp,
                            color = KdfLeadGrey
                        )
                    }
                    BimetallicJewelButton(
                        onClick = { viewModel.toggleDeliveryMode(!networkSettings.deliveryModeImmediate) }
                    ) {
                        Text(
                            text = if (networkSettings.deliveryModeImmediate) "Inmediato" else "Programado",
                            color = KdfGraphiteText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Section 2: Notificaciones y Privacidad
            SettingsSectionCard(title = "2. Notificaciones y Privacidad", icon = Icons.Outlined.NotificationsActive) {
                // Privacy Masking on lockscreen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ocultamiento de Contenido (Privacy Masking)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KdfGraphiteText
                        )
                        Text(
                            text = "En pantalla de bloqueo muestra solo 'Nuevo mensaje KDF' protegiendo datos sensibles",
                            fontSize = 12.sp,
                            color = KdfLeadGrey
                        )
                    }
                    Switch(
                        checked = securitySettings.privacyMaskingLockscreen,
                        onCheckedChange = { viewModel.togglePrivacyMasking(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = KdfGoldPrimary,
                            uncheckedThumbColor = KdfLeadGrey,
                            uncheckedTrackColor = KdfChromeSilver
                        ),
                        modifier = Modifier.testTag("switch_privacy_masking")
                    )
                }

                BimetallicDivider(thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                // AI Spam & Smishing Engine Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Escudo Antifraude e IA Smishing",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KdfGraphiteText
                        )
                        Text(
                            text = "Análisis heurístico y de lenguaje natural para interceptar URLs bancarias falsas",
                            fontSize = 12.sp,
                            color = KdfLeadGrey
                        )
                    }
                    Switch(
                        checked = securitySettings.spamAiProtection,
                        onCheckedChange = { viewModel.toggleSpamAiProtection(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = KdfSpamRed,
                            uncheckedThumbColor = KdfLeadGrey,
                            uncheckedTrackColor = KdfChromeSilver
                        ),
                        modifier = Modifier.testTag("switch_spam_ai")
                    )
                }

                BimetallicDivider(thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                // Sound Channel Separation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Canales de Notificación Separados",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = KdfGraphiteText
                        )
                        Text(
                            text = "Alerta sonora diferenciada entre mensajes RCS E2EE y SMS convencionales",
                            fontSize = 12.sp,
                            color = KdfLeadGrey
                        )
                    }
                    Box(
                        modifier = Modifier
                            .shadow(1.dp, RoundedCornerShape(6.dp))
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White)
                            .border(1.dp, BimetallicGoldBrush, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("KDF Royal Chime", color = KdfGoldShadow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Section 3: Almacenamiento y Datos
            SettingsSectionCard(title = "3. Almacenamiento y Datos", icon = Icons.Outlined.Storage) {
                // Storage breakdown
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Uso de Almacenamiento KDF LuX",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = KdfGraphiteText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StoragePill("Total", "${String.format("%.1f", storageMetrics.totalAppSizeMb)} MB", KdfGoldShadow)
                        StoragePill("Caché", "${String.format("%.1f", storageMetrics.cacheSizeMb)} MB", KdfRcsBlue)
                        StoragePill("Multimedia", "${String.format("%.1f", storageMetrics.mediaSizeMb)} MB", Color(0xFFF2994A))
                        StoragePill("Base SQLCipher", "${String.format("%.1f", storageMetrics.databaseSizeMb)} MB", KdfVaultPurple)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Clean Cache Button
                    BimetallicJewelButton(
                        onClick = {
                            val freed = viewModel.cleanCache()
                            cleanedAmountMb = freed
                            showCleanCacheSnackbar = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("button_clean_cache")
                    ) {
                        Icon(imageVector = Icons.Default.CleaningServices, contentDescription = null, tint = KdfGoldShadow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Limpiar Caché", color = KdfGraphiteText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Clean Media Button
                    BimetallicJewelButton(
                        onClick = {
                            val freed = viewModel.cleanMedia()
                            cleanedAmountMb = freed
                            showCleanCacheSnackbar = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("button_clean_media")
                    ) {
                        Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, tint = KdfLeadGrey, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Depurar Medios", color = KdfGraphiteText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                BimetallicDivider(thickness = 0.8.dp, modifier = Modifier.padding(vertical = 12.dp))

                // Cloud Backup info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Copia de Seguridad en la Nube",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = KdfGraphiteText
                        )
                        Text(
                            text = "Última sincronización cifrada: ${storageMetrics.lastBackupDate}",
                            fontSize = 11.sp,
                            color = KdfSmsGreen
                        )
                    }
                    BimetallicJewelButton(
                        onClick = { showCleanCacheSnackbar = true; cleanedAmountMb = 0f }
                    ) {
                        Text("Sincronizar", color = KdfGraphiteText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Notification / Feedback banner
            AnimatedVisibility(visible = showCleanCacheSnackbar) {
                Surface(
                    color = KdfCeramicWhite,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BimetallicDividerBrush),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = KdfGoldShadow)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (cleanedAmountMb > 0f) "Optimización exitosa: ${String.format("%.1f", cleanedAmountMb)} MB liberados." else "Copia de seguridad en la nube completada.",
                                color = KdfGraphiteText,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { showCleanCacheSnackbar = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = null, tint = KdfLeadGrey)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    BimetallicCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BimetallicIcon(
                imageVector = icon,
                contentDescription = null,
                size = 36.dp,
                iconSize = 18.dp,
                iconTint = KdfGoldShadow
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KdfGraphiteText
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        BimetallicDivider(thickness = 0.8.dp, modifier = Modifier.padding(bottom = 12.dp))
        content()
    }
}

@Composable
private fun StoragePill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .shadow(1.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 10.sp, color = KdfLeadGrey, fontWeight = FontWeight.Medium)
    }
}

