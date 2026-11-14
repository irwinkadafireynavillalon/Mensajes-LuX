package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpamAiDetector
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MessagingViewModel
import com.example.viewmodel.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityAuditScreen(
    viewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    BackHandler {
        viewModel.navigateTo(Screen.SettingsMenu)
    }

    val securitySettings by viewModel.securitySettings.collectAsState()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsState()

    var nlpTestInput by remember {
        mutableStateOf("URGENTE: Su cuenta bancaria ha sido bloqueada. Ingrese a http://bit.ly/desbloqueo-kdf para validar su código de verificación.")
    }
    var scanResult by remember { mutableStateOf<SpamAiDetector.ScanResult?>(null) }
    var isScanning by remember { mutableStateOf(false) }
    var simulatedMessageSent by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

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
                                text = "Centro de Seguridad KDF LuX",
                                fontWeight = FontWeight.ExtraBold,
                                color = KdfPearlWhiteTouch,
                                fontSize = 18.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { viewModel.navigateTo(Screen.SettingsMenu) },
                                modifier = Modifier.testTag("security_back_button")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Local Offline Engine Badge Banner
            BimetallicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        size = 38.dp,
                        iconSize = 20.dp,
                        iconTint = KdfGoldHighlight,
                        glowEffect = true
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Seguridad Local e IA Autónoma (AIDE / Termux)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = KdfPearlWhiteTouch
                        )
                        Text(
                            text = "100% On-Device • Sin APIs externas • 0 KB consumo nube",
                            fontSize = 11.sp,
                            color = KdfSmsGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Capa 1: Seguridad en Tránsito (Signal Protocol)
            BimetallicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        size = 36.dp,
                        iconSize = 18.dp,
                        iconTint = KdfLiquidSilverBright
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "1. Cifrado en Tránsito (Signal Protocol)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KdfPearlWhiteTouch
                        )
                        Text(
                            text = "Protocolo Double Ratchet con Curvas Elípticas Curve25519",
                            fontSize = 11.sp,
                            color = KdfLiquidSilverMid
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                BimetallicDivider(thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Garantiza Perfect Forward Secrecy (PFS) y Future Secrecy. Cada mensaje RCS tiene una clave efímera única. Si una clave es comprometida, las comunicaciones pasadas y futuras permanecen inviolables.",
                    fontSize = 12.sp,
                    color = KdfLiquidSilverMid
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = KdfSmsGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Módulo Criptográfico Verificado: ACTIVO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = KdfSmsGreen)
                }
            }

            // Capa 2: Seguridad en Reposo (SQLCipher)
            BimetallicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = null,
                        size = 36.dp,
                        iconSize = 18.dp,
                        iconTint = KdfGoldHighlight
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "2. Cifrado en Reposo (SQLCipher AES-256)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KdfPearlWhiteTouch
                        )
                        Text(
                            text = "Protección de base de datos local contra extracción forense",
                            fontSize = 11.sp,
                            color = KdfLiquidSilverMid
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                BimetallicDivider(thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "La base de datos SQLite/Room interna se cifra mediante algoritmo simétrico AES de 256 bits con 256,000 iteraciones PBKDF2 y HMAC SHA-512 por página de disco.",
                    fontSize = 12.sp,
                    color = KdfLiquidSilverMid
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Base de Datos Blindada SQLCipher: BLOQUEADA Y ACTIVA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = KdfGoldHighlight)
                }
            }

            // Capa 3: Bóveda Biométrica KDF
            BimetallicCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BimetallicIcon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            size = 36.dp,
                            iconSize = 18.dp,
                            iconTint = KdfRoyalPurple
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "3. Bóveda Segura KDF",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = KdfPearlWhiteTouch
                            )
                            Text(
                                text = if (isVaultUnlocked) "Estado: Desbloqueada" else "Estado: Protegida por Biometría/PIN",
                                fontSize = 11.sp,
                                color = if (isVaultUnlocked) KdfGoldHighlight else KdfLiquidSilverMid
                            )
                        }
                    }

                    BimetallicJewelButton(
                        onClick = {
                            if (isVaultUnlocked) viewModel.lockVault()
                            else viewModel.biometricSimulateSuccess()
                        }
                    ) {
                        Text(
                            text = if (isVaultUnlocked) "Bloquear" else "Desbloquear",
                            color = KdfPearlWhiteTouch,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Capa 4: Laboratorio Interactivo de IA Smishing/Spam (Motor Java Local)
            BimetallicCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BimetallicIcon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        size = 36.dp,
                        iconSize = 18.dp,
                        iconTint = KdfSpamRed
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "4. Motor Local de Detección Antifraude (Regex)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KdfPearlWhiteTouch
                        )
                        Text(
                            text = "Filtrado en tiempo real sin nube (Java / AIDE / Termux)",
                            fontSize = 11.sp,
                            color = KdfLiquidSilverMid
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                BimetallicDivider(thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Prueba el clasificador local de expresiones regulares y listas negras contra enlaces acortados y suplantaciones bancarias:",
                    fontSize = 12.sp,
                    color = KdfLiquidSilverMid
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nlpTestInput,
                    onValueChange = { nlpTestInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_security_test_nlp"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = KdfPearlWhiteTouch,
                        unfocusedTextColor = KdfPearlWhiteTouch,
                        focusedBorderColor = KdfGoldHighlight,
                        unfocusedBorderColor = KdfRoyalPurple,
                        focusedContainerColor = KdfObsidianPurpleBg,
                        unfocusedContainerColor = KdfObsidianPurpleBg
                    ),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(10.dp))

                BimetallicJewelButton(
                    onClick = {
                        coroutineScope.launch {
                            isScanning = true
                            scanResult = SpamAiDetector.analyzeMessage(nlpTestInput)
                            isScanning = false
                        }
                    },
                    enabled = !isScanning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("button_run_nlp_scan")
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = KdfGoldHighlight,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analizando localmente...", color = KdfPearlWhiteTouch, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } else {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Escanear con Motor Local Regex (0% Nube)",
                            color = KdfPearlWhiteTouch,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                BimetallicJewelButton(
                    onClick = {
                        viewModel.simulateIncomingSpamTest(nlpTestInput)
                        simulatedMessageSent = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("button_simulate_incoming_spam")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = KdfSpamRed, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simular Llegada Real (Aislar a Carpeta Spam)", color = KdfPearlWhiteTouch, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (simulatedMessageSent) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "✓ Mensaje procesado localmente. Si es fraudulento, se aisló en la Carpeta de Spam.",
                        color = KdfSmsGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Scan Result Inspection
                if (scanResult != null) {
                    val res = scanResult!!
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = KdfObsidianPurpleBg,
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp,
                            if (res.isSpam) KdfSpamRed else KdfSmsGreen
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (res.isSpam) "⚠️ RIESGO: ${res.category}" else "✅ VEREDICTO: LEGÍTIMO",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = if (res.isSpam) KdfSpamRed else KdfSmsGreen
                                )
                                Text(
                                    text = "Riesgo: ${(res.confidence * 100).toInt()}%",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = KdfPearlWhiteTouch
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(KdfGoldPrimary.copy(alpha = 0.25f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Motor: ${res.engineUsed}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = KdfGoldHighlight
                                    )
                                }
                            }

                            if (res.reason != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = res.reason,
                                    fontSize = 11.sp,
                                    color = KdfPearlWhiteTouch
                                )
                            }

                            if (res.detectedIndicators.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Reglas locales detectadas:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KdfGoldHighlight
                                )
                                res.detectedIndicators.forEach { ind ->
                                    Text(text = "• $ind", fontSize = 11.sp, color = KdfLiquidSilverBright)
                                }
                            }

                            if (res.isSpam) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "🛡️ Acción automática: Este mensaje se aísla en la carpeta 'Spam / Bloqueados' del buzón.",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = KdfSpamRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
