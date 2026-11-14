package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class MetallicTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val primaryColor: Color,
    val accentColor: Color,
    val previewGradient: List<Color>,
    val secondaryMetalColor: Color = KdfSilverPrimary,
    val deepBackgroundColor: Color = KdfObsidianPurpleBg,
    val cardSurfaceColor: Color = KdfObsidianPurpleCard,
    val purpleAccentColor: Color = KdfVaultPurple,
    val isSilverDominant: Boolean = false,
    val isPremium: Boolean = false,
    val isLaunchKdf: Boolean = false
) {
    LAUNCH_GOLD_SILVER_PURPLE(
        id = "launch_gold_silver_purple",
        title = "Oro con Plata, Negro y Morado (Launch KDF)",
        subtitle = "Oro 24K dominante, Plata líquida, Negro Obsidiana, Morado Real y toques Blancos",
        primaryColor = KdfGoldPrimary,
        accentColor = KdfLiquidSilverBright,
        previewGradient = listOf(KdfGoldAccent, KdfLiquidSilverBright, KdfRoyalPurple, KdfObsidianPurpleBg),
        secondaryMetalColor = KdfLiquidSilverBright,
        deepBackgroundColor = KdfObsidianPurpleBg,
        cardSurfaceColor = KdfObsidianPurpleCard,
        purpleAccentColor = KdfRoyalPurple,
        isSilverDominant = false,
        isPremium = false,
        isLaunchKdf = true
    ),
    LAUNCH_SILVER_GOLD_PURPLE(
        id = "launch_silver_gold_purple",
        title = "Plata con Oro, Negro y Morado (Launch KDF)",
        subtitle = "Plata Cromo dominante con Oro 24K, Negro Obsidiana, Morado y destellos Blancos",
        primaryColor = KdfLiquidSilverBright,
        accentColor = KdfGoldAccent,
        previewGradient = listOf(KdfLiquidSilverBright, KdfGoldPrimary, KdfImperialAmethyst, KdfObsidianPurpleBg),
        secondaryMetalColor = KdfGoldPrimary,
        deepBackgroundColor = KdfObsidianPurpleBg,
        cardSurfaceColor = Color(0xFF171426),
        purpleAccentColor = KdfImperialAmethyst,
        isSilverDominant = true,
        isPremium = false,
        isLaunchKdf = true
    ),
    LAUNCH_IMPERIAL_AMETHYST(
        id = "launch_imperial_amethyst",
        title = "Launch KDF Amatista Imperial & Bimetálico",
        subtitle = "Morado Imperial profundo con armadura de Oro, Plata y Blanco Perla",
        primaryColor = KdfGoldAccent,
        accentColor = KdfImperialAmethyst,
        previewGradient = listOf(KdfRoyalPurple, KdfGoldPrimary, KdfLiquidSilverBright, KdfDeepAmethyst),
        secondaryMetalColor = KdfLiquidSilverBright,
        deepBackgroundColor = Color(0xFF0C0617),
        cardSurfaceColor = Color(0xFF211238),
        purpleAccentColor = KdfImperialAmethyst,
        isSilverDominant = false,
        isPremium = false,
        isLaunchKdf = true
    ),
    LAUNCH_OBSIDIAN_SILVER_GOLD(
        id = "launch_obsidian_silver_gold",
        title = "Launch KDF Obsidiana Negra, Plata y Oro",
        subtitle = "Negro absoluto OLED con doble aro Plata/Oro, aura violeta y blanco puro",
        primaryColor = KdfSilverBright,
        accentColor = KdfGoldPrimary,
        previewGradient = listOf(Color(0xFF050508), KdfSilverBright, KdfGoldPrimary, KdfRoyalPurple),
        secondaryMetalColor = KdfGoldAccent,
        deepBackgroundColor = Color(0xFF050508),
        cardSurfaceColor = Color(0xFF12111A),
        purpleAccentColor = KdfVaultPurple,
        isSilverDominant = true,
        isPremium = false,
        isLaunchKdf = true
    ),
    BIMETALLIC_ROYAL_PEARL(
        id = "bimetallic_royal_pearl",
        title = "Bimetálico Real Perla (Edición VIP)",
        subtitle = "Alta relojería: Oro 24K, Plata espejada, Morado Noble y Porcelana Blanca",
        primaryColor = KdfGoldPrimary,
        accentColor = KdfPearlWhiteTouch,
        previewGradient = listOf(KdfGoldHighlight, Color.White, KdfChromeSilver, KdfRoyalPurple),
        secondaryMetalColor = KdfChromeSilver,
        deepBackgroundColor = Color(0xFF100B1C),
        cardSurfaceColor = Color(0xFF1E1633),
        purpleAccentColor = KdfImperialAmethyst,
        isSilverDominant = false,
        isPremium = true,
        isLaunchKdf = true
    ),
    GOLD(
        id = "gold",
        title = "Oro Real 24K",
        subtitle = "Obsidiana con oro noble 24K y plata",
        primaryColor = KdfGoldPrimary,
        accentColor = KdfGoldAccent,
        previewGradient = listOf(KdfGoldPrimary, KdfSilverPrimary, KdfGoldDark),
        secondaryMetalColor = KdfSilverPrimary,
        deepBackgroundColor = KdfObsidianBg,
        cardSurfaceColor = KdfSurfaceCard
    ),
    PLATINUM(
        id = "platinum",
        title = "Platino & Oro Imperial",
        subtitle = "Plata pulida con biseles de oro y grafito",
        primaryColor = KdfSilverPrimary,
        accentColor = KdfGoldPrimary,
        previewGradient = listOf(KdfSilverBright, KdfGoldPrimary, KdfSilverDark),
        secondaryMetalColor = KdfGoldPrimary,
        deepBackgroundColor = KdfObsidianBg,
        cardSurfaceColor = KdfSurfaceCard,
        isSilverDominant = true
    ),
    TITANIUM(
        id = "titanium",
        title = "Titanio & Acero",
        subtitle = "Acero cepillado, plata y acentos cobalto",
        primaryColor = KdfTitaniumPrimary,
        accentColor = KdfTitaniumAccent,
        previewGradient = listOf(KdfTitaniumPrimary, KdfSilverPrimary, KdfTitaniumDark),
        secondaryMetalColor = KdfSilverPrimary
    ),
    BRONZE(
        id = "bronze",
        title = "Bronce Imperial",
        subtitle = "Cobre envejecido, oro y ámbar noble",
        primaryColor = KdfBronzePrimary,
        accentColor = KdfBronzeAccent,
        previewGradient = listOf(KdfBronzeLight, KdfGoldPrimary, KdfBronzeDark),
        secondaryMetalColor = KdfGoldPrimary,
        isPremium = true
    ),
    ROSE_GOLD(
        id = "rose_gold",
        title = "Oro Rosado KDF",
        subtitle = "Aleación cobriza, plata y destellos rosa",
        primaryColor = KdfRoseGoldPrimary,
        accentColor = KdfRoseGoldAccent,
        previewGradient = listOf(KdfRoseGoldLight, KdfSilverBright, KdfRoseGoldDark),
        secondaryMetalColor = KdfSilverBright,
        isPremium = true
    ),
    EMERALD_CHROME(
        id = "emerald",
        title = "Esmeralda Metálico",
        subtitle = "Verde joya con cromo pulido y oro",
        primaryColor = KdfEmeraldPrimary,
        accentColor = KdfEmeraldAccent,
        previewGradient = listOf(KdfEmeraldLight, KdfGoldPrimary, KdfEmeraldDark)
    ),
    SAPPHIRE_STEEL(
        id = "sapphire",
        title = "Zafiro & Cobalto",
        subtitle = "Azul profundo, plata y acero espacial",
        primaryColor = KdfSapphireLight,
        accentColor = KdfSapphireAccent,
        previewGradient = listOf(KdfSapphireLight, KdfSilverPrimary, KdfSapphirePrimary),
        isSilverDominant = true
    ),
    GUNMETAL(
        id = "gunmetal",
        title = "Tungsteno & Grafito",
        subtitle = "Metal antracita, oro y destellos plateados",
        primaryColor = KdfGunmetalLight,
        accentColor = KdfGunmetalAccent,
        previewGradient = listOf(KdfGunmetalLight, KdfGoldPrimary, KdfGunmetalDark),
        isSilverDominant = true
    )
}

val LocalMetallicTheme = compositionLocalOf { MetallicTheme.LAUNCH_GOLD_SILVER_PURPLE }
val LocalIsDarkMode = compositionLocalOf { true }

enum class BorderStyle(val title: String, val widthDp: Float, val colorAlpha: Float) {
    LAUNCH_GOLD_SILVER_PURPLE("Borde Launch KDF (Oro, Plata y Morado)", 1.8f, 0.92f),
    METALLIC_GOLD("Borde Oro con Plata", 1.6f, 0.85f),
    METALLIC_SILVER("Borde Plata con Oro", 1.6f, 0.85f),
    ROYAL_PURPLE_GOLD("Borde Morado Imperial & Oro", 1.8f, 0.9f),
    NEON_CYAN("Borde Neón Cifrado", 1.2f, 0.8f),
    TRANSPARENT_GLASS("Borde Vidrio con Toque Blanco", 1.1f, 0.55f),
    THICK_METALLIC("Borde Doble Armadura KDF", 2.4f, 0.95f),
    MINIMAL_FLAT("Sin Bordes (Minimalista)", 0f, 0f)
}

enum class FontColorOption(val title: String, val color: Color?) {
    DEFAULT("Dinámico (Blanco Perla / Oro / Plata)", null),
    PEARL_WHITE("Blanco Perla Profesional", Color(0xFFFAFAFC)),
    METALLIC_GOLD("Oro Real 24K", KdfGoldHighlight),
    LIQUID_SILVER("Plata Brillante KDF", KdfLiquidSilverBright),
    ROYAL_VIOLET("Morado Amatista Claro", Color(0xFFE9D5FF)),
    PURE_WHITE("Blanco Platino Puro", Color.White),
    AMBER_GLOW("Ámbar Radiante", KdfBronzeLight),
    CYBER_CYAN("Cian Tecnológico", Color(0xFF00E5FF))
}

enum class TextTransparency(val title: String, val alpha: Float) {
    OPAQUE_100("100% Sólido (Máxima nitidez)", 1.0f),
    TRANSLUCENT_85("85% Translúcido Suave", 0.85f),
    GLASS_70("70% Efecto Vidrio / Cristal", 0.70f)
}

enum class ChatWallpaper(val title: String, val description: String) {
    LAUNCH_KDF_AURORA("Aurora Launch KDF (Oro, Plata y Morado)", "Resplandor imperial negro, morado, oro, plata y blanco"),
    OBSIDIAN_PURPLE_VELVET("Terciopelo Negro y Morado Imperial", "Fondo profundo obsidiana y amatista con blasón KDF"),
    CREST_WATERMARK("Blasón Launch KDF (Oro, Plata y Morado)", "Emblema heráldico sobre obsidiana negra y amatista"),
    ROYAL_PURPLE_GOLD_MESH("Nebulosa Morado Imperial, Oro y Plata", "Degradado de lujo negro, morado, oro y destellos blancos"),
    SILVER_GOLD_ARMOR("Armadura Plata con Oro & Obsidiana", "Acabado metálico inverso plateado con vetas doradas"),
    CARBON_MESH("Malla de Fibra de Carbono", "Textura geométrica de alta tecnología"),
    SOLID_METALLIC("Titanio Liso", "Acabado uniforme antirreflejo"),
    PURE_OBSIDIAN("Obsidiana Pura OLED", "Negro absoluto con sutil halo morado y oro"),
    NONE("Clásico del Tema", "Fondo predeterminado del tema activo"),
    CUSTOM_IMAGE("Imagen de Galería", "Fondo personalizado seleccionado por el usuario")
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    metallicTheme: MetallicTheme = MetallicTheme.LAUNCH_GOLD_SILVER_PURPLE,
    content: @Composable () -> Unit,
) {
    val primary = metallicTheme.primaryColor
    val accent = metallicTheme.accentColor

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF09070E),
            primaryContainer = metallicTheme.cardSurfaceColor,
            onPrimaryContainer = KdfPearlWhiteTouch,
            secondary = metallicTheme.secondaryMetalColor,
            onSecondary = Color(0xFF09070E),
            secondaryContainer = KdfObsidianPurpleElevated,
            onSecondaryContainer = KdfPearlWhiteTouch,
            tertiary = metallicTheme.purpleAccentColor,
            onTertiary = Color.White,
            background = metallicTheme.deepBackgroundColor,
            onBackground = KdfPearlWhiteTouch,
            surface = KdfObsidianPurpleSurface,
            onSurface = KdfPearlWhiteTouch,
            surfaceVariant = metallicTheme.cardSurfaceColor,
            onSurfaceVariant = KdfLiquidSilverMid,
            outline = primary.copy(alpha = 0.65f),
            error = KdfSpamRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = KdfGoldPrimary,
            onPrimary = Color.Black,
            primaryContainer = Color(0xFFF3E8FF),
            onPrimaryContainer = KdfGraphiteText,
            secondary = KdfRoyalPurple,
            onSecondary = Color.White,
            secondaryContainer = KdfChromeSilver,
            onSecondaryContainer = KdfGraphiteText,
            tertiary = KdfGoldShadow,
            onTertiary = Color.White,
            background = Color(0xFFF7F5FB),
            onBackground = KdfGraphiteText,
            surface = KdfCeramicWhite,
            onSurface = KdfGraphiteText,
            surfaceVariant = Color(0xFFEDE9F6),
            onSurfaceVariant = KdfLeadGrey,
            outline = KdfGoldPrimary.copy(alpha = 0.5f),
            error = KdfSpamRed,
            onError = Color.White
        )
    }

    CompositionLocalProvider(
        LocalMetallicTheme provides metallicTheme,
        LocalIsDarkMode provides darkTheme
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
    }
}

