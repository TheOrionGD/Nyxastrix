package com.example.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.io.IOException

/**
 * ============================================================================
 * DATA STORE MANAGER
 *
 * Handles saving and retrieving persistent player state:
 * - XP (player XP, tactical XP)
 * - Credits
 * - Inventory (equipped item IDs, owned item IDs, item upgrade levels)
 * - Unlocked skills (tactical skills set)
 * - Full player profile and telemetry stats
 *
 * Provides real-time reactive flows and synchronized persistence to ensure
 * zero state loss across application restarts.
 * ============================================================================
 */
data class PlayerPersistentState(
    val callsign: String = "SPECTRE-7",
    val agentName: String = "Agent Nyx",
    val avatarIndex: Int = 0,
    val playerLevel: Int = 1,
    val playerXp: Int = 0,
    val playerCredits: Int = 250,
    val tacticalLevel: Int = 1,
    val tacticalXp: Int = 0,
    val currentMissionId: String = "m01_tactical_01",
    val isTutorialCompleted: Boolean = false,
    val unlockedSkills: Set<String> = emptySet(),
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
    val solvedClueIds: Set<String> = emptySet(),
    val discoveredClueIds: Set<String> = emptySet(),
    val puzzlesSolved: Int = 0,
    val totalScore: Int = 0,
    val perfectBreaches: Int = 0,
    val currentStreak: Int = 0,
    val damageAbsorbed: Int = 0,
    val cluesDecrypted: Int = 0,
    val adversariesJammed: Int = 0,
    val firewallsBreached: Int = 0
)

open class DataStoreManager(
    val dataStore: DataStore<Preferences>
) {
    private val prefsStore = GamePreferencesDataStore(dataStore)

    /**
     * Flow tracking whether DataStore has successfully loaded initial preferences.
     */
    private val _isInitialized = MutableStateFlow(false)
    val isInitializedFlow: StateFlow<Boolean> = _isInitialized.asStateFlow()

    /**
     * Unified reactive flow representing complete persistent player state.
     */
    val playerStateFlow: Flow<PlayerPersistentState> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val defaultEquipped = setOf("item_rig_cyberdeck", "item_icebreaker")
            val defaultOwned = setOf(
                "item_rig_cyberdeck",
                "item_icebreaker",
                "item_neuro_scanner",
                "item_shield_matrix",
                "item_quantum_bypass"
            )
            val upgradesJson = prefs[GamePreferencesDataStore.KEY_ITEM_UPGRADES_JSON]
            val upgradesMap = deserializeUpgradesJson(upgradesJson)

            PlayerPersistentState(
                callsign = prefs[GamePreferencesDataStore.KEY_CALLSIGN] ?: "SPECTRE-7",
                agentName = prefs[GamePreferencesDataStore.KEY_AGENT_NAME] ?: "Agent Nyx",
                avatarIndex = prefs[GamePreferencesDataStore.KEY_AVATAR_INDEX] ?: 0,
                playerLevel = prefs[GamePreferencesDataStore.KEY_PLAYER_LEVEL] ?: 1,
                playerXp = prefs[GamePreferencesDataStore.KEY_PLAYER_XP] ?: 0,
                playerCredits = prefs[GamePreferencesDataStore.KEY_CREDITS] ?: 250,
                tacticalLevel = prefs[GamePreferencesDataStore.KEY_TACTICAL_LEVEL] ?: 1,
                tacticalXp = prefs[GamePreferencesDataStore.KEY_TACTICAL_XP] ?: 0,
                currentMissionId = prefs[GamePreferencesDataStore.KEY_CURRENT_MISSION_ID] ?: "m01_tactical_01",
                isTutorialCompleted = prefs[GamePreferencesDataStore.KEY_TUTORIAL_COMPLETED] ?: false,
                unlockedSkills = prefs[GamePreferencesDataStore.KEY_UNLOCKED_SKILLS] ?: emptySet(),
                equippedItemIds = prefs[GamePreferencesDataStore.KEY_EQUIPPED_ITEMS] ?: defaultEquipped,
                ownedItemIds = prefs[GamePreferencesDataStore.KEY_OWNED_ITEMS] ?: defaultOwned,
                itemUpgradeLevels = if (upgradesMap.isNotEmpty()) upgradesMap else mapOf(
                    "item_rig_cyberdeck" to 1,
                    "item_icebreaker" to 1,
                    "item_neuro_scanner" to 1,
                    "item_shield_matrix" to 1,
                    "item_quantum_bypass" to 1
                ),
                solvedClueIds = prefs[GamePreferencesDataStore.KEY_SOLVED_CLUES] ?: emptySet(),
                discoveredClueIds = prefs[GamePreferencesDataStore.KEY_DISCOVERED_CLUES] ?: emptySet(),
                puzzlesSolved = prefs[GamePreferencesDataStore.KEY_PUZZLES_SOLVED] ?: 0,
                totalScore = prefs[GamePreferencesDataStore.KEY_TOTAL_SCORE] ?: 0,
                perfectBreaches = prefs[GamePreferencesDataStore.KEY_PERFECT_BREACHES] ?: 0,
                currentStreak = prefs[GamePreferencesDataStore.KEY_CURRENT_STREAK] ?: 0,
                damageAbsorbed = prefs[GamePreferencesDataStore.KEY_DAMAGE_ABSORBED] ?: 0,
                cluesDecrypted = prefs[GamePreferencesDataStore.KEY_CLUES_DECRYPTED] ?: 0,
                adversariesJammed = prefs[GamePreferencesDataStore.KEY_ADVERSARIES_JAMMED] ?: 0,
                firewallsBreached = prefs[GamePreferencesDataStore.KEY_FIREWALLS_BREACHED] ?: 0
            ).also {
                _isInitialized.value = true
            }
        }

    val playerProgressFlow: Flow<PlayerProgressPreferences> = prefsStore.playerProgressFlow
    val inventoryFlow: Flow<InventoryPreferences> = prefsStore.inventoryFlow
    val playerStatsFlow: Flow<PlayerStatsPreferences> = prefsStore.playerStatsFlow

    suspend fun loadInitialState(): PlayerPersistentState {
        val state = playerStateFlow.first()
        _isInitialized.value = true
        return state
    }

    /**
     * Saves the core player state: XP, credits, inventory, unlocked skills.
     */
    suspend fun savePlayerState(
        xp: Int,
        credits: Int,
        inventory: Set<String>,
        equippedItems: Set<String>,
        unlockedSkills: Set<String>,
        level: Int = 1,
        tacticalXp: Int = 0,
        tacticalLevel: Int = 1,
        upgrades: Map<String, Int>? = null
    ) {
        dataStore.edit { prefs ->
            prefs[GamePreferencesDataStore.KEY_PLAYER_XP] = xp
            prefs[GamePreferencesDataStore.KEY_PLAYER_LEVEL] = level
            prefs[GamePreferencesDataStore.KEY_CREDITS] = credits
            prefs[GamePreferencesDataStore.KEY_TACTICAL_XP] = tacticalXp
            prefs[GamePreferencesDataStore.KEY_TACTICAL_LEVEL] = tacticalLevel
            prefs[GamePreferencesDataStore.KEY_OWNED_ITEMS] = inventory
            prefs[GamePreferencesDataStore.KEY_EQUIPPED_ITEMS] = equippedItems
            prefs[GamePreferencesDataStore.KEY_UNLOCKED_SKILLS] = unlockedSkills
            if (upgrades != null) {
                prefs[GamePreferencesDataStore.KEY_ITEM_UPGRADES_JSON] = serializeUpgradesJson(upgrades)
            }
            prefs[GamePreferencesDataStore.KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    /**
     * Saves player stats.
     */
    suspend fun savePlayerStats(stats: PlayerStatsPreferences) {
        prefsStore.savePlayerStats(stats)
    }

    /**
     * Saves player progress.
     */
    suspend fun savePlayerProgress(progress: PlayerProgressPreferences) {
        prefsStore.savePlayerProgress(progress)
    }

    /**
     * Saves inventory.
     */
    suspend fun saveInventory(inventory: InventoryPreferences) {
        prefsStore.saveInventory(inventory)
    }

    /**
     * Updates XP and credits atomically.
     */
    suspend fun updateXpAndCredits(xp: Int, credits: Int, level: Int? = null) {
        dataStore.edit { prefs ->
            prefs[GamePreferencesDataStore.KEY_PLAYER_XP] = xp
            prefs[GamePreferencesDataStore.KEY_CREDITS] = credits
            if (level != null) {
                prefs[GamePreferencesDataStore.KEY_PLAYER_LEVEL] = level
            }
            prefs[GamePreferencesDataStore.KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    /**
     * Unlocks a tactical skill.
     */
    suspend fun unlockSkill(skillId: String) {
        dataStore.edit { prefs ->
            val currentSkills = prefs[GamePreferencesDataStore.KEY_UNLOCKED_SKILLS] ?: emptySet()
            prefs[GamePreferencesDataStore.KEY_UNLOCKED_SKILLS] = currentSkills + skillId
            prefs[GamePreferencesDataStore.KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    /**
     * Equips or unequips an inventory item.
     */
    suspend fun toggleEquipItem(itemId: String, equip: Boolean) {
        prefsStore.toggleEquipItem(itemId, equip)
    }

    /**
     * Records puzzle victory stats.
     */
    suspend fun recordPuzzleVictory(
        score: Int,
        xpEarned: Int,
        creditsEarned: Int,
        isPerfect: Boolean,
        cluesDecrypted: Int = 1,
        adversariesJammed: Int = 0,
        firewallsBreached: Int = 1
    ) {
        prefsStore.recordPuzzleVictory(
            score = score,
            xpEarned = xpEarned,
            creditsEarned = creditsEarned,
            isPerfect = isPerfect,
            cluesDecrypted = cluesDecrypted,
            adversariesJammed = adversariesJammed,
            firewallsBreached = firewallsBreached
        )
    }

    suspend fun incrementDamageAbsorbed(amount: Int) {
        prefsStore.incrementDamageAbsorbed(amount)
    }

    suspend fun incrementAdversaryJammed() {
        prefsStore.incrementAdversaryJammed()
    }

    suspend fun incrementFirewallsBreached() {
        prefsStore.incrementFirewallsBreached()
    }

    /**
     * Clears all stored DataStore preferences.
     */
    suspend fun clearAllData() {
        prefsStore.clearAllData()
    }

    private fun serializeUpgradesJson(map: Map<String, Int>): String {
        val json = JSONObject()
        map.forEach { (k, v) -> json.put(k, v) }
        return json.toString()
    }

    private fun deserializeUpgradesJson(jsonString: String?): Map<String, Int> {
        if (jsonString.isNullOrBlank()) return emptyMap()
        val map = mutableMapOf<String, Int>()
        try {
            val json = JSONObject(jsonString)
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = json.optInt(key, 1)
            }
        } catch (_: Exception) {}
        return map
    }

    companion object {
        @Volatile
        private var INSTANCE: DataStoreManager? = null

        fun getInstance(context: Context): DataStoreManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DataStoreManager(context.applicationContext.nyxastrixDataStore).also {
                    INSTANCE = it
                }
            }
        }
    }
}
