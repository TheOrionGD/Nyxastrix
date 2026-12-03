package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerEntity(
    @PrimaryKey val id: String = "local_agent",
    val callsign: String,
    val agentName: String,
    val avatarIndex: Int,
    val level: Int,
    val xp: Int,
    val credits: Int,
    val intelligence: Int,
    val analysis: Int,
    val speed: Int,
    val defense: Int,
    val streak: Int,
    val longestStreak: Int,
    val isTutorialCompleted: Boolean,
    val createdAt: Long
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val status: String,
    val score: Int,
    val stars: Int,
    val accuracy: Float,
    val timeTakenSeconds: Int,
    val evidenceFoundCount: Int,
    val totalEvidenceCount: Int,
    val optionalCompletedCount: Int,
    val completedAt: Long
)

@Entity(tableName = "evidence_record")
data class EvidenceEntity(
    @PrimaryKey val id: String,
    val missionId: String,
    val isDiscovered: Boolean,
    val isMarkedKey: Boolean
)

@Entity(tableName = "inventory_record")
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val isEquipped: Boolean,
    val upgradeLevel: Int
)

@Entity(tableName = "skill_record")
data class SkillEntity(
    @PrimaryKey val id: String,
    val isUnlocked: Boolean
)

@Entity(tableName = "achievement_record")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val isUnlocked: Boolean,
    val unlockedAt: Long?
)

@Entity(tableName = "daily_challenge_record")
data class DailyChallengeEntity(
    @PrimaryKey val epochDay: Long,
    val isCompleted: Boolean,
    val bestScore: Int
)

@Entity(tableName = "app_settings")
data class SettingsEntity(
    @PrimaryKey val id: String = "app_settings",
    val difficulty: String,
    val masterVolume: Float,
    val musicVolume: Float,
    val sfxVolume: Float,
    val hapticsEnabled: Boolean,
    val dailyReminder: Boolean,
    val missionAlerts: Boolean,
    val reducedMotion: Boolean,
    val highContrast: Boolean,
    val textSize: Float
)

@Entity(tableName = "player_statistics")
data class PlayerStatisticsEntity(
    @PrimaryKey val id: String = "player_stats",
    val missionsCompleted: Int,
    val missionsFailed: Int,
    val totalScore: Long,
    val highestScore: Int,
    val totalPuzzlesSolved: Int,
    val totalPuzzlesFailed: Int,
    val hintsUsed: Int,
    val totalPlayTimeSeconds: Long,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCreditsEarned: Int,
    val totalXpEarned: Int
)
