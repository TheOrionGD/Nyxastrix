package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.content.TacticalQuestionBank
import com.example.data.datastore.*
import com.example.domain.model.TacticalQuestion
import com.example.domain.model.ThreatLevel
import com.example.engine.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * ============================================================================
 * TURN PHASES & ENVIRONMENTAL CHALLENGES
 * ============================================================================
 */
enum class TurnPhase {
    PLAYER_TURN,
    ENVIRONMENTAL_TURN
}

enum class EnvironmentalChallengeType(
    val displayName: String,
    val baseDamage: Int,
    val description: String
) {
    ICE_SENTINEL_COUNTERSTRIKE(
        displayName = "ICE Sentinel Sweep",
        baseDamage = 15,
        description = "Automated grid defenses emit an electrical shock pulse."
    ),
    DATA_STREAM_CORRUPTION(
        displayName = "Corrupted Memory Surge",
        baseDamage = 20,
        description = "Unstable memory registers overload adjacent tactical grid nodes."
    ),
    FIREWALL_REGENERATION(
        displayName = "Security Subroutine Patch",
        baseDamage = 0,
        description = "Network protocols reinforce firewall integrity (+15 FW)."
    ),
    TRACE_GRID_OVERLOAD(
        displayName = "Neural Trace Grid Shock",
        baseDamage = 25,
        description = "Counter-intrusion scanner targets player node directly."
    )
}

/**
 * ============================================================================
 * TACTICAL GRID DATA MODELS
 * ============================================================================
 */
data class GridPosition(val x: Int, val y: Int)

enum class TacticalUnitType(val displayName: String, val iconGlyph: String) {
    AGENT_INFILTRATOR("Infiltrator", "Ω"),
    DECRYPTION_PROBE("Decryption Probe", "⎔"),
    DEFENSE_RELAY("Defense Relay", "🛡"),
    NEURAL_RIG("Neural Rig", "⚡")
}

data class TacticalUnit(
    val id: String,
    val name: String,
    val position: GridPosition,
    val unitType: TacticalUnitType,
    val health: Int = 100,
    val maxHealth: Int = 100,
    val apCostToMove: Int = 1,
    val isSelected: Boolean = false
)

enum class PuzzleElementType(val displayName: String, val iconGlyph: String) {
    CIPHER_CORE("Cipher Core", "⚿"),
    DATA_NODE("Data Terminal", "◈"),
    FIREWALL_BARRIER("Firewall Node", "▨"),
    MEMORY_REGISTER("Memory Cache", "💾"),
    ICE_SENTINEL("ICE Sentinel", "▲"),
    GLITCH_CONDUIT("Glitch Conduit", "⚡")
}

data class TacticalPuzzleElement(
    val id: String,
    val name: String,
    val position: GridPosition,
    val type: PuzzleElementType,
    val isSolved: Boolean = false,
    val isHacked: Boolean = false,
    val dataValue: Int = 100,
    val description: String = ""
)

enum class HazardType(val displayName: String, val glyph: String) {
    MALWARE_GLITCH("Malware Glitch", "☣"),
    HIGH_VOLTAGE("Voltage Surge", "⚡"),
    ICE_TRAP("ICE Trap", "❄")
}

data class GridHazard(
    val id: String = UUID.randomUUID().toString(),
    val position: GridPosition,
    val hazardType: HazardType,
    val damage: Int = 15,
    val activeTurnsRemaining: Int = 2
)

/**
 * ============================================================================
 * INVESTIGATION CLUE DATA MODEL
 * ============================================================================
 */
data class InvestigationClue(
    val id: String,
    val title: String,
    val description: String,
    val category: ClueCategory,
    val threatLevel: ThreatLevel = ThreatLevel.NORMAL,
    val isSolved: Boolean = false,
    val solvedAtTurn: Int? = null,
    val unlockedInsight: String = "",
    val isKeyEvidence: Boolean = false,
    val forensicChecksum: String = "",
    val nodeAddress: String = "0x7F",
    val isDiscovered: Boolean = true,
    val discoveredAtTurn: Int? = 1,
    val discoveredSector: GridPosition? = null
)

enum class ClueCategory {
    CIPHER_FRAGMENT,
    MEMORY_LOG,
    NETWORK_TRACE,
    NEURAL_SCHEMATIC,
    ROOT_SIGNATURE
}

/**
 * ============================================================================
 * PLAYER TACTICAL SKILLS SYSTEM
 * ============================================================================
 */
data class TacticalSkill(
    val id: String,
    val name: String,
    val description: String,
    val iconGlyph: String,
    val requiredXp: Int,
    val apCost: Int = 1,
    val cooldownTurns: Int = 2,
    val currentCooldown: Int = 0,
    val isUnlocked: Boolean = false
) {
    val isReady: Boolean
        get() = isUnlocked && currentCooldown == 0
}

/**
 * Tactical puzzle phases and statuses.
 */
enum class TacticalStatus {
    ENGAGED,
    ANALYZING,
    INVESTIGATION_SOLVED,
    SYSTEM_BREACH_SUCCESS,
    SYSTEM_FAILURE_DEFEAT
}

enum class TacticalActionType(val displayName: String, val apCost: Int, val description: String) {
    PROBE_NODE("Probe Node", 1, "Send targeted ping to destabilize firewall (-20 Firewall, +10% Alert)"),
    DECRYPT_SUBROUTINE("Decrypt Subroutine", 1, "Attempt cryptanalysis on the nearest unsolved clue"),
    REBOOT_FIREWALL("Shield Matrix Reboot", 1, "Reinforce buffer matrix (+25 Shield)"),
    SYSTEM_OVERCLOCK("Neural Overclock", 2, "High-intensity surge dealing massive firewall damage (-45 Firewall, +25% Alert)")
}

data class TacticalLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val turn: Int,
    val message: String,
    val severity: LogSeverity = LogSeverity.INFO,
    val timestamp: Long = System.currentTimeMillis()
)

enum class LogSeverity {
    INFO,
    SUCCESS,
    WARNING,
    DANGER,
    GLITCH
}

/**
 * UI State container for the tactical puzzle state.
 */
data class TacticalPuzzleUiState(
    val status: TacticalStatus = TacticalStatus.ENGAGED,
    val currentPhase: TurnPhase = TurnPhase.PLAYER_TURN,
    val playerHealth: Int = 100,
    val maxHealth: Int = 100,
    val shieldIntegrity: Int = 50,
    val maxShield: Int = 50,
    val turnCount: Int = 1,
    val maxTurns: Int = 15,
    val actionPoints: Int = 3,
    val maxActionPoints: Int = 3,
    val turnDurationSeconds: Int = 30,
    val turnTimeRemainingSeconds: Int = 30,
    val isTimerRunning: Boolean = true,
    val isGamePaused: Boolean = false,
    val wasInterruptedByBackground: Boolean = false,
    val backgroundInterruptionTimestamp: Long? = null,
    val firewallIntegrity: Int = 100,
    val maxFirewallIntegrity: Int = 100,
    val countermeasureAlertLevel: Float = 0.15f, // 0.0 to 1.0
    val clues: List<InvestigationClue> = emptyList(),
    val selectedClueId: String? = null,
    val combatLogs: List<TacticalLogEntry> = emptyList(),
    val missionId: String = "m01_tactical_01",
    val operationCallsign: String = "OP: NEURAL BREACH",
    // 2D Tactical Matrix Board
    val gridWidth: Int = 5,
    val gridHeight: Int = 5,
    val playerUnits: List<TacticalUnit> = emptyList(),
    val puzzleElements: List<TacticalPuzzleElement> = emptyList(),
    val activeHazards: List<GridHazard> = emptyList(),
    val selectedCell: GridPosition? = null,
    val selectedUnitId: String? = null,
    val activeEnvironmentalChallenge: String = "",
    // Player Skill & Progression System
    val tacticalXp: Int = 0,
    val tacticalLevel: Int = 1,
    val tacticalSkills: List<TacticalSkill> = GameStateViewModel.defaultTacticalSkills(),
    val isAdversaryJammed: Boolean = false,
    val gridScannedTurns: Int = 0,
    // Persistent DataStore Player Progress, Inventory & Stats
    val playerCallsign: String = "SPECTRE-7",
    val playerAgentName: String = "Agent Nyx",
    val playerCredits: Int = 250,
    val playerXp: Int = 0,
    val playerLevel: Int = 1,
    val equippedItemIds: Set<String> = setOf("item_rig_cyberdeck", "item_icebreaker"),
    val ownedItemIds: Set<String> = setOf(
        "item_rig_cyberdeck",
        "item_icebreaker",
        "item_neuro_scanner",
        "item_shield_matrix",
        "item_quantum_bypass"
    ),
    val itemUpgradeLevels: Map<String, Int> = mapOf(
        "item_rig_cyberdeck" to 1,
        "item_icebreaker" to 1,
        "item_neuro_scanner" to 1,
        "item_shield_matrix" to 1,
        "item_quantum_bypass" to 1
    ),
    val statsPuzzlesSolved: Int = 0,
    val statsTotalScore: Int = 0,
    val statsPerfectBreaches: Int = 0,
    val statsCurrentStreak: Int = 0,
    val statsDamageAbsorbed: Int = 0,
    val statsCluesDecrypted: Int = 0,
    val statsAdversariesJammed: Int = 0,
    val statsFirewallsBreached: Int = 0,
    val isDataLoadedFromDataStore: Boolean = false
) {
    val solvedClues: List<InvestigationClue>
        get() = clues.filter { it.isSolved }

    val solvedClueIds: Set<String>
        get() = clues.filter { it.isSolved }.map { it.id }.toSet()

    val solvedCluesCount: Int
        get() = solvedClues.size

    val totalCluesCount: Int
        get() = clues.size

    val discoveredClues: List<InvestigationClue>
        get() = clues.filter { it.isDiscovered }

    val discoveredCluesCount: Int
        get() = discoveredClues.size

    val xpForNextLevel: Int
        get() = when (tacticalLevel) {
            1 -> 100
            2 -> 250
            3 -> 450
            4 -> 600
            else -> 1000
        }

    val xpInCurrentLevel: Int
        get() = when (tacticalLevel) {
            1 -> tacticalXp
            2 -> tacticalXp - 100
            3 -> tacticalXp - 250
            4 -> tacticalXp - 450
            else -> (tacticalXp - 600).coerceAtLeast(0)
        }

    val levelXpSpan: Int
        get() = when (tacticalLevel) {
            1 -> 100
            2 -> 150
            3 -> 200
            4 -> 150
            else -> 400
        }

    val levelProgressRatio: Float
        get() = (xpInCurrentLevel.toFloat() / levelXpSpan.toFloat()).coerceIn(0f, 1f)

    val turnsRemaining: Int
        get() = max(0, maxTurns - turnCount + 1)

    val healthPercentage: Float
        get() = (playerHealth.toFloat() / maxHealth.toFloat()).coerceIn(0f, 1f)

    val shieldPercentage: Float
        get() = (shieldIntegrity.toFloat() / maxShield.toFloat()).coerceIn(0f, 1f)

    val isAlive: Boolean
        get() = playerHealth > 0

    val isGameOver: Boolean
        get() = status == TacticalStatus.SYSTEM_FAILURE_DEFEAT ||
                status == TacticalStatus.SYSTEM_BREACH_SUCCESS ||
                status == TacticalStatus.INVESTIGATION_SOLVED

    val selectedUnit: TacticalUnit?
        get() = playerUnits.firstOrNull { it.id == selectedUnitId }

    fun isItemEquipped(itemId: String): Boolean = equippedItemIds.contains(itemId)

    fun getItemUpgradeLevel(itemId: String): Int = itemUpgradeLevels[itemId] ?: 1
}

/**
 * ============================================================================
 * GameStateViewModel
 *
 * Manages the tactical puzzle state, including:
 * 1. Player health and shield integrity with real-time damage absorption.
 * 2. Turn-based logic: Switching turns between the player and environmental challenges.
 * 3. Countdown timer for each tactical turn, triggering a failure state if time expires.
 * 4. 2D Tactical Grid visualization where units & puzzle elements are positioned.
 * 5. Solved investigation clues and cryptographic deciphering.
 * ============================================================================
 */
class GameStateViewModel(
    val dataStoreManager: DataStoreManager? = null,
    val dataStore: GamePreferencesDataStore? = null,
    private val soundManager: TacticalSoundManager = TacticalSoundManager.getInstance()
) : ViewModel() {

    // Secondary constructor for backwards compatibility with tests & callers passing GamePreferencesDataStore
    constructor(
        dataStore: GamePreferencesDataStore?,
        soundManager: TacticalSoundManager = TacticalSoundManager.getInstance()
    ) : this(
        dataStoreManager = null,
        dataStore = dataStore,
        soundManager = soundManager
    )

    // Secondary constructors for zero-argument or sound-manager only calls
    constructor(soundManager: TacticalSoundManager) : this(null, null, soundManager)
    constructor() : this(null, null, TacticalSoundManager.getInstance())

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val manager = DataStoreManager.getInstance(context)
            return GameStateViewModel(
                dataStoreManager = manager,
                dataStore = GamePreferencesDataStore.getInstance(context),
                soundManager = TacticalSoundManager.getInstance()
            ) as T
        }
    }

    private val _uiState = MutableStateFlow(
        TacticalPuzzleUiState(
            clues = generateDefaultInvestigationClues(),
            playerUnits = generateDefaultUnits(),
            puzzleElements = generateDefaultPuzzleElements(),
            activeHazards = generateDefaultHazards()
        )
    )
    val uiState: StateFlow<TacticalPuzzleUiState> = _uiState.asStateFlow()

    // Responsive grid-based puzzle engine using StateFlow to track cell states for tactical investigation puzzles
    val tacticalGridEngine: TacticalGridPuzzleEngine = TacticalGridPuzzleEngine(5, 5).apply {
        initializeGrid(5, 5, _uiState.value.clues)
    }
    val gridEngineState: StateFlow<TacticalGridEngineState> = tacticalGridEngine.engineState

    private var turnCountdownJob: Job? = null

    init {
        logAction(
            turn = 1,
            message = "TACTICAL INTERFACE INITIALIZED // NEURAL FEED ONLINE",
            severity = LogSeverity.INFO
        )
        loadDataFromDataStore()
    }

    override fun onCleared() {
        super.onCleared()
        stopTurnTimer()
    }

    /**
     * ============================================================================
     * TURN COUNTDOWN TIMER LOGIC
     * Countdown timer for each tactical turn, triggering a failure state on timeout.
     * ============================================================================
     */

    /**
     * Starts or restarts the turn countdown timer.
     */
    fun startTurnTimer(durationSeconds: Int? = null) {
        turnCountdownJob?.cancel()

        val initialSeconds = durationSeconds ?: _uiState.value.turnDurationSeconds
        _uiState.update {
            it.copy(
                turnTimeRemainingSeconds = initialSeconds,
                isTimerRunning = true
            )
        }

        turnCountdownJob = viewModelScope.launch {
            while (isActive && _uiState.value.turnTimeRemainingSeconds > 0) {
                delay(1000L)
                if (_uiState.value.currentPhase != TurnPhase.PLAYER_TURN || _uiState.value.isGameOver) {
                    break
                }

                val remaining = _uiState.value.turnTimeRemainingSeconds - 1
                _uiState.update { it.copy(turnTimeRemainingSeconds = max(0, remaining)) }

                if (remaining <= 0) {
                    triggerTurnTimeout()
                    break
                }
            }
        }
    }

    /**
     * Pauses the countdown timer without resetting seconds.
     */
    fun pauseTurnTimer() {
        turnCountdownJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = false) }
    }

    /**
     * Resumes the countdown timer from current remaining seconds.
     */
    fun resumeTurnTimer() {
        if (_uiState.value.isGameOver || _uiState.value.currentPhase != TurnPhase.PLAYER_TURN) return
        startTurnTimer(_uiState.value.turnTimeRemainingSeconds)
    }

    /**
     * Handles app moving to background (interruption).
     * Pauses the countdown timer, marks state as interrupted, saves current progress to DataStore
     * so that no state is lost if the process is terminated or paused.
     */
    fun onAppBackgrounded() {
        val wasRunning = _uiState.value.isTimerRunning && !_uiState.value.isGameOver
        pauseTurnTimer()
        _uiState.update {
            it.copy(
                isGamePaused = true,
                wasInterruptedByBackground = wasRunning,
                backgroundInterruptionTimestamp = System.currentTimeMillis()
            )
        }
        // Save state immediately to prevent state loss
        saveCurrentProgressToDataStore()

        logAction(
            turn = _uiState.value.turnCount,
            message = "TACTICAL LINK SUSPENDED // APP ENTERED BACKGROUND // NEURAL STATE PRESERVED",
            severity = LogSeverity.WARNING
        )
    }

    /**
     * Handles app returning to foreground from background.
     * Restores tactical link and resumes turn countdown timer if it was running before interruption.
     */
    fun onAppForegrounded() {
        val shouldResume = _uiState.value.wasInterruptedByBackground && !_uiState.value.isGameOver
        _uiState.update {
            it.copy(
                isGamePaused = false,
                wasInterruptedByBackground = false,
                backgroundInterruptionTimestamp = null
            )
        }
        if (shouldResume && _uiState.value.currentPhase == TurnPhase.PLAYER_TURN) {
            resumeTurnTimer()
        }
        logAction(
            turn = _uiState.value.turnCount,
            message = "TACTICAL LINK RESTORED // APP RETURNED TO FOREGROUND // SYNC ACTIVE",
            severity = LogSeverity.INFO
        )
    }

    /**
     * Explicitly pauses game mechanics, countdown timer, and saves progress.
     */
    fun pauseGame() {
        pauseTurnTimer()
        _uiState.update { it.copy(isGamePaused = true) }
        saveCurrentProgressToDataStore()
        logAction(
            turn = _uiState.value.turnCount,
            message = "TACTICAL SIMULATION PAUSED BY OPERATIVE",
            severity = LogSeverity.INFO
        )
    }

    /**
     * Explicitly resumes game mechanics and countdown timer.
     */
    fun resumeGame() {
        _uiState.update {
            it.copy(
                isGamePaused = false,
                wasInterruptedByBackground = false,
                backgroundInterruptionTimestamp = null
            )
        }
        if (_uiState.value.currentPhase == TurnPhase.PLAYER_TURN && !_uiState.value.isGameOver) {
            resumeTurnTimer()
        }
        logAction(
            turn = _uiState.value.turnCount,
            message = "TACTICAL SIMULATION RESUMED BY OPERATIVE",
            severity = LogSeverity.INFO
        )
    }

    /**
     * Stops the countdown timer.
     */
    fun stopTurnTimer() {
        turnCountdownJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = false) }
    }

    /**
     * Resets the turn timer to full duration.
     */
    fun resetTurnTimer(seconds: Int? = null) {
        val duration = seconds ?: _uiState.value.turnDurationSeconds
        _uiState.update { it.copy(turnTimeRemainingSeconds = duration) }
        startTurnTimer(duration)
    }

    /**
     * Triggers turn timeout failure state when countdown expires.
     */
    fun triggerTurnTimeout() {
        stopTurnTimer()
        soundManager.playAlarmSound()
        soundManager.playGlitchSound()
        _uiState.update { current ->
            current.copy(
                playerHealth = 0,
                turnTimeRemainingSeconds = 0,
                status = TacticalStatus.SYSTEM_FAILURE_DEFEAT
            )
        }

        logAction(
            turn = _uiState.value.turnCount,
            message = "CRITICAL TIMEOUT: Tactical turn duration expired (0s). Neural sync collapsed.",
            severity = LogSeverity.DANGER
        )
    }

    /**
     * ============================================================================
     * TURN-BASED LOGIC: PLAYER & ENVIRONMENTAL CHALLENGES
     * Switches turns between the player and environmental challenges.
     * ============================================================================
     */

    /**
     * Switches turn between the player and environmental challenges.
     * If no target is specified, toggles to the opposite phase.
     */
    fun switchTurn(targetPhase: TurnPhase? = null) {
        if (_uiState.value.isGameOver) return

        val nextPhase = targetPhase ?: when (_uiState.value.currentPhase) {
            TurnPhase.PLAYER_TURN -> TurnPhase.ENVIRONMENTAL_TURN
            TurnPhase.ENVIRONMENTAL_TURN -> TurnPhase.PLAYER_TURN
        }

        // Trigger synth turn switch audio
        soundManager.playTurnSwitchSound(isEnvironmental = nextPhase == TurnPhase.ENVIRONMENTAL_TURN)

        if (nextPhase == TurnPhase.ENVIRONMENTAL_TURN) {
            // Stop player timer during environmental turn
            pauseTurnTimer()
            _uiState.update {
                it.copy(
                    currentPhase = TurnPhase.ENVIRONMENTAL_TURN,
                    actionPoints = 0
                )
            }
            logAction(
                turn = _uiState.value.turnCount,
                message = "ENVIRONMENTAL PHASE ENGAGED // ADVERSARY COUNTERMEASURES CYCLING...",
                severity = LogSeverity.WARNING
            )
            executeEnvironmentalTurn()
        } else {
            // Transition back to Player Turn
            advanceTurn()
        }
    }

    /**
     * Convenience method to conclude player turn and yield to environment.
     */
    fun endPlayerTurn() {
        switchTurn(TurnPhase.ENVIRONMENTAL_TURN)
    }

    /**
     * Executes environmental challenges during the environmental turn:
     * - Dispatches random or queued environmental challenges (ICE strike, memory surge, firewall patch)
     * - Resolves hazards on the grid
     * - Advances game turn and returns control to player.
     */
    fun executeEnvironmentalTurn() {
        if (_uiState.value.isGameOver) return

        val turn = _uiState.value.turnCount

        // Check if Signal Jammer neutralized the adversary phase
        if (_uiState.value.isAdversaryJammed) {
            logAction(
                turn = turn,
                message = "SIGNAL JAMMER INTERCEPT: Adversary countermeasures scrambled and completely suppressed!",
                severity = LogSeverity.SUCCESS
            )
            gainTacticalXp(30, "Adversary Threat Suppression")
            _uiState.update { it.copy(isAdversaryJammed = false, activeEnvironmentalChallenge = "THREAT JAMMED") }
            advanceTurn()
            return
        }

        val challengePool = EnvironmentalChallengeType.values()
        val chosenChallenge = challengePool[turn % challengePool.size]

        _uiState.update { it.copy(activeEnvironmentalChallenge = chosenChallenge.displayName) }

        when (chosenChallenge) {
            EnvironmentalChallengeType.ICE_SENTINEL_COUNTERSTRIKE -> {
                takeDamage(chosenChallenge.baseDamage, "ICE Sentinel Counterstrike")
                logAction(
                    turn = turn,
                    message = "ADVERSARY STRIKE: ${chosenChallenge.displayName} unleashed -${chosenChallenge.baseDamage} damage.",
                    severity = LogSeverity.DANGER
                )
            }
            EnvironmentalChallengeType.DATA_STREAM_CORRUPTION -> {
                takeDamage(chosenChallenge.baseDamage, "Data Stream Corruption")
                logAction(
                    turn = turn,
                    message = "HAZARD SURGE: ${chosenChallenge.displayName} flooded adjacent node conduits (-${chosenChallenge.baseDamage} HP/Shield).",
                    severity = LogSeverity.WARNING
                )
            }
            EnvironmentalChallengeType.FIREWALL_REGENERATION -> {
                _uiState.update { current ->
                    val restored = min(current.maxFirewallIntegrity, current.firewallIntegrity + 15)
                    current.copy(firewallIntegrity = restored)
                }
                logAction(
                    turn = turn,
                    message = "SYSTEM PATCH: Host security repaired firewall (+15% FW). Current: ${_uiState.value.firewallIntegrity}%.",
                    severity = LogSeverity.WARNING
                )
            }
            EnvironmentalChallengeType.TRACE_GRID_OVERLOAD -> {
                takeDamage(chosenChallenge.baseDamage, "Neural Trace Grid Shock")
                logAction(
                    turn = turn,
                    message = "NEURAL SHOCK: Host counter-trace localized player node (-${chosenChallenge.baseDamage} HP).",
                    severity = LogSeverity.DANGER
                )
            }
        }

        // Check if player died during environmental challenge
        if (_uiState.value.isGameOver) {
            stopTurnTimer()
            return
        }

        // Return turn to player with fresh AP and reset timer
        advanceTurn()
    }

    /**
     * Advances to the next player turn, increments turn count, refreshes action points,
     * escalates alert, and resets the countdown timer.
     */
    fun advanceTurn() {
        if (_uiState.value.isGameOver) return

        val nextTurn = _uiState.value.turnCount + 1
        val maxTurns = _uiState.value.maxTurns

        // Check turn limit lockout
        if (nextTurn > maxTurns) {
            stopTurnTimer()
            _uiState.update { current ->
                current.copy(
                    turnCount = nextTurn,
                    actionPoints = 0,
                    status = TacticalStatus.SYSTEM_FAILURE_DEFEAT
                )
            }
            logAction(
                turn = nextTurn,
                message = "SYSTEM LOCKOUT: Maximum turn threshold ($maxTurns) exceeded. Intrusion halted.",
                severity = LogSeverity.DANGER
            )
            return
        }

        // Escalating countermeasure alert
        val newAlert = min(1.0f, _uiState.value.countermeasureAlertLevel + 0.08f)

        // Decrement tactical skill cooldowns & active scanner state
        _uiState.update { current ->
            val updatedSkills = current.tacticalSkills.map { skill ->
                if (skill.currentCooldown > 0) skill.copy(currentCooldown = skill.currentCooldown - 1) else skill
            }
            current.copy(
                turnCount = nextTurn,
                currentPhase = TurnPhase.PLAYER_TURN,
                actionPoints = current.maxActionPoints,
                countermeasureAlertLevel = newAlert,
                activeEnvironmentalChallenge = "",
                tacticalSkills = updatedSkills,
                gridScannedTurns = max(0, current.gridScannedTurns - 1),
                isAdversaryJammed = false
            )
        }

        logAction(
            turn = nextTurn,
            message = "TURN $nextTurn INITIATED // AP RESET TO 3 // Alert Level: ${(newAlert * 100).toInt()}%.",
            severity = LogSeverity.INFO
        )

        // Sync responsive tactical grid engine
        tacticalGridEngine.advanceTurn()

        // Reset and start countdown timer for the new player turn
        startTurnTimer()

        // If countermeasure alert is high (> 80%), automatic retaliation damage occurs
        if (newAlert >= 0.80f) {
            val retaliatoryShock = 12
            takeDamage(retaliatoryShock, "Trace Grid Counter-Shock")
        }
    }

    /**
     * ============================================================================
     * PLAYER HEALTH, SHIELD & ACTIONS
     * ============================================================================
     */

    /**
     * Inflicts damage onto the player. Shield absorbs first; excess damages player health.
     */
    fun takeDamage(amount: Int, reason: String = "Countermeasure Strike") {
        if (_uiState.value.isGameOver) return

        val currentShield = _uiState.value.shieldIntegrity
        val shieldDamage = min(currentShield, amount)
        val remainingDamage = amount - shieldDamage

        val newShield = max(0, currentShield - shieldDamage)
        val newHealth = max(0, _uiState.value.playerHealth - remainingDamage)

        val isDefeated = newHealth <= 0

        _uiState.update { current ->
            current.copy(
                shieldIntegrity = newShield,
                playerHealth = newHealth,
                status = if (isDefeated) TacticalStatus.SYSTEM_FAILURE_DEFEAT else current.status
            )
        }

        if (shieldDamage > 0) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "SHIELD BUFFER: -$shieldDamage integrity absorbed from $reason.",
                severity = LogSeverity.WARNING
            )
        }

        // Persist absorbed damage telemetry to DataStore
        val totalAbsorbed = shieldDamage + remainingDamage
        if (totalAbsorbed > 0) {
            _uiState.update { it.copy(statsDamageAbsorbed = it.statsDamageAbsorbed + totalAbsorbed) }
            viewModelScope.launch {
                dataStore?.incrementDamageAbsorbed(totalAbsorbed)
                dataStoreManager?.incrementDamageAbsorbed(totalAbsorbed)
            }
        }

        if (remainingDamage > 0) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "CRITICAL BREACH: -$remainingDamage HP sustained! Health: $newHealth/${_uiState.value.maxHealth}.",
                severity = LogSeverity.DANGER
            )
        }

        if (remainingDamage > 0 || shieldDamage > 0) {
            soundManager.playHealthReductionSound(amount)
            soundManager.playGlitchSound()
            if (newHealth in 1..30) {
                soundManager.playAlarmSound()
            }
        }

        if (isDefeated) {
            stopTurnTimer()
            soundManager.playAlarmSound()
            soundManager.playGlitchSound()
            logAction(
                turn = _uiState.value.turnCount,
                message = "FATAL NEURAL OVERLOAD // SYSTEM FAILURE: Player neutralized.",
                severity = LogSeverity.DANGER
            )
        }
    }

    /**
     * Restores player health up to maxHealth.
     */
    fun heal(amount: Int) {
        if (_uiState.value.isGameOver) return

        _uiState.update { current ->
            val healed = min(current.maxHealth, current.playerHealth + amount)
            current.copy(playerHealth = healed)
        }

        logAction(
            turn = _uiState.value.turnCount,
            message = "BIO-PATCH APPLIED: +$amount HP restored. Health: ${_uiState.value.playerHealth}/${_uiState.value.maxHealth}.",
            severity = LogSeverity.SUCCESS
        )
    }

    /**
     * Repairs shield integrity up to maxShield.
     */
    fun repairShield(amount: Int) {
        if (_uiState.value.isGameOver) return

        _uiState.update { current ->
            val repaired = min(current.maxShield, current.shieldIntegrity + amount)
            current.copy(shieldIntegrity = repaired)
        }

        logAction(
            turn = _uiState.value.turnCount,
            message = "SHIELD REBOOT: +$amount integrity reinforced. Shield: ${_uiState.value.shieldIntegrity}/${_uiState.value.maxShield}.",
            severity = LogSeverity.INFO
        )
    }

    /**
     * Attempts to spend action points for a tactical maneuver.
     */
    fun spendActionPoint(cost: Int = 1): Boolean {
        if (_uiState.value.isGameOver || _uiState.value.currentPhase != TurnPhase.PLAYER_TURN) return false

        val currentAP = _uiState.value.actionPoints
        if (currentAP < cost) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "ACTION REJECTED: Insufficient Action Points ($currentAP < $cost AP needed).",
                severity = LogSeverity.WARNING
            )
            return false
        }

        _uiState.update { it.copy(actionPoints = currentAP - cost) }
        return true
    }

    /**
     * Solves an investigation clue, recording the solve turn,
     * dealing firewall damage, and checking for victory conditions.
     */
    fun solveClue(clueId: String) {
        if (_uiState.value.status == TacticalStatus.SYSTEM_FAILURE_DEFEAT) return

        var solvedClueTitle = ""
        var wasAlreadySolved = false

        _uiState.update { current ->
            val updatedClues = current.clues.map { clue ->
                if (clue.id == clueId) {
                    if (clue.isSolved) {
                        wasAlreadySolved = true
                        clue
                    } else {
                        solvedClueTitle = clue.title
                        clue.copy(
                            isSolved = true,
                            solvedAtTurn = current.turnCount
                        )
                    }
                } else {
                    clue
                }
            }

            if (wasAlreadySolved) {
                return@update current
            }

            // Reward: damage enemy firewall by 35% and repair 10 shield
            val newFirewall = max(0, current.firewallIntegrity - 35)
            val newShield = min(current.maxShield, current.shieldIntegrity + 10)

            // Check if all clues or key clues are solved
            val allSolved = updatedClues.isNotEmpty() && updatedClues.all { it.isSolved }
            val allKeySolved = updatedClues.filter { it.isKeyEvidence }.all { it.isSolved }

            val newStatus = when {
                allSolved -> TacticalStatus.SYSTEM_BREACH_SUCCESS
                allKeySolved -> TacticalStatus.INVESTIGATION_SOLVED
                newFirewall <= 0 -> TacticalStatus.SYSTEM_BREACH_SUCCESS
                else -> current.status
            }

            current.copy(
                clues = updatedClues,
                firewallIntegrity = newFirewall,
                shieldIntegrity = newShield,
                status = newStatus
            )
        }

        if (wasAlreadySolved) return

        gainTacticalXp(75, "Cryptographic Clue Decrypted: [$solvedClueTitle]")

        logAction(
            turn = _uiState.value.turnCount,
            message = "INVESTIGATION CLUE DECRYPTED: [$solvedClueTitle]. Firewall compromised (-35%).",
            severity = LogSeverity.SUCCESS
        )

        // Persist solved clue and decrypted count to DataStore Preferences
        autoSavePlayerData()

        val currentStatus = _uiState.value.status
        if (currentStatus == TacticalStatus.INVESTIGATION_SOLVED) {
            stopTurnTimer()
            gainTacticalXp(100, "All Key Investigation Clues Resolved")
            logAction(
                turn = _uiState.value.turnCount,
                message = "CRITICAL INTEL SECURED: All key investigation clues solved! Objective achieved.",
                severity = LogSeverity.SUCCESS
            )
        } else if (currentStatus == TacticalStatus.SYSTEM_BREACH_SUCCESS) {
            stopTurnTimer()
            gainTacticalXp(120, "Host Firewall Shattered")
            logAction(
                turn = _uiState.value.turnCount,
                message = "TOTAL SYSTEM COMPROMISE: Firewall shattered. Neural gateway unlocked.",
                severity = LogSeverity.SUCCESS
            )
        }
    }

    /**
     * Marks or unmarks a clue as key evidence.
     */
    fun toggleKeyEvidence(clueId: String, isKey: Boolean) {
        _uiState.update { current ->
            val updated = current.clues.map { clue ->
                if (clue.id == clueId) clue.copy(isKeyEvidence = isKey) else clue
            }
            current.copy(clues = updated)
        }
    }

    /**
     * Selects an investigation clue for active inspection.
     */
    fun selectClue(clueId: String?) {
        _uiState.update { it.copy(selectedClueId = clueId) }
    }

    /**
     * Executes a tactical action using Action Points.
     */
    fun executeTacticalAction(action: TacticalActionType) {
        if (!spendActionPoint(action.apCost)) return

        when (action) {
            TacticalActionType.PROBE_NODE -> {
                val dmg = 20
                _uiState.update { current ->
                    val nextFw = max(0, current.firewallIntegrity - dmg)
                    val nextAlert = min(1f, current.countermeasureAlertLevel + 0.10f)
                    current.copy(
                        firewallIntegrity = nextFw,
                        countermeasureAlertLevel = nextAlert,
                        status = if (nextFw <= 0) TacticalStatus.SYSTEM_BREACH_SUCCESS else current.status
                    )
                }
                gainTacticalXp(25, "Node Probe Execution")
                logAction(
                    turn = _uiState.value.turnCount,
                    message = "TACTICAL PROBE: Firewall damaged (-$dmg%). Alert increased.",
                    severity = LogSeverity.INFO
                )
            }
            TacticalActionType.DECRYPT_SUBROUTINE -> {
                val nextUnsolved = _uiState.value.clues.firstOrNull { it.isDiscovered && !it.isSolved }
                    ?: _uiState.value.clues.firstOrNull { !it.isSolved }
                if (nextUnsolved != null) {
                    if (!nextUnsolved.isDiscovered) {
                        _uiState.update { current ->
                            current.copy(clues = current.clues.map { if (it.id == nextUnsolved.id) it.copy(isDiscovered = true) else it })
                        }
                    }
                    solveClue(nextUnsolved.id)
                    gainTacticalXp(40, "Subroutine Decryption")
                } else {
                    logAction(
                        turn = _uiState.value.turnCount,
                        message = "CRYPTANALYSIS: All available investigation subroutines already decrypted.",
                        severity = LogSeverity.INFO
                    )
                }
            }
            TacticalActionType.REBOOT_FIREWALL -> {
                repairShield(25)
                gainTacticalXp(20, "Shield Reboot Calibration")
            }
            TacticalActionType.SYSTEM_OVERCLOCK -> {
                val dmg = 45
                _uiState.update { current ->
                    val nextFw = max(0, current.firewallIntegrity - dmg)
                    val nextAlert = min(1f, current.countermeasureAlertLevel + 0.25f)
                    current.copy(
                        firewallIntegrity = nextFw,
                        countermeasureAlertLevel = nextAlert,
                        status = if (nextFw <= 0) TacticalStatus.SYSTEM_BREACH_SUCCESS else current.status
                    )
                }
                gainTacticalXp(50, "Neural Overclock Surge")
                logAction(
                    turn = _uiState.value.turnCount,
                    message = "NEURAL OVERCLOCK: High-yield surge hit firewall (-$dmg%). Heavy alert spike (+25%).",
                    severity = LogSeverity.GLITCH
                )
            }
        }
    }

    /**
     * ============================================================================
     * PLAYER SKILLS & EXPERIENCE PROGRESSION SYSTEM
     * ============================================================================
     */

    /**
     * Grants tactical experience points, automatically recalculating tactical level
     * and checking for unlocked abilities like 'Grid Scanner' and 'Signal Jammer'.
     */
    fun gainTacticalXp(amount: Int, reason: String) {
        if (amount <= 0) return

        val prevXp = _uiState.value.tacticalXp
        val prevLevel = _uiState.value.tacticalLevel
        val newXp = prevXp + amount

        val newLevel = when {
            newXp >= 600 -> 5
            newXp >= 450 -> 4
            newXp >= 250 -> 3
            newXp >= 100 -> 2
            else -> 1
        }

        // Auto-unlock skills matching required XP or keep existing unlocked state
        _uiState.update { current ->
            val updatedSkills = current.tacticalSkills.map { skill ->
                if (newXp >= skill.requiredXp) skill.copy(isUnlocked = true) else skill
            }
            current.copy(
                tacticalXp = newXp,
                tacticalLevel = newLevel,
                tacticalSkills = updatedSkills
            )
        }

        logAction(
            turn = _uiState.value.turnCount,
            message = "+$amount XP: $reason (Total: $newXp XP | Level $newLevel)",
            severity = LogSeverity.SUCCESS
        )

        // Persist tactical experience and unlocked abilities to DataStore Preferences
        autoSavePlayerData()

        if (newLevel > prevLevel) {
            soundManager.playTacticalBeep()
            logAction(
                turn = _uiState.value.turnCount,
                message = "★ OPERATOR PROMOTION: Reached Tactical Level $newLevel! New matrix abilities ready.",
                severity = LogSeverity.SUCCESS
            )
        }
    }

    /**
     * Unlocks a tactical skill if player has required experience.
     */
    fun unlockTacticalSkill(skillId: String): Boolean {
        val skill = _uiState.value.tacticalSkills.firstOrNull { it.id == skillId } ?: return false
        if (skill.isUnlocked) return true

        if (_uiState.value.tacticalXp < skill.requiredXp) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "UNLOCK LOCKED: ${skill.name} requires ${skill.requiredXp} XP (Current: ${_uiState.value.tacticalXp} XP).",
                severity = LogSeverity.WARNING
            )
            return false
        }

        _uiState.update { current ->
            val updated = current.tacticalSkills.map {
                if (it.id == skillId) it.copy(isUnlocked = true) else it
            }
            current.copy(tacticalSkills = updated)
        }

        soundManager.playTacticalBeep()
        logAction(
            turn = _uiState.value.turnCount,
            message = "ABILITY UNLOCKED: [${skill.name}] online! AP Cost: ${skill.apCost}.",
            severity = LogSeverity.SUCCESS
        )
        return true
    }

    /**
     * Activates an unlocked tactical ability (e.g. 'Grid Scanner' or 'Signal Jammer').
     */
    fun activateTacticalSkill(skillId: String): Boolean {
        if (_uiState.value.isGameOver || _uiState.value.currentPhase != TurnPhase.PLAYER_TURN) return false

        val skill = _uiState.value.tacticalSkills.firstOrNull { it.id == skillId } ?: return false

        if (!skill.isUnlocked) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "ABILITY UNAVAILABLE: ${skill.name} is not unlocked yet.",
                severity = LogSeverity.WARNING
            )
            return false
        }

        if (skill.currentCooldown > 0) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "ABILITY COOLING DOWN: ${skill.name} ready in ${skill.currentCooldown} turn(s).",
                severity = LogSeverity.WARNING
            )
            return false
        }

        if (!spendActionPoint(skill.apCost)) {
            return false
        }

        // Apply skill cooldown
        _uiState.update { current ->
            val updated = current.tacticalSkills.map {
                if (it.id == skillId) it.copy(currentCooldown = it.cooldownTurns) else it
            }
            current.copy(tacticalSkills = updated)
        }

        when (skillId) {
            "grid_scanner" -> {
                // Reveal all hidden clues & hazards and highlight nearest unsolved clue
                soundManager.playTacticalBeep()
                _uiState.update { current ->
                    val discoveredClues = current.clues.map { it.copy(isDiscovered = true) }
                    current.copy(
                        clues = discoveredClues,
                        gridScannedTurns = 2
                    )
                }
                gainTacticalXp(30, "Grid Scanner Matrix Sweep")
                logAction(
                    turn = _uiState.value.turnCount,
                    message = "GRID SCANNER DEPLOYED: Subsurface radar swept 25 sectors. All hidden clues & hazards revealed!",
                    severity = LogSeverity.SUCCESS
                )
            }
            "signal_jammer" -> {
                // Reduces alert level by 30% and jams enemy response for next environmental phase
                soundManager.playGlitchSound()
                _uiState.update { current ->
                    val nextAlert = max(0f, current.countermeasureAlertLevel - 0.30f)
                    current.copy(
                        countermeasureAlertLevel = nextAlert,
                        isAdversaryJammed = true
                    )
                }
                gainTacticalXp(35, "Adversary Signal Scrambler")
                viewModelScope.launch {
                    dataStore?.incrementAdversaryJammed()
                }
                logAction(
                    turn = _uiState.value.turnCount,
                    message = "SIGNAL JAMMER ACTIVE: Wideband interference engaged (-30% Alert Level). Next adversary counterstrike neutralized!",
                    severity = LogSeverity.SUCCESS
                )
            }
            "neural_surge" -> {
                repairShield(25)
                _uiState.update { current ->
                    val nextAp = min(current.maxActionPoints, current.actionPoints + 1)
                    current.copy(actionPoints = nextAp)
                }
                gainTacticalXp(25, "Neural Surge Reroute")
                logAction(
                    turn = _uiState.value.turnCount,
                    message = "NEURAL SURGE ENGAGED: +25 Shield reinforced & 1 Action Point restored!",
                    severity = LogSeverity.SUCCESS
                )
            }
            "firewall_siphon" -> {
                soundManager.playGlitchSound()
                val drainAmount = 30
                _uiState.update { current ->
                    val nextFw = max(0, current.firewallIntegrity - drainAmount)
                    val nextShield = min(current.maxShield, current.shieldIntegrity + 20)
                    current.copy(
                        firewallIntegrity = nextFw,
                        shieldIntegrity = nextShield,
                        status = if (nextFw <= 0) TacticalStatus.SYSTEM_BREACH_SUCCESS else current.status
                    )
                }
                gainTacticalXp(40, "Firewall Siphon Extraction")
                viewModelScope.launch {
                    dataStore?.incrementFirewallsBreached()
                }
                logAction(
                    turn = _uiState.value.turnCount,
                    message = "FIREWALL SIPHON: Extracted -$drainAmount% FW integrity into defensive shields (+20 Shield).",
                    severity = LogSeverity.SUCCESS
                )
            }
        }

        return true
    }

    /**
     * Discovers an investigation clue from interacting with a grid tile.
     */
    fun discoverClueFromTile(position: GridPosition): InvestigationClue? {
        val matchingClue = _uiState.value.clues.firstOrNull {
            !it.isDiscovered && (it.discoveredSector == position || it.discoveredSector == null)
        } ?: _uiState.value.clues.firstOrNull { !it.isDiscovered }

        if (matchingClue != null) {
            _uiState.update { current ->
                val updatedClues = current.clues.map { clue ->
                    if (clue.id == matchingClue.id) {
                        clue.copy(
                            isDiscovered = true,
                            discoveredAtTurn = current.turnCount,
                            discoveredSector = position
                        )
                    } else {
                        clue
                    }
                }
                current.copy(clues = updatedClues)
            }

            gainTacticalXp(25, "New Investigation Clue Discovered")
            soundManager.playTacticalBeep()

            val colLabel = ('A' + position.x).toString()
            val rowLabel = (position.y + 1).toString()
            logAction(
                turn = _uiState.value.turnCount,
                message = "CLUE DETECTED AT [$colLabel$rowLabel]: [${matchingClue.title}] forensic node synced into Clue Log.",
                severity = LogSeverity.SUCCESS
            )
            return matchingClue
        }
        return null
    }

    /**
     * ============================================================================
     * TACTICAL GRID INTERACTIONS
     * ============================================================================
     */

    fun selectCell(position: GridPosition?) {
        if (position != null) {
            soundManager.playTacticalBeep()
            discoverClueFromTile(position)
            tacticalGridEngine.selectCell(position)
        }
        _uiState.update { it.copy(selectedCell = position) }
    }

    /**
     * Probes an individual sector on the responsive tactical grid.
     */
    fun probeGridSector(position: GridPosition): EngineActionResult {
        val result = tacticalGridEngine.probeCell(position)
        if (result.isSuccess) {
            soundManager.playTacticalBeep()
            gainTacticalXp(20, "Grid Sector Probed")
            logAction(_uiState.value.turnCount, result.message, LogSeverity.INFO)
            if (result is EngineActionResult.Probed && result.cellState.isClueCell) {
                result.cellState.clueId?.let { id ->
                    _uiState.update { current ->
                        current.copy(clues = current.clues.map { if (it.id == id) it.copy(isDiscovered = true) else it })
                    }
                }
            }
        } else {
            soundManager.playGlitchSound()
            logAction(_uiState.value.turnCount, result.message, LogSeverity.WARNING)
        }
        return result
    }

    /**
     * Conducts forensic cryptanalysis on a clue node.
     */
    fun analyzeGridForensics(position: GridPosition): EngineActionResult {
        val result = tacticalGridEngine.analyzeForensics(position)
        if (result.isSuccess) {
            soundManager.playTacticalBeep()
            gainTacticalXp(50, "Investigation Clue Forensic Decryption")
            if (result is EngineActionResult.ClueSolved) {
                solveClue(result.clueId)
            }
            logAction(_uiState.value.turnCount, result.message, LogSeverity.SUCCESS)
        } else {
            soundManager.playGlitchSound()
            logAction(_uiState.value.turnCount, result.message, LogSeverity.WARNING)
        }
        return result
    }

    /**
     * Opens a tactical forensic interrogation question for the target grid sector.
     * Uses randomly selected questions from the 100-question pool.
     */
    fun openForensicQuestion(position: GridPosition): TacticalQuestion? {
        return tacticalGridEngine.startForensicQuery(position)
    }

    /**
     * Dismisses active forensic question dialog.
     */
    fun dismissForensicQuestion() {
        tacticalGridEngine.dismissForensicQuery()
    }

    /**
     * Evaluates player's answer to the forensic question.
     * Rewards XP, solves clue, and logs action on correct answer.
     * Incurs health damage and alert penalty on incorrect answer.
     */
    fun submitForensicAnswer(optionIndex: Int): EngineActionResult {
        val result = tacticalGridEngine.answerForensicQuery(optionIndex)
        if (result.isSuccess) {
            soundManager.playTacticalBeep()
            gainTacticalXp(75, "Forensic Query Authentication")
            if (result is EngineActionResult.ClueSolved) {
                solveClue(result.clueId)
            }
            logAction(_uiState.value.turnCount, result.message, LogSeverity.SUCCESS)
        } else {
            soundManager.playGlitchSound()
            takeDamage(10, "Forensic Decryption Fault")
            logAction(_uiState.value.turnCount, result.message, LogSeverity.WARNING)
        }
        return result
    }

    /**
     * Randomly samples and deploys a fresh set of investigation clues
     * dynamically drawn from the 100 questions in TacticalQuestionBank.
     */
    fun randomizeInvestigationClues(count: Int = 4) {
        val randomClues = TacticalQuestionBank.generateRandomInvestigationClues(count)
        _uiState.update { current ->
            current.copy(
                clues = randomClues
            )
        }
        tacticalGridEngine.initializeGrid(
            width = tacticalGridEngine.engineState.value.gridWidth,
            height = tacticalGridEngine.engineState.value.gridHeight,
            clues = randomClues
        )
        logAction(
            _uiState.value.turnCount,
            "TACTICAL SECTOR RECONFIGURED: $count questions dispatched from Question Bank.",
            LogSeverity.INFO
        )
    }

    /**
     * Disarms a hazard anomaly detected on the grid.
     */
    fun disarmGridHazard(position: GridPosition): EngineActionResult {
        val result = tacticalGridEngine.disarmHazard(position)
        if (result.isSuccess) {
            soundManager.playTacticalBeep()
            gainTacticalXp(30, "Grid Hazard Neutralized")
            logAction(_uiState.value.turnCount, result.message, LogSeverity.SUCCESS)
        } else {
            soundManager.playGlitchSound()
            logAction(_uiState.value.turnCount, result.message, LogSeverity.WARNING)
        }
        return result
    }

    /**
     * Sweeps subsurface radar scan across adjacent sectors.
     */
    fun sweepGridRadar(center: GridPosition, radius: Int = 1): EngineActionResult {
        val result = tacticalGridEngine.sweepRadarScan(center, radius)
        if (result.isSuccess) {
            soundManager.playTacticalBeep()
            gainTacticalXp(25, "Radar Matrix Sweep")
            logAction(_uiState.value.turnCount, result.message, LogSeverity.INFO)
        }
        return result
    }

    fun selectUnit(unitId: String?) {
        if (unitId != null) {
            soundManager.playTacticalBeep()
        }
        _uiState.update { current ->
            val updatedUnits = current.playerUnits.map { unit ->
                unit.copy(isSelected = unit.id == unitId)
            }
            current.copy(
                selectedUnitId = unitId,
                playerUnits = updatedUnits,
                selectedCell = updatedUnits.firstOrNull { it.id == unitId }?.position ?: current.selectedCell
            )
        }
    }

    /**
     * Moves the currently selected unit to target position on the board.
     */
    fun moveSelectedUnit(target: GridPosition): Boolean {
        if (_uiState.value.isGameOver || _uiState.value.currentPhase != TurnPhase.PLAYER_TURN) return false

        val selectedUnit = _uiState.value.selectedUnit ?: return false

        // Check bounds
        if (target.x !in 0 until _uiState.value.gridWidth || target.y !in 0 until _uiState.value.gridHeight) {
            return false
        }

        // Check adjacency (Manhattan distance == 1)
        val dist = abs(selectedUnit.position.x - target.x) + abs(selectedUnit.position.y - target.y)
        if (dist != 1) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "MOVEMENT REJECTED: Target sector is out of unit stride range (1 sector).",
                severity = LogSeverity.WARNING
            )
            return false
        }

        // Check if destination is blocked by another unit or firewall barrier
        val isBlockedByUnit = _uiState.value.playerUnits.any { it.position == target }
        val isBlockedByBarrier = _uiState.value.puzzleElements.any {
            it.position == target && it.type == PuzzleElementType.FIREWALL_BARRIER && !it.isSolved
        }

        if (isBlockedByUnit || isBlockedByBarrier) {
            logAction(
                turn = _uiState.value.turnCount,
                message = "MOVEMENT BLOCKED: Sector is occupied or blocked by firewall barrier.",
                severity = LogSeverity.WARNING
            )
            return false
        }

        // Spend AP
        if (!spendActionPoint(selectedUnit.apCostToMove)) {
            return false
        }

        // Play tactical move beep
        soundManager.playTacticalBeep()

        // Move unit
        _uiState.update { current ->
            val updatedUnits = current.playerUnits.map { unit ->
                if (unit.id == selectedUnit.id) unit.copy(position = target) else unit
            }
            current.copy(
                playerUnits = updatedUnits,
                selectedCell = target
            )
        }

        val colLabel = ('A' + target.x).toString()
        val rowLabel = (target.y + 1).toString()
        logAction(
            turn = _uiState.value.turnCount,
            message = "UNIT MANEUVER: ${selectedUnit.name} relocated to sector [$colLabel$rowLabel].",
            severity = LogSeverity.INFO
        )

        gainTacticalXp(15, "Sector Repositioning")
        discoverClueFromTile(target)

        // Check hazard triggers on landing
        val hazard = _uiState.value.activeHazards.firstOrNull { it.position == target }
        if (hazard != null) {
            takeDamage(hazard.damage, "Hazard Collision (${hazard.hazardType.displayName})")
        }

        return true
    }

    /**
     * Interacts with or hacks a puzzle element on the board.
     */
    fun interactWithElement(elementId: String): Boolean {
        if (_uiState.value.isGameOver || _uiState.value.currentPhase != TurnPhase.PLAYER_TURN) return false

        val element = _uiState.value.puzzleElements.firstOrNull { it.id == elementId } ?: return false
        if (element.isSolved) return false

        if (!spendActionPoint(1)) return false

        soundManager.playTacticalBeep()
        soundManager.playGlitchSound()

        _uiState.update { current ->
            val updatedElements = current.puzzleElements.map {
                if (it.id == elementId) it.copy(isSolved = true, isHacked = true) else it
            }
            val newFw = max(0, current.firewallIntegrity - 25)
            val newShield = min(current.maxShield, current.shieldIntegrity + 15)

            current.copy(
                puzzleElements = updatedElements,
                firewallIntegrity = newFw,
                shieldIntegrity = newShield,
                status = if (newFw <= 0) TacticalStatus.SYSTEM_BREACH_SUCCESS else current.status
            )
        }

        logAction(
            turn = _uiState.value.turnCount,
            message = "SECTOR HACKED: ${element.name} compromised! FW damaged (-25%), shield +15.",
            severity = LogSeverity.SUCCESS
        )

        gainTacticalXp(60, "Sovereign Node Hack")
        discoverClueFromTile(element.position)

        // Also decrypt the first available clue as reward
        val unsolvedClue = _uiState.value.clues.firstOrNull { !it.isSolved }
        if (unsolvedClue != null) {
            solveClue(unsolvedClue.id)
        }

        return true
    }

    /**
     * Resets the tactical puzzle state with new or default configurations.
     */
    fun resetGameState(
        missionId: String = "m01_tactical_01",
        customClues: List<InvestigationClue>? = null,
        maxTurns: Int = 15,
        turnDurationSeconds: Int = 30
    ) {
        turnCountdownJob?.cancel()

        val prev = _uiState.value
        _uiState.value = TacticalPuzzleUiState(
            status = TacticalStatus.ENGAGED,
            currentPhase = TurnPhase.PLAYER_TURN,
            playerHealth = 100,
            maxHealth = 100,
            shieldIntegrity = 50,
            maxShield = 50,
            turnCount = 1,
            maxTurns = maxTurns,
            actionPoints = 3,
            maxActionPoints = 3,
            turnDurationSeconds = turnDurationSeconds,
            turnTimeRemainingSeconds = turnDurationSeconds,
            isTimerRunning = true,
            firewallIntegrity = 100,
            countermeasureAlertLevel = 0.15f,
            clues = customClues ?: generateDefaultInvestigationClues(),
            missionId = missionId,
            playerUnits = generateDefaultUnits(),
            puzzleElements = generateDefaultPuzzleElements(),
            activeHazards = generateDefaultHazards(),
            // Preserve persistent player progress, inventory, and telemetry
            playerCallsign = prev.playerCallsign,
            playerAgentName = prev.playerAgentName,
            playerCredits = prev.playerCredits,
            playerXp = prev.playerXp,
            playerLevel = prev.playerLevel,
            tacticalXp = prev.tacticalXp,
            tacticalLevel = prev.tacticalLevel,
            tacticalSkills = prev.tacticalSkills,
            equippedItemIds = prev.equippedItemIds,
            ownedItemIds = prev.ownedItemIds,
            itemUpgradeLevels = prev.itemUpgradeLevels,
            statsPuzzlesSolved = prev.statsPuzzlesSolved,
            statsTotalScore = prev.statsTotalScore,
            statsPerfectBreaches = prev.statsPerfectBreaches,
            statsCurrentStreak = prev.statsCurrentStreak,
            statsDamageAbsorbed = prev.statsDamageAbsorbed,
            statsCluesDecrypted = prev.statsCluesDecrypted,
            statsAdversariesJammed = prev.statsAdversariesJammed,
            statsFirewallsBreached = prev.statsFirewallsBreached,
            isDataLoadedFromDataStore = prev.isDataLoadedFromDataStore,
            combatLogs = listOf(
                TacticalLogEntry(
                    turn = 1,
                    message = "TACTICAL INTERFACE RESET // MISSION LINK ESTABLISHED.",
                    severity = LogSeverity.INFO
                )
            )
        )

        // Re-initialize responsive tactical grid engine
        tacticalGridEngine.initializeGrid(5, 5, _uiState.value.clues)

        startTurnTimer(turnDurationSeconds)
    }

    private fun logAction(turn: Int, message: String, severity: LogSeverity) {
        val entry = TacticalLogEntry(
            turn = turn,
            message = message,
            severity = severity
        )
        _uiState.update { current ->
            current.copy(combatLogs = listOf(entry) + current.combatLogs.take(49))
        }
    }

    /**
     * ============================================================================
     * DATASTORE PREFERENCES PERSISTENCE
     * ============================================================================
     */

    /**
     * Loads saved player progress, inventory, and player statistics from DataStore preferences.
     */
    /**
     * Loads saved player progress, inventory, and player statistics from DataStore preferences
     * using DataStoreManager (or fallback GamePreferencesDataStore).
     */
    fun loadDataFromDataStore() {
        val progressFlow = dataStoreManager?.playerProgressFlow ?: dataStore?.playerProgressFlow
        val inventoryFlow = dataStoreManager?.inventoryFlow ?: dataStore?.inventoryFlow
        val statsFlow = dataStoreManager?.playerStatsFlow ?: dataStore?.playerStatsFlow
        if (progressFlow == null && inventoryFlow == null && statsFlow == null) return

        if (progressFlow != null) {
            viewModelScope.launch {
                try {
                    progressFlow.collect { progress ->
                        _uiState.update { current ->
                            val updatedSkills = current.tacticalSkills.map { skill ->
                                if (progress.unlockedTacticalSkills.contains(skill.id) || progress.tacticalXp >= skill.requiredXp) {
                                    skill.copy(isUnlocked = true)
                                } else {
                                    skill
                                }
                            }
                            val updatedClues = current.clues.map { clue ->
                                val isSolved = progress.solvedClueIds.contains(clue.id) || clue.isSolved
                                val isDiscovered = progress.discoveredClueIds.contains(clue.id) || clue.isDiscovered
                                clue.copy(isSolved = isSolved, isDiscovered = isDiscovered)
                            }
                            current.copy(
                                playerCallsign = progress.callsign,
                                playerAgentName = progress.agentName,
                                playerCredits = progress.credits,
                                playerXp = progress.xp,
                                playerLevel = progress.level,
                                tacticalXp = progress.tacticalXp,
                                tacticalLevel = progress.tacticalLevel,
                                tacticalSkills = updatedSkills,
                                clues = updatedClues,
                                isDataLoadedFromDataStore = true
                            )
                        }
                    }
                } catch (_: Exception) {}
            }
        }

        if (inventoryFlow != null) {
            viewModelScope.launch {
                try {
                    inventoryFlow.collect { inv ->
                        _uiState.update { current ->
                            current.copy(
                                equippedItemIds = inv.equippedItemIds,
                                ownedItemIds = inv.ownedItemIds,
                                itemUpgradeLevels = inv.itemUpgradeLevels
                            )
                        }
                    }
                } catch (_: Exception) {}
            }
        }

        if (statsFlow != null) {
            viewModelScope.launch {
                try {
                    statsFlow.collect { stats ->
                        _uiState.update { current ->
                            current.copy(
                                statsPuzzlesSolved = stats.puzzlesSolved,
                                statsTotalScore = stats.totalScore,
                                statsPerfectBreaches = stats.perfectBreaches,
                                statsCurrentStreak = stats.currentStreak,
                                statsDamageAbsorbed = stats.totalDamageAbsorbed,
                                statsCluesDecrypted = stats.cluesDecryptedCount,
                                statsAdversariesJammed = stats.adversariesJammedCount,
                                statsFirewallsBreached = stats.firewallsBreachedCount
                            )
                        }
                    }
                } catch (_: Exception) {}
            }
        }
    }

    /**
     * Automatic synchronization: Persists current player state (XP, credits, inventory,
     * unlocked skills, statistics) to DataStore preferences on every mutation.
     */
    fun autoSavePlayerData() {
        val current = _uiState.value
        val unlockedSkillIds = current.tacticalSkills.filter { it.isUnlocked }.map { it.id }.toSet()
        val solvedIds = current.solvedClueIds
        val discoveredIds = current.clues.filter { it.isDiscovered }.map { it.id }.toSet()

        viewModelScope.launch {
            dataStoreManager?.savePlayerState(
                xp = current.playerXp,
                credits = current.playerCredits,
                inventory = current.ownedItemIds,
                equippedItems = current.equippedItemIds,
                unlockedSkills = unlockedSkillIds,
                level = current.playerLevel,
                tacticalXp = current.tacticalXp,
                tacticalLevel = current.tacticalLevel,
                upgrades = current.itemUpgradeLevels
            )
            dataStore?.savePlayerProgress(
                PlayerProgressPreferences(
                    callsign = current.playerCallsign,
                    agentName = current.playerAgentName,
                    level = current.playerLevel,
                    xp = current.playerXp,
                    credits = current.playerCredits,
                    tacticalLevel = current.tacticalLevel,
                    tacticalXp = current.tacticalXp,
                    unlockedTacticalSkills = unlockedSkillIds,
                    solvedClueIds = solvedIds,
                    discoveredClueIds = discoveredIds
                )
            )
            dataStore?.saveInventory(
                InventoryPreferences(
                    equippedItemIds = current.equippedItemIds,
                    ownedItemIds = current.ownedItemIds,
                    itemUpgradeLevels = current.itemUpgradeLevels
                )
            )
        }
    }

    /**
     * Persists the current tactical game state and progress into DataStore Preferences.
     */
    fun saveCurrentProgressToDataStore() {
        autoSavePlayerData()
    }

    /**
     * Adds credits to the player wallet and automatically saves state.
     */
    fun addCredits(amount: Int) {
        if (amount <= 0) return
        _uiState.update { it.copy(playerCredits = it.playerCredits + amount) }
        autoSavePlayerData()
    }

    /**
     * Spends player credits if balance is sufficient and automatically saves state.
     */
    fun spendCredits(amount: Int): Boolean {
        if (amount <= 0) return true
        if (_uiState.value.playerCredits < amount) return false
        _uiState.update { it.copy(playerCredits = it.playerCredits - amount) }
        autoSavePlayerData()
        return true
    }

    /**
     * Grants player XP, calculating level up and automatically saving state.
     */
    fun gainPlayerXp(amount: Int) {
        if (amount <= 0) return
        val currentXp = _uiState.value.playerXp + amount
        val newLevel = max(1, (currentXp / 500) + 1)
        _uiState.update { it.copy(playerXp = currentXp, playerLevel = newLevel) }
        autoSavePlayerData()
    }

    /**
     * Unlocks a player skill by ID and automatically saves state.
     */
    fun unlockSkill(skillId: String) {
        _uiState.update { current ->
            val updated = current.tacticalSkills.map {
                if (it.id == skillId) it.copy(isUnlocked = true) else it
            }
            current.copy(tacticalSkills = updated)
        }
        autoSavePlayerData()
    }

    /**
     * Updates player profile identity and automatically saves state.
     */
    fun updatePlayerProfile(callsign: String, agentName: String) {
        _uiState.update { it.copy(playerCallsign = callsign, playerAgentName = agentName) }
        autoSavePlayerData()
    }

    /**
     * Updates and saves comprehensive player stats.
     */
    fun savePlayerStats(stats: PlayerStatsPreferences) {
        _uiState.update { current ->
            current.copy(
                statsPuzzlesSolved = stats.puzzlesSolved,
                statsTotalScore = stats.totalScore,
                statsPerfectBreaches = stats.perfectBreaches,
                statsCurrentStreak = stats.currentStreak,
                statsDamageAbsorbed = stats.totalDamageAbsorbed,
                statsCluesDecrypted = stats.cluesDecryptedCount,
                statsAdversariesJammed = stats.adversariesJammedCount,
                statsFirewallsBreached = stats.firewallsBreachedCount
            )
        }
        autoSavePlayerData()
    }

    /**
     * Toggles equip state for an inventory item and persists to DataStore Preferences.
     */
    fun toggleEquipInventoryItem(itemId: String, equip: Boolean) {
        _uiState.update { current ->
            val set = current.equippedItemIds.toMutableSet()
            if (equip) set.add(itemId) else set.remove(itemId)
            current.copy(equippedItemIds = set)
        }
        autoSavePlayerData()
    }

    /**
     * Upgrades an inventory item and persists changes to DataStore Preferences.
     */
    fun upgradeInventoryItem(itemId: String, cost: Int = 100) {
        val currentCredits = _uiState.value.playerCredits
        if (currentCredits < cost) return

        val currentLevel = _uiState.value.itemUpgradeLevels[itemId] ?: 1
        val newLevel = currentLevel + 1
        _uiState.update { current ->
            val newMap = current.itemUpgradeLevels.toMutableMap()
            newMap[itemId] = newLevel
            current.copy(
                playerCredits = current.playerCredits - cost,
                itemUpgradeLevels = newMap
            )
        }
        autoSavePlayerData()
    }

    /**
     * Records operation completion stats into DataStore Preferences.
     */
    fun recordOperationVictory(
        score: Int,
        xp: Int,
        credits: Int,
        isPerfect: Boolean,
        cluesDecrypted: Int = 1,
        adversariesJammed: Int = 0,
        firewallsBreached: Int = 1
    ) {
        _uiState.update { current ->
            current.copy(
                playerCredits = current.playerCredits + credits,
                playerXp = current.playerXp + xp,
                statsPuzzlesSolved = current.statsPuzzlesSolved + 1,
                statsTotalScore = current.statsTotalScore + score,
                statsPerfectBreaches = if (isPerfect) current.statsPerfectBreaches + 1 else current.statsPerfectBreaches,
                statsCurrentStreak = current.statsCurrentStreak + 1,
                statsCluesDecrypted = current.statsCluesDecrypted + cluesDecrypted,
                statsAdversariesJammed = current.statsAdversariesJammed + adversariesJammed,
                statsFirewallsBreached = current.statsFirewallsBreached + firewallsBreached
            )
        }
        autoSavePlayerData()
        viewModelScope.launch {
            dataStoreManager?.recordPuzzleVictory(
                score = score,
                xpEarned = xp,
                creditsEarned = credits,
                isPerfect = isPerfect,
                cluesDecrypted = cluesDecrypted,
                adversariesJammed = adversariesJammed,
                firewallsBreached = firewallsBreached
            )
            dataStore?.recordPuzzleVictory(
                score = score,
                xpEarned = xp,
                creditsEarned = credits,
                isPerfect = isPerfect,
                cluesDecrypted = cluesDecrypted,
                adversariesJammed = adversariesJammed,
                firewallsBreached = firewallsBreached
            )
        }
    }

    /**
     * Resets DataStore preferences progress.
     */
    fun resetDataStorePreferences() {
        viewModelScope.launch {
            dataStore?.clearAllData()
        }
    }

    companion object {
        fun generateDefaultInvestigationClues(): List<InvestigationClue> = listOf(
            InvestigationClue(
                id = "clue_cipher_01",
                title = "Rotational Cipher Trace",
                description = "Encrypted telemetry stream routing through Substation 7.",
                category = ClueCategory.CIPHER_FRAGMENT,
                threatLevel = ThreatLevel.NORMAL,
                isSolved = false,
                isKeyEvidence = true,
                unlockedInsight = "Bypasses carrier wave frequency shift (ROT+3).",
                forensicChecksum = "SHA-256: 0x9AF4..E21B",
                nodeAddress = "0x7F-11",
                isDiscovered = true,
                discoveredAtTurn = 1,
                discoveredSector = GridPosition(2, 2)
            ),
            InvestigationClue(
                id = "clue_memory_02",
                title = "Volatile Memory Buffer",
                description = "Hex registry footprint matching malicious synapse leech daemon.",
                category = ClueCategory.MEMORY_LOG,
                threatLevel = ThreatLevel.HARD,
                isSolved = false,
                isKeyEvidence = true,
                unlockedInsight = "Identifies infected RAM sectors 04 through 09.",
                forensicChecksum = "MD5: 0xCC71..104A",
                nodeAddress = "0x82-4C",
                isDiscovered = true,
                discoveredAtTurn = 1,
                discoveredSector = GridPosition(1, 3)
            ),
            InvestigationClue(
                id = "clue_network_03",
                title = "Red Sector MAC Address",
                description = "Corporate gateway route attempting to cloak backsite exfiltration.",
                category = ClueCategory.NETWORK_TRACE,
                threatLevel = ThreatLevel.EXTREME,
                isSolved = false,
                isKeyEvidence = false,
                unlockedInsight = "Correlates intrusion origin to Black Sun subnet.",
                forensicChecksum = "CRC32: 0x3D1A..F08E",
                nodeAddress = "0x91-FF",
                isDiscovered = false,
                discoveredAtTurn = null,
                discoveredSector = GridPosition(3, 3)
            ),
            InvestigationClue(
                id = "clue_neural_04",
                title = "Synaptic Handshake Key",
                description = "Encrypted neural pathway signature found hidden in peripheral buffer node.",
                category = ClueCategory.NEURAL_SCHEMATIC,
                threatLevel = ThreatLevel.HARD,
                isSolved = false,
                isKeyEvidence = true,
                unlockedInsight = "Unlocks backdoor decrypt channel into core mainframe.",
                forensicChecksum = "SHA-1: 0x55C1..44AA",
                nodeAddress = "0xA4-08",
                isDiscovered = false,
                discoveredAtTurn = null,
                discoveredSector = GridPosition(4, 1)
            )
        )

        fun defaultTacticalSkills(): List<TacticalSkill> = listOf(
            TacticalSkill(
                id = "grid_scanner",
                name = "Grid Scanner",
                description = "Scans all 25 sectors of the tactical matrix, discovering hidden clues and exposing subsurface hazards.",
                iconGlyph = "⌖",
                requiredXp = 80,
                apCost = 1,
                cooldownTurns = 2,
                currentCooldown = 0,
                isUnlocked = false
            ),
            TacticalSkill(
                id = "signal_jammer",
                name = "Signal Jammer",
                description = "Blasts wideband electromagnetic noise, lowering threat alert by 30% and neutralizing next environmental attack.",
                iconGlyph = "📡",
                requiredXp = 180,
                apCost = 1,
                cooldownTurns = 2,
                currentCooldown = 0,
                isUnlocked = false
            ),
            TacticalSkill(
                id = "neural_surge",
                name = "Neural Surge",
                description = "Overclocks neural interface, immediately restoring +25 shield buffer and refunding 1 Action Point.",
                iconGlyph = "⚡",
                requiredXp = 300,
                apCost = 0,
                cooldownTurns = 3,
                currentCooldown = 0,
                isUnlocked = false
            ),
            TacticalSkill(
                id = "firewall_siphon",
                name = "Firewall Siphon",
                description = "Directly siphons 30 integrity from the hostile firewall, converting raw data into defensive shields.",
                iconGlyph = "🛡",
                requiredXp = 420,
                apCost = 2,
                cooldownTurns = 3,
                currentCooldown = 0,
                isUnlocked = false
            )
        )

        fun generateDefaultUnits(): List<TacticalUnit> = listOf(
            TacticalUnit(
                id = "unit_infiltrator_01",
                name = "Infiltrator",
                position = GridPosition(0, 0),
                unitType = TacticalUnitType.AGENT_INFILTRATOR,
                health = 100,
                maxHealth = 100,
                isSelected = true
            ),
            TacticalUnit(
                id = "unit_probe_02",
                name = "Probe",
                position = GridPosition(0, 1),
                unitType = TacticalUnitType.DECRYPTION_PROBE,
                health = 60,
                maxHealth = 60
            )
        )

        fun generateDefaultPuzzleElements(): List<TacticalPuzzleElement> = listOf(
            TacticalPuzzleElement(
                id = "puzzle_elem_cipher",
                name = "Cipher Core",
                position = GridPosition(2, 2),
                type = PuzzleElementType.CIPHER_CORE,
                isSolved = false,
                description = "Rotational cipher buffer controlling peripheral firewall."
            ),
            TacticalPuzzleElement(
                id = "puzzle_elem_data",
                name = "Data Terminal",
                position = GridPosition(1, 3),
                type = PuzzleElementType.DATA_NODE,
                isSolved = false,
                description = "Encrypted repository holding MAC routing logs."
            ),
            TacticalPuzzleElement(
                id = "puzzle_elem_barrier",
                name = "Firewall Node",
                position = GridPosition(2, 1),
                type = PuzzleElementType.FIREWALL_BARRIER,
                isSolved = false,
                description = "Hardware barrier blocking traversal to sector C."
            ),
            TacticalPuzzleElement(
                id = "puzzle_elem_ice",
                name = "ICE Sentinel",
                position = GridPosition(3, 3),
                type = PuzzleElementType.ICE_SENTINEL,
                isSolved = false,
                description = "Active ICE construct firing retaliation shocks."
            )
        )

        fun generateDefaultHazards(): List<GridHazard> = listOf(
            GridHazard(
                id = "hazard_malware_01",
                position = GridPosition(3, 1),
                hazardType = HazardType.MALWARE_GLITCH,
                damage = 20,
                activeTurnsRemaining = 3
            )
        )
    }
}
