package com.example.domain.model

enum class ThreatLevel(val label: String, val scoreMultiplier: Float) {
    EASY("LOW", 1.0f),
    NORMAL("MEDIUM", 1.25f),
    HARD("HIGH", 1.6f),
    EXTREME("CRITICAL", 2.2f)
}

enum class MissionStatus {
    LOCKED,
    AVAILABLE,
    IN_PROGRESS,
    COMPLETED,
    PERFECT
}

enum class PuzzleType(val displayName: String, val shortDesc: String) {
    SIGNAL_DECODE("Signal Decode", "Align synthetic signal harmonics and frequencies"),
    PACKET_ROUTE("Packet Route", "Navigate neural data packet avoiding compromised nodes"),
    MEMORY_BREACH("Memory Breach", "Recall dynamic encryption key sequence under pressure"),
    CIPHER_LAB("Cipher Lab", "Decrypt tactical adversary transmission"),
    TERMINAL_CHALLENGE("Terminal Challenge", "Execute protocol commands inside simulated mainframe"),
    HACKING_TERMINAL("Hacking Terminal", "Align grid-based data streams to solve encryption puzzles")
}

data class CampaignChapter(
    val id: String,
    val number: Int,
    val title: String,
    val codename: String,
    val description: String,
    val isLocked: Boolean
)

data class Mission(
    val id: String,
    val chapterId: String,
    val chapterNumber: Int,
    val missionNumber: Int,
    val title: String,
    val subtitle: String,
    val narrativeBriefing: String,
    val contextIntel: String,
    val threatLevel: ThreatLevel,
    val timeLimitSeconds: Int,
    val baseScore: Int,
    val xpReward: Int,
    val creditReward: Int,
    val primaryObjective: String,
    val optionalObjectives: List<String>,
    val isBoss: Boolean = false,
    val puzzleType: PuzzleType
)

data class MissionProgress(
    val missionId: String,
    val status: MissionStatus,
    val score: Int = 0,
    val stars: Int = 0,
    val accuracy: Float = 0f,
    val timeTakenSeconds: Int = 0,
    val evidenceFoundCount: Int = 0,
    val totalEvidenceCount: Int = 0,
    val optionalCompletedCount: Int = 0,
    val completedAt: Long = 0L
)
