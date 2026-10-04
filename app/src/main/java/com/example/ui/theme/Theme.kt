package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
 * CYBERPUNK PALETTE SYSTEM: NEON CYANS & DEEP PURPLES
 * Think. Adapt. Survive.
 *
 * Implements high-voltage neon cyans (#00F0FF, #67F6FF, #00ADB5) contrasted
 * against layered deep purple abyssal surfaces (#07040D, #0E081C, #181033, #281850).
 * ============================================================================
 */

// --- Neon Cyans ---
val ColorNeonCyan = Color(0xFF00F0FF)           // Primary electric cyan
val ColorNeonCyanBright = Color(0xFF67F6FF)     // Bright glowing cyan text / highlight
val ColorNeonCyanDim = Color(0xFF00ADB5)        // Subdued tactical cyan
val ColorNeonCyanDark = Color(0xFF00545C)       // Deep cyan container / shadow
val ColorNeonCyanGlow = Color(0x3300F0FF)       // Cyan glow halo

// --- Deep Purples ---
val ColorDeepPurpleDarkest = Color(0xFF07040D)  // Abyssal background void
val ColorDeepPurpleVoid = Color(0xFF0E081C)     // Primary surface background
val ColorDeepPurpleSurface = Color(0xFF140D2A)  // Panel / card surface
val ColorDeepPurpleElevated = Color(0xFF1D133B) // Elevated card / modal surface
val ColorDeepPurpleContainer = Color(0xFF281850)// Deep purple action container
val ColorDeepPurpleBorder = Color(0xFF3F267A)   // Deep purple tactical outline
val ColorDeepPurpleHighlight = Color(0xFF5A36A8)// Purple border highlight
val ColorPurplePrimary = Color(0xFF8B5CF6)      // Electric violet
val ColorPurpleBright = Color(0xFFA78BFA)       // Soft lavender violet
val ColorPurpleDeep = Color(0xFF5B21B6)         // Rich deep purple

// --- Tactical Accents ---
val ColorNeonAcidGreen = Color(0xFFB8F500)      // Active / Success / Trace
val ColorCyberDanger = Color(0xFFFF2A55)        // Threat / Damage / Intrusion
val ColorWarningOrange = Color(0xFFFFB020)      // Warning / Alert
val ColorTextPrimary = Color(0xFFF4F4F8)        // Primary text
val ColorTextSecondary = Color(0xFFB4B4CE)      // Secondary cool grey-purple
val ColorTextMuted = Color(0xFF707090)          // Muted text
val ColorTextDisabled = Color(0xFF484858)

// --- Backwards Compatibility Aliases ---
val ColorBackground = ColorDeepPurpleDarkest
val ColorSurface = ColorDeepPurpleVoid
val ColorElevatedSurface = ColorDeepPurpleElevated
val ColorBorder = ColorDeepPurpleBorder
val ColorPrimary = ColorPurplePrimary
val ColorPrimaryBright = ColorPurpleBright
val ColorSuccess = ColorNeonAcidGreen
val ColorWarning = ColorWarningOrange
val ColorDanger = ColorCyberDanger

val NyxBackground = ColorBackground
val NyxSurface = ColorSurface
val NyxElevatedSurface = ColorElevatedSurface
val NyxBorder = ColorBorder
val NyxBorderHighlight = ColorDeepPurpleHighlight

val NyxPrimary = ColorPrimary
val NyxPrimaryBright = ColorPrimaryBright
val NyxPrimaryDark = ColorPurpleDeep

val NyxSuccess = ColorSuccess
val NyxSuccessDark = Color(0xFF729900)

val NyxWarning = ColorWarning
val NyxDanger = ColorDanger

val NyxTextPrimary = ColorTextPrimary
val NyxTextSecondary = ColorTextSecondary
val NyxTextMuted = ColorTextMuted
val NyxTextDisabled = ColorTextDisabled

// 3D Space Particle Spectrum
val ParticleSoftViolet = Color(0xFFA78BFA)
val ParticleElectricViolet = Color(0xFF8B5CF6)
val ParticleAcidGreen = Color(0xFFB8F500)
val ParticleDistantGray = Color(0xFF70707A)
val ParticleExtremelyDistant = Color(0xFF3A3A42)

/**
 * ============================================================================
 * GLITCH-INSPIRED & CYBERPUNK TYPOGRAPHY
 * Rubik Glitch: Glitched display headers
 * Orbitron: Sci-fi headlines and tactical telemetry
 * Share Tech Mono: Monospaced terminal logs and body data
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
        fontWeight = FontWeight.Black,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = 1.2.sp,
        color = ColorNeonCyan
    ),
    displayMedium = TextStyle(
        fontFamily = RubikGlitchFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = 1.sp,
        color = ColorNeonCyan
    ),
    displaySmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.sp,
        color = ColorNeonCyanBright
    ),
    headlineLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.8.sp,
        color = ColorTextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.5.sp,
        color = ColorTextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp,
        color = ColorTextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.5.sp,
        color = ColorNeonCyan
    ),
    titleMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp,
        color = ColorTextPrimary
    ),
    titleSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = ColorTextSecondary
    ),
    bodyLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.3.sp,
        color = ColorTextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
        color = ColorTextSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp,
        color = ColorTextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.sp,
        color = ColorNeonCyan
    ),
    labelMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        color = ColorTextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.5.sp,
        color = ColorTextMuted
    )
)

/**
 * ============================================================================
 * CYBERPUNK COLOR SCHEME
 * Deep purples for foundational dark void geometry,
 * Neon cyans for high-impact tactical focal elements and energy links.
 * ============================================================================
 */
val CyberpunkColorScheme: ColorScheme = darkColorScheme(
    primary = ColorNeonCyan,                          // Neon Cyan (#00F0FF)
    onPrimary = ColorDeepPurpleDarkest,              // Dark on neon cyan
    primaryContainer = ColorDeepPurpleContainer,      // Deep purple container (#281850)
    onPrimaryContainer = ColorNeonCyanBright,        // Neon cyan on purple container
    inversePrimary = ColorNeonCyanBright,
    secondary = ColorPurpleBright,                    // Glowing purple / soft violet (#A78BFA)
    onSecondary = ColorDeepPurpleDarkest,
    secondaryContainer = Color(0xFF381F6D),           // Deep purple secondary container
    onSecondaryContainer = Color(0xFFE9D8FD),
    tertiary = ColorNeonAcidGreen,                    // Neon Acid Green tertiary accent (#B8F500)
    onTertiary = ColorDeepPurpleDarkest,
    tertiaryContainer = Color(0xFF253300),
    onTertiaryContainer = ColorNeonAcidGreen,
    background = ColorDeepPurpleDarkest,              // Abyssal deep purple background (#07040D)
    onBackground = ColorTextPrimary,
    surface = ColorDeepPurpleVoid,                    // Deep purple surface (#0E081C)
    onSurface = ColorTextPrimary,
    surfaceVariant = ColorDeepPurpleElevated,         // Deep purple elevated (#1D133B)
    onSurfaceVariant = ColorTextSecondary,
    surfaceTint = Color.Transparent,
    outline = ColorDeepPurpleBorder,                  // Deep purple border (#3F267A)
    outlineVariant = ColorDeepPurpleHighlight,
    error = ColorCyberDanger,                         // Cyber threat red (#FF2A55)
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF4A0818),
    onErrorContainer = Color(0xFFFF6B85),
    scrim = ColorDeepPurpleDarkest,
    surfaceBright = ColorDeepPurpleElevated,
    surfaceDim = ColorDeepPurpleVoid,
    surfaceContainer = ColorDeepPurpleSurface,
    surfaceContainerHigh = ColorDeepPurpleElevated,
    surfaceContainerHighest = ColorDeepPurpleContainer,
    surfaceContainerLow = Color(0xFF0A0515),
    surfaceContainerLowest = ColorDeepPurpleDarkest
)

// Legacy alias for app-wide references
val NyxColorScheme: ColorScheme = CyberpunkColorScheme

/**
 * Extended color tokens for specialized tactical HUD, game elements,
 * and the 3D space particle environment.
 */
data class NyxExtendedColors(
    val background: Color = ColorDeepPurpleDarkest,
    val surface: Color = ColorDeepPurpleVoid,
    val elevatedSurface: Color = ColorDeepPurpleElevated,
    val border: Color = ColorDeepPurpleBorder,
    val borderHighlight: Color = ColorDeepPurpleHighlight,
    val primary: Color = ColorNeonCyan,
    val primaryBright: Color = ColorNeonCyanBright,
    val success: Color = ColorNeonAcidGreen,
    val warning: Color = ColorWarningOrange,
    val danger: Color = ColorCyberDanger,
    val textPrimary: Color = ColorTextPrimary,
    val textSecondary: Color = ColorTextSecondary,
    val textMuted: Color = ColorTextMuted,
    // Cyberpunk Neon Cyans & Deep Purples
    val neonCyan: Color = ColorNeonCyan,
    val neonCyanBright: Color = ColorNeonCyanBright,
    val neonCyanDim: Color = ColorNeonCyanDim,
    val neonCyanGlow: Color = ColorNeonCyanGlow,
    val deepPurpleDarkest: Color = ColorDeepPurpleDarkest,
    val deepPurpleVoid: Color = ColorDeepPurpleVoid,
    val deepPurpleSurface: Color = ColorDeepPurpleSurface,
    val deepPurpleElevated: Color = ColorDeepPurpleElevated,
    val deepPurpleContainer: Color = ColorDeepPurpleContainer,
    val deepPurpleBorder: Color = ColorDeepPurpleBorder,
    val purplePrimary: Color = ColorPurplePrimary,
    val purpleBright: Color = ColorPurpleBright,
    // 3D Space Particle Spectrum
    val particleSoftViolet: Color = ParticleSoftViolet,
    val particleElectricViolet: Color = ParticleElectricViolet,
    val particleAcidGreen: Color = ParticleAcidGreen,
    val particleDistantGray: Color = ParticleDistantGray,
    val particleExtremelyDistant: Color = ParticleExtremelyDistant
)

val LocalNyxColors = staticCompositionLocalOf { NyxExtendedColors() }

@Composable
fun NyxapseTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalNyxColors provides NyxExtendedColors()) {
        MaterialTheme(
            colorScheme = CyberpunkColorScheme,
            typography = CyberpunkTypography,
            content = content
        )
    }
}

// Convenient accessor for app-wide theme tokens
object NyxTheme {
    val colors: NyxExtendedColors
        @Composable
        get() = LocalNyxColors.current
    val typography: Typography
        @Composable
        get() = MaterialTheme.typography
}
