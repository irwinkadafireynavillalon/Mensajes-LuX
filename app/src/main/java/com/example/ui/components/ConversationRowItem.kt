package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Conversation
import com.example.model.MessageProtocol
import com.example.ui.theme.*

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ConversationRowItem(
    conversation: Conversation,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onToggleMute: () -> Unit,
    onDelete: () -> Unit,
    onRestoreFromSpam: () -> Unit = {},
    onMarkAsSpam: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showQuickMenu by remember { mutableStateOf(false) }

    val initials = remember(conversation.contactName) {
        val parts = conversation.contactName.trim().split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
            parts.size == 1 && parts[0].isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "K"
        }
    }

    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current
    val outerBrush = rememberOuterRingBrush()
    val innerBrush = rememberInnerRingBrush()

    val cardBorderBrush = when {
        isSelected -> Brush.linearGradient(listOf(Color.White, KdfGoldAccent, KdfLiquidSilverBright))
        conversation.isPinned -> BimetallicDualRingBrush
        theme.isSilverDominant -> Brush.linearGradient(listOf(KdfLiquidSilverBright, KdfGoldPrimary, KdfImperialAmethyst))
        else -> Brush.linearGradient(listOf(KdfGoldPrimary, KdfLiquidSilverBright, KdfRoyalPurple))
    }

    val backgroundColor = if (isDark) {
        when {
            isSelected -> Color(0xFF2B1C47)
            conversation.isPinned -> Color(0xFF1F1536)
            else -> theme.cardSurfaceColor
        }
    } else {
        when {
            isSelected -> Color(0xFFFFF9E6)
            conversation.isPinned -> Color(0xFFF6F2FC)
            else -> KdfCeramicWhite
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 5.dp)
            .shadow(
                elevation = if (conversation.isPinned) 5.dp else 3.dp,
                shape = RoundedCornerShape(15.dp),
                ambientColor = KdfRoyalPurple.copy(alpha = 0.45f),
                spotColor = theme.primaryColor.copy(alpha = 0.45f)
            )
            .border(
                width = if (isSelected) 1.8.dp else if (conversation.isPinned) 1.4.dp else 1.dp,
                brush = cardBorderBrush,
                shape = RoundedCornerShape(15.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("conversation_item_${conversation.id}"),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Multi-select Checkbox or Avatar
                if (isMultiSelectMode) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onClick() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = KdfGoldPrimary,
                            uncheckedColor = KdfLiquidSilverBright,
                            checkmarkColor = Color.Black
                        ),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("checkbox_${conversation.id}")
                    )
                }

                // Avatar container with Double Metallic Ring (Gold & Silver / Silver & Gold) & protocol indicator badge
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(4.dp, CircleShape, ambientColor = KdfRoyalPurple, spotColor = KdfGoldPrimary)
                        .background(outerBrush, CircleShape)
                        .padding(1.6.dp)
                        .background(innerBrush, CircleShape)
                        .padding(1.2.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(conversation.avatarColorHex),
                                    KdfRoyalPurple,
                                    Color(0xFF0E091A)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    // Protocol mini pill with crisp white & metallic border
                    val protocolColor = when (conversation.protocol) {
                        MessageProtocol.RCS -> KdfImperialAmethyst
                        MessageProtocol.SMS -> KdfGoldPrimary
                        MessageProtocol.MMS -> KdfLiquidSilverBright
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(1.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(protocolColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Content Column (Name, Timestamp, Snippet)
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = conversation.contactName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = if (conversation.unreadCount > 0) FontWeight.ExtraBold else FontWeight.Bold
                                ),
                                color = if (conversation.isPinned) {
                                    if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight
                                } else if (isDark) {
                                    Color.White
                                } else {
                                    KdfGraphiteText
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )


                            if (conversation.isPinned) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = "Fijado",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            if (conversation.isMuted) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.VolumeOff,
                                    contentDescription = "Silenciado",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            if (conversation.isVaultLocked) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Bóveda",
                                    tint = KdfVaultPurple,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            if (conversation.isSpam) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(KdfSpamRed.copy(alpha = 0.2f))
                                        .border(0.5.dp, KdfSpamRed, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("SPAM", color = KdfSpamRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (conversation.isArchived) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Outlined.Archive,
                                    contentDescription = "Archivado",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Timestamp
                        Text(
                            text = conversation.lastMessageTimestamp,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = if (conversation.unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = conversation.lastMessageSnippet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Unread count badge
                        if (conversation.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = conversation.unreadCount.toString(),
                                    color = Color.Black,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Quick Action Chevron Menu Trigger
                IconButton(
                    onClick = { showQuickMenu = !showQuickMenu },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("quick_action_toggle_${conversation.id}")
                ) {
                    Icon(
                        imageVector = if (showQuickMenu) Icons.Default.ExpandLess else Icons.Default.MoreVert,
                        contentDescription = "Acciones rápidas",
                        tint = KdfSilverText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Quick Actions Strip (Swipe/Expand representation)
            AnimatedVisibility(visible = showQuickMenu) {
                Surface(
                    color = KdfSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Pin Action (Swipe Right Equivalent)
                        TextButton(
                            onClick = {
                                onTogglePin()
                                showQuickMenu = false
                            },
                            modifier = Modifier.testTag("action_pin_${conversation.id}")
                        ) {
                            Icon(
                                imageVector = if (conversation.isPinned) Icons.Outlined.PushPin else Icons.Filled.PushPin,
                                contentDescription = "Fijar/Desfijar",
                                tint = KdfGoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (conversation.isPinned) "Desfijar" else "Fijar",
                                color = KdfGoldPrimary,
                                fontSize = 12.sp
                            )
                        }

                        // Mute Action
                        TextButton(
                            onClick = {
                                onToggleMute()
                                showQuickMenu = false
                            },
                            modifier = Modifier.testTag("action_mute_${conversation.id}")
                        ) {
                            Icon(
                                imageVector = if (conversation.isMuted) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                                contentDescription = "Silenciar",
                                tint = KdfSilverText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (conversation.isMuted) "Activar" else "Silenciar",
                                color = KdfSilverText,
                                fontSize = 12.sp
                            )
                        }

                        // Archive / Unarchive Action
                        TextButton(
                            onClick = {
                                onToggleArchive()
                                showQuickMenu = false
                            },
                            modifier = Modifier.testTag("action_archive_${conversation.id}")
                        ) {
                            Icon(
                                imageVector = if (conversation.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                contentDescription = if (conversation.isArchived) "Desarchivar" else "Archivar",
                                tint = KdfRcsBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (conversation.isArchived) "Desarchivar" else "Archivar",
                                color = KdfRcsBlue,
                                fontSize = 12.sp
                            )
                        }

                        if (conversation.isSpam) {
                            TextButton(
                                onClick = {
                                    onRestoreFromSpam()
                                    showQuickMenu = false
                                },
                                modifier = Modifier.testTag("action_restore_spam_${conversation.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "No es Spam",
                                    tint = KdfSmsGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "No es Spam", color = KdfSmsGreen, fontSize = 12.sp)
                            }
                        } else {
                            TextButton(
                                onClick = {
                                    onMarkAsSpam()
                                    showQuickMenu = false
                                },
                                modifier = Modifier.testTag("action_mark_spam_${conversation.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Security,
                                    contentDescription = "Mover a Spam",
                                    tint = KdfSpamRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Mover a Spam", color = KdfSpamRed, fontSize = 12.sp)
                            }
                        }

                        // Delete Action
                        TextButton(
                            onClick = {
                                onDelete()
                                showQuickMenu = false
                            },
                            modifier = Modifier.testTag("action_delete_${conversation.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Eliminar",
                                tint = KdfSpamRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Borrar", color = KdfSpamRed, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
