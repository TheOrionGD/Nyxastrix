package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ============================================================================
 * CHARCOAL CRIMSON DESIGN SYSTEM — FOUNDATIONAL DESIGN TOKENS
 *
 * Strict Tri-Color Foundation:
 * - Charcoal (#242424)
 * - Crimson Red (#FF3B45 in Dark / #D92335 in Light)
 * - Dark Maroon (#3B0A16 in Dark / #E8C9CE in Light)
 *
 * Supports two complete, highly polished themes:
 * 1. DARK THEME  — CHARCOAL CRIMSON
 * 2. LIGHT THEME — PORCELAIN CRIMSON
 * ============================================================================
 */

// ============================================================================
// 1. CANONICAL DARK MODE DESIGN TOKENS (CHARCOAL CRIMSON)
// ============================================================================
val GlassPrimaryBackgroundDark = Color(0xFF242424)       // Charcoal (#242424)
val GlassSecondaryBackgroundDark = Color(0xFF1E1E1E)     // Deep charcoal (#1E1E1E)
val GlassCharcoalSurfaceDark = Color(0xFF242424)         // Charcoal surface (#242424)
val GlassCharcoalElevatedDark = Color(0xFF2C2C2C)        // Elevated charcoal panel (#2C2C2C)
val GlassInputBackgroundDark = Color(0xFF1E1E1E)         // Input background (#1E1E1E)
val GlassDividerDark = Color(0xFF3B0A16)                 // Dark maroon divider (#3B0A16)

val GlassPrimaryAccentDark = Color(0xFFFF3B45)           // Primary accent (#FF3B45)
val GlassSecondaryAccentDark = Color(0xFFFF6B74)         // Secondary accent (#FF6B74)
val GlassMutedAccentDark = Color(0xFFD43A44)             // Muted accent (#D43A44)
val GlassDisabledAccentDark = Color(0xFF7A2027)          // Disabled accent (#7A2027)
val GlassBorderDark = Color(0xFF3B0A16)                  // Border (#3B0A16)

val GlassPrimaryTextDark = Color(0xFFFF3B45)             // Primary text (#FF3B45)
val GlassSecondaryTextDark = Color(0xFFFF6B74)           // Secondary text (#FF6B74)
val GlassMutedTextDark = Color(0xFFD43A44)               // Muted text (#D43A44)
val GlassDisabledTextDark = Color(0xFF7A2027)            // Disabled text (#7A2027)
val GlassButtonTextDark = Color(0xFF242424)              // Button text on red (#242424)

val GlassParticleDark = Color(0xFFFFFFFF)                // Particle color (#FFFFFF)
val GlassSecondaryParticleDark = Color(0xFFF5F5F5)       // Secondary particle (#F5F5F5)

// Glass tokens (Dark)
val GlassPrimaryGlassDark = Color(0xD9242424)            // Primary glass (#D9242424)
val GlassSubtleGlassDark = Color(0xAA242424)             // Subtle glass (#AA242424)
val GlassGlassBorderDark = Color(0xFF3B0A16)             // Glass border (#FF3B0A16)
val GlassActiveGlassBorderDark = Color(0x99FF3B45)       // Active glass border (#99FF3B45)
val GlassSpecularHighlightDark = Color(0x403B0A16)       // Specular highlight (#403B0A16)
val GlassRedAmbientGlowDark = Color(0x33FF3B45)          // Red ambient glow (#33FF3B45)

// ============================================================================
// 2. CANONICAL LIGHT MODE DESIGN TOKENS (PORCELAIN CRIMSON)
// ============================================================================
val GlassPrimaryBackgroundLight = Color(0xFFFAF8F8)      // Porcelain background (#FAF8F8)
val GlassSecondaryBackgroundLight = Color(0xFFF2EEEE)    // Secondary background (#F2EEEE)
val GlassCharcoalSurfaceLight = Color(0xFFFFFFFF)        // Primary surface (#FFFFFF)
val GlassCharcoalElevatedLight = Color(0xFFFFFFFF)       // Elevated surface (#FFFFFF)
val GlassInputBackgroundLight = Color(0xFFF5F0F0)        // Input background (#F5F0F0)
val GlassDividerLight = Color(0xFFEADDE0)                // Divider (#EADDE0)

val GlassPrimaryAccentLight = Color(0xFFD92335)          // Primary accent (#D92335)
val GlassSecondaryAccentLight = Color(0xFFE74756)        // Secondary accent (#E74756)
val GlassMutedAccentLight = Color(0xFFB84A56)            // Muted accent (#B84A56)
val GlassDisabledAccentLight = Color(0xFFC99BA0)         // Disabled accent (#C99BA0)
val GlassBorderLight = Color(0xFFE8C9CE)                 // Border (#E8C9CE)

val GlassPrimaryTextLight = Color(0xFF8F1425)            // Primary text (#8F1425)
val GlassSecondaryTextLight = Color(0xFF6F4248)          // Secondary text (#6F4248)
val GlassMutedTextLight = Color(0xFF927A7D)              // Muted text (#927A7D)
val GlassDisabledTextLight = Color(0xFFBBAEB0)           // Disabled text (#BBAEB0)
val GlassButtonTextLight = Color(0xFFFFFFFF)             // Button text (#FFFFFF)

val GlassParticleLight = Color(0xFFB91D35)               // Particle color (#B91D35)
val GlassSecondaryParticleLight = Color(0xFFD9A0A7)      // Secondary particle (#D9A0A7)

// Glass tokens (Light)
val GlassPrimaryGlassLight = Color(0xC7FFFFFF)           // rgba(255,255,255,0.78)
val GlassSubtleGlassLight = Color(0x8CFFFFFF)            // rgba(255,255,255,0.55)
val GlassGlassBorderLight = Color(0x1F3B0A16)            // rgba(59,10,22,0.12)
val GlassActiveGlassBorderLight = Color(0x8CD92335)      // rgba(217,35,53,0.55)
val GlassSpecularHighlightLight = Color(0xD9FFFFFF)      // rgba(255,255,255,0.85)
val GlassRedAmbientGlowLight = Color(0x14D92335)         // rgba(217,35,53,0.08)

// ============================================================================
// 3. STATIC TOKENS & ALIASES (FULL COMPATIBILITY ACROSS COMPOSABLE & NON-COMPOSABLE USAGE)
// ============================================================================
val GlassDeepMaroon = GlassBorderDark
val GlassDeepMaroonBright = Color(0xFF5A1224)
val GlassPrimaryRed = GlassPrimaryAccentDark
val GlassSecondaryRed = GlassSecondaryAccentDark
val GlassRedGlow = GlassRedAmbientGlowDark
val GlassMaroonGlow = GlassSpecularHighlightDark
val GlassSpecularHighlight = GlassSpecularHighlightDark
val GlassBorderMaroon = GlassBorderDark
val GlassBorderRedHighlight = GlassActiveGlassBorderDark
val GlassSurfaceDark = GlassPrimaryGlassDark
val GlassSurfaceDarkSubtle = GlassSubtleGlassDark
val GlassSurfaceLight = GlassPrimaryGlassLight
val GlassSurfaceLightSubtle = GlassSubtleGlassLight

val GlassTextPrimaryDark = GlassPrimaryTextDark
val GlassTextSecondaryDark = GlassSecondaryTextDark
val GlassTextMutedDark = GlassMutedTextDark
val GlassTextDisabledDark = GlassDisabledTextDark
val GlassTextPrimaryLight = GlassPrimaryTextLight
val GlassTextSecondaryLight = GlassSecondaryTextLight
val GlassTextMutedLight = GlassMutedTextLight
val GlassTextDisabledLight = GlassDisabledTextLight

val ColorCharcoal = GlassPrimaryBackgroundDark
val ColorCharcoalSurface = GlassCharcoalSurfaceDark
val ColorCharcoalElevated = GlassCharcoalElevatedDark
val ColorCharcoalContainer = GlassSecondaryBackgroundDark

val ColorDarkMaroon = GlassBorderDark
val ColorDarkMaroonSubtle = GlassBorderDark
val ColorDarkMaroonHighlight = GlassDeepMaroonBright
val ColorDarkMaroonGlow = GlassSpecularHighlightDark

val ColorRedTextPrimary = GlassPrimaryAccentDark
val ColorRedTextSecondary = GlassSecondaryAccentDark
val ColorRedTextMuted = GlassMutedAccentDark
val ColorRedTextDisabled = GlassDisabledAccentDark

val ColorNeonRed = GlassPrimaryAccentDark
val ColorNeonRedBright = GlassSecondaryAccentDark
val ColorNeonRedDim = GlassMutedAccentDark
val ColorNeonRedContainer = GlassBorderDark
val ColorNeonRedGlow = GlassRedAmbientGlowDark

val ColorCrimsonRed = GlassPrimaryAccentDark
val ColorCrimsonRedBright = GlassSecondaryAccentDark
val ColorCrimsonRedDim = GlassMutedAccentDark
val ColorCrimsonRedContainer = GlassBorderDark
val ColorCrimsonRedGlow = GlassRedAmbientGlowDark

val ColorVoidBlack = GlassPrimaryBackgroundDark
val ColorDarkSlate = GlassCharcoalSurfaceDark
val ColorDarkSlateElevated = GlassCharcoalElevatedDark
val ColorDarkSlateContainer = GlassSecondaryBackgroundDark
val ColorDarkSlateBorder = GlassBorderDark
val ColorDarkSlateBorderHighlight = GlassActiveGlassBorderDark

val ColorNeonCyan = GlassPrimaryAccentDark
val ColorNeonCyanBright = GlassSecondaryAccentDark
val ColorNeonCyanDim = GlassMutedAccentDark
val ColorNeonCyanDark = GlassCharcoalSurfaceDark
val ColorNeonCyanGlow = GlassRedAmbientGlowDark

val ColorNeonGreen = GlassPrimaryAccentDark
val ColorNeonGreenBright = GlassSecondaryAccentDark
val ColorNeonGreenDim = GlassMutedAccentDark
val ColorNeonGreenContainer = GlassBorderDark
val ColorNeonGreenGlow = GlassRedAmbientGlowDark
val ColorNeonAcidGreen = GlassSecondaryAccentDark

val ColorCyberTeal = GlassMutedAccentDark
val ColorCyberTealBright = GlassSecondaryAccentDark
val ColorCyberTealDim = GlassBorderDark
val ColorCyberTealContainer = GlassBorderDark
val ColorCyberTealGlow = GlassRedAmbientGlowDark

val ColorDeepPurpleDarkest = GlassSecondaryBackgroundDark
val ColorDeepPurpleVoid = GlassCharcoalSurfaceDark
val ColorDeepPurpleSurface = GlassCharcoalSurfaceDark
val ColorDeepPurpleElevated = GlassCharcoalElevatedDark
val ColorDeepPurpleContainer = GlassSecondaryBackgroundDark
val ColorDeepPurpleBorder = GlassBorderDark
val ColorDeepPurpleHighlight = GlassActiveGlassBorderDark

val ColorPurplePrimary = GlassPrimaryAccentDark
val ColorPurpleBright = GlassSecondaryAccentDark
val ColorPurpleDeep = GlassDeepMaroonBright

val ColorTextPrimary = GlassPrimaryTextDark
val ColorTextSecondary = GlassSecondaryTextDark
val ColorTextMuted = GlassMutedTextDark
val ColorTextDisabled = GlassDisabledTextDark

val ColorBackground = GlassPrimaryBackgroundDark
val ColorSurface = GlassCharcoalSurfaceDark
val ColorElevatedSurface = GlassCharcoalElevatedDark
val ColorBorder = GlassBorderDark
val ColorPrimary = GlassPrimaryAccentDark
val ColorPrimaryBright = GlassSecondaryAccentDark
val ColorSuccess = GlassPrimaryAccentDark
val ColorWarning = GlassSecondaryAccentDark
val ColorWarningOrange = GlassSecondaryAccentDark
val ColorDanger = GlassPrimaryAccentDark
val ColorCyberDanger = GlassPrimaryAccentDark

val ColorCoolGray = GlassSecondaryTextDark
val ColorCoolGrayLight = GlassSecondaryTextDark
val ColorCoolGrayMuted = GlassMutedTextDark
val ColorCoolGrayDisabled = GlassDisabledTextDark

val ColorOffWhite = GlassPrimaryTextDark
val ColorAshGrey = GlassPrimaryTextDark
val ColorAshGreyLight = GlassPrimaryTextDark
val ColorAshGreyDark = GlassSecondaryTextDark

val ColorMutedTeal = GlassMutedAccentDark
val ColorMutedTealBright = GlassSecondaryAccentDark
val ColorMutedTealDim = GlassBorderDark
val ColorMutedTealGlow = GlassRedAmbientGlowDark

val ColorDeepTeal = GlassCharcoalElevatedDark
val ColorDeepTealLight = GlassSecondaryAccentDark
val ColorDeepTealDark = GlassCharcoalSurfaceDark

val ColorDarkSlateGrey = GlassCharcoalSurfaceDark
val ColorDarkSlateGreyLight = GlassCharcoalElevatedDark
val ColorDarkSlateGreyDark = GlassPrimaryBackgroundDark

val ColorCharcoalBlue = GlassPrimaryBackgroundDark
val ColorCharcoalBlueDarkest = GlassSecondaryBackgroundDark
val ColorCharcoalBlueVoid = GlassPrimaryBackgroundDark
val ColorCharcoalBlueElevated = GlassCharcoalElevatedDark

val RarityCommon = GlassSecondaryTextDark
val RarityUncommon = GlassMutedAccentDark
val RarityRare = GlassSecondaryAccentDark
val RarityEpic = GlassPrimaryAccentDark
val RarityLegendary = GlassPrimaryAccentDark
