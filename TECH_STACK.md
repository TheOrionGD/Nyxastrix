# Nyxastrix Technology Stack

## Verified technologies

| Area | Technology | Version | Usage | Verification |
|---|---|---|---|---|
| Language | Kotlin | 2.2.10 | Application and tests | Verified |
| UI | Jetpack Compose | Compose BOM 2024.09.00 | Screens/components | Verified |
| Controls | Material 3 | BOM-managed | UI components | Verified |
| Activity | AndroidX Activity Compose | 1.10.1 | Activity composition | Verified |
| Navigation | Compose Navigation | 2.8.9 | Screen routing | Verified |
| ViewModel | AndroidX Lifecycle | 2.8.7 | State and coroutines | Verified |
| Persistence | Room | 2.7.0 | Local SQLite entities/DAOs | Verified |
| Preferences | DataStore Preferences | 1.1.7 | Reactive settings/player state | Verified |
| Concurrency | Kotlin Coroutines | 1.10.2 | IO and state jobs | Verified |
| Networking dependency | Retrofit | 2.12.0 | Declared only | Configured, not operational |
| Networking dependency | OkHttp | 4.10.0 | Declared only | Configured, not operational |
| JSON dependency | Moshi/Kotlin | 1.15.2 | Declared only | Configured, not operational |
| Build | Android Gradle Plugin | 9.1.1 | Android build | Verified |
| Annotation processing | KSP | 2.3.5 | Room/Moshi code generation | Verified |
| Secrets | Secrets Gradle Plugin | 2.0.1 | `.env`/`.env.example` lookup | Configured |
| Testing | JUnit | 4.13.2 | JVM tests | Verified |
| Testing | Robolectric | 4.16.1 | Android unit tests | Verified |
| Testing | Compose Test | BOM-managed | UI test dependency | Declared |
| Testing | Espresso | 3.7.0 | Instrumented tests | Declared |

Related: [Architecture](ARCHITECTURE.md) · [Database schema](DATABASE_SCHEMA.md) · [API documentation](API_DOCUMENTATION.md) · [Contributing](CONTRIBUTING.md).

## Programming languages

Kotlin is the application implementation language. Kotlin Gradle scripts configure the build. Android XML resources define manifest, themes, icons, backup rules, and strings.

## Frontend

The frontend is native Android Jetpack Compose, not a web framework or React Native frontend.

## Backend and runtime

There is no application backend process or remote service. Android device storage is the runtime data layer. Retrofit/OkHttp/Moshi are dependencies but no API interface, base URL, request call, or server is implemented in source.

## Database

Room 2.7.0 exposes a single SQLite database named `nyxastrix_game_db`, schema version 1. DataStore Preferences stores additional key-value state.

## Authentication

No authentication technology or account provider is implemented. `androidx.credentials`, Google ID, location, camera, and permissions libraries are listed in the version catalog but are not implementation dependencies in `app/build.gradle.kts`.

## AI/ML

No AI/ML library or external model integration is implemented. `TacticalAIAssistant` generates fixed text on `Dispatchers.Default`.

## External integrations

| Integration | Status | Evidence |
|---|---|---|
| Android lifecycle | Implemented | Lifecycle observer |
| Android notifications | Implemented | `TacticalNotificationManager` |
| Haptics | Implemented | `HapticManager` |
| PCM/synthesized audio | Implemented | feedback and sound managers |
| Remote API | Unimplemented | No service/base URL/source call |
| Analytics SDK | Unimplemented | `AnalyticsTracker` is a local abstraction |
| Cloud storage | Unimplemented | No cloud dependency/configuration |

## Build and package management

- Gradle Kotlin DSL
- Android Gradle Plugin
- Maven repositories: Google, Maven Central, Gradle Plugin Portal
- Version catalog: `gradle/libs.versions.toml`
- Java source/target compatibility: 11
- Wrapper properties reference Gradle 9.3.1
- Wrapper scripts/JAR are absent

## Infrastructure and deployment

No CI workflow, container, server, infrastructure-as-code, or store deployment configuration is committed. The Android module is a local APK/AAB build target.
