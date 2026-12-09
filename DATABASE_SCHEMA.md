# Nyxastrix Database Schema

## Database technologies

The verified database technology is AndroidX Room over SQLite. The database implementation is [NyxastrixDatabase.kt](app/src/main/java/com/example/data/local/NyxastrixDatabase.kt).

Additional reactive preferences are stored by AndroidX DataStore Preferences.

Related: [Architecture](ARCHITECTURE.md) · [Technology stack](TECH_STACK.md) · [DataStore source](app/src/main/java/com/example/data/datastore/DataStoreManager.kt).

| Item | Verified value |
|---|---|
| Database name | `nyxastrix_game_db` |
| Room schema version | 1 |
| Exported schema | false |
| Migration policy | `fallbackToDestructiveMigration()` |

## Entities and fields

All entity definitions are in [Entities.kt](app/src/main/java/com/example/data/local/Entities.kt).

### `player_profile`

Primary key: `id`

| Field | Kotlin type | Notes |
|---|---|---|
| `id` | String | Defaults to `local_agent` |
| `callsign` | String | Player callsign |
| `agentName` | String | Agent display name |
| `avatarIndex` | Int | Avatar selection |
| `level` | Int | Profile level |
| `xp` | Int | Total experience |
| `credits` | Int | Currency |
| `intelligence` | Int | Base intelligence stat |
| `analysis` | Int | Base analysis stat |
| `speed` | Int | Base speed stat |
| `defense` | Int | Base defense stat |
| `streak` | Int | Current streak |
| `longestStreak` | Int | Longest streak |
| `isTutorialCompleted` | Boolean | Onboarding state |
| `createdAt` | Long | Unix timestamp milliseconds |

### `mission_progress`

Primary key: `missionId`

| Field | Kotlin type |
|---|---|
| `missionId` | String |
| `status` | String |
| `score` | Int |
| `stars` | Int |
| `accuracy` | Float |
| `timeTakenSeconds` | Int |
| `evidenceFoundCount` | Int |
| `totalEvidenceCount` | Int |
| `optionalCompletedCount` | Int |
| `completedAt` | Long |

Status values are `LOCKED`, `AVAILABLE`, `IN_PROGRESS`, `COMPLETED`, and `PERFECT`.

### `evidence_record`

Primary key: `id`

| Field | Kotlin type |
|---|---|
| `id` | String |
| `missionId` | String |
| `isDiscovered` | Boolean |
| `isMarkedKey` | Boolean |

### `inventory_record`

Primary key: `id`; fields: `isEquipped: Boolean`, `upgradeLevel: Int`.

### `skill_record`

Primary key: `id`; field: `isUnlocked: Boolean`.

### `achievement_record`

Primary key: `id`; fields: `isUnlocked: Boolean`, `unlockedAt: Long?`.

### `daily_challenge_record`

Primary key: `epochDay: Long`; fields: `isCompleted: Boolean`, `bestScore: Int`.

### `app_settings`

Primary key: `id = app_settings`; fields:

`difficulty`, `masterVolume`, `musicVolume`, `sfxVolume`, `hapticsEnabled`, `dailyReminder`, `missionAlerts`, `reducedMotion`, `highContrast`, `textSize`.

### `player_statistics`

Primary key: `id = player_stats`; fields:

`missionsCompleted`, `missionsFailed`, `totalScore`, `highestScore`, `totalPuzzlesSolved`, `totalPuzzlesFailed`, `hintsUsed`, `totalPlayTimeSeconds`, `currentStreak`, `longestStreak`, `totalCreditsEarned`, `totalXpEarned`.

## Relationships

There are no Room foreign-key declarations. Logical references are:

- `mission_progress.missionId` → `Mission.id` in code content
- `evidence_record.missionId` → `Mission.id`
- `inventory_record.id` → inventory content IDs
- `skill_record.id` → skill content IDs
- `achievement_record.id` → achievement content IDs

## DataStore preferences

DataStore stores profile identity/progress, tactical XP/level, credits, owned/equipped inventory, upgrade JSON, unlocked skills, solved/discovered clues, and player statistics. Preference keys are declared in [GamePreferencesDataStore.kt](app/src/main/java/com/example/data/datastore/GamePreferencesDataStore.kt).

## Seed data

On first player absence, `GameRepository.seedInitialDataIfNeeded()` seeds:

- One `local_agent` profile
- Mission progress for every `GameContent.MISSIONS`, with first mission available and others locked
- Initial inventory
- Skill records
- Achievement records
- Default settings
- Default statistics

## Safe sample record

```text
player_profile:
  id = "local_agent"
  callsign = "SPECTRE-7"
  agentName = "Agent Nyx"
  level = 1
  xp = 0
  credits = 250
  isTutorialCompleted = false
```

## Data lifecycle

Room and DataStore flows update the UI reactively. Repository writes use `Dispatchers.IO`. Read errors in DataStore emit empty preferences for IO exceptions. Room uses destructive migration fallback for incompatible schema upgrades.

## Data integrity and limitations

- Primary keys prevent conflicting rows for their entity IDs.
- No foreign-key constraints or indexes are declared beyond primary keys.
- Logical mission/content references are not database-enforced.
- Seed/update behavior may differ between Room and DataStore; synchronization is application-managed.
