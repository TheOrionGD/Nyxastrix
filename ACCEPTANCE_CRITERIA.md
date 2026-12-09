# Nyxastrix Acceptance Criteria

## Status labels

- **Verified source:** implementation exists and the source behavior is directly reviewed.
- **Test-covered:** an existing test targets the behavior.
- **Partial:** implementation exists but verification or integration is incomplete.
- **Unverified:** no local run/build evidence is available.
- **Not implemented:** no source implementation exists.

Related: [PRD](PRD.md) · [Task tracking](TASK.md) · [Testing section in README](README.md).

## AC-01: Application build

**Preconditions:** Android Studio/JDK/SDK 36 available; dependencies can resolve.

- The Gradle project contains `:app`.
- Debug and release variants exist.
- `compileSdk/targetSdk` are 36 and `minSdk` is 24.

**Status:** Partial because no Gradle wrapper is committed and build execution was unavailable in the current environment.

## AC-02: App startup

**Preconditions:** API 24+ Android device/emulator.

- `SplashActivity` launches first.
- Preloading completes and `MainActivity` opens.
- First launch shows onboarding until tutorial completion.
- Returning launch shows the main hub.

**Status:** Source verified; runtime unverified.

## AC-03: Agent onboarding

**Positive:** Callsign/name/avatar input updates profile and tutorial completion.

**Negative:** Blank profile fields fall back to existing player values.

**Status:** Source verified; UI test unverified.

## AC-04: Campaign and mission flow

**Positive:** Available mission opens briefing and puzzle; completing mission records score, stars, accuracy, evidence, XP, credits, and unlocks next mission.

**Negative:** Locked missions remain inaccessible; invalid mission IDs have no selected mission.

**Status:** Implemented; positive/negative runtime unverified.

## AC-05: Signal decode

**Positive:** Frequency/phase alignment within engine tolerances and a lock action completes the puzzle.

**Negative:** Misalignment increments mistakes and does not complete.

**Edge:** Timer expiration fails the active puzzle.

**Status:** Implemented; source verified.

## AC-06: Packet route

**Positive:** Route from source to target using valid edges and minimum safe hops succeeds.

**Negative:** Compromised nodes, disconnected steps, or incomplete routes return validation failures.

**Status:** Implemented; source verified.

## AC-07: Memory breach

**Positive:** Entered sequence matches generated sequence.

**Negative:** Wrong sequence increments mistakes.

**Edge:** Sequence length/options depend on difficulty/player level.

**Status:** Implemented; source verified.

## AC-08: Cipher and terminal puzzles

**Positive:** Correct text/command sequence completes the active puzzle.

**Negative:** Invalid text/commands produce errors and do not advance.

**Status:** Implemented; source verified.

## AC-09: Tactical grid

**Positive:** Selection, probe, scan, analysis, hazard disarming, action-point reset, and clue completion update state.

**Negative:** Invalid positions or insufficient AP fail action.

**Edge:** Exceeding maximum turns causes defeat.

**Status:** Test-covered in `TacticalGridPuzzleEngineTest` and `GameStateViewModelTest`.

## AC-10: Hacking terminal

**Positive:** Rotations establish stream paths and aligned protocol streams complete the terminal.

**Negative:** Blocked or misrotated cells reject connections.

**Edge:** Protocol timer expiration fails the operation.

**Status:** Test-covered in `HackingTerminalTest`.

## AC-11: Persistence

**Positive:** Room and DataStore state save and load after normal restart.

**Negative:** DataStore IO read exceptions emit empty preferences rather than propagating.

**Edge:** Room schema upgrade uses destructive fallback and may erase incompatible state.

**Status:** Test-covered for preference behavior; Room migration unverified.

## AC-12: Lifecycle interruption

**Positive:** Background pauses tactical timer and foreground restores remaining time.

**Negative:** The timer does not continue in the background.

**Edge:** Game-over state is not resumed.

**Status:** Test-covered in `GameLifecycleObserverTest`.

## AC-13: Settings and appearance

**Positive:** Theme, animation, glitch, haptic, and density settings affect Compose behavior and persist where configured.

**Negative:** No formal accessibility audit or screenshot verification exists.

**Status:** Partial/unverified.

## AC-14: Remote API and authentication

**Positive:** Not applicable; no remote API exists.

**Negative:** The app must not claim login, cloud save, remote leaderboard, webhooks, or external AI behavior.

**Status:** Not implemented.
