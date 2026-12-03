package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * ============================================================================
 * LIQUID GLASS DESIGN SYSTEM ARCHITECTURE
 *
 * Implements Apple-inspired Frosted Glass / Liquid Glass surfaces:
 * - Semi-transparent surfaces with realistic background blur (API 31+ with fallback).
 * - Thin, translucent glass borders.
 * - Subtle inner specular top-edge reflection lines.
 * - Layered depth, ambient shadows, and refined lighting.
 * - Charcoal Crimson (#242424 / #FF3B45) & Porcelain Crimson (#FAF8F8 / #D92335).
 * - Telegram-inspired smooth color-interpolated theme transitions.
 * ============================================================================
 */

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AnimationIntensity {
    REDUCED,
    BALANCED,
    EXPRESSIVE
}

data class AppearanceSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val interfaceAnimationsEnabled: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.BALANCED,
    val screenTransitionsEnabled: Boolean = true,
    val glitchOverlayEnabled: Boolean = true,
    val compactDensity: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true
)

/**
 * Semantic Liquid Glass color bundle for the active theme.
 */
data class GlassColors(
    val isDark: Boolean,
    val background: Color,
    val secondaryBackground: Color,
    val surface: Color,
    val elevatedSurface: Color,
    val inputBackground: Color,
    val divider: Color,
    val glassCardBackground: Color,
    val glassCardSubtle: Color,
    val border: Color,
    val borderHighlight: Color,
    val borderMaroon: Color,
    val specularHighlight: Color,
    val ambientGlow: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val mutedAccent: Color,
    val disabledAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textDisabled: Color,
    val buttonText: Color,
    val particleColor: Color,
    val secondaryParticleColor: Color
) {
    companion object {
        val Dark = GlassColors(
            isDark = true,
            background = GlassPrimaryBackgroundDark,
            secondaryBackground = GlassSecondaryBackgroundDark,
            surface = GlassCharcoalSurfaceDark,
            elevatedSurface = GlassCharcoalElevatedDark,
            inputBackground = GlassInputBackgroundDark,
            divider = GlassDividerDark,
            glassCardBackground = GlassPrimaryGlassDark,
            glassCardSubtle = GlassSubtleGlassDark,
            border = GlassBorderDark,
            borderHighlight = GlassActiveGlassBorderDark,
            borderMaroon = GlassGlassBorderDark,
            specularHighlight = GlassSpecularHighlightDark,
            ambientGlow = GlassRedAmbientGlowDark,
            primaryAccent = GlassPrimaryAccentDark,
            secondaryAccent = GlassSecondaryAccentDark,
            mutedAccent = GlassMutedAccentDark,
            disabledAccent = GlassDisabledAccentDark,
            textPrimary = GlassPrimaryTextDark,
            textSecondary = GlassSecondaryTextDark,
            textMuted = GlassMutedTextDark,
            textDisabled = GlassDisabledTextDark,
            buttonText = GlassButtonTextDark,
            particleColor = GlassParticleDark,
            secondaryParticleColor = GlassSecondaryParticleDark
        )

        val Light = GlassColors(
            isDark = false,
            background = GlassPrimaryBackgroundLight,
            secondaryBackground = GlassSecondaryBackgroundLight,
            surface = GlassCharcoalSurfaceLight,
            elevatedSurface = GlassCharcoalElevatedLight,
            inputBackground = GlassInputBackgroundLight,
            divider = GlassDividerLight,
            glassCardBackground = GlassPrimaryGlassLight,
            glassCardSubtle = GlassSubtleGlassLight,
            border = GlassBorderLight,
            borderHighlight = GlassActiveGlassBorderLight,
            borderMaroon = GlassGlassBorderLight,
            specularHighlight = GlassSpecularHighlightLight,
            ambientGlow = GlassRedAmbientGlowLight,
            primaryAccent = GlassPrimaryAccentLight,
            secondaryAccent = GlassSecondaryAccentLight,
            mutedAccent = GlassMutedAccentLight,
            disabledAccent = GlassDisabledAccentLight,
            textPrimary = GlassPrimaryTextLight,
            textSecondary = GlassSecondaryTextLight,
            textMuted = GlassMutedTextLight,
            textDisabled = GlassDisabledTextLight,
            buttonText = GlassButtonTextLight,
            particleColor = GlassParticleLight,
            secondaryParticleColor = GlassSecondaryParticleLight
        )
    }
}

val LocalGlassColors = staticCompositionLocalOf { GlassColors.Dark }
val LocalAppearancePreferences = compositionLocalOf { AppearanceSettings() }
val LocalThemeMode = compositionLocalOf { AppThemeMode.DARK }

/**
 * Interpolates all semantic colors smoothly during theme transitions (Telegram-inspired).
 */
@Composable
fun rememberAnimatedGlassColors(
    targetColors: GlassColors,
    durationMs: Int = 280
): GlassColors {
    val animSpec: AnimationSpec<Color> = tween(
        durationMillis = durationMs,
        easing = FastOutSlowInEasing
    )

    val background by animateColorAsState(targetColors.background, animSpec, label = "bg")
    val secondaryBackground by animateColorAsState(targetColors.secondaryBackground, animSpec, label = "secBg")
    val surface by animateColorAsState(targetColors.surface, animSpec, label = "surface")
    val elevatedSurface by animateColorAsState(targetColors.elevatedSurface, animSpec, label = "elevated")
    val inputBackground by animateColorAsState(targetColors.inputBackground, animSpec, label = "inputBg")
    val divider by animateColorAsState(targetColors.divider, animSpec, label = "divider")
    val glassCardBackground by animateColorAsState(targetColors.glassCardBackground, animSpec, label = "glassBg")
    val glassCardSubtle by animateColorAsState(targetColors.glassCardSubtle, animSpec, label = "glassSubtle")
    val border by animateColorAsState(targetColors.border, animSpec, label = "border")
    val borderHighlight by animateColorAsState(targetColors.borderHighlight, animSpec, label = "borderHl")
    val borderMaroon by animateColorAsState(targetColors.borderMaroon, animSpec, label = "borderMaroon")
    val specularHighlight by animateColorAsState(targetColors.specularHighlight, animSpec, label = "specular")
    val ambientGlow by animateColorAsState(targetColors.ambientGlow, animSpec, label = "ambientGlow")
    val primaryAccent by animateColorAsState(targetColors.primaryAccent, animSpec, label = "accent1")
    val secondaryAccent by animateColorAsState(targetColors.secondaryAccent, animSpec, label = "accent2")
    val mutedAccent by animateColorAsState(targetColors.mutedAccent, animSpec, label = "accentMuted")
    val disabledAccent by animateColorAsState(targetColors.disabledAccent, animSpec, label = "accentDisabled")
    val textPrimary by animateColorAsState(targetColors.textPrimary, animSpec, label = "text1")
    val textSecondary by animateColorAsState(targetColors.textSecondary, animSpec, label = "text2")
    val textMuted by animateColorAsState(targetColors.textMuted, animSpec, label = "textMuted")
    val textDisabled by animateColorAsState(targetColors.textDisabled, animSpec, label = "textDisabled")
    val buttonText by animateColorAsState(targetColors.buttonText, animSpec, label = "btnText")
    val particleColor by animateColorAsState(targetColors.particleColor, animSpec, label = "particleColor")
    val secondaryParticleColor by animateColorAsState(targetColors.secondaryParticleColor, animSpec, label = "secParticleColor")

    return remember(targetColors.isDark, background, textPrimary, buttonText) {
        GlassColors(
            isDark = targetColors.isDark,
            background = background,
            secondaryBackground = secondaryBackground,
            surface = surface,
            elevatedSurface = elevatedSurface,
            inputBackground = inputBackground,
            divider = divider,
            glassCardBackground = glassCardBackground,
            glassCardSubtle = glassCardSubtle,
            border = border,
            borderHighlight = borderHighlight,
            borderMaroon = borderMaroon,
            specularHighlight = specularHighlight,
            ambientGlow = ambientGlow,
            primaryAccent = primaryAccent,
            secondaryAccent = secondaryAccent,
            mutedAccent = mutedAccent,
            disabledAccent = disabledAccent,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            textMuted = textMuted,
            textDisabled = textDisabled,
            buttonText = buttonText,
            particleColor = particleColor,
            secondaryParticleColor = secondaryParticleColor
        )
    }
}

/**
 * Conditional Backdrop Blur Modifier for decorative background layers (wallpapers, canvas backdrops).
 *
 * NOTE: Never apply this or Modifier.blur() to containers that hold text or UI controls,
 * because Android RenderEffect blurs the entire node hierarchy including all text.
 *
 * Dynamically adjusts blur intensity or disables it entirely based on:
 * 1. User preferences (reduced motion, animation intensity).
 * 2. System load level from DeviceLoadMonitor (high memory pressure, power-saving, thermal stress).
 * 3. Android OS support (RenderEffect blur supported on API 31+).
 */
fun Modifier.conditionalBlur(
    nominalRadius: Dp = 16.dp,
    loadLevel: com.example.engine.DeviceLoadLevel? = null
): Modifier = composed {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return@composed this
    }

    val appearance = LocalAppearancePreferences.current
    if (!appearance.interfaceAnimationsEnabled || appearance.animationIntensity == AnimationIntensity.REDUCED) {
        return@composed this
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val currentLoad = loadLevel ?: remember(context) {
        com.example.engine.DeviceLoadMonitor.getInstance(context).loadLevel.value
    }

    val effectiveRadius = when (currentLoad) {
        com.example.engine.DeviceLoadLevel.HIGH -> 0.dp
        com.example.engine.DeviceLoadLevel.MODERATE -> nominalRadius / 2
        com.example.engine.DeviceLoadLevel.NOMINAL -> when (appearance.animationIntensity) {
            AnimationIntensity.REDUCED -> 0.dp
            AnimationIntensity.BALANCED -> nominalRadius * 0.75f
            AnimationIntensity.EXPRESSIVE -> nominalRadius
        }
    }

    if (effectiveRadius > 0.dp) {
        this.blur(effectiveRadius)
    } else {
        this
    }
}

/**
 * Modifier extension to render a premium Liquid Glass / Frosted Glass container:
 * - Rounded shape clipping.
 * - Translucent surface background with adaptive opacity to ensure high legibility.
 * - Low-opacity glass border.
 * - Inner specular reflection highlight line at the top.
 * - Razor-sharp text and content readability with zero foreground blur.
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    showSpecularHighlight: Boolean = true,
    blurRadius: Dp = 16.dp
): Modifier = composed {
    val glass = LocalGlassColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val loadMonitor = remember(context) { com.example.engine.DeviceLoadMonitor.getInstance(context) }
    val currentLoad = loadMonitor.loadLevel.value

    val actualBg = backgroundColor ?: glass.glassCardBackground
    val actualBorder = borderColor ?: glass.border
    val specular = glass.specularHighlight

    // When blur is reduced or disabled under load, increase opacity slightly to preserve contrast
    val opacityBoost = when (currentLoad) {
        com.example.engine.DeviceLoadLevel.HIGH -> 1.08f
        com.example.engine.DeviceLoadLevel.MODERATE -> 1.04f
        com.example.engine.DeviceLoadLevel.NOMINAL -> 1.0f
    }
    val adjustedBgAlpha = (actualBg.alpha * opacityBoost).coerceIn(0f, 1f)
    val finalBg = actualBg.copy(alpha = adjustedBgAlpha)

    this
        .clip(shape)
        // Note: Do NOT call .blur() or .conditionalBlur() here on this container modifier.
        // In Jetpack Compose / Android RenderEffect, Modifier.blur() blurs the entire RenderNode,
        // which inadvertently blurs all child composables (text, icons, buttons) inside the card.
        // Liquid glass styling is achieved through the frosted translucent gradient, fine borders,
        // and top specular highlight line.
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    finalBg,
                    finalBg.copy(alpha = (finalBg.alpha * 0.94f).coerceIn(0f, 1f))
                )
            )
        )
        .border(BorderStroke(borderWidth, actualBorder), shape)
        .then(
            if (showSpecularHighlight) {
                Modifier.drawWithContent {
                    // Draw specular reflection highlight at the top edge before content
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                specular,
                                Color.Transparent
                            )
                        ),
                        start = Offset(16f, 1f),
                        end = Offset(size.width - 16f, 1f),
                        strokeWidth = 1.2f
                    )
                    drawContent()
                }
            } else Modifier
        )
}
