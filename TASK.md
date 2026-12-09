# Nyxastrix Development Task Tracking

## Status legend

- **Implemented:** source exists and is connected to application behavior.
- **Implemented, test-covered:** source exists and focused tests exist.
- **Partial:** only part of the feature or persistence/UX surface is complete.
- **Planned:** recommended work, not present as implemented functionality.
- **Unknown/Unverified:** configuration exists but no run/deployment evidence is available.

## Completed

| ID | Task | Verification evidence | Status |
|---|---|---|---|
| T-01 | Create Kotlin/Compose Android app | `MainActivity`, `SplashActivity`, module Gradle | Implemented |
| T-02 | Implement onboarding/profile | `OnboardingFlow`, `GameViewModel`, repository | Implemented |
| T-03 | Implement campaign screens/content | `GameContent`, campaign ViewModel/screens | Implemented |
| T-04 | Implement standard puzzle modes | `PuzzleEngine`, `PuzzleViewModel`, `PuzzleScreen` | Implemented |
| T-05 | Implement tactical grid engine | `TacticalGridPuzzleEngine` | Test-covered |
| T-06 | Implement hacking terminal | `HackingTerminal`, conduit models | Test-covered |
| T-07 | Implement Room persistence | Entities, DAOs, database, repository | Implemented |
| T-08 | Implement DataStore preferences | Preference keys/flows and integration tests | Test-covered |
| T-09 | Implement scoring/progression | `ScoringEngine`, `ProgressionEngine` | Implemented |
| T-10 | Implement feedback/lifecycle | Audio, haptics, notifications, lifecycle observer | Implemented; external behavior unverified |
| T-11 | Add core unit tests | Tactical grid, hacking, ViewModels, DataStore, lifecycle | Implemented |
| T-12 | Create repository documentation | README and supporting documents | Implemented |

## In progress

None is explicitly marked by the repository. There is no issue/tracker evidence identifying active implementation tasks.

## Pending

| Priority | ID | Task | Dependencies | Verification needed |
|---|---|---|---|---|
| High | P-01 | Commit Gradle wrapper executable/JAR | Determine approved wrapper strategy | Run unit/build tasks |
| High | P-02 | Add Room migration 1→future versions | Existing migration policy | Migration tests |
| High | P-03 | Execute and publish test results | Gradle wrapper or toolchain | Local/build environment results |
| High | P-04 | Add gameplay screenshots and UI tests | Emulator/device | Screenshot matrix |
| Medium | P-05 | Consolidate duplicate persistence state | Room/DataStore ownership review | Restart/sync tests |
| Medium | P-06 | Add accessibility audit | Compose implementation | TalkBack/contrast/target tests |
| Medium | P-07 | Add CI workflow | Stable Gradle wrapper | Build/test/dependency scans |
| Medium | P-08 | Remove or connect declared Retrofit/Moshi dependencies | Product/API decision | Source/API verification |
| Medium | P-09 | Replace destructive Room migration fallback | Migration design | Fresh/upgrade database tests |
| Low | P-10 | Add cloud/remote leaderboard only if approved | Backend/API design | Integration/deployment evidence |
| Low | P-11 | Add external AI integration only if approved | API/provider design | Credentials and integration tests |

## Known defects and risks

| Area | Severity | Known evidence | Status |
|---|---|---|---|
| Build reproducibility | High | Wrapper files absent | Known |
| Room upgrades | High | `fallbackToDestructiveMigration()` | Known |
| Test execution | Medium | Gradle executable unavailable in current session | Environment limitation |
| Remote integrations | Medium | Dependencies declared without client implementation | Known unimplemented |
| Gameplay screenshots | Low | None committed | Known |
| Accessibility | Medium | No formal audit tests | Unknown |
| Release signing | Medium | Keystore variables external | Unverified |

## Dependencies

P-01 enables reliable P-03 and P-07. P-02 depends on P-01 for migration test execution. P-05 is prerequisite to a single persistence authority. P-08 requires an approved API design before implementation.

## Suggested next actions

1. Generate/commit the Gradle wrapper.
2. Run `testDebugUnitTest` and `assembleDebug`.
3. Replace destructive-only database fallback if users may upgrade across releases.
4. Add campaign and DataStore restart acceptance tests.
5. Add UI/screenshot and accessibility verification.
