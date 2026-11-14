package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen

data class PermissionMatrixItem(
    val permissionString: String,
    val technicalName: String,
    val appFunction: String,
    val privacyImpact: String,
    val impactColor: Color,
    val isInstallTime: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(Screen.SettingsMenu)
    }

    val context = LocalContext.current
    var refreshTrigger by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshTrigger++
    }

    val permissionList = remember {
        listOf(
            PermissionMatrixItem(
                permissionString = Manifest.permission.SEND_SMS,
                technicalName = "android.permission.SEND_SMS",
                appFunction = "Enviar mensajes de texto tradicionales a través del operador móvil.",
                privacyImpact = "Crítico: Permite facturación SMS",
                impactColor = KdfSpamRed
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.RECEIVE_SMS,
                technicalName = "android.permission.RECEIVE_SMS",
                appFunction = "Escuchar y procesar la llegada inmediata de nuevos SMS.",
                privacyImpact = "Crítico: Necesario para la recepción",
                impactColor = KdfSpamRed
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.RECEIVE_MMS,
                technicalName = "android.permission.RECEIVE_MMS",
                appFunction = "Recibir archivos multimedia, audios y fotos vía MMS.",
                privacyImpact = "Crítico: Recepción de multimedia",
                impactColor = Color(0xFFF2994A)
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.READ_SMS,
                technicalName = "android.permission.READ_SMS",
                appFunction = "Leer la base de datos de mensajes actuales e importar historial.",
                privacyImpact = "Crítico: Para mostrar historial",
                impactColor = KdfSpamRed
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.READ_CONTACTS,
                technicalName = "android.permission.READ_CONTACTS",
                appFunction = "Acceder a la agenda del dispositivo para asociar números con nombres y fotos.",
                privacyImpact = "Medio: Identificación de remitentes",
                impactColor = Color(0xFFF2994A)
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.RECORD_AUDIO,
                technicalName = "android.permission.RECORD_AUDIO",
                appFunction = "Capturar notas de voz y procesar transcripción IA.",
                privacyImpact = "Alto: Acceso al micrófono",
                impactColor = Color(0xFFEB5757)
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.INTERNET,
                technicalName = "android.permission.INTERNET",
                appFunction = "Conexión a servidores RCS, cifrado Signal E2EE y sincronización en la nube.",
                privacyImpact = "Bajo: Requisito de conectividad",
                impactColor = KdfSmsGreen,
                isInstallTime = true
            ),
            PermissionMatrixItem(
                permissionString = Manifest.permission.ACCESS_NETWORK_STATE,
                technicalName = "android.permission.ACCESS_NETWORK_STATE",
                appFunction = "Detectar si hay Wi-Fi o Datos Móviles para optimizar el envío de multimedia.",
                privacyImpact = "Bajo: Optimización de red",
                impactColor = KdfSmsGreen,
                isInstallTime = true
            ),
            PermissionMatrixItem(
                permissionString = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.POST_NOTIFICATIONS else "",
                technicalName = "android.permission.POST_NOTIFICATIONS",
                appFunction = "Emitir notificaciones de mensajes entrantes y alertas antifraude en la barra de estado.",
                privacyImpact = "Medio: Notificaciones y alertas en tiempo real",
                impactColor = KdfRcsBlue
            ),
            PermissionMatrixItem(
                permissionString = "",
                technicalName = "android.storage.PHOTO_PICKER",
                appFunction = "Acceso seguro a fotos y archivos adjuntos mediante Android Photo Picker (cero permisos invasivos requeridos).",
                privacyImpact = "Bajo: Aislamiento sandbox por archivo",
                impactColor = KdfSmsGreen,
                isInstallTime = true
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = KdfObsidianPurpleSurface,
                shadowElevation = 4.dp
            ) {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Matriz de Permisos (SRS §4)",
                                fontWeight = FontWeight.ExtraBold,
                                color = KdfPearlWhiteTouch,
                                fontSize = 18.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { viewModel.navigateTo(Screen.SettingsMenu) },
                                modifier = Modifier.testTag("permissions_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Regresar",
                                    tint = KdfGoldHighlight
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = KdfObsidianPurpleSurface,
                            titleContentColor = KdfPearlWhiteTouch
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Info Card
            BimetallicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        size = 36.dp,
                        iconSize = 18.dp,
                        iconTint = KdfGoldHighlight
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Auditoría de Privacidad y Acceso",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KdfPearlWhiteTouch
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                BimetallicDivider(thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "MENSAJES KDF LuX implementa el principio de mínimo privilegio. Los permisos críticos están aislados en el entorno de ejecución bajo estándares de seguridad bancaria.",
                    fontSize = 12.sp,
                    color = KdfLiquidSilverMid
                )
                Spacer(modifier = Modifier.height(12.dp))
                BimetallicJewelButton(
                    onClick = {
                        val runtimePermissions = permissionList
                            .filter { !it.isInstallTime && it.permissionString.isNotEmpty() }
                            .map { it.permissionString }
                            .toTypedArray()
                        permissionLauncher.launch(runtimePermissions)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("button_request_all_permissions")
                ) {
                    Icon(imageVector = Icons.Default.Checklist, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Solicitar y Verificar Permisos", color = KdfPearlWhiteTouch, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Text(
                text = "Detalle de Permisos del Sistema",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KdfGoldHighlight,
                modifier = Modifier.padding(top = 4.dp)
            )

            // Permissions list
            permissionList.forEach { item ->
                val isGranted = if (item.isInstallTime) true
                else if (item.permissionString.isEmpty()) true
                else ContextCompat.checkSelfPermission(context, item.permissionString) == PackageManager.PERMISSION_GRANTED

                BimetallicCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("perm_${item.technicalName}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.technicalName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KdfPearlWhiteTouch
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isGranted) KdfSmsGreen.copy(alpha = 0.2f) else KdfObsidianPurpleBg)
                                .border(0.8.dp, if (isGranted) KdfSmsGreen else KdfLiquidSilverMid, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isGranted) "Concedido" else "No otorgado",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isGranted) KdfSmsGreen else KdfLiquidSilverBright
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.appFunction,
                        fontSize = 12.sp,
                        color = KdfLiquidSilverMid
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(item.impactColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.privacyImpact,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = item.impactColor
                            )
                        }

                        if (!isGranted && !item.isInstallTime && item.permissionString.isNotEmpty()) {
                            BimetallicJewelButton(
                                onClick = {
                                    permissionLauncher.launch(arrayOf(item.permissionString))
                                }
                            ) {
                                Text("Conceder", color = KdfPearlWhiteTouch, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
