# Nyxastrix Product Requirements Document

## Product overview

Nyxastrix is a native, single-player Android puzzle and investigation game. The application uses Kotlin, Jetpack Compose, Room, and DataStore to provide campaign missions, quick operations, daily challenges, player progression, inventory, skills, achievements, settings, and local persistence.

- Repository: https://github.com/TheOrionGD/Nyxastrix
- Related: [README](README.md) · [Design](DESIGN.md) · [Architecture](ARCHITECTURE.md) · [Acceptance criteria](ACCEPTANCE_CRITERIA.md)

## Problem and vision

The product provides a cohesive local cyber-infiltration experience with multiple puzzle mechanics and persistent rewards. Its vision is to combine narrative campaign progression with tactical, turn-based, timed, and spatial challenges without requiring a remote backend.

## Users and personas

| Persona | Need | Implemented support |
|---|---|---|
| Mobile puzzle player | Short, varied challenges | Quick Ops and six `PuzzleType` values |
| Campaign player | Mission progression and narrative | Chapter and mission maps, evidence, decisions, results |
| Returning player | Persistent profile and rewards | Room entities and DataStore preferences |
| Developer/maintainer | Testable game logic | Engine classes and JVM/Robolectric tests |

## Functional requirements

| Requirement | Implementation status | Evidence |
|---|---|---|
| Agent onboarding | Implemented | `OnboardingFlow`, `GameViewModel.createAgent`, tutorial completion |
| Campaign chapters and missions | Implemented | `GameContent`, `CampaignViewModel`, campaign screens |
| Signal alignment puzzle | Implemented | `PuzzleEngine.generateSignalPuzzle`, `PuzzleViewModel` |
| Packet routing puzzle | Implemented | `PuzzleEngine.generatePacketRoute`, route validation |
| Memory sequence puzzle | Implemented | `PuzzleEngine.generateMemoryBreach` |
| Cipher puzzle | Implemented | `PuzzleEngine.generateCipherLab` |
| Terminal command puzzle | Implemented | `PuzzleEngine.generateTerminalChallenge` |
| Hacking conduit puzzle | Implemented | `HackingTerminal` and conduit models |
| Tactical grid investigation | Implemented | `TacticalGridPuzzleEngine` |
| Mission rewards and progression | Implemented | `ScoringEngine`, `ProgressionEngine`, `GameRepository` |
| Inventory, skills, achievements | Implemented | Room DAOs and repository/ViewModel operations |
| Daily challenge | Implemented | `getDailyChallenge`, `recordDailyChallengeComplete` |
| Settings | Implemented | Room settings and appearance DataStore |
| Lifecycle interruption handling | Implemented | `GameLifecycleObserver`, tactical ViewModel pause/resume |
| AI/ML service | Not implemented | `TacticalAIAssistant` is deterministic local text generation |
| Remote leaderboard/cloud save | Not implemented | No remote API client or backend |
| Authentication | Not implemented | No account, login, or authorization system |

## Non-functional requirements

| Area | Requirement | Status |
|---|---|---|
| Platform | Android API 24+, compile/target SDK 36 | Implemented in Gradle |
| Orientation | Sensor landscape | Implemented in both activities |
| UI | Jetpack Compose and Material 3 | Implemented |
| Responsiveness | Edge-to-edge and glass/particle presentation | Implemented; tablet matrix not documented |
| Persistence | Survive normal restart | Room and DataStore implemented |
| Testability | Unit/Robolectric/Compose/Espresso coverage | Partially implemented |
| Signing | External keystore environment configuration | Configured, artifact not verified |
| Observability | Local analytics abstraction | Implemented; no external analytics SDK |
| Security | Local-only data and secret-free source configuration | Partial; database/app backup behavior needs review |

## User stories

1. As a first-time player, I create an agent profile and complete onboarding.
2. As a campaign player, I select an available mission and solve its assigned puzzle.
3. As an operative, I collect evidence and complete decisions while investigating missions.
4. As a progression-focused player, I earn XP and credits and unlock inventory or skills.
5. As a returning player, I resume profile and mission state from local persistence.
6. As a replay player, I use Quick Ops or Daily Challenge to earn rewards.
7. As a backgrounded player, I expect an active turn timer to pause and restore safely.

## Scope and limitations

**Included:** local Android gameplay, campaign content, puzzle engines, local persistence, feedback, notifications, and appearance customization.

**Partially implemented:** leaderboard state, analytics abstraction, and multiple persistence synchronization surfaces.

**Not implemented:** remote account systems, cloud synchronization, multiplayer, server APIs, external AI, and CI/CD.

**Unverified:** packaged release signing, emulator/device behavior beyond repository tests, and store distribution.

## Dependencies and constraints

- Android Gradle Plugin 9.1.1 and Kotlin 2.2.10
- Gradle version declared by the wrapper properties: 9.3.1
- No Gradle wrapper executable/JAR is committed
- Java compatibility: 11
- Room schema version: 1
- Room migration policy: destructive fallback
- Release signing requires external environment variables

## Success criteria

1. The app launches and selects onboarding or the main hub from persisted tutorial state.
2. Mission and operation puzzles produce success/failure and scoring.
3. Mission and player state persist across restart.
4. Inventory, skills, achievements, settings, and daily records update through repository actions.
5. Core tactical grid and hacking terminal behavior passes available unit tests.

## Implementation status

The repository is a substantial implemented beta. It is not a remotely hosted or authenticated product and should not be documented as having production API or cloud deployment capabilities. See [TASK.md](TASK.md) for remaining work.
