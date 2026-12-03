package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM player_profile WHERE id = :id LIMIT 1")
    fun getPlayer(id: String = "local_agent"): Flow<PlayerEntity?>

    @Query("SELECT * FROM player_profile WHERE id = :id LIMIT 1")
    suspend fun getPlayerSync(id: String = "local_agent"): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(player: PlayerEntity)
}

@Dao
interface MissionDao {
    @Query("SELECT * FROM mission_progress")
    fun getAllProgress(): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :id LIMIT 1")
    fun getProgress(id: String): Flow<MissionProgressEntity?>

    @Query("SELECT * FROM mission_progress WHERE missionId = :id LIMIT 1")
    suspend fun getProgressSync(id: String): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(progress: MissionProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<MissionProgressEntity>)
}

@Dao
interface EvidenceDao {
    @Query("SELECT * FROM evidence_record WHERE missionId = :missionId")
    fun getEvidenceForMission(missionId: String): Flow<List<EvidenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entity: EvidenceEntity)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_record")
    fun getAllInventory(): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(item: InventoryItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InventoryItemEntity>)
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skill_record")
    fun getAllSkills(): Flow<List<SkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(skill: SkillEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(skills: List<SkillEntity>)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievement_record")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(achievements: List<AchievementEntity>)
}

@Dao
interface DailyChallengeDao {
    @Query("SELECT * FROM daily_challenge_record WHERE epochDay = :epochDay LIMIT 1")
    fun getDaily(epochDay: Long): Flow<DailyChallengeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(daily: DailyChallengeEntity)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = :id LIMIT 1")
    fun getSettings(id: String = "app_settings"): Flow<SettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(settings: SettingsEntity)
}

@Dao
interface StatisticsDao {
    @Query("SELECT * FROM player_statistics WHERE id = :id LIMIT 1")
    fun getStatistics(id: String = "player_stats"): Flow<PlayerStatisticsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(stats: PlayerStatisticsEntity)
}
