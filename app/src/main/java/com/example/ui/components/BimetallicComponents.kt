package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sistema de Diseño de Lujo Esqueumórfico Bimetálico Launch KDF
 * - Oro con Plata + Negro Obsidiana + Morado Imperial + Toque de Blanco Perla
 * - Plata con Oro + Negro Obsidiana + Morado Imperial + Toque de Blanco Perla
 */

// Brushes bimetálicos estáticos base y dinámicos
val BimetallicGoldBrush = Brush.linearGradient(
    colors = listOf(KdfGoldHighlight, KdfGoldPrimary, KdfGoldShadow, KdfGoldAccent, KdfLiquidSilverBright)
)

val BimetallicChromeBrush = Brush.linearGradient(
    colors = listOf(Color.White, KdfLiquidSilverBright, KdfChromeBorder, KdfGoldLight, Color.White)
)

val BimetallicSilverGoldBrush = Brush.linearGradient(
    colors = listOf(Color.White, KdfLiquidSilverBright, KdfSilverDark, KdfGoldPrimary, KdfGoldHighlight)
)

val BimetallicPurpleGoldSilverBrush = Brush.linearGradient(
    colors = listOf(KdfGoldPrimary, KdfRoyalPurple, KdfLiquidSilverBright, KdfImperialAmethyst, KdfGoldAccent)
)

val BimetallicDualRingBrush = Brush.sweepGradient(
    colors = listOf(
        KdfGoldPrimary,
        KdfLiquidSilverBright,
        KdfRoyalPurple,
        Color.White,
        KdfGoldHighlight,
        KdfChromeBorder,
        KdfImperialAmethyst,
        KdfGoldPrimary
    )
)

val BimetallicDividerBrush = Brush.horizontalGradient(
    colors = listOf(
        KdfGoldPrimary,
        KdfRoyalPurple,
        KdfLiquidSilverBright,
        Color.White,
        KdfLiquidSilverBright,
        KdfRoyalPurple,
        KdfGoldPrimary
    )
)

val CeramicCardBrush = Brush.verticalGradient(
    colors = listOf(Color(0xFF1A132B), Color(0xFF120D1F), Color(0xFF0D0917))
)

@Composable
fun rememberOuterRingBrush(): Brush {
    val theme = LocalMetallicTheme.current
    return remember(theme) {
        if (theme.isSilverDominant) {
            Brush.linearGradient(listOf(Color.White, KdfLiquidSilverBright, KdfSilverDark, KdfGoldPrimary))
        } else {
            Brush.linearGradient(listOf(KdfGoldHighlight, KdfGoldPrimary, KdfGoldShadow, KdfLiquidSilverBright))
        }
    }
}

@Composable
fun rememberInnerRingBrush(): Brush {
    val theme = LocalMetallicTheme.current
    return remember(theme) {
        if (theme.isSilverDominant) {
            Brush.linearGradient(listOf(KdfGoldHighlight, KdfGoldPrimary, KdfRoyalPurple, KdfGoldHighlight))
        } else {
            Brush.linearGradient(listOf(Color.White, KdfLiquidSilverBright, KdfRoyalPurple, Color.White))
        }
    }
}

@Composable
fun rememberCardSurfaceBrush(): Brush {
    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current
    return remember(theme, isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(
                    theme.cardSurfaceColor,
                    Color(0xFF120D1E),
                    Color(0xFF0A0812)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White, Color(0xFFF8F6FC), Color(0xFFF0ECF9))
            )
        }
    }
}

/**
 * Divisor Bimetálico Fino: Oro, Morado Real, Plata Líquida y un toque de Blanco en el centro.
 */
@Composable
fun BimetallicDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.2.dp
) {
    val theme = LocalMetallicTheme.current
    val brush = remember(theme) {
        if (theme.isSilverDominant) {
            Brush.horizontalGradient(
                listOf(
                    KdfLiquidSilverBright,
                    KdfGoldPrimary,
                    KdfImperialAmethyst,
                    Color.White,
                    KdfImperialAmethyst,
                    KdfGoldPrimary,
                    KdfLiquidSilverBright
                )
            )
        } else {
            BimetallicDividerBrush
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .background(brush)
    )
}

/**
 * Icono Esqueumórfico 3D con Estructura de Doble Aro Metálico (Oro con Plata o Plata con Oro),
 * Núcleo Negro-Morado Imperial con destello Blanco Perla.
 */
@Composable
fun BimetallicIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    iconTint: Color = KdfGoldHighlight,
    glowEffect: Boolean = false
) {
    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current
    val outerBrush = rememberOuterRingBrush()
    val innerBrush = rememberInnerRingBrush()

    val coreBrush = if (isDark) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFF2B1C48),
                Color(0xFF160F26),
                Color(0xFF0B0813)
            )
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color.White, Color(0xFFF6F3FC), Color(0xFFE9E2F5))
        )
    }

    val effectiveTint = if (isDark) {
        if (iconTint == KdfGoldShadow || iconTint == KdfGraphiteText) {
            if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight
        } else iconTint
    } else iconTint

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (glowEffect) 6.dp else 3.dp,
                shape = CircleShape,
                ambientColor = theme.purpleAccentColor,
                spotColor = theme.primaryColor
            )
            // Aro exterior (Oro o Plata según el tema)
            .background(outerBrush, CircleShape)
            .padding(1.5.dp)
            // Aro intermedio inverso (Plata o Oro + Morado)
            .background(innerBrush, CircleShape)
            .padding(1.3.dp)
            // Núcleo Negro-Morado con toque blanco especular
            .background(coreBrush, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Destello superior blanco perla ("poco de blanco")
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent,
                            theme.purpleAccentColor.copy(alpha = 0.22f)
                        )
                    )
                )
        )

        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = effectiveTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Botón Tipo Joya de Alta Relojería Suiza:
 * Bisel bimetálico Oro/Plata y Plata/Oro, cuerpo Obsidiana-Morado y toque Blanco Perla.
 */
@Composable
fun BimetallicJewelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = LocalIsDarkMode.current
    val outerBrush = rememberOuterRingBrush()
    val innerBrush = rememberInnerRingBrush()

    val bodyBrush = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF281A43),
                Color(0xFF171029),
                Color(0xFF0E0A1A)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White, Color(0xFFF8F5FD), Color(0xFFEDE7F8))
        )
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        tonalElevation = 3.dp,
        shadowElevation = 4.dp,
        modifier = modifier
            .background(outerBrush, RoundedCornerShape(20.dp))
            .padding(1.2.dp)
            .background(innerBrush, RoundedCornerShape(19.dp))
            .padding(1.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(bodyBrush)
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (isDark) KdfPearlWhiteTouch else KdfGraphiteText
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Floating Action Button (FAB) con Acabado Relojero Bimetálico Launch KDF
 */
@Composable
fun BimetallicFab(
    onClick: () -> Unit,
    imageVector: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val theme = LocalMetallicTheme.current
    val outerBrush = rememberOuterRingBrush()
    val innerBrush = rememberInnerRingBrush()

    Box(
        modifier = modifier
            .size(54.dp)
            .shadow(8.dp, CircleShape, ambientColor = KdfRoyalPurple, spotColor = theme.primaryColor)
            .background(outerBrush, CircleShape)
            .padding(2.dp)
            .background(innerBrush, CircleShape)
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF3B1D6E),
                        Color(0xFF1B1033),
                        Color(0xFF0B0714)
                    )
                )
            )
            .clickable(onClick = onClick)
            .testTag("bimetallic_fab"),
        contentAlignment = Alignment.Center
    ) {
        // Specular pearl white & gold reflection
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.Transparent, KdfGoldPrimary.copy(alpha = 0.25f))
                    )
                )
        )
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
            modifier = Modifier.size(23.dp)
        )
    }
}

/**
 * Tarjeta Bimetálica con Efecto 3D:
 * Bordes Oro con Plata / Plata con Oro, fondo Negro-Morado profundo y toque Blanco Perla.
 */
@Composable
fun BimetallicCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalMetallicTheme.current
    val isDark = LocalIsDarkMode.current
    val shape = RoundedCornerShape(16.dp)
    val surfaceBrush = rememberCardSurfaceBrush()

    val borderBrush = remember(theme) {
        if (theme.isSilverDominant) {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.9f),
                    KdfLiquidSilverBright,
                    KdfGoldPrimary,
                    KdfImperialAmethyst,
                    KdfLiquidSilverBright
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    KdfGoldHighlight,
                    KdfLiquidSilverBright,
                    KdfRoyalPurple,
                    Color.White.copy(alpha = 0.85f),
                    KdfGoldPrimary
                )
            )
        }
    }

    val baseModifier = modifier
        .fillMaxWidth()
        .shadow(
            elevation = 4.dp,
            shape = shape,
            ambientColor = theme.purpleAccentColor.copy(alpha = 0.4f),
            spotColor = theme.primaryColor.copy(alpha = 0.4f)
        )
        .background(brush = borderBrush, shape = shape)
        .padding(1.3.dp)
        .clip(shape)
        .background(surfaceBrush)

    val interactiveModifier = if (onClick != null) {
        baseModifier.clickable(onClick = onClick)
    } else baseModifier

    Column(
        modifier = interactiveModifier.padding(14.dp),
        content = content
    )
}

/**
 * Barra Rápida de Temas Launch KDF (Oro con Plata + Negro + Morado / Plata con Oro)
 */
@Composable
fun LaunchKdfThemeSelectorBar(
    currentTheme: MetallicTheme,
    isPremiumUnlocked: Boolean = true,
    onSelectTheme: (MetallicTheme) -> Unit,
    onOpenThemeStudio: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = KdfGoldHighlight,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TEMAS LAUNCH KDF • ORO / PLATA / MORADO",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = KdfGoldHighlight,
                    letterSpacing = 0.7.sp
                )
            }
            Text(
                text = "ESTUDIO DE TEMAS ›",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KdfLiquidSilverBright,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onOpenThemeStudio() }
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetallicTheme.entries.forEach { theme ->
                val isSelected = currentTheme == theme
                val chipBorder = if (isSelected) {
                    Brush.linearGradient(listOf(Color.White, KdfGoldAccent, KdfLiquidSilverBright))
                } else {
                    Brush.linearGradient(listOf(KdfGoldPrimary.copy(alpha = 0.5f), KdfRoyalPurple.copy(alpha = 0.5f)))
                }

                Surface(
                    onClick = { onSelectTheme(theme) },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .shadow(if (isSelected) 4.dp else 1.dp, RoundedCornerShape(14.dp))
                        .background(chipBorder, RoundedCornerShape(14.dp))
                        .padding(if (isSelected) 1.5.dp else 1.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF191129),
                                    Color(0xFF24163D),
                                    Color(0xFF100B1C)
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mini bimetallic jewel orb
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Brush.sweepGradient(theme.previewGradient))
                                .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (theme) {
                                MetallicTheme.LAUNCH_GOLD_SILVER_PURPLE -> "Oro + Plata + Morado"
                                MetallicTheme.LAUNCH_SILVER_GOLD_PURPLE -> "Plata + Oro + Morado"
                                MetallicTheme.LAUNCH_IMPERIAL_AMETHYST -> "Amatista Imperial"
                                MetallicTheme.LAUNCH_OBSIDIAN_SILVER_GOLD -> "Obsidiana Plata-Oro"
                                MetallicTheme.BIMETALLIC_ROYAL_PEARL -> "Real Perla VIP"
                                else -> theme.title
                            },
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isSelected) Color.White else KdfLiquidSilverMid
                        )
                        if (theme.isPremium && !isPremiumUnlocked) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "VIP",
                                tint = KdfGoldAccent,
                                modifier = Modifier.size(12.dp)
                            )
                        } else if (isSelected) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Activo",
                                tint = KdfGoldAccent,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Widget de Reloj Central de Alta Relojería Suiza (Haute Horlogerie Dial):
 * Dial circular con bisel estriado en Oro y Plata, esfera Negro-Morado con destellos Blancos,
 * manecillas activas y complicaciones de protocolo E2EE / SQLCipher.
 */
@Composable
fun BimetallicDialClockWidget(
    rcsStatus: String = "RCS ACTIVO",
    unreadCount: Int = 0,
    modifier: Modifier = Modifier
) {
    var currentTime by remember { mutableStateOf(Calendar.getInstance()) }
    val theme = LocalMetallicTheme.current

    // Actualizador de tiempo en tiempo real
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Calendar.getInstance()
            kotlinx.coroutines.delay(1000)
        }
    }

    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val dateFormat = SimpleDateFormat("EEEE, d 'de' MMMM", Locale.forLanguageTag("es-ES"))
    val formattedTime = timeFormat.format(currentTime.time)
    val formattedDate = dateFormat.format(currentTime.time).replaceFirstChar { it.uppercase() }

    val seconds = currentTime.get(Calendar.SECOND)
    val minutes = currentTime.get(Calendar.MINUTE)
    val hours = currentTime.get(Calendar.HOUR)

    val secondAngle = (seconds * 6f) - 90f
    val minuteAngle = ((minutes + seconds / 60f) * 6f) - 90f
    val hourAngle = ((hours + minutes / 60f) * 30f) - 90f

    BimetallicCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("swiss_horlogerie_widget")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Analog Swiss Dial Complication (Circular fluted bezel Gold + Silver + Purple + Black)
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .shadow(6.dp, CircleShape, ambientColor = KdfRoyalPurple, spotColor = KdfGoldPrimary)
                    // Bisel exterior estriado oro/plata/morado
                    .background(BimetallicDualRingBrush, CircleShape)
                    .padding(3.dp)
                    // Aro de plata líquida con toque blanco
                    .background(BimetallicChromeBrush, CircleShape)
                    .padding(2.dp)
                    // Esfera obsidiana negra y morado imperial
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF2A184A),
                                Color(0xFF140C24),
                                Color(0xFF07050C)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Dial Canvas: Marcadores horarios en Oro, Plata y Blanco
                Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.width / 2

                    // 12 marcas de hora (Alternando Oro, Plata y Blanco Perla en cuartos)
                    for (i in 0 until 12) {
                        val angleRad = Math.toRadians((i * 30.0) - 90.0)
                        val isQuarter = i % 3 == 0
                        val markerLength = if (isQuarter) 8.5.dp.toPx() else 4.5.dp.toPx()
                        val strokeWidth = if (isQuarter) 2.2.dp.toPx() else 1.2.dp.toPx()
                        val color = when {
                            i == 0 -> Color.White // Toque blanco en las 12
                            isQuarter -> KdfGoldAccent
                            i % 2 == 0 -> KdfLiquidSilverBright
                            else -> KdfImperialAmethyst
                        }

                        val startX = (center.x + (radius - markerLength) * cos(angleRad)).toFloat()
                        val startY = (center.y + (radius - markerLength) * sin(angleRad)).toFloat()
                        val endX = (center.x + (radius - 2.dp.toPx()) * cos(angleRad)).toFloat()
                        val endY = (center.y + (radius - 2.dp.toPx()) * sin(angleRad)).toFloat()

                        drawLine(
                            color = color,
                            start = Offset(startX, startY),
                            end = Offset(endX, endY),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round
                        )
                    }

                    // Manecilla de horas (Oro 24K)
                    val hourRad = Math.toRadians(hourAngle.toDouble())
                    val hourLen = radius * 0.52f
                    drawLine(
                        color = KdfGoldHighlight,
                        start = center,
                        end = Offset(
                            (center.x + hourLen * cos(hourRad)).toFloat(),
                            (center.y + hourLen * sin(hourRad)).toFloat()
                        ),
                        strokeWidth = 3.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Manecilla de minutos (Plata Líquida con toque Blanco)
                    val minRad = Math.toRadians(minuteAngle.toDouble())
                    val minLen = radius * 0.72f
                    drawLine(
                        color = Color.White,
                        start = center,
                        end = Offset(
                            (center.x + minLen * cos(minRad)).toFloat(),
                            (center.y + minLen * sin(minRad)).toFloat()
                        ),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Segundero (Oro & Amatista)
                    val secRad = Math.toRadians(secondAngle.toDouble())
                    val secLen = radius * 0.82f
                    drawLine(
                        color = if (theme.isSilverDominant) KdfGoldAccent else KdfImperialAmethyst,
                        start = center,
                        end = Offset(
                            (center.x + secLen * cos(secRad)).toFloat(),
                            (center.y + secLen * sin(secRad)).toFloat()
                        ),
                        strokeWidth = 1.3.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    // Centro del dial (Pivote joya Oro + Blanco)
                    drawCircle(color = KdfGoldHighlight, radius = 4.dp.toPx(), center = center)
                    drawCircle(color = Color.White, radius = 1.6.dp.toPx(), center = center)
                }

                // Subtexto heráldico
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(top = 44.dp)
                ) {
                    Text(
                        text = "KDF LUX",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Black,
                        color = KdfGoldHighlight,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Horology Telemetry Readout & Complications
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldAccent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (theme.isSilverDominant) "PLATA CON ORO • LAUNCH KDF" else "ORO CON PLATA • LAUNCH KDF",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (theme.isSilverDominant) KdfLiquidSilverBright else KdfGoldHighlight,
                        letterSpacing = 0.5.sp
                    )
                }

                // Hora en Blanco Perla con brillo para ese "poco de blanco" elegante
                Text(
                    text = formattedTime,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )

                Text(
                    text = formattedDate,
                    fontSize = 11.sp,
                    color = KdfLiquidSilverMid,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(6.dp))
                BimetallicDivider(thickness = 0.9.dp)
                Spacer(modifier = Modifier.height(6.dp))

                // Security & Protocol Badges (Oro, Plata, Morado y toque Blanco)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // RCS Chip
                    Surface(
                        color = Color(0xFF1E1433),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, KdfLiquidSilverBright.copy(alpha = 0.7f)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(KdfImperialAmethyst))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = rcsStatus, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // SQLCipher 256 Chip
                    Surface(
                        color = Color(0xFF1E1433),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, KdfGoldAccent.copy(alpha = 0.8f)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = KdfGoldHighlight, modifier = Modifier.size(9.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(text = "AES-256", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = KdfGoldHighlight)
                        }
                    }

                    if (unreadCount > 0) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, KdfGoldPrimary)
                        ) {
                            Text(
                                text = "$unreadCount NUEVOS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF120B24),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cuadrícula de 6 Iconos de Acceso Directo con Relieve Esqueumórfico Bimetálico (Oro, Plata, Negro, Morado y Blanco)
 */
@Composable
fun BimetallicQuickActionsGrid(
    onNewChatClick: () -> Unit,
    onVaultClick: () -> Unit,
    onScheduledClick: () -> Unit,
    onSpamClick: () -> Unit,
    onSecurityClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        QuickActionItem("Nuevo Chat", Icons.Default.ChatBubble, KdfGoldHighlight, onNewChatClick),
        QuickActionItem("Bóveda KDF", Icons.Default.Lock, KdfImperialAmethyst, onVaultClick),
        QuickActionItem("Programados", Icons.Default.Schedule, KdfLiquidSilverBright, onScheduledClick),
        QuickActionItem("Escudo Spam", Icons.Default.Security, KdfSpamRed, onSpamClick),
        QuickActionItem("Cifrado E2EE", Icons.Default.VerifiedUser, KdfGoldAccent, onSecurityClick),
        QuickActionItem("Temas & LuX", Icons.Default.Tune, Color.White, onSettingsClick)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACCESOS DIRECTOS BIMETÁLICOS",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KdfLiquidSilverBright,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "ORO • PLATA • MORADO",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KdfGoldHighlight
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items.take(3).forEach { action ->
                QuickActionIconDial(
                    title = action.title,
                    icon = action.icon,
                    tint = action.color,
                    onClick = action.onClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items.drop(3).forEach { action ->
                QuickActionIconDial(
                    title = action.title,
                    icon = action.icon,
                    tint = action.color,
                    onClick = action.onClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private data class QuickActionItem(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
private fun QuickActionIconDial(
    title: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkMode.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag("quick_dial_${title.lowercase().replace(" ", "_")}")
    ) {
        BimetallicIcon(
            imageVector = icon,
            contentDescription = title,
            size = 44.dp,
            iconSize = 20.dp,
            iconTint = tint,
            glowEffect = true
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) KdfPearlWhiteTouch else KdfGraphiteText,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

