package com.example.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import org.json.JSONObject

/**
 * ============================================================================
 * NYXASTRIX GAME DATASTORE PREFERENCES
 *
 * Implements persistent key-value storage using AndroidX DataStore Preferences.
 * Ensures player progress, tactical inventory, and gameplay statistics are
 * preserved and reloaded seamlessly across application restarts.
 * ============================================================================
 */

internal val Context.nyxastrixDataStore: DataStore<Preferences> by preferencesDataStore(name = "nyxastrix_game_preferences")

data class PlayerProgressPreferences(
    val callsign: String = "SPECTRE-7",
    val agentName: String = "Agent Nyx",
    val avatarIndex: Int = 0,
    val level: Int = 1,
    val xp: Int = 0,
    val credits: Int = 250,
    val tacticalLevel: Int = 1,
    val tacticalXp: Int = 0,
    val currentMissionId: String = "m01_tactical_01",
    val isTutorialCompleted: Boolean = false,
    val unlockedTacticalSkills: Set<String> = emptySet(),
    val solvedClueIds: Set<String> = emptySet(),
    val discoveredClueIds: Set<String> = emptySet()
)

data class InventoryPreferences(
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
    val totalCreditsSpent: Int = 0
)

data class PlayerStatsPreferences(
    val puzzlesSolved: Int = 0,
    val puzzlesAttempted: Int = 0,
    val totalScore: Int = 0,
    val perfectBreaches: Int = 0,
    val accuracyPercentage: Float = 100f,
    val currentStreak: Int = 0,
    val highestStreak: Int = 0,
    val totalDamageAbsorbed: Int = 0,
    val cluesDecryptedCount: Int = 0,
    val adversariesJammedCount: Int = 0,
    val firewallsBreachedCount: Int = 0,
    val totalPlaytimeSeconds: Long = 0L,
    val lastSavedTimestamp: Long = 0L
)

open class GamePreferencesDataStore(val dataStore: DataStore<Preferences>) {

    companion object {
        private const val TAG = "GamePreferencesDataStore"

        // --- Player Progress Keys ---
        val KEY_CALLSIGN = stringPreferencesKey("player_callsign")
        val KEY_AGENT_NAME = stringPreferencesKey("player_agent_name")
        val KEY_AVATAR_INDEX = intPreferencesKey("player_avatar_index")
        val KEY_PLAYER_LEVEL = intPreferencesKey("player_level")
        val KEY_PLAYER_XP = intPreferencesKey("player_xp")
        val KEY_CREDITS = intPreferencesKey("player_credits")
        val KEY_TACTICAL_LEVEL = intPreferencesKey("tactical_level")
        val KEY_TACTICAL_XP = intPreferencesKey("tactical_xp")
        val KEY_CURRENT_MISSION_ID = stringPreferencesKey("current_mission_id")
        val KEY_TUTORIAL_COMPLETED = booleanPreferencesKey("is_tutorial_completed")
        val KEY_UNLOCKED_SKILLS = stringSetPreferencesKey("unlocked_tactical_skills")
        val KEY_SOLVED_CLUES = stringSetPreferencesKey("solved_clue_ids")
        val KEY_DISCOVERED_CLUES = stringSetPreferencesKey("discovered_clue_ids")

        // --- Inventory Keys ---
        val KEY_EQUIPPED_ITEMS = stringSetPreferencesKey("equipped_item_ids")
        val KEY_OWNED_ITEMS = stringSetPreferencesKey("owned_item_ids")
        val KEY_ITEM_UPGRADES_JSON = stringPreferencesKey("item_upgrades_json")
        val KEY_CREDITS_SPENT = intPreferencesKey("total_credits_spent")

        // --- Player Stats Keys ---
        val KEY_PUZZLES_SOLVED = intPreferencesKey("stats_puzzles_solved")
        val KEY_PUZZLES_ATTEMPTED = intPreferencesKey("stats_puzzles_attempted")
        val KEY_TOTAL_SCORE = intPreferencesKey("stats_total_score")
        val KEY_PERFECT_BREACHES = intPreferencesKey("stats_perfect_breaches")
        val KEY_ACCURACY_PERCENT = floatPreferencesKey("stats_accuracy_percent")
        val KEY_CURRENT_STREAK = intPreferencesKey("stats_current_streak")
        val KEY_HIGHEST_STREAK = intPreferencesKey("stats_highest_streak")
        val KEY_DAMAGE_ABSORBED = intPreferencesKey("stats_damage_absorbed")
        val KEY_CLUES_DECRYPTED = intPreferencesKey("stats_clues_decrypted")
        val KEY_ADVERSARIES_JAMMED = intPreferencesKey("stats_adversaries_jammed")
        val KEY_FIREWALLS_BREACHED = intPreferencesKey("stats_firewalls_breached")
        val KEY_TOTAL_PLAYTIME_SECONDS = longPreferencesKey("stats_total_playtime_seconds")
        val KEY_LAST_SAVED_TIMESTAMP = longPreferencesKey("stats_last_saved_timestamp")

        @Volatile
        private var INSTANCE: GamePreferencesDataStore? = null

        fun getInstance(context: Context): GamePreferencesDataStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GamePreferencesDataStore(context.applicationContext.nyxastrixDataStore).also {
                    INSTANCE = it
                }
            }
        }
    }

    // --- READ FLOWS ---

    val playerProgressFlow: Flow<PlayerProgressPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PlayerProgressPreferences(
                callsign = prefs[KEY_CALLSIGN] ?: "SPECTRE-7",
                agentName = prefs[KEY_AGENT_NAME] ?: "Agent Nyx",
                avatarIndex = prefs[KEY_AVATAR_INDEX] ?: 0,
                level = prefs[KEY_PLAYER_LEVEL] ?: 1,
                xp = prefs[KEY_PLAYER_XP] ?: 0,
                credits = prefs[KEY_CREDITS] ?: 250,
                tacticalLevel = prefs[KEY_TACTICAL_LEVEL] ?: 1,
                tacticalXp = prefs[KEY_TACTICAL_XP] ?: 0,
                currentMissionId = prefs[KEY_CURRENT_MISSION_ID] ?: "m01_tactical_01",
                isTutorialCompleted = prefs[KEY_TUTORIAL_COMPLETED] ?: false,
                unlockedTacticalSkills = prefs[KEY_UNLOCKED_SKILLS] ?: emptySet(),
                solvedClueIds = prefs[KEY_SOLVED_CLUES] ?: emptySet(),
                discoveredClueIds = prefs[KEY_DISCOVERED_CLUES] ?: emptySet()
            )
        }

    val inventoryFlow: Flow<InventoryPreferences> = dataStore.data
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
            val upgradesJson = prefs[KEY_ITEM_UPGRADES_JSON]
            val upgradesMap = deserializeUpgradesJson(upgradesJson)

            InventoryPreferences(
                equippedItemIds = prefs[KEY_EQUIPPED_ITEMS] ?: defaultEquipped,
                ownedItemIds = prefs[KEY_OWNED_ITEMS] ?: defaultOwned,
                itemUpgradeLevels = if (upgradesMap.isNotEmpty()) upgradesMap else mapOf(
                    "item_rig_cyberdeck" to 1,
                    "item_icebreaker" to 1,
                    "item_neuro_scanner" to 1,
                    "item_shield_matrix" to 1,
                    "item_quantum_bypass" to 1
                ),
                totalCreditsSpent = prefs[KEY_CREDITS_SPENT] ?: 0
            )
        }

    val playerStatsFlow: Flow<PlayerStatsPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            PlayerStatsPreferences(
                puzzlesSolved = prefs[KEY_PUZZLES_SOLVED] ?: 0,
                puzzlesAttempted = prefs[KEY_PUZZLES_ATTEMPTED] ?: 0,
                totalScore = prefs[KEY_TOTAL_SCORE] ?: 0,
                perfectBreaches = prefs[KEY_PERFECT_BREACHES] ?: 0,
                accuracyPercentage = prefs[KEY_ACCURACY_PERCENT] ?: 100f,
                currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0,
                highestStreak = prefs[KEY_HIGHEST_STREAK] ?: 0,
                totalDamageAbsorbed = prefs[KEY_DAMAGE_ABSORBED] ?: 0,
                cluesDecryptedCount = prefs[KEY_CLUES_DECRYPTED] ?: 0,
                adversariesJammedCount = prefs[KEY_ADVERSARIES_JAMMED] ?: 0,
                firewallsBreachedCount = prefs[KEY_FIREWALLS_BREACHED] ?: 0,
                totalPlaytimeSeconds = prefs[KEY_TOTAL_PLAYTIME_SECONDS] ?: 0L,
                lastSavedTimestamp = prefs[KEY_LAST_SAVED_TIMESTAMP] ?: 0L
            )
        }

    // --- WRITE OPERATIONS ---

    suspend fun savePlayerProgress(progress: PlayerProgressPreferences) {
        dataStore.edit { prefs ->
            prefs[KEY_CALLSIGN] = progress.callsign
            prefs[KEY_AGENT_NAME] = progress.agentName
            prefs[KEY_AVATAR_INDEX] = progress.avatarIndex
            prefs[KEY_PLAYER_LEVEL] = progress.level
            prefs[KEY_PLAYER_XP] = progress.xp
            prefs[KEY_CREDITS] = progress.credits
            prefs[KEY_TACTICAL_LEVEL] = progress.tacticalLevel
            prefs[KEY_TACTICAL_XP] = progress.tacticalXp
            prefs[KEY_CURRENT_MISSION_ID] = progress.currentMissionId
            prefs[KEY_TUTORIAL_COMPLETED] = progress.isTutorialCompleted
            prefs[KEY_UNLOCKED_SKILLS] = progress.unlockedTacticalSkills
            prefs[KEY_SOLVED_CLUES] = progress.solvedClueIds
            prefs[KEY_DISCOVERED_CLUES] = progress.discoveredClueIds
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun updateTacticalProgress(
        tacticalXp: Int,
        tacticalLevel: Int,
        unlockedSkills: Set<String>,
        solvedClues: Set<String>,
        discoveredClues: Set<String>
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_TACTICAL_XP] = tacticalXp
            prefs[KEY_TACTICAL_LEVEL] = tacticalLevel
            prefs[KEY_UNLOCKED_SKILLS] = unlockedSkills
            prefs[KEY_SOLVED_CLUES] = solvedClues
            prefs[KEY_DISCOVERED_CLUES] = discoveredClues
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun saveInventory(inventory: InventoryPreferences) {
        dataStore.edit { prefs ->
            prefs[KEY_EQUIPPED_ITEMS] = inventory.equippedItemIds
            prefs[KEY_OWNED_ITEMS] = inventory.ownedItemIds
            prefs[KEY_ITEM_UPGRADES_JSON] = serializeUpgradesJson(inventory.itemUpgradeLevels)
            prefs[KEY_CREDITS_SPENT] = inventory.totalCreditsSpent
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun toggleEquipItem(itemId: String, equip: Boolean) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_EQUIPPED_ITEMS]?.toMutableSet() ?: mutableSetOf()
            if (equip) current.add(itemId) else current.remove(itemId)
            prefs[KEY_EQUIPPED_ITEMS] = current
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun upgradeItem(itemId: String, newLevel: Int, cost: Int) {
        dataStore.edit { prefs ->
            val upgrades = deserializeUpgradesJson(prefs[KEY_ITEM_UPGRADES_JSON]).toMutableMap()
            upgrades[itemId] = newLevel
            prefs[KEY_ITEM_UPGRADES_JSON] = serializeUpgradesJson(upgrades)

            val currentCredits = prefs[KEY_CREDITS] ?: 250
            prefs[KEY_CREDITS] = (currentCredits - cost).coerceAtLeast(0)

            val currentSpent = prefs[KEY_CREDITS_SPENT] ?: 0
            prefs[KEY_CREDITS_SPENT] = currentSpent + cost
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun savePlayerStats(stats: PlayerStatsPreferences) {
        dataStore.edit { prefs ->
            prefs[KEY_PUZZLES_SOLVED] = stats.puzzlesSolved
            prefs[KEY_PUZZLES_ATTEMPTED] = stats.puzzlesAttempted
            prefs[KEY_TOTAL_SCORE] = stats.totalScore
            prefs[KEY_PERFECT_BREACHES] = stats.perfectBreaches
            prefs[KEY_ACCURACY_PERCENT] = stats.accuracyPercentage
            prefs[KEY_CURRENT_STREAK] = stats.currentStreak
            prefs[KEY_HIGHEST_STREAK] = stats.highestStreak
            prefs[KEY_DAMAGE_ABSORBED] = stats.totalDamageAbsorbed
            prefs[KEY_CLUES_DECRYPTED] = stats.cluesDecryptedCount
            prefs[KEY_ADVERSARIES_JAMMED] = stats.adversariesJammedCount
            prefs[KEY_FIREWALLS_BREACHED] = stats.firewallsBreachedCount
            prefs[KEY_TOTAL_PLAYTIME_SECONDS] = stats.totalPlaytimeSeconds
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun recordPuzzleVictory(
        score: Int,
        xpEarned: Int,
        creditsEarned: Int,
        isPerfect: Boolean,
        cluesDecrypted: Int = 1,
        adversariesJammed: Int = 0,
        firewallsBreached: Int = 1
    ) {
        dataStore.edit { prefs ->
            val currentSolved = prefs[KEY_PUZZLES_SOLVED] ?: 0
            val currentAttempted = prefs[KEY_PUZZLES_ATTEMPTED] ?: 0
            val currentScore = prefs[KEY_TOTAL_SCORE] ?: 0
            val currentPerfect = prefs[KEY_PERFECT_BREACHES] ?: 0
            val currentStreak = prefs[KEY_CURRENT_STREAK] ?: 0
            val highestStreak = prefs[KEY_HIGHEST_STREAK] ?: 0
            val currentClues = prefs[KEY_CLUES_DECRYPTED] ?: 0
            val currentJammed = prefs[KEY_ADVERSARIES_JAMMED] ?: 0
            val currentBreached = prefs[KEY_FIREWALLS_BREACHED] ?: 0
            val currentXp = prefs[KEY_PLAYER_XP] ?: 0
            val currentCredits = prefs[KEY_CREDITS] ?: 250

            val nextStreak = currentStreak + 1
            prefs[KEY_PUZZLES_SOLVED] = currentSolved + 1
            prefs[KEY_PUZZLES_ATTEMPTED] = currentAttempted + 1
            prefs[KEY_TOTAL_SCORE] = currentScore + score
            prefs[KEY_PERFECT_BREACHES] = if (isPerfect) currentPerfect + 1 else currentPerfect
            prefs[KEY_CURRENT_STREAK] = nextStreak
            prefs[KEY_HIGHEST_STREAK] = maxOf(highestStreak, nextStreak)
            prefs[KEY_CLUES_DECRYPTED] = currentClues + cluesDecrypted
            prefs[KEY_ADVERSARIES_JAMMED] = currentJammed + adversariesJammed
            prefs[KEY_FIREWALLS_BREACHED] = currentBreached + firewallsBreached
            prefs[KEY_PLAYER_XP] = currentXp + xpEarned
            prefs[KEY_CREDITS] = currentCredits + creditsEarned
            prefs[KEY_LAST_SAVED_TIMESTAMP] = System.currentTimeMillis()
        }
    }

    suspend fun incrementDamageAbsorbed(amount: Int) {
        if (amount <= 0) return
        dataStore.edit { prefs ->
            val current = prefs[KEY_DAMAGE_ABSORBED] ?: 0
            prefs[KEY_DAMAGE_ABSORBED] = current + amount
        }
    }

    suspend fun incrementAdversaryJammed() {
        dataStore.edit { prefs ->
            val current = prefs[KEY_ADVERSARIES_JAMMED] ?: 0
            prefs[KEY_ADVERSARIES_JAMMED] = current + 1
        }
    }

    suspend fun incrementFirewallsBreached() {
        dataStore.edit { prefs ->
            val current = prefs[KEY_FIREWALLS_BREACHED] ?: 0
            prefs[KEY_FIREWALLS_BREACHED] = current + 1
        }
    }

    suspend fun loadInitialState(): Triple<PlayerProgressPreferences, InventoryPreferences, PlayerStatsPreferences> {
        val progress = playerProgressFlow.first()
        val inventory = inventoryFlow.first()
        val stats = playerStatsFlow.first()
        return Triple(progress, inventory, stats)
    }

    suspend fun clearAllData() {
        dataStore.edit { it.clear() }
    }

    // --- JSON Serialization Helpers ---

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
        } catch (_: Exception) {
            // Ignore malformed JSON fallback to empty
        }
        return map
    }
}
