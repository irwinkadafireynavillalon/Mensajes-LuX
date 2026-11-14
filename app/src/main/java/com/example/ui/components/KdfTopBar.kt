package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun KdfTopBar(
    title: String = "MENSAJES KDF LuX",
    subtitle: String = "SMS • MMS • RCS Cifrado",
    isSearchActive: Boolean = false,
    onToggleSearch: () -> Unit,
    onSettingsClick: () -> Unit,
    onNavigateSubSetting: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current
    val outerBrush = rememberOuterRingBrush()
    val innerBrush = rememberInnerRingBrush()

    val topBarBgBrush = if (isDark) {
        Brush.horizontalGradient(
            listOf(
                Color(0xFF0B0813),
                Color(0xFF19102C),
                Color(0xFF110B1E),
                Color(0xFF0A0812)
            )
        )
    } else {
        Brush.horizontalGradient(listOf(Color.White, Color(0xFFF6F2FC), Color.White))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kdf_top_bar"),
        color = Color.Transparent,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(topBarBgBrush)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Crest Logo with Prominent Messaging Badge & Bimetallic Double Ring (Gold+Silver / Silver+Gold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.size(46.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // KDF Crest with Double Bevelled Ring (Oro & Plata / Plata & Oro)
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(outerBrush)
                                .padding(1.8.dp)
                                .background(innerBrush, CircleShape)
                                .padding(1.2.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF120B20)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.kdf_lux_logo),
                                contentDescription = "Logo KDF LuX Alpha & Omega",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(37.dp)
                                    .clip(CircleShape)
                            )
                        }

                        // Messaging Badge with pearl white + gold-silver rim
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 2.dp, y = 2.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(outerBrush)
                                .padding(1.2.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubble,
                                contentDescription = "Icono de Mensajes",
                                tint = KdfRoyalPurple,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp
                                ),
                                color = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Crisp white + purple-gold luxury badge ("un poco de blanco")
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(KdfRoyalPurple, KdfGoldPrimary)
                                        )
                                    )
                                    .border(0.8.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = if (theme.isSilverDominant) "PLATA•ORO" else "ORO•PLATA",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) KdfLiquidSilverBright else KdfLeadGrey,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Compact, sleek action buttons (Theme Studio + Search + Settings) with 3D bimetallic bezel
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Quick Theme Palette Button
                    IconButton(
                        onClick = { onNavigateSubSetting("appearance") },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("topbar_theme_button")
                    ) {
                        BimetallicIcon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = "Estudio de Temas Launch KDF",
                            size = 36.dp,
                            iconSize = 18.dp,
                            iconTint = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                            glowEffect = true
                        )
                    }

                    // Search Magnifying Glass Button
                    IconButton(
                        onClick = onToggleSearch,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("topbar_search_button")
                    ) {
                        BimetallicIcon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar mensaje o contacto",
                            size = 36.dp,
                            iconSize = 18.dp,
                            iconTint = if (isSearchActive) Color.White else KdfGoldHighlight,
                            glowEffect = isSearchActive
                        )
                    }

                    // Settings Menu Button with Dropdown
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("topbar_settings_button")
                        ) {
                            BimetallicIcon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Menú de Ajustes",
                                size = 36.dp,
                                iconSize = 18.dp,
                                iconTint = KdfLiquidSilverBright,
                                glowEffect = showMenu
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier
                                .background(Color(0xFF150E26))
                                .border(1.4.dp, BimetallicDualRingBrush, RoundedCornerShape(12.dp))
                        ) {
                            DropdownMenuItem(
                                text = { Text("Panel General de Ajustes", color = KdfGoldHighlight, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.Tune, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onSettingsClick()
                                }
                            )
                            BimetallicDivider(thickness = 0.8.dp)
                            DropdownMenuItem(
                                text = { Text("Temas Launch KDF (Oro/Plata/Morado)", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.Palette, contentDescription = null, tint = KdfImperialAmethyst, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("appearance")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bóveda Segura KDF", color = KdfLiquidSilverBright, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = KdfImperialAmethyst, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("vault")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Seguridad y Cifrado E2EE", color = KdfLiquidSilverBright, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.Security, contentDescription = null, tint = KdfGoldPrimary, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("security")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sonidos de Alerta y Notificaciones", color = KdfLiquidSilverBright, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("notifications")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Red y Protocolos (RCS)", color = KdfLiquidSilverBright, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.CellTower, contentDescription = null, tint = KdfLiquidSilverBright, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("network")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Almacenamiento y Caché", color = KdfLiquidSilverBright, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Outlined.Storage, contentDescription = null, tint = KdfGoldAccent, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("storage")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Matriz de Permisos (Sistema)", color = KdfLiquidSilverBright, fontSize = 13.sp) },
                                leadingIcon = { Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = KdfSmsGreen, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMenu = false
                                    onNavigateSubSetting("permissions")
                                }
                            )
                        }
                    }
                }
            }
            BimetallicDivider(thickness = 1.2.dp)
        }
    }
}

