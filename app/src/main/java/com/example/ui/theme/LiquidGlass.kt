package com.example.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
 * Implements modern Frosted Glass / Liquid Glass surfaces inspired by sophisticated
 * operating systems and tactical cybersecurity dashboards:
 * - Semi-transparent surfaces with background blur (API 31+ with translucent fallback).
 * - Thin, low-opacity glass borders.
 * - Subtle inner specular top-edge reflection lines.
 * - Restrained red (#E53945) and maroon (#390D18) accents.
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
    val glassCardBackground: Color,
    val glassCardSubtle: Color,
    val border: Color,
    val borderHighlight: Color,
    val borderMaroon: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val specularHighlight: Color
) {
    companion object {
        val Dark = GlassColors(
            isDark = true,
            background = GlassPrimaryBackgroundDark,
            secondaryBackground = GlassSecondaryBackgroundDark,
            surface = GlassCharcoalSurfaceDark,
            elevatedSurface = GlassCharcoalElevatedDark,
            glassCardBackground = GlassSurfaceDark,
            glassCardSubtle = GlassSurfaceDarkSubtle,
            border = GlassBorderDark,
            borderHighlight = GlassBorderRedHighlight,
            borderMaroon = GlassBorderMaroon,
            primaryAccent = GlassPrimaryRed,
            secondaryAccent = GlassSecondaryRed,
            textPrimary = GlassTextPrimaryDark,
            textSecondary = GlassTextSecondaryDark,
            textMuted = GlassTextMutedDark,
            specularHighlight = GlassSpecularHighlight
        )

        val Light = GlassColors(
            isDark = false,
            background = GlassPrimaryBackgroundLight,
            secondaryBackground = GlassSecondaryBackgroundLight,
            surface = GlassCharcoalSurfaceLight,
            elevatedSurface = GlassCharcoalElevatedLight,
            glassCardBackground = GlassSurfaceLight,
            glassCardSubtle = GlassSurfaceLightSubtle,
            border = GlassBorderLight,
            borderHighlight = GlassBorderRedHighlight,
            borderMaroon = GlassBorderMaroon,
            primaryAccent = GlassPrimaryRed,
            secondaryAccent = GlassSecondaryRed,
            textPrimary = GlassTextPrimaryLight,
            textSecondary = GlassTextSecondaryLight,
            textMuted = GlassTextMutedLight,
            specularHighlight = GlassSpecularHighlight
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
    val glassCardBackground by animateColorAsState(targetColors.glassCardBackground, animSpec, label = "glassBg")
    val glassCardSubtle by animateColorAsState(targetColors.glassCardSubtle, animSpec, label = "glassSubtle")
    val border by animateColorAsState(targetColors.border, animSpec, label = "border")
    val borderHighlight by animateColorAsState(targetColors.borderHighlight, animSpec, label = "borderHl")
    val borderMaroon by animateColorAsState(targetColors.borderMaroon, animSpec, label = "borderMaroon")
    val primaryAccent by animateColorAsState(targetColors.primaryAccent, animSpec, label = "accent1")
    val secondaryAccent by animateColorAsState(targetColors.secondaryAccent, animSpec, label = "accent2")
    val textPrimary by animateColorAsState(targetColors.textPrimary, animSpec, label = "text1")
    val textSecondary by animateColorAsState(targetColors.textSecondary, animSpec, label = "text2")
    val textMuted by animateColorAsState(targetColors.textMuted, animSpec, label = "textMuted")
    val specularHighlight by animateColorAsState(targetColors.specularHighlight, animSpec, label = "specular")

    return remember(targetColors.isDark, background, textPrimary) {
        GlassColors(
            isDark = targetColors.isDark,
            background = background,
            secondaryBackground = secondaryBackground,
            surface = surface,
            elevatedSurface = elevatedSurface,
            glassCardBackground = glassCardBackground,
            glassCardSubtle = glassCardSubtle,
            border = border,
            borderHighlight = borderHighlight,
            borderMaroon = borderMaroon,
            primaryAccent = primaryAccent,
            secondaryAccent = secondaryAccent,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            textMuted = textMuted,
            specularHighlight = specularHighlight
        )
    }
}

/**
 * Modifier extension to render a premium Liquid Glass / Frosted Glass container:
 * - Rounded shape clipping.
 * - Translucent surface background with optional subtle gradient.
 * - Low-opacity glass border.
 * - Inner specular reflection highlight line at the top.
 */
fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    showSpecularHighlight: Boolean = true
): Modifier = composed {
    val glass = LocalGlassColors.current
    val actualBg = backgroundColor ?: glass.glassCardBackground
    val actualBorder = borderColor ?: glass.border
    val specular = glass.specularHighlight

    this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    actualBg,
                    actualBg.copy(alpha = (actualBg.alpha * 0.92f).coerceIn(0f, 1f))
                )
            )
        )
        .border(BorderStroke(borderWidth, actualBorder), shape)
        .then(
            if (showSpecularHighlight) {
                Modifier.drawWithContent {
                    drawContent()
                    // Draw a subtle 1px specular reflection highlight at the top edge of the glass container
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
                }
            } else Modifier
        )
}
