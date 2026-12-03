package com.example

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.datastore.GamePreferencesDataStore
import com.example.data.datastore.InventoryPreferences
import com.example.data.datastore.PlayerProgressPreferences
import com.example.data.datastore.PlayerStatsPreferences
import com.example.ui.viewmodel.GameStateViewModel
import com.example.ui.viewmodel.TacticalActionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * ============================================================================
 * DATASTORE PREFERENCES INTEGRATION TESTS
 *
 * Verifies that:
 * 1. Player progress (XP, tactical level, unlocked skills, solved clues) is saved
 *    and loaded across application restarts.
 * 2. Inventory state (equipped items, upgrade levels, credits) persists cleanly.
 * 3. Player statistics (puzzles solved, score, streak, damage absorbed) persist.
 * 4. GameStateViewModel syncs with DataStore Preferences on operations and reload.
 * ============================================================================
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameStateDataStoreIntegrationTest {

    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    private lateinit var context: Context
    private lateinit var testDataStore: GamePreferencesDataStore
    private lateinit var dataStoreFile: File

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext<Context>()
        dataStoreFile = tmpFolder.newFile("test_nyxastrix_game_preferences.preferences_pb")
        val preferencesDataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { dataStoreFile }
        )
        testDataStore = GamePreferencesDataStore(preferencesDataStore)
    }

    @After
    fun tearDown() {
        if (dataStoreFile.exists()) {
            dataStoreFile.delete()
        }
    }

    @Test
    fun testDataStoreSavesAndLoadsPlayerProgress() = testScope.runTest {
        val initialProgress = PlayerProgressPreferences(
            callsign = "PHANTOM-9",
            agentName = "Cipher Operative",
            avatarIndex = 3,
            level = 4,
            xp = 1200,
            credits = 750,
            tacticalLevel = 3,
            tacticalXp = 320,
            currentMissionId = "m03_memory_surge",
            isTutorialCompleted = true,
            unlockedTacticalSkills = setOf("grid_scanner", "signal_jammer"),
            solvedClueIds = setOf("clue_cipher_01", "clue_memory_02")
        )

        testDataStore.savePlayerProgress(initialProgress)

        val loaded = testDataStore.playerProgressFlow.first()
        assertEquals("PHANTOM-9", loaded.callsign)
        assertEquals("Cipher Operative", loaded.agentName)
        assertEquals(3, loaded.avatarIndex)
        assertEquals(4, loaded.level)
        assertEquals(1200, loaded.xp)
        assertEquals(750, loaded.credits)
        assertEquals(3, loaded.tacticalLevel)
        assertEquals(320, loaded.tacticalXp)
        assertEquals("m03_memory_surge", loaded.currentMissionId)
        assertTrue(loaded.isTutorialCompleted)
        assertTrue(loaded.unlockedTacticalSkills.contains("grid_scanner"))
        assertTrue(loaded.unlockedTacticalSkills.contains("signal_jammer"))
        assertTrue(loaded.solvedClueIds.contains("clue_cipher_01"))
        assertTrue(loaded.solvedClueIds.contains("clue_memory_02"))
    }

    @Test
    fun testDataStoreSavesAndLoadsInventoryPreferences() = testScope.runTest {
        val inventory = InventoryPreferences(
            equippedItemIds = setOf("item_rig_cyberdeck", "item_quantum_bypass"),
            ownedItemIds = setOf("item_rig_cyberdeck", "item_quantum_bypass", "item_neuro_scanner"),
            itemUpgradeLevels = mapOf("item_rig_cyberdeck" to 3, "item_quantum_bypass" to 2),
            totalCreditsSpent = 450
        )

        testDataStore.saveInventory(inventory)

        val loaded = testDataStore.inventoryFlow.first()
        assertEquals(setOf("item_rig_cyberdeck", "item_quantum_bypass"), loaded.equippedItemIds)
        assertEquals(3, loaded.itemUpgradeLevels["item_rig_cyberdeck"])
        assertEquals(2, loaded.itemUpgradeLevels["item_quantum_bypass"])
        assertEquals(450, loaded.totalCreditsSpent)

        // Test toggle item equip
        testDataStore.toggleEquipItem("item_neuro_scanner", true)
        val afterEquip = testDataStore.inventoryFlow.first()
        assertTrue(afterEquip.equippedItemIds.contains("item_neuro_scanner"))

        testDataStore.toggleEquipItem("item_rig_cyberdeck", false)
        val afterUnequip = testDataStore.inventoryFlow.first()
        assertFalse(afterUnequip.equippedItemIds.contains("item_rig_cyberdeck"))
    }

    @Test
    fun testDataStoreSavesAndLoadsPlayerStats() = testScope.runTest {
        val stats = PlayerStatsPreferences(
            puzzlesSolved = 15,
            puzzlesAttempted = 16,
            totalScore = 84500,
            perfectBreaches = 8,
            accuracyPercentage = 94.5f,
            currentStreak = 5,
            highestStreak = 7,
            totalDamageAbsorbed = 230,
            cluesDecryptedCount = 28,
            adversariesJammedCount = 9,
            firewallsBreachedCount = 14
        )

        testDataStore.savePlayerStats(stats)

        val loaded = testDataStore.playerStatsFlow.first()
        assertEquals(15, loaded.puzzlesSolved)
        assertEquals(16, loaded.puzzlesAttempted)
        assertEquals(84500, loaded.totalScore)
        assertEquals(8, loaded.perfectBreaches)
        assertEquals(5, loaded.currentStreak)
        assertEquals(230, loaded.totalDamageAbsorbed)
        assertEquals(28, loaded.cluesDecryptedCount)
        assertEquals(9, loaded.adversariesJammedCount)
        assertEquals(14, loaded.firewallsBreachedCount)

        // Record a puzzle victory and verify stats increment correctly
        testDataStore.recordPuzzleVictory(
            score = 5000,
            xpEarned = 150,
            creditsEarned = 100,
            isPerfect = true,
            cluesDecrypted = 2,
            adversariesJammed = 1,
            firewallsBreached = 1
        )

        val afterVictory = testDataStore.playerStatsFlow.first()
        assertEquals(16, afterVictory.puzzlesSolved)
        assertEquals(89500, afterVictory.totalScore)
        assertEquals(9, afterVictory.perfectBreaches)
        assertEquals(6, afterVictory.currentStreak)
        assertEquals(30, afterVictory.cluesDecryptedCount)
        assertEquals(10, afterVictory.adversariesJammedCount)
        assertEquals(15, afterVictory.firewallsBreachedCount)
    }

    @Test
    fun testGameStateViewModelLoadsAndPersistsAcrossRestarts() = testScope.runTest {
        // Pre-populate DataStore with an existing player profile
        testDataStore.savePlayerProgress(
            PlayerProgressPreferences(
                callsign = "VORTEX-1",
                agentName = "Vortex Operative",
                credits = 900,
                tacticalLevel = 2,
                tacticalXp = 180,
                unlockedTacticalSkills = setOf("grid_scanner"),
                solvedClueIds = setOf("clue_cipher_01")
            )
        )
        testDataStore.saveInventory(
            InventoryPreferences(
                equippedItemIds = setOf("item_icebreaker"),
                itemUpgradeLevels = mapOf("item_icebreaker" to 2)
            )
        )

        // Launch first ViewModel session (Simulating first run)
        val firstSessionViewModel = GameStateViewModel(dataStore = testDataStore)
        firstSessionViewModel.loadDataFromDataStore()

        // Wait for flows to emit to state
        testDispatcher.scheduler.advanceUntilIdle()

        val firstState = firstSessionViewModel.uiState.value
        assertEquals("VORTEX-1", firstState.playerCallsign)
        assertEquals(900, firstState.playerCredits)
        assertEquals(2, firstState.tacticalLevel)
        assertEquals(180, firstState.tacticalXp)
        assertTrue("Grid Scanner should be unlocked from DataStore",
            firstState.tacticalSkills.first { it.id == "grid_scanner" }.isUnlocked)
        assertTrue("clue_cipher_01 should be marked solved from DataStore",
            firstState.clues.first { it.id == "clue_cipher_01" }.isSolved)

        // Perform tactical actions in the first session:
        // Execute probe node to gain tactical XP (80 XP added by gaining XP)
        firstSessionViewModel.gainTacticalXp(80, "Infiltration Probe")
        testDispatcher.scheduler.advanceUntilIdle()

        // Upgrade item in inventory
        firstSessionViewModel.upgradeInventoryItem("item_icebreaker", cost = 100)
        testDispatcher.scheduler.advanceUntilIdle()

        // Stop first session (simulating app process termination)
        firstSessionViewModel.stopTurnTimer()

        // Verify DataStore directly contains the updated data
        val progressAfterSession = testDataStore.playerProgressFlow.first()
        assertEquals(260, progressAfterSession.tacticalXp) // 180 + 80 = 260 XP -> Level 3
        assertEquals(3, progressAfterSession.tacticalLevel)

        val inventoryAfterSession = testDataStore.inventoryFlow.first()
        assertEquals(3, inventoryAfterSession.itemUpgradeLevels["item_icebreaker"])

        // Launch SECOND ViewModel session (Simulating App Restart!)
        val secondSessionViewModel = GameStateViewModel(dataStore = testDataStore)
        secondSessionViewModel.loadDataFromDataStore()
        testDispatcher.scheduler.advanceUntilIdle()

        val secondState = secondSessionViewModel.uiState.value
        assertEquals("VORTEX-1", secondState.playerCallsign)
        assertEquals(3, secondState.tacticalLevel)
        assertEquals(260, secondState.tacticalXp)
        assertEquals(3, secondState.itemUpgradeLevels["item_icebreaker"])
        secondSessionViewModel.stopTurnTimer()
    }
}
