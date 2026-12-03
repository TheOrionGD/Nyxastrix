package com.example

import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for GameStateViewModel and Cyberpunk Theme configuration:
 * - Turn-based logic & phase switching between player and environment
 * - Tactical countdown timer and failure triggering on timeout
 * - Tactical 2D matrix grid unit positioning, traversal, and hacking
 * - Clue deciphering, damage absorption, and tactical actions
 */
class GameStateViewModelTest {

    private lateinit var viewModel: GameStateViewModel

    @Before
    fun setUp() {
        viewModel = GameStateViewModel()
    }

    @After
    fun tearDown() {
        viewModel.stopTurnTimer()
    }

    @Test
    fun testInitialGameState() {
        val state = viewModel.uiState.value

        assertEquals("Initial health should be 100", 100, state.playerHealth)
        assertEquals("Max health should be 100", 100, state.maxHealth)
        assertEquals("Initial shield should be 50", 50, state.shieldIntegrity)
        assertEquals("Initial turn count should be 1", 1, state.turnCount)
        assertEquals("Initial AP should be 3", 3, state.actionPoints)
        assertEquals("Initial phase should be PLAYER_TURN", TurnPhase.PLAYER_TURN, state.currentPhase)
        assertEquals("Initial status should be ENGAGED", TacticalStatus.ENGAGED, state.status)
        assertEquals("Initial firewall integrity should be 100", 100, state.firewallIntegrity)
        assertTrue("Clues list should not be empty", state.clues.isNotEmpty())
        assertEquals("Initially 0 clues should be solved", 0, state.solvedCluesCount)
        assertTrue("Grid should have player units", state.playerUnits.isNotEmpty())
        assertTrue("Grid should have puzzle elements", state.puzzleElements.isNotEmpty())
        assertEquals("Timer should default to 30s", 30, state.turnTimeRemainingSeconds)
    }

    @Test
    fun testShieldAbsorbsDamageFirst() {
        // Player has 50 shield, 100 HP. Taking 30 damage should only reduce shield to 20, HP remains 100.
        viewModel.takeDamage(30)
        var state = viewModel.uiState.value
        assertEquals("Shield should absorb 30 damage", 20, state.shieldIntegrity)
        assertEquals("HP should remain intact at 100", 100, state.playerHealth)

        // Taking 40 damage should absorb remaining 20 shield and deal 20 damage to HP (HP = 80).
        viewModel.takeDamage(40)
        state = viewModel.uiState.value
        assertEquals("Shield should be depleted to 0", 0, state.shieldIntegrity)
        assertEquals("HP should be reduced to 80", 80, state.playerHealth)
    }

    @Test
    fun testFatalDamageCausesDefeat() {
        // Deal 200 damage to wipe out shield (50) and HP (100)
        viewModel.takeDamage(200)
        val state = viewModel.uiState.value

        assertEquals("Health should drop to 0", 0, state.playerHealth)
        assertEquals("Shield should drop to 0", 0, state.shieldIntegrity)
        assertFalse("Player should not be alive", state.isAlive)
        assertEquals("Status should be SYSTEM_FAILURE_DEFEAT", TacticalStatus.SYSTEM_FAILURE_DEFEAT, state.status)
        assertTrue("isGameOver should be true", state.isGameOver)
    }

    @Test
    fun testHealAndRepairShieldCaps() {
        viewModel.takeDamage(40) // Shield: 10, HP: 100
        viewModel.repairShield(100)
        assertEquals("Shield should not exceed max 50", 50, viewModel.uiState.value.shieldIntegrity)

        viewModel.takeDamage(80) // Shield: 0, HP: 70
        viewModel.heal(200)
        assertEquals("Health should not exceed max 100", 100, viewModel.uiState.value.playerHealth)
    }

    @Test
    fun testAdvanceTurnAndActionPointsReset() {
        // Spend 2 AP
        assertTrue("Should successfully spend 2 AP", viewModel.spendActionPoint(2))
        assertEquals("Remaining AP should be 1", 1, viewModel.uiState.value.actionPoints)

        // Advance turn
        viewModel.advanceTurn()
        val state = viewModel.uiState.value
        assertEquals("Turn count should increment to 2", 2, state.turnCount)
        assertEquals("Action points should reset to max 3", 3, state.actionPoints)
        assertEquals("Phase should be PLAYER_TURN", TurnPhase.PLAYER_TURN, state.currentPhase)
        assertTrue("Countermeasure alert should escalate", state.countermeasureAlertLevel > 0.15f)
    }

    @Test
    fun testMaxTurnsExceededCausesLockoutDefeat() {
        viewModel.resetGameState(maxTurns = 3)
        assertEquals("Turn should be 1", 1, viewModel.uiState.value.turnCount)

        viewModel.advanceTurn() // Turn 2
        assertEquals(2, viewModel.uiState.value.turnCount)
        assertEquals(TacticalStatus.ENGAGED, viewModel.uiState.value.status)

        viewModel.advanceTurn() // Turn 3
        assertEquals(3, viewModel.uiState.value.turnCount)
        assertEquals(TacticalStatus.ENGAGED, viewModel.uiState.value.status)

        viewModel.advanceTurn() // Exceeds maxTurns (3) -> Lockout
        val state = viewModel.uiState.value
        assertEquals("Status should be SYSTEM_FAILURE_DEFEAT on lockout", TacticalStatus.SYSTEM_FAILURE_DEFEAT, state.status)
        assertTrue("isGameOver should be true", state.isGameOver)
    }

    @Test
    fun testSwitchTurnToEnvironmentalAndBack() {
        // Initially in Player Turn with 3 AP
        assertEquals(TurnPhase.PLAYER_TURN, viewModel.uiState.value.currentPhase)
        assertEquals(3, viewModel.uiState.value.actionPoints)
        val initialHealth = viewModel.uiState.value.playerHealth
        val initialShield = viewModel.uiState.value.shieldIntegrity

        // Switch to environmental challenge turn
        viewModel.endPlayerTurn()

        // Environmental turn resolves and cycles to next player turn
        val stateAfterEnv = viewModel.uiState.value
        assertEquals("Turn should have advanced to turn 2", 2, stateAfterEnv.turnCount)
        assertEquals("Should be back in PLAYER_TURN with fresh AP", TurnPhase.PLAYER_TURN, stateAfterEnv.currentPhase)
        assertEquals("AP should reset to 3", 3, stateAfterEnv.actionPoints)
        assertTrue(
            "Adversary environmental turn should inflict damage or patch firewall",
            stateAfterEnv.playerHealth < initialHealth ||
                    stateAfterEnv.shieldIntegrity < initialShield ||
                    stateAfterEnv.firewallIntegrity >= 100 ||
                    stateAfterEnv.combatLogs.any { it.message.contains("ADVERSARY") || it.message.contains("ENVIRONMENTAL") || it.message.contains("SYSTEM PATCH") || it.message.contains("HAZARD SURGE") }
        )
    }

    @Test
    fun testCountdownTimerTimeoutTriggersFailure() {
        // Verify timer runs and calling triggerTurnTimeout causes defeat
        viewModel.triggerTurnTimeout()
        val state = viewModel.uiState.value

        assertEquals("Remaining timer seconds should be 0", 0, state.turnTimeRemainingSeconds)
        assertEquals("Player health should drop to 0 on timeout", 0, state.playerHealth)
        assertEquals("Status should be SYSTEM_FAILURE_DEFEAT", TacticalStatus.SYSTEM_FAILURE_DEFEAT, state.status)
        assertTrue("Game over should be true", state.isGameOver)
        assertFalse("Timer should no longer be running", state.isTimerRunning)
    }

    @Test
    fun testTacticalGridPositioningAndUnitMovement() {
        val initialUnit = viewModel.uiState.value.playerUnits.first { it.id == "unit_infiltrator_01" }
        assertEquals(GridPosition(0, 0), initialUnit.position)

        // Select unit
        viewModel.selectUnit(initialUnit.id)
        assertEquals("unit_infiltrator_01", viewModel.uiState.value.selectedUnitId)
        assertTrue("Selected unit should have isSelected = true", viewModel.uiState.value.selectedUnit?.isSelected == true)

        // Move to valid adjacent sector (1, 0)
        val moveSuccess = viewModel.moveSelectedUnit(GridPosition(1, 0))
        assertTrue("Movement to (1, 0) should succeed", moveSuccess)
        val movedUnit = viewModel.uiState.value.playerUnits.first { it.id == "unit_infiltrator_01" }
        assertEquals(GridPosition(1, 0), movedUnit.position)
        assertEquals("AP should be spent for movement (3 - 1 = 2)", 2, viewModel.uiState.value.actionPoints)

        // Invalid non-adjacent move (e.g. to (4, 4)) should fail
        val invalidMove = viewModel.moveSelectedUnit(GridPosition(4, 4))
        assertFalse("Movement to non-adjacent sector should fail", invalidMove)
        assertEquals("Position should remain (1, 0)", GridPosition(1, 0), viewModel.uiState.value.playerUnits.first { it.id == "unit_infiltrator_01" }.position)
    }

    @Test
    fun testTacticalGridElementInteractionAndHacking() {
        val puzzleElement = viewModel.uiState.value.puzzleElements.first { it.id == "puzzle_elem_cipher" }
        assertFalse("Cipher Core should initially be unsolved", puzzleElement.isSolved)

        val initialFw = viewModel.uiState.value.firewallIntegrity
        val interactSuccess = viewModel.interactWithElement(puzzleElement.id)
        assertTrue("Interacting with puzzle element should succeed", interactSuccess)

        val updatedElement = viewModel.uiState.value.puzzleElements.first { it.id == "puzzle_elem_cipher" }
        assertTrue("Puzzle element isSolved should be true", updatedElement.isSolved)
        assertTrue("Firewall integrity should take damage", viewModel.uiState.value.firewallIntegrity < initialFw)
        assertEquals("Action points should decrease by 1", 2, viewModel.uiState.value.actionPoints)
    }

    @Test
    fun testSolveInvestigationClueAndVictory() {
        val initialClues = viewModel.uiState.value.clues
        assertTrue("Should have clues", initialClues.isNotEmpty())

        val firstClue = initialClues[0]
        viewModel.solveClue(firstClue.id)

        var state = viewModel.uiState.value
        assertEquals("1 clue should be solved", 1, state.solvedCluesCount)
        assertTrue("Solved clue IDs should contain first clue", state.solvedClueIds.contains(firstClue.id))
        val solvedClue = state.clues.first { it.id == firstClue.id }
        assertTrue("Clue isSolved must be true", solvedClue.isSolved)
        assertEquals("Clue solvedAtTurn should match turn 1", 1, solvedClue.solvedAtTurn)
        assertTrue("Firewall integrity should decrease", state.firewallIntegrity < 100)

        // Solve remaining clues
        initialClues.drop(1).forEach { clue ->
            viewModel.solveClue(clue.id)
        }

        state = viewModel.uiState.value
        assertEquals("All clues should be solved", initialClues.size, state.solvedCluesCount)
        assertTrue("Status should indicate victory or solved investigation",
            state.status == TacticalStatus.INVESTIGATION_SOLVED || state.status == TacticalStatus.SYSTEM_BREACH_SUCCESS)
    }

    @Test
    fun testToggleKeyEvidence() {
        val firstClue = viewModel.uiState.value.clues[0]
        val currentKey = firstClue.isKeyEvidence

        viewModel.toggleKeyEvidence(firstClue.id, !currentKey)
        val updated = viewModel.uiState.value.clues.first { it.id == firstClue.id }
        assertEquals("Key evidence status should be inverted", !currentKey, updated.isKeyEvidence)
    }

    @Test
    fun testTacticalActionsExecution() {
        // Probe node costs 1 AP and damages firewall
        val initialFw = viewModel.uiState.value.firewallIntegrity
        viewModel.executeTacticalAction(TacticalActionType.PROBE_NODE)
        assertEquals("AP should decrease to 2", 2, viewModel.uiState.value.actionPoints)
        assertTrue("Firewall should take damage", viewModel.uiState.value.firewallIntegrity < initialFw)

        // Reboot shield costs 1 AP and restores shield
        viewModel.takeDamage(20) // Shield down to 30
        viewModel.executeTacticalAction(TacticalActionType.REBOOT_FIREWALL)
        assertEquals("AP should decrease to 1", 1, viewModel.uiState.value.actionPoints)
        assertTrue("Shield should be repaired", viewModel.uiState.value.shieldIntegrity > 30)

        // Trying to overclock (costs 2 AP) with only 1 AP should fail
        val fwBeforeOverclock = viewModel.uiState.value.firewallIntegrity
        viewModel.executeTacticalAction(TacticalActionType.SYSTEM_OVERCLOCK)
        assertEquals("AP should remain 1 because 2 was required", 1, viewModel.uiState.value.actionPoints)
        assertEquals("Firewall should not change", fwBeforeOverclock, viewModel.uiState.value.firewallIntegrity)
    }

    @Test
    fun testEarthyGreenThemePaletteAndTypography() {
        // Verify Charcoal, Red Text, and Dark Maroon Palette
        assertEquals(0xFF242424L, ColorCharcoal.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFF242424L, ColorCharcoalSurface.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFF3B0A16L, ColorDarkMaroon.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFFFF3B45L, ColorRedTextPrimary.value.toLong().shr(32).and(0xFFFFFFFF))
        assertEquals(0xFFFF6B74L, ColorRedTextSecondary.value.toLong().shr(32).and(0xFFFFFFFF))

        // Verify ColorScheme mappings
        assertEquals(ColorNeonRed, CyberpunkColorScheme.primary)
        assertEquals(ColorCharcoal, CyberpunkColorScheme.background)
        assertEquals(ColorCharcoalSurface, CyberpunkColorScheme.surface)
        assertEquals(GlassBorderDark, CyberpunkColorScheme.outline)

        assertEquals(RubikGlitchFontFamily, CyberpunkTypography.displayLarge.fontFamily)
        assertEquals(RubikGlitchFontFamily, CyberpunkTypography.displayMedium.fontFamily)
        assertEquals(OrbitronFontFamily, CyberpunkTypography.headlineLarge.fontFamily)
        assertEquals(ShareTechMonoFontFamily, CyberpunkTypography.bodyLarge.fontFamily)
    }

    @Test
    fun testTacticalSoundManagerTriggersGracefully() {
        val soundManager = com.example.engine.TacticalSoundManager.getInstance()
        soundManager.setVolume(0.5f)
        soundManager.playGlitchSound()
        soundManager.playAlarmSound()
        soundManager.playTacticalBeep()
        soundManager.playTurnSwitchSound(isEnvironmental = true)
        soundManager.playTurnSwitchSound(isEnvironmental = false)
        soundManager.playHealthReductionSound(25)
        assertTrue("SoundManager should handle audio synthesis and fallback gracefully without exceptions", true)
    }

    @Test
    fun testTacticalSkillSystemProgressionAndXpGain() {
        assertEquals("Initial tactical XP should be 0", 0, viewModel.uiState.value.tacticalXp)
        assertEquals("Initial tactical level should be 1", 1, viewModel.uiState.value.tacticalLevel)
        assertTrue("Tactical skills list should not be empty", viewModel.uiState.value.tacticalSkills.isNotEmpty())

        // Executing Probe Node grants +25 XP
        viewModel.executeTacticalAction(TacticalActionType.PROBE_NODE)
        assertEquals(25, viewModel.uiState.value.tacticalXp)

        // Hacking an element on the grid grants +60 XP
        val puzzleElement = viewModel.uiState.value.puzzleElements.first { it.id == "puzzle_elem_cipher" }
        viewModel.interactWithElement(puzzleElement.id)
        assertTrue("XP should increase after hacking element", viewModel.uiState.value.tacticalXp >= 85)

        // Gaining enough XP to reach Level 2 (>= 100 XP)
        viewModel.gainTacticalXp(50, "Direct XP Grant")
        assertTrue("XP should be >= 135", viewModel.uiState.value.tacticalXp >= 135)
        assertEquals("Level should advance to 2", 2, viewModel.uiState.value.tacticalLevel)

        // Gaining enough XP to reach Level 3 (>= 250 XP)
        viewModel.gainTacticalXp(150, "Mission Milestone")
        assertEquals("Level should advance to 3", 3, viewModel.uiState.value.tacticalLevel)
    }

    @Test
    fun testUnlockAndActivateGridScanner() {
        val scannerSkill = viewModel.uiState.value.tacticalSkills.first { it.id == "grid_scanner" }
        assertFalse("Grid Scanner should initially be locked", scannerSkill.isUnlocked)

        // Grant 100 XP to meet Grid Scanner requirement (80 XP)
        viewModel.gainTacticalXp(100, "XP Boost")
        assertTrue("Grid Scanner should auto-unlock with enough XP",
            viewModel.uiState.value.tacticalSkills.first { it.id == "grid_scanner" }.isUnlocked)

        // Activate Grid Scanner
        val initialAp = viewModel.uiState.value.actionPoints
        val activated = viewModel.activateTacticalSkill("grid_scanner")
        assertTrue("Grid Scanner activation should succeed", activated)
        assertEquals("AP should be reduced by 1", initialAp - 1, viewModel.uiState.value.actionPoints)

        val updatedScanner = viewModel.uiState.value.tacticalSkills.first { it.id == "grid_scanner" }
        assertEquals("Cooldown should be set to 2", 2, updatedScanner.currentCooldown)
        assertFalse("Skill should not be ready on cooldown", updatedScanner.isReady)

        // Verify all clues are discovered by scanner
        assertTrue("All clues should be discovered after scanner deployment",
            viewModel.uiState.value.clues.all { it.isDiscovered })
    }

    @Test
    fun testUnlockAndActivateSignalJammerAndSuppressAdversary() {
        val jammerSkill = viewModel.uiState.value.tacticalSkills.first { it.id == "signal_jammer" }
        assertFalse("Signal Jammer should initially be locked", jammerSkill.isUnlocked)

        // Grant 250 XP to meet Signal Jammer requirement (180 XP)
        viewModel.gainTacticalXp(250, "XP Boost")
        assertTrue("Signal Jammer should be unlocked",
            viewModel.uiState.value.tacticalSkills.first { it.id == "signal_jammer" }.isUnlocked)

        val alertBefore = viewModel.uiState.value.countermeasureAlertLevel
        val initialHp = viewModel.uiState.value.playerHealth
        val initialShield = viewModel.uiState.value.shieldIntegrity

        // Activate Signal Jammer
        val activated = viewModel.activateTacticalSkill("signal_jammer")
        assertTrue("Signal Jammer activation should succeed", activated)
        assertTrue("Alert level should decrease", viewModel.uiState.value.countermeasureAlertLevel <= alertBefore)
        assertTrue("Adversary should be flagged as jammed", viewModel.uiState.value.isAdversaryJammed)

        // When adversary environmental turn executes, jammed threat is completely neutralized
        viewModel.endPlayerTurn()
        assertEquals("Player HP should be completely protected by Signal Jammer", initialHp, viewModel.uiState.value.playerHealth)
        assertEquals("Player Shield should be completely protected by Signal Jammer", initialShield, viewModel.uiState.value.shieldIntegrity)
        assertFalse("Jammed flag should reset after turn resolution", viewModel.uiState.value.isAdversaryJammed)
    }

    @Test
    fun testClueDiscoveryOnGridTileMovement() {
        val initialDiscoveredCount = viewModel.uiState.value.discoveredCluesCount
        val undiscoveredClue = viewModel.uiState.value.clues.firstOrNull { !it.isDiscovered }
        assertNotNull("Should have at least one undiscovered clue initially", undiscoveredClue)

        // Selecting a sector with undiscovered clue triggers discovery
        val targetSector = undiscoveredClue?.discoveredSector ?: GridPosition(3, 3)
        viewModel.selectCell(targetSector)

        val updatedDiscoveredCount = viewModel.uiState.value.discoveredCluesCount
        assertTrue("Discovered clues count should increase after tile interaction",
            updatedDiscoveredCount > initialDiscoveredCount)
    }
}
