package com.example.data.repository

import android.content.Context
import com.example.ui.components.HackingProtocol
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Single encryption puzzle solve score breakdown.
 */
data class HackingScoreRecord(
    val protocolId: String,
    val totalScore: Int,
    val baseScore: Int,
    val moves: Int,
    val optimalMoves: Int,
    val accuracyPercent: Int,
    val accuracyBonus: Int,
    val timeSeconds: Int,
    val timeLimitSeconds: Int,
    val speedBonus: Int,
    val perfectBonus: Int,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Cumulative persistent statistics for the HackingTerminal.
 */
data class HackingTerminalStats(
    val highScore: Int = 0,
    val totalSolved: Int = 0,
    val bestAccuracyPercent: Int = 0,
    val fastestSolveSeconds: Int = 0,
    val totalScoreAccumulated: Int = 0,
    val recentRecords: List<HackingScoreRecord> = emptyList()
)

/**
 * ============================================================================
 * PERSISTENT SCORE TRACKER FOR HACKING TERMINAL
 *
 * Tracks, calculates, and persists player scores across all encryption breaches.
 * Scoring algorithms strictly weight:
 * - SPEED: Time remaining versus total protocol limit
 * - ACCURACY: Optimal minimum moves versus moves expended
 * - STREAK / PERFECTION: Bonus for flawless low-move solves under par
 *
 * Persisted in Android SharedPreferences for zero-loss lifecycle survival.
 * ============================================================================
 */
class HackingTerminalScoreTracker private constructor(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    private val _statsFlow = MutableStateFlow(loadStats())
    val statsFlow: StateFlow<HackingTerminalStats> = _statsFlow.asStateFlow()

    /**
     * Calculates points based on speed and accuracy, persists the result,
     * and updates the stats stream.
     */
    fun recordSolve(
        protocol: HackingProtocol,
        moves: Int,
        timeSeconds: Int
    ): HackingScoreRecord {
        val gridSize = protocol.gridSize
        val streamCount = protocol.streams.size

        // Base points scale with matrix dimensions
        val baseScore = gridSize * 1000

        // Estimated optimal moves based on matrix complexity
        val optimalMoves = when {
            gridSize <= 3 -> 5
            streamCount <= 2 -> 9
            else -> 13
        }

        // Accuracy Calculation: moves efficiency against optimal baseline
        val accuracyRatio = (optimalMoves.toFloat() / moves.coerceAtLeast(optimalMoves))
            .coerceIn(0.15f, 1.0f)
        val accuracyPercent = (accuracyRatio * 100).toInt()
        val accuracyBonus = (baseScore * accuracyRatio * 0.75f).toInt()

        // Speed Calculation: time remaining ratio versus limit
        val timeLimit = protocol.timeLimitSeconds.coerceAtLeast(30)
        val remainingSeconds = (timeLimit - timeSeconds).coerceAtLeast(0)
        val speedRatio = (remainingSeconds.toFloat() / timeLimit.toFloat()).coerceIn(0f, 1f)
        val speedBonus = (speedRatio * 1500).toInt()

        // Perfection Bonus: within optimal moves and fast (< 50% limit)
        val perfectBonus = if (moves <= optimalMoves && timeSeconds <= (timeLimit / 2)) {
            1000
        } else {
            0
        }

        val totalScore = baseScore + accuracyBonus + speedBonus + perfectBonus

        val record = HackingScoreRecord(
            protocolId = protocol.protocolId,
            totalScore = totalScore,
            baseScore = baseScore,
            moves = moves,
            optimalMoves = optimalMoves,
            accuracyPercent = accuracyPercent,
            accuracyBonus = accuracyBonus,
            timeSeconds = timeSeconds,
            timeLimitSeconds = timeLimit,
            speedBonus = speedBonus,
            perfectBonus = perfectBonus,
            timestamp = System.currentTimeMillis()
        )

        saveRecord(record)
        return record
    }

    private fun loadStats(): HackingTerminalStats {
        val highScore = prefs.getInt(KEY_HIGH_SCORE, 0)
        val totalSolved = prefs.getInt(KEY_TOTAL_SOLVED, 0)
        val bestAccuracy = prefs.getInt(KEY_BEST_ACCURACY, 0)
        val fastestSolve = prefs.getInt(KEY_FASTEST_SOLVE, 0)
        val totalScore = prefs.getInt(KEY_TOTAL_SCORE, 0)
        val recordsJson = prefs.getString(KEY_RECENT_RECORDS, "[]") ?: "[]"

        val records = mutableListOf<HackingScoreRecord>()
        try {
            val jsonArray = JSONArray(recordsJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                records.add(
                    HackingScoreRecord(
                        protocolId = obj.optString("protocolId", "proto_01"),
                        totalScore = obj.optInt("totalScore", 0),
                        baseScore = obj.optInt("baseScore", 0),
                        moves = obj.optInt("moves", 0),
                        optimalMoves = obj.optInt("optimalMoves", 5),
                        accuracyPercent = obj.optInt("accuracyPercent", 50),
                        accuracyBonus = obj.optInt("accuracyBonus", 0),
                        timeSeconds = obj.optInt("timeSeconds", 0),
                        timeLimitSeconds = obj.optInt("timeLimitSeconds", 45),
                        speedBonus = obj.optInt("speedBonus", 0),
                        perfectBonus = obj.optInt("perfectBonus", 0),
                        timestamp = obj.optLong("timestamp", 0L)
                    )
                )
            }
        } catch (_: Exception) {}

        return HackingTerminalStats(
            highScore = highScore,
            totalSolved = totalSolved,
            bestAccuracyPercent = bestAccuracy,
            fastestSolveSeconds = fastestSolve,
            totalScoreAccumulated = totalScore,
            recentRecords = records
        )
    }

    private fun saveRecord(record: HackingScoreRecord) {
        val currentStats = _statsFlow.value
        val newHighScore = maxOf(currentStats.highScore, record.totalScore)
        val newTotalSolved = currentStats.totalSolved + 1
        val newBestAccuracy = maxOf(currentStats.bestAccuracyPercent, record.accuracyPercent)
        val newFastest = if (currentStats.fastestSolveSeconds == 0) {
            record.timeSeconds
        } else {
            minOf(currentStats.fastestSolveSeconds, record.timeSeconds)
        }
        val newTotalScore = currentStats.totalScoreAccumulated + record.totalScore
        val updatedRecords = (listOf(record) + currentStats.recentRecords).take(10)

        // Serialize recent records
        val jsonArray = JSONArray()
        updatedRecords.forEach { r ->
            val obj = JSONObject().apply {
                put("protocolId", r.protocolId)
                put("totalScore", r.totalScore)
                put("baseScore", r.baseScore)
                put("moves", r.moves)
                put("optimalMoves", r.optimalMoves)
                put("accuracyPercent", r.accuracyPercent)
                put("accuracyBonus", r.accuracyBonus)
                put("timeSeconds", r.timeSeconds)
                put("timeLimitSeconds", r.timeLimitSeconds)
                put("speedBonus", r.speedBonus)
                put("perfectBonus", r.perfectBonus)
                put("timestamp", r.timestamp)
            }
            jsonArray.put(obj)
        }

        prefs.edit()
            .putInt(KEY_HIGH_SCORE, newHighScore)
            .putInt(KEY_TOTAL_SOLVED, newTotalSolved)
            .putInt(KEY_BEST_ACCURACY, newBestAccuracy)
            .putInt(KEY_FASTEST_SOLVE, newFastest)
            .putInt(KEY_TOTAL_SCORE, newTotalScore)
            .putString(KEY_RECENT_RECORDS, jsonArray.toString())
            .apply()

        _statsFlow.value = HackingTerminalStats(
            highScore = newHighScore,
            totalSolved = newTotalSolved,
            bestAccuracyPercent = newBestAccuracy,
            fastestSolveSeconds = newFastest,
            totalScoreAccumulated = newTotalScore,
            recentRecords = updatedRecords
        )
    }

    fun resetStats() {
        prefs.edit().clear().apply()
        _statsFlow.value = HackingTerminalStats()
    }

    companion object {
        private const val PREFS_NAME = "nyxastrix_hacking_scores"
        private const val KEY_HIGH_SCORE = "key_high_score"
        private const val KEY_TOTAL_SOLVED = "key_total_solved"
        private const val KEY_BEST_ACCURACY = "key_best_accuracy"
        private const val KEY_FASTEST_SOLVE = "key_fastest_solve"
        private const val KEY_TOTAL_SCORE = "key_total_score"
        private const val KEY_RECENT_RECORDS = "key_recent_records"

        @Volatile
        private var instance: HackingTerminalScoreTracker? = null

        fun getInstance(context: Context): HackingTerminalScoreTracker {
            return instance ?: synchronized(this) {
                instance ?: HackingTerminalScoreTracker(context).also { instance = it }
            }
        }
    }
}
