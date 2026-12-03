package com.example

import com.example.domain.model.ThreatLevel
import com.example.engine.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ClueCategory
import com.example.ui.viewmodel.GridPosition
import com.example.ui.viewmodel.InvestigationClue
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TacticalGridPuzzleEngineTest {

    private lateinit var engine: TacticalGridPuzzleEngine

    @Before
    fun setUp() {
        engine = TacticalGridPuzzleEngine(5, 5)
    }

    @Test
    fun testInitialEngineStateHasCorrectDimensionsAndCellMatrix() {
        val state = engine.engineState.value
        assertEquals("Grid width should be 5", 5, state.gridWidth)
        assertEquals("Grid height should be 5", 5, state.gridHeight)
        assertEquals("Should have 5 rows", 5, state.cells.size)
        assertEquals("Each row should have 5 columns", 5, state.cells[0].size)
        assertEquals("Action points should start at max (3)", 3, state.actionPoints)
        assertEquals("Initial clues solved should be 0", 0, state.cluesSolved)
        assertTrue("Clues total should be greater than 0", state.cluesTotal > 0)
    }

    @Test
    fun testCellSelectionUpdatesStateFlow() {
        val targetPos = GridPosition(2, 3)
        engine.selectCell(targetPos)

        val state = engine.engineState.value
        assertEquals("Selected position should update", targetPos, state.selectedPosition)

        val selectedCell = state.selectedCell
        assertNotNull("Selected cell should not be null", selectedCell)
        assertTrue("Cell isSelected flag should be true", selectedCell!!.isSelected)

        val otherCell = state.getCell(0, 0)
        assertFalse("Other cell should not be selected", otherCell!!.isSelected)
    }

    @Test
    fun testProbeCellTransitionsStateAndDeductsActionPoint() {
        val targetPos = GridPosition(0, 1)
        val initialAp = engine.engineState.value.actionPoints

        val result = engine.probeCell(targetPos)
        assertTrue("Probe action should succeed", result.isSuccess)
        assertTrue("Result should be Probed", result is EngineActionResult.Probed)

        val cell = engine.engineState.value.getCell(targetPos)
        assertNotNull(cell)
        assertTrue("Cell should now be revealed", cell!!.isRevealed)
        assertEquals("Action points should decrease by 1", initialAp - 1, engine.engineState.value.actionPoints)
        assertEquals("Probed count should increment", 1, engine.engineState.value.probedCount)
    }

    @Test
    fun testRadarSweepRevealsAdjacentSectors() {
        val center = GridPosition(2, 2)
        val initialAp = engine.engineState.value.actionPoints

        val result = engine.sweepRadarScan(center, radius = 1)
        assertTrue("Sweep should succeed", result.isSuccess)
        assertTrue("Result should be RadarSwept", result is EngineActionResult.RadarSwept)

        val state = engine.engineState.value
        assertEquals("Action points should decrease by 1", initialAp - 1, state.actionPoints)
        assertTrue("Scanned count should be positive", state.scannedCount > 0)

        // Center cell should now be at least SCANNED
        val centerCell = state.getCell(center)
        assertNotNull(centerCell)
        assertTrue("Center cell should be scanned or probed", centerCell!!.status != CellDiscoveryStatus.FOG_COVERED)
    }

    @Test
    fun testForensicAnalysisSolvesClueNode() {
        val clues = listOf(
            InvestigationClue(
                id = "test_clue_alpha",
                title = "Neural Memory Dump",
                description = "Encrypted binary memory log.",
                category = ClueCategory.MEMORY_LOG,
                threatLevel = ThreatLevel.NORMAL,
                unlockedInsight = "Subnet routing tables decoded.",
                forensicChecksum = "0xALPHA_77"
            )
        )
        engine.initializeGrid(5, 5, clues)

        // Find clue cell
        val clueCell = engine.engineState.value.cells.flatten().firstOrNull { it.clueId == "test_clue_alpha" }
        assertNotNull("Clue cell should be present", clueCell)

        val result = engine.analyzeForensics(clueCell!!.position)
        assertTrue("Forensic analysis should succeed", result.isSuccess)
        assertTrue("Result should be ClueSolved", result is EngineActionResult.ClueSolved)

        val solvedState = engine.engineState.value.getCell(clueCell.position)
        assertNotNull(solvedState)
        assertEquals("Cell status should be SOLVED", CellDiscoveryStatus.SOLVED, solvedState!!.status)
        assertTrue("Cell isSolved flag should be true", solvedState.isSolved)
        assertEquals("Clues solved should increment", 1, engine.engineState.value.cluesSolved)
        assertTrue("Investigation complete should be true for 1 clue", engine.engineState.value.isInvestigationComplete)
    }

    @Test
    fun testProximityRadarEmitsStrongerSignalsNearClues() {
        val cluePos = GridPosition(2, 2)
        val clues = listOf(
            InvestigationClue(
                id = "central_clue",
                title = "Central Node",
                description = "Central encrypted node.",
                category = ClueCategory.CIPHER_FRAGMENT,
                threatLevel = ThreatLevel.NORMAL
            )
        )
        engine.initializeGrid(5, 5, clues)

        val state = engine.engineState.value
        val adjacentCell = state.getCell(2, 3)
        val cornerCell = state.getCell(0, 0)

        assertNotNull(adjacentCell)
        assertNotNull(cornerCell)
        assertTrue(
            "Adjacent cell should have higher signal proximity than corner cell",
            adjacentCell!!.signalProximity > cornerCell!!.signalProximity
        )
    }

    @Test
    fun testTurnAdvanceRefreshesActionPoints() {
        engine.probeCell(GridPosition(0, 0))
        assertEquals("AP should be 2 after probing", 2, engine.engineState.value.actionPoints)

        engine.advanceTurn()
        assertEquals("Turn count should increment to 2", 2, engine.engineState.value.turnCount)
        assertEquals("Action points should reset to max 3", 3, engine.engineState.value.actionPoints)
    }

    @Test
    fun testEarthyGreenSystemPaletteValues() {
        // Assert exact requested color codes: Charcoal background, Dark Maroon border, Red text
        assertEquals(0xFF242424L, ColorCharcoal.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFF242424L, ColorCharcoalSurface.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFF3B0A16L, ColorDarkMaroon.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFFFF3B45L, ColorRedTextPrimary.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFFFF6B74L, ColorRedTextSecondary.value.toLong().shr(32).and(0xFFFFFFFF))

        // Assert theme color scheme tokens
        assertEquals(ColorNeonRed, EarthyGreenColorScheme.primary)
        assertEquals(ColorCharcoal, EarthyGreenColorScheme.background)
        assertEquals(ColorCharcoalSurface, EarthyGreenColorScheme.surface)
    }

    @Test
    fun testResponsiveGridDimensionsAdaptation() {
        // Test 4x4 compact matrix
        val engine4x4 = TacticalGridPuzzleEngine(4, 4)
        assertEquals(4, engine4x4.engineState.value.gridWidth)
        assertEquals(4, engine4x4.engineState.value.gridHeight)
        assertEquals(4, engine4x4.engineState.value.cells.size)
        assertEquals(4, engine4x4.engineState.value.cells[0].size)

        // Test 6x6 expanded matrix
        val engine6x6 = TacticalGridPuzzleEngine(6, 6)
        assertEquals(6, engine6x6.engineState.value.gridWidth)
        assertEquals(6, engine6x6.engineState.value.gridHeight)
        assertEquals(6, engine6x6.engineState.value.cells.size)
        assertEquals(6, engine6x6.engineState.value.cells[0].size)
    }

    @Test
    fun testDisarmHazardUpdatesCellStatus() {
        val hazardCell = engine.engineState.value.cells.flatten().firstOrNull { it.type == InvestigationCellType.HAZARD_ANOMALY }
        assertNotNull("Hazard cell should exist on initialized grid", hazardCell)
        val hazardPos = hazardCell!!.position
        engine.probeCell(hazardPos)
        val result = engine.disarmHazard(hazardPos)
        assertTrue(result.isSuccess)
        val cell = engine.engineState.value.getCell(hazardPos)
        assertNotNull(cell)
        assertEquals(CellDiscoveryStatus.DISARMED, cell!!.status)
    }
}
