package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * ============================================================================
 * NYXAPSE GLOBAL THEME & TYPOGRAPHY SYSTEM
 *
 * Fully supports Dynamic Light and Dark themes, Telegram-inspired transitions,
 * and the Liquid Glass design architecture.
 * ============================================================================
 */

// Legacy token aliases to prevent breakages
val ColorCharcoalBlueSystem = GlassPrimaryBackgroundDark
val ColorNeonCyan = GlassDeepMaroonBright
val ColorNeonCyanBright = GlassSecondaryRed
val ColorNeonCyanDim = GlassDeepMaroon
val ColorNeonCyanDark = GlassCharcoalSurfaceDark
val ColorNeonCyanGlow = GlassRedGlow

val ColorDeepPurpleDarkest = GlassPrimaryBackgroundDark
val ColorDeepPurpleVoid = GlassCharcoalSurfaceDark
val ColorDeepPurpleSurface = GlassCharcoalSurfaceDark
val ColorDeepPurpleElevated = GlassCharcoalElevatedDark
val ColorDeepPurpleContainer = GlassSecondaryBackgroundDark
val ColorDeepPurpleBorder = GlassBorderDark
val ColorDeepPurpleHighlight = GlassBorderRedHighlight

val ColorPurplePrimary = GlassPrimaryRed
val ColorPurpleBright = GlassSecondaryRed
val ColorPurpleDeep = GlassDeepMaroonBright
val ColorNeonAcidGreen = GlassPrimaryRed

val ColorCyberDanger = GlassPrimaryRed
val ColorWarningOrange = GlassSecondaryRed
val ColorTextPrimary = GlassTextPrimaryDark
val ColorTextSecondary = GlassTextSecondaryDark
val ColorTextMuted = GlassTextMutedDark
val ColorTextDisabled = GlassTextDisabledDark

val ColorBackground: Color = GlassPrimaryBackgroundDark
val ColorSurface: Color = GlassCharcoalSurfaceDark
val ColorElevatedSurface: Color = GlassCharcoalElevatedDark
val ColorBorder: Color = GlassBorderDark
val ColorPrimary: Color = GlassPrimaryRed
val ColorPrimaryBright: Color = GlassSecondaryRed
val ColorSuccess: Color = GlassPrimaryRed
val ColorWarning: Color = GlassSecondaryRed
val ColorDanger: Color = GlassPrimaryRed

val NyxBackground: Color = GlassPrimaryBackgroundDark
val NyxSurface: Color = GlassCharcoalSurfaceDark
val NyxElevatedSurface: Color = GlassCharcoalElevatedDark
val NyxBorder: Color = GlassBorderDark
val NyxBorderHighlight: Color = GlassBorderRedHighlight

val NyxPrimary: Color = GlassPrimaryRed
val NyxPrimaryBright: Color = GlassSecondaryRed
val NyxPrimaryDark: Color = GlassDeepMaroonBright

val NyxSuccess: Color = GlassPrimaryRed
val NyxSuccessDark: Color = GlassDeepMaroon

val NyxWarning: Color = GlassSecondaryRed
val NyxDanger: Color = GlassPrimaryRed

val NyxTextPrimary: Color = GlassTextPrimaryDark
val NyxTextSecondary: Color = GlassTextSecondaryDark
val NyxTextMuted: Color = GlassTextMutedDark
val NyxTextDisabled: Color = GlassTextDisabledDark

// 3D Space Particle Spectrum (White Particle Effect as requested)
val ParticleSoftViolet = Color.White                      // Pure White (#FFFFFF)
val ParticleElectricViolet = Color(0xFFF5F5F5)            // High-luminance white (#F5F5F5)
val ParticleAcidGreen = Color.White                       // Pure White (#FFFFFF)
val ParticleDistantGray = Color(0xCCFFFFFF)               // Luminous White with 80% opacity
val ParticleExtremelyDistant = Color(0x80FFFFFF)          // Distant White with 50% opacity

/**
 * ============================================================================
 * TYPOGRAPHY
 * ============================================================================
 */
val RubikGlitchFontFamily = FontFamily(
    Font(R.font.rubik_glitch, FontWeight.Normal)
)

val OrbitronFontFamily = FontFamily(
    Font(R.font.orbitron, FontWeight.Normal),
    Font(R.font.orbitron, FontWeight.Bold)
)

val ShareTechMonoFontFamily = FontFamily(
    Font(R.font.share_tech_mono, FontWeight.Normal)
)

val CyberpunkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = RubikGlitchFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 1.sp,
        color = Color.Unspecified
    ),
    displayMedium = TextStyle(
        fontFamily = RubikGlitchFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    displaySmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    headlineLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    headlineMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    headlineSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.3.sp,
        color = Color.Unspecified
    ),
    titleLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    titleMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp,
        color = Color.Unspecified
    ),
    titleSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = Color.Unspecified
    ),
    bodyLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.3.sp,
        color = Color.Unspecified
    ),
    bodyMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
        color = Color.Unspecified
    ),
    bodySmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp,
        color = Color.Unspecified
    ),
    labelLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.sp,
        color = Color.Unspecified
    ),
    labelMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        color = Color.Unspecified
    ),
    labelSmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    )
)

/**
 * ============================================================================
 * MATERIAL 3 COLOR SCHEMES
 * ============================================================================
 */
val TacticalDarkColorScheme: ColorScheme = darkColorScheme(
    primary = GlassPrimaryRed,                      // Primary red accent (#FF3B45)
    onPrimary = Color(0xFF242424),                  // Charcoal text on filled red button
    primaryContainer = GlassDeepMaroon,             // Dark maroon container (#3B0A16)
    onPrimaryContainer = GlassPrimaryRed,           // Red text
    inversePrimary = GlassSecondaryRed,
    secondary = GlassDeepMaroon,                    // Dark maroon (#3B0A16)
    onSecondary = GlassPrimaryRed,                  // Red text
    secondaryContainer = GlassCharcoalElevatedDark,
    onSecondaryContainer = GlassTextPrimaryDark,
    tertiary = GlassDeepMaroonBright,
    onTertiary = GlassPrimaryRed,
    tertiaryContainer = GlassSecondaryBackgroundDark,
    onTertiaryContainer = GlassTextPrimaryDark,
    background = GlassPrimaryBackgroundDark,        // Charcoal (#242424)
    onBackground = GlassTextPrimaryDark,            // Red text (#FF3B45)
    surface = GlassCharcoalSurfaceDark,             // Charcoal surface (#242424)
    onSurface = GlassTextPrimaryDark,               // Red text (#FF3B45)
    surfaceVariant = GlassCharcoalElevatedDark,
    onSurfaceVariant = GlassTextSecondaryDark,      // Red secondary (#FF6B74)
    surfaceTint = Color.Transparent,
    outline = GlassBorderDark,                      // Dark maroon border (#3B0A16)
    outlineVariant = GlassBorderMaroon,             // Dark maroon (#3B0A16)
    error = GlassPrimaryRed,
    onError = Color(0xFF242424),
    errorContainer = GlassDeepMaroon,
    onErrorContainer = GlassSecondaryRed,
    scrim = Color(0xFF242424)
)

val TacticalLightColorScheme: ColorScheme = lightColorScheme(
    primary = GlassPrimaryRed,                      // Primary red accent (#FF3B45)
    onPrimary = Color(0xFF242424),                  // Charcoal text on filled red button
    primaryContainer = GlassDeepMaroon,             // Dark maroon container (#3B0A16)
    onPrimaryContainer = GlassPrimaryRed,
    inversePrimary = GlassSecondaryRed,
    secondary = GlassDeepMaroon,
    onSecondary = GlassPrimaryRed,
    secondaryContainer = GlassCharcoalElevatedLight,
    onSecondaryContainer = GlassTextPrimaryLight,
    tertiary = GlassDeepMaroonBright,
    onTertiary = GlassPrimaryRed,
    tertiaryContainer = GlassSecondaryBackgroundLight,
    onTertiaryContainer = GlassTextPrimaryLight,
    background = GlassPrimaryBackgroundLight,       // Adjusted charcoal background (#2E2E2E)
    onBackground = GlassTextPrimaryLight,           // Red text (#FF3B45)
    surface = GlassCharcoalSurfaceLight,            // Charcoal surface (#303030)
    onSurface = GlassTextPrimaryLight,              // Red text (#FF3B45)
    surfaceVariant = GlassCharcoalElevatedLight,
    onSurfaceVariant = GlassTextSecondaryLight,     // Red secondary (#FF6B74)
    surfaceTint = Color.Transparent,
    outline = GlassBorderLight,                     // Dark maroon border (#3B0A16)
    outlineVariant = GlassDeepMaroon,               // Dark maroon (#3B0A16)
    error = GlassPrimaryRed,
    onError = Color(0xFF242424),
    errorContainer = GlassDeepMaroon,
    onErrorContainer = GlassSecondaryRed,
    scrim = Color(0xFF242424)
)

val TacticalVoidColorScheme: ColorScheme = TacticalDarkColorScheme
val CyberpunkColorScheme: ColorScheme = TacticalDarkColorScheme
val EarthyGreenColorScheme: ColorScheme = TacticalDarkColorScheme
val NyxColorScheme: ColorScheme = TacticalDarkColorScheme

data class NyxExtendedColors(
    val background: Color = GlassPrimaryBackgroundDark,
    val surface: Color = GlassCharcoalSurfaceDark,
    val elevatedSurface: Color = GlassCharcoalElevatedDark,
    val border: Color = GlassBorderDark,
    val borderHighlight: Color = GlassBorderRedHighlight,
    val primary: Color = GlassPrimaryRed,
    val primaryBright: Color = GlassSecondaryRed,
    val success: Color = GlassPrimaryRed,
    val warning: Color = ColorWarningOrange,
    val danger: Color = GlassPrimaryRed,
    val textPrimary: Color = GlassTextPrimaryDark,
    val textSecondary: Color = GlassTextSecondaryDark,
    val textMuted: Color = GlassTextMutedDark,
    val neonCyan: Color = GlassDeepMaroonBright,
    val neonCyanBright: Color = GlassSecondaryRed,
    val neonCyanDim: Color = GlassDeepMaroon,
    val neonCyanGlow: Color = GlassRedGlow,
    val deepPurpleDarkest: Color = GlassPrimaryBackgroundDark,
    val deepPurpleVoid: Color = GlassCharcoalSurfaceDark,
    val deepPurpleSurface: Color = GlassCharcoalSurfaceDark,
    val deepPurpleElevated: Color = GlassCharcoalElevatedDark,
    val deepPurpleContainer: Color = GlassSecondaryBackgroundDark,
    val deepPurpleBorder: Color = GlassBorderDark,
    val purplePrimary: Color = GlassPrimaryRed,
    val purpleBright: Color = GlassSecondaryRed,
    val particleSoftViolet: Color = ParticleSoftViolet,
    val particleElectricViolet: Color = ParticleElectricViolet,
    val particleAcidGreen: Color = ParticleAcidGreen,
    val particleDistantGray: Color = ParticleDistantGray,
    val particleExtremelyDistant: Color = ParticleExtremelyDistant
)

val LocalNyxColors = staticCompositionLocalOf { NyxExtendedColors() }

@Composable
fun NyxapseTheme(
    appearanceSettings: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (appearanceSettings.themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val targetGlassColors = if (isDark) GlassColors.Dark else GlassColors.Light
    val transitionDuration = when (appearanceSettings.animationIntensity) {
        AnimationIntensity.REDUCED -> 0
        AnimationIntensity.BALANCED -> 260
        AnimationIntensity.EXPRESSIVE -> 340
    }

    // Telegram-inspired smooth color interpolation
    val animatedGlassColors = rememberAnimatedGlassColors(
        targetColors = targetGlassColors,
        durationMs = if (appearanceSettings.interfaceAnimationsEnabled) transitionDuration else 0
    )

    val colorScheme = if (isDark) TacticalDarkColorScheme else TacticalLightColorScheme
    val extendedColors = remember(isDark, animatedGlassColors) {
        NyxExtendedColors(
            background = animatedGlassColors.background,
            surface = animatedGlassColors.surface,
            elevatedSurface = animatedGlassColors.elevatedSurface,
            border = animatedGlassColors.border,
            borderHighlight = animatedGlassColors.borderHighlight,
            primary = animatedGlassColors.primaryAccent,
            primaryBright = animatedGlassColors.secondaryAccent,
            textPrimary = animatedGlassColors.textPrimary,
            textSecondary = animatedGlassColors.textSecondary,
            textMuted = animatedGlassColors.textMuted
        )
    }

    CompositionLocalProvider(
        LocalGlassColors provides animatedGlassColors,
        LocalAppearancePreferences provides appearanceSettings,
        LocalThemeMode provides appearanceSettings.themeMode,
        LocalNyxColors provides extendedColors
    ) {
        TelegramThemeTransition(
            isDark = isDark,
            reducedMotion = !appearanceSettings.interfaceAnimationsEnabled || appearanceSettings.animationIntensity == AnimationIntensity.REDUCED,
            durationMs = transitionDuration
        ) {
            MaterialTheme(
                colorScheme = colorScheme,
                typography = CyberpunkTypography,
                content = content
            )
        }
    }
}

object NyxTheme {
    val colors: NyxExtendedColors
        @Composable
        get() = LocalNyxColors.current
    val glass: GlassColors
        @Composable
        get() = LocalGlassColors.current
    val typography: Typography
        @Composable
        get() = MaterialTheme.typography
}

/**
 * ============================================================================
 * CENTRALIZED LIQUID GLASS THEME PROVIDER
 *
 * Implements a global 'Liquid Glass' theme system using:
 * - Translucent charcoal (#242424) surfaces
 * - Dark maroon (#3B0A16) borders and outlines
 * - Red (#FF3B45) typography for headers, labels, descriptions, and content
 * Applied globally to all UI components using Material 3's Theme system.
 * ============================================================================
 */
@Composable
fun LiquidGlassThemeProvider(
    appearanceSettings: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    NyxapseTheme(
        appearanceSettings = appearanceSettings,
        content = content
    )
}

object LiquidGlassTheme {
    val colors: GlassColors
        @Composable
        get() = LocalGlassColors.current

    val colorScheme: ColorScheme
        @Composable
        get() = MaterialTheme.colorScheme

    val typography: Typography
        @Composable
        get() = MaterialTheme.typography
}
