package com.example

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.example.data.datastore.DataStoreManager
import com.example.data.datastore.GamePreferencesDataStore
import com.example.data.datastore.InventoryPreferences
import com.example.data.datastore.PlayerProgressPreferences
import com.example.data.datastore.PlayerStatsPreferences
import com.example.ui.viewmodel.GameStateViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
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
 * Unit tests verifying AndroidX DataStore Preferences persistence
 * and integration with GameStateViewModel across app restarts:
 * 1. Player progress saving, loading, and state reactivity (XP, Level, Credits, Unlocked Skills, Solved Clues)
 * 2. Inventory management (Equipping items, Upgrading items, Credits consumption)
 * 3. Gameplay statistics tracking (Puzzles Solved, Total Score, Perfect Breaches, Streaks, Damage Absorbed)
 * 4. Cross-session state recovery: Simulates restarting the application by instantiating a new
 *    GameStateViewModel instance connected to the same persistent DataStore.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameStateViewModelDataStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val dataStoreCache = mutableMapOf<File, GamePreferencesDataStore>()

    private fun createTestDataStore(file: File): GamePreferencesDataStore {
        return dataStoreCache.getOrPut(file) {
            val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
                scope = testScope,
                produceFile = { file }
            )
            GamePreferencesDataStore(dataStore)
        }
    }

    @Test
    fun testDataStoreInitialDefaultValues() = testScope.runTest {
        val prefsFile = tempFolder.newFile("defaults_${System.nanoTime()}.preferences_pb")
        val ds = createTestDataStore(prefsFile)
        val (progress, inventory, stats) = ds.loadInitialState()

        assertEquals("SPECTRE-7", progress.callsign)
        assertEquals("Agent Nyx", progress.agentName)
        assertEquals(250, progress.credits)
        assertEquals(1, progress.level)
        assertEquals(0, progress.xp)
        assertEquals(1, progress.tacticalLevel)
        assertEquals(0, progress.tacticalXp)
        assertTrue(inventory.equippedItemIds.contains("item_rig_cyberdeck"))
        assertEquals(0, stats.puzzlesSolved)
        assertEquals(0, stats.totalScore)
    }

    @Test
    fun testSaveAndLoadPlayerProgressAcrossRestarts() = testScope.runTest {
        val prefsFile = tempFolder.newFile("shared_progress.preferences_pb")
        val dataStore1 = createTestDataStore(prefsFile)

        // Session 1: Create ViewModel with DataStore, modify progress
        val vm1 = GameStateViewModel(dataStore = dataStore1)
        dataStore1.savePlayerProgress(
            PlayerProgressPreferences(
                callsign = "CIPHER-9",
                agentName = "Agent Valkyrie",
                credits = 980,
                level = 4,
                xp = 650,
                tacticalLevel = 3,
                tacticalXp = 320,
                unlockedTacticalSkills = setOf("grid_scanner", "signal_jammer"),
                solvedClueIds = setOf("clue_cipher_01", "clue_neural_02")
            )
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val updatedProgress = dataStore1.playerProgressFlow.first()
        assertEquals("CIPHER-9", updatedProgress.callsign)
        assertEquals(980, updatedProgress.credits)
        assertEquals(320, updatedProgress.tacticalXp)

        vm1.stopTurnTimer()

        // Session 2: App restart simulation - create new ViewModel connected to the same file
        val dataStore2 = createTestDataStore(prefsFile)
        val vm2 = GameStateViewModel(dataStore = dataStore2)
        vm2.loadDataFromDataStore()
        testDispatcher.scheduler.advanceUntilIdle()

        val state2 = vm2.uiState.value
        assertEquals("CIPHER-9", state2.playerCallsign)
        assertEquals("Agent Valkyrie", state2.playerAgentName)
        assertEquals(980, state2.playerCredits)
        assertEquals(4, state2.playerLevel)
        assertEquals(650, state2.playerXp)
        assertEquals(3, state2.tacticalLevel)
        assertEquals(320, state2.tacticalXp)

        // Verify skills and clues loaded
        assertTrue(state2.tacticalSkills.first { it.id == "grid_scanner" }.isUnlocked)
        assertTrue(state2.tacticalSkills.first { it.id == "signal_jammer" }.isUnlocked)
        assertTrue(state2.clues.first { it.id == "clue_cipher_01" }.isSolved)

        vm2.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun testInventoryEquipAndUpgradePersistence() = testScope.runTest {
        val prefsFile = tempFolder.newFile("inventory_test.preferences_pb")
        val dataStore = createTestDataStore(prefsFile)

        val vm = GameStateViewModel(dataStore = dataStore)
        testDispatcher.scheduler.advanceUntilIdle()

        // Initial equip state
        assertTrue(vm.uiState.value.isItemEquipped("item_rig_cyberdeck"))

        // Toggle equip new item
        vm.toggleEquipInventoryItem("item_neuro_scanner", true)
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(vm.uiState.value.isItemEquipped("item_neuro_scanner"))

        // Upgrade item
        val initialCredits = vm.uiState.value.playerCredits
        val initialLevel = vm.uiState.value.getItemUpgradeLevel("item_rig_cyberdeck")
        vm.upgradeInventoryItem("item_rig_cyberdeck", cost = 100)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(initialLevel + 1, vm.uiState.value.getItemUpgradeLevel("item_rig_cyberdeck"))
        assertEquals(initialCredits - 100, vm.uiState.value.playerCredits)

        // Verify DataStore directly contains these persisted values
        val persistedInv = dataStore.inventoryFlow.first()
        assertTrue(persistedInv.equippedItemIds.contains("item_neuro_scanner"))
        assertEquals(2, persistedInv.itemUpgradeLevels["item_rig_cyberdeck"])

        vm.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun testPlayerStatsAndVictoryRecordingPersistence() = testScope.runTest {
        val prefsFile = tempFolder.newFile("stats_test.preferences_pb")
        val dataStore = createTestDataStore(prefsFile)

        val vm = GameStateViewModel(dataStore = dataStore)
        testDispatcher.scheduler.advanceUntilIdle()

        // Record a puzzle victory
        vm.recordOperationVictory(
            score = 1500,
            xp = 200,
            credits = 75,
            isPerfect = true,
            cluesDecrypted = 2,
            adversariesJammed = 1,
            firewallsBreached = 2
        )
        testDispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(1, state.statsPuzzlesSolved)
        assertEquals(1500, state.statsTotalScore)
        assertEquals(1, state.statsPerfectBreaches)
        assertEquals(1, state.statsCurrentStreak)
        assertEquals(2, state.statsCluesDecrypted)
        assertEquals(1, state.statsAdversariesJammed)
        assertEquals(2, state.statsFirewallsBreached)

        // Verify DataStore received persisted stats
        val persistedStats = dataStore.playerStatsFlow.first()
        assertEquals(1, persistedStats.puzzlesSolved)
        assertEquals(1500, persistedStats.totalScore)
        assertEquals(1, persistedStats.perfectBreaches)
        assertEquals(2, persistedStats.cluesDecryptedCount)

        vm.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun testDamageAbsorbedTrackingInDataStore() = testScope.runTest {
        val prefsFile = tempFolder.newFile("damage_test.preferences_pb")
        val dataStore = createTestDataStore(prefsFile)

        val vm = GameStateViewModel(dataStore = dataStore)
        testDispatcher.scheduler.advanceUntilIdle()

        // Take damage that gets absorbed by shield
        vm.takeDamage(25, "EMP Discharge")
        testDispatcher.scheduler.advanceUntilIdle()

        val persistedStats = dataStore.playerStatsFlow.first()
        assertEquals(25, persistedStats.totalDamageAbsorbed)

        vm.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun testResetGameStatePreservesLoadedPreferences() = testScope.runTest {
        val prefsFile = tempFolder.newFile("reset_test_${System.nanoTime()}.preferences_pb")
        val ds = createTestDataStore(prefsFile)
        val vm = GameStateViewModel(dataStore = ds)
        testDispatcher.scheduler.advanceUntilIdle()

        // Modify player state
        vm.gainTacticalXp(120, "Mission Bonus")
        vm.recordOperationVictory(score = 800, xp = 100, credits = 50, isPerfect = false)
        testDispatcher.scheduler.advanceUntilIdle()

        val xpBefore = vm.uiState.value.tacticalXp
        val scoreBefore = vm.uiState.value.statsTotalScore

        // Reset tactical battle
        vm.resetGameState(missionId = "m02_breach_02")
        testDispatcher.scheduler.advanceUntilIdle()

        // Progress and stats should still be preserved
        val stateAfter = vm.uiState.value
        assertEquals("m02_breach_02", stateAfter.missionId)
        assertEquals(xpBefore, stateAfter.tacticalXp)
        assertEquals(scoreBefore, stateAfter.statsTotalScore)

        vm.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun testDiagnosticSavePlayerStatsViaDataStoreManagerRestartViewModel() = testScope.runTest {
        val prefsFile = tempFolder.newFile("diagnostic_manager_stats_${System.nanoTime()}.preferences_pb")
        val testDataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { prefsFile }
        )
        val manager1 = DataStoreManager(testDataStore)

        // Session 1: Create GameStateViewModel with DataStoreManager
        val vm1 = GameStateViewModel(dataStoreManager = manager1)
        testDispatcher.scheduler.advanceUntilIdle()

        // Simulate saving player stats via DataStoreManager
        val diagnosticStats = PlayerStatsPreferences(
            puzzlesSolved = 24,
            puzzlesAttempted = 25,
            totalScore = 485000,
            perfectBreaches = 14,
            accuracyPercentage = 96.0f,
            currentStreak = 8,
            highestStreak = 12,
            totalDamageAbsorbed = 1450,
            cluesDecryptedCount = 38,
            adversariesJammedCount = 19,
            firewallsBreachedCount = 22,
            totalPlaytimeSeconds = 7200L,
            lastSavedTimestamp = System.currentTimeMillis()
        )
        manager1.savePlayerStats(diagnosticStats)

        // Also simulate saving player state (XP, credits, inventory, unlocked skills)
        val testInventory = setOf("item_rig_cyberdeck", "item_icebreaker", "item_quantum_bypass")
        val testEquipped = setOf("item_rig_cyberdeck", "item_quantum_bypass")
        val testSkills = setOf("grid_scanner", "signal_jammer")
        val testUpgrades = mapOf("item_rig_cyberdeck" to 3, "item_quantum_bypass" to 2)

        manager1.savePlayerState(
            xp = 1750,
            credits = 4200,
            inventory = testInventory,
            equippedItems = testEquipped,
            unlockedSkills = testSkills,
            level = 4,
            tacticalXp = 520,
            tacticalLevel = 4,
            upgrades = testUpgrades
        )
        testDispatcher.scheduler.advanceUntilIdle()

        // Clean up session 1 ViewModel
        vm1.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()

        // Session 2: App restart simulation - create new ViewModel connected to the same DataStoreManager
        val manager2 = DataStoreManager(testDataStore)
        val vm2 = GameStateViewModel(dataStoreManager = manager2)
        vm2.loadDataFromDataStore()
        testDispatcher.scheduler.advanceUntilIdle()

        // Verify that the values are correctly restored!
        val state2 = vm2.uiState.value
        assertEquals("Puzzles solved should be correctly restored", 24, state2.statsPuzzlesSolved)
        assertEquals("Total score should be correctly restored", 485000, state2.statsTotalScore)
        assertEquals("Perfect breaches should be correctly restored", 14, state2.statsPerfectBreaches)
        assertEquals("Current streak should be correctly restored", 8, state2.statsCurrentStreak)
        assertEquals("Damage absorbed should be correctly restored", 1450, state2.statsDamageAbsorbed)
        assertEquals("Clues decrypted count should be correctly restored", 38, state2.statsCluesDecrypted)
        assertEquals("Adversaries jammed count should be correctly restored", 19, state2.statsAdversariesJammed)
        assertEquals("Firewalls breached count should be correctly restored", 22, state2.statsFirewallsBreached)

        // Verify player XP, credits, level, skills, and inventory are restored
        assertEquals("Player XP should be correctly restored", 1750, state2.playerXp)
        assertEquals("Player credits should be correctly restored", 4200, state2.playerCredits)
        assertEquals("Player level should be correctly restored", 4, state2.playerLevel)
        assertEquals("Tactical XP should be correctly restored", 520, state2.tacticalXp)
        assertEquals("Tactical level should be correctly restored", 4, state2.tacticalLevel)
        assertEquals("Equipped item IDs should match", testEquipped, state2.equippedItemIds)
        assertEquals("Owned item IDs should match", testInventory, state2.ownedItemIds)
        assertEquals(3, state2.getItemUpgradeLevel("item_rig_cyberdeck"))
        assertEquals(2, state2.getItemUpgradeLevel("item_quantum_bypass"))
        assertTrue("Grid Scanner should be unlocked", state2.tacticalSkills.first { it.id == "grid_scanner" }.isUnlocked)
        assertTrue("Signal Jammer should be unlocked", state2.tacticalSkills.first { it.id == "signal_jammer" }.isUnlocked)

        vm2.stopTurnTimer()
        testDispatcher.scheduler.advanceUntilIdle()
    }
}
