package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MessageProtocol
import com.example.nlp.LocalSmartReplyEngine
import com.example.ui.theme.*

@Composable
fun ChatInputBar(
    protocol: MessageProtocol,
    isRecording: Boolean,
    recordingSeconds: Int,
    onSendMessage: (String) -> Unit,
    onOpenMediaPicker: () -> Unit,
    onScheduleMessage: () -> Unit = {},
    smartReplies: List<String> = emptyList(),
    onSelectSmartReply: (String) -> Unit = {},
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onSendRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    var textInput by remember { mutableStateOf("") }
    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current

    // Live offline autocorrect suggestion on last word typed
    val autoCorrectCandidate = remember(textInput) {
        val lastWord = textInput.trimEnd().substringAfterLast(" ")
        if (lastWord.length >= 3) {
            val suggestion = LocalSmartReplyEngine.getInstance().getAutoCorrectSuggestion(lastWord)
            if (!suggestion.equals(lastWord, ignoreCase = true)) suggestion else null
        } else null
    }

    val barBgBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF161026),
                Color(0xFF0E0A18),
                Color(0xFF08060E)
            )
        )
    } else {
        Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F2FC)))
    }

    Surface(
        color = Color.Transparent,
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .background(barBgBrush)
            .testTag("chat_input_bar")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            BimetallicDivider(thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                // Live Offline Autocorrect Pill if a typo is detected
                if (autoCorrectCandidate != null && !isRecording) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                val prefix = textInput.trimEnd().substringBeforeLast(" ", missingDelimiterValue = "")
                                textInput = if (prefix.isEmpty()) "$autoCorrectCandidate " else "$prefix $autoCorrectCandidate "
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF281845),
                            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGoldAccent)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Spellcheck,
                                    contentDescription = null,
                                    tint = KdfGoldHighlight,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Autocorrección KDF: \"$autoCorrectCandidate\" (Toca para aplicar)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Local Smart Reply Suggestions (100% Offline AIDE / Termux Engine)
                if (smartReplies.isNotEmpty() && !isRecording) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(smartReplies) { reply ->
                            Surface(
                                onClick = { onSelectSmartReply(reply) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isDark) Color(0xFF1F1536) else Color.White,
                                shadowElevation = 2.dp,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BimetallicDualRingBrush),
                                modifier = Modifier.height(29.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Reply,
                                        contentDescription = null,
                                        tint = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = reply,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) Color.White else KdfGraphiteText
                                    )
                                }
                            }
                        }
                    }
                }

                // Protocol security indicator strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val pillColor = if (protocol == MessageProtocol.RCS) KdfImperialAmethyst else KdfGoldAccent
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(pillColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (protocol == MessageProtocol.RCS) "RCS Cifrado E2EE Signal" else "SMS Estándar Móvil",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) KdfLiquidSilverBright else KdfLeadGrey
                        )
                    }

                    Text(
                        text = if (theme.isSilverDominant) "KDF LuX • PLATA CON ORO" else "KDF LuX • ORO CON PLATA",
                        fontSize = 10.sp,
                        color = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (isRecording) {
                    // Voice Recording Live Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xFF2B1120))
                            .border(1.2.dp, KdfSpamRed, RoundedCornerShape(22.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(KdfSpamRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grabando… 0:${if (recordingSeconds < 10) "0$recordingSeconds" else "$recordingSeconds"}",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onCancelRecording,
                                modifier = Modifier.testTag("cancel_recording_button"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text("Cancelar", color = KdfLiquidSilverBright, fontSize = 11.sp)
                            }

                            IconButton(
                                onClick = onSendRecording,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("send_recording_button")
                            ) {
                                BimetallicIcon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Enviar nota de voz",
                                    size = 34.dp,
                                    iconSize = 16.dp,
                                    iconTint = KdfGoldHighlight
                                )
                            }
                        }
                    }
                } else {
                    // Standard Input Row with compact, sleek Bimetallic buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Multimedia '+' button (sleek 36dp with 3D bimetallic ring)
                        IconButton(
                            onClick = onOpenMediaPicker,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("media_selector_button")
                        ) {
                            BimetallicIcon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Selector multimedia",
                                size = 36.dp,
                                iconSize = 18.dp,
                                iconTint = KdfGoldHighlight
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Schedule Message button
                        IconButton(
                            onClick = onScheduleMessage,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("schedule_message_button")
                        ) {
                            BimetallicIcon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Programar envío",
                                size = 36.dp,
                                iconSize = 17.dp,
                                iconTint = KdfLiquidSilverBright
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Obsidian-Purple Input Text Field with Gold/Silver border & White text
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = {
                                Text(
                                    text = if (protocol == MessageProtocol.RCS) "Mensaje RCS cifrado…" else "Mensaje SMS…",
                                    color = if (isDark) KdfLiquidSilverMid else KdfMutedText,
                                    fontSize = 13.sp
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = if (isDark) Color(0xFF191229) else Color(0xFFFBFBFC),
                                unfocusedContainerColor = if (isDark) Color(0xFF140E22) else Color(0xFFFBFBFC),
                                focusedTextColor = if (isDark) Color.White else KdfGraphiteText,
                                unfocusedTextColor = if (isDark) Color.White else KdfGraphiteText,
                                focusedBorderColor = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldPrimary,
                                unfocusedBorderColor = KdfRoyalPurple
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_text_input"),
                            maxLines = 4
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        // Send or Mic Button (sleek 36dp)
                        if (textInput.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    onSendMessage(textInput)
                                    textInput = ""
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("chat_send_button")
                            ) {
                                BimetallicIcon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Enviar mensaje",
                                    size = 36.dp,
                                    iconSize = 18.dp,
                                    iconTint = Color.White,
                                    glowEffect = true
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onStartRecording,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("chat_mic_button")
                            ) {
                                BimetallicIcon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Grabar nota de voz",
                                    size = 36.dp,
                                    iconSize = 18.dp,
                                    iconTint = KdfGoldHighlight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

