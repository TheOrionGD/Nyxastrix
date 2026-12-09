# Nyxastrix System Architecture

## Architecture overview

Nyxastrix is a native Android application using MVVM-style presentation, ViewModels, repository-based local persistence, Compose UI, and dedicated game engines.

Related documentation: [README](README.md) · [Technology stack](TECH_STACK.md) · [Database schema](DATABASE_SCHEMA.md) · [User flow](USER_FLOW.md).

```mermaid
flowchart LR
    classDef silver fill:#414A4C,stroke:#C0C0C0,stroke-width:2px,color:#F8F6F0
    classDef gold fill:#242424,stroke:#C9A227,stroke-width:2px,color:#FAF8F8
    classDef crimson fill:#3B0A16,stroke:#FF3B45,stroke-width:2px,color:#FAF8F8

    App["Android Activities"]:::silver --> Compose["Jetpack Compose UI"]:::silver
    Compose --> VM["ViewModels"]:::gold
    VM --> Repo["GameRepository"]:::gold
    VM --> Engines["Puzzle and progression engines"]:::crimson
    Repo --> Room["Room SQLite"]:::gold
    Repo --> DS["DataStore preferences"]:::gold
    Compose --> Theme["Liquid Glass theme"]:::crimson
```

## Architecture style

- Presentation: Jetpack Compose screens/components
- State: Android `ViewModel`, `StateFlow`, and Compose state
- Domain: Kotlin domain models and puzzle data classes
- Data: Room DAOs/entities and DataStore preference stores
- Processing: coroutine-based puzzle, scoring, progression, lifecycle, and feedback engines

## Frontend architecture

`SplashActivity` performs startup/preloading and launches `MainActivity`. `MainActivity` hydrates appearance/DataStore state and mounts `NyxastrixApp`.

`NyxScreen` is implemented as an enum-based in-memory navigation state inside `NyxastrixApp`; it is not backed by the Navigation Component. Screens are switched through `AnimatedContent` with appearance-controlled transitions.

## ViewModel responsibilities

| ViewModel | Responsibility |
|---|---|
| `GameViewModel` | Profile, mission progress, inventory, skills, achievements, settings, statistics, and daily challenge |
| `CampaignViewModel` | Selected chapter/mission, evidence, tactical intel, decisions |
| `PuzzleViewModel` | Puzzle type, timer, mistakes, hints, puzzle-specific state and results |
| `GameStateViewModel` | Tactical turn state, grid actions, DataStore tactical state, timer/lifecycle |

## Data and service modules

- `domain/model`: campaign, player, puzzle, progression, evidence, and decision models
- `data/content`: campaign/evidence/achievement/skill seed content
- `data/repository`: Room/DataStore aggregation and game operations
- `data/local`: Room entities, DAOs, and database
- `data/datastore`: preferences, serialized state, and reactive flows
- `engine`: puzzle, grid, scoring, progression, lifecycle, audio, haptics, and notifications
- `ai`: deterministic local hint/intel/debrief text

## Component relationships

Compose screens receive state and callbacks from ViewModels. ViewModels call repositories and engines and expose `StateFlow`. Repositories expose Room `Flow` values and suspend write operations. DataStore flows expose preferences and tactical state independently.

## Communication and lifecycle

There are no HTTP calls in the application implementation. Communication is in-process through direct Kotlin method calls and reactive flows.

```mermaid
sequenceDiagram
    participant UI as Compose Screen
    participant VM as ViewModel
    participant ENG as Game Engine
    participant REP as Repository
    participant DB as Room or DataStore

    UI->>VM: User action
    VM->>ENG: Generate or validate
    ENG-->>VM: State/result
    VM->>REP: Persist reward/progress
    REP->>DB: Suspend DAO or preference write
    DB-->>REP: Flow/update
    REP-->>VM: Reactive state
    VM-->>UI: StateFlow emission
```

## Request/process lifecycle

1. Input is captured by a Compose control.
2. A ViewModel or event callback validates or forwards the action.
3. A puzzle engine or tactical ViewModel updates state.
4. Success/failure determines score/reward handling.
5. `GameRepository` updates Room and/or DataStore.
6. `StateFlow` or Room/DataStore `Flow` updates recompose UI.

## Authentication and authorization

No authentication or authorization flow exists. The only in-game identity is a locally persisted agent profile. No role, permission, access token, or protected service is implemented.

## Deployment architecture

The app is a single Android module (`:app`) producing APK/AAB artifacts. It has no server or cloud infrastructure. Release signing uses external environment variables and an optional keystore path. No CI/CD workflow is committed.

## Known limitations

- No remote backend boundary
- Room fallback migration is destructive
- Profile/state duplication across Room and DataStore requires synchronization discipline
- `TacticalAIAssistant` is not external AI
- `Retrofit`, OkHttp, and Moshi are not operational integrations
- Wrapper scripts and CI are absent
