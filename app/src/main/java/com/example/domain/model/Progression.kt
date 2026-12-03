package com.example.domain.model

enum class Rarity(val label: String) {
    COMMON("COMMON"),
    UNCOMMON("UNCOMMON"),
    RARE("RARE"),
    EPIC("EPIC"),
    LEGENDARY("LEGENDARY")
}

enum class ItemCategory(val label: String) {
    EQUIPMENT("EQUIPMENT"),
    CHIPS("NEURAL CHIPS"),
    TOOLS("INVASION TOOLS"),
    ACCESS_KEYS("CIPHER KEYS"),
    SPECIAL("PROTOTYPES")
}

enum class StatType(val label: String) {
    INTELLIGENCE("INTELLIGENCE"),
    ANALYSIS("ANALYSIS"),
    SPEED("SPEED"),
    DEFENSE("DEFENSE")
}

data class InventoryItem(
    val id: String,
    val name: String,
    val rarity: Rarity,
    val category: ItemCategory,
    val description: String,
    val effectDescription: String,
    val statBoostType: StatType,
    val statBoostValue: Int,
    val isEquipped: Boolean = false,
    val upgradeLevel: Int = 1,
    val upgradeCost: Int = 150
)

enum class SkillCategory(val label: String) {
    ANALYSIS("ANALYSIS"),
    TACTICS("TACTICS"),
    SPEED("SPEED"),
    DEFENSE("DEFENSE")
}

data class Skill(
    val id: String,
    val category: SkillCategory,
    val name: String,
    val description: String,
    val tier: Int,
    val costCredits: Int,
    val isUnlocked: Boolean,
    val prerequisiteId: String? = null,
    val effectDescription: String,
    val effectMultiplier: Float = 0.10f
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val rewardCredits: Int,
    val rewardXp: Int,
    val isUnlocked: Boolean,
    val unlockedAt: Long? = null,
    val iconCategory: String
)

data class DailyChallenge(
    val epochDay: Long,
    val dateString: String,
    val title: String,
    val briefing: String,
    val puzzleType: PuzzleType,
    val difficulty: ThreatLevel,
    val timeLimitSeconds: Int,
    val xpReward: Int,
    val creditsReward: Int,
    val isCompleted: Boolean,
    val bestScore: Int = 0
)

data class PlayerStatistics(
    val missionsCompleted: Int = 0,
    val missionsFailed: Int = 0,
    val totalScore: Long = 0L,
    val highestScore: Int = 0,
    val averageAccuracy: Float = 0f,
    val totalPuzzlesSolved: Int = 0,
    val totalPuzzlesFailed: Int = 0,
    val hintsUsed: Int = 0,
    val totalPlayTimeSeconds: Long = 0L,
    val currentStreak: Int = 1,
    val longestStreak: Int = 1,
    val totalCreditsEarned: Int = 250,
    val totalXpEarned: Int = 0
)

data class GameSettings(
    val difficultyPreference: ThreatLevel = ThreatLevel.NORMAL,
    val masterVolume: Float = 0.8f,
    val musicVolume: Float = 0.7f,
    val sfxVolume: Float = 0.9f,
    val hapticsEnabled: Boolean = true,
    val dailyChallengeReminder: Boolean = true,
    val missionAlerts: Boolean = true,
    val reducedMotion: Boolean = false,
    val highContrast: Boolean = false,
    val crtEffectEnabled: Boolean = true,
    val scalableTextSize: Float = 1.0f
)
