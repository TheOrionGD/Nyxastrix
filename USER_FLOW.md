# Nyxastrix User Flows

## Roles

| Role | Permissions | Verification |
|---|---|---|
| Local player | Create agent, play missions, earn rewards, customize local profile/settings | Implemented |
| Authenticated account | None | No account system |
| Administrator/server role | None | No backend |

Related: [PRD](PRD.md) · [Acceptance criteria](ACCEPTANCE_CRITERIA.md) · [Architecture](ARCHITECTURE.md).

## Startup

```mermaid
flowchart TD
    A["Launch SplashActivity"] --> B["Preload local state"]
    B --> C["Animate splash"]
    C --> D["Load MainActivity"]
    D --> E{"Tutorial completed?"}
    E -->|No| F["Onboarding"]
    E -->|Yes| G["Main Hub"]
```

## Onboarding journey

1. The app detects `isTutorialCompleted == false`.
2. `OnboardingFlow` asks for callsign, name, and avatar.
3. `GameViewModel.createAgent(...)` updates the player profile.
4. `GameViewModel.completeTutorial()` persists tutorial completion.
5. Navigation switches to the main hub.

There is no registration, password, email verification, login, or account recovery flow.

## Main navigation

```mermaid
flowchart TD
    Hub["Main Hub"] --> Campaign["Campaign Map"]
    Hub --> Quick["Quick Ops"]
    Hub --> Daily["Daily Challenge"]
    Hub --> Agent["Agent Profile"]
    Hub --> Inventory["Inventory"]
    Hub --> Skills["Skills"]
    Hub --> Achievements["Achievements"]
    Hub --> Leaderboard["Leaderboard"]
    Hub --> Settings["Settings"]
    Hub --> Hacking["Hacking Terminal"]

    Campaign --> Briefing["Mission Briefing"]
    Briefing --> Evidence["Evidence Board"]
    Briefing --> Puzzle["Direct Puzzle"]
    Evidence --> Puzzle
    Puzzle --> Result["Mission Result"]
```

## Campaign journey

1. Select a chapter and mission.
2. `CampaignViewModel` loads active mission, tactical intel, evidence, and decisions.
3. Review briefing and choose investigation or direct breach.
4. Complete puzzle-specific actions.
5. Receive a result and scoring breakdown.
6. `GameRepository.recordMissionResult(...)` updates progress, XP, credits, statistics, and next mission availability.

## Evidence journey

1. Open evidence for the active mission.
2. Discover evidence through repository operations.
3. Mark an item as key evidence.
4. Evidence records persist with mission ID and discovery/key flags.

## Puzzle journeys

### Signal Decode

Adjust frequency and phase until alignment thresholds are met, then lock the signal.

### Packet Route

Add nodes to the route and avoid compromised nodes. Validation checks edge continuity, source/target, and minimum safe hops.

### Memory Breach

View the generated digit sequence, hide it, enter the sequence, and compare it with the answer.

### Cipher Lab

Enter the decrypted text for the generated cipher.

### Terminal Challenge

Enter commands in the required sequence and handle invalid syntax.

### Hacking Terminal

Rotate conduit tiles until data streams connect source to target.

## Quick operations

1. Select puzzle type and threat level.
2. `PuzzleViewModel.startQuickOp(...)` initializes 60-second operation state.
3. Complete or fail within the timer.
4. Receive result state and possible rewards.

## Daily challenge

1. Open Daily Challenge.
2. `GameRepository.getDailyChallenge()` generates or selects the date-based challenge.
3. Start the challenge through `PuzzleViewModel.startDailyChallenge(...)`.
4. Completion records daily result and score.

## Session interruption

```mermaid
sequenceDiagram
    participant App
    participant Life as GameLifecycleObserver
    participant VM as GameStateViewModel

    App->>Life: ON_PAUSE / ON_STOP
    Life->>VM: onAppBackgrounded()
    VM->>VM: Pause timer and preserve state
    App->>Life: ON_START / ON_RESUME
    Life->>VM: onAppForegrounded()
    VM->>VM: Restore timer and clear interruption
```

## End of session

There is no remote logout. Closing or backgrounding the app ends the visible session. Data is preserved in Room/DataStore. Users may use the Settings reset operation to reset local progress, subject to repository implementation.
