package com.example.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * ============================================================================
 * STRICT TRI-COLOR SYSTEM: CHARCOAL / RED / DARK MAROON
 *
 * Core Color System:
 * - Background — Charcoal:             #242424
 * - Text — Red:                        #FF3B45
 * - Borders & Particle effect — Maroon: #3B0A16
 *
 * Hierarchy & Readability Red Tints:
 * - Primary Text:                      #FF3B45
 * - Secondary / Subtitles:             #FF6B74
 * - Muted Metadata:                    #D43A44
 * - Disabled:                          #7A2027
 * ============================================================================
 */

// --- Canonical Dark Mode Design Tokens ---
val GlassPrimaryBackgroundDark = Color(0xFF242424)       // Charcoal (#242424)
val GlassSecondaryBackgroundDark = Color(0xFF1E1E1E)     // Deep charcoal (#1E1E1E)
val GlassCharcoalSurfaceDark = Color(0xFF242424)         // Charcoal surface (#242424)
val GlassCharcoalElevatedDark = Color(0xFF2C2C2C)        // Elevated charcoal panel (#2C2C2C)

// --- Canonical Light Mode Design Tokens (Preserving Charcoal/Red/Maroon Identity) ---
val GlassPrimaryBackgroundLight = Color(0xFF2A2A2A)      // Adjusted charcoal background
val GlassSecondaryBackgroundLight = Color(0xFF222222)    // Secondary charcoal
val GlassCharcoalSurfaceLight = Color(0xFF303030)        // Softened charcoal surface
val GlassCharcoalElevatedLight = Color(0xFF383838)       // Elevated charcoal

// --- Signature Accents (Strict Red & Dark Maroon) ---
val GlassDeepMaroon = Color(0xFF3B0A16)                  // Dark Maroon (#3B0A16)
val GlassDeepMaroonBright = Color(0xFF5A1224)            // Lifted dark maroon highlight
val GlassPrimaryRed = Color(0xFFFF3B45)                  // Primary red (#FF3B45)
val GlassSecondaryRed = Color(0xFFFF6B74)                // High-contrast readable red (#FF6B74)
val GlassRedGlow = Color(0x33FF3B45)                     // Restrained red ambient glow
val GlassMaroonGlow = Color(0x403B0A16)                  // Deep maroon ambient shadow

// --- Frosted Glass Surface Overlays ---
val GlassSurfaceDark = Color(0xD9242424)                 // Translucent charcoal surface (85% alpha)
val GlassSurfaceDarkSubtle = Color(0xAA242424)           // Secondary dark translucent charcoal
val GlassSurfaceLight = Color(0xD92A2A2A)                // Translucent adjusted charcoal
val GlassSurfaceLightSubtle = Color(0xAA2A2A2A)

// --- Glass Borders & Edge Highlights (Dark Maroon #3B0A16) ---
val GlassBorderDark = Color(0xFF3B0A16)                  // Dark maroon glass border (#3B0A16)
val GlassBorderMaroon = Color(0xFF3B0A16)                // Dark maroon border (#3B0A16)
val GlassBorderLight = Color(0xFF3B0A16)                 // Dark maroon border (#3B0A16)
val GlassBorderRedHighlight = Color(0x99FF3B45)          // Active red border highlight
val GlassSpecularHighlight = Color(0x403B0A16)           // Maroon specular edge line

// --- Typography Tokens (Strict Red Hierarchy on Charcoal) ---
val GlassTextPrimaryDark = Color(0xFFFF3B45)             // Primary red text (#FF3B45)
val GlassTextSecondaryDark = Color(0xFFFF6B74)           // High-contrast readable red (#FF6B74)
val GlassTextMutedDark = Color(0xFFD43A44)               // Muted red metadata (#D43A44)
val GlassTextDisabledDark = Color(0xFF7A2027)            // Disabled red text (#7A2027)

val GlassTextPrimaryLight = Color(0xFFFF3B45)            // Red text in light mode (#FF3B45)
val GlassTextSecondaryLight = Color(0xFFFF6B74)          // Red secondary text in light mode (#FF6B74)
val GlassTextMutedLight = Color(0xFFD43A44)              // Muted red metadata
val GlassTextDisabledLight = Color(0xFF7A2027)           // Disabled red text

// ============================================================================
// SYSTEM BRIDGES & COMPATIBILITY ALIASES
// Ensures all existing screens, viewmodels, and tests continue to work flawlessly.
// ============================================================================
val ColorCharcoal = GlassPrimaryBackgroundDark
val ColorCharcoalSurface = GlassCharcoalSurfaceDark
val ColorCharcoalElevated = GlassCharcoalElevatedDark
val ColorCharcoalContainer = GlassSecondaryBackgroundDark

val ColorDarkMaroon = GlassDeepMaroon
val ColorDarkMaroonSubtle = GlassDeepMaroon
val ColorDarkMaroonHighlight = GlassDeepMaroonBright
val ColorDarkMaroonGlow = GlassMaroonGlow

val ColorRedTextPrimary = GlassPrimaryRed
val ColorRedTextSecondary = GlassSecondaryRed
val ColorRedTextMuted = GlassTextSecondaryDark
val ColorRedTextDisabled = GlassTextDisabledDark

val ColorNeonRed = GlassPrimaryRed
val ColorNeonRedBright = GlassSecondaryRed
val ColorNeonRedDim = GlassDeepMaroonBright
val ColorNeonRedContainer = GlassDeepMaroon
val ColorNeonRedGlow = GlassRedGlow

val ColorCrimsonRed = GlassPrimaryRed
val ColorCrimsonRedBright = GlassSecondaryRed
val ColorCrimsonRedDim = GlassDeepMaroon
val ColorCrimsonRedContainer = GlassDeepMaroon
val ColorCrimsonRedGlow = GlassRedGlow

val ColorVoidBlack = GlassPrimaryBackgroundDark
val ColorDarkSlate = GlassCharcoalSurfaceDark
val ColorDarkSlateElevated = GlassCharcoalElevatedDark
val ColorDarkSlateContainer = GlassSecondaryBackgroundDark
val ColorDarkSlateBorder = GlassBorderDark
val ColorDarkSlateBorderHighlight = GlassBorderRedHighlight

val ColorNeonGreen = GlassPrimaryRed
val ColorNeonGreenBright = GlassSecondaryRed
val ColorNeonGreenDim = GlassDeepMaroonBright
val ColorNeonGreenContainer = GlassDeepMaroon
val ColorNeonGreenGlow = GlassRedGlow

val ColorCyberTeal = GlassDeepMaroonBright
val ColorCyberTealBright = GlassSecondaryRed
val ColorCyberTealDim = GlassDeepMaroon
val ColorCyberTealContainer = GlassDeepMaroon
val ColorCyberTealGlow = GlassMaroonGlow

val ColorCoolGray = GlassTextSecondaryDark
val ColorCoolGrayLight = GlassTextSecondaryDark
val ColorCoolGrayMuted = GlassTextMutedDark
val ColorCoolGrayDisabled = GlassTextDisabledDark

val ColorOffWhite = GlassTextPrimaryDark

val ColorAshGrey = GlassTextPrimaryDark
val ColorAshGreyLight = GlassTextPrimaryDark
val ColorAshGreyDark = GlassTextSecondaryDark

val ColorMutedTeal = GlassDeepMaroonBright
val ColorMutedTealBright = GlassSecondaryRed
val ColorMutedTealDim = GlassDeepMaroon
val ColorMutedTealGlow = GlassMaroonGlow

val ColorDeepTeal = GlassCharcoalElevatedDark
val ColorDeepTealLight = GlassDeepMaroonBright
val ColorDeepTealDark = GlassCharcoalSurfaceDark

val ColorDarkSlateGrey = GlassCharcoalSurfaceDark
val ColorDarkSlateGreyLight = GlassCharcoalElevatedDark
val ColorDarkSlateGreyDark = GlassPrimaryBackgroundDark

val ColorCharcoalBlue = GlassPrimaryBackgroundDark
val ColorCharcoalBlueDarkest = GlassPrimaryBackgroundDark
val ColorCharcoalBlueVoid = GlassPrimaryBackgroundDark
val ColorCharcoalBlueElevated = GlassCharcoalSurfaceDark

// ============================================================================
// ITEM RARITY TOKENS
// ============================================================================
val RarityCommon = GlassTextSecondaryDark
val RarityUncommon = GlassDeepMaroonBright
val RarityRare = GlassSecondaryRed
val RarityEpic = GlassPrimaryRed
val RarityLegendary = GlassPrimaryRed
