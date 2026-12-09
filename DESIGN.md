# Nyxastrix UI/UX Design

## Design philosophy

Nyxastrix uses a cyberpunk tactical identity built around charcoal surfaces, crimson accents, silver typography, glass-like panels, glitch effects, and a persistent particle environment. The implemented system is named Liquid Glass and is localized in the Compose theme package.

Related documentation: [README](README.md) · [Architecture](ARCHITECTURE.md) · [User flow](USER_FLOW.md) · [Acceptance criteria](ACCEPTANCE_CRITERIA.md).

## Colour palette

| Role | Palette | Verified source |
|---|---|---|
| Charcoal background | `#242424` | `LiquidGlass.kt` / theme tests |
| Dark maroon border | `#3B0A16` | Theme palette |
| Primary red text/accent | `#FF3B45` | Theme palette |
| Secondary red | `#FF6B74` | Theme palette |
| Porcelain/light text | `#FAF8F8` | Theme palette |
| Silver/gold documentation | `#C0C0C0`, `#C9A227`, `#D4AF77` | README banner and architecture identity |

Light and dark modes use semantic `GlassColors` bundles. Theme transitions animate semantic color values.

## Typography

| Font | Usage | Resource |
|---|---|---|
| Orbitron | Headlines and tactical branding | `app/src/main/res/font/orbitron.ttf` |
| Share Tech Mono | HUD labels and technical content | `app/src/main/res/font/share_tech_mono.ttf` |
| Rubik Glitch | Glitch/tactical display accents | `app/src/main/res/font/rubik_glitch.ttf` |

The repository includes these fonts, but the complete rendered usage should be considered implementation evidence rather than an externally audited visual specification.

## Layout system

- The app uses sensor-landscape activities.
- Screens use Compose `fillMaxSize`, edge-to-edge layout, status/navigation padding, rows/columns, cards, scroll states, and spacing measured in `dp`.
- The main hub is vertically scrollable.
- The tactical grid engine supports responsive dimensions from 3×3 through 8×8, although the normal UI initialization is 5×5.
- Unit tests cover 4×4 and 6×6 matrices.

## Components

Verified reusable component areas include:

- `NyxComponents.kt`
- `LiquidGlassComponents.kt`
- `TacticalGrid.kt`
- `TacticalPuzzleHud.kt`
- `HackingTerminal.kt`
- `ClueLog.kt`
- `TypewriterText.kt`
- `AnimatedGameTutorial.kt`
- `SpaceParticleBackground.kt`
- Glitch overlays and CRT shader overlays

## Navigation and layouts

`NyxScreen` defines onboarding, main hub, campaign map, mission briefing, evidence board, puzzle, decisions, results, quick operations, daily challenge, hacking terminal, agent, skills, inventory, achievements, leaderboard, and settings.

The main hub is the central navigation surface. Campaign and operation flows use forward/back transitions and animated `AnimatedContent`.

## Responsive behaviour

Both activities request `sensorLandscape`. The app is not verified to provide a portrait experience. There is no committed screenshot matrix or tablet-specific layout test. The actual behaviour for API 24–36 screen sizes should therefore be considered unverified at the product level.

## Interaction patterns

- Sliders and controls for signal alignment
- Selectable packet nodes
- Digit sequence memory input
- Cipher text input
- Terminal command input
- Rotating conduit tiles and stream tracing
- Tactical grid cell selection, probing, scanning, forensic analysis, hazard disarming, and firewall bypass
- Haptics and generated PCM/synthesized audio

## Animations

Settings control interface animations, screen transitions, and animation intensity. Supported intensity values are reduced, balanced, and expressive. Glitch overlays may be disabled; reduced motion disables overlay movement and Expressive/Balanced transitions may be bypassed.

## Accessibility

Implemented dependencies include Compose test and accessibility-adjacent display controls, but there is no verified accessibility audit. Available appearance settings include:

- theme mode
- interface animations
- screen transitions
- glitch overlay
- compact density
- haptic feedback
- reduced motion
- high contrast
- text size

No formal TalkBack, minimum-target, contrast, or keyboard-navigation test suite is committed.

## Visual assets

Verified:

- Launcher artwork under `app/src/main/res/mipmap-*`
- Font resources under `app/src/main/res/font/`
- Documentation banner: [project-banner.svg](assets/documentation/project-banner.svg)
- Architecture visual: [architecture.svg](assets/documentation/diagrams/architecture.svg)

No gameplay screenshot or visual regression asset set is present.

## Known UI/UX limitations

- Portrait behavior is intentionally overridden and not a supported layout.
- No screenshot-based UI acceptance suite is present.
- Remote content or localization is not implemented.
- Accessibility behavior is unverified.
- “Liquid Glass” blur behavior may depend on Android API and Compose drawing support.
