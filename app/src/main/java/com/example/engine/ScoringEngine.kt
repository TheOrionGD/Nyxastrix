package com.example.engine

import kotlin.math.max

object ScoringEngine {

    data class ScoreBreakdown(
        val baseScore: Int,
        val accuracyBonus: Int,
        val timeBonus: Int,
        val evidenceBonus: Int,
        val optionalBonus: Int,
        val mistakePenalty: Int,
        val hintPenalty: Int,
        val finalScore: Int,
        val stars: Int,
        val isPerfect: Boolean
    )

    fun computeScore(
        baseScore: Int,
        accuracyPercentage: Float,
        timeTakenSeconds: Int,
        timeLimitSeconds: Int,
        evidenceFound: Int,
        totalEvidence: Int,
        optionalCompletedCount: Int,
        mistakes: Int,
        hintsUsed: Int,
        intelligenceMultiplier: Float = 1.0f,
        analysisMultiplier: Float = 1.0f,
        speedMultiplier: Float = 1.0f,
        defenseMultiplier: Float = 1.0f
    ): ScoreBreakdown {
        val safeAccuracy = accuracyPercentage.coerceIn(0f, 100f)
        val accuracyBonus = ((baseScore * 0.40f) * (safeAccuracy / 100f) * intelligenceMultiplier).toInt()

        val remainingTime = max(0, timeLimitSeconds - timeTakenSeconds)
        val timeRatio = if (timeLimitSeconds > 0) remainingTime.toFloat() / timeLimitSeconds.toFloat() else 0f
        val timeBonus = ((baseScore * 0.35f) * timeRatio * speedMultiplier).toInt()

        val evidenceBonus = (evidenceFound * 200 * analysisMultiplier).toInt()
        val optionalBonus = (optionalCompletedCount * 300).toInt()

        val mistakePenalty = ((mistakes * 180) / defenseMultiplier).toInt().coerceAtLeast(0)
        val hintPenalty = (hintsUsed * 250).coerceAtLeast(0)

        val rawTotal = baseScore + accuracyBonus + timeBonus + evidenceBonus + optionalBonus - mistakePenalty - hintPenalty
        val finalScore = max(baseScore / 2, rawTotal)

        val isPerfect = mistakes == 0 && hintsUsed == 0 && safeAccuracy >= 95f
        val stars = when {
            isPerfect && finalScore >= (baseScore * 1.35f) -> 3
            finalScore >= (baseScore * 1.10f) -> 2
            else -> 1
        }

        return ScoreBreakdown(
            baseScore = baseScore,
            accuracyBonus = accuracyBonus,
            timeBonus = timeBonus,
            evidenceBonus = evidenceBonus,
            optionalBonus = optionalBonus,
            mistakePenalty = mistakePenalty,
            hintPenalty = hintPenalty,
            finalScore = finalScore,
            stars = stars,
            isPerfect = isPerfect
        )
    }
}
