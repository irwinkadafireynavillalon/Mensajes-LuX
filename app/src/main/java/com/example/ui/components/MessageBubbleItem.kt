package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.MessageDeliveryStatus
import com.example.model.MessageType
import com.example.ui.theme.*

@Composable
fun MessageBubbleItem(
    message: ChatMessage,
    isPlaying: Boolean,
    playbackProgress: Float,
    audioSpeed: Float,
    fontSizeSp: Int = 14,
    isTranslucent: Boolean = true,
    fontColor: Color? = null,
    textAlpha: Float = 1.0f,
    borderWidthDp: Float = 1.0f,
    borderAlpha: Float = 0.5f,
    onTogglePlayAudio: () -> Unit,
    onCycleAudioSpeed: () -> Unit,
    onBlockSpamSender: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showTranscription by remember { mutableStateOf(false) }

    val isOutgoing = message.isOutgoing
    val alignment = if (isOutgoing) Alignment.End else Alignment.Start

    val bubbleShape = if (isOutgoing) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer

    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current

    val bubbleBrush = if (isOutgoing) {
        if (theme.isSilverDominant) {
            Brush.linearGradient(
                listOf(
                    Color(0xFF281945),
                    Color(0xFF1A112E),
                    Color(0xFF120C21)
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    Color(0xFF331D54),
                    Color(0xFF1E1233),
                    Color(0xFF120B20)
                )
            )
        }
    } else {
        if (isDark) {
            Brush.verticalGradient(
                listOf(
                    Color(0xFF171226),
                    Color(0xFF100C1C),
                    Color(0xFF0A0812)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(
                    Color.White,
                    Color(0xFFFAFBFD),
                    Color(0xFFF0F3F7)
                )
            )
        }
    }

    val bubbleBorderBrush = if (isOutgoing) {
        if (theme.isSilverDominant) {
            Brush.linearGradient(listOf(Color.White, KdfLiquidSilverBright, KdfGoldAccent, KdfImperialAmethyst))
        } else {
            Brush.linearGradient(listOf(KdfGoldHighlight, KdfGoldPrimary, KdfLiquidSilverBright, KdfRoyalPurple))
        }
    } else {
        if (theme.isSilverDominant) {
            Brush.linearGradient(listOf(KdfGoldPrimary, KdfLiquidSilverBright, KdfRoyalPurple))
        } else {
            Brush.linearGradient(listOf(KdfLiquidSilverBright, KdfRoyalPurple, KdfGoldPrimary))
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 5.dp),
        horizontalAlignment = alignment
    ) {
        // Spam Alert Banner if flagged
        if (message.isSpam) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B0F1C)),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(KdfSpamRed, KdfGoldPrimary))),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(bottom = 6.dp)
                    .testTag("spam_warning_card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "Alerta de Spam",
                            tint = KdfSpamRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "POSIBLE FRAUDE / SMISHING DETECTADO",
                            color = KdfSpamRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.spamReason ?: "El motor de análisis NLP identificó lenguaje de urgencia financiera y enlaces sospechosos.",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onBlockSpamSender,
                        colors = ButtonDefaults.buttonColors(containerColor = KdfSpamRed),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("button_block_spam")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Bloquear",
                            modifier = Modifier.size(14.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bloquear Remitente", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }

        // Main Bubble Card (Bimetallic Jewel 3D Look: Oro con Plata / Plata con Oro + Negro + Morado + Blanco Perla)
        val defaultTextCol = if (isDark) Color.White else KdfGraphiteText
        val resolvedTextColor = (fontColor ?: defaultTextCol).copy(alpha = textAlpha)
        val effectiveBorderWidth = if (borderWidthDp > 0f) borderWidthDp.dp else 1.3.dp

        Box(
            modifier = Modifier
                .widthIn(min = 90.dp, max = 310.dp)
                .shadow(4.dp, bubbleShape, ambientColor = KdfRoyalPurple, spotColor = theme.primaryColor)
                .clip(bubbleShape)
                .background(bubbleBrush)
                .border(effectiveBorderWidth, bubbleBorderBrush, bubbleShape)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("bubble_${message.id}")
        ) {
            Column {
                if (!isOutgoing && message.senderName.isNotEmpty()) {
                    Text(
                        text = message.senderName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                when (message.type) {
                    MessageType.TEXT -> {
                        Text(
                            text = message.content,
                            color = resolvedTextColor,
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp + 6).sp
                        )
                    }


                    MessageType.AUDIO -> {
                        // Audio message waveform + play controls
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Play / Pause Button
                                IconButton(
                                    onClick = onTogglePlayAudio,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(primaryColor)
                                        .testTag("play_audio_${message.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pausar" else "Reproducir audio",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                // Audio Waveform Bars
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(28.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val bars = if (message.audioWaveform.isNotEmpty()) message.audioWaveform
                                        else listOf(0.3f, 0.6f, 0.8f, 0.4f, 0.9f, 0.7f, 0.5f, 0.8f, 0.4f, 0.6f)

                                        bars.forEachIndexed { index, weight ->
                                            val barFraction = (index + 1).toFloat() / bars.size
                                            val isReached = isPlaying && playbackProgress >= barFraction
                                            val barHeight = (weight * 26).coerceIn(4f, 26f).dp

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(barHeight)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(
                                                        if (isReached) primaryColor
                                                        else if (isOutgoing) Color.White.copy(alpha = 0.5f)
                                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                    )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Duration & Speed Control
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val currentSec = if (isPlaying) {
                                            (playbackProgress * message.audioDurationSec).toInt()
                                        } else message.audioDurationSec

                                        Text(
                                            text = "0:${if (currentSec < 10) "0$currentSec" else "$currentSec"}",
                                            fontSize = 11.sp,
                                            color = if (isOutgoing) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        // Speed button (1x, 1.5x, 2x)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.Black.copy(alpha = 0.25f))
                                                .border(0.5.dp, primaryColor, RoundedCornerShape(6.dp))
                                                .clickable { onCycleAudioSpeed() }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${audioSpeed}x",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            // Smart AI Audio Transcription affordance
                            if (message.audioTranscription != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TextButton(
                                        onClick = { showTranscription = !showTranscription },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "Transcripción IA",
                                            tint = primaryColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (showTranscription) "Ocultar transcripción" else "Ver transcripción IA",
                                            fontSize = 11.sp,
                                            color = primaryColor
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = showTranscription) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black.copy(alpha = 0.35f))
                                            .border(0.5.dp, primaryColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = "\"${message.audioTranscription}\"",
                                            fontSize = 12.sp,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MessageType.IMAGE -> {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(KdfSurfaceCard),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = "Multimedia",
                                    tint = primaryColor,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = message.content,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                        }
                    }

                    MessageType.LOCATION -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Ubicación",
                                tint = KdfSpamRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message.content,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                        }
                    }

                    MessageType.CONTACT, MessageType.FILE -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (message.type == MessageType.CONTACT) Icons.Default.Person else Icons.Default.AttachFile,
                                contentDescription = "Adjunto",
                                tint = primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message.content,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Timestamp & Delivery status indicators
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.timestampFormatted,
                        fontSize = 10.sp,
                        color = if (isOutgoing) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (isOutgoing) {
                        Spacer(modifier = Modifier.width(4.dp))
                        when (message.status) {
                            MessageDeliveryStatus.SENDING -> {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Enviando",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            MessageDeliveryStatus.SENT -> {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Enviado",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            MessageDeliveryStatus.DELIVERED -> {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Entregado",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            MessageDeliveryStatus.READ -> {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Leído",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
