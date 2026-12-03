package com.example.engine

import com.example.data.content.TacticalQuestionBank
import com.example.domain.model.TacticalQuestion
import com.example.domain.model.ThreatLevel
import com.example.ui.viewmodel.ClueCategory
import com.example.ui.viewmodel.GridPosition
import com.example.ui.viewmodel.HazardType
import com.example.ui.viewmodel.InvestigationClue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * ============================================================================
 * RESPONSIVE GRID-BASED PUZZLE ENGINE
 *
 * Tracks individual cell states for tactical investigation puzzles using StateFlow.
 * Supports:
 * - Dynamic cell state tracking (FOG, SCANNED, PROBED, INVESTIGATING, SOLVED, HAZARD)
 * - Real-time signal proximity radar calculation (hot/cold clue telemetry)
 * - AP-based tactical investigative actions (Probe, Forensics, Radar Sweep, Disarm)
 * - Responsive layout adaptation across 4x4, 5x5, 6x6 grid dimensions
 * - Seamless integration with Earthy Green system color tokens
 * ============================================================================
 */

enum class InvestigationCellType(val displayName: String, val glyph: String) {
    EMPTY_SECTOR("Clear Sector", "·"),
    CLUE_NODE("Clue Cache", "◈"),
    CIPHER_NODE("Cipher Register", "⚿"),
    DATA_CACHE("Telemetry Buffer", "💾"),
    FIREWALL_BARRIER("Firewall Barrier", "▨"),
    HAZARD_ANOMALY("Hazard Anomaly", "☣"),
    SENSOR_RELAY("Sensor Relay", "⎔"),
    GATEWAY_CORE("Central Gateway", "Ω")
}

enum class CellDiscoveryStatus {
    FOG_COVERED,
    SCANNED,
    PROBED,
    INVESTIGATING,
    SOLVED,
    HAZARD_TRIGGERED,
    DISARMED
}

data class TacticalCellState(
    val position: GridPosition,
    val type: InvestigationCellType = InvestigationCellType.EMPTY_SECTOR,
    val status: CellDiscoveryStatus = CellDiscoveryStatus.FOG_COVERED,
    val integrity: Int = 100,
    val maxIntegrity: Int = 100,
    val clueId: String? = null,
    val clueTitle: String? = null,
    val clueCategory: ClueCategory? = null,
    val forensicChecksum: String? = null,
    val unlockedInsight: String? = null,
    val hazardType: HazardType? = null,
    val hazardDamage: Int = 15,
    val signalProximity: Float = 0f, // 0.0f (cold) to 1.0f (hot / adjacent)
    val isTargetable: Boolean = false,
    val isSelected: Boolean = false,
    val lastActionFeedback: String? = null,
    val question: TacticalQuestion? = null
) {
    val isRevealed: Boolean
        get() = status != CellDiscoveryStatus.FOG_COVERED

    val isClueCell: Boolean
        get() = type == InvestigationCellType.CLUE_NODE || type == InvestigationCellType.CIPHER_NODE

    val isSolved: Boolean
        get() = status == CellDiscoveryStatus.SOLVED

    val hasActiveHazard: Boolean
        get() = status == CellDiscoveryStatus.HAZARD_TRIGGERED && hazardType != null
}

data class TacticalGridEngineState(
    val gridWidth: Int = 5,
    val gridHeight: Int = 5,
    val cells: List<List<TacticalCellState>> = emptyList(),
    val selectedPosition: GridPosition? = null,
    val actionPoints: Int = 3,
    val maxActionPoints: Int = 3,
    val turnCount: Int = 1,
    val detectionAlert: Float = 0.15f,
    val scannedCount: Int = 0,
    val probedCount: Int = 0,
    val cluesTotal: Int = 0,
    val cluesSolved: Int = 0,
    val activeHazardsCount: Int = 0,
    val isInvestigationComplete: Boolean = false,
    val currentClueInsight: String? = null,
    val recentLog: String? = null,
    val tacticalScore: Int = 0,
    val activeQuestion: TacticalQuestion? = null,
    val activeQuestionCellPos: GridPosition? = null
) {
    fun getCell(x: Int, y: Int): TacticalCellState? {
        if (y in cells.indices && x in cells[y].indices) {
            return cells[y][x]
        }
        return null
    }

    fun getCell(pos: GridPosition): TacticalCellState? = getCell(pos.x, pos.y)

    val selectedCell: TacticalCellState?
        get() = selectedPosition?.let { getCell(it) }

    val solvedPercentage: Float
        get() = if (cluesTotal > 0) cluesSolved.toFloat() / cluesTotal else 0f
}

sealed class EngineActionResult(val message: String, val isSuccess: Boolean) {
    class Probed(message: String, val cellState: TacticalCellState) : EngineActionResult(message, true)
    class ClueSolved(message: String, val clueId: String, val insight: String) : EngineActionResult(message, true)
    class RadarSwept(message: String, val revealedCount: Int) : EngineActionResult(message, true)
    class HazardDisarmed(message: String, val pos: GridPosition) : EngineActionResult(message, true)
    class FirewallBypassed(message: String, val pos: GridPosition) : EngineActionResult(message, true)
    class ActionFailed(message: String) : EngineActionResult(message, false)
}

class TacticalGridPuzzleEngine(
    initialWidth: Int = 5,
    initialHeight: Int = 5
) {
    private val _engineState = MutableStateFlow(
        TacticalGridEngineState(gridWidth = initialWidth, gridHeight = initialHeight)
    )
    val engineState: StateFlow<TacticalGridEngineState> = _engineState.asStateFlow()

    init {
        initializeDefaultGrid(initialWidth, initialHeight)
    }

    /**
     * Initializes the tactical investigation grid with dynamic dimensions,
     * placing clue nodes, firewalls, and hazards while calculating proximity radars.
     */
    fun initializeGrid(
        width: Int,
        height: Int,
        clues: List<InvestigationClue>,
        difficulty: ThreatLevel = ThreatLevel.NORMAL
    ) {
        val safeWidth = width.coerceIn(3, 8)
        val safeHeight = height.coerceIn(3, 8)

        val newGrid = MutableList(safeHeight) { y ->
            MutableList(safeWidth) { x ->
                TacticalCellState(position = GridPosition(x, y))
            }
        }

        // Place Clue Nodes based on input clues or defaults
        val cluePositions = mutableListOf<GridPosition>()
        val activeClues = if (clues.isNotEmpty()) clues else generateDefaultClues()

        // Deterministic distributed positions for clues (central quadrant first)
        val candidatePositions = listOf(
            GridPosition(safeWidth / 2, safeHeight / 2),
            GridPosition(1, 1),
            GridPosition(safeWidth - 2, 1),
            GridPosition(1, safeHeight - 2),
            GridPosition(safeWidth - 2, safeHeight - 2)
        ).filter { it.x < safeWidth && it.y < safeHeight }

        // Randomly sample up to 100 questions from the Tactical Question Bank
        val randomQuestions = TacticalQuestionBank.getRandomQuestions(activeClues.size)

        activeClues.forEachIndexed { index, clue ->
            val pos = clue.discoveredSector ?: candidatePositions.getOrElse(index % candidatePositions.size) {
                GridPosition(index % safeWidth, (index / safeWidth).coerceAtMost(safeHeight - 1))
            }
            cluePositions.add(pos)

            val cellType = when (clue.category) {
                ClueCategory.CIPHER_FRAGMENT -> InvestigationCellType.CIPHER_NODE
                ClueCategory.MEMORY_LOG -> InvestigationCellType.DATA_CACHE
                ClueCategory.ROOT_SIGNATURE -> InvestigationCellType.GATEWAY_CORE
                else -> InvestigationCellType.CLUE_NODE
            }

            val assignedQuestion = randomQuestions.getOrNull(index) ?: TacticalQuestionBank.getRandomQuestion()

            newGrid[pos.y][pos.x] = newGrid[pos.y][pos.x].copy(
                type = cellType,
                clueId = clue.id,
                clueTitle = clue.title.ifEmpty { assignedQuestion.question.take(35) + "..." },
                clueCategory = clue.category,
                forensicChecksum = clue.forensicChecksum.ifEmpty { assignedQuestion.forensicChecksum },
                unlockedInsight = clue.unlockedInsight.ifEmpty { assignedQuestion.explanation },
                question = assignedQuestion,
                integrity = when (difficulty) {
                    ThreatLevel.EASY -> 40
                    ThreatLevel.NORMAL -> 70
                    ThreatLevel.HARD -> 100
                    ThreatLevel.EXTREME -> 140
                },
                maxIntegrity = 100
            )
        }

        // Place Hazards
        val hazardPositions = listOf(
            GridPosition(2, 0),
            GridPosition(0, 3),
            GridPosition(safeWidth - 1, safeHeight / 2)
        ).filter { it.x < safeWidth && it.y < safeHeight && it !in cluePositions }

        hazardPositions.forEachIndexed { i, pos ->
            val hType = when (i % 3) {
                0 -> HazardType.MALWARE_GLITCH
                1 -> HazardType.HIGH_VOLTAGE
                else -> HazardType.ICE_TRAP
            }
            newGrid[pos.y][pos.x] = newGrid[pos.y][pos.x].copy(
                type = InvestigationCellType.HAZARD_ANOMALY,
                hazardType = hType,
                hazardDamage = 15 + (i * 5)
            )
        }

        // Place a Sensor Relay
        val relayPos = GridPosition(0, 0)
        if (relayPos !in cluePositions && relayPos !in hazardPositions) {
            newGrid[relayPos.y][relayPos.x] = newGrid[relayPos.y][relayPos.x].copy(
                type = InvestigationCellType.SENSOR_RELAY,
                status = CellDiscoveryStatus.PROBED
            )
        }

        // Update Proximity Radar for all cells
        computeProximityRadar(newGrid, cluePositions)

        _engineState.value = TacticalGridEngineState(
            gridWidth = safeWidth,
            gridHeight = safeHeight,
            cells = newGrid,
            selectedPosition = GridPosition(0, 0),
            actionPoints = 3,
            maxActionPoints = 3,
            turnCount = 1,
            detectionAlert = 0.10f,
            cluesTotal = activeClues.size,
            cluesSolved = 0,
            activeHazardsCount = hazardPositions.size,
            recentLog = "TACTICAL GRID INITIALIZED: [${safeWidth}x${safeHeight}] matrix online."
        )
    }

    private fun initializeDefaultGrid(width: Int, height: Int) {
        initializeGrid(width, height, generateDefaultClues(), ThreatLevel.NORMAL)
    }

    /**
     * Updates proximity radar signal (0.0 to 1.0) on every cell based on proximity to nearest clue.
     */
    private fun computeProximityRadar(
        grid: List<MutableList<TacticalCellState>>,
        cluePositions: List<GridPosition>
    ) {
        val unsolvedClues = cluePositions.filter { pos ->
            val c = grid[pos.y][pos.x]
            c.status != CellDiscoveryStatus.SOLVED
        }

        for (y in grid.indices) {
            for (x in grid[y].indices) {
                if (unsolvedClues.isEmpty()) {
                    grid[y][x] = grid[y][x].copy(signalProximity = 0f)
                    continue
                }
                var minDistance = Float.MAX_VALUE
                for (cluePos in unsolvedClues) {
                    val dist = sqrt(
                        ((x - cluePos.x) * (x - cluePos.x) + (y - cluePos.y) * (y - cluePos.y)).toDouble()
                    ).toFloat()
                    if (dist < minDistance) {
                        minDistance = dist
                    }
                }
                // Convert distance to proximity (0f to 1f)
                val proximity = (1.0f - (minDistance / 4.5f)).coerceIn(0.05f, 1.0f)
                grid[y][x] = grid[y][x].copy(signalProximity = proximity)
            }
        }
    }

    /**
     * Selects an individual cell for inspection and target actions.
     */
    fun selectCell(pos: GridPosition) {
        _engineState.update { current ->
            val cell = current.getCell(pos) ?: return@update current
            val updatedCells = current.cells.map { row ->
                row.map { c ->
                    c.copy(isSelected = c.position == pos)
                }
            }
            current.copy(
                cells = updatedCells,
                selectedPosition = pos,
                recentLog = "SECTOR SELECTED: [${pos.x},${pos.y}] -> ${cell.type.displayName} (${cell.status})"
            )
        }
    }

    /**
     * Probes an individual cell to reveal its contents, consuming 1 AP.
     */
    fun probeCell(pos: GridPosition): EngineActionResult {
        val current = _engineState.value
        if (current.actionPoints < 1) {
            return EngineActionResult.ActionFailed("INSUFFICIENT AP: 1 Action Point required to probe sector.")
        }
        val targetCell = current.getCell(pos)
            ?: return EngineActionResult.ActionFailed("TARGET OUT OF BOUNDS: Sector [${pos.x},${pos.y}] invalid.")

        val newStatus = when (targetCell.type) {
            InvestigationCellType.HAZARD_ANOMALY -> CellDiscoveryStatus.HAZARD_TRIGGERED
            InvestigationCellType.CLUE_NODE,
            InvestigationCellType.CIPHER_NODE,
            InvestigationCellType.DATA_CACHE,
            InvestigationCellType.GATEWAY_CORE,
            InvestigationCellType.SENSOR_RELAY,
            InvestigationCellType.FIREWALL_BARRIER,
            InvestigationCellType.EMPTY_SECTOR -> CellDiscoveryStatus.PROBED
        }

        val feedbackMsg = when (targetCell.type) {
            InvestigationCellType.CLUE_NODE -> "INTEL DETECTED: Clue node '${targetCell.clueTitle}' isolated! Forensic analysis available."
            InvestigationCellType.CIPHER_NODE -> "CRYPTOGRAPHIC CIPHER FOUND: '${targetCell.clueTitle}'. Cryptanalysis required."
            InvestigationCellType.HAZARD_ANOMALY -> "WARNING: Active ${targetCell.hazardType?.displayName ?: "hazard"} triggered at sector [${pos.x},${pos.y}]!"
            InvestigationCellType.DATA_CACHE -> "DATA CACHE ISOLATED: Decryption yields telemetry telemetry bonus."
            InvestigationCellType.SENSOR_RELAY -> "SENSOR RELAY IDENTIFIED: Sweep reveals adjacent sectors."
            InvestigationCellType.FIREWALL_BARRIER -> "FIREWALL NODE: Destabilize or bypass to open conduit."
            InvestigationCellType.EMPTY_SECTOR -> "CLEAR CORRIDOR: No hostile signatures or anomalies detected."
            InvestigationCellType.GATEWAY_CORE -> "CENTRAL GATEWAY REACHED: Primary encryption vector."
        }

        val updatedCells = current.cells.map { row ->
            row.toMutableList()
        }
        val updatedTarget = targetCell.copy(
            status = newStatus,
            lastActionFeedback = feedbackMsg
        )
        updatedCells[pos.y][pos.x] = updatedTarget

        // Recalculate proximity radar
        val cluePositions = mutableListOf<GridPosition>()
        for (r in updatedCells) {
            for (c in r) {
                if (c.isClueCell) cluePositions.add(c.position)
            }
        }
        computeProximityRadar(updatedCells, cluePositions)

        val newAlert = (current.detectionAlert + (if (targetCell.type == InvestigationCellType.HAZARD_ANOMALY) 0.15f else 0.05f))
            .coerceAtMost(1.0f)

        _engineState.update {
            it.copy(
                cells = updatedCells,
                actionPoints = it.actionPoints - 1,
                detectionAlert = newAlert,
                probedCount = it.probedCount + 1,
                recentLog = feedbackMsg,
                tacticalScore = it.tacticalScore + 50
            )
        }

        return EngineActionResult.Probed(feedbackMsg, updatedTarget)
    }

    /**
     * Conducts forensic cryptanalysis on a clue cell, marking it SOLVED.
     */
    fun analyzeForensics(pos: GridPosition): EngineActionResult {
        val current = _engineState.value
        if (current.actionPoints < 1) {
            return EngineActionResult.ActionFailed("INSUFFICIENT AP: 1 Action Point required for forensic cryptanalysis.")
        }
        val targetCell = current.getCell(pos)
            ?: return EngineActionResult.ActionFailed("Invalid sector coordinates.")

        if (!targetCell.isClueCell && targetCell.type != InvestigationCellType.DATA_CACHE && targetCell.type != InvestigationCellType.GATEWAY_CORE) {
            return EngineActionResult.ActionFailed("NO EVIDENCE PRESENT: Sector [${pos.x},${pos.y}] contains no decryptable clue.")
        }
        if (targetCell.status == CellDiscoveryStatus.SOLVED) {
            return EngineActionResult.ActionFailed("ALREADY SOLVED: Clue '${targetCell.clueTitle}' is already authenticated.")
        }

        val updatedCells = current.cells.map { row -> row.toMutableList() }
        val solvedCell = targetCell.copy(
            status = CellDiscoveryStatus.SOLVED,
            lastActionFeedback = "FORENSIC DECRYPTION SUCCESS: ${targetCell.unlockedInsight ?: "Checksum verified."}"
        )
        updatedCells[pos.y][pos.x] = solvedCell

        // Update proximity radar after clue is solved
        val cluePositions = mutableListOf<GridPosition>()
        for (r in updatedCells) {
            for (c in r) {
                if (c.isClueCell) cluePositions.add(c.position)
            }
        }
        computeProximityRadar(updatedCells, cluePositions)

        val newSolvedCount = current.cluesSolved + 1
        val isAllDone = newSolvedCount >= current.cluesTotal

        _engineState.update {
            it.copy(
                cells = updatedCells,
                actionPoints = it.actionPoints - 1,
                cluesSolved = newSolvedCount,
                isInvestigationComplete = isAllDone,
                currentClueInsight = targetCell.unlockedInsight,
                recentLog = "CLUE AUTHENTICATED: [${targetCell.clueTitle}] -> Insight secured!",
                tacticalScore = it.tacticalScore + 250
            )
        }

        return EngineActionResult.ClueSolved(
            "FORENSIC ANALYSIS COMPLETE: '${targetCell.clueTitle}' authenticated.",
            targetCell.clueId ?: "clue_${pos.x}_${pos.y}",
            targetCell.unlockedInsight ?: "Forensic intelligence confirmed."
        )
    }

    /**
     * Activates a forensic interrogation query on the target sector,
     * presenting a randomly sampled question from the 100-question pool.
     */
    fun startForensicQuery(pos: GridPosition): TacticalQuestion? {
        val cell = _engineState.value.getCell(pos) ?: return null
        val question = cell.question ?: TacticalQuestionBank.getRandomQuestion()
        _engineState.update {
            it.copy(
                activeQuestion = question,
                activeQuestionCellPos = pos
            )
        }
        return question
    }

    /**
     * Dismisses the active forensic question without answering.
     */
    fun dismissForensicQuery() {
        _engineState.update {
            it.copy(
                activeQuestion = null,
                activeQuestionCellPos = null
            )
        }
    }

    /**
     * Evaluates a player's answer to the active forensic question.
     * If correct, marks the clue node as solved, reveals insight, and rewards points.
     * If incorrect, incurs an alert and AP penalty.
     */
    fun answerForensicQuery(selectedOptionIndex: Int): EngineActionResult {
        val current = _engineState.value
        val question = current.activeQuestion
            ?: return EngineActionResult.ActionFailed("No active forensic query to answer.")
        val pos = current.activeQuestionCellPos
            ?: return EngineActionResult.ActionFailed("Target sector coordinates missing.")

        if (current.actionPoints < 1) {
            return EngineActionResult.ActionFailed("INSUFFICIENT AP: Answering forensic query requires 1 AP.")
        }

        val isCorrect = question.isAnswerCorrect(selectedOptionIndex)
        if (isCorrect) {
            val result = analyzeForensics(pos)
            _engineState.update {
                it.copy(
                    activeQuestion = null,
                    activeQuestionCellPos = null,
                    recentLog = "CORRECT [${question.correctAnswer}]: Forensic authentication verified!"
                )
            }
            return result
        } else {
            _engineState.update {
                it.copy(
                    actionPoints = max(0, it.actionPoints - 1),
                    detectionAlert = min(1.0f, it.detectionAlert + 0.15f),
                    recentLog = "DECRYPTION FAULT: '${question.options.getOrElse(selectedOptionIndex) { "" }}' invalid. Alert raised!"
                )
            }
            return EngineActionResult.ActionFailed("DECRYPTION FAULT: Incorrect choice. Adversary alert increased by +15%.")
        }
    }

    /**
     * Sweeps radar scan around a center point, scanning adjacent sectors.
     */
    fun sweepRadarScan(center: GridPosition, radius: Int = 1): EngineActionResult {
        val current = _engineState.value
        if (current.actionPoints < 1) {
            return EngineActionResult.ActionFailed("INSUFFICIENT AP: Radar sweep requires 1 AP.")
        }

        var revealed = 0
        val updatedCells = current.cells.map { row -> row.toMutableList() }

        for (dy in -radius..radius) {
            for (dx in -radius..radius) {
                val nx = center.x + dx
                val ny = center.y + dy
                if (ny in updatedCells.indices && nx in updatedCells[ny].indices) {
                    val cell = updatedCells[ny][nx]
                    if (cell.status == CellDiscoveryStatus.FOG_COVERED) {
                        updatedCells[ny][nx] = cell.copy(status = CellDiscoveryStatus.SCANNED)
                        revealed++
                    }
                }
            }
        }

        _engineState.update {
            it.copy(
                cells = updatedCells,
                actionPoints = it.actionPoints - 1,
                scannedCount = it.scannedCount + revealed,
                recentLog = "RADAR SWEEP COMPLETE: $revealed hidden sectors scanned near [${center.x},${center.y}]."
            )
        }

        return EngineActionResult.RadarSwept("RADAR SWEEP: $revealed sectors detected.", revealed)
    }

    /**
     * Disarms a hazard anomaly at target position.
     */
    fun disarmHazard(pos: GridPosition): EngineActionResult {
        val current = _engineState.value
        if (current.actionPoints < 1) {
            return EngineActionResult.ActionFailed("INSUFFICIENT AP: Disarming requires 1 AP.")
        }
        val cell = current.getCell(pos)
            ?: return EngineActionResult.ActionFailed("Invalid sector coordinates.")
        if (cell.type != InvestigationCellType.HAZARD_ANOMALY && cell.hazardType == null) {
            return EngineActionResult.ActionFailed("NO HAZARD DETECTED at sector [${pos.x},${pos.y}].")
        }

        val updatedCells = current.cells.map { row -> row.toMutableList() }
        updatedCells[pos.y][pos.x] = cell.copy(
            status = CellDiscoveryStatus.DISARMED,
            hazardType = null,
            lastActionFeedback = "HAZARD NEUTRALIZED: Threat signatures eradicated."
        )

        _engineState.update {
            it.copy(
                cells = updatedCells,
                actionPoints = it.actionPoints - 1,
                activeHazardsCount = max(0, it.activeHazardsCount - 1),
                recentLog = "HAZARD NEUTRALIZED: Threat at [${pos.x},${pos.y}] disarmed.",
                tacticalScore = it.tacticalScore + 100
            )
        }

        return EngineActionResult.HazardDisarmed("Hazard disarmed successfully.", pos)
    }

    /**
     * Bypasses a firewall barrier at target position.
     */
    fun bypassFirewall(pos: GridPosition): EngineActionResult {
        val current = _engineState.value
        if (current.actionPoints < 1) {
            return EngineActionResult.ActionFailed("INSUFFICIENT AP: Firewall bypass requires 1 AP.")
        }
        val cell = current.getCell(pos)
            ?: return EngineActionResult.ActionFailed("Invalid sector coordinates.")
        if (cell.type != InvestigationCellType.FIREWALL_BARRIER) {
            return EngineActionResult.ActionFailed("No firewall barrier at [${pos.x},${pos.y}].")
        }

        val updatedCells = current.cells.map { row -> row.toMutableList() }
        updatedCells[pos.y][pos.x] = cell.copy(
            status = CellDiscoveryStatus.DISARMED,
            type = InvestigationCellType.EMPTY_SECTOR,
            lastActionFeedback = "FIREWALL BYPASSED: Conduit cleared."
        )

        _engineState.update {
            it.copy(
                cells = updatedCells,
                actionPoints = it.actionPoints - 1,
                recentLog = "FIREWALL BREACHED: Subroutine neutralized.",
                tacticalScore = it.tacticalScore + 120
            )
        }

        return EngineActionResult.FirewallBypassed("Firewall bypassed successfully.", pos)
    }

    /**
     * Advances to next tactical round, restoring action points.
     */
    fun advanceTurn() {
        _engineState.update { current ->
            current.copy(
                turnCount = current.turnCount + 1,
                actionPoints = current.maxActionPoints,
                detectionAlert = (current.detectionAlert + 0.05f).coerceAtMost(1.0f),
                recentLog = "TACTICAL TURN ${current.turnCount + 1}: Action Points refreshed (3 AP)."
            )
        }
    }

    /**
     * Restores action points without advancing turn (e.g. abilities / items).
     */
    fun restoreActionPoints(amount: Int = 1) {
        _engineState.update { current ->
            current.copy(
                actionPoints = min(current.maxActionPoints, current.actionPoints + amount)
            )
        }
    }

    private fun generateDefaultClues(): List<InvestigationClue> {
        return listOf(
            InvestigationClue(
                id = "clue_01",
                title = "Interrupted Memory Log",
                description = "Corrupted buffer containing authentication hash from rogue node.",
                category = ClueCategory.MEMORY_LOG,
                threatLevel = ThreatLevel.NORMAL,
                unlockedInsight = "Decoded node traces to Sector Theta sub-switchboard.",
                forensicChecksum = "0xMEM_F4A"
            ),
            InvestigationClue(
                id = "clue_02",
                title = "Cipher Key Fragment",
                description = "ROT-3 encrypted cipher fragment matching gateway credentials.",
                category = ClueCategory.CIPHER_FRAGMENT,
                threatLevel = ThreatLevel.HARD,
                unlockedInsight = "Cryptographic shift key confirmed (+3 transposition).",
                forensicChecksum = "0xROT_77B"
            ),
            InvestigationClue(
                id = "clue_03",
                title = "Root Daemon Signature",
                description = "Master administrative telemetry packet intercept.",
                category = ClueCategory.ROOT_SIGNATURE,
                threatLevel = ThreatLevel.EXTREME,
                unlockedInsight = "Override protocol authorizes central breach access.",
                forensicChecksum = "0xROOT_99C"
            )
        )
    }
}
