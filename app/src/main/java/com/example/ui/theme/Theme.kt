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
 * NYXASTRIX GLOBAL THEME & TYPOGRAPHY SYSTEM
 *
 * Implements Charcoal Crimson (Dark) and Porcelain Crimson (Light) visual architecture.
 * ============================================================================
 */

val NyxBackground: Color = GlassPrimaryBackgroundDark
val NyxSurface: Color = GlassCharcoalSurfaceDark
val NyxElevatedSurface: Color = GlassCharcoalElevatedDark
val NyxBorder: Color = GlassBorderDark
val NyxBorderHighlight: Color = GlassActiveGlassBorderDark
val NyxPrimary: Color = GlassPrimaryAccentDark
val NyxPrimaryBright: Color = GlassSecondaryAccentDark
val NyxPrimaryDark: Color = GlassDeepMaroonBright
val NyxSuccess: Color = GlassPrimaryAccentDark
val NyxSuccessDark: Color = GlassBorderDark
val NyxWarning: Color = GlassSecondaryAccentDark
val NyxDanger: Color = GlassPrimaryAccentDark
val NyxTextPrimary: Color = GlassPrimaryTextDark
val NyxTextSecondary: Color = GlassSecondaryTextDark
val NyxTextMuted: Color = GlassMutedTextDark
val NyxTextDisabled: Color = GlassDisabledTextDark

// Particle Spectrum defaults
val ParticleSoftViolet = Color.White
val ParticleElectricViolet = Color(0xFFF5F5F5)
val ParticleAcidGreen = Color.White
val ParticleDistantGray = Color(0xCCFFFFFF)
val ParticleExtremelyDistant = Color(0x80FFFFFF)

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
    primary = GlassPrimaryAccentDark,
    onPrimary = GlassButtonTextDark,
    primaryContainer = GlassBorderDark,
    onPrimaryContainer = GlassPrimaryAccentDark,
    inversePrimary = GlassSecondaryAccentDark,
    secondary = GlassBorderDark,
    onSecondary = GlassPrimaryAccentDark,
    secondaryContainer = GlassCharcoalElevatedDark,
    onSecondaryContainer = GlassPrimaryTextDark,
    tertiary = GlassDeepMaroonBright,
    onTertiary = GlassPrimaryAccentDark,
    tertiaryContainer = GlassSecondaryBackgroundDark,
    onTertiaryContainer = GlassPrimaryTextDark,
    background = GlassPrimaryBackgroundDark,
    onBackground = GlassPrimaryTextDark,
    surface = GlassCharcoalSurfaceDark,
    onSurface = GlassPrimaryTextDark,
    surfaceVariant = GlassCharcoalElevatedDark,
    onSurfaceVariant = GlassSecondaryTextDark,
    surfaceTint = Color.Transparent,
    outline = GlassBorderDark,
    outlineVariant = GlassDividerDark,
    error = GlassPrimaryAccentDark,
    onError = GlassButtonTextDark,
    errorContainer = GlassBorderDark,
    onErrorContainer = GlassSecondaryAccentDark,
    scrim = GlassPrimaryBackgroundDark
)

val TacticalLightColorScheme: ColorScheme = lightColorScheme(
    primary = GlassPrimaryAccentLight,
    onPrimary = GlassButtonTextLight,
    primaryContainer = GlassBorderLight,
    onPrimaryContainer = GlassPrimaryTextLight,
    inversePrimary = GlassSecondaryAccentLight,
    secondary = GlassMutedAccentLight,
    onSecondary = GlassButtonTextLight,
    secondaryContainer = GlassSecondaryBackgroundLight,
    onSecondaryContainer = GlassPrimaryTextLight,
    tertiary = GlassSecondaryAccentLight,
    onTertiary = GlassButtonTextLight,
    tertiaryContainer = GlassInputBackgroundLight,
    onTertiaryContainer = GlassPrimaryTextLight,
    background = GlassPrimaryBackgroundLight,
    onBackground = GlassPrimaryTextLight,
    surface = GlassCharcoalSurfaceLight,
    onSurface = GlassPrimaryTextLight,
    surfaceVariant = GlassSecondaryBackgroundLight,
    onSurfaceVariant = GlassSecondaryTextLight,
    surfaceTint = Color.Transparent,
    outline = GlassBorderLight,
    outlineVariant = GlassDividerLight,
    error = GlassPrimaryAccentLight,
    onError = GlassButtonTextLight,
    errorContainer = GlassBorderLight,
    onErrorContainer = GlassPrimaryTextLight,
    scrim = GlassPrimaryBackgroundLight
)

val TacticalVoidColorScheme: ColorScheme = TacticalDarkColorScheme
val CyberpunkColorScheme: ColorScheme = TacticalDarkColorScheme
val EarthyGreenColorScheme: ColorScheme = TacticalDarkColorScheme
val NyxColorScheme: ColorScheme = TacticalDarkColorScheme

data class NyxExtendedColors(
    val isDark: Boolean = true,
    val background: Color = GlassPrimaryBackgroundDark,
    val secondaryBackground: Color = GlassSecondaryBackgroundDark,
    val surface: Color = GlassCharcoalSurfaceDark,
    val elevatedSurface: Color = GlassCharcoalElevatedDark,
    val inputBackground: Color = GlassInputBackgroundDark,
    val divider: Color = GlassDividerDark,
    val border: Color = GlassBorderDark,
    val borderHighlight: Color = GlassActiveGlassBorderDark,
    val primary: Color = GlassPrimaryAccentDark,
    val primaryBright: Color = GlassSecondaryAccentDark,
    val mutedAccent: Color = GlassMutedAccentDark,
    val disabledAccent: Color = GlassDisabledAccentDark,
    val success: Color = GlassPrimaryAccentDark,
    val warning: Color = GlassSecondaryAccentDark,
    val danger: Color = GlassPrimaryAccentDark,
    val textPrimary: Color = GlassPrimaryTextDark,
    val textSecondary: Color = GlassSecondaryTextDark,
    val textMuted: Color = GlassMutedTextDark,
    val textDisabled: Color = GlassDisabledTextDark,
    val buttonText: Color = GlassButtonTextDark,
    val particleColor: Color = GlassParticleDark,
    val secondaryParticleColor: Color = GlassSecondaryParticleDark,
    val specularHighlight: Color = GlassSpecularHighlightDark,
    val ambientGlow: Color = GlassRedAmbientGlowDark
)

val LocalNyxColors = staticCompositionLocalOf { NyxExtendedColors() }

@Composable
fun NyxastrixTheme(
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
            isDark = isDark,
            background = animatedGlassColors.background,
            secondaryBackground = animatedGlassColors.secondaryBackground,
            surface = animatedGlassColors.surface,
            elevatedSurface = animatedGlassColors.elevatedSurface,
            inputBackground = animatedGlassColors.inputBackground,
            divider = animatedGlassColors.divider,
            border = animatedGlassColors.border,
            borderHighlight = animatedGlassColors.borderHighlight,
            primary = animatedGlassColors.primaryAccent,
            primaryBright = animatedGlassColors.secondaryAccent,
            mutedAccent = animatedGlassColors.mutedAccent,
            disabledAccent = animatedGlassColors.disabledAccent,
            textPrimary = animatedGlassColors.textPrimary,
            textSecondary = animatedGlassColors.textSecondary,
            textMuted = animatedGlassColors.textMuted,
            textDisabled = animatedGlassColors.textDisabled,
            buttonText = animatedGlassColors.buttonText,
            particleColor = animatedGlassColors.particleColor,
            secondaryParticleColor = animatedGlassColors.secondaryParticleColor,
            specularHighlight = animatedGlassColors.specularHighlight,
            ambientGlow = animatedGlassColors.ambientGlow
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
 * Centralized Liquid Glass Theme Provider
 */
@Composable
fun LiquidGlassThemeProvider(
    appearanceSettings: AppearanceSettings = AppearanceSettings(),
    content: @Composable () -> Unit
) {
    NyxastrixTheme(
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
