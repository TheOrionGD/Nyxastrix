package com.example.engine

import android.util.Log

object AnalyticsTracker {
    private const val TAG = "NYXASTRIX_ANALYTICS"

    fun logEvent(eventName: String, params: Map<String, Any> = emptyMap()) {
        val paramStr = params.entries.joinToString(", ") { "${it.key}=${it.value}" }
        Log.d(TAG, "[$eventName] $paramStr")
    }

    fun logMissionStarted(missionId: String, threatLevel: String) {
        logEvent("mission_started", mapOf("mission_id" to missionId, "threat" to threatLevel))
    }

    fun logMissionCompleted(missionId: String, score: Int, stars: Int) {
        logEvent("mission_completed", mapOf("mission_id" to missionId, "score" to score, "stars" to stars))
    }

    fun logPuzzleSolved(puzzleType: String, timeTaken: Int, mistakes: Int) {
        logEvent("puzzle_solved", mapOf("type" to puzzleType, "time" to timeTaken, "mistakes" to mistakes))
    }

    fun logLevelUp(newLevel: Int, totalXp: Int) {
        logEvent("level_up", mapOf("level" to newLevel, "total_xp" to totalXp))
    }

    fun logAchievementUnlocked(achievementId: String) {
        logEvent("achievement_unlocked", mapOf("achievement_id" to achievementId))
    }

    fun logDailyChallengeCompleted(day: Long, score: Int) {
        logEvent("daily_challenge_completed", mapOf("epoch_day" to day, "score" to score))
    }
}
