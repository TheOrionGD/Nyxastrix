<table align="center" width="100%">
  <tr>
    <td align="center" style="border: 2px solid #C9A227; padding: 28px; background-color: #414A4C;">
      <h1 align="center"><strong>Nyxastrix</strong></h1>
      <p align="center">
        <em>Cyberpunk tactical puzzle and investigation game — think, adapt, survive.</em>
      </p>
    </td>
  </tr>
</table>

<p align="center">
  <img src="assets/documentation/project-banner.svg" alt="Nyxastrix — Project Banner" width="100%" />
</p>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-C9A227?style=flat-square" alt="License"></a>
  <img src="https://img.shields.io/badge/Status-Implemented%20Beta-C0C0C0?style=flat-square" alt="Status">
  <img src="https://img.shields.io/badge/Built%20With-Kotlin%20%2B%20Jetpack%20Compose-D4AF77?style=flat-square" alt="Technology">
</p>

<p align="center">
  <strong>A native Android landscape game combining campaign progression, tactical investigation grids, signal puzzles, routing puzzles, memory challenges, ciphers, terminal commands, and liquid-glass cyberpunk presentation.</strong>
</p>

---

## 1. Project Title and Tagline

### Nyxastrix

Nyxastrix is a native Android tactical puzzle and investigation game. It presents an operative as an agent investigating compromised sectors, routing packets through hostile networks, decrypting transmissions, analyzing clues, and completing terminal and hacking challenges. The repository implements the player-facing experience in Kotlin and Jetpack Compose, with local persistence, generated puzzle content, progression, scoring, achievements, inventory, skills, and campaign state.

**Tagline:** Think. Adapt. Survive.

| Project information | Details |
|---|---|
| Project name | Nyxastrix |
| Project category | Native mobile game |
| Primary domain | Cyberpunk tactical puzzles and investigations |
| Development status | Implemented beta; core systems present, no production deployment configured |
| Primary language | Kotlin |
| Main framework | Android + Jetpack Compose |
| Repository | https://github.com/TheOrionGD/Nyxastrix |
| License | MIT |

### Documentation map

- [Product requirements](PRD.md)
- [Design and UI/UX](DESIGN.md)
- [Technology stack](TECH_STACK.md)
- [Development tasks](TASK.md)
- [System architecture](ARCHITECTURE.md)
- [Database schema](DATABASE_SCHEMA.md)
- [API documentation](API_DOCUMENTATION.md)
- [User flows](USER_FLOW.md)
- [Acceptance criteria](ACCEPTANCE_CRITERIA.md)
- [Environment template](.env.example)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)
- [Changelog](CHANGELOG.md)

### Project identity

Nyxastrix distinguishes itself through a coordinated set of systems: a Compose-based landscape interface, a five-chapter campaign, six puzzle types, a room/database-backed campaign and profile, DataStore-backed settings and tactical state, animated navigation, haptic/audio feedback, notifications, lifecycle interruption handling, and a cyberpunk Liquid Glass design system.

The primary objective is to provide a complete local single-player game loop from onboarding through missions, rewards, inventory, progression, and repeated daily or quick operations. It is intended for Android users who enjoy tactical puzzle mechanics, with a default sensor-landscape orientation.

The repository represents a **native Android mobile application**. It does not expose a web frontend or remote game server.

### Project objectives

1. Deliver a responsive cyberpunk investigation interface on supported Android devices.
2. Combine campaign missions with varied deterministic and randomized puzzle mechanics.
3. Persist player identity, mission results, inventory, skills, achievements, settings, and statistics locally.
4. Reward accurate, rapid play through XP, credits, scores, ranks, streaks, and unlock progression.

---

## 2. Visual Showcase

### Primary application preview

![Primary application preview](app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp)

*Figure 1: The verified Nyxastrix launcher artwork. Gameplay screenshots are not currently stored in the repository.*

### Additional visual references

| Preview | Description |
|---|---|
| ![Launcher icon](app/src/main/res/mipmap-xxhdpi/ic_launcher.webp) | Standard Android launcher icon |
| ![Round launcher icon](app/src/main/res/mipmap-xxhdpi/ic_launcher_round.webp) | Round launcher variant |
| ![Banner asset](assets/documentation/project-banner.svg) | Original repository documentation banner derived from the project identity |

### Architecture preview

![System architecture](assets/documentation/diagrams/architecture.svg)

*Figure 2: Verified architectural boundaries between Compose UI, ViewModels, repositories, engines, Room, and DataStore.*

### Visual asset information

- Main interface: Charcoal/crimson Liquid Glass surfaces with a persistent space-particle environment.
- Navigation: Animated Compose screen transitions, landscape layout, back navigation, and a hub-based module selection flow.
- Primary workflow: Onboarding → main hub → campaign or operations → puzzle or investigation → result → rewards and progression.
- Responsive behavior: The app forces sensor landscape in `SplashActivity` and `MainActivity`; core grid engines support 4×4 through 6×6 matrices.
- Design characteristics: Semi-transparent surfaces, dark/light appearance modes, neon crimson accents, Orbitron, Share Tech Mono, and Rubik Glitch fonts.

> No gameplay screenshot assets are included; the README therefore avoids presenting launcher artwork or diagrams as gameplay captures.

---

## 3. About the Project

### Project overview

Nyxastrix implements a local single-player Android game around tactical infiltration operations. It combines campaign narrative with small independent puzzle systems and persistent progression. The codebase is divided into UI, domain models, data/content, persistence, puzzle engines, lifecycle services, feedback systems, and AI-style local text assistance.

The repository contains 80 Kotlin source files under the application module, including campaign screens, puzzle components, navigation, ViewModels, Room entities/DAOs, DataStore preferences, and tests.

### Problem statement

The project addresses the problem of building a cohesive mobile puzzle game that combines many interaction types without relying on a remote backend. It needs to manage mission narrative, varied puzzles, replayable daily operations, state persistence, feedback, and responsive presentation within a single Android package.

### Proposed solution

The solution separates presentation from state and rules:

- Compose components and screens present the player interface.
- ViewModels coordinate mission, campaign, puzzle, and persistent game state.
- `GameRepository` manages Room-backed campaign/player data.
- `DataStoreManager` and preference stores persist tactical and appearance state.
- Puzzle engines generate and evaluate signal, route, memory, cipher, terminal, grid, and hacking-tile operations.
- Feedback managers provide haptics and generated audio; lifecycle and notification services handle mobile behavior.

### Target audience

| Audience | Requirement | Relevant functionality |
|---|---|---|
| Casual puzzle players | Short, varied interactive challenges | Quick Ops, daily challenge, memory, cipher, and signal puzzles |
| Tactical game players | Mission progression and consequences | Campaign chapters, threat levels, scoring, decisions, evidence |
| Android developers | A Compose/Kotlin reference implementation | ViewModels, Room, DataStore, custom engines, testing |
| Cyberpunk enthusiasts | Cohesive visual identity | Liquid Glass theme, glitch effects, particle environment, tactical HUD |

### Project scope

**Included in the current implementation**

- Onboarding and agent profile creation
- Campaign map, mission briefings, evidence board, decisions, and mission results
- Signal, packet route, memory breach, cipher lab, terminal, tactical grid, and conduit hacking puzzles
- Room/SQLite persistence and DataStore persistence
- Inventory, skills, achievements, settings, leaderboard state, streaks, XP, and credits

**Partially implemented**

- AI assistance is locally scripted and deterministic; it does not call Gemini or another remote model.
- Analytics is implemented as a local event abstraction, not as a connected analytics SDK.
- Leaderboard state is implemented locally without a remote multiplayer or ranking service.

**Outside the current implementation**

- Online account authentication and cloud save
- Multiplayer or remote matchmaking
- A production server, API backend, or managed analytics deployment
- Verified store/distribution deployment automation

### Current implementation status

The repository contains substantial implemented game systems and unit tests. It is suitable for local development and Android testing, but the remaining verification level is best described as beta: no wrapper script is committed, no screenshot capture or CI workflow is present, and no remote production services are configured.

---

## 4. Why This Project Matters

### Practical problem

Nyxastrix demonstrates how to build a feature-rich mobile game with Android-native state management without making the game dependent on a server. It keeps gameplay, progression, and preferences available on the device.

### Existing challenges

1. **State coordination:** The game maintains both Room entities and DataStore preferences, requiring clear ownership and synchronization.
2. **Interaction variety:** Mission types must share scoring and progression while preserving distinct puzzle rules.
3. **Mobile interruption:** A puzzle or timer should pause safely when the application leaves the foreground.

### Project approach

The implementation uses MVVM/ViewModel state, coroutine flows, local databases/preferences, and pure or StateFlow-based puzzle engines. Compose centralizes UI and reactive state. Lifecycle and preloading components cover startup and foreground/background transitions.

### Expected benefits

| Area | Expected benefit | Implementation evidence |
|---|---|---|
| Player progression | Persistent rewards and unlocks | `GameRepository`, `ProgressionEngine`, Room entities |
| Puzzle diversity | Reusable gameplay loop across different mechanics | `PuzzleEngine`, `TacticalGridPuzzleEngine`, hacking components |
| Resilience | State survives normal restarts | Room fallback database and DataStore preference flows |
| Mobile experience | Haptics, audio, notifications, and interrupted-state handling | Engine feedback managers and lifecycle observer |

### Limitations and practical considerations

Nyxastrix is a local application; progress is not synchronised across devices. Release signing depends on environment variables and a keystore not included in the repository. The “AI” module is a scripted local assistant. Remote API metadata exists in project configuration context, but no remote AI integration is implemented in the Kotlin sources.

---

## 5. Key Features

### Feature 01 — Campaign and mission flow

**Purpose:** Provide narrative progression and replayable tactical objectives.

**Description:** Five campaign chapters organize missions with threat levels, time limits, rewards, objectives, evidence, and boss operations.

**How it works:**
1. The player completes onboarding and opens the campaign map.
2. `CampaignViewModel` selects missions and loads context-specific tactical intel.
3. Mission progress, evidence, decisions, and results are recorded through `GameRepository`.

**Technical implementation:** `GameContent`, `CampaignViewModel`, campaign Compose screens, Room mission/evidence DAOs.

**User benefit:** Clear objectives and persistent progression across a structured operation narrative.

**Implementation status:** Implemented and locally verified in source; chapter unlock behavior depends on mission records.

### Feature 02 — Signal, route, memory, cipher, and terminal puzzles

**Purpose:** Provide varied mission interactions.

**Description:** `PuzzleViewModel` generates and manages signal alignment, packet routing, memory sequences, ROT/cipher inputs, and command terminal challenges.

**How it works:**
1. A mission or operation selects a `PuzzleType` and threat level.
2. `PuzzleEngine` generates configuration and solution constraints.
3. Puzzle actions update StateFlows and eventually calculate score, XP, and credits.

**Technical implementation:** `PuzzleEngine`, `PuzzleViewModel`, `PuzzleScreen`, `ScoringEngine`.

**User benefit:** Each mission presents a distinct mechanic rather than repeating one interaction.

**Implementation status:** Implemented and partially covered by unit tests.

### Feature 03 — Tactical grid investigation

**Purpose:** Support clue discovery, radar scanning, forensic solving, hazard handling, and grid actions.

**Description:** A 3×3-to-8×8 StateFlow grid engine places clue nodes, hazards, relays, and gateway elements, then calculates signal proximity.

**How it works:**
1. The grid is initialized with mission clues and difficulty.
2. The player probes, scans, analyzes, disarms, or bypasses cells.
3. Action points reset each turn and the investigation completes when clues are solved.

**Technical implementation:** `TacticalGridPuzzleEngine`, `TacticalGrid`, `GameStateViewModel`.

**User benefit:** Adds spatial investigation and turn/resource management to the campaign loop.

**Implementation status:** Implemented and directly covered by `TacticalGridPuzzleEngineTest`.

### Feature 04 — Hacking conduit terminal

**Purpose:** Connect data streams through rotating conduit tiles.

**Description:** The hacking terminal models straight, corner, cross, and blocked tiles, streams, ports, time limits, and protocol progress.

**How it works:**
1. A protocol initializes the conduit grid and target streams.
2. The player rotates tiles and traces connections.
3. Aligned streams trigger feedback and protocol completion behavior.

**Technical implementation:** `HackingTerminal`, `HackingTerminalTimer`, `HackingSoundEffectsManager`.

**User benefit:** Provides a spatial timing-and-routing challenge separate from campaign puzzles.

**Implementation status:** Implemented and covered by `HackingTerminalTest`.

### Feature 05 — Player progression and customization

**Purpose:** Maintain identity, unlockables, and game progression.

**Description:** The app stores callsign, agent name, avatar, level, XP, credits, inventory, equipped items, skills, achievements, statistics, streaks, and settings.

**How it works:**
1. Repository and DataStore flows expose player state reactively.
2. Rewards update XP/credits and may unlock missions or achievements.
3. Inventory and skill actions update persisted room/preferences records.

**Technical implementation:** `GameViewModel`, `GameRepository`, Room DAOs/entities, `DataStoreManager`.

**User benefit:** Gives repeated operations meaningful rewards and customization.

**Implementation status:** Implemented locally.

### Feature 06 — Liquid Glass presentation and feedback

**Purpose:** Deliver cohesive visual, audio, haptic, and motion behavior.

**Description:** The app includes system/light/dark appearance modes, glass surfaces, animated transitions, particle environments, glitch overlays, generated sound effects, and haptics.

**How it works:**
1. Appearance preferences are collected from DataStore.
2. Theme providers expose semantic glass colors and animation intensity.
3. UI, lifecycle, feedback, and notification components respond to the active state.

**Technical implementation:** Liquid Glass theme classes, Compose navigation, feedback engines, lifecycle observer.

**User benefit:** Creates a consistent cyberpunk interface with reduced-motion and haptic controls.

**Implementation status:** Implemented and partially configurable in source.

### Feature inventory

| Feature | Module | Status | Verification evidence |
|---|---|---|---|
| Campaign | `CampaignViewModel`, campaign screens | Implemented | Mission/evidence/repository source |
| Puzzle modes | `PuzzleEngine`, `PuzzleViewModel` | Implemented | `PuzzleEngine` generation and validation code |
| Tactical grid | `TacticalGridPuzzleEngine` | Implemented and unit-tested | `TacticalGridPuzzleEngineTest` |
| Hacking terminal | `HackingTerminal` | Implemented and unit-tested | `HackingTerminalTest` |
| Local persistence | Room + DataStore | Implemented | Database/repository/viewmodel integration tests |
| Appearance system | Liquid Glass theme | Implemented | Theme and appearance preference source |

### Supporting capabilities

- Daily challenge generation and record tracking
- Quick operations with configurable threat level
- Preloading and startup initialization
- Haptic and PCM-generated sound feedback
- Android mission/achievement/daily notifications
- Foreground/background lifecycle pause and resume support

---

## 6. How It Works

### System execution overview

The `SplashActivity` launches first, initializes application preference state in a preloading coroutine, plays a brief branded animation, and starts `MainActivity`. `MainActivity` hydrates DataStore state and mounts `NyxastrixApp`. Navigation initially selects onboarding or the main hub according to tutorial completion.

### Primary execution lifecycle

```mermaid
flowchart TD
    A["SplashActivity"] --> B["PreLoadingManager"]
    B --> C["DataStore hydration"]
    C --> D["MainActivity"]
    D --> E["NyxastrixApp navigation"]
    E --> F["Onboarding or Main Hub"]
    F --> G["Campaign, Quick Ops, or Daily Challenge"]
    G --> H["PuzzleViewModel or Tactical Engine"]
    H --> I["Scoring and rewards"]
    I --> J["GameRepository persistence"]
    J --> K["Mission result presentation"]
```

### Request processing

1. **Input:** Compose controls, sliders, tiles, terminal commands, and decision selections.
2. **Validation:** Puzzle-specific engine/viewmodel validation methods evaluate input or route completeness.
3. **Processing:** ViewModels update StateFlows and invoke puzzle/score engines.
4. **Persistence:** Repository calls Room DAOs or DataStore methods on application IO contexts.
5. **Response:** StateFlow updates recompose the active screen.
6. **Error handling:** Invalid routes, terminal syntax, insufficient AP, and failed alignment produce state feedback rather than unhandled exceptions.

### Component interaction

Compose UI observes ViewModel `StateFlow` values. ViewModels call repositories or engines. Repositories return reactive Room flows or execute suspend database writes. DataStore is used for appearance and direct tactical/player preferences. Feedback and lifecycle services are instantiated at the presentation or engine boundary.

### Data lifecycle

At first launch, the repository seeds player, mission, inventory, skill, achievement, settings, and statistics entities if no player exists. Gameplay updates flows and records mission or daily results. DataStore stores player/tactical/preferences state and catches `IOException` during preference reads. Room `fallbackToDestructiveMigration()` recreates database state for incompatible schema changes.

### Failure handling

The code catches preference-read IO failures and emits empty preferences. Puzzle operations surface success/failure result objects or local warnings. Database migrations use destructive fallback rather than a migration strategy. There is no remote service health or retry layer; network Retrofit/OkHttp dependencies are included but no application API client is verified.

---

## 7. Technology Stack

### Technology overview

| Layer | Technology | Version | Purpose |
|---|---|---|---|
| Language | Kotlin | 2.2.10 | Application and test source |
| UI | Jetpack Compose | BOM 2024.09.00 | Declarative Android interface |
| Material system | Material 3 | Managed by Compose BOM | Controls and design components |
| Architecture | Android ViewModel/StateFlow | Lifecycle 2.8.7 | Reactive UI state |
| Navigation | Compose Navigation | 2.8.9 | In-app screen routing |
| Persistence | Room | 2.7.0 | Local relational game data |
| Preferences | DataStore Preferences | 1.1.7 | Reactive settings and player state |
| Networking dependencies | Retrofit, OkHttp, Moshi | 2.12.0 / 4.10.0 / 1.15.2 | Declared integrations; no verified API client |
| Testing | JUnit, Robolectric, Compose test, Espresso | Declared in catalog | Unit and Android tests |
| Build | Android Gradle Plugin | 9.1.1 | Compile, package, and test |

### Programming languages

Kotlin is the complete application implementation language. Gradle Kotlin DSL files configure the build, and XML defines Android manifest, resources, theme, and backup rules.

### Frontend technologies

Jetpack Compose provides screens and components. Material 3 supplies base controls. Compose Navigation is used with custom animated `AnimatedContent` transitions. State is primarily held in ViewModels and Compose `StateFlow`/`State` values.

### Backend technologies

There is no application backend. Android local persistence and device services perform the role of the data/service layer. Retrofit/OkHttp/Moshi dependencies are declared but not part of a verified remote application integration.

### Database and storage

Room uses a version-1 SQLite database named `nyxastrix_game_db`. Entities cover players, mission progress, evidence, inventory, skills, achievements, daily challenges, settings, and statistics. DataStore preferences cover detailed tactical state and appearance preferences.

### External integrations

| Integration | Purpose | Connection method | Status |
|---|---|---|---|
| Android lifecycle | Pause/resume, background interruption | Lifecycle observer | Implemented |
| Android notifications | Mission, achievement, and alert feedback | NotificationManager | Implemented |
| Haptics | Interaction feedback | Android vibrator services | Implemented |
| Retrofit/OkHttp/Moshi | Possible HTTP JSON integration | Gradle dependencies | Declared; no verified client |

### Development and build tools

The project uses Android Gradle Plugin 9.1.1, Kotlin 2.2.10, KSP 2.3.5, Secrets Gradle Plugin 2.0.1, Gradle Toolchains Foojay Resolver, JUnit, Robolectric, Compose test, and Espresso. The Gradle wrapper JAR/script is not present in the repository, so a local Gradle installation or Android Studio Gradle integration is required until a wrapper is added.

---

## 8. Application Preview

### Interface overview

Nyxastrix uses a landscape, edge-to-edge Android interface. A persistent particle environment sits behind animated screens. Glass cards present player stats, mission progress, inventory, and operations. The cyberpunk palette combines charcoal surfaces, crimson borders, silver text, and neon accents.

### Launcher and initialization

![Interface preview](app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp)

**Purpose:** Identify the application on the Android launcher and establish the initial splash state.

**Main elements:**
- Android launcher icon
- `NX` splash insignia
- Charcoal initialization screen
- Fade and scale transition into the main app

**User interaction:** Launch the app, wait for preloading, then enter onboarding or the main hub.

### Main Hub

**Purpose:** Provide access to campaign, quick operations, daily challenges, profile, inventory, skills, achievements, leaderboard, settings, and hacking terminal.

**Main elements:**
- Agent/profile HUD
- XP and credits
- Continue mission card
- Operation navigation cards
- Scrollable landscape layout

**User interaction:** Select a module to enter its navigation state.

### Responsive behavior

Both activities request sensor landscape and Compose edge-to-edge layout. Tactical grids adapt engine dimensions and tests cover 4×4 and 6×6 matrices. A committed gameplay screenshot suite or automated screenshot matrix is not included.

### Non-visual project preview

The project has no server/API runtime. Inspect the Compose navigation and engine unit tests to understand the executable behavior:

```bash
./gradlew testDebugUnitTest
./gradlew :app:assembleDebug
```

The Gradle wrapper must be present in the repository or supplied by Android Studio before these commands can work locally.

---

## 9. Getting Started

### Prerequisites

Ensure the following are installed:

| Requirement | Minimum version | Purpose |
|---|---|---|
| Android Studio | A version supporting AGP 9.1.1 | Android SDK, build, and emulator |
| Android SDK Platform | 36 | Matches `compileSdk` and `targetSdk` |
| Java/JDK | 11 compatible | Android Gradle compile options target Java 11 |
| Android emulator or device | API 24+ | Minimum supported application SDK |
| Gradle | 9.3.1 wrapper distribution or compatible local Gradle | Execute build tasks |

### Clone the repository

```bash
git clone https://github.com/TheOrionGD/Nyxastrix.git
cd Nyxastrix
```

### Install dependencies

Open the repository in Android Studio and allow Gradle dependency synchronization. Android Studio should install or provision the SDK and cached Gradle dependencies.

There is no npm, pip, or other package installation step.

### Environment configuration

The repository does not detect runtime environment variables for normal debug execution. `.env.example` is present and currently contains only a heading. Release signing reads these environment variables:

```env
KEYSTORE_PATH=/safe/local/path/to/my-upload-key.jks
STORE_PASSWORD=replace-me
KEY_PASSWORD=replace-me
```

| Variable | Required | Purpose |
|---|---|---|
| `KEYSTORE_PATH` | Release signing only | Absolute keystore path; defaults to `my-upload-key.jks` at the repository root |
| `STORE_PASSWORD` | Release signing only | Keystore password |
| `KEY_PASSWORD` | Release signing only | Upload key password |

Never commit real credentials or keystores.

### Database setup

Room creates `nyxastrix_game_db` on first launch. `GameRepository` seeds initial player, mission, inventory, skill, achievement, settings, and statistics entities. No manual database migration or SQL setup is required.

### Start the development environment

Open the project in Android Studio, select the `app` configuration, then run it on an emulator or Android device with API 24 or newer.

### Build the application

```bash
gradle :app:assembleDebug
```

For a release build, configure the signing keystore variables and run:

```bash
gradle :app:assembleRelease
```

### Run tests

```bash
gradle :app:testDebugUnitTest
```

After adding Gradle wrapper scripts, use `gradlew.bat` on Windows or `./gradlew` on Unix-like environments instead.

### Verify installation

A successful launch should display the Nyxastrix splash screen, preload local state, then open onboarding on a first run or the main hub after tutorial completion.

### Troubleshooting

| Problem | Possible cause | Resolution |
|---|---|---|
| Gradle wrapper command is unavailable | No `gradlew`/`gradlew.bat` or wrapper JAR is committed | Install Gradle or generate the wrapper from Android Studio |
| SDK 36 is missing | Android SDK Platform 36 is not installed | Install Platform 36 and matching build tools |
| Release signing fails | Keystore or environment variables are missing | Set `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` |
| First launch shows onboarding | Tutorial completion is not yet persisted | Complete onboarding or reset application data |
| Room state is unavailable after upgrade | A schema change triggered destructive fallback | Restore state only if backed up; fallback is destructive |

---

## 10. How to Use

### Initial access

Launch the app on an Android device or emulator. First launch enters onboarding; subsequent launch behavior checks tutorial completion and enters the main hub.

### Authentication workflow

No account authentication or remote login is implemented. The player creates an in-game callsign, agent name, and avatar during onboarding.

### Main application workflow

1. Create or update an agent profile.
2. Open the campaign map or choose Quick Ops/Daily Challenge.
3. Review mission briefing and tactical intel.
4. Investigate evidence or start the assigned puzzle.
5. Complete the puzzle before the timer expires and avoid failures.
6. Receive score, XP, credits, and mission status updates.
7. Unlock missions, inventory, skills, achievements, and progression as the repository records results.

### Campaign operations

**Purpose:** Complete narrative missions across five chapters.

**Instructions:**

1. Select a campaign chapter and available mission.
2. Read the mission briefing and primary objective.
3. Choose investigation or direct breach where supported.
4. Complete puzzle mechanics and collect evidence.
5. Review the mission result and rewards.

**Expected output:** Mission progress, score, stars, evidence count, XP, credits, and next-mission unlock state.

**Error handling:** Locked missions remain unavailable until preceding mission progress updates them.

### Quick operations

**Purpose:** Replay individual puzzle types outside campaign progression.

**Instructions:**

1. Open Quick Ops.
2. Select one of the supported puzzle types.
3. Choose or accept the threat level.
4. Complete the operation before the timer expires.

**Expected output:** A puzzle result with XP/credits according to operation scoring.

**Error handling:** Timeout or excessive failure handling transitions to the failed state.

### Role-based operations

| Role | Available actions | Restrictions |
|---|---|---|
| Player | Create profile, complete missions, upgrade inventory, unlock skills | No remote account or server roles |
| System | Seed content, persist state, calculate rewards | Operates locally on device |

### Common usage scenarios

**Scenario 1 — First launch**

Complete onboarding, choose a callsign/name/avatar, persist the tutorial state, and open the main hub.

**Scenario 2 — Campaign mission**

Select an available mission, solve its puzzle, collect evidence or decisions where applicable, then review mission rewards and unlock the next mission.

### Ending a session

There is no remote logout. Close or background the app normally. ViewModels/repository operations persist state locally, and the lifecycle observer records background interruption behavior for active tactical state.

---

## 11. Project Highlights

### Engineering highlights

- **Multiple puzzle engines:** Shared progression semantics with distinct validation implementations.
- **Dual persistence model:** Room for relational game entities and DataStore for reactive preferences/state.
- **Lifecycle-aware tactical state:** Background interruption and action-point/timer handling are explicit concerns.
- **Custom Compose design system:** Semantic colors, motion, transparency, borders, particle effects, and local fonts.

### Important implementation decisions

| Decision | Reason | Technical impact |
|---|---|---|
| Jetpack Compose UI | Native reactive Android interface | Compose components and ViewModels replace XML UI |
| Room + DataStore | Separate relational records and preferences | Repository and DataStore synchronization are required |
| Local scripted assistant | Avoid unconfigured remote AI dependency | Tactical content is deterministic and offline |
| Sensor-landscape orientation | Core experience is designed for horizontal displays | Mobile portrait launch is forced to landscape |

### Distinctive capabilities

The app combines a narrative campaign with grid investigation, conduit routing, and traditional puzzle mechanics. It also includes a persistent local profile and feedback systems rather than functioning as a static UI prototype.

### Engineering challenges

The repository shows handling for mixed game state, DataStore JSON/sets, action points, timers, lifecycle interruption, mission unlocking, and 5×5 grid generation. Tests cover some of these surfaces, especially tactical grid and hacking conduit behavior.

### Implementation status summary

| Area | Status | Notes |
|---|---|---|
| UI and navigation | Implemented | Compose; no UI automation screenshot suite |
| Campaign and puzzles | Implemented | Core mission and puzzle source present |
| Local persistence | Implemented | Room/DataStore sources and integration tests |
| Remote backend | Not implemented | No verified application API client |
| CI/CD | Not implemented | No `.github/workflows` directory detected |
| Distribution | Not verified | Signing configuration present; no store metadata |

---

## 12. Technical Overview

### Project structure

```text
Nyxastrix/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── ai/
│       │   │   ├── data/content/
│       │   │   ├── data/datastore/
│       │   │   ├── data/local/
│       │   │   ├── data/repository/
│       │   │   ├── domain/model/
│       │   │   ├── engine/
│       │   │   ├── lifecycle/
│       │   │   └── ui/
│       │   └── res/
│       ├── test/java/com/example/
│       └── androidTest/java/com/example/
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── assets/documentation/
├── build.gradle.kts
├── settings.gradle.kts
├── .env.example
├── LICENSE
└── README.md
```

### Module responsibilities

| Module | Responsibility | Main implementation |
|---|---|---|
| `ui/screens` | Feature screens and user interactions | `MainHubScreen`, campaign, puzzle, onboarding |
| `ui/viewmodel` | Screen state and user actions | `GameViewModel`, `CampaignViewModel`, `PuzzleViewModel` |
| `domain/model` | Campaign, player, evidence, and puzzle models | `Campaign.kt`, `Player.kt`, `PuzzleModels.kt` |
| `data/repository` | Room mapping and game operation aggregation | `GameRepository.kt` |
| `data/local` | Database entities and DAOs | `NyxastrixDatabase.kt`, `Entities.kt`, `Daos.kt` |
| `data/datastore` | Key-value preferences and JSON/set storage | `DataStoreManager.kt`, preference stores |
| `engine` | Puzzle, progression, scoring, feedback, lifecycle | Puzzle and tactical engine classes |
| `ai` | Offline contextual text and hints | `TacticalAIAssistant.kt` |

### Internal architecture

UI composables observe ViewModels. ViewModels obtain repository/engine dependencies. The repository owns Room database access and initial seeding. DataStore owns direct preferences and tactical state. Domain and engine packages contain models and game rules. This follows a practical MVVM-plus-repository arrangement.

### Data flow

User input → Compose event callback → ViewModel action → engine/repository operation → StateFlow or database/DataStore update → recomposition or reactive flow emission.

### API interaction

There is no verified runtime API interaction. `Retrofit`, `OkHttp`, and Moshi dependencies are declared, but no service interface or base URL is connected to the UI or repository.

### Database interaction

Room DAOs expose `Flow` queries for reactive player, mission, evidence, inventory, skill, achievement, setting, and statistics records. Repository methods perform suspend writes and aggregate updates. DataStore reads/writes preference keys and some JSON serialized maps.

### State and processing

ViewModels use `StateFlow` and coroutine `viewModelScope`. Puzzle timers use coroutine jobs. Lifecycle services observe foreground/background transitions. The tactical grid engine exposes immutable state snapshots as `StateFlow<TacticalGridEngineState>`.

### Configuration management

Debug/release signing and `.env` values are configured through Gradle. Appearance preferences persist in DataStore. Android SDK, dependencies, and plugins are centralized in `libs.versions.toml` and module Gradle scripts.

### Important implementation constraints

- Main activities force landscape.
- Room schema version is 1 with `fallbackToDestructiveMigration`.
- No Gradle wrapper script is currently committed.
- There is no remote authentication, cloud save, or multiplayer backend.
- `TacticalAIAssistant` is deterministic text generation, not an external AI service.

---

## 13. Security and Reliability

### Authentication

There is no remote authentication mechanism. The in-game agent profile is a local, on-device identity.

### Authorization

No role or server authorization exists. The app exposes all local gameplay features without account permissions.

### Input validation

Puzzle and terminal engines validate routes, command steps, alignment thresholds, action points, grid positions, and timers. State methods coerce grid dimensions to supported 3–8 ranges. Text profile updates replace blank callsign/name values with existing values.

### Secret management

Release signing reads keystore paths/passwords from environment variables. `.env.example` contains no real credentials. The repository should not contain the keystore or passwords.

### Data protection

Player and campaign state is stored in the application database/preferences on Android. Network data protection is not applicable because no verified remote API is used. Android backup rules exist and should be reviewed before distributing sensitive state.

### Error handling

DataStore preference reads catch IO exceptions. Puzzle actions return success/failure result types or update warning StateFlows. Database writes use coroutine IO contexts. There is no global crash-reporting or remote logging integration.

### Dependency security

Dependency versions are centralized in `libs.versions.toml`, but no dependency verification report or automated vulnerability workflow is committed.

### Reliability considerations

The lifecycle observer pauses/resumes tactical state and records background interruption. Preloading runs startup work in a deferred coroutine. Database seeding, Room flows, and DataStore hydration support repeat launch behavior.

### Known limitations

- No migration strategy beyond destructive fallback.
- No remote retry, timeout, or API fallback implementation.
- No backup/export UI.
- No crash reporting or centralized telemetry backend.
- No verified automated security scan or CI dependency scan.

---

## 14. Testing and Deployment

### Testing strategy

The repository combines JVM unit tests, Robolectric, AndroidX Compose test dependencies, Espresso, and an instrumented package. Existing tests focus on puzzle engines, ViewModel/DataStore integration, lifecycle behavior, and basic instrumentation.

### Test inventory

| Test area | Framework or method | Coverage | Verification status |
|---|---|---|---|
| Tactical grid | JUnit | Grid dimensions, selection, probe, radar, clues, hazards | Implemented |
| Hacking terminal | JUnit | Port rotation, streams, blocked nodes, time limits | Implemented |
| Game lifecycle | JUnit/Robolectric | Foreground/background lifecycle behavior | Implemented |
| Game ViewModels | JUnit/coroutines test | Agent state and tactical ViewModel behavior | Implemented |
| DataStore integration | JUnit/Robolectric/DataStore | Persistence and ViewModel synchronization | Implemented |
| Instrumentation | AndroidJUnit/Espresso | Application package and launcher smoke test | Implemented |

### Execute tests

```bash
gradle :app:testDebugUnitTest
```

Android Studio can run the same unit suite through the test runner. Instrumented tests require a device or emulator:

```bash
gradle :app:connectedAndroidTest
```

### Build verification

```bash
gradle :app:assembleDebug
```

This repository has no committed wrapper, so build commands above assume Gradle is already available.

### CI/CD

No GitHub Actions workflows or equivalent CI configuration is currently committed.

### Deployment architecture

The application is packaged as a single native Android APK/AAB module named `:app`. It is self-contained and uses device-local storage. No hosting, server, container, or cloud runtime is configured.

### Deployment procedure

1. Configure Android SDK Platform 36 and signing variables.
2. Build and install the debug or release variant.
3. Test API 24 and target landscape behavior on a device or emulator.
4. Review Android app backup rules and release signing before distribution.

### Operational verification

Operational verification is currently manual:

- Confirm the splash transitions correctly.
- Confirm onboarding persists.
- Complete a Quick Op and verify XP/credits.
- Restart the app and verify profile/progress persistence.
- Verify settings, haptics, audio, and lifecycle interruption behavior.

### Deployment limitations

No Play Store metadata, release pipeline, signing artifact, or deployment health endpoint is included. The release configuration expects an external keystore.

---

## 15. Future Improvements

### Planned technical improvements

1. **Add and commit Gradle wrapper files:** Remove the current dependency on external Gradle installation.
2. **Complete database migrations:** Replace destructive fallback with versioned migration strategies.
3. **Add remote integration only when required:** Define Retrofit/Moshi services and error/retry handling if cloud features are introduced.
4. **Expand test automation:** Cover screens, navigation, mission progression, and failure/timer edge cases.

### Architecture improvements

Establish one authoritative persistence source for duplicated profile/tactical state, formalize repository interfaces, and reduce direct engine access between ViewModels and UI. Add explicit loading/error states for operations that currently rely on default values.

### Feature improvements

Add verified gameplay screenshots, remote leaderboard support if desired, cloud save, accessibility review, tablet UI, and formal tutorial instrumentation.

### Testing improvements

Add a focused test matrix for:

- Mission unlocking and completion
- DataStore/Room synchronization
- Timer/background restoration
- Compose navigation
- Release configuration and R8/proguard behavior
- Accessibility and landscape resizing

### Security improvements

Review Android backup/data extraction behavior, sign and verify release artifacts, add dependency vulnerability automation, and avoid logging secrets or sensitive player state.

### Lessons Learned

This project demonstrates that a complete mobile game requires coordination across UI, state, persistence, progression, presentation, and testing. The repository evidence also shows the importance of separating puzzle rules from screen state and of defining whether “AI” functionality is local or externally hosted.

---

## 16. Skills Demonstrated

### Technical skills

| Skill | Application in this project | Evidence |
|---|---|---|
| Kotlin | Application domain, UI, persistence, and engine code | `app/src/main/java/com/example` |
| Jetpack Compose | Declarative screens, animations, and custom components | `ui/screens`, `ui/components` |
| Android MVVM | Reactive ViewModels and lifecycle-aware state | `ui/viewmodel`, `engine/GameLifecycleObserver.kt` |
| Room/SQLite | Local relational persistence | `data/local`, `data/repository` |
| DataStore | Preferences and reactive tactical state | `data/datastore` |
| JUnit/Robolectric | Puzzle and integration testing | `app/src/test/java/com/example` |

### Engineering skills

- Designing reusable puzzle engines and result types
- Structuring Android modules and dependency manifests
- Modeling player progression and local game state
- Combining haptics, audio, particles, and animation
- Handling app lifecycle interruptions
- Documenting implementation status and limitations without overstating remote features

### Problem-solving

The project solves mixed gameplay and state coordination by separating campaign, puzzle, persistence, and feedback responsibilities. It calculates scores and progression centrally, while preserving type-specific puzzle generation and validation in dedicated engine/viewmodel code.

### Practical development experience

The repository demonstrates Android packaging, Compose UI, Gradle configuration, KSP annotation processing, local database setup, test organization, and release signing configuration. Deployment automation and remote services remain intentionally unverified.

---

## 17. Author Profile

### Project author

**TheOrionGD**

The author is identified as the repository owner and maintainer; the repository content verifies implementation and documentation ownership but does not establish employment or academic qualifications.

### Profiles

- GitHub: [TheOrionGD](https://github.com/TheOrionGD)
- LinkedIn: [TheOrionGD](https://www.linkedin.com/in/theoriongd/)

### Project contribution

The repository owner authored the Nyxastrix implementation and documentation based on the available commit history and source structure. Major verified areas include the application entry points, game UI, campaign content, data persistence, puzzle engines, theme system, and tests.

### Repository contributors

No additional contributors are verified from the repository-provided information.

---

## 18. License and Acknowledgements

### License

This project is distributed under the **MIT License**.

See the [LICENSE](LICENSE) file for complete licensing terms.

### Third-party acknowledgements

| Resource | Purpose | Attribution or license |
|---|---|---|
| AndroidX/Jetpack libraries | Compose, lifecycle, navigation, Room, DataStore | Apache License 2.0 dependencies |
| Kotlin and Kotlinx Coroutines | Language/runtime and asynchronous programming | Apache License 2.0 dependencies |
| Retrofit/OkHttp/Moshi | Declared networking/JSON libraries | Apache License 2.0 dependencies |
| Orbitron, Rubik Glitch, Share Tech Mono | Application fonts | Verify each font’s bundled license before redistribution |

### Assets and references

- Android launcher artwork: repository resource files under `app/src/main/res/mipmap-*`.
- Orbitron: `app/src/main/res/font/orbitron.ttf`.
- Rubik Glitch: `app/src/main/res/font/rubik_glitch.ttf`.
- Share Tech Mono: `app/src/main/res/font/share_tech_mono.ttf`.
- Documentation banner and architecture SVG: original repository assets created for this README.

### Final note

Nyxastrix is a substantial Android game implementation with campaign, puzzle, persistence, design, and testing layers. Its current verified scope is local single-player gameplay; remote AI, cloud, multiplayer, and production deployment features are not implemented.

---

<p align="center">
  <sub>Powered by Kotlin · Jetpack Compose · Room · DataStore · Developed and maintained by <a href="https://github.com/TheOrionGD">TheOrionGD</a></sub>
</p>

<p align="center">
  <sub>Part of TheOrionGD Product Line · Nyxastrix</sub>
</p>
