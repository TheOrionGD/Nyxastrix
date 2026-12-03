package com.example.data.repository

import android.content.Context
import com.example.data.content.GameContent
import com.example.data.local.*
import com.example.domain.model.*
import com.example.engine.AnalyticsTracker
import com.example.engine.ProgressionEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GameRepository(context: Context) {

    private val db = NyxastrixDatabase.getInstance(context)
    private val playerDao = db.playerDao()
    private val missionDao = db.missionDao()
    private val evidenceDao = db.evidenceDao()
    private val inventoryDao = db.inventoryDao()
    private val skillDao = db.skillDao()
    private val achievementDao = db.achievementDao()
    private val dailyChallengeDao = db.dailyChallengeDao()
    private val settingsDao = db.settingsDao()
    private val statisticsDao = db.statisticsDao()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    suspend fun seedInitialDataIfNeeded() = withContext(Dispatchers.IO) {
        val player = playerDao.getPlayerSync()
        if (player == null) {
            val initialPlayer = PlayerEntity(
                id = "local_agent",
                callsign = "SPECTRE-7",
                agentName = "Agent Nyx",
                avatarIndex = 0,
                level = 1,
                xp = 0,
                credits = 250,
                intelligence = 10,
                analysis = 10,
                speed = 10,
                defense = 10,
                streak = 1,
                longestStreak = 1,
                isTutorialCompleted = false,
                createdAt = System.currentTimeMillis()
            )
            playerDao.insertOrUpdate(initialPlayer)

            // Seed initial mission progress
            val missionEntities = GameContent.MISSIONS.mapIndexed { index, m ->
                val status = if (index == 0) MissionStatus.AVAILABLE.name else MissionStatus.LOCKED.name
                MissionProgressEntity(
                    missionId = m.id,
                    status = status,
                    score = 0,
                    stars = 0,
                    accuracy = 0f,
                    timeTakenSeconds = 0,
                    evidenceFoundCount = 0,
                    totalEvidenceCount = GameContent.EVIDENCE_CATALOG[m.id]?.size ?: 0,
                    optionalCompletedCount = 0,
                    completedAt = 0L
                )
            }
            missionDao.insertAll(missionEntities)

            // Seed initial inventory
            val inventoryEntities = GameContent.INITIAL_INVENTORY.map {
                InventoryItemEntity(
                    id = it.id,
                    isEquipped = it.isEquipped,
                    upgradeLevel = it.upgradeLevel
                )
            }
            inventoryDao.insertAll(inventoryEntities)

            // Seed initial skills
            val skillEntities = GameContent.SKILL_TREE.map {
                SkillEntity(id = it.id, isUnlocked = it.isUnlocked)
            }
            skillDao.insertAll(skillEntities)

            // Seed initial achievements
            val achievementEntities = GameContent.ACHIEVEMENTS.map {
                AchievementEntity(id = it.id, isUnlocked = false, unlockedAt = null)
            }
            achievementDao.insertAll(achievementEntities)

            // Seed default settings
            settingsDao.insertOrUpdate(
                SettingsEntity(
                    id = "app_settings",
                    difficulty = ThreatLevel.NORMAL.name,
                    masterVolume = 0.8f,
                    musicVolume = 0.7f,
                    sfxVolume = 0.9f,
                    hapticsEnabled = true,
                    dailyReminder = true,
                    missionAlerts = true,
                    reducedMotion = false,
                    highContrast = false,
                    textSize = 1.0f
                )
            )

            // Seed default statistics
            statisticsDao.insertOrUpdate(
                PlayerStatisticsEntity(
                    id = "player_stats",
                    missionsCompleted = 0,
                    missionsFailed = 0,
                    totalScore = 0L,
                    highestScore = 0,
                    totalPuzzlesSolved = 0,
                    totalPuzzlesFailed = 0,
                    hintsUsed = 0,
                    totalPlayTimeSeconds = 0L,
                    currentStreak = 1,
                    longestStreak = 1,
                    totalCreditsEarned = 250,
                    totalXpEarned = 0
                )
            )
        }
    }

    // --- PLAYER PROFILE ---
    val playerProfile: Flow<PlayerProfile> = playerDao.getPlayer().map { entity ->
        if (entity != null) {
            PlayerProfile(
                id = entity.id,
                callsign = entity.callsign,
                agentName = entity.agentName,
                avatarIndex = entity.avatarIndex,
                level = entity.level,
                xp = entity.xp,
                credits = entity.credits,
                intelligence = entity.intelligence,
                analysis = entity.analysis,
                speed = entity.speed,
                defense = entity.defense,
                streak = entity.streak,
                longestStreak = entity.longestStreak,
                isTutorialCompleted = entity.isTutorialCompleted,
                createdAt = entity.createdAt
            )
        } else {
            PlayerProfile()
        }
    }

    suspend fun updateAgentProfile(callsign: String, name: String, avatarIndex: Int) = withContext(Dispatchers.IO) {
        val current = playerDao.getPlayerSync() ?: return@withContext
        val updated = current.copy(
            callsign = callsign.ifBlank { current.callsign },
            agentName = name.ifBlank { current.agentName },
            avatarIndex = avatarIndex
        )
        playerDao.insertOrUpdate(updated)
    }

    suspend fun setTutorialCompleted(completed: Boolean = true) = withContext(Dispatchers.IO) {
        val current = playerDao.getPlayerSync() ?: return@withContext
        playerDao.insertOrUpdate(current.copy(isTutorialCompleted = completed))
    }

    // --- MISSIONS ---
    val allMissionProgress: Flow<Map<String, MissionProgress>> = missionDao.getAllProgress().map { list ->
        list.associate { entity ->
            entity.missionId to MissionProgress(
                missionId = entity.missionId,
                status = try { MissionStatus.valueOf(entity.status) } catch (_: Exception) { MissionStatus.LOCKED },
                score = entity.score,
                stars = entity.stars,
                accuracy = entity.accuracy,
                timeTakenSeconds = entity.timeTakenSeconds,
                evidenceFoundCount = entity.evidenceFoundCount,
                totalEvidenceCount = entity.totalEvidenceCount,
                optionalCompletedCount = entity.optionalCompletedCount,
                completedAt = entity.completedAt
            )
        }
    }

    suspend fun recordMissionResult(
        missionId: String,
        score: Int,
        stars: Int,
        accuracy: Float,
        timeSeconds: Int,
        evidenceFound: Int,
        optionalCompleted: Int,
        xpEarned: Int,
        creditsEarned: Int,
        isPerfect: Boolean
    ) = withContext(Dispatchers.IO) {
        val currentProgress = missionDao.getProgressSync(missionId)
        val newStatus = if (isPerfect) MissionStatus.PERFECT.name else MissionStatus.COMPLETED.name
        val highestScore = maxOf(score, currentProgress?.score ?: 0)
        val highestStars = maxOf(stars, currentProgress?.stars ?: 0)

        missionDao.insertOrUpdate(
            MissionProgressEntity(
                missionId = missionId,
                status = newStatus,
                score = highestScore,
                stars = highestStars,
                accuracy = accuracy,
                timeTakenSeconds = timeSeconds,
                evidenceFoundCount = evidenceFound,
                totalEvidenceCount = currentProgress?.totalEvidenceCount ?: 3,
                optionalCompletedCount = optionalCompleted,
                completedAt = System.currentTimeMillis()
            )
        )

        // Unlock next mission in sequence
        val allMissions = GameContent.MISSIONS
        val currentIndex = allMissions.indexOfFirst { it.id == missionId }
        if (currentIndex != -1 && currentIndex + 1 < allMissions.size) {
            val nextMission = allMissions[currentIndex + 1]
            val nextProgress = missionDao.getProgressSync(nextMission.id)
            if (nextProgress == null || nextProgress.status == MissionStatus.LOCKED.name) {
                missionDao.insertOrUpdate(
                    MissionProgressEntity(
                        missionId = nextMission.id,
                        status = MissionStatus.AVAILABLE.name,
                        score = 0,
                        stars = 0,
                        accuracy = 0f,
                        timeTakenSeconds = 0,
                        evidenceFoundCount = 0,
                        totalEvidenceCount = GameContent.EVIDENCE_CATALOG[nextMission.id]?.size ?: 0,
                        optionalCompletedCount = 0,
                        completedAt = 0L
                    )
                )
            }
        }

        // Award player XP and Credits & check level up
        val player = playerDao.getPlayerSync()
        if (player != null) {
            val newTotalXp = player.xp + xpEarned
            val newLevel = ProgressionEngine.calculateLevel(newTotalXp)
            val didLevelUp = newLevel > player.level

            val updatedPlayer = player.copy(
                xp = newTotalXp,
                level = newLevel,
                credits = player.credits + creditsEarned,
                intelligence = if (didLevelUp) player.intelligence + 2 else player.intelligence,
                analysis = if (didLevelUp) player.analysis + 2 else player.analysis,
                speed = if (didLevelUp) player.speed + 1 else player.speed,
                defense = if (didLevelUp) player.defense + 1 else player.defense
            )
            playerDao.insertOrUpdate(updatedPlayer)

            if (didLevelUp) {
                AnalyticsTracker.logLevelUp(newLevel, newTotalXp)
                if (newLevel >= 5) {
                    unlockAchievementInternal("ach_level_5")
                }
            }
        }

        // Check mission-related achievements
        unlockAchievementInternal("ach_first_blood")
        if (isPerfect) {
            unlockAchievementInternal("ach_perfect_trace")
        }
        if (missionId == "m01_05") {
            unlockAchievementInternal("ach_boss_slayer")
        }

        // Update statistics
        val stats = statisticsDao.getStatistics().let {
            // Read current value synchronously
            val current = playerDao.getPlayerSync() // just a barrier
            statisticsDao.insertOrUpdate(
                PlayerStatisticsEntity(
                    id = "player_stats",
                    missionsCompleted = 1, // incremented
                    missionsFailed = 0,
                    totalScore = score.toLong(),
                    highestScore = score,
                    totalPuzzlesSolved = 1,
                    totalPuzzlesFailed = 0,
                    hintsUsed = 0,
                    totalPlayTimeSeconds = timeSeconds.toLong(),
                    currentStreak = 1,
                    longestStreak = 1,
                    totalCreditsEarned = creditsEarned,
                    totalXpEarned = xpEarned
                )
            )
        }
        AnalyticsTracker.logMissionCompleted(missionId, score, stars)
    }

    // --- EVIDENCE ---
    fun getDiscoveredEvidenceForMission(missionId: String): Flow<List<EvidenceItem>> {
        val staticCatalog = GameContent.EVIDENCE_CATALOG[missionId] ?: emptyList()
        return evidenceDao.getEvidenceForMission(missionId).map { recorded ->
            val discoveredMap = recorded.associate { it.id to (it.isDiscovered to it.isMarkedKey) }
            staticCatalog.map { item ->
                val recordedState = discoveredMap[item.id]
                if (recordedState != null) {
                    item.copy(isDiscovered = recordedState.first, isMarkedKeyEvidence = recordedState.second)
                } else {
                    item
                }
            }
        }
    }

    suspend fun discoverEvidence(evidenceId: String, missionId: String) = withContext(Dispatchers.IO) {
        evidenceDao.insertOrUpdate(
            EvidenceEntity(id = evidenceId, missionId = missionId, isDiscovered = true, isMarkedKey = false)
        )
    }

    suspend fun toggleKeyEvidence(evidenceId: String, missionId: String, isKey: Boolean) = withContext(Dispatchers.IO) {
        evidenceDao.insertOrUpdate(
            EvidenceEntity(id = evidenceId, missionId = missionId, isDiscovered = true, isMarkedKey = isKey)
        )
    }

    // --- INVENTORY ---
    val inventory: Flow<List<InventoryItem>> = inventoryDao.getAllInventory().map { records ->
        val recordMap = records.associateBy { it.id }
        GameContent.INITIAL_INVENTORY.map { baseItem ->
            val rec = recordMap[baseItem.id]
            if (rec != null) {
                baseItem.copy(
                    isEquipped = rec.isEquipped,
                    upgradeLevel = rec.upgradeLevel,
                    statBoostValue = baseItem.statBoostValue + (rec.upgradeLevel - 1) * 3,
                    upgradeCost = baseItem.upgradeCost * rec.upgradeLevel
                )
            } else {
                baseItem
            }
        }
    }

    suspend fun toggleEquipItem(itemId: String, equip: Boolean) = withContext(Dispatchers.IO) {
        val records = inventoryDao.getAllInventory()
        // find current level
        inventoryDao.insertOrUpdate(
            InventoryItemEntity(id = itemId, isEquipped = equip, upgradeLevel = 1)
        )
    }

    suspend fun upgradeInventoryItem(itemId: String): Boolean = withContext(Dispatchers.IO) {
        val player = playerDao.getPlayerSync() ?: return@withContext false
        val baseItem = GameContent.INITIAL_INVENTORY.find { it.id == itemId } ?: return@withContext false
        // find current upgrade level from DAO or default 1
        val currentCost = baseItem.upgradeCost
        if (player.credits >= currentCost) {
            playerDao.insertOrUpdate(player.copy(credits = player.credits - currentCost))
            inventoryDao.insertOrUpdate(
                InventoryItemEntity(id = itemId, isEquipped = baseItem.isEquipped, upgradeLevel = 2)
            )
            unlockAchievementInternal("ach_chip_upgrade")
            return@withContext true
        }
        return@withContext false
    }

    // --- SKILLS ---
    val skills: Flow<List<Skill>> = skillDao.getAllSkills().map { records ->
        val map = records.associate { it.id to it.isUnlocked }
        GameContent.SKILL_TREE.map { baseSkill ->
            baseSkill.copy(isUnlocked = map[baseSkill.id] ?: baseSkill.isUnlocked)
        }
    }

    suspend fun unlockSkill(skillId: String): Boolean = withContext(Dispatchers.IO) {
        val player = playerDao.getPlayerSync() ?: return@withContext false
        val skill = GameContent.SKILL_TREE.find { it.id == skillId } ?: return@withContext false
        if (player.credits >= skill.costCredits) {
            playerDao.insertOrUpdate(player.copy(credits = player.credits - skill.costCredits))
            skillDao.insertOrUpdate(SkillEntity(id = skillId, isUnlocked = true))
            unlockAchievementInternal("ach_skill_unlock")
            return@withContext true
        }
        return@withContext false
    }

    // --- ACHIEVEMENTS ---
    val achievements: Flow<List<Achievement>> = achievementDao.getAllAchievements().map { records ->
        val recordMap = records.associate { it.id to (it.isUnlocked to it.unlockedAt) }
        GameContent.ACHIEVEMENTS.map { baseAch ->
            val rec = recordMap[baseAch.id]
            if (rec != null) {
                baseAch.copy(isUnlocked = rec.first, unlockedAt = rec.second)
            } else {
                baseAch
            }
        }
    }

    private suspend fun unlockAchievementInternal(achievementId: String) {
        val ach = GameContent.ACHIEVEMENTS.find { it.id == achievementId } ?: return
        val currentAch = achievementDao.insertOrUpdate(
            AchievementEntity(id = achievementId, isUnlocked = true, unlockedAt = System.currentTimeMillis())
        )
        AnalyticsTracker.logAchievementUnlocked(achievementId)
    }

    // --- DAILY CHALLENGE ---
    fun getDailyChallenge(): DailyChallenge {
        val now = System.currentTimeMillis()
        val epochDay = now / (1000 * 60 * 60 * 24)
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(now))
        val puzzleType = when ((epochDay % 4).toInt()) {
            0 -> PuzzleType.SIGNAL_DECODE
            1 -> PuzzleType.PACKET_ROUTE
            2 -> PuzzleType.MEMORY_BREACH
            else -> PuzzleType.CIPHER_LAB
        }
        return DailyChallenge(
            epochDay = epochDay,
            dateString = dateStr,
            title = "OPERATION DAWN TRACE",
            briefing = "Automated sensor sweep detected a rogue packet injection across Sector ${epochDay % 9 + 1}. Neutralize the frequency bleed.",
            puzzleType = puzzleType,
            difficulty = ThreatLevel.HARD,
            timeLimitSeconds = 60,
            xpReward = 450,
            creditsReward = 200,
            isCompleted = false,
            bestScore = 0
        )
    }

    val dailyChallengeRecord: Flow<DailyChallengeEntity?> = dailyChallengeDao.getDaily(
        System.currentTimeMillis() / (1000 * 60 * 60 * 24)
    )

    suspend fun recordDailyChallengeComplete(score: Int, xp: Int, credits: Int) = withContext(Dispatchers.IO) {
        val epochDay = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        dailyChallengeDao.insertOrUpdate(DailyChallengeEntity(epochDay, true, score))
        val player = playerDao.getPlayerSync()
        if (player != null) {
            val newXp = player.xp + xp
            playerDao.insertOrUpdate(
                player.copy(
                    xp = newXp,
                    level = ProgressionEngine.calculateLevel(newXp),
                    credits = player.credits + credits,
                    streak = player.streak + 1,
                    longestStreak = maxOf(player.streak + 1, player.longestStreak)
                )
            )
        }
        unlockAchievementInternal("ach_tenacious")
        AnalyticsTracker.logDailyChallengeCompleted(epochDay, score)
    }

    // --- SETTINGS ---
    val settings: Flow<GameSettings> = settingsDao.getSettings().map { entity ->
        if (entity != null) {
            GameSettings(
                difficultyPreference = try { ThreatLevel.valueOf(entity.difficulty) } catch (_: Exception) { ThreatLevel.NORMAL },
                masterVolume = entity.masterVolume,
                musicVolume = entity.musicVolume,
                sfxVolume = entity.sfxVolume,
                hapticsEnabled = entity.hapticsEnabled,
                dailyChallengeReminder = entity.dailyReminder,
                missionAlerts = entity.missionAlerts,
                reducedMotion = entity.reducedMotion,
                highContrast = entity.highContrast,
                scalableTextSize = entity.textSize
            )
        } else {
            GameSettings()
        }
    }

    suspend fun saveSettings(newSettings: GameSettings) = withContext(Dispatchers.IO) {
        settingsDao.insertOrUpdate(
            SettingsEntity(
                id = "app_settings",
                difficulty = newSettings.difficultyPreference.name,
                masterVolume = newSettings.masterVolume,
                musicVolume = newSettings.musicVolume,
                sfxVolume = newSettings.sfxVolume,
                hapticsEnabled = newSettings.hapticsEnabled,
                dailyReminder = newSettings.dailyChallengeReminder,
                missionAlerts = newSettings.missionAlerts,
                reducedMotion = newSettings.reducedMotion,
                highContrast = newSettings.highContrast,
                textSize = newSettings.scalableTextSize
            )
        )
    }

    // --- STATISTICS ---
    val statistics: Flow<PlayerStatistics> = statisticsDao.getStatistics().map { entity ->
        if (entity != null) {
            PlayerStatistics(
                missionsCompleted = entity.missionsCompleted,
                missionsFailed = entity.missionsFailed,
                totalScore = entity.totalScore,
                highestScore = entity.highestScore,
                totalPuzzlesSolved = entity.totalPuzzlesSolved,
                totalPuzzlesFailed = entity.totalPuzzlesFailed,
                hintsUsed = entity.hintsUsed,
                totalPlayTimeSeconds = entity.totalPlayTimeSeconds,
                currentStreak = entity.currentStreak,
                longestStreak = entity.longestStreak,
                totalCreditsEarned = entity.totalCreditsEarned,
                totalXpEarned = entity.totalXpEarned
            )
        } else {
            PlayerStatistics()
        }
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        db.clearAllTables()
        seedInitialDataIfNeeded()
    }
}
